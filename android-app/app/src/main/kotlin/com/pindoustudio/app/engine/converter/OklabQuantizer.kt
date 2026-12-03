package com.pindoustudio.app.engine.converter

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.cbrt
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Perceptual OKLab quantization engine & serpentine variance-gated Atkinson dithering.
 *
 * Synthesizes verified strengths from `zwhy149/bead-grid-studio` (OKLab shortlist + CIEDE2000 rerank,
 * dark-neutral outline lock) and `a31521424/pixel-to-beads` (highlight anti-yellow bias, OKLab Atkinson),
 * while fixing open-source dithering gaps (true serpentine scanning, chroma residual clamping, and
 * flat-region variance gating).
 */
internal object OklabQuantizer {

    class PaletteLookupTable(val entries: List<PaletteColor>) {
        val size: Int = entries.size
        val labL = DoubleArray(size) { entries[it].labL }
        val labA = DoubleArray(size) { entries[it].labA }
        val labB = DoubleArray(size) { entries[it].labB }
        val okL = DoubleArray(size) { entries[it].okL }
        val okA = DoubleArray(size) { entries[it].okA }
        val okB = DoubleArray(size) { entries[it].okB }
        val okChroma = DoubleArray(size) { entries[it].okChroma }
        val isChromatic = BooleanArray(size) { i ->
            val e = entries[i]
            val spread = max(e.r, max(e.g, e.b)) - min(e.r, min(e.g, e.b))
            e.okChroma >= 0.030 || spread >= 18
        }
    }

    /** Exact Björn Ottosson sRGB -> OKLab using precomputed sRGB-to-linear LUT. */
    fun rgbToOklab(r: Int, g: Int, b: Int): DoubleArray {
        val lr = srgbToLin[r.coerceIn(0, 255)]
        val lg = srgbToLin[g.coerceIn(0, 255)]
        val lb = srgbToLin[b.coerceIn(0, 255)]
        val l = cbrt(0.4122214708 * lr + 0.5363325363 * lg + 0.0514459929 * lb)
        val m = cbrt(0.2119034982 * lr + 0.6806995451 * lg + 0.1073969566 * lb)
        val s = cbrt(0.0883024619 * lr + 0.2817188376 * lg + 0.6299787005 * lb)
        return doubleArrayOf(
            0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
        )
    }

