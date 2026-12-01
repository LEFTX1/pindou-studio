package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.converter.BeadGridRefiner
import com.pindoustudio.app.engine.converter.OklabQuantizer
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.engine.converter.linearAvgToRgb
import com.pindoustudio.app.engine.converter.srgbToLin
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PhotoSlot
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal data class PixelGridDetection(
    val gw: Int,
    val gh: Int,
    val pitchX: Float,
    val pitchY: Float,
    val phaseX: Float,
    val phaseY: Float,
    val edgeScore: Float,
    val medianIntraStd: Float,
    val isPixelArt: Boolean
)

/**
 * Pure-offline ungridded pixel-art / AI-bead-art grid aligner:
 * Recovers fractional block pitch & origin phase via harmonic-expanded spectral/transition
 * analysis + interior plateau verification, then extracts crisp glint-preserving MARD 221 cells.
 */
internal object PixelArtGridAligner {

    fun detectPixelGrid(rgb: IntArray, w: Int, h: Int): PixelGridDetection? {
        if (w < 32 || h < 32) return null
        val dx = FloatArray(w - 1)
        val dy = FloatArray(h - 1)

        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w - 1) {
                val p1 = rgb[rowOff + x]
                val p2 = rgb[rowOff + x + 1]
                dx[x] += (abs(argbRed(p1) - argbRed(p2)) +
                    abs(argbGreen(p1) - argbGreen(p2)) +
                    abs(argbBlue(p1) - argbBlue(p2))).toFloat()
            }
        }
        val invH = 1f / h
        for (x in dx.indices) dx[x] *= invH

        for (y in 0 until h - 1) {
            val r1 = y * w
            val r2 = (y + 1) * w
            var rowSum = 0f
            for (x in 0 until w) {
                val p1 = rgb[r1 + x]
                val p2 = rgb[r2 + x]
                rowSum += (abs(argbRed(p1) - argbRed(p2)) +
                    abs(argbGreen(p1) - argbGreen(p2)) +
                    abs(argbBlue(p1) - argbBlue(p2))).toFloat()
            }
            dy[y] = rowSum / w
        }

        val candsX = topSpectralPitches(dx, minP = max(4f, w / 160f), maxP = min(64f, w / 12f))
        val candsY = topSpectralPitches(dy, minP = max(4f, h / 160f), maxP = min(64f, h / 12f))
        val xsCounts = expandCandidateCounts(candsX, w)
        val ysCounts = expandCandidateCounts(candsY, h)

        val scoredX = xsCounts.map { gw ->
            val (ratio, ph) = scoreAxisGrid(dx, w, gw)
            Triple(gw, ratio, ph)
        }.sortedByDescending { it.second }.take(12)

        val scoredY = ysCounts.map { gh ->
            val (ratio, ph) = scoreAxisGrid(dy, h, gh)
            Triple(gh, ratio, ph)
        }.sortedByDescending { it.second }.take(12)

        if (scoredX.isEmpty() || scoredY.isEmpty()) return null

        var bestGw = scoredX[0].first
        var bestGh = max(12, (bestGw.toFloat() * h / max(1, w)).roundToInt()).coerceIn(12, 160)
        var bestPhX = scoredX[0].third
        var bestPhY = 0f
        var bestEdgeScore = scoredX[0].second
        var bestIntra = 99f
        var bestJoint = -1f

        for ((gw, rx, phX) in scoredX) {
            val px = w.toFloat() / gw
            for ((gh, ry, phY) in scoredY) {
                val py = h.toFloat() / gh
                val aspectErr = abs(px - py) / max(px, py)
                if (aspectErr > 0.14f) continue
                val intra = measureMedianIntraStd(rgb, w, h, gw, gh)
                val rawEdge = (rx + ry) * (1f - 1.5f * aspectErr)
                val resBonus = 1f + 0.18f * (ln(max(16, gw * gh) / 1024.0) / ln(2.0)).toFloat()
                val joint = (rawEdge / (1f + 0.45f * max(0f, intra - 1.2f))) * resBonus
                if (joint > bestJoint) {
                    bestJoint = joint
                    bestGw = gw
                    bestGh = gh
                    bestPhX = phX
                    bestPhY = phY
                    bestEdgeScore = rawEdge
                    bestIntra = intra
                }
            }
        }
        if (bestJoint < 0f) {
            bestIntra = measureMedianIntraStd(rgb, w, h, bestGw, bestGh)
        }
        val isPixelArt = bestEdgeScore >= 4.2f && bestIntra <= 9.5f
        return PixelGridDetection(
            gw = bestGw,
            gh = bestGh,
            pitchX = w.toFloat() / bestGw,
            pitchY = h.toFloat() / bestGh,
            phaseX = bestPhX,
            phaseY = bestPhY,
            edgeScore = bestEdgeScore,
            medianIntraStd = bestIntra,
            isPixelArt = isPixelArt
        )
    }

    fun tryRecognizePixelArt(
        rgb: IntArray,
        alpha: IntArray,
        hasAlpha: Boolean,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository,
        title: String,
        forcePixelArt: Boolean,
        overrideW: Int?,
        overrideH: Int?,
        maxColors: Int = 22
    ): RecognitionResult? {
        val det = detectPixelGrid(rgb, w, h) ?: if (forcePixelArt) {
            val gwFallback = (overrideW ?: min(64, max(16, w / 16))).coerceIn(12, 160)
            val ghFallback = (overrideH ?: max(12, (gwFallback.toFloat() * h / w).roundToInt())).coerceIn(12, 160)
            PixelGridDetection(gwFallback, ghFallback, w.toFloat() / gwFallback, h.toFloat() / ghFallback, 0f, 0f, 5f, 4f, true)
        } else return null

        if (!forcePixelArt && !det.isPixelArt) return null

        val useAuto = overrideW == null && overrideH == null
        val gw = (overrideW ?: det.gw).coerceIn(12, 160)
        val gh = (overrideH ?: det.gh).coerceIn(12, 160)
        val phX = if (useAuto) det.phaseX else 0f
        val phY = if (useAuto) det.phaseY else 0f

        val px = w.toFloat() / gw
        val py = h.toFloat() / gh
        val offX = if (phX > px * 0.5f) phX - px else phX
        val offY = if (phY > py * 0.5f) phY - py else phY

        val nCells = gw * gh
        val sampledRgb = IntArray(nCells)
        val mask = BooleanArray(nCells)
        for (r in 0 until gh) {
            val y0 = max(0, (offY + r * py).roundToInt())
            val y1 = min(h, max(y0 + 1, (offY + (r + 1) * py).roundToInt()))
            val ym0 = y0 + max(0, (y1 - y0) / 5)
            val ym1 = max(ym0 + 1, y1 - max(0, (y1 - y0) / 5))
            for (c in 0 until gw) {
                val x0 = max(0, (offX + c * px).roundToInt())
                val x1 = min(w, max(x0 + 1, (offX + (c + 1) * px).roundToInt()))
                val xm0 = x0 + max(0, (x1 - x0) / 5)
                val xm1 = max(xm0 + 1, x1 - max(0, (x1 - x0) / 5))
                val cellRes = sampleCoreCell(rgb, alpha, hasAlpha, w, xm0, ym0, xm1, ym1) ?: continue
                val ci = r * gw + c
                sampledRgb[ci] = cellRes
                mask[ci] = true
            }
        }

        val subPal = paletteRepo.filteredPalette(suppressGreenCast = true)
        val palSize = subPal.size
        val table = OklabQuantizer.PaletteLookupTable(subPal)
        val cellLabL = DoubleArray(nCells)
        val cellLabA = DoubleArray(nCells)
        val cellLabB = DoubleArray(nCells)
        val protection = DoubleArray(nCells)
        for (i in 0 until nCells) {
            if (!mask[i]) continue
            val col = sampledRgb[i]
            val lab = PaletteRepository.rgbToLab(argbRed(col), argbGreen(col), argbBlue(col))
            cellLabL[i] = lab[0]; cellLabA[i] = lab[1]; cellLabB[i] = lab[2]
            protection[i] = 0.65
        }

        val deAll = DoubleArray(nCells * palSize)
        val palIdx = IntArray(nCells)
        OklabQuantizer.quantizeInitialGrid(cellLabL, cellLabA, cellLabB, sampledRgb, mask, table, deAll, palIdx)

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

        val protCodes = hashSetOf("H1", "H7")
        BeadGridRefiner.reduceToColorCap(
            palIdx = palIdx,
            mask = mask,
            pal = subPal,
            targetColors = maxColors.coerceIn(6, 32),
            protectedCodes = protCodes,
            protection = protection,
            palDe = palDe
        )

        val cells = List(nCells) { i -> if (mask[i]) subPal[palIdx[i]].code else null }
        val confText = "已锁定原生像素格 ${gw}×${gh}（节距 %.2fpx · 平台纯度 %.2f）".format(px, det.medianIntraStd)
        return RecognitionResult(
            pattern = BeadPattern(title, gw, gh, cells),
            detectedType = DetectedSourceType.PIXEL_ART_ALIGNED,
            confidenceLabel = confText,
            hasCellTextCodes = false,
            detectedPitchPx = px,
            suggestedSlot = PhotoSlot.CHART,
            markCompletedByDefault = false
        )
    }

    private fun sampleCoreCell(
        rgb: IntArray,
        alpha: IntArray,
        hasAlpha: Boolean,
        w: Int,
        x0: Int,
        y0: Int,
        x1: Int,
        y1: Int
    ): Int? {
        var fgCnt = 0
        var tot = 0
        var sumR = 0.0; var sumG = 0.0; var sumB = 0.0
        var brCnt = 0; var brR = 0.0; var brG = 0.0; var brB = 0.0
        var dkCnt = 0; var dkR = 0.0; var dkG = 0.0; var dkB = 0.0
        var lumSum = 0.0
        for (y in y0 until y1) {
            val rowOff = y * w
            for (x in x0 until x1) {
                tot++
                val idx = rowOff + x
                if (hasAlpha && alpha[idx] < 128) continue
                fgCnt++
                val col = rgb[idx]
                val r = argbRed(col); val g = argbGreen(col); val b = argbBlue(col)
                sumR += srgbToLin[r]; sumG += srgbToLin[g]; sumB += srgbToLin[b]
                lumSum += (r + g + b) / 3.0
                if (min(r, min(g, b)) >= 225) {
                    brCnt++
                    brR += srgbToLin[r]; brG += srgbToLin[g]; brB += srgbToLin[b]
                }
                if (max(r, max(g, b)) <= 45) {
                    dkCnt++
                    dkR += srgbToLin[r]; dkG += srgbToLin[g]; dkB += srgbToLin[b]
                }
            }
        }
        if (tot == 0 || fgCnt.toFloat() / tot < 0.45f) return null
        val meanLum = lumSum / fgCnt
        if (fgCnt >= 4 && brCnt.toFloat() / fgCnt >= 0.22f && meanLum < 180.0) {
            return linearAvgToRgb(brR, brG, brB, brCnt)
        }
        if (fgCnt >= 4 && dkCnt.toFloat() / fgCnt >= 0.30f && meanLum > 130.0) {
            return linearAvgToRgb(dkR, dkG, dkB, dkCnt)
        }
        return linearAvgToRgb(sumR, sumG, sumB, fgCnt)
    }

    private fun topSpectralPitches(profile: FloatArray, minP: Float, maxP: Float, topK: Int = 5): List<Float> {
        val n = profile.size
        if (n < 24) return emptyList()
        var mean = 0.0
        for (v in profile) mean += v
        mean /= n
        val centered = DoubleArray(n) { profile[it] - mean }
        // Evaluate DFT magnitudes across dense candidate frequencies covering [minP, maxP]
        val fMin = 1.0 / maxP
        val fMax = 1.0 / minP
        val steps = 360
        val candidates = ArrayList<Pair<Float, Double>>(steps)
        for (s in 0..steps) {
            val f = fMin + (fMax - fMin) * s / steps
            val wAngle = 2.0 * PI * f
            var re = 0.0
            var im = 0.0
            for (i in 0 until n) {
                val ang = wAngle * i
                re += centered[i] * cos(ang)
                im -= centered[i] * sin(ang)
            }
            val mag = re * re + im * im
            candidates.add((1.0 / f).toFloat() to mag)
        }
        candidates.sortByDescending { it.second }
        val out = ArrayList<Float>(topK)
        for ((p, _) in candidates) {
            if (out.none { abs(it - p) <= 0.6f }) {
                out.add(p)
                if (out.size >= topK) break
            }
        }
        return out
    }

    private fun expandCandidateCounts(pitches: List<Float>, dim: Int): List<Int> {
        val counts = LinkedHashSet<Int>()
        val mults = floatArrayOf(1f, 2f, 3f, 4f, 5f, 0.5f)
        for (p in pitches) {
            for (m in mults) {
                val pEff = p * m
                if (pEff in 4f..(dim / 12f)) {
                    val est = (dim / pEff).roundToInt()
                    for (dc in -1..1) {
                        val c = est + dc
                        if (c in 12..min(160, dim / 3)) counts.add(c)
                    }
                }
            }
        }
        if (counts.isEmpty()) {
            for (c in intArrayOf(32, 48, 52, 64, 80, 96, 100)) {
                if (c <= dim / 3) counts.add(c)
            }
        }
        return counts.sorted()
    }

    private fun scoreAxisGrid(grad: FloatArray, dimLen: Int, count: Int): Pair<Float, Float> {
        if (count < 8 || count > dimLen / 3) return 0f to 0f
        val pitch = dimLen.toFloat() / count
        val nPh = max(4, min(16, pitch.roundToInt()))
        val nG = grad.size
        var bestRatio = 0f
        var bestPh = 0f
        val bVals = FloatArray(max(1, count - 1))
        for (phi in 0 until nPh) {
            val ph = phi * (pitch / nPh)
            var bSum = 0f
            for (k in 1 until count) {
                val bIdx = ((ph + k * pitch).roundToInt() - 1).coerceIn(0, nG - 1)
                val mx = max(grad[max(0, bIdx - 1)], max(grad[bIdx], grad[min(nG - 1, bIdx + 1)]))
                bVals[k - 1] = mx
                bSum += mx
            }
            var mSum = 0f
            for (k in 0 until count) {
                val mIdx = (ph + (k + 0.5f) * pitch).roundToInt().coerceIn(0, nG - 1)
                mSum += grad[mIdx]
            }
            val bMean = bSum / max(1, count - 1)
            val mMean = mSum / max(1, count)
            val bMed = RecognizerUtils.percentileSorted(bVals.copyOf(), 0.55f)
            val ratio = (bMean + 0.5f * bMed) / max(0.35f, mMean)
            if (ratio > bestRatio) {
                bestRatio = ratio
                bestPh = ph
            }
        }
        return bestRatio to bestPh
    }

    private fun measureMedianIntraStd(rgb: IntArray, w: Int, h: Int, gw: Int, gh: Int): Float {
        val px = w.toFloat() / gw
        val py = h.toFloat() / gh
        val stepR = max(1, gh / 14)
        val stepC = max(1, gw / 14)
        val stds = ArrayList<Float>()
        for (r in 0 until gh step stepR) {
            val y0 = (r * py + py * 0.25f).roundToInt().coerceIn(0, h - 1)
            val y1 = ((r + 1) * py - py * 0.25f).roundToInt().coerceIn(y0 + 1, h)
            for (c in 0 until gw step stepC) {
                val x0 = (c * px + px * 0.25f).roundToInt().coerceIn(0, w - 1)
                val x1 = ((c + 1) * px - px * 0.25f).roundToInt().coerceIn(x0 + 1, w)
                val cnt = (y1 - y0) * (x1 - x0)
                if (cnt < 4) continue
                var sR = 0f; var sG = 0f; var sB = 0f
                for (yy in y0 until y1) {
                    val off = yy * w
                    for (xx in x0 until x1) {
                        val p = rgb[off + xx]
                        sR += argbRed(p); sG += argbGreen(p); sB += argbBlue(p)
                    }
                }
                val mR = sR / cnt; val mG = sG / cnt; val mB = sB / cnt
                var vR = 0f; var vG = 0f; var vB = 0f
                for (yy in y0 until y1) {
                    val off = yy * w
                    for (xx in x0 until x1) {
                        val p = rgb[off + xx]
                        val dr = argbRed(p) - mR; val dg = argbGreen(p) - mG; val db = argbBlue(p) - mB
                        vR += dr * dr; vG += dg * dg; vB += db * db
                    }
                }
                stds.add((sqrt(vR / cnt) + sqrt(vG / cnt) + sqrt(vB / cnt)) / 3f)
            }
        }
        if (stds.isEmpty()) return 99f
        return RecognizerUtils.percentileSorted(stds.toFloatArray(), 0.50f)
    }
}
