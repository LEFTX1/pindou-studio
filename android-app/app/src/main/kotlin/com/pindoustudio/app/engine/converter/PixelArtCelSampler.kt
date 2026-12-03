package com.pindoustudio.app.engine.converter

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Pure-offline Pixel-Art Cel Sampler:
 * Combines region-level OKLab abstraction ([RegionCelAbstractor]) with plateau-weighted crisp
 * medoid selection + thin-feature rescue so eyes, outlines, text, and micro-accents stay crisp.
 */
internal object PixelArtCelSampler {

    fun pickWeightedMedoid(colors: IntArray, weights: DoubleArray, count: Int): Int {
        if (count <= 0) return 0
        if (count == 1) return colors[0]
        var wSum = 0.0
        var sumR = 0.0; var sumG = 0.0; var sumB = 0.0
        for (i in 0 until count) {
            val wi = max(1e-6, weights[i])
            val c = colors[i]
            wSum += wi
            sumR += argbRed(c) * wi
            sumG += argbGreen(c) * wi
            sumB += argbBlue(c) * wi
        }
        val mr = sumR / wSum
        val mg = sumG / wSum
        val mb = sumB / wSum
        var bestCol = colors[0]
        var bestD = Double.MAX_VALUE
        for (i in 0 until count) {
            val c = colors[i]
            val dr = argbRed(c) - mr
            val dg = argbGreen(c) - mg
            val db = argbBlue(c) - mb
            val d = dr * dr + dg * dg + db * db
            if (d < bestD) {
                bestD = d
                bestCol = c
            }
        }
        return bestCol
    }

