package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.engine.converter.RegionCelAbstractor
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.engine.converter.packRgb
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Pure-offline sprite backdrop stripping (solid, fake-checkerboard, smooth studio vignette),
 * 1px anti-aliased fringe peeling, floating debris pruning, and OKLab flat-zone consolidation.
 */
internal object PixelSpritePurifier {

    fun stripAiBackdropAndHalo(sampledRgb: IntArray, mask: BooleanArray, gw: Int, gh: Int) {
        val borderCoords = ArrayList<Int>(2 * gw + 2 * gh)
        for (c in 0 until gw) {
            if (mask[c]) borderCoords.add(c)
            val bot = (gh - 1) * gw + c
            if (gh > 1 && mask[bot]) borderCoords.add(bot)
        }
        for (r in 1 until gh - 1) {
            val left = r * gw
            if (mask[left]) borderCoords.add(left)
            val right = left + gw - 1
            if (gw > 1 && mask[right]) borderCoords.add(right)
        }
        if (borderCoords.isEmpty()) return

        fun modeRgb(indices: List<Int>): IntArray {
            val counts = HashMap<Int, Int>()
            var bestKey = 0; var bestCnt = -1
            for (idx in indices) {
                val col = sampledRgb[idx]
                val key = ((argbRed(col) shr 3) shl 10) or ((argbGreen(col) shr 3) shl 5) or (argbBlue(col) shr 3)
                val cnt = (counts[key] ?: 0) + 1
                counts[key] = cnt
                if (cnt > bestCnt) {
                    bestCnt = cnt
                    bestKey = key
                }
            }
            val rs = ArrayList<Int>(); val gs = ArrayList<Int>(); val bs = ArrayList<Int>()
            for (idx in indices) {
                val col = sampledRgb[idx]
                val key = ((argbRed(col) shr 3) shl 10) or ((argbGreen(col) shr 3) shl 5) or (argbBlue(col) shr 3)
                if (key == bestKey) {
                    rs.add(argbRed(col)); gs.add(argbGreen(col)); bs.add(argbBlue(col))
                }
            }
            rs.sort(); gs.sort(); bs.sort()
            val mid = rs.size / 2
            return intArrayOf(rs[mid], gs[mid], bs[mid])
        }

        val bg1 = modeRgb(borderCoords)
        val bg1Lum = 0.299 * bg1[0] + 0.587 * bg1[1] + 0.114 * bg1[2]
        val bg1Ch = max(bg1[0], max(bg1[1], bg1[2])) - min(bg1[0], min(bg1[1], bg1[2]))

        fun euclid(c: Int, ref: IntArray): Double {
            val dr = (argbRed(c) - ref[0]).toDouble()
            val dg = (argbGreen(c) - ref[1]).toDouble()
            val db = (argbBlue(c) - ref[2]).toDouble()
            return sqrt(dr * dr + dg * dg + db * db)
        }

        var bg2: IntArray? = null
        if (bg1Ch <= 26 && bg1Lum >= 158.0) {
            val outliers = ArrayList<Int>()
            for (idx in borderCoords) {
                val col = sampledRgb[idx]
                val r = argbRed(col); val g = argbGreen(col); val b = argbBlue(col)
                val ch = max(r, max(g, b)) - min(r, min(g, b))
                val lum = 0.299 * r + 0.587 * g + 0.114 * b
                if (ch <= 26 && lum >= 158.0 && euclid(col, bg1) >= 18.0) outliers.add(idx)
            }
            if (outliers.size >= max(4, (borderCoords.size * 0.18).toInt())) {
                val cand2 = modeRgb(outliers)
                val d = sqrt(
                    ((cand2[0] - bg1[0]) * (cand2[0] - bg1[0]) +
                        (cand2[1] - bg1[1]) * (cand2[1] - bg1[1]) +
                        (cand2[2] - bg1[2]) * (cand2[2] - bg1[2])).toDouble()
                )
                if (d >= 18.0) bg2 = cand2
            }
        }

        val baseTol = if (bg1Lum >= 195.0) 34.0 else 23.0
        val bg1Rb = bg1[0] - bg1[2]
        val allowVignetteGrad = (bg2 == null && bg1Ch <= 34 && bg1Lum in 95.0..198.0)

        fun matchesBg(idx: Int, tol: Double = baseTol): Boolean {
            if (!mask[idx]) return false
            val col = sampledRgb[idx]
            var d = euclid(col, bg1)
            val alt = bg2
            if (alt != null) {
                d = min(d, euclid(col, alt))
                return d <= min(tol, 32.0)
            }
            return d <= tol
        }

        fun matchesVignetteCell(idx: Int): Boolean {
            if (!allowVignetteGrad || !mask[idx]) return false
            val col = sampledRgb[idx]
            val r = argbRed(col); val g = argbGreen(col); val b = argbBlue(col)
            val ch = max(r, max(g, b)) - min(r, min(g, b))
            if (ch > 34) return false
            val lum = 0.299 * r + 0.587 * g + 0.114 * b
            if (abs(lum - bg1Lum) > 40.0) return false
            if (abs((r - b) - bg1Rb) > 18) return false
            return euclid(col, bg1) <= 56.0
        }

        fun tryEnqueue(nb: Int, curCol: Int, visited: BooleanArray, queue: ArrayDeque<Int>) {
            if (visited[nb] || !mask[nb]) return
            var isBg = matchesBg(nb)
            if (!isBg && allowVignetteGrad && matchesVignetteCell(nb)) {
                val nc = sampledRgb[nb]
                val dr = (argbRed(nc) - argbRed(curCol)).toDouble()
                val dg = (argbGreen(nc) - argbGreen(curCol)).toDouble()
                val db = (argbBlue(nc) - argbBlue(curCol)).toDouble()
                if (sqrt(dr * dr + dg * dg + db * db) <= 10.5) isBg = true
            }
            if (isBg) {
                visited[nb] = true
                queue.addLast(nb)
            }
        }

        val visited = BooleanArray(gw * gh)
        val queue = ArrayDeque<Int>()
        for (idx in borderCoords) {
            if (!visited[idx] && (matchesBg(idx) || matchesVignetteCell(idx))) {
                visited[idx] = true
                queue.addLast(idx)
            }
        }
        val dirs = intArrayOf(-gw, gw, -1, 1)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val curCol = sampledRgb[cur]
            mask[cur] = false
            val cr = cur / gw; val cc = cur % gw
            if (cr > 0) tryEnqueue(cur - gw, curCol, visited, queue)
            if (cr + 1 < gh) tryEnqueue(cur + gw, curCol, visited, queue)
            if (cc > 0) tryEnqueue(cur - 1, curCol, visited, queue)
            if (cc + 1 < gw) tryEnqueue(cur + 1, curCol, visited, queue)
        }

