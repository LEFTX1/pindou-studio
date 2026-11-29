package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PhotoSlot
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Recognizes external gridded bead charts: pitch lock, ruler-strip cropping, and code-avoiding inner-ring sampling. */
internal object ChartGridRecognizer {

    fun tryRecognizeChart(
        rgb: IntArray,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository,
        title: String,
        forceChart: Boolean,
        overrideW: Int?,
        overrideH: Int?
    ): RecognitionResult? {
        val vEdge = BooleanArray((w - 1) * h)
        val colEdgeSum = IntArray(w - 1)
        val hEdge = BooleanArray(w * (h - 1))
        val rowEdgeSum = IntArray(h - 1)

        for (y in 0 until h) {
            val rowOff = y * w
            val vOff = y * (w - 1)
            for (x in 0 until w - 1) {
                val p1 = rgb[rowOff + x]
                val p2 = rgb[rowOff + x + 1]
                val diff = max(
                    abs(argbRed(p1) - argbRed(p2)),
                    max(abs(argbGreen(p1) - argbGreen(p2)), abs(argbBlue(p1) - argbBlue(p2)))
                )
                if (diff > 10) {
                    vEdge[vOff + x] = true
                    colEdgeSum[x]++
                }
            }
        }
        for (y in 0 until h - 1) {
            val r1 = y * w
            val r2 = (y + 1) * w
            var rowCnt = 0
            for (x in 0 until w) {
                val p1 = rgb[r1 + x]
                val p2 = rgb[r2 + x]
                val diff = max(
                    abs(argbRed(p1) - argbRed(p2)),
                    max(abs(argbGreen(p1) - argbGreen(p2)), abs(argbBlue(p1) - argbBlue(p2)))
                )
                if (diff > 10) {
                    hEdge[r1 + x] = true
                    rowCnt++
                }
            }
            rowEdgeSum[y] = rowCnt
        }

        val colSig = FloatArray(w - 1) { colEdgeSum[it].toFloat() / h }
        val rowSig = FloatArray(h - 1) { rowEdgeSum[it].toFloat() / w }

        val estX = RecognizerUtils.detectFundamentalPitch(colSig) ?: return null
        val estY = RecognizerUtils.detectFundamentalPitch(rowSig) ?: return null

        var px = estX.pitch
        var phx = estX.phase
        var sx = estX.score
        var py = estY.pitch
        var phy = estY.phase
        var sy = estY.score

        if (abs(px - py) / max(px, py) > 0.08f) {
            if (sx >= sy) {
                val (p2, ph2, s2) = RecognizerUtils.evalFixedPitch(estY.highPass, px, (h * 0.08f).roundToInt(), (h * 0.92f).roundToInt())
                if (s2 > 2.5f) { py = p2; phy = ph2; sy = s2 }
            } else {
                val (p2, ph2, s2) = RecognizerUtils.evalFixedPitch(estX.highPass, py, (w * 0.08f).roundToInt(), (w * 0.92f).roundToInt())
                if (s2 > 2.5f) { px = p2; phx = ph2; sx = s2 }
            }
        }

        if (!forceChart && (sx < 7.2f || sy < 6.8f || abs(px - py) / max(px, py) > 0.10f)) {
            return null
        }

        val xsAll = collectGridPositions(phx, px, w)
        val ysAll = collectGridPositions(phy, py, h)
        if (xsAll.size < 6 || ysAll.size < 6) return null

        fun scoreXLines(y0: Int, y1: Int): FloatArray {
            val span = max(1, y1 - y0)
            return FloatArray(xsAll.size) { li ->
                val x = xsAll[li].roundToInt()
                val xa = max(0, x - 1)
                val xb = min(w - 2, x + 1)
                var hits = 0
                for (y in y0 until y1) {
                    val off = y * (w - 1)
                    var any = false
                    for (xx in xa..xb) if (vEdge[off + xx]) { any = true; break }
                    if (any) hits++
                }
                hits.toFloat() / span
            }
        }

        fun scoreYLines(x0: Int, x1: Int): FloatArray {
            val span = max(1, x1 - x0)
            return FloatArray(ysAll.size) { li ->
                val y = ysAll[li].roundToInt()
                val ya = max(0, y - 1)
                val yb = min(h - 2, y + 1)
                var hits = 0
                for (x in x0 until x1) {
                    var any = false
                    for (yy in ya..yb) if (hEdge[yy * w + x]) { any = true; break }
                    if (any) hits++
                }
                hits.toFloat() / span
            }
        }

        val xs1 = scoreXLines(0, h)
        val ys1 = scoreYLines(0, w)
        var (c0, c1) = RecognizerUtils.bestContiguousRun(xs1, max(0.08f, RecognizerUtils.percentileSorted(xs1.copyOf(), 0.75f) * 0.42f), maxGap = 1)
        var (r0, r1) = RecognizerUtils.bestContiguousRun(ys1, max(0.08f, RecognizerUtils.percentileSorted(ys1.copyOf(), 0.75f) * 0.42f), maxGap = 1)
        if (c1 - c0 < 6 || r1 - r0 < 6) return null

        val gx0 = xsAll[c0].roundToInt().coerceIn(0, w - 1)
        val gx1 = xsAll[c1 - 1].roundToInt().coerceIn(gx0 + 1, w)
        val gy0 = ysAll[r0].roundToInt().coerceIn(0, h - 1)
        val gy1 = ysAll[r1 - 1].roundToInt().coerceIn(gy0 + 1, h)

        val xs2 = scoreXLines(gy0, gy1)
        val ys2 = scoreYLines(gx0, gx1)
        val runX2 = RecognizerUtils.bestContiguousRun(xs2, max(0.24f, RecognizerUtils.percentileSorted(xs2.copyOf(), 0.70f) * 0.42f), maxGap = 2)
        val runY2 = RecognizerUtils.bestContiguousRun(ys2, max(0.24f, RecognizerUtils.percentileSorted(ys2.copyOf(), 0.70f) * 0.42f), maxGap = 2)
        c0 = runX2.first
        c1 = runX2.second
        r0 = runY2.first
        r1 = runY2.second

        val xsSub = xsAll.subList(c0, c1).toMutableList()
        val ysSub = ysAll.subList(r0, r1).toMutableList()
        if (xsSub.isNotEmpty() && (w - xsSub.last()) in (0.85f * px)..(1.25f * px)) xsSub.add((w - 1).toFloat())
        if (ysSub.isNotEmpty() && (h - ysSub.last()) in (0.85f * py)..(1.25f * py)) ysSub.add((h - 1).toFloat())
        if (xsSub.size < 8 || ysSub.size < 8) return null

        val finalXs: FloatArray
        val finalYs: FloatArray
        if (overrideW != null && overrideH != null && overrideW in 10..128 && overrideH in 10..128) {
            finalXs = FloatArray(overrideW + 1) { xsSub.first() + (xsSub.last() - xsSub.first()) * it / overrideW }
            finalYs = FloatArray(overrideH + 1) { ysSub.first() + (ysSub.last() - ysSub.first()) * it / overrideH }
        } else {
            var rawW = xsSub.size - 1
            var rawH = ysSub.size - 1
            if (max(rawW, rawH) > 128) {
                val scale = 128f / max(rawW, rawH)
                rawW = max(8, (rawW * scale).roundToInt())
                rawH = max(8, (rawH * scale).roundToInt())
                finalXs = FloatArray(rawW + 1) { xsSub.first() + (xsSub.last() - xsSub.first()) * it / rawW }
                finalYs = FloatArray(rawH + 1) { ysSub.first() + (ysSub.last() - ysSub.first()) * it / rawH }
            } else {
                finalXs = xsSub.toFloatArray()
                finalYs = ysSub.toFloatArray()
            }
        }

        val gw = finalXs.size - 1
        val gh = finalYs.size - 1
        if (gw < 6 || gh < 6) return null

        val bgR = FloatArray(gw * gh)
        val bgG = FloatArray(gw * gh)
        val bgB = FloatArray(gw * gh)
        val inkRatio = FloatArray(gw * gh)
        val cellMad = FloatArray(gw * gh)
        val ringR = ArrayList<Int>(128)
        val ringG = ArrayList<Int>(128)
        val ringB = ArrayList<Int>(128)

        for (r in 0 until gh) {
            val y0 = finalYs[r]
            val ch = finalYs[r + 1] - y0
            for (c in 0 until gw) {
                val x0 = finalXs[c]
                val cw = finalXs[c + 1] - x0
                val ix0 = max(0, (x0 + cw * 0.15f).roundToInt())
                val ix1 = min(w, (x0 + cw * 0.85f).roundToInt())
                val iy0 = max(0, (y0 + ch * 0.15f).roundToInt())
                val iy1 = min(h, (y0 + ch * 0.85f).roundToInt())
                val pw = ix1 - ix0
                val ph = iy1 - iy0
                val idx = r * gw + c
                if (pw < 2 || ph < 2) continue

                val mx = max(1, (pw * 0.22f).roundToInt())
                val my = max(1, (ph * 0.22f).roundToInt())
                ringR.clear()
                ringG.clear()
                ringB.clear()
                for (yy in 0 until ph) {
                    val inTopOrBot = yy < my || yy >= ph - my
                    val rowOff = (iy0 + yy) * w
                    for (xx in 0 until pw) {
                        if (inTopOrBot || xx < mx || xx >= pw - mx) {
                            val p = rgb[rowOff + ix0 + xx]
                            ringR.add(argbRed(p))
                            ringG.add(argbGreen(p))
                            ringB.add(argbBlue(p))
                        }
                    }
                }
                if (ringR.isEmpty()) continue
                val mr = RecognizerUtils.medianInt(ringR)
                val mg = RecognizerUtils.medianInt(ringG)
                val mb = RecognizerUtils.medianInt(ringB)
                bgR[idx] = mr
                bgG[idx] = mg
                bgB[idx] = mb

                val devs = FloatArray(ringR.size) { i ->
                    (abs(ringR[i] - mr) + abs(ringG[i] - mg) + abs(ringB[i] - mb)) / 3f
                }
                cellMad[idx] = RecognizerUtils.percentileSorted(devs, 0.50f)

                var inkHits = 0
                var centerCnt = 0
                val cyStart = if (ph > 2 * my) my else 0
                val cyEnd = if (ph > 2 * my) ph - my else ph
                val cxStart = if (pw > 2 * mx) mx else 0
                val cxEnd = if (pw > 2 * mx) pw - mx else pw
                for (yy in cyStart until cyEnd) {
                    val rowOff = (iy0 + yy) * w
                    for (xx in cxStart until cxEnd) {
                        val p = rgb[rowOff + ix0 + xx]
                        val d = max(
                            abs(argbRed(p) - mr),
                            max(abs(argbGreen(p) - mg), abs(argbBlue(p) - mb))
                        )
                        if (d > 38f) inkHits++
                        centerCnt++
                    }
                }
                inkRatio[idx] = if (centerCnt > 0) inkHits.toFloat() / centerCnt else 0f
            }
        }

        val flatness = RecognizerUtils.percentileSorted(cellMad.copyOf(), 0.50f)
        if (!forceChart && flatness > 9.5f) return null

        var rStart = 0
        var rEnd = gh
        var cStart = 0
        var cEnd = gw

        fun stripLine(isRow: Boolean, fixedIdx: Int): Boolean {
            val start = if (isRow) cStart else rStart
            val end = if (isRow) cEnd else rEnd
            val len = end - start
            val rs = FloatArray(len)
            val gs = FloatArray(len)
            val bs = FloatArray(len)
            var inkInner = 0
            for (k in start until end) {
                val cell = if (isRow) fixedIdx * gw + k else k * gw + fixedIdx
                val rV = bgR[cell]
                val gV = bgG[cell]
                val bV = bgB[cell]
                val lum = 0.299f * rV + 0.587f * gV + 0.114f * bV
                val sat = max(rV, max(gV, bV)) - min(rV, min(gV, bV))
                if (lum < 215f || sat > 12f) return false
                rs[k - start] = rV
                gs[k - start] = gV
                bs[k - start] = bV
                if (k > start && k < end - 1 && inkRatio[cell] > 0.008f) inkInner++
            }
            val std = max(RecognizerUtils.stdDev(rs), max(RecognizerUtils.stdDev(gs), RecognizerUtils.stdDev(bs)))
            if (std > 6.5f) return false
            val firstCell = if (isRow) fixedIdx * gw + start else start * gw + fixedIdx
            val lastCell = if (isRow) fixedIdx * gw + (end - 1) else (end - 1) * gw + fixedIdx
            val cornersBlank = inkRatio[firstCell] < 0.015f && inkRatio[lastCell] < 0.015f
            val innerCount = max(1, len - 2)
            return cornersBlank && (inkInner.toFloat() / innerCount) >= 0.78f
        }

        fun lineFillRatio(isRow: Boolean, fixedIdx: Int): Float {
            val start = if (isRow) cStart else rStart
            val end = if (isRow) cEnd else rEnd
            var cnt = 0
            for (k in start until end) {
                val i = if (isRow) fixedIdx * gw + k else k * gw + fixedIdx
                val lum = 0.299f * bgR[i] + 0.587f * bgG[i] + 0.114f * bgB[i]
                val sat = max(bgR[i], max(bgG[i], bgB[i])) - min(bgR[i], min(bgG[i], bgB[i]))
                if (lum < 242f || sat > 10f || inkRatio[i] >= 0.015f) cnt++
            }
            return cnt.toFloat() / max(1, end - start)
        }

        if (overrideW == null || overrideH == null) {
            if (rEnd - rStart > 6 && stripLine(isRow = true, fixedIdx = rStart)) rStart++
            if (rEnd - rStart > 6 && stripLine(isRow = true, fixedIdx = rEnd - 1)) rEnd--
            if (cEnd - cStart > 6 && stripLine(isRow = false, fixedIdx = cStart)) cStart++
            if (cEnd - cStart > 6 && stripLine(isRow = false, fixedIdx = cEnd - 1)) cEnd--

            if (rEnd - rStart > 6 && lineFillRatio(true, rStart) == 0f && lineFillRatio(true, rStart + 1) > 0.70f) rStart++
            if (rEnd - rStart > 6 && lineFillRatio(true, rEnd - 1) == 0f && lineFillRatio(true, rEnd - 2) > 0.70f) rEnd--
            if (cEnd - cStart > 6 && lineFillRatio(false, cStart) == 0f && lineFillRatio(false, cStart + 1) > 0.70f) cStart++
            if (cEnd - cStart > 6 && lineFillRatio(false, cEnd - 1) == 0f && lineFillRatio(false, cEnd - 2) > 0.70f) cEnd--
        }

        val outW = cEnd - cStart
        val outH = rEnd - rStart
        if (outW < 5 || outH < 5) return null

        var coloredCnt = 0
        var coloredWithInk = 0
        for (r in rStart until rEnd) {
            for (c in cStart until cEnd) {
                val i = r * gw + c
                val lum = 0.299f * bgR[i] + 0.587f * bgG[i] + 0.114f * bgB[i]
                val sat = max(bgR[i], max(bgG[i], bgB[i])) - min(bgR[i], min(bgG[i], bgB[i]))
                if (lum < 236f || sat > 16f) {
                    coloredCnt++
                    if (inkRatio[i] > 0.02f) coloredWithInk++
                }
            }
        }
        val hasTextCodes = coloredCnt > 5 && (coloredWithInk.toFloat() / coloredCnt) > 0.35f

        val cells = MutableList<String?>(outW * outH) { null }
        val isWhiteBgCell = BooleanArray(outW * outH)
        for (rr in 0 until outH) {
            for (cc in 0 until outW) {
                val srcI = (rStart + rr) * gw + (cStart + cc)
                val lum = 0.299f * bgR[srcI] + 0.587f * bgG[srcI] + 0.114f * bgB[srcI]
                val sat = max(bgR[srcI], max(bgG[srcI], bgB[srcI])) - min(bgR[srcI], min(bgG[srcI], bgB[srcI]))
                val isWhite = lum >= 242f && sat <= 10f
                if (isWhite) {
                    isWhiteBgCell[rr * outW + cc] = true
                    if (hasTextCodes && inkRatio[srcI] >= 0.015f) {
                        cells[rr * outW + cc] = RecognizerUtils.matchNearestCode(
                            bgR[srcI].roundToInt(), bgG[srcI].roundToInt(), bgB[srcI].roundToInt(), paletteRepo.palette
                        )
                    }
                } else {
                    cells[rr * outW + cc] = RecognizerUtils.matchNearestCode(
                        bgR[srcI].roundToInt(), bgG[srcI].roundToInt(), bgB[srcI].roundToInt(), paletteRepo.palette
                    )
                }
            }
        }

        if (!hasTextCodes) {
            fillEnclosedWhiteBeads(cells, isWhiteBgCell, bgR, bgG, bgB, outW, outH, gw, rStart, cStart, paletteRepo)
        }

        val pattern = BeadPattern(name = title, width = outW, height = outH, cells = cells)
        return RecognitionResult(
            pattern = pattern,
            detectedType = DetectedSourceType.EXTERNAL_CHART,
            confidenceLabel = if (hasTextCodes) "已锁定标准格线 · 避让字码采色" else "已锁定高清网格线",
            hasCellTextCodes = hasTextCodes,
            detectedPitchPx = (px + py) * 0.5f,
            suggestedSlot = PhotoSlot.REFERENCE,
            markCompletedByDefault = false
        )
    }

