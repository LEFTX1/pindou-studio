package com.pindoustudio.app.engine.converter

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

internal fun argbAlpha(argb: Int): Int = (argb ushr 24) and 0xFF
internal fun argbRed(argb: Int): Int = (argb ushr 16) and 0xFF
internal fun argbGreen(argb: Int): Int = (argb ushr 8) and 0xFF
internal fun argbBlue(argb: Int): Int = argb and 0xFF

internal fun packArgb(a: Int, r: Int, g: Int, b: Int): Int =
    ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

internal fun packRgb(r: Int, g: Int, b: Int): Int = packArgb(0xFF, r, g, b)

internal data class GridEye(
    var gy: Double,
    var gx: Double,
    var rx: Double,
    var ry: Double,
    var rGrid: Double,
    val hlDy: Double,
    val hlDx: Double,
    val ringLum: Double,
    val kind: String = "bright_ring",
    var pGy: Double = gy,
    var pGx: Double = gx,
    val hasInnerGlint: Boolean = false,
    val glintStrength: Double = 0.0,
    val aspectTilt: Double = 0.0,
    val brownFrac: Double = 0.0,
    val warmLidRgb: IntArray? = null,
    var irisRgb: IntArray? = null,
    val irisLum: Double = 0.0,
    val irisCoverage: Double = 0.0
)

internal data class RawEyeCand(
    val cy: Double,
    val cx: Double,
    val rxPx: Double,
    val ryPx: Double,
    val rPx: Double,
    val fill: Double,
    val coreLum: Double,
    val ringLum: Double,
    val contrast: Double,
    val chroma: Double,
    val hlDy: Double,
    val hlDx: Double,
    val score: Double,
    val kind: String = "bright_ring",
    val pCy: Double = cy,
    val pCx: Double = cx,
    val hasInnerGlint: Boolean = false,
    val glintStrength: Double = 0.0,
    val aspectTilt: Double = 0.0,
    val brownFrac: Double = 0.0,
    val warmLidRgb: IntArray? = null,
    val irisRgb: IntArray? = null,
    val irisLum: Double = 0.0,
    val irisCoverage: Double = 0.0
) {
    /** Maps pixel-space eye candidate coordinates onto the quantized bead grid. */
    fun toGridEye(
        scaleX: Double,
        scaleY: Double,
        rScale: Double = min(scaleX, scaleY),
        offX: Double = 0.0,
        offY: Double = 0.0,
        srcMinX: Double = 0.0,
        srcMinY: Double = 0.0
    ): GridEye = GridEye(
        gy = (cy - srcMinY) * scaleY + offY,
        gx = (cx - srcMinX) * scaleX + offX,
        rx = max(0.35, rxPx * scaleX),
        ry = max(0.35, ryPx * scaleY),
        rGrid = rPx * rScale,
        hlDy = hlDy,
        hlDx = hlDx,
        ringLum = ringLum,
        kind = kind,
        pGy = (pCy - srcMinY) * scaleY + offY,
        pGx = (pCx - srcMinX) * scaleX + offX,
        hasInnerGlint = hasInnerGlint,
        glintStrength = glintStrength,
        aspectTilt = aspectTilt,
        brownFrac = brownFrac,
        warmLidRgb = warmLidRgb,
        irisRgb = irisRgb,
        irisLum = irisLum,
        irisCoverage = irisCoverage
    )
}

internal class RgbPlanes(val r: FloatArray, val g: FloatArray, val b: FloatArray)

internal data class CutoutSegResult(
    val fg: BooleanArray,
    val domBgClusters: List<FloatArray>,
    val sw: Int,
    val sh: Int
)

/** Precomputed sRGB-to-linear LUT to keep luminance averaging accurate across dark/light mixes. */
internal val srgbToLin = DoubleArray(256) { v -> (v / 255.0).pow(2.2) }