        if (bg2 != null) {
            val hq = ArrayDeque<Int>()
            val hvis = BooleanArray(gw * gh)
            for (r in 1 until gh - 1) {
                for (c in 1 until gw - 1) {
                    val idx = r * gw + c
                    if (!mask[idx] || !matchesBg(idx, 20.0)) continue
                    val col = sampledRgb[idx]
                    val ch = max(argbRed(col), max(argbGreen(col), argbBlue(col))) - min(argbRed(col), min(argbGreen(col), argbBlue(col)))
                    if (ch > 20) continue
                    val adjDiff = dirs.any { step ->
                        val nb = idx + step
                        mask[nb] && matchesBg(nb, 20.0) &&
                            abs(argbRed(sampledRgb[nb]) - argbRed(col)) + abs(argbGreen(sampledRgb[nb]) - argbGreen(col)) + abs(argbBlue(sampledRgb[nb]) - argbBlue(col)) >= 20
                    }
                    if (adjDiff) {
                        hvis[idx] = true; hq.addLast(idx)
                        while (hq.isNotEmpty()) {
                            val cur = hq.removeFirst()
                            mask[cur] = false
                            val hr = cur / gw; val hc = cur % gw
                            if (hr > 0 && !hvis[cur - gw] && matchesBg(cur - gw, 20.0)) { hvis[cur - gw] = true; hq.addLast(cur - gw) }
                            if (hr + 1 < gh && !hvis[cur + gw] && matchesBg(cur + gw, 20.0)) { hvis[cur + gw] = true; hq.addLast(cur + gw) }
                            if (hc > 0 && !hvis[cur - 1] && matchesBg(cur - 1, 20.0)) { hvis[cur - 1] = true; hq.addLast(cur - 1) }
                            if (hc + 1 < gw && !hvis[cur + 1] && matchesBg(cur + 1, 20.0)) { hvis[cur + 1] = true; hq.addLast(cur + 1) }
                        }
                    }
                }
            }
        }