    private fun collectGridPositions(phase: Float, pitch: Float, limit: Int): ArrayList<Float> {
        val out = ArrayList<Float>()
        val kMin = floor((-phase / pitch).toDouble()).toInt()
        val kMax = ceil(((limit - phase) / pitch).toDouble()).toInt()
        for (k in kMin..kMax) {
            val pos = phase + k * pitch
            if (pos >= 0f && pos < limit.toFloat()) out.add(pos)
        }
        return out
    }

    private fun fillEnclosedWhiteBeads(
        cells: MutableList<String?>,
        isWhiteBgCell: BooleanArray,
        bgR: FloatArray,
        bgG: FloatArray,
        bgB: FloatArray,
        outW: Int,
        outH: Int,
        gw: Int,
        rStart: Int,
        cStart: Int,
        paletteRepo: PaletteRepository
    ) {
        val outerBg = BooleanArray(outW * outH)
        val q = ArrayDeque<Int>()
        for (cc in 0 until outW) {
            if (isWhiteBgCell[cc]) { outerBg[cc] = true; q.addLast(cc) }
            val bot = (outH - 1) * outW + cc
            if (isWhiteBgCell[bot] && !outerBg[bot]) { outerBg[bot] = true; q.addLast(bot) }
        }
        for (rr in 0 until outH) {
            val left = rr * outW
            if (isWhiteBgCell[left] && !outerBg[left]) { outerBg[left] = true; q.addLast(left) }
            val right = rr * outW + (outW - 1)
            if (isWhiteBgCell[right] && !outerBg[right]) { outerBg[right] = true; q.addLast(right) }
        }
        while (q.isNotEmpty()) {
            val cur = q.removeFirst()
            val cr = cur / outW
            val cc = cur % outW
            val nbrs = intArrayOf(
                if (cr > 0) cur - outW else -1,
                if (cr + 1 < outH) cur + outW else -1,
                if (cc > 0) cur - 1 else -1,
                if (cc + 1 < outW) cur + 1 else -1
            )
            for (nIdx in nbrs) {
                if (nIdx >= 0 && isWhiteBgCell[nIdx] && !outerBg[nIdx]) {
                    outerBg[nIdx] = true
                    q.addLast(nIdx)
                }
            }
        }
        for (i in cells.indices) {
            if (isWhiteBgCell[i] && !outerBg[i]) {
                val srcI = (rStart + i / outW) * gw + (cStart + i % outW)
                cells[i] = RecognizerUtils.matchNearestCode(
                    bgR[srcI].roundToInt(), bgG[srcI].roundToInt(), bgB[srcI].roundToInt(), paletteRepo.palette
                )
            }
        }
    }
}