    /**
     * Select a crisp, non-muddy representative RGB from a cell patch using dominant quantized cluster
     * medoid selection plus PixelOE thin-feature rescue guarded by 3x3 surround rarity.
     * Returns `(pickedRgb, rescuedMinorityFeature)`.
     */
    fun pickCrispCellColor(
        patchRgb: IntArray,
        weights: DoubleArray? = null,
        minOutlierFrac: Double = 0.16,
        allowMinorityRescue: Boolean = true,
        nbrPatchRgb: IntArray? = null
    ): Pair<Int, Boolean> {
        val n = patchRgb.size
        if (n == 0) return 0 to false
        val w = DoubleArray(n) { i -> max(1e-4, weights?.get(i) ?: 1.0) }
        if (n == 1) return patchRgb[0] to false

        var wTotal = 0.0
        val binWeights = HashMap<Int, Double>(16)
        val bins = IntArray(n)
        for (i in 0 until n) {
            val col = patchRgb[i]
            val q = ((argbRed(col) ushr 4) shl 8) or ((argbGreen(col) ushr 4) shl 4) or (argbBlue(col) ushr 4)
            bins[i] = q
            val wi = w[i]
            wTotal += wi
            binWeights[q] = (binWeights[q] ?: 0.0) + wi
        }
        if (wTotal <= 1e-6) return patchRgb[0] to false

        val topBin0 = binWeights.maxByOrNull { it.value }?.key ?: return patchRgb[0] to false
        var b0W = 0.0; var b0R = 0.0; var b0G = 0.0; var b0B = 0.0
        for (i in 0 until n) {
            if (bins[i] == topBin0) {
                val wi = w[i]; val col = patchRgb[i]
                b0W += wi; b0R += argbRed(col) * wi; b0G += argbGreen(col) * wi; b0B += argbBlue(col) * wi
            }
        }
        val c0SeedR = b0R / max(1e-6, b0W)
        val c0SeedG = b0G / max(1e-6, b0W)
        val c0SeedB = b0B / max(1e-6, b0W)

        val c0Cols = IntArray(n); val c0W = DoubleArray(n); var c0Cnt = 0; var c0WSum = 0.0
        var c0SumR = 0.0; var c0SumG = 0.0; var c0SumB = 0.0
        val remIdx = IntArray(n); var remCnt = 0
        for (i in 0 until n) {
            val col = patchRgb[i]
            val dr = argbRed(col) - c0SeedR
            val dg = argbGreen(col) - c0SeedG
            val db = argbBlue(col) - c0SeedB
            if (dr * dr + dg * dg + db * db <= 2100.0) {
                c0Cols[c0Cnt] = col; c0W[c0Cnt] = w[i]; c0Cnt++
                c0WSum += w[i]
                c0SumR += argbRed(col) * w[i]; c0SumG += argbGreen(col) * w[i]; c0SumB += argbBlue(col) * w[i]
            } else {
                remIdx[remCnt++] = i
            }
        }
        if (c0Cnt == 0) return pickWeightedMedoid(patchRgb, w, n) to false
        val c0Medoid = pickWeightedMedoid(c0Cols, c0W, c0Cnt)
        val frac0 = c0WSum / wTotal
        if (!allowMinorityRescue || remCnt == 0 || (1.0 - frac0) < minOutlierFrac) {
            return c0Medoid to false
        }

        val remBinW = HashMap<Int, Double>(8)
        for (k in 0 until remCnt) {
            val idx = remIdx[k]
            remBinW[bins[idx]] = (remBinW[bins[idx]] ?: 0.0) + w[idx]
        }
        val topBin1 = remBinW.maxByOrNull { it.value }?.key ?: return c0Medoid to false
        var b1W = 0.0; var b1R = 0.0; var b1G = 0.0; var b1B = 0.0
        for (k in 0 until remCnt) {
            val idx = remIdx[k]
            if (bins[idx] == topBin1) {
                val wi = w[idx]; val col = patchRgb[idx]
                b1W += wi; b1R += argbRed(col) * wi; b1G += argbGreen(col) * wi; b1B += argbBlue(col) * wi
            }
        }
        val c1SeedR = b1R / max(1e-6, b1W)
        val c1SeedG = b1G / max(1e-6, b1W)
        val c1SeedB = b1B / max(1e-6, b1W)

        val c1Cols = IntArray(remCnt); val c1W = DoubleArray(remCnt); var c1Cnt = 0; var c1WSum = 0.0
        var c1SumR = 0.0; var c1SumG = 0.0; var c1SumB = 0.0
        for (k in 0 until remCnt) {
            val idx = remIdx[k]
            val col = patchRgb[idx]
            val dr = argbRed(col) - c1SeedR
            val dg = argbGreen(col) - c1SeedG
            val db = argbBlue(col) - c1SeedB
            if (dr * dr + dg * dg + db * db <= 2100.0) {
                c1Cols[c1Cnt] = col; c1W[c1Cnt] = w[idx]; c1Cnt++
                c1WSum += w[idx]
                c1SumR += argbRed(col) * w[idx]; c1SumG += argbGreen(col) * w[idx]; c1SumB += argbBlue(col) * w[idx]
            }
        }
        val frac1 = c1WSum / wTotal
        if (c1Cnt == 0 || frac1 < minOutlierFrac) return c0Medoid to false

        val mr0 = (c0SumR / c0WSum).toInt().coerceIn(0, 255)
        val mg0 = (c0SumG / c0WSum).toInt().coerceIn(0, 255)
        val mb0 = (c0SumB / c0WSum).toInt().coerceIn(0, 255)
        val mr1 = (c1SumR / c1WSum).toInt().coerceIn(0, 255)
        val mg1 = (c1SumG / c1WSum).toInt().coerceIn(0, 255)
        val mb1 = (c1SumB / c1WSum).toInt().coerceIn(0, 255)

        val ok0 = OklabQuantizer.rgbToOklab(mr0, mg0, mb0)
        val ok1 = OklabQuantizer.rgbToOklab(mr1, mg1, mb1)
        val dl = ok0[0] - ok1[0]; val da = ok0[1] - ok1[1]; val db = ok0[2] - ok1[2]
        val de = sqrt(1.25 * dl * dl + 2.40 * (da * da + db * db))
        val lum0 = 0.299 * mr0 + 0.587 * mg0 + 0.114 * mb0
        val lum1 = 0.299 * mr1 + 0.587 * mg1 + 0.114 * mb1
        val ch0 = max(mr0, max(mg0, mb0)) - min(mr0, min(mg0, mb0))
        val ch1 = max(mr1, max(mg1, mb1)) - min(mr1, min(mg1, mb1))

        val isCatchlight = lum1 >= 210.0 && ch1 <= 36 && lum1 - lum0 >= 65.0
        val isDarkContour = lum0 - lum1 >= 42.0 && lum1 <= 115.0
        val hueDiff = abs(kotlin.math.atan2(ok0[2], ok0[1]) - kotlin.math.atan2(ok1[2], ok1[1]))
        val circHueDiff = min(hueDiff, kotlin.math.PI * 2.0 - hueDiff)
        val isAccentGem = (ch1 >= 65 && ch1 > ch0 + 28) || (de >= 0.20 && circHueDiff >= 0.65 && ch1 >= 55)
        val reqFrac = when {
            isCatchlight -> max(minOutlierFrac, 0.22)
            isDarkContour -> max(minOutlierFrac, 0.33)
            else -> max(minOutlierFrac, 0.24)
        }
        if (frac1 < reqFrac) return c0Medoid to false

        val isHighContrastFeature = de >= 0.13 && (isDarkContour || isCatchlight || isAccentGem)
        if (!isHighContrastFeature) return c0Medoid to false

        if (nbrPatchRgb != null && nbrPatchRgb.isNotEmpty()) {
            var c0NbrHits = 0
            var c1NbrHits = 0
            val c1R = c1SumR / c1WSum; val c1G = c1SumG / c1WSum; val c1B = c1SumB / c1WSum
            val c0R = c0SumR / c0WSum; val c0G = c0SumG / c0WSum; val c0B = c0SumB / c0WSum
            for (ncol in nbrPatchRgb) {
                val nr = argbRed(ncol); val ng = argbGreen(ncol); val nb = argbBlue(ncol)
                val d1 = (nr - c1R) * (nr - c1R) + (ng - c1G) * (ng - c1G) + (nb - c1B) * (nb - c1B)
                val d0 = (nr - c0R) * (nr - c0R) + (ng - c0G) * (ng - c0G) + (nb - c0B) * (nb - c0B)
                if (d1 <= 1444.0) c1NbrHits++
                if (d0 <= 1444.0) c0NbrHits++
            }
            val c1NbrFrac = c1NbrHits.toDouble() / nbrPatchRgb.size
            val c0NbrFrac = c0NbrHits.toDouble() / nbrPatchRgb.size
            if (c1NbrFrac > 0.25 || c1NbrFrac + 0.05 >= c0NbrFrac) {
                return c0Medoid to false
            }
        }
        return pickWeightedMedoid(c1Cols, c1W, c1Cnt) to true
    }

