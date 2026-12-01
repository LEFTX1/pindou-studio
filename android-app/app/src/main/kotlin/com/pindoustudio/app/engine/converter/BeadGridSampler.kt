package com.pindoustudio.app.engine.converter

import android.graphics.Bitmap
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.ConvertStyle
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Photo-to-grid cell sampling for both full-frame photo fusion and isolated cutout outline modes. */
internal object BeadGridSampler {

    private fun scaleBitmapArgb(srcPx: IntArray, w: Int, h: Int, dw: Int, dh: Int): IntArray {
        val tmpBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        tmpBmp.setPixels(srcPx, 0, w, 0, 0, w, h)
        val scaled = Bitmap.createScaledBitmap(tmpBmp, dw, dh, true)
        val out = IntArray(dw * dh)
        scaled.getPixels(out, 0, dw, 0, 0, dw, dh)
        tmpBmp.recycle()
        if (scaled !== tmpBmp) scaled.recycle()
        return out
    }

    fun sampleCoverPhoto(
        src: Bitmap,
        tw: Int,
        th: Int,
        suppressGreen: Boolean,
        style: ConvertStyle = ConvertStyle.PHOTO_REFINED,
        subPal: List<PaletteColor> = emptyList(),
        cap: Int = 14,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outMask: BooleanArray,
        outEyes: MutableList<GridEye>,
        outEyeBoost: BooleanArray,
        outPxPerCell: DoubleArray,
        outIsFrontal: BooleanArray,
        outCelProtect: BooleanArray? = null
    ) {
        val sw = src.width.coerceAtLeast(1)
        val sh = src.height.coerceAtLeast(1)
        val srcPx = IntArray(sw * sh)
        src.getPixels(srcPx, 0, sw, 0, 0, sw, sh)
        sampleCoverPixels(
            srcPx = srcPx,
            srcW = sw,
            srcH = sh,
            tw = tw,
            th = th,
            suppressGreen = suppressGreen,
            style = style,
            subPal = subPal,
            cap = cap,
            outRgb = outRgb,
            outRawRgb = outRawRgb,
            outMask = outMask,
            outEyes = outEyes,
            outEyeBoost = outEyeBoost,
            outPxPerCell = outPxPerCell,
            outIsFrontal = outIsFrontal,
            outCelProtect = outCelProtect
        )
    }

