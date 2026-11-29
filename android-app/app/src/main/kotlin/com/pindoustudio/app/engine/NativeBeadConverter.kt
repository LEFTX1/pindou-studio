package com.pindoustudio.app.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.ConvertMode
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * 纯离线安卓端图转拼豆量化引擎：
 * - 支持照片融合精修 (PHOTO_FUSION) 与异形抠底描边 (CUTOUT_OUTLINE)
 * - 自动抑制白毛偏绿、圆眼/圆形特征抗锯齿圆润化（告别方正棱角）、保留纯白高光与 H5 描边
 */
object NativeBeadConverter {

    fun convert(
        bitmap: Bitmap,
        paletteRepo: PaletteRepository,
        name: String,
        mode: ConvertMode,
        targetW: Int,
        targetH: Int,
        maxColors: Int,
        suppressGreenCast: Boolean,
        smoothEyes: Boolean = true,
        addOutline: Boolean,
        stripSecondaryBg: Boolean = false
    ): BeadPattern {
        val tw = targetW.coerceIn(12, 96)
        val th = targetH.coerceIn(12, 96)
        val cap = maxColors.coerceIn(4, 32)
        val subPal = paletteRepo.filteredPalette(suppressGreenCast)

        val sampledRgb = IntArray(tw * th)
        val rawCellRgb = IntArray(tw * th)
        val mask = BooleanArray(tw * th)
        val eyeBoost = BooleanArray(tw * th)
        val detectedEyes = ArrayList<GridEye>()
        val pxPerCellOut = DoubleArray(1) { 6.0 }
        val isFrontalOut = BooleanArray(1)

        if (mode == ConvertMode.CUTOUT_OUTLINE) {
            sampleCutoutSubject(
                src = bitmap,
                tw = tw,
                th = th,
                margin = if (addOutline) 1 else 0,
                suppressGreen = suppressGreenCast,
                stripSecondaryBg = stripSecondaryBg,
                outRgb = sampledRgb,
                outRawRgb = rawCellRgb,
                outMask = mask,
                outEyes = detectedEyes,
                outEyeBoost = eyeBoost,
                outPxPerCell = pxPerCellOut,
                outIsFrontal = isFrontalOut
            )
            cleanupIsolatedForeground(mask, tw, th, minSize = max(8, (tw * th) / 70))
        } else {
            sampleCoverPhoto(
                src = bitmap,
                tw = tw,
                th = th,
                suppressGreen = suppressGreenCast,
                outRgb = sampledRgb,
                outRawRgb = rawCellRgb,
                outMask = mask,
                outEyes = detectedEyes,
                outEyeBoost = eyeBoost,
                outPxPerCell = pxPerCellOut,
                outIsFrontal = isFrontalOut
            )
        }
        val pxPerCell = pxPerCellOut[0]
        val isFrontal = isFrontalOut[0]

        // 计算网格细胞 CIELAB + 边缘强度与高亮/暗瞳/面心显著性保护权重
        val nCells = tw * th
        val palSize = subPal.size
        val cellLabL = DoubleArray(nCells)
        val cellLabA = DoubleArray(nCells)
        val cellLabB = DoubleArray(nCells)
        val cellLum = DoubleArray(nCells)
        for (i in 0 until nCells) {
            if (!mask[i]) continue
            val col = sampledRgb[i]
            val cr = Color.red(col)
            val cg = Color.green(col)
            val cb = Color.blue(col)
            val lab = PaletteRepository.rgbToLab(cr, cg, cb)
            cellLabL[i] = lab[0]
            cellLabA[i] = lab[1]
            cellLabB[i] = lab[2]
            cellLum[i] = 0.2126 * cr + 0.7152 * cg + 0.0722 * cb
        }

        val edgeRaw = DoubleArray(nCells)
        val fgEdgeList = DoubleArray(nCells)
        var fgEdgeCount = 0
        for (r in 0 until th) {
            for (c in 0 until tw) {
                val i = r * tw + c
                if (!mask[i]) continue
                var maxD = 0.0
                val l0 = cellLabL[i]; val a0 = cellLabA[i]; val b0 = cellLabB[i]
                if (c + 1 < tw && mask[i + 1]) maxD = max(maxD, PaletteRepository.labDist(l0, a0, b0, cellLabL[i + 1], cellLabA[i + 1], cellLabB[i + 1]))
                if (c > 0 && mask[i - 1]) maxD = max(maxD, PaletteRepository.labDist(l0, a0, b0, cellLabL[i - 1], cellLabA[i - 1], cellLabB[i - 1]))
                if (r + 1 < th && mask[i + tw]) maxD = max(maxD, PaletteRepository.labDist(l0, a0, b0, cellLabL[i + tw], cellLabA[i + tw], cellLabB[i + tw]))
                if (r > 0 && mask[i - tw]) maxD = max(maxD, PaletteRepository.labDist(l0, a0, b0, cellLabL[i - tw], cellLabA[i - tw], cellLabB[i - tw]))
                edgeRaw[i] = maxD
                fgEdgeList[fgEdgeCount++] = maxD
            }
        }
        val edgeP92 = max(1e-6, percentileDouble(fgEdgeList.copyOf(fgEdgeCount), 0.92))
        val protection = DoubleArray(nCells)
        for (r in 0 until th) {
            for (c in 0 until tw) {
                val i = r * tw + c
                if (!mask[i]) continue
                val edgeNorm = (edgeRaw[i] / edgeP92).coerceIn(0.0, 1.0)
                val lumProt = if (cellLum[i] <= 76.0 || cellLum[i] >= 240.0) 0.82 else 0.0
                val inCenter = (r >= th * 0.20 && r <= th * 0.88 && c >= tw * 0.12 && c <= tw * 0.88)
                var baseP = max(edgeNorm * 0.85, lumProt)
                if (inCenter) baseP = max(baseP, 0.45)
                if (eyeBoost[i]) baseP = max(baseP, 0.96)
                protection[i] = baseP.coerceIn(0.0, 1.0)
            }
        }

        // 预计算调色板内 CIEDE2000 矩阵与逐格 CIEDE2000 匹配表
        val palDe = DoubleArray(palSize * palSize)
        for (p in 0 until palSize) {
            val e1 = subPal[p]
            for (q in p + 1 until palSize) {
                val e2 = subPal[q]
                val d = PaletteRepository.ciede2000(e1.labL, e1.labA, e1.labB, e2.labL, e2.labA, e2.labB)
                palDe[p * palSize + q] = d
                palDe[q * palSize + p] = d
            }
        }

        val deAll = DoubleArray(nCells * palSize)
        val palIdx = IntArray(nCells)
        for (i in 0 until nCells) {
            if (!mask[i]) continue
            val l0 = cellLabL[i]; val a0 = cellLabA[i]; val b0 = cellLabB[i]
            val rowOff = i * palSize
            var bestIdx = 0
            var bestDist = Double.MAX_VALUE
            for (p in 0 until palSize) {
                val entry = subPal[p]
                val d = PaletteRepository.ciede2000(l0, a0, b0, entry.labL, entry.labA, entry.labB)
                deAll[rowOff + p] = d
                if (d < bestDist) {
                    bestDist = d
                    bestIdx = p
                }
            }
            palIdx[i] = bestIdx
        }

        // 感知低损归并到目标颜色上限（按保护权重加权，守住黑/白轮廓、暗面猫眼白及高对比瞳孔/高光）
        val isDarkEyeMode = detectedEyes.any { it.kind == "dark_mask" }
        val protectedCodes = HashSet<String>(setOf("H1", "H5", "H16", "H7"))
        if (isDarkEyeMode) {
            protectedCodes.add(pickNearestCode(168, 162, 150, subPal, emptySet()))
        }
        for (r in 1 until th - 1) {
            for (c in 1 until tw - 1) {
                val i = r * tw + c
                if (!mask[i]) continue
                val entry = subPal[palIdx[i]]
                if (entry.luminance < 95.0) {
                    var brightNbrs = 0
                    for (dr in -1..1) {
                        for (dc in -1..1) {
                            if (dr == 0 && dc == 0) continue
                            val ni = (r + dr) * tw + (c + dc)
                            if (mask[ni] && subPal[palIdx[ni]].luminance >= 145.0) brightNbrs++
                        }
                    }
                    if (brightNbrs >= 4) protectedCodes.add(entry.code)
                }
            }
        }
        reduceToColorCap(palIdx, mask, subPal, cap, protectedCodes, protection, palDe)

        // 全局离散 K-Medoids 调色板重精炼（跳出贪心合并局部最优，在 MARD 221 中全局寻找更贴合的感知质心色）
        refinePaletteKMedoids(
            palIdx = palIdx,
            mask = mask,
            pal = subPal,
            protectedCodes = protectedCodes,
            protection = protection,
            deAll = deAll,
            iterations = 3
        )

        // MRF-ICM 空间正则平滑（低分辨密细节图减小平滑避免糊成乱码）
        icmSmoothGrid(
            palIdx = palIdx,
            mask = mask,
            protection = protection,
            deAll = deAll,
            palDe = palDe,
            palSize = palSize,
            w = tw,
            h = th,
            iterations = if (pxPerCell < 3.8) 1 else 4,
            spatialWeight = if (pxPerCell < 3.8) 0.02 else 0.13
        )

        // 保护型微孤岛归并（仅在高像素比大块区域清理杂豆，低分辨率直接跳过以守住三花/精细五官）
        if (pxPerCell >= 4.2) {
            mergeMicroIslands(
                palIdx = palIdx,
                mask = mask,
                protection = protection,
                palDe = palDe,
                palSize = palSize,
                w = tw,
                h = th,
                maxIslandSize = 3,
                maxProtection = 0.48,
                maxDe = 6.8
            )
        }

        val chosenPalIndices = HashSet<Int>()
        for (i in 0 until nCells) {
            if (mask[i]) chosenPalIndices.add(palIdx[i])
        }
        val chosenPalette = if (chosenPalIndices.isNotEmpty()) {
            chosenPalIndices.sorted().map { subPal[it] }
        } else subPal

        // 转回 MARD 基准色号数组
        val gridCodes = Array<String?>(nCells) { i ->
            if (mask[i]) subPal[palIdx[i]].code else null
        }

        if (pxPerCell >= 4.2) {
            cleanupIsolatedSpeckles(gridCodes, mask, eyeBoost, tw, th, paletteRepo)
        }

        // 解剖级自适应萌眼绘制：单眼高光区分、整圆/正脸防扭曲、圆瞳+眼睑轮廓阴影、完整棕眼线及三花三层护眼
        if (smoothEyes && detectedEyes.isNotEmpty()) {
            stampCrispSparklingEyes(
                gridCodes = gridCodes,
                rawCellRgb = rawCellRgb,
                sampledRgb = sampledRgb,
                mask = mask,
                w = tw,
                h = th,
                eyes = detectedEyes,
                isFrontal = isFrontal,
                chosenPal = chosenPalette,
                subPal = subPal,
                paletteRepo = paletteRepo
            )
        }

        // 异形外圈 1 格 H5 炭灰描边（若掩膜已占满整图 >=90% 说明属于特写全幅模式，跳过四边方框描边）
        var maskCount = 0
        for (b in mask) if (b) maskCount++
        if (addOutline && maskCount.toDouble() / nCells < 0.90) {
            val toOutline = ArrayList<Int>()
            for (r in 0 until th) {
                for (c in 0 until tw) {
                    val idx = r * tw + c
                    if (gridCodes[idx] != null) continue
                    val neighbors = arrayOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
                    if (neighbors.any { (nr, nc) -> nr in 0 until th && nc in 0 until tw && gridCodes[nr * tw + nc] != null }) {
                        toOutline.add(idx)
                    }
                }
            }
            for (idx in toOutline) {
                gridCodes[idx] = "H5"
            }
        }

        return BeadPattern(
            name = name,
            width = tw,
            height = th,
            cells = gridCodes.toList()
        )
    }

    private data class EyeCandidate(
        val comp: Set<Int>,
        val r0: Int,
        val r1: Int,
        val c0: Int,
        val c1: Int,
        val bh: Int,
        val bw: Int,
        val cy: Double,
        val cx: Double,
        val area: Int,
        val bright: List<Int>,
        val ringBrightRatio: Double,
        val ringAvgLum: Double,
        val darkCode: String,
        val domBgCode: String,
        val avgBgR: Double,
        val avgBgG: Double,
        val avgBgB: Double
    )

    private fun cleanupIsolatedForeground(mask: BooleanArray, w: Int, h: Int, minSize: Int) {
        val visited = BooleanArray(w * h)
        val keep = BooleanArray(w * h)
        var keptAny = false
        for (r in 0 until h) {
            for (c in 0 until w) {
                val start = r * w + c
                if (!mask[start] || visited[start]) continue
                val comp = ArrayList<Int>()
                val q = ArrayDeque<Int>()
                visited[start] = true
                q.addLast(start)
                while (q.isNotEmpty()) {
                    val cur = q.removeFirst()
                    comp.add(cur)
                    val cr = cur / w; val cc = cur % w
                    if (cr > 0 && mask[cur - w] && !visited[cur - w]) { visited[cur - w] = true; q.addLast(cur - w) }
                    if (cr + 1 < h && mask[cur + w] && !visited[cur + w]) { visited[cur + w] = true; q.addLast(cur + w) }
                    if (cc > 0 && mask[cur - 1] && !visited[cur - 1]) { visited[cur - 1] = true; q.addLast(cur - 1) }
                    if (cc + 1 < w && mask[cur + 1] && !visited[cur + 1]) { visited[cur + 1] = true; q.addLast(cur + 1) }
                }
                if (comp.size >= minSize) {
                    keptAny = true
                    for (p in comp) keep[p] = true
                }
            }
        }
        if (keptAny) {
            for (i in mask.indices) mask[i] = keep[i]
        }
    }

    private fun pickNearestCode(
        r: Int,
        g: Int,
        b: Int,
        subPal: List<PaletteColor>,
        usedCodes: Set<String>
    ): String {
        val lab = PaletteRepository.rgbToLab(r, g, b)
        var bestCode = subPal[0].code
        var bestScore = Double.MAX_VALUE
        for (entry in subPal) {
            var d = PaletteRepository.labDist(lab[0], lab[1], lab[2], entry.labL, entry.labA, entry.labB)
            if (entry.code in usedCodes) d -= 2.4
            if (d < bestScore) {
                bestScore = d
                bestCode = entry.code
            }
        }
        return bestCode
    }

    private fun smoothRoundEyesAndAa(
        gridCodes: Array<String?>,
        mask: BooleanArray,
        w: Int,
        h: Int,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        if (w < 12 || h < 12) return

        val lumGrid = DoubleArray(w * h) { i ->
            val code = gridCodes[i]
            if (!mask[i] || code == null) 255.0 else paletteRepo.findByMardCode(code)?.luminance ?: 255.0
        }
        val usedCodes = gridCodes.filterNotNull().toMutableSet()
        // 同时捕获清晰深黑瞳孔 (<92) 以及被高光白/浅毛围绕的高反差褐/灰瞳 (<122 且比周边平均亮度暗 >=62)
        val darkMask = BooleanArray(w * h) { i ->
            if (!mask[i]) false
            else if (lumGrid[i] < 92.0) true
            else if (lumGrid[i] < 122.0) {
                val r = i / w; val c = i % w
                var sumL = 0.0; var cnt = 0
                for (dr in -1..1) for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr; val nc = c + dc
                    if (nr in 0 until h && nc in 0 until w && mask[nr * w + nc]) {
                        sumL += lumGrid[nr * w + nc]; cnt++
                    }
                }
                cnt >= 5 && (sumL / cnt - lumGrid[i]) >= 62.0
            } else false
        }
        val visited = BooleanArray(w * h)
        val candidates = ArrayList<EyeCandidate>()