    fun computeCellGridEdgeProtect(
        gridRgb: IntArray,
        mask: BooleanArray,
        tw: Int,
        th: Int,
        outCellProtect: BooleanArray
    ) {
        val ok = RegionCelAbstractor.rgbArrayToOklabPlanes(gridRgb)
        val cContrast = RegionCelAbstractor.computeLocalOklabContrast(ok[0], ok[1], ok[2], tw, th, radius = 1)
        for (i in 0 until (tw * th)) {
            if (!mask[i]) continue
            val col = gridRgb[i]
            val lum = 0.299 * argbRed(col) + 0.587 * argbGreen(col) + 0.114 * argbBlue(col)
            if (cContrast[i] >= 0.135f || (lum <= 58.0 && cContrast[i] >= 0.095f)) {
                outCellProtect[i] = true
            }
        }
    }

    fun applyCelPipelineToSampledGrid(
        enhPx: IntArray,
        hw: Int,
        hh: Int,
        fgHi: BooleanArray?,
        tw: Int,
        th: Int,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        rawEyes: List<RawEyeCand>,
        suppressGreen: Boolean,
        wasUpscaled: Boolean,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outCellProtect: BooleanArray,
        srcToCellTransform: (r: Int, c: Int) -> IntArray // [x0, y0, x1, y1]
    ) {
        val celTone = RegionCelAbstractor.applyCelToneAndVibrancy(
            enhPx = enhPx,
            w = hw,
            h = hh,
            valid = fgHi,
            rawEyes = rawEyes,
            suppressGreen = suppressGreen,
            wasUpscaled = wasUpscaled
        )
        val protHi = RegionCelAbstractor.buildEyeAndFeatureProtectMask(celTone, hw, hh, rawEyes)
        val smPlanes = RegionCelAbstractor.multiPassOklabBilateral(
            px = celTone,
            w = hw,
            h = hh,
            valid = fgHi,
            protectMask = protHi,
            passes = 3,
            radius = 2,
            sigmaR = 0.048f
        )
        val regions = RegionCelAbstractor.mergeCelRegions(
            srcPx = celTone,
            smPlanes = smPlanes,
            w = hw,
            h = hh,
            valid = fgHi,
            protectMask = protHi
        )
        val lumHi = FloatArray(hw * hh) { idx ->
            val col = celTone[idx]
            0.299f * argbRed(col) + 0.587f * argbGreen(col) + 0.114f * argbBlue(col)
        }
        val edgeHi = FloatArray(hw * hh)
        for (r in 0 until hh) {
            val rowOff = r * hw
            for (c in 0 until hw) {
                val i = rowOff + c
                val l = lumHi[i]
                val dy = if (r + 1 < hh) abs(lumHi[i + hw] - l) else 0f
                val dx = if (c + 1 < hw) abs(lumHi[i + 1] - l) else 0f
                edgeHi[i] = 0.5f * (dx + dy)
            }
        }

        for (r in 0 until th) {
            for (c in 0 until tw) {
                val cellIdx = r * tw + c
                if (!mask[cellIdx]) continue
                if (eyeBoost[cellIdx]) {
                    // Preserve EyeDetector + EyeAnatomyRenderer optical eye fidelity untouched
                    outCellProtect[cellIdx] = true
                    continue
                }

                val box = srcToCellTransform(r, c)
                val sx0 = box[0].coerceIn(0, hw - 1)
                val sy0 = box[1].coerceIn(0, hh - 1)
                val sx1 = box[2].coerceIn(sx0 + 1, hw)
                val sy1 = box[3].coerceIn(sy0 + 1, hh)
                sampleDominantRegionCell(
                    celTone = celTone,
                    edgeHi = edgeHi,
                    protHi = protHi,
                    regions = regions,
                    fgHi = fgHi,
                    hw = hw,
                    hh = hh,
                    sx0 = sx0,
                    sy0 = sy0,
                    sx1 = sx1,
                    sy1 = sy1,
                    cellIdx = cellIdx,
                    outRgb = outRgb,
                    outRawRgb = outRawRgb,
                    outCellProtect = outCellProtect
                )
            }
        }
        computeCellGridEdgeProtect(outRgb, mask, tw, th, outCellProtect)
    }