        if (bg1Ch <= 34 && bg1Lum >= 115.0) {
            val minHaloLum = if (bg1Lum >= 165.0) 178.0 else max(108.0, bg1Lum - 24.0)
            val haloStrip = ArrayList<Int>()
            for (r in 0 until gh) {
                for (c in 0 until gw) {
                    val idx = r * gw + c
                    if (!mask[idx]) continue
                    val col = sampledRgb[idx]
                    val cr = argbRed(col); val cg = argbGreen(col); val cb = argbBlue(col)
                    val lum = 0.299 * cr + 0.587 * cg + 0.114 * cb
                    val ch = max(cr, max(cg, cb)) - min(cr, min(cg, cb))
                    if (ch > 26 || lum < minHaloLum || euclid(col, bg1) > 88.0) continue
                    var hasBg = false
                    var hasDarkEdge = false
                    var sameBrightCnt = 0
                    var bgSumR = 0; var bgSumG = 0; var bgSumB = 0; var bgCnt = 0
                    for ((dr, dc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                        val nr = r + dr; val nc = c + dc
                        if (nr !in 0 until gh || nc !in 0 until gw || !mask[nr * gw + nc]) {
                            hasBg = true
                            if (nr in 0 until gh && nc in 0 until gw) {
                                val bc = sampledRgb[nr * gw + nc]
                                bgSumR += argbRed(bc); bgSumG += argbGreen(bc); bgSumB += argbBlue(bc); bgCnt++
                            }
                        } else {
                            val ncol = sampledRgb[nr * gw + nc]
                            val nlum = 0.299 * argbRed(ncol) + 0.587 * argbGreen(ncol) + 0.114 * argbBlue(ncol)
                            val nch = max(argbRed(ncol), max(argbGreen(ncol), argbBlue(ncol))) - min(argbRed(ncol), min(argbGreen(ncol), argbBlue(ncol)))
                            if (nlum <= 120.0) hasDarkEdge = true
                            if (nlum >= minHaloLum && nch <= 26) sameBrightCnt++
                        }
                    }
                    if (hasBg && hasDarkEdge && sameBrightCnt <= 1) {
                        var nearBg = bg1Lum >= 165.0
                        if (!nearBg && bgCnt > 0) {
                            val dr = cr - bgSumR.toDouble() / bgCnt
                            val dg = cg - bgSumG.toDouble() / bgCnt
                            val db = cb - bgSumB.toDouble() / bgCnt
                            nearBg = sqrt(dr * dr + dg * dg + db * db) <= 32.0
                        }
                        if (nearBg) haloStrip.add(idx)
                    }
                }
            }
            for (idx in haloStrip) mask[idx] = false
        }

        // Prune detached 1-2 cell floating specks outside the main silhouette (8-connected)
        var fgTotal = 0
        for (b in mask) if (b) fgTotal++
        if (fgTotal >= 36) {
            val vis8 = BooleanArray(gw * gh)
            val sq = ArrayDeque<Int>()
            val comp = ArrayList<Int>()
            for (r in 0 until gh) {
                for (c in 0 until gw) {
                    val si = r * gw + c
                    if (!mask[si] || vis8[si]) continue
                    vis8[si] = true
                    sq.clear()
                    comp.clear()
                    sq.addLast(si)
                    while (sq.isNotEmpty()) {
                        val cur = sq.removeFirst()
                        comp.add(cur)
                        val cr = cur / gw; val cc2 = cur % gw
                        for (dr in -1..1) {
                            val nr = cr + dr
                            if (nr !in 0 until gh) continue
                            for (dc in -1..1) {
                                if (dr == 0 && dc == 0) continue
                                val nc = cc2 + dc
                                if (nc !in 0 until gw) continue
                                val ni = nr * gw + nc
                                if (mask[ni] && !vis8[ni]) {
                                    vis8[ni] = true
                                    sq.addLast(ni)
                                }
                            }
                        }
                    }
                    if (comp.size <= 2) {
                        for (ci in comp) mask[ci] = false
                    }
                }
            }
        }
    }