        for (r in 0 until h) {
            for (c in 0 until w) {
                val start = r * w + c
                if (!darkMask[start] || visited[start]) continue
                val comp = ArrayList<Int>()
                val q = ArrayDeque<Int>()
                visited[start] = true
                q.addLast(start)
                while (q.isNotEmpty()) {
                    val cur = q.removeFirst()
                    comp.add(cur)
                    val cr = cur / w
                    val cc = cur % w
                    for (dr in -1..1) {
                        for (dc in -1..1) {
                            if (dr == 0 && dc == 0) continue
                            val nr = cr + dr
                            val nc = cc + dc
                            if (nr in 0 until h && nc in 0 until w) {
                                val ni = nr * w + nc
                                if (darkMask[ni] && !visited[ni]) {
                                    visited[ni] = true
                                    q.addLast(ni)
                                }
                            }
                        }
                    }
                }

                if (comp.isEmpty() || comp.size > max(64, (w * h * 0.055).toInt())) continue
                var r0 = h; var r1 = -1; var c0 = w; var c1 = -1
                for (pos in comp) {
                    val pr = pos / w; val pc = pos % w
                    if (pr < r0) r0 = pr
                    if (pr > r1) r1 = pr
                    if (pc < c0) c0 = pc
                    if (pc > c1) c1 = pc
                }
                if (r0 == 0 || r1 == h - 1 || c0 == 0 || c1 == w - 1) continue
                val bh = r1 - r0 + 1
                val bw = c1 - c0 + 1
                if (bh > max(11, (h * 0.24).toInt()) || bw > max(11, (w * 0.24).toInt())) continue
                if (max(bh, bw).toDouble() / max(1, min(bh, bw)) > 2.2) continue

                val compSet = comp.toHashSet()
                val interiorBright = ArrayList<Int>()
                var touchUnmasked = 0
                for (pr in r0..r1) {
                    for (pc in c0..c1) {
                        val pos = pr * w + pc
                        if (pos in compSet) {
                            for ((dr, dc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                                val nr = pr + dr; val nc = pc + dc
                                if (nr !in 0 until h || nc !in 0 until w || !mask[nr * w + nc]) {
                                    touchUnmasked++
                                    break
                                }
                            }
                        } else if (mask[pos] && lumGrid[pos] >= 160.0) {
                            var darkNbrs = 0
                            for ((dr, dc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                                val nr = pr + dr; val nc = pc + dc
                                if (nr in r0..r1 && nc in c0..c1 && (nr * w + nc) in compSet) darkNbrs++
                            }
                            if (darkNbrs >= 3) interiorBright.add(pos)
                        }
                    }
                }
                val rawFill = comp.size.toDouble() / max(1, bh * bw)
                val fillRatio = (comp.size + interiorBright.size).toDouble() / max(1, bh * bw)
                if (rawFill < 0.50 || fillRatio < 0.54 || touchUnmasked > 1) continue

                // 统计眼眶周围一圈的毛发/面部底色亮度，剔除深色衣褶/毯子误判
                val codeCounts = HashMap<String, Int>()
                for (pos in compSet) {
                    val code = gridCodes[pos] ?: continue
                    codeCounts[code] = (codeCounts[code] ?: 0) + 1
                }
                val darkCode = codeCounts.entries.maxWithOrNull { a, b ->
                    val la = paletteRepo.findByMardCode(a.key)?.luminance ?: 99.0
                    val lb = paletteRepo.findByMardCode(b.key)?.luminance ?: 99.0
                    val cmp = a.value.compareTo(b.value)
                    if (cmp != 0) cmp else lb.compareTo(la)
                }?.key ?: continue

                val bgEntries = ArrayList<PaletteColor>()
                val bgCounts = HashMap<String, Int>()
                var ringTotal = 0
                var ringBright = 0
                var ringLumSum = 0.0
                for (rr in max(0, r0 - 2)..min(h - 1, r1 + 2)) {
                    for (cc in max(0, c0 - 2)..min(w - 1, c1 + 2)) {
                        val pos = rr * w + cc
                        if (!mask[pos] || pos in compSet || pos in interiorBright) continue
                        val lum = lumGrid[pos]
                        ringTotal++
                        ringLumSum += lum
                        if (lum >= 115.0) ringBright++
                        if (lum >= 95.0) {
                            val cCode = gridCodes[pos] ?: continue
                            paletteRepo.findByMardCode(cCode)?.let { bgEntries.add(it) }
                            bgCounts[cCode] = (bgCounts[cCode] ?: 0) + 1
                        }
                    }
                }
                if (bgEntries.isEmpty() || ringTotal == 0) continue
                val ringBrightRatio = ringBright.toDouble() / ringTotal
                val ringAvgLum = ringLumSum / ringTotal
                if (comp.size <= 2 && (ringBrightRatio < 0.62 || ringAvgLum < 125.0)) continue

                candidates.add(
                    EyeCandidate(
                        comp = compSet,
                        r0 = r0,
                        r1 = r1,
                        c0 = c0,
                        c1 = c1,
                        bh = bh,
                        bw = bw,
                        cy = (r0 + r1) / 2.0,
                        cx = (c0 + c1) / 2.0,
                        area = comp.size + interiorBright.size,
                        bright = interiorBright,
                        ringBrightRatio = ringBrightRatio,
                        ringAvgLum = ringAvgLum,
                        darkCode = darkCode,
                        domBgCode = bgCounts.maxByOrNull { it.value }?.key ?: continue,
                        avgBgR = bgEntries.map { it.r }.average(),
                        avgBgG = bgEntries.map { it.g }.average(),
                        avgBgB = bgEntries.map { it.b }.average()
                    )
                )
            }
        }

        if (candidates.isEmpty()) return

        // 配对验证对称双眼，优先选择亮度对比最清晰、大小/高度最接近的对组
        val pairCandidates = ArrayList<Triple<Int, Int, Double>>()
        for (i in candidates.indices) {
            val ci = candidates[i]
            if (ci.ringBrightRatio < 0.50 || ci.cy > h * 0.74) continue
            for (j in i + 1 until candidates.size) {
                val cj = candidates[j]
                if (cj.ringBrightRatio < 0.50 || cj.cy > h * 0.74) continue
                val dy = abs(ci.cy - cj.cy)
                val dx = abs(ci.cx - cj.cx)
                val ratio = min(ci.area, cj.area).toDouble() / max(1, max(ci.area, cj.area))
                if (dy <= max(2.2, h * 0.055) && dx >= 3.0 && dx <= w * 0.45 && ratio >= 0.25 && abs(ci.ringAvgLum - cj.ringAvgLum) <= 58.0) {
                    val score = (ci.ringBrightRatio + cj.ringBrightRatio) * 10.0 - dy * 2.0 + min(ci.area, cj.area) * 0.4
                    pairCandidates.add(Triple(i, j, score))
                }
            }
        }
        pairCandidates.sortByDescending { it.third }

        val pairedUsed = HashSet<Int>()
        val eyePairs = ArrayList<Pair<Int, Int>>()
        for ((i, j, _) in pairCandidates) {
            if (i !in pairedUsed && j !in pairedUsed) {
                pairedUsed.add(i)
                pairedUsed.add(j)
                eyePairs.add(i to j)
            }
        }

        val confirmedEyes = HashSet<Int>()
        for ((i, j) in eyePairs) {
            confirmedEyes.add(i)
            confirmedEyes.add(j)
        }
        for (i in candidates.indices) {
            val ci = candidates[i]
            if (ci.bright.isNotEmpty() && ci.area >= 6) confirmedEyes.add(i)
        }

        // 1) 对成对确认的双眼执行「尺寸、形状与色度强对称等大校准」（杜绝出现 3×3 十字纽扣眼）
        for ((i, j) in eyePairs) {
            val left = if (candidates[i].cx <= candidates[j].cx) candidates[i] else candidates[j]
            val right = if (candidates[i].cx <= candidates[j].cx) candidates[j] else candidates[i]
            val li = paletteRepo.findByMardCode(left.darkCode)?.luminance ?: 99.0
            val lj = paletteRepo.findByMardCode(right.darkCode)?.luminance ?: 99.0
            val darkerOrig = if (li <= lj) left.darkCode else right.darkCode
            val minEyeLum = min(li, lj)
            // 若在浅毛脸上瞳孔偏浅 (>62)，统一收深至高对比深棕/纯黑瞳，双眸神采与大小完全一致
            val sharedDarkCode = if (minEyeLum > 62.0 && max(left.ringAvgLum, right.ringAvgLum) >= 145.0) {
                if (paletteRepo.findByMardCode("H7") != null) "H7" else darkerOrig
            } else {
                darkerOrig
            }
            val dx = abs(left.cx - right.cx)

            val maxArea = max(left.area, right.area)
            val avgBh = ((left.bh + right.bh) / 2.0).roundToInt()
            val avgBw = ((left.bw + right.bw) / 2.0).roundToInt()
            if (maxArea <= 6 || avgBh <= 3 || avgBw <= 3) {
                // 小/中格实拍图：使用 1×1 圆点或 2×2 饱满方块瞳孔（配合柔和自然过渡，彻底告别十字纽扣形状）
                val th: Int
                val tw: Int
                if (dx <= 5.2 || maxArea <= 2) {
                    th = 1; tw = 1
                } else {
                    th = 2; tw = 2
                }
                val sameRow = abs(left.cy - right.cy) <= 1.15
                val targetR0 = if (sameRow) ((left.cy + right.cy) / 2.0).roundToInt() else left.r0
                val rightR0 = if (sameRow) targetR0 else right.r0
                stampSymmetricSmallEye(gridCodes, mask, w, h, left, targetR0, left.cx.roundToInt(), th, tw, sharedDarkCode)
                stampSymmetricSmallEye(gridCodes, mask, w, h, right, rightR0, right.cx.roundToInt(), th, tw, sharedDarkCode)
            } else {
                // 大圆眼（>=4×4）：统一规范饱满椭圆模板 + 四角柔和抗锯齿 + 眼神光
                val targetH = max(4, avgBh)
                val targetW = max(4, avgBw)
                val sameRow = abs(left.cy - right.cy) <= 1.15
                val sharedCy = if (sameRow) (left.cy + right.cy) / 2.0 else left.cy
                stampCanonicalLargeEye(gridCodes, mask, lumGrid, paletteRepo, subPal, usedCodes, w, h, left, targetH, targetW, sharedCy, sharedDarkCode)
                stampCanonicalLargeEye(gridCodes, mask, lumGrid, paletteRepo, subPal, usedCodes, w, h, right, targetH, targetW, if (sameRow) sharedCy else right.cy, sharedDarkCode)
            }
        }

        // 2) 未成对的孤立大圆特征（如大特写侧脸单眼 >= 4×4）才做椭圆柔和化；<=3×3 保留自然采样抗锯齿，绝不强制切成「十字」
        for ((cid, feat) in candidates.withIndex()) {
            if (cid in pairedUsed) continue
            if (feat.bh < 4 || feat.bw < 4) continue
            val darkEntry = paletteRepo.findByMardCode(feat.darkCode) ?: continue

            val ry = max(1.0, feat.bh / 2.0)
            val rx = max(1.0, feat.bw / 2.0)
            val coreSet = HashSet<Int>()
            for (rr in feat.r0..feat.r1) {
                for (cc in feat.c0..feat.c1) {
                    val pos = rr * w + cc
                    if (!mask[pos]) continue
                    val d2 = ((rr - feat.cy) / ry).pow(2) + ((cc - feat.cx) / rx).pow(2)
                    if (d2 <= 0.96) coreSet.add(pos)
                }
            }
            if (coreSet.isEmpty()) continue

            val preservedBright = feat.bright.filter { it in coreSet }.toHashSet()
            for (pos in coreSet) {
                if (pos !in preservedBright) gridCodes[pos] = feat.darkCode
            }

            for (rr in max(0, feat.r0 - 1)..min(h - 1, feat.r1 + 1)) {
                for (cc in max(0, feat.c0 - 1)..min(w - 1, feat.c1 + 1)) {
                    val pos = rr * w + cc
                    if (!mask[pos] || pos in coreSet) continue
                    var coreOrtho = 0
                    for ((dr, dc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = rr + dr; val nc = cc + dc
                        if (nr in 0 until h && nc in 0 until w && (nr * w + nc) in coreSet) coreOrtho++
                    }
                    val isCorner = (rr == feat.r0 || rr == feat.r1) && (cc == feat.c0 || cc == feat.c1)
                    if (coreOrtho >= 2 || (isCorner && pos in feat.comp && coreOrtho >= 1)) {
                        val aaCode = pickNearestCode(
                            (0.32 * darkEntry.r + 0.68 * feat.avgBgR).roundToInt(),
                            (0.32 * darkEntry.g + 0.68 * feat.avgBgG).roundToInt(),
                            (0.32 * darkEntry.b + 0.68 * feat.avgBgB).roundToInt(),
                            subPal,
                            usedCodes
                        )
                        gridCodes[pos] = aaCode
                        usedCodes.add(aaCode)
                    } else if (pos in feat.comp && lumGrid[pos] < 95.0) {
                        gridCodes[pos] = feat.domBgCode
                    }
                }
            }

            if (cid in confirmedEyes && (preservedBright.isNotEmpty() || coreSet.size >= 10)) {
                if (preservedBright.isNotEmpty()) {
                    for (bp in preservedBright) gridCodes[bp] = "H1"
                } else {
                    val hr = (feat.cy - max(0.5, feat.bh * 0.22)).roundToInt().coerceIn(feat.r0, feat.r1)
                    val hc = (feat.cx - max(0.5, feat.bw * 0.22)).roundToInt().coerceIn(feat.c0, feat.c1)
                    val hPos = hr * w + hc
                    if (hPos in coreSet) gridCodes[hPos] = "H1"
                }
            }
        }
    }

    private fun stampSymmetricSmallEye(
        gridCodes: Array<String?>,
        mask: BooleanArray,
        w: Int,
        h: Int,
        orig: EyeCandidate,
        targetCenterR: Int,
        targetCenterC: Int,
        th: Int,
        tw: Int,
        darkCode: String
    ) {
        // 先把原眼区全部退回邻近局部底色，避免遗留多余暗点形成大小眼
        for (pos in orig.comp) {
            if (mask[pos]) gridCodes[pos] = orig.domBgCode
        }
        val rStart = if (th == 1) targetCenterR else (targetCenterR - (th - 1) / 2.0).roundToInt()
        val cStart = if (tw == 1) targetCenterC else (orig.cx - (tw - 1) / 2.0).roundToInt()
        for (dr in 0 until th) {
            for (dc in 0 until tw) {
                val rr = rStart + dr
                val cc = cStart + dc
                if (rr in 0 until h && cc in 0 until w && mask[rr * w + cc]) {
                    gridCodes[rr * w + cc] = darkCode
                }
            }
        }
    }

    private fun stampCanonicalLargeEye(
        gridCodes: Array<String?>,
        mask: BooleanArray,
        lumGrid: DoubleArray,
        paletteRepo: PaletteRepository,
        subPal: List<PaletteColor>,
        usedCodes: MutableSet<String>,
        w: Int,
        h: Int,
        orig: EyeCandidate,
        targetH: Int,
        targetW: Int,
        targetCy: Double,
        darkCode: String
    ) {
        for (pos in orig.comp) {
            if (mask[pos]) gridCodes[pos] = orig.domBgCode
        }
        val r0 = (targetCy - (targetH - 1) / 2.0).roundToInt().coerceIn(1, h - targetH - 1)
        val c0 = (orig.cx - (targetW - 1) / 2.0).roundToInt().coerceIn(1, w - targetW - 1)
        val r1 = r0 + targetH - 1
        val c1 = c0 + targetW - 1
        val cy = (r0 + r1) / 2.0
        val cx = (c0 + c1) / 2.0
        val ry = max(1.0, targetH / 2.0)
        val rx = max(1.0, targetW / 2.0)

        val coreSet = HashSet<Int>()
        for (rr in r0..r1) {
            for (cc in c0..c1) {
                val pos = rr * w + cc
                if (!mask[pos]) continue
                val d2 = ((rr - cy) / ry).pow(2) + ((cc - cx) / rx).pow(2)
                if (d2 <= 0.96) coreSet.add(pos)
            }
        }
        for (pos in coreSet) gridCodes[pos] = darkCode

        val darkEntry = paletteRepo.findByMardCode(darkCode)
        if (targetH >= 4 && targetW >= 4 && darkEntry != null) {
            for (rr in max(0, r0 - 1)..min(h - 1, r1 + 1)) {
                for (cc in max(0, c0 - 1)..min(w - 1, c1 + 1)) {
                    val pos = rr * w + cc
                    if (!mask[pos] || pos in coreSet) continue
                    var coreOrtho = 0
                    for ((dr, dc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = rr + dr; val nc = cc + dc
                        if (nr in 0 until h && nc in 0 until w && (nr * w + nc) in coreSet) coreOrtho++
                    }
                    if (coreOrtho >= 2 && lumGrid[pos] >= 95.0) {
                        val aaCode = pickNearestCode(
                            (0.26 * darkEntry.r + 0.74 * orig.avgBgR).roundToInt(),
                            (0.26 * darkEntry.g + 0.74 * orig.avgBgG).roundToInt(),
                            (0.26 * darkEntry.b + 0.74 * orig.avgBgB).roundToInt(),
                            subPal,
                            usedCodes
                        )
                        gridCodes[pos] = aaCode
                        usedCodes.add(aaCode)
                    }
                }
            }
        }

        if (targetH >= 4 && targetW >= 4 && coreSet.size >= 10) {
            val hr = (cy - max(0.5, targetH * 0.22)).roundToInt().coerceIn(r0, r1)
            val hc = (cx - max(0.5, targetW * 0.22)).roundToInt().coerceIn(c0, c1)
            val hPos = hr * w + hc
            if (hPos in coreSet) gridCodes[hPos] = "H1"
        }
    }

    private fun detectWhiteSubject(px: IntArray, mask: BooleanArray? = null): Boolean {
        var valid = 0
        var whiteFur = 0
        for (i in px.indices) {
            if (mask != null && !mask[i]) continue
            val argb = px[i]
            if (Color.alpha(argb) < 128) continue
            valid++
            val r = Color.red(argb)
            val g = Color.green(argb)
            val b = Color.blue(argb)
            val lum = 0.299 * r + 0.587 * g + 0.114 * b
            val chroma = max(r, max(g, b)) - min(r, min(g, b))
            if (lum >= 205.0 && chroma <= 38) whiteFur++
        }
        return valid > 0 && whiteFur.toFloat() / valid >= 0.22f
    }

    private fun neutralizeGreenCastPixel(argb: Int, liftWhiteShadow: Boolean = false): Int {
        val a = Color.alpha(argb)
        if (a < 128) return argb
        var r = Color.red(argb)
        var g = Color.green(argb)
        var b = Color.blue(argb)
        val lum = 0.299 * r + 0.587 * g + 0.114 * b
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val chroma = maxC - minC
        if (lum >= 186.0 && chroma <= 42) {
            if (g >= r && g >= b) {
                g = min(g, min(r, b) + 3)
            }
            // 温和校准室内暖黄阴影下的白毛（如肚子阴影泛红/橘），保持洁净象牙/纯白毛色
            val targetW = if (lum >= 216.0) min(255.0, lum + 14.0) else lum
            val blendW = if (lum >= 210.0) 0.60 else 0.42
            r = (r * (1.0 - blendW) + targetW * blendW).roundToInt().coerceIn(0, 255)
            g = (g * (1.0 - blendW) + targetW * blendW).roundToInt().coerceIn(0, 255)
            b = (b * (1.0 - blendW) + targetW * blendW).roundToInt().coerceIn(0, 255)
            return Color.argb(a, r, g, b)
        }
        // 当主体是纯白/浅毛宠物时，轻度净化室内暖黄背光阴影（lum 140..186），防止白猫脖颈变脏泥色
        if (liftWhiteShadow && lum in 140.0..185.9 && chroma <= 46 && r >= g - 4 && g >= b - 4) {
            val lift = min(238.0, lum + 16.0)
            r = (r * 0.55 + lift * 0.45).roundToInt().coerceIn(0, 255)
            g = (g * 0.55 + lift * 0.45).roundToInt().coerceIn(0, 255)
            b = (b * 0.55 + lift * 0.45).roundToInt().coerceIn(0, 255)
            return Color.argb(a, r, g, b)
        }
        return argb
    }

    private data class GridEye(
        var gy: Double,
        var gx: Double,
        var rx: Double,
        var ry: Double,
        var rGrid: Double,
        val hlDy: Double,
        val hlDx: Double,
        val ringLum: Double,
        val kind: String = "bright_ring",
        var pGy: Double = gy,
        var pGx: Double = gx,
        val hasInnerGlint: Boolean = false,
        val brownFrac: Double = 0.0,
        val warmLidRgb: IntArray? = null
    )

    private data class RawEyeCand(
        val cy: Double,
        val cx: Double,
        val rxPx: Double,
        val ryPx: Double,
        val rPx: Double,
        val fill: Double,
        val coreLum: Double,
        val ringLum: Double,
        val contrast: Double,
        val chroma: Double,
        val hlDy: Double,
        val hlDx: Double,
        val score: Double,
        val kind: String = "bright_ring",
        val pCy: Double = cy,
        val pCx: Double = cx,
        val hasInnerGlint: Boolean = false,
        val brownFrac: Double = 0.0,
        val warmLidRgb: IntArray? = null
    )

    private class RgbPlanes(val r: FloatArray, val g: FloatArray, val b: FloatArray)

    private fun computeLocalMeanMask(lum: FloatArray, valid: BooleanArray?, w: Int, h: Int, rad: Int): FloatArray {
        val stride = w + 1
        val prefSum = DoubleArray((h + 1) * stride)
        val prefCnt = IntArray((h + 1) * stride)
        for (r in 0 until h) {
            var rowSum = 0.0
            var rowCnt = 0
            for (c in 0 until w) {
                val i = r * w + c
                if (valid == null || valid[i]) {
                    rowSum += lum[i]
                    rowCnt++
                }
                val pIdx = (r + 1) * stride + (c + 1)
                prefSum[pIdx] = prefSum[r * stride + (c + 1)] + rowSum
                prefCnt[pIdx] = prefCnt[r * stride + (c + 1)] + rowCnt
            }
        }
        val out = FloatArray(w * h)
        for (r in 0 until h) {
            val y0 = max(0, r - rad)
            val y1 = min(h, r + rad + 1)
            for (c in 0 until w) {
                val x0 = max(0, c - rad)
                val x1 = min(w, c + rad + 1)
                val cnt = prefCnt[y1 * stride + x1] - prefCnt[y0 * stride + x1] - prefCnt[y1 * stride + x0] + prefCnt[y0 * stride + x0]
                out[r * w + c] = if (cnt > 0) {
                    val sum = prefSum[y1 * stride + x1] - prefSum[y0 * stride + x1] - prefSum[y1 * stride + x0] + prefSum[y0 * stride + x0]
                    (sum / cnt).toFloat()
                } else lum[r * w + c]
            }
        }
        return out
    }

    private fun computeSlidingMinMask(lum: FloatArray, valid: BooleanArray?, w: Int, h: Int, rad: Int): FloatArray {
        val tmp = FloatArray(w * h)
        for (r in 0 until h) {
            val rowOff = r * w
            for (c in 0 until w) {
                var m = 255f
                for (cc in max(0, c - rad)..min(w - 1, c + rad)) {
                    val i = rowOff + cc
                    if ((valid == null || valid[i]) && lum[i] < m) m = lum[i]
                }
                tmp[rowOff + c] = m
            }
        }
        val out = FloatArray(w * h)
        for (r in 0 until h) {
            for (c in 0 until w) {
                var m = 255f
                for (rr in max(0, r - rad)..min(h - 1, r + rad)) {
                    val v = tmp[rr * w + c]
                    if (v < m) m = v
                }
                out[r * w + c] = m
            }
        }
        return out
    }

    private fun autoWbAndExposure(px: IntArray, w: Int, h: Int, fgMask: BooleanArray?): RgbPlanes {
        val n = w * h
        val valid = BooleanArray(n) { i -> Color.alpha(px[i]) >= 128 && (fgMask == null || fgMask[i]) }
        val lums = FloatArray(n)
        val chromas = FloatArray(n)
        val validLums = FloatArray(n)
        var validCnt = 0
        for (i in 0 until n) {
            val col = px[i]
            val r = Color.red(col).toFloat()
            val g = Color.green(col).toFloat()
            val b = Color.blue(col).toFloat()
            val l = 0.299f * r + 0.587f * g + 0.114f * b
            val ch = max(r, max(g, b)) - min(r, min(g, b))
            lums[i] = l; chromas[i] = ch
            if (valid[i]) validLums[validCnt++] = l
        }
        val rF = FloatArray(n); val gF = FloatArray(n); val bF = FloatArray(n)
        if (validCnt == 0) {
            for (i in 0 until n) {
                rF[i] = Color.red(px[i]).toFloat()
                gF[i] = Color.green(px[i]).toFloat()
                bF[i] = Color.blue(px[i]).toFloat()
            }
            return RgbPlanes(rF, gF, bF)
        }

        val lumP82 = percentileFloat(validLums.copyOf(validCnt), 0.82f)
        val hiR = FloatArray(validCnt); val hiG = FloatArray(validCnt); val hiB = FloatArray(validCnt)
        var hiCnt = 0
        for (i in 0 until n) {
            if (valid[i] && lums[i] >= lumP82 && chromas[i] <= 55f) {
                val col = px[i]
                hiR[hiCnt] = Color.red(col).toFloat()
                hiG[hiCnt] = Color.green(col).toFloat()
                hiB[hiCnt] = Color.blue(col).toFloat()
                hiCnt++
            }
        }
        var gainR = 1f; var gainG = 1f; var gainB = 1f
        if (hiCnt >= 30) {
            val wr = percentileFloat(hiR.copyOf(hiCnt), 0.5f)
            val wg = percentileFloat(hiG.copyOf(hiCnt), 0.5f)
            val wb = percentileFloat(hiB.copyOf(hiCnt), 0.5f)
            val wMean = (wr + wg + wb) / 3f
            if (wMean > 120f) {
                gainR = 1f + ((wMean / max(wr, 1f)).coerceIn(0.88f, 1.16f) - 1f) * 0.50f
                gainG = 1f + ((wMean / max(wg, 1f)).coerceIn(0.88f, 1.16f) - 1f) * 0.50f
                gainB = 1f + ((wMean / max(wb, 1f)).coerceIn(0.88f, 1.16f) - 1f) * 0.50f
            }
        }

        val postLums = FloatArray(validCnt)
        var pk = 0
        for (i in 0 until n) {
            val col = px[i]
            rF[i] = (Color.red(col) * gainR).coerceIn(0f, 255f)
            gF[i] = (Color.green(col) * gainG).coerceIn(0f, 255f)
            bF[i] = (Color.blue(col) * gainB).coerceIn(0f, 255f)
            if (valid[i]) postLums[pk++] = 0.299f * rF[i] + 0.587f * gF[i] + 0.114f * bF[i]
        }
        val medLum = percentileFloat(postLums, 0.50f)
        val p95Lum = percentileFloat(postLums, 0.95f)
        val stretch = if (p95Lum in 80f..236f) min(1.14f, 242f / p95Lum) else 1f
        val gamma = if (medLum < 138f) max(0.78f, 1f - (138f - medLum) / 260f) else 1f

        for (i in 0 until n) {
            var rv = (rF[i] * stretch).coerceIn(0f, 255f)
            var gv = (gF[i] * stretch).coerceIn(0f, 255f)
            var bv = (bF[i] * stretch).coerceIn(0f, 255f)
            if (gamma < 0.999f) {
                val nr = rv / 255f; val ng = gv / 255f; val nb = bv / 255f
                val lNorm = 0.299f * nr + 0.587f * ng + 0.114f * nb
                val liftW = ((lNorm - 0.18f) / 0.24f).coerceIn(0f, 1f)
                rv = ((nr * (1f - liftW) + max(nr, 1e-6f).pow(gamma) * liftW) * 255f).coerceIn(0f, 255f)
                gv = ((ng * (1f - liftW) + max(ng, 1e-6f).pow(gamma) * liftW) * 255f).coerceIn(0f, 255f)
                bv = ((nb * (1f - liftW) + max(nb, 1e-6f).pow(gamma) * liftW) * 255f).coerceIn(0f, 255f)
            }
            rF[i] = rv; gF[i] = gv; bF[i] = bv
        }
        return RgbPlanes(rF, gF, bF)
    }

    /**
     * 演播室级纯离线照片调色收尾（双目探测后执行）：
     * - 保护已定位眼眶区域 (`eyeSocket`) 免遭白色宠物提亮误漂白（保住白猫完整的棕色眼线）；
     * - 当属于暗黑面具猫 (`dark_mask`, 如三花) 时执行局部 Retinex 提亮，让黑毛包裹下的米白眼白与黑瞳清晰分离。
     */
    private fun finishStudioEnhance(
        wb: RgbPlanes,
        origPx: IntArray,
        w: Int,
        h: Int,
        fgMask: BooleanArray?,
        rawEyes: List<RawEyeCand>,
        suppressGreen: Boolean
    ): IntArray {
        val n = w * h
        val valid = BooleanArray(n) { i -> Color.alpha(origPx[i]) >= 128 && (fgMask == null || fgMask[i]) }
        val rF = wb.r.copyOf()
        val gF = wb.g.copyOf()
        val bF = wb.b.copyOf()
        val lum = FloatArray(n)
        val chroma = FloatArray(n)
        var validCnt = 0
        for (i in 0 until n) {
            val rv = rF[i]; val gv = gF[i]; val bv = bF[i]
            lum[i] = 0.299f * rv + 0.587f * gv + 0.114f * bv
            chroma[i] = max(rv, max(gv, bv)) - min(rv, min(gv, bv))
            if (valid[i]) validCnt++
        }
        if (validCnt == 0) return origPx.copyOf()

        val eyeSocket = BooleanArray(n)
        val isDarkMaskEyes = rawEyes.any { it.kind == "dark_mask" }
        for (e in rawEyes) {
            val radY = max(4.0, e.ryPx * 1.95)
            val radX = max(4.0, e.rxPx * 1.95)
            val y0 = max(0, floor(e.cy - radY).toInt())
            val y1 = min(h - 1, ceil(e.cy + radY).toInt())
            val x0 = max(0, floor(e.cx - radX).toInt())
            val x1 = min(w - 1, ceil(e.cx + radX).toInt())
            for (r in y0..y1) {
                for (c in x0..x1) {
                    val d2 = ((r - e.cy) / radY).pow(2.0) + ((c - e.cx) / radX).pow(2.0)
                    if (d2 <= 1.0) eyeSocket[r * w + c] = true
                }
            }
        }

        val localDarkBg = computeLocalMeanMask(lum, valid, w, h, max(4, min(w, h) / 18))
        if (isDarkMaskEyes) {
            val locMin = computeSlidingMinMask(lum, valid, w, h, max(2, min(w, h) / 26))
            for (i in 0 until n) {
                if (!valid[i] || !eyeSocket[i]) continue
                val l = lum[i]
                if (l in 23f..125f && (l - locMin[i]) >= 7f && chroma[i] <= 42f) {
                    val targetScleraL = (115f + (l - 24f) * 0.75f).coerceIn(118f, 172f)
                    val gain = min(4.5f, targetScleraL / max(l, 1f))
                    rF[i] = (rF[i] * gain).coerceIn(0f, 255f)
                    gF[i] = (gF[i] * gain).coerceIn(0f, 255f)
                    bF[i] = (bF[i] * gain).coerceIn(0f, 255f)
                }
            }
        } else {
            for (i in 0 until n) {
                if (!valid[i]) continue
                val l3 = lum[i]
                if (l3 in 34f..104f && l3 > localDarkBg[i] + 10f && localDarkBg[i] < 68f) {
                    rF[i] = (rF[i] * 1.50f).coerceIn(0f, 255f)
                    gF[i] = (gF[i] * 1.50f).coerceIn(0f, 255f)
                    bF[i] = (bF[i] * 1.50f).coerceIn(0f, 255f)
                }
            }
        }

        var whiteFurCnt = 0
        var richOrangeCnt = 0
        var deepBlackCnt = 0
        val lumPost = FloatArray(n)
        val chPost = FloatArray(n)
        for (i in 0 until n) {
            val rv = rF[i]; val gv = gF[i]; val bv = bF[i]
            val lf = 0.299f * rv + 0.587f * gv + 0.114f * bv
            val ch = max(rv, max(gv, bv)) - min(rv, min(gv, bv))
            lumPost[i] = lf; chPost[i] = ch
            if (!valid[i]) continue
            if (lf >= 198f && ch <= 40f) whiteFurCnt++
            if (rv - bv >= 36f && lf >= 105f && ch >= 38f) richOrangeCnt++
            if (lf <= 58f) deepBlackCnt++
        }

        val vf = validCnt.toFloat()
        val isTrulyWhitePet = suppressGreen &&
            (whiteFurCnt / vf >= 0.16f) &&
            (richOrangeCnt / vf <= 0.18f) &&
            (deepBlackCnt / vf <= 0.18f)

        val out = IntArray(n)
        for (i in 0 until n) {
            val a = Color.alpha(origPx[i])
            if (a < 128) { out[i] = origPx[i]; continue }
            var rv = rF[i]; var gv = gF[i]; var bv = bF[i]
            if (suppressGreen && !eyeSocket[i]) {
                val lf = lumPost[i]
                val mx = max(rv, max(gv, bv))
                val mn = min(rv, min(gv, bv))
                val ch = mx - mn
                if (lf >= 188f && ch <= 40f) {
                    if (gv >= rv && gv >= bv) gv = min(gv, min(rv, bv) + 3f)
                    val targetW = if (lf >= 216f) min(255f, lf + 14f) else min(248f, lf + 6f)
                    val blendW = if (lf >= 210f) 0.58f else 0.36f
                    rv = rv * (1f - blendW) + targetW * blendW
                    gv = gv * (1f - blendW) + targetW * blendW
                    bv = bv * (1f - blendW) + targetW * blendW
                } else if (isTrulyWhitePet) {
                    val satNow = ch / max(mx, 1f)
                    if (lf in 122f..192f && satNow <= 0.36f && rv >= bv) {
                        val liftL = min(232f, lf + 18f)
                        rv = rv * 0.45f + (liftL + 2f) * 0.55f
                        gv = gv * 0.45f + liftL * 0.55f
                        bv = bv * 0.45f + (liftL - 2f) * 0.55f
                    }
                }
            }
            out[i] = Color.argb(
                a,
                rv.roundToInt().coerceIn(0, 255),
                gv.roundToInt().coerceIn(0, 255),
                bv.roundToInt().coerceIn(0, 255)
            )
        }
        return out
    }

    private fun rescaleRawEyes(rawEyes: List<RawEyeCand>, fromW: Int, fromH: Int, toW: Int, toH: Int): List<RawEyeCand> {
        val sx = toW.toDouble() / max(1, fromW)
        val sy = toH.toDouble() / max(1, fromH)
        val sr = min(sx, sy)
        return rawEyes.map { e ->
            e.copy(
                cy = e.cy * sy, cx = e.cx * sx,
                pCy = e.pCy * sy, pCx = e.pCx * sx,
                rxPx = e.rxPx * sx, ryPx = e.ryPx * sy,
                rPx = e.rPx * sr
            )
        }
    }

    /**
     * 暗黑面具猫（如三花黑面具）双目探测器：通过「黑毛包绕中的米白眼白 + 邻接纯黑瞳核」配对检出真实双眸。
     */
    private fun detectDarkMaskEyePair(
        lum: FloatArray,
        ch: FloatArray,
        dw: Int,
        dh: Int,
        scaleD: Double,
        fg: BooleanArray
    ): List<RawEyeCand> {
        val dn = dw * dh
        val yLo = (dh * 0.35).toInt()
        val yHi = (dh * 0.68).toInt()
        var midTotal = 0; var midDark = 0
        for (r in yLo until yHi) {
            val rowOff = r * dw
            for (c in 0 until dw) {
                val i = rowOff + c
                if (fg[i]) {
                    midTotal++
                    if (lum[i] < 48f) midDark++
                }
            }
        }
        if (midTotal == 0 || midDark.toFloat() / midTotal < 0.12f) return emptyList()

        val locBg = computeLocalMeanMask(lum, fg, dw, dh, max(6, (min(dh, dw) * 0.045f).toInt()))
        val locMin = computeSlidingMinMask(lum, fg, dw, dh, max(3, (min(dh, dw) * 0.032f).toInt()))
        val scleraMask = BooleanArray(dn)
        val bandY0 = (dh * 0.42).toInt()
        val bandY1 = (dh * 0.66).toInt()
        for (r in bandY0..min(dh - 1, bandY1)) {
            val rowOff = r * dw
            for (c in 0 until dw) {
                val i = rowOff + c
                if (!fg[i]) continue
                if (lum[i] in 22f..120f && ch[i] <= 34f && locBg[i] <= 52f && locMin[i] <= 22f && (lum[i] - locMin[i]) >= 7f) {
                    scleraMask[i] = true
                }
            }
        }

        val visited = BooleanArray(dn)
        val queue = IntArray(dn)
        val minA = max(20, (dn * 0.00025).toInt())
        val maxA = (dn * 0.055).toInt()
        val cands = ArrayList<RawEyeCand>()

        for (start in 0 until dn) {
            if (!scleraMask[start] || visited[start]) continue
            var head = 0; var tail = 0
            visited[start] = true; queue[tail++] = start
            while (head < tail) {
                val cur = queue[head++]
                val cr = cur / dw; val cc = cur % dw
                for (dr in -1..1) {
                    val nr = cr + dr
                    if (nr !in 0 until dh) continue
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nc = cc + dc
                        if (nc in 0 until dw) {
                            val ni = nr * dw + nc
                            if (scleraMask[ni] && !visited[ni]) {
                                visited[ni] = true; queue[tail++] = ni
                            }
                        }
                    }
                }
            }
            val area = tail
            if (area !in minA..maxA) continue
            var cMin = dw; var cMax = -1
            val compLums = FloatArray(area)
            for (k in 0 until area) {
                val pos = queue[k]; val pc = pos % dw
                if (pc < cMin) cMin = pc
                if (pc > cMax) cMax = pc
                compLums[k] = lum[pos]
            }
            if (cMin <= dw * 0.14 || cMax >= dw * 0.88) continue
            val scP40 = percentileFloat(compLums, 0.40f)
            var sSumY = 0.0; var sSumX = 0.0; var bCnt = 0
            var br0 = dh; var br1 = -1; var bc0 = dw; var bc1 = -1
            var scChSum = 0.0; var scLumSum = 0.0
            for (k in 0 until area) {
                val pos = queue[k]
                scLumSum += lum[pos]
                if (lum[pos] >= scP40) {
                    val pr = pos / dw; val pc = pos % dw
                    sSumY += pr; sSumX += pc; bCnt++
                    if (pr < br0) br0 = pr; if (pr > br1) br1 = pr
                    if (pc < bc0) bc0 = pc; if (pc > bc1) bc1 = pc
                    scChSum += ch[pos]
                }
            }
            if (bCnt < 10) continue
            val cyS = sSumY / bCnt; val cxS = sSumX / bCnt
            val bh = br1 - br0 + 1; val bw = bc1 - bc0 + 1
            val scleraMidY = 0.55 * br0 + 0.45 * br1

            val win = max(14, (min(dh, dw) * 0.095).toInt())
            val pr0 = max((dh * 0.42).toInt(), cyS.toInt() - win)
            val pr1 = min((dh * 0.64).toInt(), cyS.toInt() + win)
            val pc0 = max((dw * 0.24).toInt(), cxS.toInt() - win)
            val pc1 = min((dw * 0.84).toInt(), cxS.toInt() + win)
            if (pr1 <= pr0 || pc1 <= pc0) continue

            var darkCnt = 0; var wSum = 0.0; var pyNum = 0.0; var pxNum = 0.0
            var patchMin = 255.0
            for (pr in pr0..pr1) {
                val rowOff = pr * dw
                for (pc in pc0..pc1) {
                    val idx = rowOff + pc
                    val lv = lum[idx].toDouble()
                    if (lv < patchMin) patchMin = lv
                    if (lv <= 20.0 && ch[idx] <= 18f) {
                        darkCnt++
                        val dS = hypot((pr - scleraMidY) * 1.4, pc - cxS)
                        val wP = (24.0 - lv) / (dS + 5.0)
                        wSum += wP
                        pyNum += pr * wP
                        pxNum += pc * wP
                    }
                }
            }
            if (darkCnt < 12 || wSum <= 1e-6) continue
            val pY = pyNum / wSum; val pX = pxNum / wSum
            val eyC = 0.65 * pY + 0.35 * scleraMidY
            val exC = 0.62 * pX + 0.38 * cxS

            val estRy = max(min(dh * 0.064, max(bh * 0.50, 4.8)), 4.6)
            val estRx = max(min(dw * 0.064, max(bw * 0.54, 5.2)), 5.0)
            val contrastS = (scLumSum / area) - patchMin
            if (contrastS < 10.0) continue
            val rEst = max(4.5, min(min(dw, dh) * 0.065, sqrt(area / kotlin.math.PI)))
            val effArea = min(area.toDouble(), dw * dh * 0.008)
            val score = effArea * min(55.0, contrastS + 10.0)
            cands.add(
                RawEyeCand(
                    cy = eyC / scaleD, cx = exC / scaleD,
                    rxPx = estRx / scaleD, ryPx = estRy / scaleD,
                    rPx = rEst / scaleD, fill = 0.7,
                    coreLum = patchMin, ringLum = locBg[eyC.toInt().coerceIn(0, dh - 1) * dw + exC.toInt().coerceIn(0, dw - 1)].toDouble(),
                    contrast = contrastS, chroma = scChSum / bCnt,
                    hlDy = -0.35, hlDx = -0.30, score = score,
                    kind = "dark_mask", pCy = pY / scaleD, pCx = pX / scaleD
                )
            )
        }

        if (cands.size < 2) return emptyList()
        val ow = dw / scaleD
        var bestPair: Pair<RawEyeCand, RawEyeCand>? = null
        var bestP = -1.0
        for (i in cands.indices) {
            for (j in i + 1 until cands.size) {
                val a = cands[i]; val b = cands[j]
                val dx = abs(a.cx - b.cx); val dy = abs(a.cy - b.cy)
                if (dx < ow * 0.25 || dx > ow * 0.72 || dy > dx * 0.20) continue
                if (min(a.cx, b.cx) > ow * 0.45 || max(a.cx, b.cx) < ow * 0.55) continue
                val rr = min(a.rPx, b.rPx) / max(a.rPx, b.rPx)
                if (rr < 0.35) continue
                val ps = (a.score + b.score) * (1.0 - 0.5 * dy / max(1.0, dx))
                if (ps > bestP) {
                    bestP = ps; bestPair = a to b
                }
            }
        }
        return bestPair?.let { listOf(it.first, it.second) } ?: emptyList()
    }

    /**
     * 多尺度双瞳解剖级定位：
     * - 低分原图自动在 360px+ 高清副本上探测，避免小瞳孔漏检；
     * - 测量瞳核内部高光 (`hasInnerGlint`) 与眼周棕褐眼睑占比 (`brownFrac`, `warmLidRgb`)；
     * - 亮毛瞳孔未命中时自动回退至暗黑面具双目探测 (`detectDarkMaskEyePair`, 如三花猫)。
     */
    private fun detectHighResEyePair(wb: RgbPlanes, origPx: IntArray, w: Int, h: Int, fgMask: BooleanArray?): List<RawEyeCand> {
        val wbPx = IntArray(w * h) { i ->
            val a = Color.alpha(origPx[i])
            if (a < 128) origPx[i] else Color.argb(
                a,
                wb.r[i].roundToInt().coerceIn(0, 255),
                wb.g[i].roundToInt().coerceIn(0, 255),
                wb.b[i].roundToInt().coerceIn(0, 255)
            )
        }
        val scale = max(1f, 360f / min(w, h))
        val dw = max(w, (w * scale).roundToInt())
        val dh = max(h, (h * scale).roundToInt())
        val scaleD = dw.toDouble() / w
        val detPx: IntArray
        val detFg: BooleanArray?
        if (dw != w || dh != h) {
            val tmpBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            tmpBmp.setPixels(wbPx, 0, w, 0, 0, w, h)
            val upBmp = Bitmap.createScaledBitmap(tmpBmp, dw, dh, true)
            detPx = IntArray(dw * dh)
            upBmp.getPixels(detPx, 0, dw, 0, 0, dw, dh)
            tmpBmp.recycle(); upBmp.recycle()
            detFg = fgMask?.let { srcMask ->
                BooleanArray(dw * dh) { i ->
                    val rr = ((i / dw) / scaleD).roundToInt().coerceIn(0, h - 1)
                    val cc = ((i % dw) / scaleD).roundToInt().coerceIn(0, w - 1)
                    srcMask[rr * w + cc]
                }
            }
        } else {
            detPx = wbPx
            detFg = fgMask
        }

        val dn = dw * dh
        val lum = FloatArray(dn)
        val chroma = FloatArray(dn)
        val fg = BooleanArray(dn) { i -> (detFg == null || detFg[i]) && Color.alpha(detPx[i]) >= 128 }
        var fgArea = 0
        var fgY0 = dh; var fgY1 = -1; var fgX0 = dw; var fgX1 = -1
        for (r in 0 until dh) {
            for (c in 0 until dw) {
                val i = r * dw + c
                val col = detPx[i]
                val rv = Color.red(col).toFloat(); val gv = Color.green(col).toFloat(); val bv = Color.blue(col).toFloat()
                lum[i] = 0.299f * rv + 0.587f * gv + 0.114f * bv
                chroma[i] = max(rv, max(gv, bv)) - min(rv, min(gv, bv))
                if (fg[i]) {
                    fgArea++
                    if (r < fgY0) fgY0 = r; if (r > fgY1) fgY1 = r
                    if (c < fgX0) fgX0 = c; if (c > fgX1) fgX1 = c
                }
            }
        }
        if (fgArea < 64 || fgY1 <= fgY0) return emptyList()
        val fgH = max(1.0, (fgY1 - fgY0 + 1).toDouble())

        val meanSm = computeLocalMeanMask(lum, fg, dw, dh, max(9, (min(dh, dw) * 0.06f).toInt()))
        val meanLg = computeLocalMeanMask(lum, fg, dw, dh, max(18, (min(dh, dw) * 0.13f).toInt()))

        val candMask = BooleanArray(dn)
        for (i in 0 until dn) {
            if (!fg[i] || lum[i] >= 78f || chroma[i] >= 46f) continue
            val localRef = max(meanSm[i], meanLg[i])
            if (localRef - lum[i] >= 34f) candMask[i] = true
        }

        val visited = BooleanArray(dn)
        val queue = IntArray(dn)
        val cands = ArrayList<RawEyeCand>()
        val minArea = max(14, (dn * 0.00010).toInt())
        val maxArea = (dn * 0.045).toInt()

        for (start in 0 until dn) {
            if (!candMask[start] || visited[start]) continue
            var head = 0; var tail = 0
            visited[start] = true; queue[tail++] = start
            while (head < tail) {
                val cur = queue[head++]
                val cr = cur / dw; val cc = cur % dw
                for (dr in -1..1) {
                    val nr = cr + dr
                    if (nr !in 0 until dh) continue
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nc = cc + dc
                        if (nc in 0 until dw) {
                            val ni = nr * dw + nc
                            if (candMask[ni] && !visited[ni]) {
                                visited[ni] = true; queue[tail++] = ni
                            }
                        }
                    }
                }
            }
            val area = tail
            if (area !in minArea..maxArea) continue
            var r0 = dh; var r1 = -1; var c0 = dw; var c1 = -1
            var sumY = 0.0; var sumX = 0.0
            var sumLum = 0.0; var minLumVal = 255.0; var sumChroma = 0.0
            for (k in 0 until area) {
                val pos = queue[k]; val pr = pos / dw; val pc = pos % dw
                if (pr < r0) r0 = pr; if (pr > r1) r1 = pr
                if (pc < c0) c0 = pc; if (pc > c1) c1 = pc
                sumY += pr; sumX += pc
                sumLum += lum[pos]; if (lum[pos] < minLumVal) minLumVal = lum[pos].toDouble()
                sumChroma += chroma[pos]
            }
            if (r0 <= (dh * 0.04).toInt() || r1 >= (dh * 0.96).toInt() || c0 <= (dw * 0.04).toInt() || c1 >= (dw * 0.96).toInt()) continue
            val bh = r1 - r0 + 1; val bw = c1 - c0 + 1
            if (max(bh, bw).toDouble() / max(1, min(bh, bw)) > 2.35) continue
            val fill = area.toDouble() / max(1, bh * bw)
            if (fill < 0.43) continue
            val cy = sumY / area; val cx = sumX / area
            if ((cy - fgY0) / fgH > 0.72) continue
            val coreLum = sumLum / area; val coreChroma = sumChroma / area
            if (coreLum > 68.0 || minLumVal > 46.0 || coreChroma > 40.0) continue

            val padR = max(5, (max(bh, bw) * 0.90).toInt())
            val ry0 = max(0, r0 - padR); val ry1 = min(dh - 1, r1 + padR)
            val rx0 = max(0, c0 - padR); val rx1 = min(dw - 1, c1 + padR)

            fun wingBright(yr0: Int, yr1: Int, xc0: Int, xc1: Int): Boolean {
                var sum = 0.0; var cnt = 0
                for (rr in yr0..yr1) {
                    for (cc in xc0..xc1) {
                        val idx = rr * dw + cc
                        if (fg[idx]) { sum += lum[idx]; cnt++ }
                    }
                }
                return cnt > 0 && (sum / cnt) >= coreLum + 32.0
            }
            var sidesBright = 0
            if (r0 > ry0 && wingBright(ry0, r0 - 1, c0, c1)) sidesBright++
            if (ry1 > r1 && wingBright(r1 + 1, ry1, c0, c1)) sidesBright++
            if (c0 > rx0 && wingBright(r0, r1, rx0, c0 - 1)) sidesBright++
            if (rx1 > c1 && wingBright(r0, r1, c1 + 1, rx1)) sidesBright++
            if (sidesBright < 3) continue

            val ringList = FloatArray((ry1 - ry0 + 1) * (rx1 - rx0 + 1))
            var ringCnt = 0; var ringLumSum = 0.0; var ringRSum = 0.0; var ringBSum = 0.0
            for (rr in ry0..ry1) {
                for (cc in rx0..rx1) {
                    if (rr in r0..r1 && cc in c0..c1) continue
                    val idx = rr * dw + cc
                    if (!fg[idx]) continue
                    val lv = lum[idx]
                    ringList[ringCnt++] = lv
                    ringLumSum += lv
                    val col = detPx[idx]
                    ringRSum += Color.red(col); ringBSum += Color.blue(col)
                }
            }
            if (ringCnt < 16) continue
            val ringLum = ringLumSum / ringCnt
            val ringP80 = percentileFloat(ringList.copyOf(ringCnt), 0.80f).toDouble()
            val contrast = max(ringLum - coreLum, (ringP80 - coreLum) * 0.85)
            if (ringLum < 78.0 || contrast < 44.0) continue
            val ringBlueRatio = ringBSum / max(1.0, ringRSum)
            if (ringLum < 118.0 && ringBlueRatio < 0.50) continue

            // 严格在瞳孔核心内接椭圆 (dn <= 0.68) 检测真实高光点，防止误把矩形边角白毛当成眼神光
            val rxPx = bw * 0.5
            val ryPx = bh * 0.5
            var maxIn = -1.0; var minIn = 255.0; var hlR = r0; var hlC = c0
            for (rr in r0..r1) {
                for (cc in c0..c1) {
                    val dnIn = hypot((rr - cy) / max(1.0, ryPx), (cc - cx) / max(1.0, rxPx))
                    if (dnIn <= 0.68) {
                        val lv = lum[rr * dw + cc].toDouble()
                        if (lv > maxIn) { maxIn = lv; hlR = rr; hlC = cc }
                        if (lv < minIn) minIn = lv
                    }
                }
            }
            if (maxIn < 0.0) {
                for (rr in r0..r1) {
                    for (cc in c0..c1) {
                        val lv = lum[rr * dw + cc].toDouble()
                        if (lv > maxIn) { maxIn = lv; hlR = rr; hlC = cc }
                        if (lv < minIn) minIn = lv
                    }
                }
            }
            val hasInnerGlint = (maxIn - minIn) >= 34.0 && maxIn >= max(52.0, minIn * 2.5)
            val hlDy = (hlR - cy) / max(1.0, ryPx)
            val hlDx = (hlC - cx) / max(1.0, rxPx)

            // 统计眼眶紧邻环 (0.88..1.65) 的暖棕眼线比例与典型色调
            val maxLidN = (ry1 - ry0 + 1) * (rx1 - rx0 + 1)
            val bRList = FloatArray(maxLidN); val bGList = FloatArray(maxLidN); val bBList = FloatArray(maxLidN)
            var lidTot = 0; var warmBCnt = 0
            for (rr in ry0..ry1) {
                for (cc in rx0..rx1) {
                    val dnS = hypot((rr - cy) / max(1.0, ryPx), (cc - cx) / max(1.0, rxPx))
                    if (dnS !in 0.88..1.65) continue
                    val idx = rr * dw + cc
                    if (!fg[idx]) continue
                    lidTot++
                    val col = detPx[idx]
                    val cr = Color.red(col); val cg = Color.green(col); val cb = Color.blue(col)
                    if (lum[idx] < 165f && (cr - cb) >= 10) {
                        bRList[warmBCnt] = cr.toFloat()
                        bGList[warmBCnt] = cg.toFloat()
                        bBList[warmBCnt] = cb.toFloat()
                        warmBCnt++
                    }
                }
            }
            val brownFrac = if (lidTot > 0) warmBCnt.toDouble() / lidTot else 0.0
            val warmLidRgb = if (warmBCnt > 0) intArrayOf(
                percentileFloat(bRList.copyOf(warmBCnt), 0.5f).roundToInt(),
                percentileFloat(bGList.copyOf(warmBCnt), 0.5f).roundToInt(),
                percentileFloat(bBList.copyOf(warmBCnt), 0.5f).roundToInt()
            ) else null

            val rPx = sqrt(area / kotlin.math.PI)
            val score = contrast * sqrt(sqrt(area.toDouble())) * (1.0 - coreChroma / 70.0) * (if (hasInnerGlint) 1.28 else 1.0)
            cands.add(
                RawEyeCand(
                    cy = cy / scaleD,
                    cx = cx / scaleD,
                    rxPx = rxPx / scaleD,
                    ryPx = ryPx / scaleD,
                    rPx = rPx / scaleD,
                    fill = fill,
                    coreLum = coreLum,
                    ringLum = ringLum,
                    contrast = contrast,
                    chroma = coreChroma,
                    hlDy = hlDy,
                    hlDx = hlDx,
                    score = score,
                    kind = "bright_ring",
                    hasInnerGlint = hasInnerGlint,
                    brownFrac = brownFrac,
                    warmLidRgb = warmLidRgb
                )
            )
        }

        val wDouble = w.toDouble()
        val hDouble = h.toDouble()
        if (cands.isNotEmpty()) {
            var bestPair: Pair<RawEyeCand, RawEyeCand>? = null
            var bestPairScore = -1.0
            for (i in cands.indices) {
                for (j in i + 1 until cands.size) {
                    val a = cands[i]; val b = cands[j]
                    val dx = abs(a.cx - b.cx)
                    val dy = abs(a.cy - b.cy)
                    val dist = hypot(dx, dy)
                    val avgR = 0.5 * (a.rPx + b.rPx)
                    if (dx < max(avgR * 1.4, wDouble * 0.04)) continue
                    if (dy > hDouble * 0.25 || (dx >= wDouble * 0.20 && dy > dx * 0.65) || dy > dx * 1.65) continue
                    if (dist < avgR * 2.2 || dist > min(wDouble * 0.72, avgR * 26.0)) continue
                    val rRatio = min(a.rPx, b.rPx) / max(a.rPx, b.rPx)
                    if (rRatio < 0.45) continue
                    if (abs(a.ringLum - b.ringLum) > 85.0) continue
                    val alignBonus = 1.0 - 0.35 * (dy / max(1.0, dx))
                    val sizeBonus = 0.5 + 0.5 * rRatio
                    val pScore = (a.score + b.score) * alignBonus * sizeBonus
                    if (pScore > bestPairScore) {
                        bestPairScore = pScore
                        bestPair = a to b
                    }
                }
            }
            if (bestPair != null) return listOf(bestPair.first, bestPair.second)
        }

        // Fallback: 暗黑面具猫（如三花猫黑斑中的眼白+瞳孔配对探测）
        val dmEyes = detectDarkMaskEyePair(lum, chroma, dw, dh, scaleD, fg)
        if (dmEyes.isNotEmpty()) return dmEyes

        if (cands.isNotEmpty()) {
            val top = cands.maxByOrNull { it.score } ?: return emptyList()
            return if (top.cy / hDouble >= 0.24 && top.ringLum >= 150.0 && top.contrast >= 90.0 && top.fill >= 0.58 && top.chroma <= 18.0) {
                listOf(top)
            } else emptyList()
        }
        return emptyList()
    }

    private fun unifyFrontalEyePair(eyes: MutableList<GridEye>): Boolean {
        if (eyes.size != 2) return false
        val a = eyes[0]; val b = eyes[1]
        val dx = abs(a.gx - b.gx)
        val dy = abs(a.gy - b.gy)
        if (dx > 1.0 && dy / dx < 0.22) {
            val meanRx = 0.5 * (a.rx + b.rx)
            val meanRy = 0.5 * (a.ry + b.ry)
            val meanR = 0.5 * (a.rGrid + b.rGrid)
            a.rx = meanRx; b.rx = meanRx
            a.ry = meanRy; b.ry = meanRy
            a.rGrid = meanR; b.rGrid = meanR
            if (dy < 1.35) {
                val meanGy = 0.5 * (a.gy + b.gy)
                a.gy = meanGy; b.gy = meanGy
                if (a.kind == "dark_mask" && b.kind == "dark_mask") {
                    val meanPgy = 0.5 * (a.pGy + b.pGy)
                    a.pGy = meanPgy; b.pGy = meanPgy
                }
            }
            return true
        }
        return false
    }

    private fun clearStrayPupilBlack(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        gy: Double,
        gx: Double,
        keepPts: Set<Pair<Int, Int>>,
        radCells: Double,
        chosenPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val r0 = max(0, floor(gy - radCells).toInt())
        val r1 = min(h - 1, ceil(gy + radCells).toInt())
        val c0 = max(0, floor(gx - radCells).toInt())
        val c1 = min(w - 1, ceil(gx + radCells).toInt())
        for (pr in r0..r1) {
            for (pc in c0..c1) {
                if ((pr to pc) in keepPts) continue
                val pos = pr * w + pc
                if (!mask[pos]) continue
                val curCode = gridCodes[pos] ?: continue
                val curLum = paletteRepo.findByMardCode(curCode)?.luminance ?: 200.0
                if (curLum < 62.0) {
                    val raw = rawCellRgb[pos]
                    val rr = Color.red(raw); val gg = Color.green(raw); val bb = Color.blue(raw)
                    val rLum = 0.299 * rr + 0.587 * gg + 0.114 * bb
                    gridCodes[pos] = if (rLum >= 78.0) {
                        pickNearestCode(rr, gg, bb, chosenPal, emptySet())
                    } else {
                        pickNearestCode(115, 108, 102, chosenPal, emptySet())
                    }
                }
            }
        }
    }

    /**
     * 解剖级萌眼渲染 v1.3.2：
     * - #01/#02 低格侧脸对：先清理眼窝旁溢出杂黑点杜绝蛇形/L形畸变，再按真实内芯高光判定仅较大近眸保留高光；
     * - #04 正脸对称双眸：对齐同行等宽黑瞳并利用全色盘暖棕在眼上下+眼角完整勾勒；
     * - #03 特写圆瞳：回归纯净圆瞳+右上/左上高光，叠加真图上眼皮棕黑勾勒与柔和下眼眶影；
     * - #05 暗斑面具双眸：护住「实心黑色瞳孔 + 连续米白类棕黑眼白 + 完整黑色眼皮描边」。
     */
    private fun stampCrispSparklingEyes(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        sampledRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        eyes: List<GridEye>,
        isFrontal: Boolean,
        chosenPal: List<PaletteColor>,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val maxRInPair = eyes.maxOfOrNull { max(it.rx, it.ry) } ?: 0.0
        val riceScleraCode = pickNearestCode(168, 162, 150, subPal, emptySet())

        for (e in eyes) {
            val gy = e.gy; val gx = e.gx; val rx = e.rx; val ry = e.ry

            if (e.kind == "dark_mask") {
                val rxE = 2.65
                val ryE = 2.05
                val gyAdj = gy - 0.60
                val pgyAdj = e.pGy - 0.55
                val r0 = max(0, floor(gyAdj - ryE - 0.5).toInt())
                val r1 = min(h - 1, ceil(gyAdj + ryE + 0.5).toInt())
                val c0 = max(0, floor(gx - rxE - 0.5).toInt())
                val c1 = min(w - 1, ceil(gx + rxE + 0.5).toInt())

                val pgxClamped = e.pGx.coerceIn(gx - 0.65, gx + 0.65)
                val pgyClamped = pgyAdj.coerceIn(gyAdj - 0.20, gyAdj + 0.20)
                val pR0 = (pgyClamped - 1.0).roundToInt()
                val pC0 = (pgxClamped - 0.5).roundToInt()
                val pupilCells = HashSet<Pair<Int, Int>>()
                for (dr in 0 until 3) {
                    for (dc in 0 until 2) {
                        val pr = pR0 + dr; val pc = pC0 + dc
                        if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) {
                            pupilCells.add(pr to pc)
                        }
                    }
                }

                val scleraCells = HashSet<Pair<Int, Int>>()
                for (pr in r0..r1) {
                    for (pc in c0..c1) {
                        if ((pr to pc) in pupilCells) continue
                        val pos = pr * w + pc
                        if (!mask[pos]) continue
                        val dEye = hypot((pr + 0.5 - gyAdj) / ryE, (pc + 0.5 - gx) / rxE)
                        if (dEye <= 0.94) {
                            val col = sampledRgb[pos]
                            val sr = Color.red(col); val sg = Color.green(col); val sb = Color.blue(col)
                            val sLum = 0.299 * sr + 0.587 * sg + 0.114 * sb
                            val isBrightWhite = sLum >= 182.0
                            val isVividOrange = pr < gyAdj - 0.8 && (sr - sb) >= 34 && sLum >= 100.0
                            if (!isBrightWhite && !isVividOrange) {
                                scleraCells.add(pr to pc)
                            }
                        }
                    }
                }

                for ((sr, sc) in scleraCells) gridCodes[sr * w + sc] = riceScleraCode
                for ((pr, pc) in pupilCells) gridCodes[pr * w + pc] = "H7"

                val eyeBody = pupilCells + scleraCells
                for ((sr, sc) in eyeBody) {
                    for ((ndr, ndc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = sr + ndr; val nc = sc + ndc
                        if (nr in 0 until h && nc in 0 until w && (nr to nc) !in eyeBody && mask[nr * w + nc]) {
                            val curCode = gridCodes[nr * w + nc] ?: continue
                            val curL = paletteRepo.findByMardCode(curCode)?.luminance ?: 128.0
                            if ((nr < sr && curL < 178.0) || curL < 130.0) {
                                gridCodes[nr * w + nc] = "H7"
                            }
                        }
                    }
                }
                continue
            }

            if (rx < 1.15 && ry < 1.15) {
                if (isFrontal) {
                    val rc = (gy - 0.5).roundToInt()
                    val wCells = if (rx >= 0.52) 2 else 1
                    val hCells = if (ry < 0.86) 1 else 2
                    val cc0 = (gx - wCells * 0.5).roundToInt()
                    val pts = HashSet<Pair<Int, Int>>()
                    for (dr in 0 until hCells) {
                        for (dc in 0 until wCells) {
                            val pr = rc + dr; val pc = cc0 + dc
                            if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) {
                                pts.add(pr to pc)
                            }
                        }
                    }
                    clearStrayPupilBlack(gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, max(1.6, max(rx, ry) + 0.8), chosenPal, paletteRepo)
                    for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"

                    val baseB = e.warmLidRgb
                    if (e.brownFrac >= 0.45 && baseB != null && pts.isNotEmpty()) {
                        val lidR = (baseB[0] * 0.82 + 24).roundToInt().coerceIn(90, 165)
                        val lidG = (baseB[1] * 0.78 + 16).roundToInt().coerceIn(75, 145)
                        val lidB = (baseB[2] * 0.72 + 12).roundToInt().coerceIn(55, 125)
                        val lidCode = pickNearestCode(lidR, lidG, lidB, subPal, emptySet())
                        val topLidCode = pickNearestCode(
                            (lidR * 0.78 + 185 * 0.22).roundToInt().coerceIn(0, 255),
                            (lidG * 0.72 + 150 * 0.28).roundToInt().coerceIn(0, 255),
                            (lidB * 0.65 + 115 * 0.35).roundToInt().coerceIn(0, 255),
                            subPal, emptySet()
                        )
                        val botLidCode = pickNearestCode(
                            (lidR * 0.58 + 205 * 0.42).roundToInt().coerceIn(0, 255),
                            (lidG * 0.55 + 178 * 0.45).roundToInt().coerceIn(0, 255),
                            (lidB * 0.50 + 145 * 0.50).roundToInt().coerceIn(0, 255),
                            subPal, emptySet()
                        )
                        val minR = pts.minOf { it.first }; val maxR = pts.maxOf { it.first }
                        val minC = pts.minOf { it.second }; val maxC = pts.maxOf { it.second }
                        fun paintLid(br: Int, bc: Int, code: String, minLum: Double) {
                            if (br !in 0 until h || bc !in 0 until w || (br to bc) in pts || !mask[br * w + bc]) return
                            val lum = paletteRepo.findByMardCode(gridCodes[br * w + bc])?.luminance ?: 240.0
                            if (lum >= minLum) gridCodes[br * w + bc] = code
                        }
                        paintLid(minR, minC - 1, lidCode, 105.0)
                        paintLid(minR, maxC + 1, lidCode, 105.0)
                        for (ccL in minC..maxC) {
                            paintLid(minR - 1, ccL, topLidCode, 90.0)
                            paintLid(maxR + 1, ccL, botLidCode, 48.0)
                        }
                    }
                } else {
                    val isFar = eyes.size == 2 && max(rx, ry) < maxRInPair * 0.88 && max(rx, ry) < 0.85
                    val rc = (gy - 0.5).roundToInt()
                    val cc = (gx - 0.5).roundToInt()
                    val pts = HashSet<Pair<Int, Int>>()
                    if (isFar) {
                        val rawPts = if (ry >= 0.70 && rx >= 0.78) {
                            listOf(rc to cc, (rc + 1) to cc)
                        } else {
                            listOf((gy - 0.3).roundToInt() to (gx - 0.3).roundToInt())
                        }
                        for ((pr, pc) in rawPts) {
                            if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) pts.add(pr to pc)
                        }
                        clearStrayPupilBlack(gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, 1.55, chosenPal, paletteRepo)
                        for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"
                    } else {
                        for (dr in 0..1) {
                            for (dc in 0..1) {
                                val pr = rc + dr; val pc = cc + dc
                                if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) pts.add(pr to pc)
                            }
                        }
                        clearStrayPupilBlack(gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, 1.75, chosenPal, paletteRepo)
                        for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"
                        if (e.hasInnerGlint && max(rx, ry) >= 0.90 && pts.size == 4) {
                            val tlR = pts.minOf { it.first }
                            val tlC = pts.minOf { it.second }
                            val hr = tlR
                            val hc = tlC + (if (e.hlDx > 0.0) 1 else 0)
                            gridCodes[hr * w + hc] = "H1"
                            val lidC = pickNearestCode(125, 102, 90, chosenPal, emptySet())
                            for ((lr, lc) in arrayOf((hr - 1) to hc, hr to (if (hc == tlC) tlC - 1 else tlC + 2))) {
                                if (lr in 0 until h && lc in 0 until w && (lr to lc) !in pts && mask[lr * w + lc]) {
                                    val lum = paletteRepo.findByMardCode(gridCodes[lr * w + lc])?.luminance ?: 240.0
                                    if (lum > 140.0) gridCodes[lr * w + lc] = lidC
                                }
                            }
                        }
                    }
                }
            } else {
                // #03 特写圆瞳：还原圆润可爱黑瞳+顶部高光，并在眼眶上弧与暗下缘保留温润暖棕眼皮阴影
                val wRad = min(3.2, rx * 0.90)
                val hRad = min(3.1, ry * 0.88)
                val r0 = max(0, floor(gy - hRad - 1.2).toInt())
                val r1 = min(h - 1, ceil(gy + hRad + 1.2).toInt())
                val c0 = max(0, floor(gx - wRad - 1.2).toInt())
                val c1 = min(w - 1, ceil(gx + wRad + 1.2).toInt())
                val corePts = HashSet<Pair<Int, Int>>()
                for (pr in r0..r1) {
                    for (pc in c0..c1) {
                        val pos = pr * w + pc
                        if (!mask[pos]) continue
                        val dn = sqrt(((pr - gy) / max(1.0, hRad)).pow(2.0) + ((pc - gx) / max(1.0, wRad)).pow(2.0))
                        if (dn <= 0.94) {
                            gridCodes[pos] = "H7"
                            corePts.add(pr to pc)
                        } else if (dn <= 1.24) {
                            val sCol = sampledRgb[pos]
                            val sr = Color.red(sCol); val sg = Color.green(sCol); val sb = Color.blue(sCol)
                            val sLum = 0.299 * sr + 0.587 * sg + 0.114 * sb
                            if (pr <= gy - 0.15) {
                                val lr = (sr * 0.68).roundToInt().coerceIn(35, 255)
                                val lg = (sg * 0.62).roundToInt().coerceIn(26, 255)
                                val lb = (sb * 0.58).roundToInt().coerceIn(22, 255)
                                gridCodes[pos] = pickNearestCode(lr, lg, lb, chosenPal, emptySet())
                            } else if (sLum < 145.0) {
                                val rr = (sr * 0.82).roundToInt().coerceIn(45, 255)
                                val rg = (sg * 0.78).roundToInt().coerceIn(36, 255)
                                val rb = (sb * 0.75).roundToInt().coerceIn(30, 255)
                                gridCodes[pos] = pickNearestCode(rr, rg, rb, chosenPal, emptySet())
                            }
                        }
                    }
                }
                if (corePts.size >= 5) {
                    val hr = (gy - max(1.0, hRad * 0.42)).roundToInt()
                    val hc = (gx - max(0.8, wRad * 0.25)).roundToInt()
                    if ((hr to hc) in corePts) {
                        gridCodes[hr * w + hc] = "H1"
                    } else {
                        val fb = corePts.minByOrNull { abs(it.first - (gy - hRad * 0.35)) + abs(it.second - (gx - wRad * 0.25)) }
                        if (fb != null) gridCodes[fb.first * w + fb.second] = "H1"
                    }
                }
            }
        }
    }

    private fun kuwaharaSmoothRgb(px: IntArray, w: Int, h: Int, radius: Int = 1, blend: Float = 0.38f): IntArray {
        val n = w * h
        val rArr = FloatArray(n)
        val gArr = FloatArray(n)
        val bArr = FloatArray(n)
        val lum = FloatArray(n)
        for (i in 0 until n) {
            val col = px[i]
            val rv = Color.red(col).toFloat()
            val gv = Color.green(col).toFloat()
            val bv = Color.blue(col).toFloat()
            rArr[i] = rv; gArr[i] = gv; bArr[i] = bv
            lum[i] = 0.299f * rv + 0.587f * gv + 0.114f * bv
        }
        val out = IntArray(n)
        val sz = radius + 1
        val invArea = 1f / (sz * sz)
        val qOffsets = arrayOf(
            intArrayOf(-radius, -radius),
            intArrayOf(-radius, 0),
            intArrayOf(0, -radius),
            intArrayOf(0, 0)
        )
        for (r in 0 until h) {
            for (c in 0 until w) {
                val idx = r * w + c
                val alpha = Color.alpha(px[idx])
                if (alpha < 128) {
                    out[idx] = px[idx]
                    continue
                }
                var bestVar = Float.MAX_VALUE
                var bestR = rArr[idx]
                var bestG = gArr[idx]
                var bestB = bArr[idx]
                for (q in qOffsets) {
                    var sr = 0f; var sg = 0f; var sb = 0f
                    var sl = 0f; var sl2 = 0f
                    val y0 = r + q[0]
                    val x0 = c + q[1]
                    for (dy in 0 until sz) {
                        val yy = (y0 + dy).coerceIn(0, h - 1) * w
                        for (dx in 0 until sz) {
                            val xx = (x0 + dx).coerceIn(0, w - 1)
                            val p = yy + xx
                            sr += rArr[p]; sg += gArr[p]; sb += bArr[p]
                            val lv = lum[p]
                            sl += lv; sl2 += lv * lv
                        }
                    }
                    val ml = sl * invArea
                    val v = max(0f, sl2 * invArea - ml * ml)
                    if (v < bestVar) {
                        bestVar = v
                        bestR = sr * invArea
                        bestG = sg * invArea
                        bestB = sb * invArea
                    }
                }
                val edgeDamp = (1f - sqrt(bestVar) / 36f).coerceIn(0.20f, 1f) * blend
                val fr = (bestR * edgeDamp + rArr[idx] * (1f - edgeDamp)).roundToInt().coerceIn(0, 255)
                val fg = (bestG * edgeDamp + gArr[idx] * (1f - edgeDamp)).roundToInt().coerceIn(0, 255)
                val fb = (bestB * edgeDamp + bArr[idx] * (1f - edgeDamp)).roundToInt().coerceIn(0, 255)
                out[idx] = Color.argb(alpha, fr, fg, fb)
            }
        }
        return out
    }

    private fun unsharpMaskRgb(px: IntArray, w: Int, h: Int, amount: Float = 0.58f): IntArray {
        val out = IntArray(w * h)
        for (r in 0 until h) {
            for (c in 0 until w) {
                val idx = r * w + c
                val a = Color.alpha(px[idx])
                if (a < 128) { out[idx] = px[idx]; continue }
                var br = 0; var bg = 0; var bb = 0
                for (dr in -1..1) {
                    val rr = (r + dr).coerceIn(0, h - 1) * w
                    for (dc in -1..1) {
                        val cc = (c + dc).coerceIn(0, w - 1)
                        val p = px[rr + cc]
                        val k = if (dr == 0 && dc == 0) 4 else if (dr == 0 || dc == 0) 2 else 1
                        br += Color.red(p) * k
                        bg += Color.green(p) * k
                        bb += Color.blue(p) * k
                    }
                }
                val blurR = br / 16f; val blurG = bg / 16f; val blurB = bb / 16f
                val cr = Color.red(px[idx]); val cg = Color.green(px[idx]); val cb = Color.blue(px[idx])
                val nr = if (abs(cr - blurR) >= 2.5f) (cr + (cr - blurR) * amount).roundToInt().coerceIn(0, 255) else cr
                val ng = if (abs(cg - blurG) >= 2.5f) (cg + (cg - blurG) * amount).roundToInt().coerceIn(0, 255) else cg
                val nb = if (abs(cb - blurB) >= 2.5f) (cb + (cb - blurB) * amount).roundToInt().coerceIn(0, 255) else cb
                out[idx] = Color.argb(a, nr, ng, nb)
            }
        }
        return out
    }

    private fun cleanupIsolatedSpeckles(
        gridCodes: Array<String?>,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository
    ) {
        if (w < 6 || h < 6) return
        val snapshot = gridCodes.copyOf()
        for (r in 1 until h - 1) {
            for (c in 1 until w - 1) {
                val pos = r * w + c
                if (eyeBoost[pos]) continue
                val cur = snapshot[pos] ?: continue
                if (!mask[pos]) continue
                val entry = paletteRepo.findByMardCode(cur) ?: continue
                if (entry.luminance < 76.0 || entry.luminance > 235.0) continue

                val nbrs = arrayOf(
                    snapshot[(r - 1) * w + c],
                    snapshot[(r + 1) * w + c],
                    snapshot[r * w + (c - 1)],
                    snapshot[r * w + (c + 1)]
                )
                if (nbrs.any { it == cur || it == null }) continue
                val counts = HashMap<String, Int>(4)
                for (n in nbrs) {
                    if (n != null) counts[n] = (counts[n] ?: 0) + 1
                }
                val best = counts.maxByOrNull { it.value } ?: continue
                if (best.value >= 3) {
                    gridCodes[pos] = best.key
                }
            }
        }
    }

    // 预计算 sRGB <-> 线性光查找表，避免暗部与亮部平均时发灰发泥
    private val srgbToLin = DoubleArray(256) { v -> (v / 255.0).pow(2.2) }

    private fun linearAvgToRgb(sumLinR: Double, sumLinG: Double, sumLinB: Double, count: Int): Int {
        val inv = 1.0 / max(1, count)
        val r = ((sumLinR * inv).coerceIn(0.0, 1.0).pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
        val g = ((sumLinG * inv).coerceIn(0.0, 1.0).pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
        val b = ((sumLinB * inv).coerceIn(0.0, 1.0).pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private class CellAccumulator {
        var sumR = 0.0; var sumG = 0.0; var sumB = 0.0; var cnt = 0
        var darkR = 0.0; var darkG = 0.0; var darkB = 0.0; var darkCnt = 0
        private val rawPixels = ArrayList<Int>(24)

        fun add(argb: Int) {
            rawPixels.add(argb)
            val r = Color.red(argb)
            val g = Color.green(argb)
            val b = Color.blue(argb)
            val lr = srgbToLin[r]; val lg = srgbToLin[g]; val lb = srgbToLin[b]
            sumR += lr; sumG += lg; sumB += lb; cnt++
            val lum = 0.299 * r + 0.587 * g + 0.114 * b
            if (lum < 68.0) {
                darkR += lr; darkG += lg; darkB += lb; darkCnt++
            }
        }

        fun resolveRawAvgRgb(): Int = linearAvgToRgb(sumR, sumG, sumB, cnt)

        fun resolveRgb(
            nearSocket: Boolean = false,
            inLidRing: Boolean = false,
            inCoreClose: Boolean = false,
            isDarkMaskMode: Boolean = false,
            pxPerCell: Double = 6.0
        ): Int {
            val avgRgb = resolveRawAvgRgb()
            if (isDarkMaskMode && nearSocket && rawPixels.isNotEmpty()) {
                var bR = 0.0; var bG = 0.0; var bB = 0.0; var bCnt = 0
                var jR = 0.0; var jG = 0.0; var jB = 0.0; var jCnt = 0
                for (p in rawPixels) {
                    val r = Color.red(p); val g = Color.green(p); val b = Color.blue(p)
                    val l = 0.299 * r + 0.587 * g + 0.114 * b
                    if (l >= 62.0) {
                        bR += srgbToLin[r]; bG += srgbToLin[g]; bB += srgbToLin[b]; bCnt++
                    } else if (l <= 28.0) {
                        jR += srgbToLin[r]; jG += srgbToLin[g]; jB += srgbToLin[b]; jCnt++
                    }
                }
                if (bCnt >= max(2, (rawPixels.size * 0.35).toInt()) && jCnt < rawPixels.size * 0.58) {
                    return linearAvgToRgb(bR, bG, bB, bCnt)
                } else if (jCnt >= rawPixels.size * 0.58) {
                    return linearAvgToRgb(jR, jG, jB, jCnt)
                }
                return avgRgb
            }

            if (inLidRing && rawPixels.size >= 4) {
                var wbR = 0.0; var wbG = 0.0; var wbB = 0.0; var wbCnt = 0
                for (p in rawPixels) {
                    val r = Color.red(p); val g = Color.green(p); val b = Color.blue(p)
                    val l = 0.299 * r + 0.587 * g + 0.114 * b
                    if (l < 145.0 && (r - b) >= 10) {
                        wbR += srgbToLin[r]; wbG += srgbToLin[g]; wbB += srgbToLin[b]; wbCnt++
                    }
                }
                if (wbCnt >= max(2, (rawPixels.size * 0.28).toInt())) {
                    val wbRgb = linearAvgToRgb(wbR, wbG, wbB, wbCnt)
                    val blendB = min(0.85, 0.50 + wbCnt.toDouble() / rawPixels.size)
                    return Color.rgb(
                        (Color.red(wbRgb) * blendB + Color.red(avgRgb) * (1.0 - blendB)).roundToInt().coerceIn(0, 255),
                        (Color.green(wbRgb) * blendB + Color.green(avgRgb) * (1.0 - blendB)).roundToInt().coerceIn(0, 255),
                        (Color.blue(wbRgb) * blendB + Color.blue(avgRgb) * (1.0 - blendB)).roundToInt().coerceIn(0, 255)
                    )
                }
            }

            if (darkCnt > 0 && (pxPerCell >= 4.2 || inCoreClose)) {
                val avgLum = 0.299 * Color.red(avgRgb) + 0.587 * Color.green(avgRgb) + 0.114 * Color.blue(avgRgb)
                val darkFrac = darkCnt.toDouble() / max(1, cnt)
                val darkRgb = linearAvgToRgb(darkR, darkG, darkB, darkCnt)
                val darkLum = 0.299 * Color.red(darkRgb) + 0.587 * Color.green(darkRgb) + 0.114 * Color.blue(darkRgb)
                if (darkFrac >= 0.25 && (avgLum - darkLum) >= 44.0 && (darkFrac >= 0.36 || inCoreClose)) {
                    return darkRgb
                }
            }
            return avgRgb
        }
    }

    private fun resolveSocketCell(
        acc: CellAccumulator,
        r: Int,
        c: Int,
        cellIdx: Int,
        eyes: List<GridEye>,
        pxPerCell: Double,
        isDarkMaskMode: Boolean,
        outEyeBoost: BooleanArray,
        outRgb: IntArray,
        outRawRgb: IntArray
    ) {
        var nearSocket = false
        var inLidRing = false
        var inCoreClose = false
        for (eg in eyes) {
            val dyN = (r + 0.5 - eg.gy) / max(0.85, eg.ry)
            val dxN = (c + 0.5 - eg.gx) / max(0.85, eg.rx)
            val d2 = dyN * dyN + dxN * dxN
            if (d2 <= 2.6) {
                nearSocket = true
                if (d2 <= 0.72) inCoreClose = true else if (d2 <= 2.10) inLidRing = true
            }
        }
        outEyeBoost[cellIdx] = nearSocket
        outRawRgb[cellIdx] = acc.resolveRawAvgRgb()
        outRgb[cellIdx] = acc.resolveRgb(
            nearSocket = nearSocket,
            inLidRing = inLidRing,
            inCoreClose = inCoreClose,
            isDarkMaskMode = isDarkMaskMode,
            pxPerCell = pxPerCell
        )
    }

    private data class CutoutSegResult(
        val fg: BooleanArray,
        val domBgClusters: List<FloatArray>,
        val sw: Int,
        val sh: Int
    )

    private fun sampleCoverPhoto(
        src: Bitmap,
        tw: Int,
        th: Int,
        suppressGreen: Boolean,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outMask: BooleanArray,
        outEyes: MutableList<GridEye>,
        outEyeBoost: BooleanArray,
        outPxPerCell: DoubleArray,
        outIsFrontal: BooleanArray
    ) {
        val maxHiDim = 512f
        val hiRatio = min(1f, maxHiDim / max(src.width, src.height))
        val ew = max(tw * 2, (src.width * hiRatio).roundToInt().coerceAtLeast(32))
        val eh = max(th * 2, (src.height * hiRatio).roundToInt().coerceAtLeast(32))
        val scaled = Bitmap.createScaledBitmap(src, ew, eh, true)
        val rawPx = IntArray(ew * eh)
        scaled.getPixels(rawPx, 0, ew, 0, 0, ew, eh)
        if (scaled !== src) scaled.recycle()

        val wb = autoWbAndExposure(rawPx, ew, eh, fgMask = null)
        val rawEyes = detectHighResEyePair(wb, rawPx, ew, eh, fgMask = null)

        val pxPerCell = min(ew.toDouble() / tw, eh.toDouble() / th)
        outPxPerCell[0] = pxPerCell

        val cw: Int; val ch: Int; val px: IntArray
        if (pxPerCell >= 4.2) {
            cw = ew; ch = eh
            val enh = finishStudioEnhance(wb, rawPx, ew, eh, fgMask = null, rawEyes = rawEyes, suppressGreen = suppressGreen)
            px = kuwaharaSmoothRgb(enh, cw, ch, radius = if (pxPerCell < 6.5) 1 else 2, blend = 0.38f)
        } else {
            cw = tw * 4; ch = th * 4
            val upBmp = Bitmap.createScaledBitmap(src, cw, ch, true)
            val upRaw = IntArray(cw * ch)
            upBmp.getPixels(upRaw, 0, cw, 0, 0, cw, ch)
            if (upBmp !== src) upBmp.recycle()
            val upWb = autoWbAndExposure(upRaw, cw, ch, fgMask = null)
            val eyesCw = rescaleRawEyes(rawEyes, ew, eh, cw, ch)
            val enhUp = finishStudioEnhance(upWb, upRaw, cw, ch, fgMask = null, rawEyes = eyesCw, suppressGreen = suppressGreen)
            px = unsharpMaskRgb(enhUp, cw, ch, amount = 0.55f)
        }

        val escaleX = tw.toDouble() / ew
        val escaleY = th.toDouble() / eh
        val eminScale = min(escaleX, escaleY)
        for (re in rawEyes) {
            outEyes.add(
                GridEye(
                    gy = re.cy * escaleY,
                    gx = re.cx * escaleX,
                    rx = max(0.35, re.rxPx * escaleX),
                    ry = max(0.35, re.ryPx * escaleY),
                    rGrid = re.rPx * eminScale,
                    hlDy = re.hlDy,
                    hlDx = re.hlDx,
                    ringLum = re.ringLum,
                    kind = re.kind,
                    pGy = re.pCy * escaleY,
                    pGx = re.pCx * escaleX,
                    hasInnerGlint = re.hasInnerGlint,
                    brownFrac = re.brownFrac,
                    warmLidRgb = re.warmLidRgb
                )
            )
        }
        outIsFrontal[0] = unifyFrontalEyePair(outEyes)
        val isDarkMaskMode = outEyes.any { it.kind == "dark_mask" }

        for (r in 0 until th) {
            val sy0 = floor(r.toDouble() * ch / th).toInt().coerceIn(0, ch - 1)
            val sy1 = ceil((r + 1).toDouble() * ch / th).toInt().coerceIn(sy0 + 1, ch)
            for (c in 0 until tw) {
                val sx0 = floor(c.toDouble() * cw / tw).toInt().coerceIn(0, cw - 1)
                val sx1 = ceil((c + 1).toDouble() * cw / tw).toInt().coerceIn(sx0 + 1, cw)
                val acc = CellAccumulator()
                for (sy in sy0 until sy1) {
                    val rowOff = sy * cw
                    for (sx in sx0 until sx1) {
                        acc.add(px[rowOff + sx])
                    }
                }
                val i = r * tw + c
                outMask[i] = true
                resolveSocketCell(acc, r, c, i, outEyes, pxPerCell, isDarkMaskMode, outEyeBoost, outRgb, outRawRgb)
            }
        }
    }

    private fun sampleCutoutSubject(
        src: Bitmap,
        tw: Int,
        th: Int,
        margin: Int,
        suppressGreen: Boolean,
        stripSecondaryBg: Boolean,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outMask: BooleanArray,
        outEyes: MutableList<GridEye>,
        outEyeBoost: BooleanArray,
        outPxPerCell: DoubleArray,
        outIsFrontal: BooleanArray
    ) {
        // 1) 在 220px 工作分辨率执行边界富集测地线前景分割
        val maxSegDim = 220f
        val sRatio = min(1f, maxSegDim / max(src.width, src.height))
        val sw = (src.width * sRatio).roundToInt().coerceAtLeast(16)
        val sh = (src.height * sRatio).roundToInt().coerceAtLeast(16)
        val segBmp = Bitmap.createScaledBitmap(src, sw, sh, true)
        val segPx = IntArray(sw * sh)
        segBmp.getPixels(segPx, 0, sw, 0, 0, sw, sh)
        if (segBmp !== src) segBmp.recycle()

        val seg = segmentCutoutForeground(segPx, sw, sh, stripSecondaryBg = stripSecondaryBg)

        // 2) 在高达 512px 的高清晰源图上执行演播室调色、高分辨率双瞳检测与自适应平滑/锐化
        val maxHiDim = 512f
        val hiRatio = min(1f, maxHiDim / max(src.width, src.height))
        val hw = max(tw * 2, (src.width * hiRatio).roundToInt().coerceAtLeast(sw))
        val hh = max(th * 2, (src.height * hiRatio).roundToInt().coerceAtLeast(sh))
        val hiBmp = Bitmap.createScaledBitmap(src, hw, hh, true)
        val hiRawPx = IntArray(hw * hh)
        hiBmp.getPixels(hiRawPx, 0, hw, 0, 0, hw, hh)
        if (hiBmp !== src) hiBmp.recycle()

        val fgHi = BooleanArray(hw * hh)
        for (r in 0 until hh) {
            val sr = ((r + 0.5f) * sh / hh - 0.5f).coerceIn(0f, (sh - 1).toFloat())
            val r0 = floor(sr).toInt()
            val r1 = min(sh - 1, r0 + 1)
            val fy = sr - r0
            for (c in 0 until hw) {
                val sc = ((c + 0.5f) * sw / hw - 0.5f).coerceIn(0f, (sw - 1).toFloat())
                val c0 = floor(sc).toInt()
                val c1 = min(sw - 1, c0 + 1)
                val fx = sc - c0
                val v00 = if (seg.fg[r0 * sw + c0]) 1f else 0f
                val v01 = if (seg.fg[r0 * sw + c1]) 1f else 0f
                val v10 = if (seg.fg[r1 * sw + c0]) 1f else 0f
                val v11 = if (seg.fg[r1 * sw + c1]) 1f else 0f
                val v = (v00 * (1f - fx) + v01 * fx) * (1f - fy) + (v10 * (1f - fx) + v11 * fx) * fy
                fgHi[r * hw + c] = v >= 0.5f
            }
        }

        val wb = autoWbAndExposure(hiRawPx, hw, hh, fgMask = fgHi)
        val rawEyes = detectHighResEyePair(wb, hiRawPx, hw, hh, fgMask = fgHi)
        val enhPx = finishStudioEnhance(wb, hiRawPx, hw, hh, fgMask = fgHi, rawEyes = rawEyes, suppressGreen = suppressGreen)

        // 3) 边缘背景光晕去污染
        var minX = hw; var maxX = 0; var minY = hh; var maxY = 0
        for (r in 0 until hh) {
            for (c in 0 until hw) {
                if (fgHi[r * hw + c]) {
                    if (c < minX) minX = c
                    if (c > maxX) maxX = c
                    if (r < minY) minY = r
                    if (r > maxY) maxY = r
                }
            }
        }
        if (maxX < minX) {
            sampleCoverPhoto(src, tw, th, suppressGreen, outRgb, outRawRgb, outMask, outEyes, outEyeBoost, outPxPerCell, outIsFrontal)
            return
        }

        val boxW = (maxX - minX + 1).toFloat()
        val boxH = (maxY - minY + 1).toFloat()
        val innerW = max(1, tw - margin * 2).toFloat()
        val innerH = max(1, th - margin * 2).toFloat()
        val fitScale = min(innerW / boxW, innerH / boxH)
        val drawW = boxW * fitScale
        val drawH = boxH * fitScale
        val offX = (tw - drawW) / 2f
        val offY = (th - drawH) / 2f

        val pxPerCell = 1.0 / max(1e-4, fitScale.toDouble())
        outPxPerCell[0] = pxPerCell
        val hiClean = if (pxPerCell >= 4.2) {
            kuwaharaSmoothRgb(enhPx, hw, hh, radius = if (pxPerCell < 6.5) 1 else 2, blend = 0.38f)
        } else {
            unsharpMaskRgb(enhPx, hw, hh, amount = 0.50f)
        }

        val cleanFgHi = fgHi.copyOf()
        if (seg.domBgClusters.isNotEmpty()) {
            val coreHi = morphErode8(fgHi, hw, hh, 3)
            for (i in 0 until hw * hh) {
                if (!fgHi[i] || coreHi[i]) continue
                val col = hiClean[i]
                val lab = PaletteRepository.rgbToLab(Color.red(col), Color.green(col), Color.blue(col))
                var bestD = Float.MAX_VALUE
                for (cl in seg.domBgClusters) {
                    val dl = lab[0].toFloat() - cl[0]
                    val da = (lab[1].toFloat() - cl[1]) * 1.35f
                    val db = (lab[2].toFloat() - cl[2]) * 1.35f
                    val d = sqrt(dl * dl + da * da + db * db)
                    if (d < bestD) bestD = d
                }
                if (bestD <= 22.0f) cleanFgHi[i] = false
            }
        }

        for (re in rawEyes) {
            outEyes.add(
                GridEye(
                    gy = (re.cy - minY) * fitScale + offY,
                    gx = (re.cx - minX) * fitScale + offX,
                    rx = max(0.35, re.rxPx * fitScale),
                    ry = max(0.35, re.ryPx * fitScale),
                    rGrid = re.rPx * fitScale,
                    hlDy = re.hlDy,
                    hlDx = re.hlDx,
                    ringLum = re.ringLum,
                    kind = re.kind,
                    pGy = (re.pCy - minY) * fitScale + offY,
                    pGx = (re.pCx - minX) * fitScale + offX,
                    hasInnerGlint = re.hasInnerGlint,
                    brownFrac = re.brownFrac,
                    warmLidRgb = re.warmLidRgb
                )
            )
        }
        outIsFrontal[0] = unifyFrontalEyePair(outEyes)
        val isDarkMaskMode = outEyes.any { it.kind == "dark_mask" }

        val cellCov = FloatArray(tw * th)
        // 严格预留外描边安全边界 margin，彻底杜绝耳尖或底部轮廓在边缘行被削平截断
        for (r in margin until th - margin) {
            for (c in margin until tw - margin) {
                val srcX0 = floor(((c - offX) / fitScale + minX).toDouble()).toInt().coerceIn(0, hw - 1)
                val srcX1 = ceil(((c + 1f - offX) / fitScale + minX).toDouble()).toInt().coerceIn(srcX0 + 1, hw)
                val srcY0 = floor(((r - offY) / fitScale + minY).toDouble()).toInt().coerceIn(0, hh - 1)
                val srcY1 = ceil(((r + 1f - offY) / fitScale + minY).toDouble()).toInt().coerceIn(srcY0 + 1, hh)
                val accClean = CellAccumulator()
                val accRaw = CellAccumulator()
                var totalCnt = 0
                for (sy in srcY0 until srcY1) {
                    val rowOff = sy * hw
                    for (sx in srcX0 until srcX1) {
                        totalCnt++
                        val idx = rowOff + sx
                        if (fgHi[idx]) {
                            val p = hiClean[idx]
                            accRaw.add(p)
                            if (cleanFgHi[idx]) accClean.add(p)
                        }
                    }
                }
                if (totalCnt <= 0) continue
                val frac = accRaw.cnt.toFloat() / totalCnt
                if (frac < 0.45f) continue
                if (accClean.cnt == 0 && frac < 0.78f) continue
                val chosenAcc = if (accClean.cnt >= max(2, (accRaw.cnt * 0.25f).toInt())) accClean else accRaw

                val cellIdx = r * tw + c
                outMask[cellIdx] = true
                resolveSocketCell(chosenAcc, r, c, cellIdx, outEyes, pxPerCell, isDarkMaskMode, outEyeBoost, outRgb, outRawRgb)
                cellCov[cellIdx] = frac
            }
        }

        // 清理下半轮廓低覆盖率的孤立单格凸起毛刺（顶部 25% 以上保留尖锐猫耳尖）
        val safeTopRow = max(margin, (th * 0.25f).toInt())
        for (r in safeTopRow until th - margin) {
            for (c in margin until tw - margin) {
                val idx = r * tw + c
                if (!outMask[idx] || cellCov[idx] >= 0.62f) continue
                var ortho = 0
                if (r > 0 && outMask[idx - tw]) ortho++
                if (r + 1 < th && outMask[idx + tw]) ortho++
                if (c > 0 && outMask[idx - 1]) ortho++
                if (c + 1 < tw && outMask[idx + 1]) ortho++
                if (ortho <= 1) {
                    outMask[idx] = false
                }
            }
        }
    }

    /**
     * 三模态纯离线前景抠图：
     * 1) 透明底 PNG 直接走 Alpha 通道；
     * 2) 极纯色插画/贴纸背景走边缘统一色阈值漫水填充；
     * 3) 实拍照片走「主背景/边界富集次背景聚类 + 测地线扩散 + 比例自适应形态学 + 多轴凹陷桥接」。
     */
    private fun segmentCutoutForeground(px: IntArray, sw: Int, sh: Int, stripSecondaryBg: Boolean = false): CutoutSegResult {
        val n = sw * sh
        var transparentCnt = 0
        for (i in 0 until n) {
            if (Color.alpha(px[i]) < 128) transparentCnt++
        }
        val fg = BooleanArray(n) { i -> Color.alpha(px[i]) >= 128 }
        if (transparentCnt.toFloat() / n >= 0.04f) {
            return CutoutSegResult(fg, emptyList(), sw, sh)
        }

        // 计算原始与 5x5 高斯平滑 CIE Lab（抑制地板缝隙与高频噪点，避免毛发过糊）
        val rawR = FloatArray(n)
        val rawG = FloatArray(n)
        val rawB = FloatArray(n)
        val labRawL = FloatArray(n)
        val labRawA = FloatArray(n)
        val labRawB = FloatArray(n)
        for (i in 0 until n) {
            val col = px[i]
            val r = Color.red(col)
            val g = Color.green(col)
            val b = Color.blue(col)
            rawR[i] = r.toFloat()
            rawG[i] = g.toFloat()
            rawB[i] = b.toFloat()
            val lab = PaletteRepository.rgbToLab(r, g, b)
            labRawL[i] = lab[0].toFloat()
            labRawA[i] = lab[1].toFloat()
            labRawB[i] = lab[2].toFloat()
        }

        val smR = gaussianSmooth5(rawR, sw, sh)
        val smG = gaussianSmooth5(rawG, sw, sh)
        val smB = gaussianSmooth5(rawB, sw, sh)
        val labL = FloatArray(n)
        val labA = FloatArray(n)
        val labB = FloatArray(n)
        for (i in 0 until n) {
            val lab = PaletteRepository.rgbToLab(
                smR[i].roundToInt().coerceIn(0, 255),
                smG[i].roundToInt().coerceIn(0, 255),
                smB[i].roundToInt().coerceIn(0, 255)
            )
            labL[i] = lab[0].toFloat()
            labA[i] = lab[1].toFloat()
            labB[i] = lab[2].toFloat()
        }

        // 边界环带采样
        val bw = max(2, min(sw, sh) / 36)
        val borderIdxList = IntArray(n)
        var bCount = 0
        for (r in 0 until sh) {
            for (c in 0 until sw) {
                if (r < bw || r >= sh - bw || c < bw || c >= sw - bw) {
                    borderIdxList[bCount++] = r * sw + c
                }
            }
        }
        val borderIndices = borderIdxList.copyOf(bCount)

        // Mode 2: 边界单色均匀性检测（插画/贴纸等纯白或纯色底）
        val bL = FloatArray(bCount) { labL[borderIndices[it]] }
        val bA = FloatArray(bCount) { labA[borderIndices[it]] }
        val bB = FloatArray(bCount) { labB[borderIndices[it]] }
        val medL = percentileFloat(bL, 0.50f)
        val medA = percentileFloat(bA, 0.50f)
        val medB = percentileFloat(bB, 0.50f)
        val singleDists = FloatArray(bCount) { k ->
            val dl = bL[k] - medL
            val da = bA[k] - medA
            val db = bB[k] - medB
            sqrt(dl * dl + da * da + db * db)
        }
        val singleP50 = percentileFloat(singleDists, 0.50f)
        val singleP85 = percentileFloat(singleDists, 0.85f)

        if (singleP85 < 4.5f && singleP50 < 2.2f) {
            val thresh = max(8.0f, singleP85 * 2.2f + 4.0f)
            val bg = BooleanArray(n)
            val q = IntArray(n)
            var qHead = 0
            var qTail = 0
            fun trySeed(idx: Int) {
                if (bg[idx]) return
                val dl = labRawL[idx] - medL
                val da = labRawA[idx] - medA
                val db = labRawB[idx] - medB
                if (dl * dl + da * da + db * db <= thresh * thresh) {
                    bg[idx] = true
                    q[qTail++] = idx
                }
            }
            for (r in 0 until sh) {
                trySeed(r * sw)
                trySeed(r * sw + sw - 1)
            }
            for (c in 0 until sw) {
                trySeed(c)
                trySeed((sh - 1) * sw + c)
            }
            while (qHead < qTail) {
                val cur = q[qHead++]
                val cr = cur / sw
                val cc = cur % sw
                if (cr > 0) trySeed(cur - sw)
                if (cr + 1 < sh) trySeed(cur + sw)
                if (cc > 0) trySeed(cur - 1)
                if (cc + 1 < sw) trySeed(cur + 1)
            }
            val flatFg = BooleanArray(n) { !bg[it] }
            fillInteriorHoles(flatFg, sw, sh)
            keepMainComponents(flatFg, sw, sh, minAbs = 16, minFrac = 0.03f)
            return CutoutSegResult(flatFg, listOf(floatArrayOf(medL, medA, medB)), sw, sh)
        }

        // Mode 3: 边界多簇背景建模
        // 默认收紧同色系背景簇阈值 (chromaD<=10, fullD<=18)，保住纸箱/道具不被误抠；
        // 开启 stripSecondaryBg 时启用「边界-中心富集度」检测，可把猫窝/纸箱一并剥离只留萌宠主体
        val cy0 = (sh * 0.22f).toInt()
        val cy1 = (sh * 0.78f).toInt().coerceAtLeast(cy0 + 1)
        val cx0 = (sw * 0.22f).toInt()
        val cx1 = (sw * 0.78f).toInt().coerceAtLeast(cx0 + 1)
        val centerArea = max(1, (cy1 - cy0) * (cx1 - cx0))

        val clusters = kmeansLabClustersWithFrac(bL, bA, bB, maxK = 5, iters = 10)
        val primary = clusters[0].first
        val domClusters = ArrayList<FloatArray>(4)
        domClusters.add(primary)
        for (k in 1 until clusters.size) {
            if (domClusters.size >= 4) break
            val (cl, bfrac) = clusters[k]
            val chromaD = hypot(cl[1] - primary[1], cl[2] - primary[2])
            val fullD = sqrt(
                (cl[0] - primary[0]) * (cl[0] - primary[0]) +
                    (cl[1] - primary[1]) * (cl[1] - primary[1]) +
                    (cl[2] - primary[2]) * (cl[2] - primary[2])
            )
            var cMatch = 0
            for (r in cy0 until cy1) {
                val rowOff = r * sw
                for (c in cx0 until cx1) {
                    val idx = rowOff + c
                    val dl = labL[idx] - cl[0]
                    val da = labA[idx] - cl[1]
                    val db = labB[idx] - cl[2]
                    if (dl * dl + da * da + db * db <= 256.0f) cMatch++
                }
            }
            val cfrac = cMatch.toFloat() / centerArea
            val enrichment = bfrac / (cfrac + 0.03f)
            if (chromaD <= 10.0f && fullD <= 18.0f) {
                domClusters.add(cl)
            } else if (stripSecondaryBg && ((chromaD <= 18.0f && fullD <= 32.0f) || (bfrac >= 0.09f && enrichment >= 1.65f && cfrac <= 0.16f))) {
                domClusters.add(cl)
            }
        }

        // 对色度 (a, b) 加权 1.35，有助于区分暖色地砖与冷灰白猫颈部阴影
        val dBg = FloatArray(n)
        for (i in 0 until n) {
            val l = labL[i]
            val a = labA[i]
            val b = labB[i]
            var best = Float.MAX_VALUE
            for (cl in domClusters) {
                val dl = l - cl[0]
                val da = (a - cl[1]) * 1.35f
                val db = (b - cl[2]) * 1.35f
                val d = sqrt(dl * dl + da * da + db * db)
                if (d < best) best = d
            }
            dBg[i] = best
        }

        val borderDbg = FloatArray(bCount) { dBg[borderIndices[it]] }
        val borderP70 = percentileFloat(borderDbg, 0.70f)
        val borderP85 = percentileFloat(borderDbg, 0.85f)

        val centerThresh = max(12.0f, borderP70 * 1.4f)
        var centerFg = 0
        for (r in cy0 until cy1) {
            val rowOff = r * sw
            for (c in cx0 until cx1) {
                if (dBg[rowOff + c] > centerThresh) centerFg++
            }
        }
        val centerFgRatio = centerFg.toFloat() / centerArea

        // 满幅特写保护：若主体充满四边，保留整图避免撕裂面部
        if (borderP70 > 18.0f || centerFgRatio < 0.22f) {
            return CutoutSegResult(BooleanArray(n) { true }, emptyList(), sw, sh)
        }

        // 测地线最短路径开销场（梯度屏障 + 局部毛发纹理 + 中心保护）
        val stepCost = FloatArray(n)
        val baseTol = (borderP70 * 1.25f + 2.5f).coerceIn(6.5f, 13.0f)
        val halfW = sw * 0.5f
        val halfH = sh * 0.5f
        for (r in 0 until sh) {
            for (c in 0 until sw) {
                val i = r * sw + c
                val gxL = if (c in 1 until sw - 1) (labL[i + 1] - labL[i - 1]) * 0.5f else 0f
                val gxA = if (c in 1 until sw - 1) (labA[i + 1] - labA[i - 1]) * 0.5f else 0f
                val gxB = if (c in 1 until sw - 1) (labB[i + 1] - labB[i - 1]) * 0.5f else 0f
                val gyL = if (r in 1 until sh - 1) (labL[i + sw] - labL[i - sw]) * 0.5f else 0f
                val gyA = if (r in 1 until sh - 1) (labA[i + sw] - labA[i - sw]) * 0.5f else 0f
                val gyB = if (r in 1 until sh - 1) (labB[i + sw] - labB[i - sw]) * 0.5f else 0f
                val gx = sqrt(gxL * gxL + gxA * gxA + gxB * gxB)
                val gy = sqrt(gyL * gyL + gyA * gyA + gyB * gyB)
                val grad = hypot(gx, gy)

                val tL = labRawL[i] - labL[i]
                val tA = labRawA[i] - labA[i]
                val tB = labRawB[i] - labB[i]
                val tex = sqrt(tL * tL + tA * tA + tB * tB)

                val rad = hypot((c - halfW) / halfW, (r - halfH) / halfH)
                val centerW = (1.0f - rad).coerceIn(0f, 1f)
                val excess = max(0f, dBg[i] - baseTol)
                stepCost[i] = 0.14f +
                    excess * 1.45f +
                    max(0f, grad - 3.5f) * 1.30f +
                    max(0f, tex - 2.8f) * 0.80f +
                    centerW * 0.45f
            }
        }

        val dist = FloatArray(n) { 1e9f }
        val heapIdx = IntArray(n * 4 + 16)
        val heapDist = FloatArray(n * 4 + 16)
        var heapSize = 0
        fun heapPush(idx: Int, d: Float) {
            var pos = ++heapSize
            if (pos >= heapIdx.size) return
            heapIdx[pos] = idx
            heapDist[pos] = d
            while (pos > 1) {
                val parent = pos ushr 1
                if (heapDist[parent] <= heapDist[pos]) break
                val ti = heapIdx[parent]; val td = heapDist[parent]
                heapIdx[parent] = heapIdx[pos]; heapDist[parent] = heapDist[pos]
                heapIdx[pos] = ti; heapDist[pos] = td
                pos = parent
            }
        }
        fun heapPop(): Int {
            val top = heapIdx[1]
            heapIdx[1] = heapIdx[heapSize]
            heapDist[1] = heapDist[heapSize]
            heapSize--
            var pos = 1
            while (true) {
                val left = pos shl 1
                if (left > heapSize) break
                val right = left + 1
                val smallest = if (right <= heapSize && heapDist[right] < heapDist[left]) right else left
                if (heapDist[pos] <= heapDist[smallest]) break
                val ti = heapIdx[pos]; val td = heapDist[pos]
                heapIdx[pos] = heapIdx[smallest]; heapDist[pos] = heapDist[smallest]
                heapIdx[smallest] = ti; heapDist[smallest] = td
                pos = smallest
            }
            return top
        }

        val seedTol = (borderP70 * 1.35f + 3.0f).coerceIn(10.0f, 18.0f)
        for (r in 0 until sh) {
            val leftIdx = r * sw
            if (dBg[leftIdx] <= seedTol && dist[leftIdx] > 0f) {
                dist[leftIdx] = 0f
                heapPush(leftIdx, 0f)
            }
            val rightIdx = r * sw + sw - 1
            if (dBg[rightIdx] <= seedTol && dist[rightIdx] > 0f) {
                dist[rightIdx] = 0f
                heapPush(rightIdx, 0f)
            }
        }
        for (c in 0 until sw) {
            if (dBg[c] <= seedTol && dist[c] > 0f) {
                dist[c] = 0f
                heapPush(c, 0f)
            }
            val botIdx = (sh - 1) * sw + c
            if (dBg[botIdx] <= seedTol && dist[botIdx] > 0f) {
                dist[botIdx] = 0f
                heapPush(botIdx, 0f)
            }
        }

        while (heapSize > 0) {
            val d = heapDist[1]
            val cur = heapPop()
            if (d > dist[cur] + 1e-4f) continue
            if (d > 65.0f) break
            val cr = cur / sw
            val cc = cur % sw
            val l0 = labL[cur]; val a0 = labA[cur]; val b0 = labB[cur]
            fun relax(nr: Int, nc: Int) {
                val ni = nr * sw + nc
                val dl = labL[ni] - l0
                val da = labA[ni] - a0
                val db = labB[ni] - b0
                val stepLab = sqrt(dl * dl + da * da + db * db)
                val nd = d + stepCost[ni] + max(0f, stepLab - 4.0f) * 1.5f
                if (nd < dist[ni]) {
                    dist[ni] = nd
                    heapPush(ni, nd)
                }
            }
            if (cr > 0) relax(cr - 1, cc)
            if (cr + 1 < sh) relax(cr + 1, cc)
            if (cc > 0) relax(cr, cc - 1)
            if (cc + 1 < sw) relax(cr, cc + 1)
        }

        var photoFg = BooleanArray(n) { dist[it] > 38.0f }

        // 按短边比例自适应形态学半径，避免扁长方形裁剪图里大半径把猫耳尖/下巴抹钝
        val minDim = min(sw, sh)
        val rOpen = (minDim / 90).coerceIn(1, 2)
        val rClose = (minDim / 55).coerceIn(1, 3)

        photoFg = morphErode8(photoFg, sw, sh, rOpen)
        photoFg = morphDilate8(photoFg, sw, sh, rOpen)
        keepMainComponents(photoFg, sw, sh, minAbs = 16, minFrac = 0.015f)

        // 两轮多轴凹陷桥接，稳固缝合阴影脖颈与耳窝（不再反向扣挖喉部凹陷）
        photoFg = healConcaveBays(photoFg, sw, sh, maxSpanFrac = 0.22f, minAxes = 2)
        photoFg = healConcaveBays(photoFg, sw, sh, maxSpanFrac = 0.20f, minAxes = 2)

        photoFg = morphDilate8(photoFg, sw, sh, rClose)
        photoFg = morphErode8(photoFg, sw, sh, rClose)
        fillInteriorHoles(photoFg, sw, sh)
        keepMainComponents(photoFg, sw, sh, minAbs = 30, minFrac = 0.12f)

        var fgSum = 0
        for (b in photoFg) if (b) fgSum++
        if (fgSum < (n * 0.12f).toInt()) {
            photoFg.fill(true)
            return CutoutSegResult(photoFg, emptyList(), sw, sh)
        }
        return CutoutSegResult(photoFg, domClusters, sw, sh)
    }

    private fun gaussianSmooth5(src: FloatArray, w: Int, h: Int): FloatArray {
        val k0 = 1f / 16f
        val k1 = 4f / 16f
        val k2 = 6f / 16f
        val tmp = FloatArray(w * h)
        for (r in 0 until h) {
            val row = r * w
            for (c in 0 until w) {
                val cL2 = src[row + (c - 2).coerceIn(0, w - 1)]
                val cL1 = src[row + (c - 1).coerceIn(0, w - 1)]
                val c0 = src[row + c]
                val cR1 = src[row + (c + 1).coerceIn(0, w - 1)]
                val cR2 = src[row + (c + 2).coerceIn(0, w - 1)]
                tmp[row + c] = (cL2 + cR2) * k0 + (cL1 + cR1) * k1 + c0 * k2
            }
        }
        val out = FloatArray(w * h)
        for (r in 0 until h) {
            val rU2 = (r - 2).coerceIn(0, h - 1) * w
            val rU1 = (r - 1).coerceIn(0, h - 1) * w
            val r0 = r * w
            val rD1 = (r + 1).coerceIn(0, h - 1) * w
            val rD2 = (r + 2).coerceIn(0, h - 1) * w
            for (c in 0 until w) {
                out[r0 + c] = (tmp[rU2 + c] + tmp[rD2 + c]) * k0 +
                    (tmp[rU1 + c] + tmp[rD1 + c]) * k1 +
                    tmp[r0 + c] * k2
            }
        }
        return out
    }

    private fun percentileFloat(vals: FloatArray, frac: Float): Float {
        if (vals.isEmpty()) return 0f
        val copy = vals.copyOf()
        copy.sort()
        val idx = ((copy.size - 1) * frac).roundToInt().coerceIn(0, copy.size - 1)
        return copy[idx]
    }

    private fun kmeansLabClustersWithFrac(
        ptsL: FloatArray,
        ptsA: FloatArray,
        ptsB: FloatArray,
        maxK: Int,
        iters: Int
    ): List<Pair<FloatArray, Float>> {
        val n = ptsL.size
        if (n == 0) return listOf(floatArrayOf(50f, 0f, 0f) to 1f)
        val k = min(maxK, n)
        val cL = FloatArray(k)
        val cA = FloatArray(k)
        val cB = FloatArray(k)
        // 确定性最远点初始化（K-Means++ 思想），确保次要背景色块（如紧裁边角纸箱）稳定成簇
        cL[0] = ptsL[0]; cA[0] = ptsA[0]; cB[0] = ptsB[0]
        val minDistSq = FloatArray(n) { Float.MAX_VALUE }
        for (j in 1 until k) {
            var farIdx = 0
            var farD = -1f
            val prevL = cL[j - 1]; val prevA = cA[j - 1]; val prevB = cB[j - 1]
            for (i in 0 until n) {
                val dl = ptsL[i] - prevL; val da = ptsA[i] - prevA; val db = ptsB[i] - prevB
                val d = dl * dl + da * da + db * db
                if (d < minDistSq[i]) minDistSq[i] = d
                if (minDistSq[i] > farD) {
                    farD = minDistSq[i]
                    farIdx = i
                }
            }
            cL[j] = ptsL[farIdx]; cA[j] = ptsA[farIdx]; cB[j] = ptsB[farIdx]
        }
        val sumL = FloatArray(k)
        val sumA = FloatArray(k)
        val sumB = FloatArray(k)
        val cnt = IntArray(k)
        repeat(iters) {
            sumL.fill(0f); sumA.fill(0f); sumB.fill(0f); cnt.fill(0)
            for (i in 0 until n) {
                val l = ptsL[i]; val a = ptsA[i]; val b = ptsB[i]
                var bestJ = 0
                var bestD = Float.MAX_VALUE
                for (j in 0 until k) {
                    val dl = l - cL[j]; val da = a - cA[j]; val db = b - cB[j]
                    val d = dl * dl + da * da + db * db
                    if (d < bestD) { bestD = d; bestJ = j }
                }
                sumL[bestJ] += l; sumA[bestJ] += a; sumB[bestJ] += b; cnt[bestJ]++
            }
            for (j in 0 until k) {
                if (cnt[j] > 0) {
                    cL[j] = sumL[j] / cnt[j]
                    cA[j] = sumA[j] / cnt[j]
                    cB[j] = sumB[j] / cnt[j]
                }
            }
        }
        cnt.fill(0)
        for (i in 0 until n) {
            val l = ptsL[i]; val a = ptsA[i]; val b = ptsB[i]
            var bestJ = 0
            var bestD = Float.MAX_VALUE
            for (j in 0 until k) {
                val dl = l - cL[j]; val da = a - cA[j]; val db = b - cB[j]
                val d = dl * dl + da * da + db * db
                if (d < bestD) { bestD = d; bestJ = j }
            }
            cnt[bestJ]++
        }
        val indexed = (0 until k)
            .filter { cnt[it].toFloat() / n >= 0.04f }
            .sortedByDescending { cnt[it] }
        if (indexed.isEmpty()) {
            val top = (0 until k).maxBy { cnt[it] }
            return listOf(floatArrayOf(cL[top], cA[top], cB[top]) to 1f)
        }
        return indexed.map { floatArrayOf(cL[it], cA[it], cB[it]) to (cnt[it].toFloat() / n) }
    }

    private fun morphErode8(mask: BooleanArray, w: Int, h: Int, radius: Int): BooleanArray {
        var cur = mask.copyOf()
        repeat(radius) {
            val next = BooleanArray(w * h)
            for (r in 1 until h - 1) {
                val row = r * w
                for (c in 1 until w - 1) {
                    val i = row + c
                    if (cur[i - w - 1] && cur[i - w] && cur[i - w + 1] &&
                        cur[i - 1] && cur[i] && cur[i + 1] &&
                        cur[i + w - 1] && cur[i + w] && cur[i + w + 1]
                    ) {
                        next[i] = true
                    }
                }
            }
            cur = next
        }
        return cur
    }

    private fun morphDilate8(mask: BooleanArray, w: Int, h: Int, radius: Int): BooleanArray {
        var cur = mask.copyOf()
        repeat(radius) {
            val next = BooleanArray(w * h)
            for (r in 0 until h) {
                for (c in 0 until w) {
                    var any = false
                    for (dr in -1..1) {
                        val nr = r + dr
                        if (nr !in 0 until h) continue
                        val nRow = nr * w
                        for (dc in -1..1) {
                            val nc = c + dc
                            if (nc in 0 until w && cur[nRow + nc]) {
                                any = true; break
                            }
                        }
                        if (any) break
                    }
                    next[r * w + c] = any
                }
            }
            cur = next
        }
        return cur
    }

    private fun fillInteriorHoles(fg: BooleanArray, w: Int, h: Int) {
        val n = w * h
        val ext = BooleanArray(n)
        val q = IntArray(n)
        var head = 0
        var tail = 0
        fun tryExt(idx: Int) {
            if (!fg[idx] && !ext[idx]) {
                ext[idx] = true
                q[tail++] = idx
            }
        }
        for (c in 0 until w) {
            tryExt(c)
            tryExt((h - 1) * w + c)
        }
        for (r in 0 until h) {
            tryExt(r * w)
            tryExt(r * w + w - 1)
        }
        while (head < tail) {
            val cur = q[head++]
            val cr = cur / w
            val cc = cur % w
            if (cr > 0) tryExt(cur - w)
            if (cr + 1 < h) tryExt(cur + w)
            if (cc > 0) tryExt(cur - 1)
            if (cc + 1 < w) tryExt(cur + 1)
        }
        for (i in 0 until n) {
            if (!ext[i]) fg[i] = true
        }
    }

    private fun keepMainComponents(fg: BooleanArray, w: Int, h: Int, minAbs: Int, minFrac: Float) {
        val n = w * h
        val visited = BooleanArray(n)
        val compSizes = ArrayList<IntArray>()
        val q = IntArray(n)
        for (i in 0 until n) {
            if (!fg[i] || visited[i]) continue
            var head = 0
            var tail = 0
            visited[i] = true
            q[tail++] = i
            while (head < tail) {
                val cur = q[head++]
                val cr = cur / w; val cc = cur % w
                if (cr > 0 && fg[cur - w] && !visited[cur - w]) { visited[cur - w] = true; q[tail++] = cur - w }
                if (cr + 1 < h && fg[cur + w] && !visited[cur + w]) { visited[cur + w] = true; q[tail++] = cur + w }
                if (cc > 0 && fg[cur - 1] && !visited[cur - 1]) { visited[cur - 1] = true; q[tail++] = cur - 1 }
                if (cc + 1 < w && fg[cur + 1] && !visited[cur + 1]) { visited[cur + 1] = true; q[tail++] = cur + 1 }
            }
            compSizes.add(q.copyOf(tail))
        }
        if (compSizes.isEmpty()) return
        var maxSz = 0
        for (comp in compSizes) if (comp.size > maxSz) maxSz = comp.size
        val thresh = max(minAbs, (maxSz * minFrac).toInt())
        fg.fill(false)
        for (comp in compSizes) {
            if (comp.size >= thresh) {
                for (p in comp) fg[p] = true
            }
        }
    }

    /**
     * 沿 4 组对向轴（水平、垂直、正斜、反斜）计算 O(W*H) 有向距离，
     * 凡在 >= minAxes 条轴上两侧均为前景且总跨度 <= maxSpanFrac * max(W, H) 的背景凹槽，判定为被主体半包围的阴影（如猫颈、耳窝），予以桥接闭合；
     * 若 forbid[i] 为 true，则禁止覆盖高置信纯背景区块。
     */
    private fun healConcaveBays(
        fg: BooleanArray,
        w: Int,
        h: Int,
        maxSpanFrac: Float,
        minAxes: Int,
        forbid: BooleanArray? = null
    ): BooleanArray {
        val n = w * h
        val inf = 99999
        val maxSpan = max(10, (max(w, h) * maxSpanFrac).roundToInt())
        val axes = arrayOf(
            intArrayOf(0, -1, 0, 1),
            intArrayOf(-1, 0, 1, 0),
            intArrayOf(-1, -1, 1, 1),
            intArrayOf(-1, 1, 1, -1)
        )
        fun distInDir(dr: Int, dc: Int): IntArray {
            val d = IntArray(n) { inf }
            val rRange = if (dr <= 0) (0 until h) else (h - 1 downTo 0)
            val cRange = if (dc <= 0) (0 until w) else (w - 1 downTo 0)
            for (r in rRange) {
                for (c in cRange) {
                    val i = r * w + c
                    if (fg[i]) {
                        d[i] = 0
                    } else {
                        val pr = r + dr
                        val pc = c + dc
                        if (pr in 0 until h && pc in 0 until w) {
                            val pd = d[pr * w + pc]
                            if (pd < inf) d[i] = pd + 1
                        }
                    }
                }
            }
            return d
        }
        val enclosed = IntArray(n)
        for (ax in axes) {
            val d1 = distInDir(ax[0], ax[1])
            val d2 = distInDir(ax[2], ax[3])
            val limit = if (ax[0] != 0 && ax[1] != 0) (maxSpan / 1.414f).toInt() else maxSpan
            for (i in 0 until n) {
                if (!fg[i] && d1[i] < inf && d2[i] < inf && d1[i] + d2[i] <= limit) {
                    enclosed[i]++
                }
            }
        }
        return BooleanArray(n) { i ->
            val forbidden = forbid != null && forbid[i]
            !forbidden && (fg[i] || enclosed[i] >= minAxes)
        }
    }

    private fun percentileDouble(vals: DoubleArray, frac: Double): Double {
        if (vals.isEmpty()) return 0.0
        val copy = vals.copyOf()
        copy.sort()
        val idx = ((copy.size - 1) * frac).roundToInt().coerceIn(0, copy.lastIndex)
        return copy[idx]
    }

    private fun reduceToColorCap(
        palIdx: IntArray,
        mask: BooleanArray,
        pal: List<PaletteColor>,
        targetColors: Int,
        protectedCodes: Set<String>,
        protection: DoubleArray,
        palDe: DoubleArray
    ) {
        val palSize = pal.size
        while (true) {
            val weightedCounts = HashMap<Int, Double>()
            for (i in palIdx.indices) {
                if (mask[i]) {
                    val p = palIdx[i]
                    val w = 1.0 + 0.65 * protection[i]
                    weightedCounts[p] = (weightedCounts[p] ?: 0.0) + w
                }
            }
            if (weightedCounts.size <= targetColors) break

            val present = weightedCounts.keys.toList()
            var bestSrc = -1
            var bestDst = -1
            var bestCost = Double.MAX_VALUE

            for (pass in 0..1) {
                for (src in present) {
                    if (pass == 0 && pal[src].code in protectedCodes) continue
                    val cSrc = weightedCounts[src] ?: 0.0
                    val srcRow = src * palSize
                    for (dst in present) {
                        if (dst == src) continue
                        val de = palDe[srcRow + dst]
                        val cost = cSrc * de.pow(1.4)
                        if (cost < bestCost) {
                            bestCost = cost
                            bestSrc = src
                            bestDst = dst
                        }
                    }
                }
                if (bestSrc != -1) break
            }
            if (bestSrc == -1) break
            for (i in palIdx.indices) {
                if (mask[i] && palIdx[i] == bestSrc) palIdx[i] = bestDst
            }
        }
    }

    /**
     * 离散 K-Medoids 全局调色板重精炼（在 MARD 221 离散色库上迭代重算每簇最小加权 ΔE00 质心，跳出贪心合并局部最优）。
     */
    private fun refinePaletteKMedoids(
        palIdx: IntArray,
        mask: BooleanArray,
        pal: List<PaletteColor>,
        protectedCodes: Set<String>,
        protection: DoubleArray,
        deAll: DoubleArray,
        iterations: Int = 3
    ) {
        val palSize = pal.size
        val fgIndices = ArrayList<Int>()
        val chosenSet = LinkedHashSet<Int>()
        for (i in palIdx.indices) {
            if (mask[i]) {
                fgIndices.add(i)
                chosenSet.add(palIdx[i])
            }
        }
        if (fgIndices.isEmpty() || chosenSet.size <= 1) return

        var chosen = chosenSet.toIntArray()
        val assignLocal = IntArray(fgIndices.size)
        val memberBuckets = Array(chosen.size) { ArrayList<Int>() }

        repeat(iterations) {
            for (b in memberBuckets) b.clear()
            for (fi in fgIndices.indices) {
                val cell = fgIndices[fi]
                val rowOff = cell * palSize
                var bestK = 0
                var bestD = Double.MAX_VALUE
                for (k in chosen.indices) {
                    val d = deAll[rowOff + chosen[k]]
                    if (d < bestD) {
                        bestD = d
                        bestK = k
                    }
                }
                assignLocal[fi] = bestK
                if (bestK < memberBuckets.size) memberBuckets[bestK].add(cell)
            }

            val nextChosen = chosen.copyOf()
            val usedInNext = HashSet<Int>(chosen.size * 2)
            for (c in nextChosen) usedInNext.add(c)

            var changed = false
            for (k in chosen.indices) {
                val curColor = chosen[k]
                if (pal[curColor].code in protectedCodes) continue
                val members = memberBuckets[k]
                if (members.isEmpty()) continue

                var bestMedoid = curColor
                var bestScore = Double.MAX_VALUE
                for (cand in 0 until palSize) {
                    if (cand != curColor && cand in usedInNext) continue
                    var score = 0.0
                    for (mIdx in members.indices) {
                        val cell = members[mIdx]
                        val w = 1.0 + 0.65 * protection[cell]
                        score += deAll[cell * palSize + cand] * w
                        if (score >= bestScore) break
                    }
                    if (score < bestScore) {
                        bestScore = score
                        bestMedoid = cand
                    }
                }
                if (bestMedoid != curColor) {
                    usedInNext.remove(curColor)
                    usedInNext.add(bestMedoid)
                    nextChosen[k] = bestMedoid
                    changed = true
                }
            }
            chosen = nextChosen
            if (!changed) return@repeat
        }

        // 最终全局按最小 ΔE00 重映射回精炼后的离散色板
        for (fi in fgIndices.indices) {
            val cell = fgIndices[fi]
            val rowOff = cell * palSize
            var bestColor = chosen[0]
            var bestD = Double.MAX_VALUE
            for (c in chosen) {
                val d = deAll[rowOff + c]
                if (d < bestD) {
                    bestD = d
                    bestColor = c
                }
            }
            palIdx[cell] = bestColor
        }
    }

    /**
     * 基于 CIEDE2000 数据项 + 邻居空间正则项的 Iterated Conditional Modes (ICM) 平滑。
     * 高保护权重细胞（五官瞳孔、高亮与清晰结构边缘）通过高保真因子避免被抹糊。
     */
    private fun icmSmoothGrid(
        palIdx: IntArray,
        mask: BooleanArray,
        protection: DoubleArray,
        deAll: DoubleArray,
        palDe: DoubleArray,
        palSize: Int,
        w: Int,
        h: Int,
        iterations: Int = 4,
        spatialWeight: Double = 0.16
    ) {
        val cands = IntArray(9)
        val nbrLabels = IntArray(8)
        val nbrWeights = DoubleArray(8)
        repeat(iterations) {
            val prev = palIdx.copyOf()
            for (r in 0 until h) {
                for (c in 0 until w) {
                    val i = r * w + c
                    if (!mask[i] || protection[i] >= 0.80) continue

                    val curLabel = prev[i]
                    var candCount = 1
                    cands[0] = curLabel
                    var nbrCount = 0
                    var weightSum = 0.0

                    for (dr in -1..1) {
                        val nr = r + dr
                        if (nr !in 0 until h) continue
                        for (dc in -1..1) {
                            if (dr == 0 && dc == 0) continue
                            val nc = c + dc
                            if (nc !in 0 until w) continue
                            val ni = nr * w + nc
                            if (!mask[ni]) continue
                            val nl = prev[ni]
                            val nw = if (dr == 0 || dc == 0) 1.0 else 0.65
                            nbrLabels[nbrCount] = nl
                            nbrWeights[nbrCount] = nw
                            nbrCount++
                            weightSum += nw

                            var seen = false
                            for (k in 0 until candCount) {
                                if (cands[k] == nl) {
                                    seen = true
                                    break
                                }
                            }
                            if (!seen && candCount < 9) {
                                cands[candCount++] = nl
                            }
                        }
                    }

                    if (candCount <= 1 || nbrCount == 0 || weightSum <= 0.0) continue

                    val rowOff = i * palSize
                    val fidelityMult = 1.0 + 0.55 * protection[i]
                    var bestLabel = curLabel
                    var bestScore = Double.MAX_VALUE
                    for (k in 0 until candCount) {
                        val cand = cands[k]
                        val dataCost = deAll[rowOff + cand] * fidelityMult
                        var pairSum = 0.0
                        val candRow = cand * palSize
                        for (m in 0 until nbrCount) {
                            pairSum += palDe[candRow + nbrLabels[m]] * nbrWeights[m]
                        }
                        val score = dataCost + spatialWeight * (pairSum / weightSum)
                        if (score < bestScore) {
                            bestScore = score
                            bestLabel = cand
                        }
                    }
                    palIdx[i] = bestLabel
                }
            }
        }
    }

    /**
     * 合并 <= maxIslandSize 格、且最大显著性保护不超过阈值的零星微小色块，消除纯色底/白毛中的椒盐杂豆。
     */
    private fun mergeMicroIslands(
        palIdx: IntArray,
        mask: BooleanArray,
        protection: DoubleArray,
        palDe: DoubleArray,
        palSize: Int,
        w: Int,
        h: Int,
        maxIslandSize: Int = 3,
        maxProtection: Double = 0.56,
        maxDe: Double = 7.5
    ) {
        val n = w * h
        val visited = BooleanArray(n)
        val queue = IntArray(n)
        for (start in 0 until n) {
            if (!mask[start] || visited[start]) continue
            val color = palIdx[start]
            var head = 0
            var tail = 0
            visited[start] = true
            queue[tail++] = start
            var maxProt = protection[start]

            while (head < tail) {
                val cur = queue[head++]
                val cr = cur / w
                val cc = cur % w
                fun tryPush(ni: Int) {
                    if (mask[ni] && !visited[ni] && palIdx[ni] == color) {
                        visited[ni] = true
                        queue[tail++] = ni
                        if (protection[ni] > maxProt) maxProt = protection[ni]
                    }
                }
                if (cr > 0) tryPush(cur - w)
                if (cr + 1 < h) tryPush(cur + w)
                if (cc > 0) tryPush(cur - 1)
                if (cc + 1 < w) tryPush(cur + 1)
            }

            if (tail > maxIslandSize || maxProt > maxProtection) continue

            val nbrCounts = HashMap<Int, Int>()
            for (k in 0 until tail) {
                val cur = queue[k]
                val cr = cur / w
                val cc = cur % w
                fun collectNbr(ni: Int) {
                    if (mask[ni] && palIdx[ni] != color) {
                        val nc = palIdx[ni]
                        nbrCounts[nc] = (nbrCounts[nc] ?: 0) + 1
                    }
                }
                if (cr > 0) collectNbr(cur - w)
                if (cr + 1 < h) collectNbr(cur + w)
                if (cc > 0) collectNbr(cur - 1)
                if (cc + 1 < w) collectNbr(cur + 1)
            }

            if (nbrCounts.isEmpty()) continue
            var bestTarget = -1
            var bestDe = Double.MAX_VALUE
            var bestContact = -1
            val srcRow = color * palSize
            for ((target, contact) in nbrCounts) {
                val d = palDe[srcRow + target]
                if (d < bestDe - 1e-6 || (abs(d - bestDe) <= 1e-6 && contact > bestContact)) {
                    bestDe = d
                    bestTarget = target
                    bestContact = contact
                }
            }
            if (bestTarget != -1 && bestDe < maxDe) {
                for (k in 0 until tail) {
                    palIdx[queue[k]] = bestTarget
                }
            }
        }
    }
}
