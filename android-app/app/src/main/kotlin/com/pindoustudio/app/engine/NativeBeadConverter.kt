package com.pindoustudio.app.engine

import android.graphics.Bitmap
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.converter.BeadGridRefiner
import com.pindoustudio.app.engine.converter.BeadGridSampler
import com.pindoustudio.app.engine.converter.ColorPhotoEnhancer
import com.pindoustudio.app.engine.converter.EyeAnatomyRenderer
import com.pindoustudio.app.engine.converter.ForegroundSegmenter
import com.pindoustudio.app.engine.converter.GridEye
import com.pindoustudio.app.engine.converter.OklabQuantizer
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.engine.converter.percentileDouble
import com.pindoustudio.app.engine.converter.pickNearestCode
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.ConvertMode
import com.pindoustudio.app.model.ConvertStyle
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.max

/**
 * Pure offline image-to-bead quantization facade.
 *
 * Orchestrates modular stages under `engine.converter`:
 * [BeadGridSampler], [ForegroundSegmenter], [ColorPhotoEnhancer],
 * [BeadGridRefiner], and [EyeAnatomyRenderer].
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
        stripSecondaryBg: Boolean = false,
        style: ConvertStyle = ConvertStyle.PHOTO_REFINED,
        ditherAtkinson: Boolean = false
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
            BeadGridSampler.sampleCutoutSubject(
                src = bitmap,
                tw = tw,
                th = th,
                margin = if (addOutline) 1 else 0,
                suppressGreen = suppressGreenCast,
                stripSecondaryBg = stripSecondaryBg,
                style = style,
                outRgb = sampledRgb,
                outRawRgb = rawCellRgb,
                outMask = mask,
                outEyes = detectedEyes,
                outEyeBoost = eyeBoost,
                outPxPerCell = pxPerCellOut,
                outIsFrontal = isFrontalOut
            )
            ForegroundSegmenter.cleanupIsolatedForeground(mask, tw, th, minSize = max(8, (tw * th) / 70))
        } else {
            BeadGridSampler.sampleCoverPhoto(
                src = bitmap,
                tw = tw,
                th = th,
                suppressGreen = suppressGreenCast,
                style = style,
                subPal = subPal,
                cap = cap,
                outRgb = sampledRgb,
                outRawRgb = rawCellRgb,
                outMask = mask,
                outEyes = detectedEyes,
                outEyeBoost = eyeBoost,
                outPxPerCell = pxPerCellOut,
                outIsFrontal = isFrontalOut
            )
        }

        return quantizeSampledGrid(
            sampledRgb = sampledRgb,
            rawCellRgb = rawCellRgb,
            mask = mask,
            eyeBoost = eyeBoost,
            detectedEyes = detectedEyes,
            pxPerCell = pxPerCellOut[0],
            isFrontal = isFrontalOut[0],
            tw = tw,
            th = th,
            cap = cap,
            subPal = subPal,
            paletteRepo = paletteRepo,
            name = name,
            smoothEyes = smoothEyes,
            addOutline = addOutline,
            style = style,
            ditherAtkinson = ditherAtkinson
        )
    }

    /** Pure JVM-testable full photo-fusion entry point (mirrors [convert] without Android Bitmap dependency). */
    internal fun convertPhotoPixels(
        srcPx: IntArray,
        srcW: Int,
        srcH: Int,
        paletteRepo: PaletteRepository,
        name: String,
        targetW: Int,
        targetH: Int,
        maxColors: Int,
        suppressGreenCast: Boolean,
        smoothEyes: Boolean = true,
        addOutline: Boolean = false,
        style: ConvertStyle = ConvertStyle.PHOTO_REFINED,
        ditherAtkinson: Boolean = false,
        scaleArgb: (IntArray, Int, Int, Int, Int) -> IntArray,
        outEyesDebug: MutableList<GridEye>? = null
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

        BeadGridSampler.sampleCoverPixels(
            srcPx = srcPx,
            srcW = srcW,
            srcH = srcH,
            tw = tw,
            th = th,
            suppressGreen = suppressGreenCast,
            style = style,
            subPal = subPal,
            cap = cap,
            outRgb = sampledRgb,
            outRawRgb = rawCellRgb,
            outMask = mask,
            outEyes = detectedEyes,
            outEyeBoost = eyeBoost,
            outPxPerCell = pxPerCellOut,
            outIsFrontal = isFrontalOut,
            scaleArgb = scaleArgb
        )
        outEyesDebug?.addAll(detectedEyes)

        return quantizeSampledGrid(
            sampledRgb = sampledRgb,
            rawCellRgb = rawCellRgb,
            mask = mask,
            eyeBoost = eyeBoost,
            detectedEyes = detectedEyes,
            pxPerCell = pxPerCellOut[0],
            isFrontal = isFrontalOut[0],
            tw = tw,
            th = th,
            cap = cap,
            subPal = subPal,
            paletteRepo = paletteRepo,
            name = name,
            smoothEyes = smoothEyes,
            addOutline = addOutline,
            style = style,
            ditherAtkinson = ditherAtkinson
        )
    }

    /** Pure JVM-testable post-sampling pipeline: OKLab->CIEDE2000 mapping, K-Medoids/ICM, optional Atkinson, eye rendering. */
    internal fun quantizeSampledGrid(
        sampledRgb: IntArray,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        detectedEyes: List<GridEye>,
        pxPerCell: Double,
        isFrontal: Boolean,
        tw: Int,
        th: Int,
        cap: Int,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository,
        name: String,
        smoothEyes: Boolean,
        addOutline: Boolean,
        style: ConvertStyle = ConvertStyle.PHOTO_REFINED,
        ditherAtkinson: Boolean = false
    ): BeadPattern {
        val nCells = tw * th
        val palSize = subPal.size
        val cellLabL = DoubleArray(nCells)
        val cellLabA = DoubleArray(nCells)
        val cellLabB = DoubleArray(nCells)
        val cellLum = DoubleArray(nCells)
        for (i in 0 until nCells) {
            if (!mask[i]) continue
            val col = sampledRgb[i]
            val cr = argbRed(col)
            val cg = argbGreen(col)
            val cb = argbBlue(col)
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
                val l0 = cellLabL[i]
                val a0 = cellLabA[i]
                val b0 = cellLabB[i]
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
                val inCenter = r >= th * 0.20 && r <= th * 0.88 && c >= tw * 0.12 && c <= tw * 0.88
                var baseP = max(edgeNorm * 0.85, lumProt)
                if (inCenter) baseP = max(baseP, 0.45)
                if (eyeBoost[i]) baseP = max(baseP, 0.96)
                protection[i] = baseP.coerceIn(0.0, 1.0)
            }
        }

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

        val palTable = OklabQuantizer.PaletteLookupTable(subPal)
        val deAll = DoubleArray(nCells * palSize)
        val palIdx = IntArray(nCells)
        OklabQuantizer.quantizeInitialGrid(
            cellLabL = cellLabL,
            cellLabA = cellLabA,
            cellLabB = cellLabB,
            sampledRgb = sampledRgb,
            mask = mask,
            table = palTable,
            outDeAll = deAll,
            outPalIdx = palIdx
        )

        val isDarkEyeMode = detectedEyes.any { it.kind == "dark_mask" }
        val initCounts = HashMap<String, Int>()
        var fgTotal = 0
        for (i in 0 until nCells) {
            if (!mask[i]) continue
            fgTotal++
            val code = subPal[palIdx[i]].code
            initCounts[code] = (initCounts[code] ?: 0) + 1
        }
        val protectedCodes = HashSet<String>()
        if ((initCounts["H7"] ?: 0) > 0) protectedCodes.add("H7")
        if ((initCounts["H1"] ?: 0) >= max(4, (fgTotal * 0.015).toInt())) protectedCodes.add("H1")
        if ((initCounts["H5"] ?: 0) >= max(3, (fgTotal * 0.012).toInt())) protectedCodes.add("H5")
        if ((initCounts["H16"] ?: 0) >= max(3, (fgTotal * 0.012).toInt())) protectedCodes.add("H16")
        if (isDarkEyeMode) {
            val sampleIris = detectedEyes.firstOrNull { it.irisRgb != null }?.irisRgb
            if (sampleIris != null) {
                protectedCodes.add(pickNearestCode(sampleIris[0], sampleIris[1], sampleIris[2], subPal, emptySet()))
            } else {
                protectedCodes.add(pickNearestCode(132, 136, 122, subPal, emptySet()))
            }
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
        BeadGridRefiner.reduceToColorCap(palIdx, mask, subPal, cap, protectedCodes, protection, palDe)

        BeadGridRefiner.refinePaletteKMedoids(
            palIdx = palIdx,
            mask = mask,
            pal = subPal,
            protectedCodes = protectedCodes,
            protection = protection,
            deAll = deAll,
            iterations = 3
        )

        val skipIcmSmoothing = style == ConvertStyle.CARTOON_MODE || ditherAtkinson
        BeadGridRefiner.icmSmoothGrid(
            palIdx = palIdx,
            mask = mask,
            protection = protection,
            deAll = deAll,
            palDe = palDe,
            palSize = palSize,
            w = tw,
            h = th,
            iterations = when {
                skipIcmSmoothing -> 0
                style == ConvertStyle.SLIC_ABSTRACTION -> 2
                pxPerCell < 3.8 -> 1
                else -> 4
            },
            spatialWeight = if (pxPerCell < 3.8 || style == ConvertStyle.SLIC_ABSTRACTION) 0.03 else 0.12
        )

        if (pxPerCell >= 4.2 && !skipIcmSmoothing) {
            BeadGridRefiner.mergeMicroIslands(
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
        val activeIdxList = chosenPalIndices.sorted()
        if (ditherAtkinson && activeIdxList.size >= 2) {
            OklabQuantizer.applySerpentineOklabAtkinson(
                sampledRgb = sampledRgb,
                mask = mask,
                eyeBoost = eyeBoost,
                w = tw,
                h = th,
                activeIndices = activeIdxList,
                table = palTable,
                outPalIdx = palIdx
            )
        }
        val chosenPalette = if (activeIdxList.isNotEmpty()) {
            activeIdxList.map { subPal[it] }
        } else {
            subPal
        }

        val gridCodes = Array<String?>(nCells) { i ->
            if (mask[i]) subPal[palIdx[i]].code else null
        }

        if (pxPerCell >= 4.2 && !ditherAtkinson) {
            ColorPhotoEnhancer.cleanupIsolatedSpeckles(gridCodes, mask, eyeBoost, tw, th, paletteRepo)
        }

        if (smoothEyes && detectedEyes.isNotEmpty()) {
            EyeAnatomyRenderer.stampCrispSparklingEyes(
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
}