    fun oklabToRgb(okL: Double, okA: Double, okB: Double): Int {
        val l = okL + 0.3963377774 * okA + 0.2158037573 * okB
        val m = okL - 0.1055613458 * okA - 0.0638541728 * okB
        val s = okL - 0.0894841775 * okA - 1.2914855480 * okB
        val l3 = l * l * l
        val m3 = m * m * m
        val s3 = s * s * s
        val lr = (+4.0767416621 * l3 - 3.3077115913 * m3 + 0.2309699292 * s3).coerceIn(0.0, 1.0)
        val lg = (-1.2684380046 * l3 + 2.6097574011 * m3 - 0.3413193965 * s3).coerceIn(0.0, 1.0)
        val lb = (-0.0041960863 * l3 - 0.7034186147 * m3 + 1.7076147010 * s3).coerceIn(0.0, 1.0)
        val r = (lr.pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
        val g = (lg.pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
        val b = (lb.pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
        return packRgb(r, g, b)
    }

    /**
     * Two-stage perceptual palette matcher:
     * 1. Fast lightness-weighted OKLab shortlist of top-24 candidates (or neutral subset under dark-neutral lock);
     * 2. Full CIEDE2000 rerank + optional highlight anti-yellow bias.
     */
    fun nearestPaletteIndex(
        r: Int,
        g: Int,
        b: Int,
        table: PaletteLookupTable,
        protectDarkNeutral: Boolean = true,
        highlightAntiYellowBias: Boolean = true
    ): Int {
        val rc = r.coerceIn(0, 255)
        val gc = g.coerceIn(0, 255)
        val bc = b.coerceIn(0, 255)
        val ok = rgbToOklab(rc, gc, bc)
        val okL = ok[0]
        val okA = ok[1]
        val okB = ok[2]
        val okC = hypot(okA, okB)

        val maxCh = max(rc, max(gc, bc))
        val minCh = min(rc, min(gc, bc))
        val spread = maxCh - minCh
        val visiblyChromatic = spread >= 16 && spread.toDouble() / max(1, maxCh) >= 0.24
        val darkIsChromatic = visiblyChromatic && (okL < 0.30 || (spread >= 24 && spread.toDouble() / max(1, maxCh) >= 0.36))
        val lockNeutral = protectDarkNeutral && okL < 0.55 && okC < 0.030 && !darkIsChromatic

        val palSize = table.size
        val kBest = min(24, palSize)
        val topIdx = IntArray(kBest) { -1 }
        val topDist = DoubleArray(kBest) { Double.MAX_VALUE }
        var filled = 0
        var worstPos = 0

        fun insertCandidate(idx: Int, dist: Double) {
            if (filled < kBest) {
                topIdx[filled] = idx
                topDist[filled] = dist
                if (dist > topDist[worstPos]) worstPos = filled
                filled++
                if (filled == kBest) {
                    var wp = 0
                    for (j in 1 until kBest) if (topDist[j] > topDist[wp]) wp = j
                    worstPos = wp
                }
            } else if (dist < topDist[worstPos]) {
                topIdx[worstPos] = idx
                topDist[worstPos] = dist
                var wp = 0
                for (j in 1 until kBest) if (topDist[j] > topDist[wp]) wp = j
                worstPos = wp
            }
        }

        for (p in 0 until palSize) {
            if (lockNeutral && table.isChromatic[p]) continue
            val dl = (table.okL[p] - okL) * 1.35
            val da = table.okA[p] - okA
            val db = table.okB[p] - okB
            insertCandidate(p, dl * dl + da * da + db * db)
        }
        if (filled == 0) {
            for (p in 0 until palSize) {
                val dl = (table.okL[p] - okL) * 1.35
                val da = table.okA[p] - okA
                val db = table.okB[p] - okB
                insertCandidate(p, dl * dl + da * da + db * db)
            }
        }

        val lab = PaletteRepository.rgbToLab(rc, gc, bc)
        val applyHighlightBias = highlightAntiYellowBias && okL >= 0.84 && okC <= 0.048
        val applyBlackInkGuard = okL <= 0.225 && okC <= 0.042
        val suppressOliveDrift = okA >= -0.014
        var bestIdx = topIdx[0].coerceAtLeast(0)
        var bestScore = Double.MAX_VALUE
        for (i in 0 until filled) {
            val p = topIdx[i]
            if (p < 0) continue
            var score = PaletteRepository.ciede2000(
                lab[0], lab[1], lab[2],
                table.labL[p], table.labA[p], table.labB[p]
            )
            if (applyHighlightBias) {
                val warmExcess = max(0.0, table.okB[p] - okB)
                val darkExcess = max(0.0, okL - table.okL[p])
                score += warmExcess * 52.0 + table.okChroma[p] * 22.0 + darkExcess * 12.0
            }
            if (applyBlackInkGuard) {
                if (table.okL[p] > 0.23) {
                    score += 5.5 + (table.okL[p] - 0.225) * 45.0
                }
                score += table.okChroma[p] * 12.0
            }
            if (suppressOliveDrift && table.okA[p] < -0.004 && table.okB[p] > 0.015 && table.okL[p] < 0.78) {
                score += 8.5
            }
            if (score < bestScore) {
                bestScore = score
                bestIdx = p
            }
        }
        return bestIdx
    }

    /**
     * Builds full-grid nearest index matrix paired with exact CIEDE2000 distances for downstream refiner stages.
     */
    fun quantizeInitialGrid(
        cellLabL: DoubleArray,
        cellLabA: DoubleArray,
        cellLabB: DoubleArray,
        sampledRgb: IntArray,
        mask: BooleanArray,
        table: PaletteLookupTable,
        outDeAll: DoubleArray,
        outPalIdx: IntArray
    ) {
        val nCells = mask.size
        val palSize = table.size
        for (i in 0 until nCells) {
            if (!mask[i]) continue
            val col = sampledRgb[i]
            val ok = rgbToOklab(argbRed(col), argbGreen(col), argbBlue(col))
            val okC = hypot(ok[1], ok[2])
            val applyHi = ok[0] >= 0.84 && okC <= 0.048
            val applyBlk = ok[0] <= 0.225 && okC <= 0.042
            val suppressOlive = ok[1] >= -0.014
            val l0 = cellLabL[i]
            val a0 = cellLabA[i]
            val b0 = cellLabB[i]
            val rowOff = i * palSize
            for (p in 0 until palSize) {
                var de = PaletteRepository.ciede2000(
                    l0, a0, b0,
                    table.labL[p], table.labA[p], table.labB[p]
                )
                if (applyHi) {
                    val warmEx = max(0.0, table.okB[p] - ok[2])
                    de += warmEx * 52.0 + table.okChroma[p] * 22.0
                }
                if (applyBlk) {
                    if (table.okL[p] > 0.23) {
                        de += 5.5 + (table.okL[p] - 0.225) * 45.0
                    }
                    de += table.okChroma[p] * 12.0
                }
                if (suppressOlive && table.okA[p] < -0.004 && table.okB[p] > 0.015 && table.okL[p] < 0.78) {
                    de += 8.5
                }
                outDeAll[rowOff + p] = de
            }
            outPalIdx[i] = nearestPaletteIndex(
                argbRed(col), argbGreen(col), argbBlue(col),
                table = table,
                protectDarkNeutral = true,
                highlightAntiYellowBias = true
            )
        }
    }

    /**
     * Variance-gated Serpentine OKLab Atkinson Dithering (75% energy diffusion):
     * - Protects eye-socket cells and transparent cells;
     * - Alternates L->R / R->L scan per row to prevent diagonal worm artifacts;
     * - Clamps accumulated OKLab error to avoid gamut snowballs;
     * - Attenuates dithering in smooth flat facial patches so they stay clean instead of speckled.
     */
    fun applySerpentineOklabAtkinson(
        sampledRgb: IntArray,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        w: Int,
        h: Int,
        activeIndices: List<Int>,
        table: PaletteLookupTable,
        outPalIdx: IntArray,
        baseStrength: Double = 0.68
    ) {
        if (activeIndices.isEmpty()) return
        val n = w * h
        val pixOkL = DoubleArray(n)
        val pixOkA = DoubleArray(n)
        val pixOkB = DoubleArray(n)
        for (i in 0 until n) {
            if (!mask[i]) continue
            val col = sampledRgb[i]
            val ok = rgbToOklab(argbRed(col), argbGreen(col), argbBlue(col))
            pixOkL[i] = ok[0]
            pixOkA[i] = ok[1]
            pixOkB[i] = ok[2]
        }

        val errL = DoubleArray(n)
        val errA = DoubleArray(n)
        val errB = DoubleArray(n)

        for (r in 0 until h) {
            val dir = if (r % 2 == 0) 1 else -1
            val cStart = if (dir == 1) 0 else w - 1
            var c = cStart
            while (c in 0 until w) {
                val i = r * w + c
                if (!mask[i]) {
                    c += dir
                    continue
                }
                if (eyeBoost[i]) {
                    c += dir
                    continue
                }

                // Measure local 4-neighbor OKLab variation: suppress speckling inside smooth low-contrast patches.
                var localSpan = 0.0
                fun checkSpan(ni: Int) {
                    if (mask[ni]) {
                        val d = absDiff(pixOkL[i], pixOkL[ni]) + hypot(pixOkA[i] - pixOkA[ni], pixOkB[i] - pixOkB[ni])
                        if (d > localSpan) localSpan = d
                    }
                }
                if (r > 0) checkSpan(i - w)
                if (r + 1 < h) checkSpan(i + w)
                if (c > 0) checkSpan(i - 1)
                if (c + 1 < w) checkSpan(i + 1)

                val flatGate = ((localSpan - 0.015) / 0.045).coerceIn(0.18, 1.0)
                val targetL = (pixOkL[i] + errL[i]).coerceIn(0.0, 1.0)
                val targetA = (pixOkA[i] + errA[i]).coerceIn(-0.40, 0.40)
                val targetB = (pixOkB[i] + errB[i]).coerceIn(-0.40, 0.40)

                var bestP = outPalIdx[i]
                var bestD = Double.MAX_VALUE
                for (p in activeIndices) {
                    val dl = (table.okL[p] - targetL) * 1.30
                    val da = table.okA[p] - targetA
                    val db = table.okB[p] - targetB
                    val d = dl * dl + da * da + db * db
                    if (d < bestD) {
                        bestD = d
                        bestP = p
                    }
                }
                outPalIdx[i] = bestP

                // Atkinson distributes 6/8 = 75% of error (1/8 to each of 6 mirrored neighbors), clamped safely.
                val qErrL = (targetL - table.okL[bestP]) * (baseStrength * flatGate / 8.0)
                val qErrA = (targetA - table.okA[bestP]) * (baseStrength * 0.72 * flatGate / 8.0)
                val qErrB = (targetB - table.okB[bestP]) * (baseStrength * 0.72 * flatGate / 8.0)

                fun push(nr: Int, nc: Int) {
                    if (nr !in 0 until h || nc !in 0 until w) return
                    val ni = nr * w + nc
                    if (!mask[ni] || eyeBoost[ni]) return
                    errL[ni] = (errL[ni] + qErrL).coerceIn(-0.08, 0.08)
                    errA[ni] = (errA[ni] + qErrA).coerceIn(-0.045, 0.045)
                    errB[ni] = (errB[ni] + qErrB).coerceIn(-0.045, 0.045)
                }
                push(r, c + dir)
                push(r, c + dir * 2)
                push(r + 1, c - dir)
                push(r + 1, c)
                push(r + 1, c + dir)
                push(r + 2, c)

                c += dir
            }
        }
    }

    private fun absDiff(a: Double, b: Double): Double = if (a >= b) a - b else b - a
}