    private fun sampleDominantRegionCell(
        celTone: IntArray,
        edgeHi: FloatArray,
        protHi: BooleanArray,
        regions: CelRegionResult,
        fgHi: BooleanArray?,
        hw: Int,
        hh: Int,
        sx0: Int,
        sy0: Int,
        sx1: Int,
        sy1: Int,
        cellIdx: Int,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outCellProtect: BooleanArray
    ) {
        val cw = max(1, sx1 - sx0)
        val chh = max(1, sy1 - sy0)
        val cap = cw * chh
        val patchRgb = IntArray(cap)
        val patchWeights = DoubleArray(cap)
        val protCols = IntArray(cap)
        val protWeights = DoubleArray(cap)
        var total = 0
        var darkCnt = 0
        var protCnt = 0
        var lumSum = 0.0
        var darkLumSum = 0.0
        var maxBrightNeutral = 0
        var hasCatchlight = false
        val ridCounts = HashMap<Int, Int>(8)

        for (sy in sy0 until sy1) {
            val rowOff = sy * hw
            for (sx in sx0 until sx1) {
                val idx = rowOff + sx
                val col = celTone[idx]
                if (argbAlpha(col) < 128 || (fgHi != null && !fgHi[idx])) continue
                val wt = exp(-0.035 * edgeHi[idx].toDouble())
                patchRgb[total] = col
                patchWeights[total] = wt
                total++

                val r = argbRed(col)
                val g = argbGreen(col)
                val b = argbBlue(col)
                val lum = 0.299 * r + 0.587 * g + 0.114 * b
                val ch = max(r, max(g, b)) - min(r, min(g, b))
                val minRgb = min(r, min(g, b))
                lumSum += lum
                if (lum <= 58.0) {
                    darkCnt++
                    darkLumSum += lum
                }
                if (minRgb >= 175 && ch <= 32 && minRgb > maxBrightNeutral) {
                    maxBrightNeutral = minRgb
                }
                if (protHi[idx]) {
                    protCols[protCnt] = col
                    protWeights[protCnt] = wt
                    protCnt++
                }
                val rid = regions.regionIds[idx]
                ridCounts[rid] = (ridCounts[rid] ?: 0) + 1
            }
        }
        if (total == 0) return

        val meanLum = lumSum / total
        val darkFrac = darkCnt.toDouble() / total
        if (darkCnt > 0) {
            val darkLum = darkLumSum / darkCnt
            hasCatchlight = maxBrightNeutral >= max(175.0, darkLum + 110.0)
        }
        if (darkFrac >= 0.22 && hasCatchlight && meanLum <= 145.0) {
            val pureW = packRgb(255, 255, 255)
            outRgb[cellIdx] = pureW
            outRawRgb[cellIdx] = pureW
            outCellProtect[cellIdx] = true
            return
        }

        // Collect 3x3 neighborhood sample (subsampled up to ~64px) for surround rarity guard
        val nx0 = max(0, sx0 - cw)
        val nx1 = min(hw, sx1 + cw)
        val ny0 = max(0, sy0 - chh)
        val ny1 = min(hh, sy1 + chh)
        val nStep = max(1, sqrt(((nx1 - nx0) * (ny1 - ny0)) / 64.0).toInt())
        val nbrBuf = IntArray(80)
        var nbrCnt = 0
        var ny = ny0
        while (ny < ny1 && nbrCnt < nbrBuf.size) {
            val rowOff = ny * hw
            var nx = nx0
            while (nx < nx1 && nbrCnt < nbrBuf.size) {
                val nIdx = rowOff + nx
                val ncol = celTone[nIdx]
                if (argbAlpha(ncol) >= 128 && (fgHi == null || fgHi[nIdx])) {
                    nbrBuf[nbrCnt++] = ncol
                }
                nx += nStep
            }
            ny += nStep
        }
        val nbrPatch = if (nbrCnt > 0) nbrBuf.copyOf(nbrCnt) else null

        val pSlice = if (total == cap) patchRgb else patchRgb.copyOf(total)
        val wSlice = if (total == cap) patchWeights else patchWeights.copyOf(total)
        val (picked, rescued) = pickCrispCellColor(
            patchRgb = pSlice,
            weights = wSlice,
            minOutlierFrac = 0.16,
            allowMinorityRescue = true,
            nbrPatchRgb = nbrPatch
        )
        if (rescued) {
            outRgb[cellIdx] = picked
            outRawRgb[cellIdx] = picked
            outCellProtect[cellIdx] = true
            return
        }

        val protFrac = protCnt.toDouble() / total
        if (protFrac >= 0.24 && protCnt > 0) {
            val pMedoid = pickWeightedMedoid(protCols, protWeights, protCnt)
            outRgb[cellIdx] = pMedoid
            outRawRgb[cellIdx] = pMedoid
            outCellProtect[cellIdx] = true
            return
        }

        val domRid = ridCounts.maxByOrNull { it.value }?.key ?: run {
            outRgb[cellIdx] = picked
            outRawRgb[cellIdx] = picked
            return
        }
        val domCols = IntArray(total)
        val domW = DoubleArray(total)
        var domCnt = 0
        for (sy in sy0 until sy1) {
            val rowOff = sy * hw
            for (sx in sx0 until sx1) {
                val idx = rowOff + sx
                if (argbAlpha(celTone[idx]) < 128 || (fgHi != null && !fgHi[idx])) continue
                if (regions.regionIds[idx] == domRid) {
                    domCols[domCnt] = regions.flatRgb[idx]
                    domW[domCnt] = exp(-0.035 * edgeHi[idx].toDouble())
                    domCnt++
                }
            }
        }
        val resRgb = if (domCnt > 0) pickWeightedMedoid(domCols, domW, domCnt) else picked
        outRgb[cellIdx] = resRgb
        outRawRgb[cellIdx] = resRgb
    }

    fun makeCoverCellBoxTransform(cw: Int, ch: Int, tw: Int, th: Int): (Int, Int) -> IntArray = { r, c ->
        val sx0 = floor(c.toDouble() * cw / tw).toInt().coerceIn(0, cw - 1)
        val sx1 = ceil((c + 1).toDouble() * cw / tw).toInt().coerceIn(sx0 + 1, cw)
        val sy0 = floor(r.toDouble() * ch / th).toInt().coerceIn(0, ch - 1)
        val sy1 = ceil((r + 1).toDouble() * ch / th).toInt().coerceIn(sy0 + 1, ch)
        intArrayOf(sx0, sy0, sx1, sy1)
    }
}
