package com.pindoustudio.app.engine.converter

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Pure-offline Pixel-Art Cel Sampler:
 * Combines region-level OKLab abstraction ([RegionCelAbstractor]) with dominant-region
 * sampling and eye-socket preservation so [EyeAnatomyRenderer] and [BeadGridRefiner]
 * output clean, crisp, flat-shaded bead art without noisy outlines or shadow specks.
 */
internal object PixelArtCelSampler {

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
                    regions = regions,
                    fgHi = fgHi,
                    hw = hw,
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
    }

    private fun sampleDominantRegionCell(
        celTone: IntArray,
        regions: CelRegionResult,
        fgHi: BooleanArray?,
        hw: Int,
        sx0: Int,
        sy0: Int,
        sx1: Int,
        sy1: Int,
        cellIdx: Int,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outCellProtect: BooleanArray
    ) {
        var total = 0
        var darkCnt = 0
        var brightCnt = 0
        var lumSum = 0.0
        var darkR = 0.0; var darkG = 0.0; var darkB = 0.0
        var brR = 0.0; var brG = 0.0; var brB = 0.0
        var hasDarkGlint = false
        val ridCounts = HashMap<Int, Int>(8)

        for (sy in sy0 until sy1) {
            val rowOff = sy * hw
            for (sx in sx0 until sx1) {
                val idx = rowOff + sx
                val col = celTone[idx]
                if (argbAlpha(col) < 128 || (fgHi != null && !fgHi[idx])) continue
                total++
                val r = argbRed(col)
                val g = argbGreen(col)
                val b = argbBlue(col)
                val lum = 0.299 * r + 0.587 * g + 0.114 * b
                val ch = max(r, max(g, b)) - min(r, min(g, b))
                lumSum += lum
                if (lum <= 50.0) {
                    darkCnt++
                    darkR += srgbToLin[r]; darkG += srgbToLin[g]; darkB += srgbToLin[b]
                }
                if (min(r, min(g, b)) >= 232 && ch <= 24) {
                    brightCnt++
                    brR += srgbToLin[r]; brG += srgbToLin[g]; brB += srgbToLin[b]
                    hasDarkGlint = true
                }
                val rid = regions.regionIds[idx]
                ridCounts[rid] = (ridCounts[rid] ?: 0) + 1
            }
        }
        if (total == 0) return

        val meanLum = lumSum / total
        val darkFrac = darkCnt.toDouble() / total
        val brightFrac = brightCnt.toDouble() / total
        if (darkFrac >= 0.22 && hasDarkGlint && meanLum <= 145.0) {
            val pureW = packRgb(255, 255, 255)
            outRgb[cellIdx] = pureW
            outRawRgb[cellIdx] = pureW
            outCellProtect[cellIdx] = true
            return
        }
        if (darkFrac >= 0.34) {
            val darkRgb = linearAvgToRgb(darkR, darkG, darkB, darkCnt)
            val dLum = 0.299 * argbRed(darkRgb) + 0.587 * argbGreen(darkRgb) + 0.114 * argbBlue(darkRgb)
            if (meanLum - dLum >= 48.0) {
                outRgb[cellIdx] = darkRgb
                outRawRgb[cellIdx] = darkRgb
                outCellProtect[cellIdx] = true
                return
            }
        }
        if (brightFrac >= 0.22 && meanLum <= 192.0) {
            val brRgb = linearAvgToRgb(brR, brG, brB, brightCnt)
            outRgb[cellIdx] = brRgb
            outRawRgb[cellIdx] = brRgb
            outCellProtect[cellIdx] = true
            return
        }

        val domRid = ridCounts.maxByOrNull { it.value }?.key ?: return
        var sumR = 0.0; var sumG = 0.0; var sumB = 0.0; var cnt = 0
        for (sy in sy0 until sy1) {
            val rowOff = sy * hw
            for (sx in sx0 until sx1) {
                val idx = rowOff + sx
                if (argbAlpha(celTone[idx]) < 128 || (fgHi != null && !fgHi[idx])) continue
                if (regions.regionIds[idx] == domRid) {
                    val fc = regions.flatRgb[idx]
                    sumR += srgbToLin[argbRed(fc)]
                    sumG += srgbToLin[argbGreen(fc)]
                    sumB += srgbToLin[argbBlue(fc)]
                    cnt++
                }
            }
        }
        if (cnt > 0) {
            val resRgb = linearAvgToRgb(sumR, sumG, sumB, cnt)
            outRgb[cellIdx] = resRgb
            outRawRgb[cellIdx] = resRgb
        }
    }

    fun makeCoverCellBoxTransform(cw: Int, ch: Int, tw: Int, th: Int): (Int, Int) -> IntArray = { r, c ->
        val sx0 = floor(c.toDouble() * cw / tw).toInt().coerceIn(0, cw - 1)
        val sx1 = ceil((c + 1).toDouble() * cw / tw).toInt().coerceIn(sx0 + 1, cw)
        val sy0 = floor(r.toDouble() * ch / th).toInt().coerceIn(0, ch - 1)
        val sy1 = ceil((r + 1).toDouble() * ch / th).toInt().coerceIn(sy0 + 1, ch)
        intArrayOf(sx0, sy0, sx1, sy1)
    }
}
