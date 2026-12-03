package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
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
 * High-speed spectral & DP cut-aligned pixel-art grid detector:
 * - Goertzel recurrence eliminates ~1.4M per-pixel trig calls during spectral peak finding
 * - Flat primitive DP tables replace boxed HashMap chains in axis cut localization
 * - 2D integral prefix sums compute cell interior std-dev in O(1) across candidate grid pairs
 */
internal object PixelArtGridDetector {

    private data class AxisScore(
        val count: Int,
        val rankScore: Float,
        val rawRatio: Float,
        val bestPh: Float
    )

    private class RgbIntegralStats(rgb: IntArray, val w: Int, val h: Int) {
        private val stride = w + 1
        private val prefR = LongArray((h + 1) * stride)
        private val prefG = LongArray((h + 1) * stride)
        private val prefB = LongArray((h + 1) * stride)
        private val prefR2 = LongArray((h + 1) * stride)
        private val prefG2 = LongArray((h + 1) * stride)
        private val prefB2 = LongArray((h + 1) * stride)

        init {
            for (y in 0 until h) {
                val srcRow = y * w
                val curRow = (y + 1) * stride
                val prevRow = y * stride
                var rowR = 0L; var rowG = 0L; var rowB = 0L
                var rowR2 = 0L; var rowG2 = 0L; var rowB2 = 0L
                for (x in 0 until w) {
                    val p = rgb[srcRow + x]
                    val r = argbRed(p).toLong()
                    val g = argbGreen(p).toLong()
                    val b = argbBlue(p).toLong()
                    rowR += r; rowG += g; rowB += b
                    rowR2 += r * r; rowG2 += g * g; rowB2 += b * b
                    val dst = curRow + x + 1
                    val above = prevRow + x + 1
                    prefR[dst] = prefR[above] + rowR
                    prefG[dst] = prefG[above] + rowG
                    prefB[dst] = prefB[above] + rowB
                    prefR2[dst] = prefR2[above] + rowR2
                    prefG2[dst] = prefG2[above] + rowG2
                    prefB2[dst] = prefB2[above] + rowB2
                }
            }
        }

        private fun rectSum(pref: LongArray, x0: Int, y0: Int, x1: Int, y1: Int): Double {
            val br = y1 * stride + x1
            val tr = y0 * stride + x1
            val bl = y1 * stride + x0
            val tl = y0 * stride + x0
            return (pref[br] - pref[tr] - pref[bl] + pref[tl]).toDouble()
        }

        fun boxMeanChannelStd(x0: Int, y0: Int, x1: Int, y1: Int): Float {
            val cnt = (y1 - y0) * (x1 - x0)
            if (cnt < 2) return 0f
            val invN = 1.0 / cnt
            val mr = rectSum(prefR, x0, y0, x1, y1) * invN
            val mg = rectSum(prefG, x0, y0, x1, y1) * invN
            val mb = rectSum(prefB, x0, y0, x1, y1) * invN
            val vr = max(0.0, rectSum(prefR2, x0, y0, x1, y1) * invN - mr * mr)
            val vg = max(0.0, rectSum(prefG2, x0, y0, x1, y1) * invN - mg * mg)
            val vb = max(0.0, rectSum(prefB2, x0, y0, x1, y1) * invN - mb * mb)
            return ((sqrt(vr) + sqrt(vg) + sqrt(vb)) / 3.0).toFloat()
        }
    }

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

        val candsX = topSpectralPitches(dx, minP = max(4f, w / 240f), maxP = min(64f, w / 12f))
        val candsY = topSpectralPitches(dy, minP = max(4f, h / 240f), maxP = min(64f, h / 12f))
        val xsCounts = expandCandidateCounts(candsX, w)
        val ysCounts = expandCandidateCounts(candsY, h)

        val scoredX = xsCounts.map { gw -> scoreAxisGrid(dx, w, gw) }
            .sortedByDescending { it.rankScore }.take(18)

        val scoredY = ysCounts.map { gh -> scoreAxisGrid(dy, h, gh) }
            .sortedByDescending { it.rankScore }.take(18)

        if (scoredX.isEmpty() || scoredY.isEmpty()) return null

        val integralStats = RgbIntegralStats(rgb, w, h)
        val xCutsCache = HashMap<Int, IntArray>(scoredX.size)
        val yCutsCache = HashMap<Int, IntArray>(scoredY.size)
        val dpSxCache = HashMap<Int, Float>(scoredX.size)
        val dpSyCache = HashMap<Int, Float>(scoredY.size)
        var bestGw = scoredX[0].count
        var bestGh = max(12, (bestGw.toFloat() * h / max(1, w)).roundToInt()).coerceIn(12, 240)
        var bestPhX = scoredX[0].bestPh
        var bestPhY = 0f
        var bestEdgeScore = scoredX[0].rawRatio
        var bestIntra = 99f
        var bestJoint = -1f