    fun consolidateFlatAiZones(
        sampledRgb: IntArray,
        mask: BooleanArray,
        cellProtected: BooleanArray,
        gw: Int,
        gh: Int
    ) {
        val n = gw * gh
        val eligible = BooleanArray(n) { i -> mask[i] && !cellProtected[i] }
        var eligCount = 0
        for (b in eligible) if (b) eligCount++
        if (eligCount < 4) return

        val okPlanes = RegionCelAbstractor.rgbArrayToOklabPlanes(sampledRgb)
        val okL = okPlanes[0]; val okA = okPlanes[1]; val okB = okPlanes[2]
        val visited = BooleanArray(n)
        val queue = ArrayDeque<Int>()
        val comp = ArrayList<Int>()

        for (si in 0 until n) {
            if (!eligible[si] || visited[si]) continue
            val seedL = okL[si]; val seedA = okA[si]; val seedB = okB[si]
            visited[si] = true
            queue.addLast(si)
            comp.clear()
            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                comp.add(cur)
                val cl = okL[cur]; val ca = okA[cur]; val cb = okB[cur]
                val cr = cur / gw; val cc = cur % gw
                val nbrs = intArrayOf(
                    if (cr > 0) cur - gw else -1,
                    if (cr + 1 < gh) cur + gw else -1,
                    if (cc > 0) cur - 1 else -1,
                    if (cc + 1 < gw) cur + 1 else -1
                )
                for (nb in nbrs) {
                    if (nb < 0 || !eligible[nb] || visited[nb]) continue
                    val nl = okL[nb]; val na = okA[nb]; val nbVal = okB[nb]
                    val stepD = sqrt(((nl - cl) * (nl - cl) + (na - ca) * (na - ca) + (nbVal - cb) * (nbVal - cb)).toDouble())
                    val seedD = sqrt(((nl - seedL) * (nl - seedL) + (na - seedA) * (na - seedA) + (nbVal - seedB) * (nbVal - seedB)).toDouble())
                    if (stepD <= 0.025 && seedD <= 0.036) {
                        visited[nb] = true
                        queue.addLast(nb)
                    }
                }
            }
            if (comp.size >= 2) {
                val rs = IntArray(comp.size); val gs = IntArray(comp.size); val bs = IntArray(comp.size)
                for (k in comp.indices) {
                    val col = sampledRgb[comp[k]]
                    rs[k] = argbRed(col); gs[k] = argbGreen(col); bs[k] = argbBlue(col)
                }
                rs.sort(); gs.sort(); bs.sort()
                val mid = comp.size / 2
                val medCol = packRgb(rs[mid], gs[mid], bs[mid])
                for (idx in comp) sampledRgb[idx] = medCol
            }
        }
    }
}
