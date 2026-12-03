package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.ai.Stage2FreedomOptions
import com.pindoustudio.app.engine.converter.BeadGridRefiner
import com.pindoustudio.app.engine.converter.OklabQuantizer
import com.pindoustudio.app.engine.converter.PixelArtCelSampler
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.engine.converter.packRgb
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PhotoSlot
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure-offline ungridded pixel-art / AI-bead-art grid aligner:
 * Delegates spectral/DP grid detection to [PixelArtGridDetector] and extracts crisp glint-preserving
 * MARD 221 cells with flat-interior fast-path before cell quantization.
 */
internal object PixelArtGridAligner {

    fun detectPixelGrid(rgb: IntArray, w: Int, h: Int): PixelGridDetection? =
        PixelArtGridDetector.detectPixelGrid(rgb, w, h)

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
        maxColors: Int = 36
    ): RecognitionResult? {
        val useAuto = overrideW == null && overrideH == null
        return alignWithFreedomOptions(
            rgb = rgb,
            alpha = alpha,
            hasAlpha = hasAlpha,
            w = w,
            h = h,
            paletteRepo = paletteRepo,
            title = title,
            forcePixelArt = forcePixelArt,
            options = Stage2FreedomOptions(
                useNativeDetectedGrid = useAuto,
                customW = overrideW ?: 80,
                customH = overrideH ?: 60,
                maxColors = maxColors,
                denoiseLevel = 0,
                suppressGreenCast = true,
                removeWhiteBg = false,
                addOutline = false
            )
        )
    }

    fun alignWithFreedomOptions(
        rgb: IntArray,
        alpha: IntArray,
        hasAlpha: Boolean,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository,
        title: String,
        options: Stage2FreedomOptions,
        forcePixelArt: Boolean = true
    ): RecognitionResult? {
        val det = detectPixelGrid(rgb, w, h) ?: if (forcePixelArt) {
            val gwFallback = (if (options.useNativeDetectedGrid) min(80, max(24, w / 14)) else options.customW).coerceIn(12, 240)
            val ghFallback = (if (options.useNativeDetectedGrid) max(12, (gwFallback.toFloat() * h / w).roundToInt()) else options.customH).coerceIn(12, 240)
            PixelGridDetection(gwFallback, ghFallback, w.toFloat() / gwFallback, h.toFloat() / ghFallback, 0f, 0f, 5f, 4f, true)
        } else return null

        if (!forcePixelArt && !det.isPixelArt) return null

        val useAuto = options.useNativeDetectedGrid
        val gw = (if (useAuto) det.gw else options.customW).coerceIn(12, 240)
        val gh = (if (useAuto) det.gh else options.customH).coerceIn(12, 240)

        val gradDx = FloatArray(max(1, w - 1))
        val gradDy = FloatArray(max(1, h - 1))
        val gradMap = FloatArray(w * h)
        val lumPx = FloatArray(w * h) { i ->
            val col = rgb[i]
            0.299f * argbRed(col) + 0.587f * argbGreen(col) + 0.114f * argbBlue(col)
        }
        val invH = 1f / max(1, h)
        val invW = 1f / max(1, w)
        for (y in 0 until h) {
            val rOff = y * w
            var rowDiff = 0f
            for (x in 0 until w) {
                val i = rOff + x
                val c0 = rgb[i]
                if (x + 1 < w) {
                    val c1 = rgb[i + 1]
                    gradDx[x] += (abs(argbRed(c0) - argbRed(c1)) +
                        abs(argbGreen(c0) - argbGreen(c1)) +
                        abs(argbBlue(c0) - argbBlue(c1))).toFloat() * invH
                }
                if (y + 1 < h) {
                    val c2 = rgb[i + w]
                    rowDiff += (abs(argbRed(c0) - argbRed(c2)) +
                        abs(argbGreen(c0) - argbGreen(c2)) +
                        abs(argbBlue(c0) - argbBlue(c2))).toFloat()
                }
                val l = lumPx[i]
                val gY = if (y + 1 < h) abs(lumPx[i + w] - l) else 0f
                val gX = if (x + 1 < w) abs(lumPx[i + 1] - l) else 0f
                gradMap[i] = 0.5f * (gX + gY)
            }
            if (y + 1 < h) gradDy[y] = rowDiff * invW
        }

        val recoverableNative = !useAuto &&
            det.edgeScore >= 3.2f &&
            det.medianIntraStd <= 14.0f &&
            det.gw in 14..240 &&
            det.gh in 14..240 &&
            w.toFloat() / det.gw >= 2.5f &&
            h.toFloat() / det.gh >= 2.5f

        val sampledRgb: IntArray
        val mask: BooleanArray
        val cellProtected: BooleanArray
        val nCells = gw * gh

        if (useAuto || recoverableNative) {
            val natGw = det.gw.coerceIn(12, 240)
            val natGh = det.gh.coerceIn(12, 240)
            val natCount = natGw * natGh
            val natRgb = IntArray(natCount)
            val natMask = BooleanArray(natCount)
            val natProt = BooleanArray(natCount)
            sampleGridCellsWithLocalSnap(
                rgb = rgb,
                alpha = alpha,
                hasAlpha = hasAlpha,
                gradMap = gradMap,
                lumPx = lumPx,
                gradDx = gradDx,
                gradDy = gradDy,
                w = w,
                h = h,
                gw = natGw,
                gh = natGh,
                phaseX = det.phaseX,
                phaseY = det.phaseY,
                outRgb = natRgb,
                outMask = natMask,
                outProt = natProt
            )
            if (options.removeWhiteBg) {
                PixelSpritePurifier.stripAiBackdropAndHalo(natRgb, natMask, natGw, natGh)
            }
            PixelArtCelSampler.computeCellGridEdgeProtect(natRgb, natMask, natGw, natGh, natProt)
            PixelSpritePurifier.consolidateFlatAiZones(natRgb, natMask, natProt, natGw, natGh)

            if (natGw != gw || natGh != gh) {
                sampledRgb = IntArray(nCells)
                mask = BooleanArray(nCells)
                cellProtected = BooleanArray(nCells)
                resamplePurifiedSpriteToTarget(
                    srcRgb = natRgb,
                    srcMask = natMask,
                    srcProt = natProt,
                    sw = natGw,
                    sh = natGh,
                    tw = gw,
                    th = gh,
                    outRgb = sampledRgb,
                    outMask = mask,
                    outProt = cellProtected
                )
            } else {
                sampledRgb = natRgb
                mask = natMask
                cellProtected = natProt
            }
        } else {
            sampledRgb = IntArray(nCells)
            mask = BooleanArray(nCells)
            cellProtected = BooleanArray(nCells)
            sampleGridCellsWithLocalSnap(
                rgb = rgb,
                alpha = alpha,
                hasAlpha = hasAlpha,
                gradMap = gradMap,
                lumPx = lumPx,
                gradDx = gradDx,
                gradDy = gradDy,
                w = w,
                h = h,
                gw = gw,
                gh = gh,
                phaseX = 0f,
                phaseY = 0f,
                outRgb = sampledRgb,
                outMask = mask,
                outProt = cellProtected
            )
            if (options.removeWhiteBg) {
                PixelSpritePurifier.stripAiBackdropAndHalo(sampledRgb, mask, gw, gh)
            }
            PixelSpritePurifier.consolidateFlatAiZones(sampledRgb, mask, cellProtected, gw, gh)
        }
        val px = w.toFloat() / gw
        PixelArtCelSampler.computeCellGridEdgeProtect(sampledRgb, mask, gw, gh, cellProtected)

        val subPal = paletteRepo.filteredPalette(suppressGreenCast = options.suppressGreenCast, brand = options.brand)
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
            protection[i] = if (cellProtected[i]) 0.95 else 0.30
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
            targetColors = options.maxColors.coerceIn(6, 64),
            protectedCodes = protCodes,
            protection = protection,
            palDe = palDe
        )

        if (options.denoiseLevel >= 2) {
            BeadGridRefiner.icmSmoothGrid(
                deAll = deAll,
                palIdx = palIdx,
                mask = mask,
                protection = protection,
                palDe = palDe,
                palSize = palSize,
                w = gw,
                h = gh,
                iterations = 1,
                spatialWeight = 0.045
            )
            BeadGridRefiner.mergeMicroIslands(
                palIdx = palIdx,
                mask = mask,
                protection = protection,
                palDe = palDe,
                palSize = palSize,
                w = gw,
                h = gh,
                maxIslandSize = 2,
                maxProtection = 0.52,
                maxDe = 8.0
            )
        } else if (options.denoiseLevel == 1) {
            BeadGridRefiner.mergeMicroIslands(
                palIdx = palIdx,
                mask = mask,
                protection = protection,
                palDe = palDe,
                palSize = palSize,
                w = gw,
                h = gh,
                maxIslandSize = 1,
                maxProtection = 0.55,
                maxDe = 5.5
            )
        }

        val gridCodes = Array<String?>(nCells) { i -> if (mask[i]) subPal[palIdx[i]].code else null }
        var fgCount = 0
        for (b in mask) if (b) fgCount++
        if (options.addOutline && fgCount.toDouble() / max(1, nCells) < 0.92) {
            val outlineIdx = ArrayList<Int>()
            for (r in 0 until gh) {
                for (c in 0 until gw) {
                    val idx = r * gw + c
                    if (gridCodes[idx] != null) continue
                    val hit = (r > 0 && gridCodes[idx - gw] != null) ||
                        (r + 1 < gh && gridCodes[idx + gw] != null) ||
                        (c > 0 && gridCodes[idx - 1] != null) ||
                        (c + 1 < gw && gridCodes[idx + 1] != null)
                    if (hit) outlineIdx.add(idx)
                }
            }
            for (idx in outlineIdx) gridCodes[idx] = "H5"
        }

        val cells = gridCodes.toList()
        val alignModeLabel = if (useAuto) "已锁定原生像素格" else "已重采样定制格数"
        val confText = "$alignModeLabel ${gw}×${gh}（节距 %.2fpx · 平台纯度 %.2f）".format(px, det.medianIntraStd)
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

    private fun detectDrawnGridLines(lumPx: FloatArray, w: Int, h: Int, xCuts: IntArray, yCuts: IntArray): Boolean {
        if (xCuts.size < 10 || yCuts.size < 10) return false
        var xHits = 0
        val xChecks = xCuts.size - 2
        for (i in 1 until xCuts.size - 1) {
            val cx = xCuts[i].coerceIn(1, w - 2)
            val mx = ((xCuts[i - 1] + xCuts[i]) / 2).coerceIn(0, w - 1)
            var cutSum = 0.0
            var midSum = 0.0
            var rows = 0
            var y = 0
            while (y < h) {
                val base = y * w
                val cutMin = min(lumPx[base + cx], min(lumPx[base + cx - 1], lumPx[base + cx + 1]))
                cutSum += cutMin
                midSum += lumPx[base + mx]
                rows++
                y += 4
            }
            if (rows > 0 && (midSum - cutSum) / rows >= 12.0) xHits++
        }
        if (xChecks > 0 && xHits.toFloat() / xChecks >= 0.45f) return true

        var yHits = 0
        val yChecks = yCuts.size - 2
        for (i in 1 until yCuts.size - 1) {
            val cy = yCuts[i].coerceIn(1, h - 2)
            val my = ((yCuts[i - 1] + yCuts[i]) / 2).coerceIn(0, h - 1)
            var cutSum = 0.0
            var midSum = 0.0
            var cols = 0
            var x = 0
            while (x < w) {
                val cutMin = min(lumPx[cy * w + x], min(lumPx[(cy - 1) * w + x], lumPx[(cy + 1) * w + x]))
                cutSum += cutMin
                midSum += lumPx[my * w + x]
                cols++
                x += 4
            }
            if (cols > 0 && (midSum - cutSum) / cols >= 12.0) yHits++
        }
        return yChecks > 0 && yHits.toFloat() / yChecks >= 0.45f
    }

    private fun sampleGridCellsWithLocalSnap(
        rgb: IntArray,
        alpha: IntArray,
        hasAlpha: Boolean,
        gradMap: FloatArray,
        lumPx: FloatArray,
        gradDx: FloatArray,
        gradDy: FloatArray,
        w: Int,
        h: Int,
        gw: Int,
        gh: Int,
        phaseX: Float,
        phaseY: Float,
        outRgb: IntArray,
        outMask: BooleanArray,
        outProt: BooleanArray
    ) {
        val xCuts = PixelArtGridDetector.computeLocalCutBounds(gradDx, w, gw, phaseX)
        val yCuts = PixelArtGridDetector.computeLocalCutBounds(gradDy, h, gh, phaseY)
        val hasDrawnGrid = (w.toFloat() / max(1, gw) >= 7.0f) &&
            (h.toFloat() / max(1, gh) >= 7.0f) &&
            detectDrawnGridLines(lumPx, w, h, xCuts, yCuts)
        val trimRatio = if (hasDrawnGrid) 0.22f else 0.10f
        val nbrBuf = IntArray(80)
        for (r in 0 until gh) {
            val y0 = yCuts[r]
            val y1 = max(y0 + 1, yCuts[r + 1])
            val spanY = y1 - y0
            val padY = if (spanY >= 7) max(1, min(spanY / 3, (spanY * trimRatio).roundToInt())) else 0
            val ym0 = y0 + padY
            val ym1 = max(ym0 + 1, y1 - padY)
            for (c in 0 until gw) {
                val x0 = xCuts[c]
                val x1 = max(x0 + 1, xCuts[c + 1])
                val spanX = x1 - x0
                val padX = if (spanX >= 7) max(1, min(spanX / 3, (spanX * trimRatio).roundToInt())) else 0
                val xm0 = x0 + padX
                val xm1 = max(xm0 + 1, x1 - padX)

                // Fast uniform-cell scan skips OKLab clustering and neighbor buffer allocation on solid interior blocks
                var tot = 0
                var fgCnt = 0
                var minR = 255; var maxR = 0
                var minG = 255; var maxG = 0
                var minB = 255; var maxB = 0
                var sumR = 0L; var sumG = 0L; var sumB = 0L
                for (yy in ym0 until ym1) {
                    val off = yy * w
                    for (xx in xm0 until xm1) {
                        tot++
                        val idx = off + xx
                        if (hasAlpha && alpha[idx] < 128) continue
                        val p = rgb[idx]
                        val rr = argbRed(p); val gg = argbGreen(p); val bb = argbBlue(p)
                        fgCnt++
                        sumR += rr; sumG += gg; sumB += bb
                        if (rr < minR) minR = rr; if (rr > maxR) maxR = rr
                        if (gg < minG) minG = gg; if (gg > maxG) maxG = gg
                        if (bb < minB) minB = bb; if (bb > maxB) maxB = bb
                    }
                }
                if (tot == 0 || fgCnt.toFloat() / tot < 0.45f) continue
                val ci = r * gw + c
                if (maxR - minR <= 6 && maxG - minG <= 6 && maxB - minB <= 6) {
                    val mr = (sumR / fgCnt).toInt()
                    val mg = (sumG / fgCnt).toInt()
                    val mb = (sumB / fgCnt).toInt()
                    val lum = 0.299 * mr + 0.587 * mg + 0.114 * mb
                    outRgb[ci] = packRgb(mr, mg, mb)
                    outMask[ci] = true
                    outProt[ci] = lum <= 42.0
                    continue
                }

                val nx0 = max(0, x0 - (x1 - x0))
                val nx1 = min(w, x1 + (x1 - x0))
                val ny0 = max(0, y0 - (y1 - y0))
                val ny1 = min(h, y1 + (y1 - y0))
                val nStep = max(1, sqrt(((nx1 - nx0) * (ny1 - ny0)) / 64.0).toInt())
                var nbrCnt = 0
                var nbrLumSum = 0.0
                var ny = ny0
                while (ny < ny1 && nbrCnt < nbrBuf.size) {
                    val rOff = ny * w
                    var nx = nx0
                    while (nx < nx1 && nbrCnt < nbrBuf.size) {
                        val nIdx = rOff + nx
                        if (!hasAlpha || alpha[nIdx] >= 128) {
                            nbrBuf[nbrCnt++] = rgb[nIdx]
                            nbrLumSum += lumPx[nIdx]
                        }
                        nx += nStep
                    }
                    ny += nStep
                }
                val nbrPatch = if (nbrCnt > 0) nbrBuf.copyOf(nbrCnt) else null
                val nbrLum = if (nbrCnt > 0) nbrLumSum / nbrCnt else 255.0

                val (cellRgb, isFeature) = sampleAlignedCellCrisp(
                    rgb = rgb,
                    alpha = alpha,
                    hasAlpha = hasAlpha,
                    gradMap = gradMap,
                    w = w,
                    x0 = xm0,
                    y0 = ym0,
                    x1 = xm1,
                    y1 = ym1,
                    nbrPatch = nbrPatch,
                    nbrLum = nbrLum
                ) ?: continue
                outRgb[ci] = cellRgb
                outMask[ci] = true
                outProt[ci] = isFeature
            }
        }
    }

    private fun resamplePurifiedSpriteToTarget(
        srcRgb: IntArray,
        srcMask: BooleanArray,
        srcProt: BooleanArray,
        sw: Int,
        sh: Int,
        tw: Int,
        th: Int,
        outRgb: IntArray,
        outMask: BooleanArray,
        outProt: BooleanArray
    ) {
        val scaleX = sw.toDouble() / tw
        val scaleY = sh.toDouble() / th
        val downScale = max(scaleX, scaleY)
        val srcLum = DoubleArray(sw * sh) { i ->
            val col = srcRgb[i]
            0.299 * argbRed(col) + 0.587 * argbGreen(col) + 0.114 * argbBlue(col)
        }
        val fgCols = IntArray(max(16, (ceil(scaleX).toInt() + 2) * (ceil(scaleY).toInt() + 2)))
        val fgWts = DoubleArray(fgCols.size)
        val darkCols = IntArray(fgCols.size)
        val darkWts = DoubleArray(fgCols.size)
        val glintCols = IntArray(fgCols.size)
        val glintWts = DoubleArray(fgCols.size)
        val protCols = IntArray(fgCols.size)
        val protWts = DoubleArray(fgCols.size)

        for (tr in 0 until th) {
            val fy0 = tr * scaleY; val fy1 = (tr + 1) * scaleY
            val sr0 = max(0, floor(fy0).toInt()); val sr1 = min(sh, ceil(fy1).toInt())
            for (tc in 0 until tw) {
                val fx0 = tc * scaleX; val fx1 = (tc + 1) * scaleX
                val sc0 = max(0, floor(fx0).toInt()); val sc1 = min(sw, ceil(fx1).toInt())

                var totArea = 0.0; var fgArea = 0.0; var darkArea = 0.0; var glintArea = 0.0; var protArea = 0.0
                var fgN = 0; var dkN = 0; var glN = 0; var prN = 0
                for (sr in sr0 until sr1) {
                    val oy = min(fy1, sr + 1.0) - max(fy0, sr.toDouble())
                    if (oy <= 1e-6) continue
                    for (sc in sc0 until sc1) {
                        val ox = min(fx1, sc + 1.0) - max(fx0, sc.toDouble())
                        if (ox <= 1e-6) continue
                        val wOv = oy * ox
                        totArea += wOv
                        val sIdx = sr * sw + sc
                        if (!srcMask[sIdx]) continue
                        fgArea += wOv
                        val col = srcRgb[sIdx]
                        if (fgN < fgCols.size) {
                            fgCols[fgN] = col; fgWts[fgN] = wOv; fgN++
                        }
                        if (srcLum[sIdx] <= 58.0) {
                            darkArea += wOv
                            if (dkN < darkCols.size) {
                                darkCols[dkN] = col; darkWts[dkN] = wOv; dkN++
                            }
                        }
                        if (srcProt[sIdx]) {
                            protArea += wOv
                            if (prN < protCols.size) {
                                protCols[prN] = col; protWts[prN] = wOv; prN++
                            }
                            if (min(argbRed(col), min(argbGreen(col), argbBlue(col))) >= 205) {
                                glintArea += wOv
                                if (glN < glintCols.size) {
                                    glintCols[glN] = col; glintWts[glN] = wOv; glN++
                                }
                            }
                        }
                    }
                }
                if (totArea <= 0.0 || fgN == 0) continue
                val fgFrac = fgArea / totArea
                val darkFrac = darkArea / totArea
                if (fgFrac < 0.36 && darkFrac < 0.22) continue

                val nsr0 = max(0, sr0 - 1); val nsr1 = min(sh, sr1 + 1)
                val nsc0 = max(0, sc0 - 1); val nsc1 = min(sw, sc1 + 1)
                val nbrBuf = IntArray((nsr1 - nsr0) * (nsc1 - nsc0))
                var nbrCnt = 0; var nbrLumSum = 0.0
                for (sr in nsr0 until nsr1) {
                    for (sc in nsc0 until nsc1) {
                        val si = sr * sw + sc
                        if (srcMask[si]) {
                            nbrBuf[nbrCnt++] = srcRgb[si]
                            nbrLumSum += srcLum[si]
                        }
                    }
                }
                val nbrPatch = if (nbrCnt > 0) nbrBuf.copyOf(nbrCnt) else null
                val nbrLum = if (nbrCnt > 0) nbrLumSum / nbrCnt else 255.0
                val ti = tr * tw + tc

                if (glN > 0 && glintArea / max(1e-6, fgArea) >= 0.14 && darkArea / max(1e-6, fgArea) >= 0.24 && nbrLum < 170.0) {
                    val (cGlint, _) = PixelArtCelSampler.pickCrispCellColor(glintCols.copyOf(glN), glintWts.copyOf(glN), allowMinorityRescue = false)
                    outRgb[ti] = cGlint; outMask[ti] = true; outProt[ti] = true
                    continue
                }
                val chCols = IntArray(fgN); val chWts = DoubleArray(fgN)
                var chN = 0; var chArea = 0.0
                for (k in 0 until fgN) {
                    val cc = fgCols[k]
                    val cr = argbRed(cc); val cg = argbGreen(cc); val cb = argbBlue(cc)
                    val cMax = max(cr, max(cg, cb))
                    val cMin = min(cr, min(cg, cb))
                    val spanC = cMax - cMin
                    val satC = spanC.toDouble() / max(1, cMax)
                    val lum = 0.299 * cr + 0.587 * cg + 0.114 * cb
                    if (spanC >= 58 && satC >= 0.42 && lum > 64.0) {
                        chCols[chN] = cc; chWts[chN] = fgWts[k]; chN++; chArea += fgWts[k]
                    }
                }
                val patchSlice = fgCols.copyOf(fgN)
                val wSlice = fgWts.copyOf(fgN)
                val sortedR = IntArray(fgN) { argbRed(patchSlice[it]) }.also { it.sort() }
                val sortedG = IntArray(fgN) { argbGreen(patchSlice[it]) }.also { it.sort() }
                val sortedB = IntArray(fgN) { argbBlue(patchSlice[it]) }.also { it.sort() }
                val midFg = fgN / 2
                if (chN > 0 && chArea >= max(darkArea, 0.30 * fgArea) && chArea / max(1e-6, fgArea) < 0.72) {
                    val (cCh, _) = PixelArtCelSampler.pickCrispCellColor(chCols.copyOf(chN), chWts.copyOf(chN), allowMinorityRescue = false)
                    val dCh = sqrt(
                        ((argbRed(cCh) - sortedR[midFg]) * (argbRed(cCh) - sortedR[midFg]) +
                            (argbGreen(cCh) - sortedG[midFg]) * (argbGreen(cCh) - sortedG[midFg]) +
                            (argbBlue(cCh) - sortedB[midFg]) * (argbBlue(cCh) - sortedB[midFg])).toDouble()
                    )
                    if (dCh >= 48.0) {
                        outRgb[ti] = cCh; outMask[ti] = true; outProt[ti] = true
                        continue
                    }
                }
                val darkThresh = if (downScale <= 1.35) 0.30 else if (nbrLum >= 170.0) 0.32 else 0.44
                if (dkN > 0 && darkArea / max(1e-6, fgArea) >= darkThresh) {
                    val (cDark, _) = PixelArtCelSampler.pickCrispCellColor(darkCols.copyOf(dkN), darkWts.copyOf(dkN), allowMinorityRescue = false)
                    outRgb[ti] = cDark; outMask[ti] = true; outProt[ti] = true
                    continue
                }
                if (downScale <= 1.65 && prN > 0 && (protArea / max(1e-6, fgArea)) in 0.22..0.50) {
                    val (cProt, _) = PixelArtCelSampler.pickCrispCellColor(protCols.copyOf(prN), protWts.copyOf(prN), allowMinorityRescue = false)
                    val dMed = sqrt(
                        ((argbRed(cProt) - sortedR[midFg]) * (argbRed(cProt) - sortedR[midFg]) +
                            (argbGreen(cProt) - sortedG[midFg]) * (argbGreen(cProt) - sortedG[midFg]) +
                            (argbBlue(cProt) - sortedB[midFg]) * (argbBlue(cProt) - sortedB[midFg])).toDouble()
                    )
                    if (dMed >= 52.0) {
                        outRgb[ti] = cProt; outMask[ti] = true; outProt[ti] = true
                        continue
                    }
                }
                val (cMain, feat) = PixelArtCelSampler.pickCrispCellColor(
                    patchRgb = patchSlice,
                    weights = wSlice,
                    minOutlierFrac = 0.16,
                    allowMinorityRescue = (downScale <= 1.55),
                    nbrPatchRgb = nbrPatch
                )
                outRgb[ti] = cMain; outMask[ti] = true; outProt[ti] = feat
            }
        }
    }

    private fun sampleAlignedCellCrisp(
        rgb: IntArray,
        alpha: IntArray,
        hasAlpha: Boolean,
        gradMap: FloatArray,
        w: Int,
        x0: Int,
        y0: Int,
        x1: Int,
        y1: Int,
        nbrPatch: IntArray?,
        nbrLum: Double
    ): Pair<Int, Boolean>? {
        val cap = max(1, (y1 - y0) * (x1 - x0))
        val patch = IntArray(cap)
        val weights = DoubleArray(cap)
        var tot = 0
        var fgCnt = 0
        var dkCnt = 0
        var lumSum = 0.0
        var darkLumSum = 0.0
        var maxBrightNeutral = 0
        for (y in y0 until y1) {
            val rowOff = y * w
            for (x in x0 until x1) {
                tot++
                val idx = rowOff + x
                if (hasAlpha && alpha[idx] < 128) continue
                val col = rgb[idx]
                val r = argbRed(col); val g = argbGreen(col); val b = argbBlue(col)
                val wt = exp(-0.16 * gradMap[idx].toDouble())
                patch[fgCnt] = col
                weights[fgCnt] = wt
                fgCnt++

                val lum = 0.299 * r + 0.587 * g + 0.114 * b
                val ch = max(r, max(g, b)) - min(r, min(g, b))
                val minRgb = min(r, min(g, b))
                lumSum += lum
                if (lum <= 58.0) {
                    dkCnt++
                    darkLumSum += lum
                }
                if (minRgb >= 175 && ch <= 32 && minRgb > maxBrightNeutral) {
                    maxBrightNeutral = minRgb
                }
            }
        }
        if (tot == 0 || fgCnt.toFloat() / tot < 0.45f) return null

        val meanLum = lumSum / fgCnt
        val darkFrac = dkCnt.toDouble() / fgCnt
        val darkLum = if (dkCnt > 0) darkLumSum / dkCnt else 255.0
        // Keep interior bright catchlight inside dark eye socket, never when bright exterior margin bleeds over contour
        if (nbrLum < 175.0 && darkFrac >= 0.20 && meanLum <= 145.0 && maxBrightNeutral >= max(175.0, darkLum + 110.0)) {
            return packRgb(255, 255, 255) to true
        }

        val pSlice = if (fgCnt == cap) patch else patch.copyOf(fgCnt)
        val wSlice = if (fgCnt == cap) weights else weights.copyOf(fgCnt)
        val (picked, rescued) = PixelArtCelSampler.pickCrispCellColor(
            patchRgb = pSlice,
            weights = wSlice,
            minOutlierFrac = 0.16,
            allowMinorityRescue = true,
            nbrPatchRgb = nbrPatch
        )
        val pickedLum = 0.299 * argbRed(picked) + 0.587 * argbGreen(picked) + 0.114 * argbBlue(picked)
        return picked to (rescued || pickedLum <= 42.0)
    }
}