        for ((gw, sx, rx, phX) in scoredX) {
            val px = w.toFloat() / gw
            for ((gh, sy, ry, phY) in scoredY) {
                val py = h.toFloat() / gh
                val aspectErr = abs(px - py) / max(px, py)
                if (aspectErr > 0.13f) continue
                val xCuts = xCutsCache.getOrPut(gw) { computeLocalCutBounds(dx, w, gw, phX) }
                val yCuts = yCutsCache.getOrPut(gh) { computeLocalCutBounds(dy, h, gh, phY) }
                val dpSx = dpSxCache.getOrPut(gw) { scoreDpCutsAxis(dx, xCuts, w) }
                val dpSy = dpSyCache.getOrPut(gh) { scoreDpCutsAxis(dy, yCuts, h) }
                val sxEff = 0.40f * sx + 0.60f * dpSx
                val syEff = 0.40f * sy + 0.60f * dpSy
                val (medIntra, intraMix) = measureCutAlignedIntraStats(integralStats, gw, gh, xCuts, yCuts)
                val rawEdge = (rx + ry) * (1f - 1.5f * aspectErr)
                val resBonus = 1f + 0.08f * (ln(max(16, gw * gh) / 1024.0) / ln(2.0)).toFloat()
                val joint = ((sxEff + syEff) * (1f - 2.8f * aspectErr) / (1f + 0.45f * max(0f, intraMix - 1.5f))) * resBonus
                if (joint > bestJoint) {
                    bestJoint = joint
                    bestGw = gw
                    bestGh = gh
                    bestPhX = phX
                    bestPhY = phY
                    bestEdgeScore = rawEdge
                    bestIntra = medIntra
                }
            }
        }
        if (bestJoint < 0f) {
            val xcFb = computeLocalCutBounds(dx, w, bestGw, bestPhX)
            val ycFb = computeLocalCutBounds(dy, h, bestGh, bestPhY)
            bestIntra = measureCutAlignedIntraStats(integralStats, bestGw, bestGh, xcFb, ycFb).first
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

    fun computeLocalCutBounds(grad: FloatArray, dimLen: Int, count: Int, phase: Float): IntArray {
        val pitch = dimLen.toFloat() / count
        val off = if (phase > pitch * 0.5f) phase - pitch else phase
        val cuts = IntArray(count + 1)
        cuts[0] = 0
        cuts[count] = dimLen

        val nG = grad.size
        if (count <= 1 || pitch < 4.0f || nG < count * 2) {
            for (c in 1 until count) {
                val nom = (off + c * pitch).roundToInt()
                cuts[c] = nom.coerceIn(cuts[c - 1] + 1, dimLen - (count - c))
            }
            return cuts
        }

        val gradRef = max(2.0f, RecognizerUtils.percentileSorted(grad.copyOf(), 0.90f))
        val minStep = max(2, floor(pitch * 0.72f).toInt())
        val maxStep = max(minStep + 1, ceil(pitch * 1.28f).toInt())
        val win = max(4, (pitch * 0.45f).roundToInt() + 3)

        val nom1 = (off + pitch).roundToInt()
        var lo1 = max(1, nom1 - win)
        var hi1 = min(dimLen - (count - 1), nom1 + win)
        if (lo1 > hi1) {
            lo1 = nom1.coerceIn(1, max(1, dimLen - (count - 1)))
            hi1 = lo1
        }

        val widthDp = dimLen + 1
        var dpPrev = DoubleArray(widthDp) { Double.NEGATIVE_INFINITY }
        var dpCur = DoubleArray(widthDp) { Double.NEGATIVE_INFINITY }
        val back = IntArray(count * widthDp) { -1 }

        val invWin = 1.0 / max(2, win)
        val invPitch = 1.0 / pitch
        for (x in lo1..hi1) {
            val k = x - 1
            val gVal = if (k in 0 until nG) grad[k].toDouble() else 0.0
            val pen = 0.08 * gradRef * ((x - nom1) * invWin) * ((x - nom1) * invWin)
            dpPrev[x] = gVal - pen
        }
        var prevMin = lo1
        var prevMax = hi1

        for (c in 2 until count) {
            val nom = (off + c * pitch).roundToInt()
            val lo = max(c, max(prevMin + minStep, nom - win))
            val hi = min(dimLen - (count - c), min(prevMax + maxStep, nom + win))
            var curMin = Int.MAX_VALUE
            var curMax = Int.MIN_VALUE
            val backOff = c * widthDp

            if (lo <= hi) {
                for (x in lo..hi) {
                    val k = x - 1
                    val gVal = if (k in 0 until nG) grad[k].toDouble() else 0.0
                    val ancNorm = (x - nom) * invWin
                    val ancPen = 0.05 * gradRef * ancNorm * ancNorm
                    var bestV = Double.NEGATIVE_INFINITY
                    var bestP = -1
                    val pLo = max(prevMin, x - maxStep)
                    val pHi = min(prevMax, x - minStep)
                    for (pxPos in pLo..pHi) {
                        val pv = dpPrev[pxPos]
                        if (pv == Double.NEGATIVE_INFINITY) continue
                        val step = x - pxPos
                        val diffNorm = (step - pitch) * invPitch
                        val stepPen = 0.24 * gradRef * diffNorm * diffNorm
                        val valScore = pv + gVal - ancPen - stepPen
                        if (valScore > bestV) {
                            bestV = valScore
                            bestP = pxPos
                        }
                    }
                    if (bestP >= 0) {
                        dpCur[x] = bestV
                        back[backOff + x] = bestP
                        if (x < curMin) curMin = x
                        if (x > curMax) curMax = x
                    }
                }
            }
            if (curMin > curMax) {
                var bestP = prevMin
                var bestPv = Double.NEGATIVE_INFINITY
                for (pk in prevMin..prevMax) {
                    val pv = dpPrev[pk]
                    if (pv > bestPv) {
                        bestPv = pv
                        bestP = pk
                    }
                }
                val fbX = (bestP + pitch).roundToInt().coerceIn(bestP + 1, dimLen - (count - c))
                dpCur[fbX] = bestPv
                back[backOff + fbX] = bestP
                curMin = fbX
                curMax = fbX
            }
            dpPrev.fill(Double.NEGATIVE_INFINITY, prevMin, prevMax + 1)
            val tmp = dpPrev
            dpPrev = dpCur
            dpCur = tmp
            prevMin = curMin
            prevMax = curMax
        }

        var bestEndVal = Double.NEGATIVE_INFINITY
        var bestLast = prevMin
        val tailMinSafe = max(1, (pitch * 0.35f).roundToInt())
        for (pxPos in prevMin..prevMax) {
            val pv = dpPrev[pxPos]
            if (pv == Double.NEGATIVE_INFINITY) continue
            val tailSpan = dimLen - pxPos
            val diffNorm = (tailSpan - pitch) / pitch
            var tailPen = 0.14 * gradRef * diffNorm * diffNorm
            if (tailSpan < tailMinSafe) tailPen += gradRef * 1.5
            val v = pv - tailPen
            if (v > bestEndVal) {
                bestEndVal = v
                bestLast = pxPos
            }
        }

        var cur = bestLast
        for (c in count - 1 downTo 2) {
            cuts[c] = cur
            val parent = back[c * widthDp + cur]
            cur = if (parent >= 0) parent else max(1, cur - pitch.roundToInt())
        }
        cuts[1] = cur
        return cuts
    }

    private fun topSpectralPitches(profile: FloatArray, minP: Float, maxP: Float, topK: Int = 5): List<Float> {
        val n = profile.size
        if (n < 24) return emptyList()
        var mean = 0.0
        for (v in profile) mean += v
        mean /= n
        val centered = DoubleArray(n) { profile[it] - mean }
        // Goertzel recurrence computes exact squared DFT magnitude across candidate frequencies using 1 cos/step
        val fMin = 1.0 / maxP
        val fMax = 1.0 / minP
        val steps = 360
        val candPitch = FloatArray(steps + 1)
        val candMag = DoubleArray(steps + 1)
        for (s in 0..steps) {
            val f = fMin + (fMax - fMin) * s / steps
            val coeff = 2.0 * cos(2.0 * PI * f)
            var q1 = 0.0
            var q2 = 0.0
            for (i in 0 until n) {
                val q0 = centered[i] + coeff * q1 - q2
                q2 = q1
                q1 = q0
            }
            candPitch[s] = (1.0 / f).toFloat()
            candMag[s] = q1 * q1 + q2 * q2 - coeff * q1 * q2
        }
        val order = Array(steps + 1) { it }
        order.sortWith { a, b -> candMag[b].compareTo(candMag[a]) }
        val out = ArrayList<Float>(topK)
        for (idx in order) {
            val p = candPitch[idx]
            if (out.none { abs(it - p) <= 0.6f }) {
                out.add(p)
                if (out.size >= topK) break
            }
        }
        return out
    }

    private fun expandCandidateCounts(pitches: List<Float>, dim: Int): List<Int> {
        val counts = LinkedHashSet<Int>()
        val mults = floatArrayOf(1f, 2f, 3f, 4f, 0.5f, 1f / 3f, 0.25f)
        for (p in pitches) {
            for (m in mults) {
                val pEff = p * m
                if (pEff in 4f..(dim / 12f)) {
                    val est = (dim / pEff).roundToInt()
                    for (dc in -1..1) {
                        val c = est + dc
                        if (c in 12..min(240, dim / 3)) counts.add(c)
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

    private fun scoreDpCutsAxis(grad: FloatArray, cuts: IntArray, dimLen: Int): Float {
        val count = cuts.size - 1
        if (count < 8) return 0f
        val nG = grad.size
        val pitch = dimLen.toFloat() / count
        val tol = if (pitch >= 6.5f) -1..1 else 0..0
        val bVals = FloatArray(max(1, count - 1))
        val eMask = BooleanArray(nG)
        var totalGrad = 0f
        for (v in grad) totalGrad += v
        totalGrad = max(1e-6f, totalGrad)
        val gradP92 = RecognizerUtils.percentileSorted(grad.copyOf(), 0.92f)
        val peakThr = max(1.2f, gradP92 * 0.22f)

        var bSum = 0f
        var peakHits = 0
        for (k in 1 until count) {
            val bIdx = (cuts[k] - 1).coerceIn(0, nG - 1)
            var mx = 0f
            for (d in tol) {
                val gi = (bIdx + d).coerceIn(0, nG - 1)
                if (grad[gi] > mx) mx = grad[gi]
                eMask[gi] = true
            }
            bVals[k - 1] = mx
            bSum += mx
            if (mx >= peakThr) peakHits++
        }
        var capSum = 0f
        var covCnt = 0
        for (gi in 0 until nG) {
            if (eMask[gi]) {
                capSum += grad[gi]
                covCnt++
            }
        }
        val capFrac = capSum / totalGrad
        val covFrac = covCnt.toFloat() / max(1, nG)
        val normCap = max(0f, (capFrac - covFrac) / max(0.15f, 1f - covFrac))

        var mSum = 0f
        for (k in 0 until count) {
            val midIdx = ((cuts[k] + cuts[k + 1]) / 2).coerceIn(0, nG - 1)
            mSum += grad[midIdx]
        }
        val bMean = bSum / max(1, count - 1)
        val bMed = RecognizerUtils.percentileSorted(bVals, 0.50f)
        val bP85 = RecognizerUtils.percentileSorted(bVals, 0.85f)
        val mMean = mSum / max(1, count)
        val rawRatio = (0.75f * bMean + 0.45f * bP85 + 0.50f * bMed) / max(0.35f, mMean)
        val activeFrac = (peakHits.toFloat() / max(1, count - 1)).toDouble().pow(1.4).toFloat()
        return (normCap * normCap * normCap) * (0.28f + 0.72f * activeFrac) * min(8f, ln(1.0 + rawRatio).toFloat())
    }

    private fun scoreAxisGrid(grad: FloatArray, dimLen: Int, count: Int): AxisScore {
        if (count < 8 || count > dimLen / 3) return AxisScore(count, 0f, 0f, 0f)
        val pitch = dimLen.toFloat() / count
        val nPh = max(6, min(20, (pitch * 1.5f).roundToInt()))
        val nG = grad.size
        var bestScore = 0f
        var bestRatio = 0f
        var bestPh = 0f
        val bVals = FloatArray(max(1, count - 1))
        val bSorted = FloatArray(max(1, count - 1))
        val innerOffsets = if (pitch >= 5.5f) floatArrayOf(0.30f, 0.50f, 0.70f) else floatArrayOf(0.50f)
        val tol = when {
            pitch >= 13.5f -> -2..2
            pitch >= 6.5f -> -1..1
            else -> 0..0
        }
        var totalGrad = 0f
        for (v in grad) totalGrad += v
        totalGrad = max(1e-6f, totalGrad)
        val gradP92 = RecognizerUtils.percentileSorted(grad.copyOf(), 0.92f)
        val peakThr = max(1.2f, gradP92 * 0.22f)
        val eMask = BooleanArray(nG)

        for (phi in 0 until nPh) {
            val ph = phi * (pitch / nPh)
            eMask.fill(false)
            var bSum = 0f
            var peakHits = 0
            for (k in 1 until count) {
                val bIdx = ((ph + k * pitch).roundToInt() - 1).coerceIn(0, nG - 1)
                var mx = 0f
                for (d in tol) {
                    val gi = (bIdx + d).coerceIn(0, nG - 1)
                    if (grad[gi] > mx) mx = grad[gi]
                    eMask[gi] = true
                }
                bVals[k - 1] = mx
                bSum += mx
                if (mx >= peakThr) peakHits++
            }
            var capSum = 0f
            var covCnt = 0
            for (gi in 0 until nG) {
                if (eMask[gi]) {
                    capSum += grad[gi]
                    covCnt++
                }
            }
            val capFrac = capSum / totalGrad
            val covFrac = covCnt.toFloat() / max(1, nG)
            val normCap = max(0f, (capFrac - covFrac) / max(0.15f, 1f - covFrac))

            var mSum = 0f
            for (k in 0 until count) {
                var cMax = 0f
                for (off in innerOffsets) {
                    val mIdx = (ph + (k + off) * pitch).roundToInt().coerceIn(0, nG - 1)
                    if (grad[mIdx] > cMax) cMax = grad[mIdx]
                }
                mSum += cMax
            }
            val bMean = bSum / max(1, count - 1)
            bVals.copyInto(bSorted)
            val bMed = RecognizerUtils.percentileSorted(bSorted, 0.50f)
            val bP85 = RecognizerUtils.percentileSorted(bSorted, 0.85f)
            val mMean = mSum / max(1, count)
            val rawRatio = (0.75f * bMean + 0.45f * bP85 + 0.50f * bMed) / max(0.35f, mMean)
            val activeFrac = (peakHits.toFloat() / max(1, count - 1)).toDouble().pow(1.4).toFloat()
            val score = (normCap * normCap * normCap) * (0.28f + 0.72f * activeFrac) * min(8f, ln(1.0 + rawRatio).toFloat())
            if (score > bestScore) {
                bestScore = score
                bestRatio = rawRatio
                bestPh = ph
            }
        }
        return AxisScore(count, bestScore, bestRatio, bestPh)
    }

    private fun measureCutAlignedIntraStats(
        stats: RgbIntegralStats,
        gw: Int,
        gh: Int,
        xCuts: IntArray,
        yCuts: IntArray
    ): Pair<Float, Float> {
        val w = stats.w
        val h = stats.h
        val px = w.toFloat() / gw
        val py = h.toFloat() / gh
        val marginX = if (px >= 10f) 0.22f else 0.14f
        val marginY = if (py >= 10f) 0.22f else 0.14f
        val stepR = max(1, gh / 32)
        val stepC = max(1, gw / 32)
        val stds = FloatArray(((gh + stepR - 1) / stepR) * ((gw + stepC - 1) / stepC) + 4)
        var stdCnt = 0
        var sumStd = 0f
        for (r in 0 until gh step stepR) {
            val ry0 = yCuts[r]; val ry1 = yCuts[r + 1]
            val spanY = max(1, ry1 - ry0)
            val y0 = (ry0 + (spanY * marginY).roundToInt()).coerceIn(0, h - 1)
            val y1 = (ry1 - (spanY * marginY).roundToInt()).coerceIn(y0 + 1, h)
            for (c in 0 until gw step stepC) {
                val cx0 = xCuts[c]; val cx1 = xCuts[c + 1]
                val spanX = max(1, cx1 - cx0)
                val x0 = (cx0 + (spanX * marginX).roundToInt()).coerceIn(0, w - 1)
                val x1 = (cx1 - (spanX * marginX).roundToInt()).coerceIn(x0 + 1, w)
                if ((y1 - y0) * (x1 - x0) < 2) continue
                val s = stats.boxMeanChannelStd(x0, y0, x1, y1)
                stds[stdCnt++] = s
                sumStd += s
            }
        }
        if (stdCnt == 0) return 99f to 99f
        val trimmed = stds.copyOf(stdCnt).also { it.sort() }
        val med = RecognizerUtils.percentileSorted(trimmed, 0.50f)
        val p80 = RecognizerUtils.percentileSorted(trimmed, 0.80f)
        val p92 = RecognizerUtils.percentileSorted(trimmed, 0.92f)
        val mean = sumStd / stdCnt
        val mix = 0.45f * p92 + 0.30f * p80 + 0.25f * mean
        return med to mix
    }
}
