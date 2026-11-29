package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

internal data class PitchEstimate(
    val pitch: Float,
    val phase: Float,
    val score: Float,
    val highPass: FloatArray
)

/** Shared pitch-detection, color matching, and stats helpers for chart/craft recognizers. */
internal object RecognizerUtils {

    fun evalFixedPitch(hp: FloatArray, pInit: Float, startIdx: Int, endIdx: Int): Triple<Float, Float, Float> {
        val n = hp.size
        var bestS = -1e9f
        var bestP = pInit
        var bestPh = 0f
        var pSum = 0f
        for (v in hp) pSum += v
        val hpMean = (pSum / max(1, n)) + 1e-6f

        // Test exact lag/div candidate before sub-pixel offsets so exact integer-pitch charts do not tie-break to drifting offsets.
        val dps = floatArrayOf(0f, -0.2f, 0.2f, -0.4f, 0.4f)
        for (dp in dps) {
            val p = pInit + dp
            if (p < 6f) continue
            val nPh = max(14, (p * 2f).roundToInt())
            for (phI in 0 until nPh) {
                val ph = phI * (p / nPh)
                val k0 = ceil(((startIdx - ph) / p).toDouble()).toInt()
                val k1 = floor(((endIdx - ph) / p).toDouble()).toInt()
                if (k1 - k0 < 5) continue

                val lineVals = FloatArray(k1 - k0 + 1)
                var li = 0
                for (k in k0..k1) {
                    val idx = (ph + k * p).roundToInt().coerceIn(1, n - 2)
                    lineVals[li++] = max(hp[idx], max(hp[idx - 1], hp[idx + 1]))
                }
                val midVals = FloatArray(max(1, k1 - k0))
                var mi = 0
                for (k in k0 until k1) {
                    val idx = (ph + (k + 0.5f) * p).roundToInt().coerceIn(0, n - 1)
                    midVals[mi++] = hp[idx]
                }
                val p35 = percentileSorted(lineVals, 0.35f)
                val med = percentileSorted(lineVals, 0.50f)
                val mid = percentileSorted(midVals, 0.50f)
                val score = p35 + 0.4f * med - 1.2f * mid
                if (score > bestS) {
                    bestS = score
                    bestP = p
                    bestPh = ph
                }
            }
        }
        return Triple(bestP, bestPh, bestS / hpMean)
    }

    fun detectFundamentalPitch(sig: FloatArray, minP: Float = 7f, maxP: Float = 110f): PitchEstimate? {
        val n = sig.size
        if (n < 32) return null
        val hp = FloatArray(n)
        for (i in 0 until n) {
            var sum = 0f
            var cnt = 0
            for (d in -2..2) {
                val j = i + d
                if (j in 0 until n) {
                    sum += sig[j]
                    cnt++
                }
            }
            hp[i] = max(0f, sig[i] - sum / max(1, cnt))
        }

        val i0 = (n * 0.08f).roundToInt()
        val i1 = (n * 0.92f).roundToInt()
        val maxLag = min(maxP.toInt(), n / 5)
        if (maxLag <= minP.toInt() + 1) return null

        val ac = FloatArray(maxLag + 1)
        var acMax = 1e-9f
        for (lag in minP.toInt()..maxLag) {
            var sum = 0.0
            val count = n - lag
            for (i in 0 until count) {
                sum += hp[i] * hp[i + lag]
            }
            val v = (sum / max(1, count)).toFloat()
            ac[lag] = v
            if (v > acMax) acMax = v
        }

        val acPeaks = ArrayList<Pair<Float, Float>>()
        for (lag in (minP.toInt() + 1) until maxLag) {
            if (ac[lag] >= ac[lag - 1] && ac[lag] >= ac[lag + 1] && ac[lag] > acMax * 0.12f) {
                acPeaks.add(ac[lag] to lag.toFloat())
            }
        }
        acPeaks.sortByDescending { it.first }

        val candidates = ArrayList<Float>()
        val divs = intArrayOf(1, 2, 3, 4, 5, 6, 8, 10)
        for ((_, lag) in acPeaks.take(8)) {
            for (div in divs) {
                val p = lag / div.toFloat()
                if (p in minP..maxP && candidates.none { abs(it - p) < 0.8f }) {
                    candidates.add(p)
                }
            }
        }
        if (candidates.isEmpty()) return null

        data class ScoredPitch(val p: Float, val ph: Float, val normScore: Float, val p35: Float, val medMid: Float)

        val scored = ArrayList<ScoredPitch>(candidates.size)
        for (p0 in candidates) {
            val (p, ph, normS) = evalFixedPitch(hp, p0, i0, i1)
            val k0 = ceil(((i0 - ph) / p).toDouble()).toInt()
            val k1 = floor(((i1 - ph) / p).toDouble()).toInt()
            if (k1 - k0 < 5) continue
            val lineVals = FloatArray(k1 - k0 + 1)
            for (k in k0..k1) {
                val idx = (ph + k * p).roundToInt().coerceIn(1, n - 2)
                lineVals[k - k0] = max(hp[idx], max(hp[idx - 1], hp[idx + 1]))
            }
            val midVals = FloatArray(max(1, k1 - k0))
            for (k in k0 until k1) {
                val idx = (ph + (k + 0.5f) * p).roundToInt().coerceIn(0, n - 1)
                midVals[k - k0] = hp[idx]
            }
            scored.add(
                ScoredPitch(
                    p = p,
                    ph = ph,
                    normScore = normS,
                    p35 = percentileSorted(lineVals, 0.35f),
                    medMid = percentileSorted(midVals, 0.50f)
                )
            )
        }
        if (scored.isEmpty()) return null
        scored.sortByDescending { it.normScore }
        val topS = scored[0].normScore
        val valid = scored.filter { it.normScore >= topS * 0.45f && it.p35 > max(0.008f, it.medMid * 2.2f) }
        val chosen = if (valid.isNotEmpty()) valid.minBy { it.p } else scored[0]
        return PitchEstimate(chosen.p, chosen.ph, chosen.normScore, hp)
    }