    internal fun sampleCoverPixels(
        srcPx: IntArray,
        srcW: Int,
        srcH: Int,
        tw: Int,
        th: Int,
        suppressGreen: Boolean,
        style: ConvertStyle = ConvertStyle.PHOTO_REFINED,
        subPal: List<PaletteColor> = emptyList(),
        cap: Int = 14,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outMask: BooleanArray,
        outEyes: MutableList<GridEye>,
        outEyeBoost: BooleanArray,
        outPxPerCell: DoubleArray,
        outIsFrontal: BooleanArray,
        scaleArgb: (IntArray, Int, Int, Int, Int) -> IntArray = ::scaleBitmapArgb,
        outCelProtect: BooleanArray? = null
    ) {
        val maxHiDim = when (style) {
            ConvertStyle.SLIC_ABSTRACTION -> 300f
            ConvertStyle.PIXEL_ART_CEL -> 360f
            else -> 512f
        }
        val hiRatio = min(1f, maxHiDim / max(srcW, srcH))
        val ew = max(tw * 2, (srcW * hiRatio).roundToInt().coerceAtLeast(32))
        val eh = max(th * 2, (srcH * hiRatio).roundToInt().coerceAtLeast(32))
        val rawPx = if (ew == srcW && eh == srcH) srcPx.copyOf() else scaleArgb(srcPx, srcW, srcH, ew, eh)

        val wb = ColorPhotoEnhancer.autoWbAndExposure(rawPx, ew, eh, fgMask = null)
        val rawEyes = EyeDetector.detectHighResEyePair(wb, rawPx, ew, eh, fgMask = null, upscaleArgb = scaleArgb)

        val pxPerCell = min(ew.toDouble() / tw, eh.toDouble() / th)
        outPxPerCell[0] = pxPerCell

        val cw: Int
        val ch: Int
        val px: IntArray
        val activeEyes: List<RawEyeCand>
        if (pxPerCell >= 4.2 || style == ConvertStyle.SLIC_ABSTRACTION || style == ConvertStyle.PIXEL_ART_CEL) {
            cw = if (style == ConvertStyle.PIXEL_ART_CEL && pxPerCell < 4.0) max(tw * 4, ew) else ew
            ch = if (style == ConvertStyle.PIXEL_ART_CEL && pxPerCell < 4.0) max(th * 4, eh) else eh
            val upRaw = if (cw == ew && ch == eh) rawPx else scaleArgb(srcPx, srcW, srcH, cw, ch)
            val upWb = if (cw == ew && ch == eh) wb else ColorPhotoEnhancer.autoWbAndExposure(upRaw, cw, ch, fgMask = null)
            activeEyes = if (cw == ew && ch == eh) rawEyes else ColorPhotoEnhancer.rescaleRawEyes(rawEyes, ew, eh, cw, ch)
            val enh = ColorPhotoEnhancer.finishStudioEnhance(upWb, upRaw, cw, ch, fgMask = null, rawEyes = activeEyes, suppressGreen = suppressGreen)
            px = when (style) {
                ConvertStyle.CARTOON_MODE -> ColorPhotoEnhancer.unsharpMaskRgb(enh, cw, ch, amount = 0.42f, rawEyes = activeEyes)
                ConvertStyle.SLIC_ABSTRACTION, ConvertStyle.PIXEL_ART_CEL -> enh
                ConvertStyle.PHOTO_REFINED -> ColorPhotoEnhancer.oklabBilateralFilterRgb(enh, cw, ch, rawEyes = activeEyes)
            }
        } else {
            cw = tw * 4
            ch = th * 4
            val upRaw = if (cw == srcW && ch == srcH) srcPx.copyOf() else scaleArgb(srcPx, srcW, srcH, cw, ch)
            val upWb = ColorPhotoEnhancer.autoWbAndExposure(upRaw, cw, ch, fgMask = null)
            activeEyes = ColorPhotoEnhancer.rescaleRawEyes(rawEyes, ew, eh, cw, ch)
            val enhUp = ColorPhotoEnhancer.finishStudioEnhance(upWb, upRaw, cw, ch, fgMask = null, rawEyes = activeEyes, suppressGreen = suppressGreen)
            px = ColorPhotoEnhancer.unsharpMaskRgb(enhUp, cw, ch, amount = 0.52f, rawEyes = activeEyes)
        }

        val escaleX = tw.toDouble() / ew
        val escaleY = th.toDouble() / eh
        val eminScale = min(escaleX, escaleY)
        for (re in rawEyes) {
            outEyes.add(re.toGridEye(scaleX = escaleX, scaleY = escaleY, rScale = eminScale))
        }
        outIsFrontal[0] = EyeDetector.unifyFrontalEyePair(outEyes)
        val isDarkMaskMode = outEyes.any { it.kind == "dark_mask" }

        for (r in 0 until th) {
            val sy0 = floor(r.toDouble() * ch / th).toInt().coerceIn(0, ch - 1)
            val sy1 = ceil((r + 1).toDouble() * ch / th).toInt().coerceIn(sy0 + 1, ch)
            for (c in 0 until tw) {
                val sx0 = floor(c.toDouble() * cw / tw).toInt().coerceIn(0, cw - 1)
                val sx1 = ceil((c + 1).toDouble() * cw / tw).toInt().coerceIn(sx0 + 1, cw)
                val acc = CellAccumulator()
                for (sy in sy0 until sy1) {
                    val rowOff = sy * cw
                    for (sx in sx0 until sx1) {
                        acc.add(px[rowOff + sx])
                    }
                }
                val i = r * tw + c
                outMask[i] = true
                resolveSocketCell(acc, r, c, i, outEyes, pxPerCell, isDarkMaskMode, outEyeBoost, outRgb, outRawRgb)
            }
        }

        if (style == ConvertStyle.PIXEL_ART_CEL) {
            val celProt = outCelProtect ?: BooleanArray(tw * th)
            PixelArtCelSampler.applyCelPipelineToSampledGrid(
                enhPx = px,
                hw = cw,
                hh = ch,
                fgHi = null,
                tw = tw,
                th = th,
                mask = outMask,
                eyeBoost = outEyeBoost,
                rawEyes = activeEyes,
                suppressGreen = suppressGreen,
                wasUpscaled = min(srcW, srcH) < max(tw, th) * 3,
                outRgb = outRgb,
                outRawRgb = outRawRgb,
                outCellProtect = celProt,
                srcToCellTransform = PixelArtCelSampler.makeCoverCellBoxTransform(cw, ch, tw, th)
            )
        } else if (style == ConvertStyle.SLIC_ABSTRACTION && subPal.isNotEmpty()) {
            SlicAbstractionSampler.applyCoupledSlicAbstraction(
                hiPx = px, hw = cw, hh = ch, fgHi = null,
                tw = tw, th = th, mask = outMask, eyeBoost = outEyeBoost,
                subPal = subPal, cap = cap, outRgb = outRgb, outRawRgb = outRawRgb
            )
        } else if (style == ConvertStyle.CARTOON_MODE) {
            SlicAbstractionSampler.sampleCartoonSalienceGrid(
                hiPx = px, hw = cw, hh = ch, fgHi = null,
                tw = tw, th = th, mask = outMask, eyeBoost = outEyeBoost,
                outRgb = outRgb, outRawRgb = outRawRgb
            )
        }
    }