internal fun linearAvgToRgb(sumLinR: Double, sumLinG: Double, sumLinB: Double, count: Int): Int {
    val inv = 1.0 / max(1, count)
    val r = ((sumLinR * inv).coerceIn(0.0, 1.0).pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
    val g = ((sumLinG * inv).coerceIn(0.0, 1.0).pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
    val b = ((sumLinB * inv).coerceIn(0.0, 1.0).pow(1.0 / 2.2) * 255.0).roundToInt().coerceIn(0, 255)
    return packRgb(r, g, b)
}

internal fun percentileFloat(vals: FloatArray, frac: Float): Float {
    if (vals.isEmpty()) return 0f
    val copy = vals.copyOf()
    copy.sort()
    val idx = ((copy.size - 1) * frac).roundToInt().coerceIn(0, copy.size - 1)
    return copy[idx]
}

internal fun percentileDouble(vals: DoubleArray, frac: Double): Double {
    if (vals.isEmpty()) return 0.0
    val copy = vals.copyOf()
    copy.sort()
    val idx = ((copy.size - 1) * frac).roundToInt().coerceIn(0, copy.lastIndex)
    return copy[idx]
}

internal fun pickNearestCode(
    r: Int,
    g: Int,
    b: Int,
    subPal: List<PaletteColor>,
    usedCodes: Set<String>
): String {
    val lab = PaletteRepository.rgbToLab(r, g, b)
    var bestCode = subPal[0].code
    var bestScore = Double.MAX_VALUE
    for (entry in subPal) {
        var d = PaletteRepository.labDist(lab[0], lab[1], lab[2], entry.labL, entry.labA, entry.labB)
        if (entry.code in usedCodes) d -= 2.4
        if (d < bestScore) {
            bestScore = d
            bestCode = entry.code
        }
    }
    return bestCode
}

/** Per-cell pixel accumulator supporting eye-socket lid priority and dark-mask sclera separation. */
internal class CellAccumulator {
    var sumR = 0.0
    var sumG = 0.0
    var sumB = 0.0
    var cnt = 0
    var darkR = 0.0
    var darkG = 0.0
    var darkB = 0.0
    var darkCnt = 0
    private val rawPixels = ArrayList<Int>(24)

    fun add(argb: Int) {
        rawPixels.add(argb)
        val r = argbRed(argb)
        val g = argbGreen(argb)
        val b = argbBlue(argb)
        val lr = srgbToLin[r]
        val lg = srgbToLin[g]
        val lb = srgbToLin[b]
        sumR += lr
        sumG += lg
        sumB += lb
        cnt++
        val lum = 0.299 * r + 0.587 * g + 0.114 * b
        if (lum < 68.0) {
            darkR += lr
            darkG += lg
            darkB += lb
            darkCnt++
        }
    }

    fun resolveRawAvgRgb(): Int = linearAvgToRgb(sumR, sumG, sumB, cnt)

    fun resolveRgb(
        nearSocket: Boolean = false,
        inCoreClose: Boolean = false,
        isDarkMaskMode: Boolean = false,
        pxPerCell: Double = 6.0
    ): Int {
        val avgRgb = resolveRawAvgRgb()
        if (isDarkMaskMode && nearSocket && rawPixels.isNotEmpty()) {
            var bR = 0.0
            var bG = 0.0
            var bB = 0.0
            var bCnt = 0
            var jR = 0.0
            var jG = 0.0
            var jB = 0.0
            var jCnt = 0
            for (p in rawPixels) {
                val r = argbRed(p)
                val g = argbGreen(p)
                val b = argbBlue(p)
                val l = 0.299 * r + 0.587 * g + 0.114 * b
                if (l >= 46.0) {
                    bR += srgbToLin[r]
                    bG += srgbToLin[g]
                    bB += srgbToLin[b]
                    bCnt++
                } else if (l <= 24.0) {
                    jR += srgbToLin[r]
                    jG += srgbToLin[g]
                    jB += srgbToLin[b]
                    jCnt++
                }
            }
            if (bCnt >= max(2, (rawPixels.size * 0.34).toInt()) && jCnt < rawPixels.size * 0.58) {
                return linearAvgToRgb(bR, bG, bB, bCnt)
            } else if (jCnt >= rawPixels.size * 0.58) {
                return linearAvgToRgb(jR, jG, jB, jCnt)
            }
            return avgRgb
        }

        if (darkCnt > 0 && (pxPerCell >= 4.2 || inCoreClose)) {
            val avgLum = 0.299 * argbRed(avgRgb) + 0.587 * argbGreen(avgRgb) + 0.114 * argbBlue(avgRgb)
            val darkFrac = darkCnt.toDouble() / max(1, cnt)
            val darkRgb = linearAvgToRgb(darkR, darkG, darkB, darkCnt)
            val darkLum = 0.299 * argbRed(darkRgb) + 0.587 * argbGreen(darkRgb) + 0.114 * argbBlue(darkRgb)
            if (darkFrac >= 0.26 && (avgLum - darkLum) >= 44.0 && (darkFrac >= 0.38 || inCoreClose)) {
                return darkRgb
            }
        }

        // Crisp silhouette mode-selection outside eye sockets: avoid averaging opposite sides of an edge into murky mud.
        if (!nearSocket && rawPixels.size >= 4) {
            var minL = 255.0
            var maxL = 0.0
            for (p in rawPixels) {
                val l = 0.299 * argbRed(p) + 0.587 * argbGreen(p) + 0.114 * argbBlue(p)
                if (l < minL) minL = l
                if (l > maxL) maxL = l
            }
            if (maxL - minL >= 62.0) {
                val midL = (minL + maxL) * 0.5
                var hiR = 0.0; var hiG = 0.0; var hiB = 0.0; var hiCnt = 0
                var loR = 0.0; var loG = 0.0; var loB = 0.0; var loCnt = 0
                for (p in rawPixels) {
                    val r = argbRed(p); val g = argbGreen(p); val b = argbBlue(p)
                    val l = 0.299 * r + 0.587 * g + 0.114 * b
                    if (l >= midL) {
                        hiR += srgbToLin[r]; hiG += srgbToLin[g]; hiB += srgbToLin[b]; hiCnt++
                    } else {
                        loR += srgbToLin[r]; loG += srgbToLin[g]; loB += srgbToLin[b]; loCnt++
                    }
                }
                val majReq = (rawPixels.size * 0.58).toInt()
                if (hiCnt >= majReq) {
                    return linearAvgToRgb(hiR, hiG, hiB, hiCnt)
                } else if (loCnt >= majReq) {
                    return linearAvgToRgb(loR, loG, loB, loCnt)
                }
            }
        }
        return avgRgb
    }
}