    fun bestContiguousRun(scores: FloatArray, thresh: Float, maxGap: Int): Pair<Int, Int> {
        val active = BooleanArray(scores.size) { scores[it] >= thresh }
        if (maxGap > 0) {
            for (i in active.indices) {
                if (!active[i]) {
                    var lOk = false
                    for (k in max(0, i - maxGap) until i) if (scores[k] >= thresh) { lOk = true; break }
                    var rOk = false
                    for (k in (i + 1) until min(scores.size, i + 1 + maxGap)) if (scores[k] >= thresh) { rOk = true; break }
                    if (lOk && rOk) active[i] = true
                }
            }
        }
        var bestStart = 0
        var bestEnd = 0
        var curStart = -1
        for (i in active.indices) {
            if (active[i]) {
                if (curStart < 0) curStart = i
            } else if (curStart >= 0) {
                if (i - curStart > bestEnd - bestStart) { bestStart = curStart; bestEnd = i }
                curStart = -1
            }
        }
        if (curStart >= 0 && active.size - curStart > bestEnd - bestStart) {
            bestStart = curStart
            bestEnd = active.size
        }
        return bestStart to bestEnd
    }

    fun reduceFrequencyColorCap(
        palIdx: IntArray,
        mask: BooleanArray,
        subPal: List<PaletteColor>,
        cap: Int,
        protectedCodes: Set<String>
    ) {
        val counts = HashMap<Int, Int>()
        for (i in palIdx.indices) {
            if (mask[i]) counts[palIdx[i]] = (counts[palIdx[i]] ?: 0) + 1
        }
        if (counts.size <= cap) return
        val mergeMap = HashMap<Int, Int>(counts.size)
        for (k in counts.keys) mergeMap[k] = k

        while (counts.size > cap) {
            val nonProtected = counts.entries
                .filter { subPal[it.key].code !in protectedCodes }
                .minByOrNull { it.value }
                ?: counts.entries.minByOrNull { it.value }
                ?: break
            val minKey = nonProtected.key
            val c1 = subPal[minKey]
            var bestTarget = -1
            var bestDist = Double.MAX_VALUE
            for (otherKey in counts.keys) {
                if (otherKey == minKey) continue
                val c2 = subPal[otherKey]
                val d = PaletteRepository.labDist(c1.labL, c1.labA, c1.labB, c2.labL, c2.labA, c2.labB)
                if (d < bestDist) { bestDist = d; bestTarget = otherKey }
            }
            if (bestTarget < 0) break
            counts[bestTarget] = (counts[bestTarget] ?: 0) + nonProtected.value
            counts.remove(minKey)
            for ((orig, mapped) in mergeMap) {
                if (mapped == minKey) mergeMap[orig] = bestTarget
            }
        }
        for (i in palIdx.indices) {
            if (mask[i]) palIdx[i] = mergeMap[palIdx[i]] ?: palIdx[i]
        }
    }

    fun matchNearestCode(r: Int, g: Int, b: Int, palette: List<PaletteColor>): String =
        palette[matchNearestIndex(r, g, b, palette)].code

    fun matchNearestIndex(r: Int, g: Int, b: Int, palette: List<PaletteColor>): Int {
        val lab = PaletteRepository.rgbToLab(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
        var bestIdx = 0
        var bestDist = Double.MAX_VALUE
        for (i in palette.indices) {
            val e = palette[i]
            val d = PaletteRepository.labDist(lab[0], lab[1], lab[2], e.labL, e.labA, e.labB)
            if (d < bestDist) {
                bestDist = d
                bestIdx = i
            }
        }
        return bestIdx
    }

    fun percentileSorted(arr: FloatArray, q: Float): Float {
        if (arr.isEmpty()) return 0f
        arr.sort()
        val pos = (q * (arr.size - 1)).roundToInt().coerceIn(0, arr.size - 1)
        return arr[pos]
    }

    fun medianInt(list: List<Int>): Float {
        if (list.isEmpty()) return 0f
        val arr = list.toIntArray()
        arr.sort()
        val m = arr.size / 2
        return if (arr.size % 2 == 1) arr[m].toFloat() else (arr[m - 1] + arr[m]) * 0.5f
    }

    fun stdDev(arr: FloatArray): Float {
        if (arr.size <= 1) return 0f
        var sum = 0.0
        for (v in arr) sum += v
        val mean = sum / arr.size
        var sq = 0.0
        for (v in arr) { val d = v - mean; sq += d * d }
        return sqrt(sq / arr.size).toFloat()
    }
}
