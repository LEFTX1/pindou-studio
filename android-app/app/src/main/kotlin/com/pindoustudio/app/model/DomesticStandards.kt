package com.pindoustudio.app.model

import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.round

enum class BeadBrand(val key: String, val label: String) {
    MARD("MARD", "MARD"),
    COCO("COCO", "COCO"),
    MANMAN("漫漫", "漫漫"),
    PANPAN("盼盼", "盼盼"),
    MIXIAOWO("咪小窝", "咪小窝")
}

enum class BeadDiameter(val mm: Float, val boardSize: Int, val label: String, val shortLabel: String) {
    MM_26(2.6f, 52, "2.6mm 融合豆", "2.6mm"),
    MM_50(5.0f, 29, "5.0mm 大豆", "5mm")
}

enum class ViewMode(val label: String) {
    GRID("色号图"),
    BAKED("成品预览")
}

enum class DrawTool(val label: String) {
    BRUSH("画笔"),
    ERASER("橡皮"),
    EYEDROPPER("吸管"),
    FILL("填充")
}

enum class ConvertMode(val label: String, val desc: String) {
    PHOTO_FUSION("原图精修（保留完整背景）", "保留裁剪框内全部画面 · 演播室调色 + 灵动大眼优化"),
    CUTOUT_OUTLINE("异形抠图描边（自动去底）", "去除外围背景 + 1格 H5 描边 · 适合做挂件/贴纸")
}

enum class ConvertStyle(val label: String, val desc: String) {
    PIXEL_ART_CEL("像素画风精绘", "OKLab 区域平坦化 + 洁净色块 + 特征边缘保护 · 最接近手绘像素画"),
    PHOTO_REFINED("写真双边精修", "OKLab边缘感知平滑 + 双阶CIEDE2000 + 保色相柔和光影"),
    SLIC_ABSTRACTION("超像素贴边抽象", "Gerstner耦合SLIC超像素 · 边缘零混色泥晕 · 块面干净"),
    CARTOON_MODE("动漫锐利众数", "Lab梯度加权众数 + 1px暗线连续性保护 · 描边眼神锐利")
}

enum class MainTab(val label: String) {
    CANVAS("工作台"),
    BOM("用豆清单"),
    CONVERT("图片转图"),
    ARCHIVE("作品馆")
}

enum class PhotoSlot(val label: String, val optionalHint: String) {
    REFERENCE("参考图", "可选"),
    CHART("拼豆图纸", "可选"),
    PEGGED("拼好的图", "可选"),
    IRONED("烫好的图", "可选")
}

data class BoardPreset(
    val id: String,
    val label: String,
    val width: Int,
    val height: Int
)

val DOMESTIC_BOARD_PRESETS = listOf(
    BoardPreset("mini_29", "29×29 迷你板", 29, 29),
    BoardPreset("cutout_40", "40×40 异形小图", 40, 40),
    BoardPreset("medium_48", "48×48 精致中图", 48, 48),
    BoardPreset("standard_52", "52×52 标准大板", 52, 52),
    BoardPreset("fine_72", "72×72 高精大图", 72, 72),
    BoardPreset("double_96", "96×96 双板超精", 96, 96)
)

data class PaletteColor(
    val id: Int,
    val code: String,
    val hex: String,
    val r: Int,
    val g: Int,
    val b: Int,
    val argb: Int,
    val series: String,
    val nameZh: String,
    val brands: Map<String, String>,
    val labL: Double,
    val labA: Double,
    val labB: Double
) {
    val okL: Double
    val okA: Double
    val okB: Double
    val okChroma: Double
    val wcagLuminance: Double
    val prefersDarkText: Boolean

    init {
        fun srgbToLin(c: Int): Double {
            val v = c / 255.0
            return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        val lr = srgbToLin(r)
        val lg = srgbToLin(g)
        val lb = srgbToLin(b)
        // WCAG 2.1 exact linearized relative luminance for crisp typography contrast
        wcagLuminance = 0.2126 * lr + 0.7152 * lg + 0.0722 * lb
        val blackContrast = (wcagLuminance + 0.05) / 0.05
        val whiteContrast = 1.05 / (wcagLuminance + 0.05)
        prefersDarkText = blackContrast >= whiteContrast

        // Exact Björn Ottosson OKLab coordinates
        val l = cbrt(0.4122214708 * lr + 0.5363325363 * lg + 0.0514459929 * lb)
        val m = cbrt(0.2119034982 * lr + 0.6806995451 * lg + 0.1073969566 * lb)
        val s = cbrt(0.0883024619 * lr + 0.2817188376 * lg + 0.6299787005 * lb)
        okL = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
        okA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
        okB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
        okChroma = hypot(okA, okB)
    }

    fun codeFor(brand: BeadBrand): String = brands[brand.key] ?: code

    val luminance: Double
        get() = 0.299 * r + 0.587 * g + 0.114 * b
}

data class PhysicalSpec(
    val width: Int,
    val height: Int,
    val beadMm: Float,
    val boardSize: Int,
    val widthCm: Double,
    val heightCm: Double,
    val boardsX: Int,
    val boardsY: Int,
    val totalBoards: Int
)

data class BomItem(
    val mardCode: String,
    val displayCode: String,
    val color: PaletteColor,
    val count: Int,
    val spareCount: Int
)

data class BomSummary(
    val brand: BeadBrand,
    val totalBeads: Int,
    val totalSpareBeads: Int,
    val colorCount: Int,
    val items: List<BomItem>,
    val physical: PhysicalSpec
)

data class BeadPattern(
    val name: String,
    val width: Int,
    val height: Int,
    val cells: List<String?> // size = width * height, row-major
) {
    fun get(r: Int, c: Int): String? {
        if (r !in 0 until height || c !in 0 until width) return null
        return cells[r * width + c]
    }

    fun withUpdatedCells(updated: List<String?>): BeadPattern = copy(cells = updated)
}

data class SampleEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val file: String
)

fun calcPhysicalSpec(width: Int, height: Int, diameter: BeadDiameter): PhysicalSpec {
    val w = width.coerceAtLeast(1)
    val h = height.coerceAtLeast(1)
    val board = diameter.boardSize
    val wCm = round((w * diameter.mm / 10.0) * 10.0) / 10.0
    val hCm = round((h * diameter.mm / 10.0) * 10.0) / 10.0
    val bx = ceil(w.toDouble() / board).toInt().coerceAtLeast(1)
    val by = ceil(h.toDouble() / board).toInt().coerceAtLeast(1)
    return PhysicalSpec(
        width = w,
        height = h,
        beadMm = diameter.mm,
        boardSize = board,
        widthCm = wCm,
        heightCm = hCm,
        boardsX = bx,
        boardsY = by,
        totalBoards = bx * by
    )
}
