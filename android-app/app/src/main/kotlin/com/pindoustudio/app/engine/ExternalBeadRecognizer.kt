package com.pindoustudio.app.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.converter.argbAlpha
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.engine.converter.packRgb
import com.pindoustudio.app.engine.recognizer.ChartGridRecognizer
import com.pindoustudio.app.engine.recognizer.CraftPhotoRecognizer
import com.pindoustudio.app.engine.recognizer.PixelArtGridAligner
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PhotoSlot
import kotlin.math.max
import kotlin.math.roundToInt

enum class ExternalImportHint(val label: String, val desc: String) {
    AUTO("智能判断", "自动区分外部图纸网格、AI 无网格像素图与实物成品照"),
    PIXEL_ART("AI/像素画对齐", "FFT 自动识别无网格像素画与 AI 重绘图原生格数"),
    CHART("外部拼豆图纸", "小红书/其他生成器导出的网格色号图"),
    CRAFT("拼好/烫好成品照", "抠除桌面反光与豆孔阴影还原像素格")
}

enum class DetectedSourceType(val label: String) {
    EXTERNAL_CHART("外部网格图纸"),
    PIXEL_ART_ALIGNED("像素画原生对齐"),
    CRAFT_PITCH_LOCKED("实物成品（豆格精准锁定）"),
    CRAFT_SHAPE_ESTIMATED("实物成品（轮廓比例估算）")
}

data class RecognitionResult(
    val pattern: BeadPattern,
    val detectedType: DetectedSourceType,
    val confidenceLabel: String,
    val hasCellTextCodes: Boolean,
    val detectedPitchPx: Float,
    val suggestedSlot: PhotoSlot,
    val markCompletedByDefault: Boolean
)

/**
 * Pure offline recognizer facade for external gridded bead charts and physical craft photos.
 *
 * Delegates pitch detection, chart grid extraction, and craft tabletop segmentation to cohesive
 * submodules under `engine.recognizer`.
 */
object ExternalBeadRecognizer {

    fun decodeBoundedBitmap(context: Context, uri: Uri, maxSide: Int = 2048): Bitmap? {
        val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream1 = context.contentResolver.openInputStream(uri) ?: return null
        stream1.use {
            BitmapFactory.decodeStream(it, null, optsBounds)
        }
        val srcW = optsBounds.outWidth
        val srcH = optsBounds.outHeight
        if (srcW <= 0 || srcH <= 0) return null

        var sampleSize = 1
        while (max(srcW / sampleSize, srcH / sampleSize) > (maxSide * 1.5f).roundToInt()) {
            sampleSize *= 2
        }

        val optsDecode = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, optsDecode)
        } ?: return null

        val curMax = max(decoded.width, decoded.height)
        val bounded = if (curMax <= maxSide) {
            decoded
        } else {
            val scale = maxSide.toFloat() / curMax.toFloat()
            val dstW = max(1, (decoded.width * scale).roundToInt())
            val dstH = max(1, (decoded.height * scale).roundToInt())
            val scaled = Bitmap.createScaledBitmap(decoded, dstW, dstH, true)
            if (scaled != decoded) decoded.recycle()
            scaled
        }

        val orientation = runCatching {
            context.contentResolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bounded
        }

        val rotated = Bitmap.createBitmap(bounded, 0, 0, bounded.width, bounded.height, matrix, true)
        if (rotated != bounded) bounded.recycle()
        return rotated
    }

    fun recognize(
        bitmap: Bitmap,
        paletteRepo: PaletteRepository,
        title: String,
        hint: ExternalImportHint = ExternalImportHint.AUTO,
        overrideWidth: Int? = null,
        overrideHeight: Int? = null,
        craftMaxColors: Int = 14
    ): RecognitionResult {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        return recognizePixels(pixels, w, h, paletteRepo, title, hint, overrideWidth, overrideHeight, craftMaxColors)
    }

    internal fun recognizePixels(
        pixels: IntArray,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository,
        title: String,
        hint: ExternalImportHint = ExternalImportHint.AUTO,
        overrideWidth: Int? = null,
        overrideHeight: Int? = null,
        craftMaxColors: Int = 14
    ): RecognitionResult {
        val cleanTitle = title.ifBlank { "导入拼豆作品" }
        val rgb = IntArray(w * h)
        val alpha = IntArray(w * h)
        var transparentCount = 0
        for (i in pixels.indices) {
            val p = pixels[i]
            val a = argbAlpha(p)
            alpha[i] = a
            if (a < 128) transparentCount++
            if (a == 255) {
                rgb[i] = p
            } else {
                val af = a / 255f
                val r = (argbRed(p) * af + 255f * (1f - af)).roundToInt().coerceIn(0, 255)
                val g = (argbGreen(p) * af + 255f * (1f - af)).roundToInt().coerceIn(0, 255)
                val b = (argbBlue(p) * af + 255f * (1f - af)).roundToInt().coerceIn(0, 255)
                rgb[i] = packRgb(r, g, b)
            }
        }
        val hasAlpha = transparentCount > (w * h * 0.05).roundToInt()

        if (hint == ExternalImportHint.AUTO || hint == ExternalImportHint.CHART) {
            val chartRes = ChartGridRecognizer.tryRecognizeChart(
                rgb = rgb,
                w = w,
                h = h,
                paletteRepo = paletteRepo,
                title = cleanTitle,
                forceChart = (hint == ExternalImportHint.CHART),
                overrideW = overrideWidth,
                overrideH = overrideHeight
            )
            if (chartRes != null) return chartRes
        }

        if (hint == ExternalImportHint.AUTO || hint == ExternalImportHint.PIXEL_ART) {
            val pixelRes = PixelArtGridAligner.tryRecognizePixelArt(
                rgb = rgb,
                alpha = alpha,
                hasAlpha = hasAlpha,
                w = w,
                h = h,
                paletteRepo = paletteRepo,
                title = cleanTitle,
                forcePixelArt = (hint == ExternalImportHint.PIXEL_ART),
                overrideW = overrideWidth,
                overrideH = overrideHeight,
                maxColors = if (hint == ExternalImportHint.AUTO) max(craftMaxColors, 20) else craftMaxColors
            )
            if (pixelRes != null) return pixelRes
        }

        return CraftPhotoRecognizer.recognizeCraftPhoto(
            rgb = rgb,
            alpha = alpha,
            hasAlpha = hasAlpha,
            w = w,
            h = h,
            paletteRepo = paletteRepo,
            title = cleanTitle,
            overrideW = overrideWidth,
            overrideH = overrideHeight,
            craftMaxColors = craftMaxColors
        )
    }
}