    fun sampleCutoutSubject(
        src: Bitmap,
        tw: Int,
        th: Int,
        margin: Int,
        suppressGreen: Boolean,
        stripSecondaryBg: Boolean,
        style: ConvertStyle = ConvertStyle.PHOTO_REFINED,
        outRgb: IntArray,
        outRawRgb: IntArray,
        outMask: BooleanArray,
        outEyes: MutableList<GridEye>,
        outEyeBoost: BooleanArray,
        outPxPerCell: DoubleArray,
        outIsFrontal: BooleanArray,
        outCelProtect: BooleanArray? = null
    ) {
        val maxSegDim = 220f
        val sRatio = min(1f, maxSegDim / max(src.width, src.height))
        val sw = (src.width * sRatio).roundToInt().coerceAtLeast(16)
        val sh = (src.height * sRatio).roundToInt().coerceAtLeast(16)
        val segBmp = Bitmap.createScaledBitmap(src, sw, sh, true)
        val segPx = IntArray(sw * sh)
        segBmp.getPixels(segPx, 0, sw, 0, 0, sw, sh)
        if (segBmp !== src) segBmp.recycle()

        val seg = ForegroundSegmenter.segmentCutoutForeground(segPx, sw, sh, stripSecondaryBg = stripSecondaryBg)

        val maxHiDim = 512f
        val hiRatio = min(1f, maxHiDim / max(src.width, src.height))
        val hw = max(tw * 2, (src.width * hiRatio).roundToInt().coerceAtLeast(sw))
        val hh = max(th * 2, (src.height * hiRatio).roundToInt().coerceAtLeast(sh))
        val hiBmp = Bitmap.createScaledBitmap(src, hw, hh, true)
        val hiRawPx = IntArray(hw * hh)
        hiBmp.getPixels(hiRawPx, 0, hw, 0, 0, hw, hh)
        if (hiBmp !== src) hiBmp.recycle()

        val fgHi = BooleanArray(hw * hh)
        for (r in 0 until hh) {
            val sr = ((r + 0.5f) * sh / hh - 0.5f).coerceIn(0f, (sh - 1).toFloat())
            val r0 = floor(sr).toInt()
            val r1 = min(sh - 1, r0 + 1)
            val fy = sr - r0
            for (c in 0 until hw) {
                val sc = ((c + 0.5f) * sw / hw - 0.5f).coerceIn(0f, (sw - 1).toFloat())
                val c0 = floor(sc).toInt()
                val c1 = min(sw - 1, c0 + 1)
                val fx = sc - c0
                val v00 = if (seg.fg[r0 * sw + c0]) 1f else 0f
                val v01 = if (seg.fg[r0 * sw + c1]) 1f else 0f
                val v10 = if (seg.fg[r1 * sw + c0]) 1f else 0f
                val v11 = if (seg.fg[r1 * sw + c1]) 1f else 0f
                val v = (v00 * (1f - fx) + v01 * fx) * (1f - fy) + (v10 * (1f - fx) + v11 * fx) * fy
                fgHi[r * hw + c] = v >= 0.5f
            }
        }

        val wb = ColorPhotoEnhancer.autoWbAndExposure(hiRawPx, hw, hh, fgMask = fgHi)
        val rawEyes = EyeDetector.detectHighResEyePair(wb, hiRawPx, hw, hh, fgMask = fgHi)
        val enhPx = ColorPhotoEnhancer.finishStudioEnhance(wb, hiRawPx, hw, hh, fgMask = fgHi, rawEyes = rawEyes, suppressGreen = suppressGreen)

        var minX = hw
        var maxX = 0
        var minY = hh
        var maxY = 0
        for (r in 0 until hh) {
            for (c in 0 until hw) {
                if (fgHi[r * hw + c]) {
                    if (c < minX) minX = c
                    if (c > maxX) maxX = c
                    if (r < minY) minY = r
                    if (r > maxY) maxY = r
                }
            }
        }
        if (maxX < minX) {
            sampleCoverPhoto(
                src = src,
                tw = tw,
                th = th,
                suppressGreen = suppressGreen,
                style = style,
                outRgb = outRgb,
                outRawRgb = outRawRgb,
                outMask = outMask,
                outEyes = outEyes,
                outEyeBoost = outEyeBoost,
                outPxPerCell = outPxPerCell,
                outIsFrontal = outIsFrontal
            )
            return
        }

        val boxW = (maxX - minX + 1).toFloat()
        val boxH = (maxY - minY + 1).toFloat()
        val innerW = max(1, tw - margin * 2).toFloat()
        val innerH = max(1, th - margin * 2).toFloat()
        val fitScale = min(innerW / boxW, innerH / boxH)
        val drawW = boxW * fitScale
        val drawH = boxH * fitScale
        val offX = (tw - drawW) / 2f
        val offY = (th - drawH) / 2f

        val pxPerCell = 1.0 / max(1e-4, fitScale.toDouble())
        outPxPerCell[0] = pxPerCell
        val hiClean = if (pxPerCell >= 4.2 || style == ConvertStyle.PIXEL_ART_CEL) {
            when (style) {
                ConvertStyle.CARTOON_MODE -> ColorPhotoEnhancer.unsharpMaskRgb(enhPx, hw, hh, amount = 0.42f, rawEyes = rawEyes)
                ConvertStyle.PIXEL_ART_CEL -> enhPx
                else -> ColorPhotoEnhancer.oklabBilateralFilterRgb(enhPx, hw, hh, rawEyes = rawEyes)
            }
        } else {
            ColorPhotoEnhancer.unsharpMaskRgb(enhPx, hw, hh, amount = 0.48f, rawEyes = rawEyes)
        }

        val cleanFgHi = fgHi.copyOf()
        if (seg.domBgClusters.isNotEmpty()) {
            val coreHi = ForegroundSegmenter.morphErode8(fgHi, hw, hh, 3)
            for (i in 0 until hw * hh) {
                if (!fgHi[i] || coreHi[i]) continue
                val col = hiClean[i]
                val lab = PaletteRepository.rgbToLab(argbRed(col), argbGreen(col), argbBlue(col))
                var bestD = Float.MAX_VALUE
                for (cl in seg.domBgClusters) {
                    val dl = lab[0].toFloat() - cl[0]
                    val da = (lab[1].toFloat() - cl[1]) * 1.35f
                    val db = (lab[2].toFloat() - cl[2]) * 1.35f
                    val d = sqrt(dl * dl + da * da + db * db)
                    if (d < bestD) bestD = d
                }
                if (bestD <= 22.0f) cleanFgHi[i] = false
            }
        }

        val scaleD = fitScale.toDouble()
        for (re in rawEyes) {
            outEyes.add(
                re.toGridEye(
                    scaleX = scaleD,
                    scaleY = scaleD,
                    rScale = scaleD,
                    offX = offX.toDouble(),
                    offY = offY.toDouble(),
                    srcMinX = minX.toDouble(),
                    srcMinY = minY.toDouble()
                )
            )
        }
        outIsFrontal[0] = EyeDetector.unifyFrontalEyePair(outEyes)
        val isDarkMaskMode = outEyes.any { it.kind == "dark_mask" }

        val cellCov = FloatArray(tw * th)
        for (r in margin until th - margin) {
            for (c in margin until tw - margin) {
                val srcX0 = floor(((c - offX) / fitScale + minX).toDouble()).toInt().coerceIn(0, hw - 1)
                val srcX1 = ceil(((c + 1f - offX) / fitScale + minX).toDouble()).toInt().coerceIn(srcX0 + 1, hw)
                val srcY0 = floor(((r - offY) / fitScale + minY).toDouble()).toInt().coerceIn(0, hh - 1)
                val srcY1 = ceil(((r + 1f - offY) / fitScale + minY).toDouble()).toInt().coerceIn(srcY0 + 1, hh)
                val accClean = CellAccumulator()
                val accRaw = CellAccumulator()
                var totalCnt = 0
                for (sy in srcY0 until srcY1) {
                    val rowOff = sy * hw
                    for (sx in srcX0 until srcX1) {
                        totalCnt++
                        val idx = rowOff + sx
                        if (fgHi[idx]) {
                            val p = hiClean[idx]
                            accRaw.add(p)
                            if (cleanFgHi[idx]) accClean.add(p)
                        }
                    }
                }
                if (totalCnt <= 0) continue
                val frac = accRaw.cnt.toFloat() / totalCnt
                if (frac < 0.45f) continue
                if (accClean.cnt == 0 && frac < 0.78f) continue
                val chosenAcc = if (accClean.cnt >= max(2, (accRaw.cnt * 0.25f).toInt())) accClean else accRaw

                val cellIdx = r * tw + c
                outMask[cellIdx] = true
                resolveSocketCell(chosenAcc, r, c, cellIdx, outEyes, pxPerCell, isDarkMaskMode, outEyeBoost, outRgb, outRawRgb)
                cellCov[cellIdx] = frac
            }
        }

        if (style == ConvertStyle.PIXEL_ART_CEL) {
            val celProt = outCelProtect ?: BooleanArray(tw * th)
            PixelArtCelSampler.applyCelPipelineToSampledGrid(
                enhPx = enhPx,
                hw = hw,
                hh = hh,
                fgHi = cleanFgHi,
                tw = tw,
                th = th,
                mask = outMask,
                eyeBoost = outEyeBoost,
                rawEyes = rawEyes,
                suppressGreen = suppressGreen,
                wasUpscaled = min(src.width, src.height) < max(tw, th) * 3,
                outRgb = outRgb,
                outRawRgb = outRawRgb,
                outCellProtect = celProt
            ) { r, c ->
                val sx0 = floor(((c - offX) / fitScale + minX).toDouble()).toInt().coerceIn(0, hw - 1)
                val sx1 = ceil(((c + 1f - offX) / fitScale + minX).toDouble()).toInt().coerceIn(sx0 + 1, hw)
                val sy0 = floor(((r - offY) / fitScale + minY).toDouble()).toInt().coerceIn(0, hh - 1)
                val sy1 = ceil(((r + 1f - offY) / fitScale + minY).toDouble()).toInt().coerceIn(sy0 + 1, hh)
                intArrayOf(sx0, sy0, sx1, sy1)
            }
        }

        val safeTopRow = max(margin, (th * 0.25f).toInt())
        for (r in safeTopRow until th - margin) {
            for (c in margin until tw - margin) {
                val idx = r * tw + c
                if (!outMask[idx] || cellCov[idx] >= 0.62f) continue
                var ortho = 0
                if (r > 0 && outMask[idx - tw]) ortho++
                if (r + 1 < th && outMask[idx + tw]) ortho++
                if (c > 0 && outMask[idx - 1]) ortho++
                if (c + 1 < tw && outMask[idx + 1]) ortho++
                if (ortho <= 1) {
                    outMask[idx] = false
                }
            }
        }
    }

    fun resolveSocketCell(
        acc: CellAccumulator,
        r: Int,
        c: Int,
        cellIdx: Int,
        eyes: List<GridEye>,
        pxPerCell: Double,
        isDarkMaskMode: Boolean,
        outEyeBoost: BooleanArray,
        outRgb: IntArray,
        outRawRgb: IntArray
    ) {
        var nearSocket = false
        var inCoreClose = false
        for (eg in eyes) {
            val dyN = (r + 0.5 - eg.gy) / max(0.85, eg.ry)
            val dxN = (c + 0.5 - eg.gx) / max(0.85, eg.rx)
            val d2 = dyN * dyN + dxN * dxN
            if (d2 <= 2.6) {
                nearSocket = true
                if (d2 <= 0.72) inCoreClose = true
            }
        }
        outEyeBoost[cellIdx] = nearSocket
        outRawRgb[cellIdx] = acc.resolveRawAvgRgb()
        outRgb[cellIdx] = acc.resolveRgb(
            nearSocket = nearSocket,
            inCoreClose = inCoreClose,
            isDarkMaskMode = isDarkMaskMode,
            pxPerCell = pxPerCell
        )
    }
}
