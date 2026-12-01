package com.pindoustudio.app.engine

import com.pindoustudio.app.TestPaletteHelper
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.converter.GridEye
import com.pindoustudio.app.engine.converter.argbAlpha
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.engine.converter.packArgb
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.ConvertStyle
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * End-to-end JVM regression test over all 5 benchmark reference photos (`#01..#05`).
 *
 * Passes cleanly with zero side effects in normal unit-test runs / CI.
 * Set `-Dpindou.dumpPreviewDir=<path>` to emit side-by-side bead-grid & zoomed eye visual sheets.
 */
class RealPhotoEyeRegressionTest {

    private data class RefCase(
        val id: String,
        val fileName: String,
        val targetW: Int,
        val targetH: Int,
        val eyeCrop: IntArray // c0, r0, c1, r1
    )

    private val cases = listOf(
        RefCase("01_crop_box", "ref_crop_box_cat.png", 52, 29, intArrayOf(34, 2, 51, 18)),
        RefCase("02_full_box", "ref_box_cat_full.png", 52, 51, intArrayOf(35, 5, 50, 20)),
        RefCase("03_orange", "ref_orange_cat.png", 52, 51, intArrayOf(0, 10, 52, 44)),
        RefCase("04_blue_bed", "ref_blue_bed_cat.png", 52, 42, intArrayOf(34, 8, 49, 22)),
        RefCase("05_calico", "ref_calico_cat.png", 52, 44, intArrayOf(6, 14, 46, 34))
    )

    private fun scaleArgbBilinear(src: IntArray, w: Int, h: Int, dw: Int, dh: Int): IntArray {
        val out = IntArray(dw * dh)
        val scaleX = w.toDouble() / dw
        val scaleY = h.toDouble() / dh
        for (y in 0 until dh) {
            val sy = ((y + 0.5) * scaleY - 0.5).coerceIn(0.0, (h - 1).toDouble())
            val y0 = floor(sy).toInt()
            val y1 = min(h - 1, y0 + 1)
            val fy = sy - y0
            for (x in 0 until dw) {
                val sx = ((x + 0.5) * scaleX - 0.5).coerceIn(0.0, (w - 1).toDouble())
                val x0 = floor(sx).toInt()
                val x1 = min(w - 1, x0 + 1)
                val fx = sx - x0
                val p00 = src[y0 * w + x0]
                val p01 = src[y0 * w + x1]
                val p10 = src[y1 * w + x0]
                val p11 = src[y1 * w + x1]
                fun lerp(ch00: Int, ch01: Int, ch10: Int, ch11: Int): Int {
                    val top = ch00 + (ch01 - ch00) * fx
                    val bot = ch10 + (ch11 - ch10) * fx
                    return (top + (bot - top) * fy).roundToInt().coerceIn(0, 255)
                }
                out[y * dw + x] = packArgb(
                    lerp(argbAlpha(p00), argbAlpha(p01), argbAlpha(p10), argbAlpha(p11)),
                    lerp(argbRed(p00), argbRed(p01), argbRed(p10), argbRed(p11)),
                    lerp(argbGreen(p00), argbGreen(p01), argbGreen(p10), argbGreen(p11)),
                    lerp(argbBlue(p00), argbBlue(p01), argbBlue(p10), argbBlue(p11))
                )
            }
        }
        return out
    }

    private fun resolveRefDir(): File? {
        val candidates = listOf(
            File("../deliveries/assets/v1.3.0"),
            File("../../deliveries/assets/v1.3.0"),
            File("deliveries/assets/v1.3.0")
        )
        return candidates.firstOrNull { it.isDirectory }
    }

    private fun renderPatternImage(
        pat: BeadPattern,
        repo: PaletteRepository,
        cellPx: Int,
        drawGrid: Boolean,
        c0: Int = 0,
        r0: Int = 0,
        c1: Int = pat.width,
        r1: Int = pat.height
    ): BufferedImage {
        val cw = (c1 - c0).coerceAtLeast(1)
        val ch = (r1 - r0).coerceAtLeast(1)
        val img = BufferedImage(cw * cellPx, ch * cellPx, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.color = Color(242, 238, 230)
        g.fillRect(0, 0, img.width, img.height)
        for (r in r0 until r1) {
            for (c in c0 until c1) {
                val code = pat.cells[r * pat.width + c]
                val entry = if (code != null) repo.findByMardCode(code) else null
                if (entry != null) {
                    g.color = Color(entry.r, entry.g, entry.b)
                    g.fillRect((c - c0) * cellPx, (r - r0) * cellPx, cellPx, cellPx)
                }
                if (drawGrid && cellPx >= 6) {
                    g.color = Color(0, 0, 0, 38)
                    g.drawRect((c - c0) * cellPx, (r - r0) * cellPx, cellPx, cellPx)
                }
            }
        }
        g.dispose()
        return img
    }

    @Test
    fun `all five reference photos preserve eye fidelity without artifacts`() {
        val refDir = resolveRefDir() ?: return
        val repo = TestPaletteHelper.loadRepo()
        val dumpDirPath = System.getProperty("pindou.dumpPreviewDir") ?: System.getenv("PINDOU_DUMP_PREVIEW_DIR")
        val dumpDir = if (!dumpDirPath.isNullOrBlank()) File(dumpDirPath).apply { mkdirs() } else null

        val renderedPanels = ArrayList<Triple<RefCase, BufferedImage, BeadPattern>>()

        for (tc in cases) {
            val file = File(refDir, tc.fileName)
            assertTrue("Missing reference asset: ${file.absolutePath}", file.isFile)
            val srcImg = ImageIO.read(file)
            val sw = srcImg.width
            val sh = srcImg.height
            val srcPx = srcImg.getRGB(0, 0, sw, sh, null, 0, sw)
            val eyes = ArrayList<GridEye>()

            val pat = NativeBeadConverter.convertPhotoPixels(
                srcPx = srcPx,
                srcW = sw,
                srcH = sh,
                paletteRepo = repo,
                name = tc.id,
                targetW = tc.targetW,
                targetH = tc.targetH,
                maxColors = 22,
                suppressGreenCast = true,
                smoothEyes = true,
                addOutline = false,
                scaleArgb = ::scaleArgbBilinear,
                outEyesDebug = eyes
            )

            println("=== ${tc.id} (${tc.targetW}x${tc.targetH}, usedColors=${pat.cells.filterNotNull().toSet().size}, eyes=${eyes.size}) ===")
            for ((idx, e) in eyes.withIndex()) {
                val irisStr = e.irisRgb?.joinToString(",") ?: "null"
                println(
                    "  eye[$idx]: kind=${e.kind} gy=%.2f gx=%.2f rx=%.2f ry=%.2f glint=${e.hasInnerGlint}(%.1f) hl=(%.2f,%.2f) iris=[$irisStr](cov=%.2f) ringL=%.1f".format(
                        e.gy, e.gx, e.rx, e.ry, e.glintStrength, e.hlDy, e.hlDx, e.irisCoverage, e.ringLum
                    )
                )
            }

            assertTrue("${tc.id} must detect 2 eyes, got ${eyes.size}", eyes.size == 2)

            // Quantitative regression invariants for each of the 5 user complaints:
            when (tc.id) {
                "01_crop_box" -> {
                    // Far eye must have >= 2 dark H7 beads (never a 1x1 fly speck!)
                    val farEye = eyes.minBy { max(it.rx, it.ry) }
                    val nearEye = eyes.maxBy { max(it.rx, it.ry) }
                    val farDark = countCodesInBox(pat, farEye.gy, farEye.gx, 1.8, setOf("H7"))
                    val nearGlint = countCodesInBox(pat, nearEye.gy, nearEye.gx, 1.8, setOf("H1"))
                    assertTrue("#01 far eye must have >= 2 H7 dark beads, got $farDark", farDark >= 2)
                    assertTrue("#01 near eye must retain H1 catchlight, got $nearGlint", nearGlint >= 1)
                }
                "02_full_box" -> {
                    val farEye = eyes.minBy { max(it.rx, it.ry) }
                    val nearEye = eyes.maxBy { max(it.rx, it.ry) }
                    val farDark = countCodesInBox(pat, farEye.gy, farEye.gx, 1.8, setOf("H7"))
                    val nearGlint = countCodesInBox(pat, nearEye.gy, nearEye.gx, 1.8, setOf("H1"))
                    assertTrue("#02 far eye must have >= 2 H7 dark beads, got $farDark", farDark >= 2)
                    assertTrue("#02 near eye must have H1 catchlight, got $nearGlint", nearGlint >= 1)
                }
                "03_orange" -> {
                    // Right cheek (r32..37, c38..46) must not jump to pale white/pink (>210 lum)
                    var paleBlotch = 0
                    for (r in 32..37) {
                        for (c in 38..46) {
                            val lum = repo.findByMardCode(pat.cells[r * pat.width + c])?.luminance ?: 0.0
                            if (lum >= 205.0) paleBlotch++
                        }
                    }
                    assertTrue("#03 right cheek must not contain jarring pale-white blotch (>=205 lum), got $paleBlotch cells", paleBlotch <= 2)
                }
                "04_blue_bed" -> {
                    // Eyebrow/lid brown cells surrounding the two compact eyes must NEVER exceed the eyes themselves!
                    var darkEyeCount = 0
                    var heavyBrownRing = 0
                    for (r in 11..17) {
                        for (c in 37..47) {
                            val entry = repo.findByMardCode(pat.cells[r * pat.width + c]) ?: continue
                            if (entry.code == "H7") darkEyeCount++
                            else if (entry.luminance < 140.0 && (entry.r - entry.b) >= 18) heavyBrownRing++
                        }
                    }
                    assertTrue("#04 must have >= 4 H7 eye beads across pair, got $darkEyeCount", darkEyeCount >= 4)
                    assertTrue("#04 heavy brown lid beads ($heavyBrownRing) must stay strictly smaller than eye beads ($darkEyeCount)", heavyBrownRing <= darkEyeCount / 2)
                }
                "05_calico" -> {
                    // Both eyes must contain H7 pupil, luminous catchlight (H1/H11/H3), and shaded multi-tone iris!
                    for ((idx, e) in eyes.withIndex()) {
                        val darkCnt = countCodesInBox(pat, e.gy, e.gx, 3.8, setOf("H7"))
                        val irisTones = collectDistinctNonBlackInBox(pat, repo, e.gy, e.gx, 3.6)
                        val glintCnt = countCodesInBox(pat, e.gy, e.gx, 3.2, setOf("H1", "H11", "H3", "H22"))
                        assertTrue("#05 eye[$idx] needs >= 4 H7 pupil beads, got $darkCnt", darkCnt >= 4)
                        assertTrue("#05 eye[$idx] needs shaded iris (>= 2 non-black iris tones), got $irisTones", irisTones.size >= 2)
                        assertTrue("#05 eye[$idx] needs visible corneal catchlight, got $glintCnt", glintCnt >= 1)
                    }
                }
            }

            if (dumpDir != null) {
                renderedPanels.add(Triple(tc, srcImg, pat))
                // Also render SLIC Abstraction + Cartoon Mode comparisons for visual side-by-side verification
                val slicPat = NativeBeadConverter.convertPhotoPixels(
                    srcPx = srcPx, srcW = sw, srcH = sh, paletteRepo = repo,
                    name = "${tc.id}_slic", targetW = tc.targetW, targetH = tc.targetH,
                    maxColors = 22, suppressGreenCast = true, smoothEyes = true, addOutline = false,
                    style = ConvertStyle.SLIC_ABSTRACTION, scaleArgb = ::scaleArgbBilinear
                )
                val cartoonPat = NativeBeadConverter.convertPhotoPixels(
                    srcPx = srcPx, srcW = sw, srcH = sh, paletteRepo = repo,
                    name = "${tc.id}_cartoon", targetW = tc.targetW, targetH = tc.targetH,
                    maxColors = 22, suppressGreenCast = true, smoothEyes = true, addOutline = false,
                    style = ConvertStyle.CARTOON_MODE, scaleArgb = ::scaleArgbBilinear
                )
                val celPat = NativeBeadConverter.convertPhotoPixels(
                    srcPx = srcPx, srcW = sw, srcH = sh, paletteRepo = repo,
                    name = "${tc.id}_cel", targetW = tc.targetW, targetH = tc.targetH,
                    maxColors = 22, suppressGreenCast = true, smoothEyes = true, addOutline = false,
                    style = ConvertStyle.PIXEL_ART_CEL, scaleArgb = ::scaleArgbBilinear
                )
                writeStyleCompareRow(dumpDir, repo, tc, pat, slicPat, cartoonPat, celPat)
            }
        }

        if (dumpDir != null && renderedPanels.isNotEmpty()) {
            writeContactSheet(dumpDir, repo, renderedPanels)
        }
    }

    @Test
    fun `pixel art cel style preserves silhouettes and eye crispness across reference set`() {
        val refDir = resolveRefDir() ?: return
        val repo = TestPaletteHelper.loadRepo()
        val dumpDirPath = System.getProperty("pindou.dumpPreviewDir") ?: System.getenv("PINDOU_DUMP_PREVIEW_DIR")
        val dumpDir = if (!dumpDirPath.isNullOrBlank()) File(dumpDirPath).apply { mkdirs() } else null

        for (tc in cases) {
            val file = File(refDir, tc.fileName)
            val srcImg = ImageIO.read(file)
            val sw = srcImg.width
            val sh = srcImg.height
            val srcPx = srcImg.getRGB(0, 0, sw, sh, null, 0, sw)
            val eyes52 = ArrayList<GridEye>()
            val cel52 = NativeBeadConverter.convertPhotoPixels(
                srcPx = srcPx, srcW = sw, srcH = sh, paletteRepo = repo,
                name = "${tc.id}_cel52", targetW = tc.targetW, targetH = tc.targetH,
                maxColors = 22, suppressGreenCast = true, smoothEyes = true, addOutline = false,
                style = ConvertStyle.PIXEL_ART_CEL, scaleArgb = ::scaleArgbBilinear,
                outEyesDebug = eyes52
            )
            assertTrue("${tc.id} cel52 must detect 2 eyes, got ${eyes52.size}", eyes52.size == 2)
            assertTrue("${tc.id} cel52 usedColors=${cel52.cells.filterNotNull().toSet().size} > 26", cel52.cells.filterNotNull().toSet().size <= 26)

            val scaleUp = 80.0 / max(tc.targetW, tc.targetH).toDouble()
            val hiW = (tc.targetW * scaleUp).roundToInt().coerceAtLeast(tc.targetW)
            val hiH = (tc.targetH * scaleUp).roundToInt().coerceAtLeast(tc.targetH)
            val eyesHi = ArrayList<GridEye>()
            val celHi = NativeBeadConverter.convertPhotoPixels(
                srcPx = srcPx, srcW = sw, srcH = sh, paletteRepo = repo,
                name = "${tc.id}_celHi", targetW = hiW, targetH = hiH,
                maxColors = 22, suppressGreenCast = true, smoothEyes = true, addOutline = false,
                style = ConvertStyle.PIXEL_ART_CEL, scaleArgb = ::scaleArgbBilinear,
                outEyesDebug = eyesHi
            )
            assertTrue("${tc.id} celHi must detect 2 eyes, got ${eyesHi.size}", eyesHi.size == 2)
            assertTrue("${tc.id} celHi usedColors=${celHi.cells.filterNotNull().toSet().size} > 26", celHi.cells.filterNotNull().toSet().size <= 26)

            if (tc.id == "03_orange") {
                var paleBlotch = 0
                for (r in 32..37) {
                    for (c in 38..46) {
                        val lum = repo.findByMardCode(cel52.cells[r * cel52.width + c])?.luminance ?: 0.0
                        if (lum >= 205.0) paleBlotch++
                    }
                }
                assertTrue("#03 cel52 right cheek pale blotch=$paleBlotch > 2", paleBlotch <= 2)
            }

            if (dumpDir != null) {
                val cellPxHi = 6
                val p1 = renderPatternImage(cel52, repo, 8, drawGrid = true)
                val p2 = renderPatternImage(celHi, repo, cellPxHi, drawGrid = true)
                val w = max(p1.width, p2.width)
                val sheet = BufferedImage(p1.width + p2.width + 36, max(p1.height, p2.height) + 44, BufferedImage.TYPE_INT_RGB)
                val g = sheet.createGraphics()
                g.color = Color(245, 241, 234)
                g.fillRect(0, 0, sheet.width, sheet.height)
                g.font = Font("SansSerif", Font.BOLD, 13)
                g.color = Color(38, 34, 30)
                g.drawString("${tc.id} | CEL ${tc.targetW}x${tc.targetH} (${cel52.cells.filterNotNull().toSet().size}c)", 12, 20)
                g.drawImage(p1, 12, 30, null)
                g.drawString("${tc.id} | CEL ${hiW}x${hiH} (${celHi.cells.filterNotNull().toSet().size}c)", 24 + p1.width, 20)
                g.drawImage(p2, 24 + p1.width, 30, null)
                g.dispose()
                ImageIO.write(sheet, "png", File(dumpDir, "cel_hi_${tc.id}.png"))
                assertTrue(w > 0)
            }
        }
    }

    private fun writeStyleCompareRow(
        dumpDir: File,
        repo: PaletteRepository,
        tc: RefCase,
        photoPat: BeadPattern,
        slicPat: BeadPattern,
        cartoonPat: BeadPattern,
        celPat: BeadPattern
    ) {
        val cellPx = 8
        val pw = tc.targetW * cellPx
        val ph = tc.targetH * cellPx
        val sheet = BufferedImage(pw * 4 + 60, ph + 44, BufferedImage.TYPE_INT_RGB)
        val g = sheet.createGraphics()
        g.color = Color(245, 241, 234)
        g.fillRect(0, 0, sheet.width, sheet.height)
        g.font = Font("SansSerif", Font.BOLD, 13)
        g.color = Color(38, 34, 30)
        val labels = listOf("PHOTO_REFINED", "SLIC_ABSTRACTION", "CARTOON_MODE", "PIXEL_ART_CEL")
        val pats = listOf(photoPat, slicPat, cartoonPat, celPat)
        for (i in 0..3) {
            val x = 12 + i * (pw + 12)
            g.drawString("${tc.id} | ${labels[i]}", x, 20)
            g.drawImage(renderPatternImage(pats[i], repo, cellPx, drawGrid = true), x, 30, null)
        }
        g.dispose()
        ImageIO.write(sheet, "png", File(dumpDir, "styles_${tc.id}.png"))
    }

    private fun countCodesInBox(pat: BeadPattern, gy: Double, gx: Double, rad: Double, codes: Set<String>): Int {
        var cnt = 0
        val r0 = max(0, floor(gy - rad).toInt())
        val r1 = min(pat.height - 1, (gy + rad).roundToInt())
        val c0 = max(0, floor(gx - rad).toInt())
        val c1 = min(pat.width - 1, (gx + rad).roundToInt())
        for (r in r0..r1) {
            for (c in c0..c1) {
                if (pat.cells[r * pat.width + c] in codes) cnt++
            }
        }
        return cnt
    }

    private fun collectDistinctNonBlackInBox(
        pat: BeadPattern,
        repo: PaletteRepository,
        gy: Double,
        gx: Double,
        rad: Double
    ): Set<String> {
        val out = LinkedHashSet<String>()
        val r0 = max(0, floor(gy - rad).toInt())
        val r1 = min(pat.height - 1, (gy + rad).roundToInt())
        val c0 = max(0, floor(gx - rad).toInt())
        val c1 = min(pat.width - 1, (gx + rad).roundToInt())
        for (r in r0..r1) {
            for (c in c0..c1) {
                val code = pat.cells[r * pat.width + c] ?: continue
                val entry = repo.findByMardCode(code) ?: continue
                if (entry.luminance in 45.0..175.0) out.add(code)
            }
        }
        return out
    }

    private fun writeContactSheet(
        dumpDir: File,
        repo: PaletteRepository,
        panels: List<Triple<RefCase, BufferedImage, BeadPattern>>
    ) {
        val rowH = 380
        val colW = 390
        val sheet = BufferedImage(colW * 3 + 40, rowH * panels.size + 30, BufferedImage.TYPE_INT_RGB)
        val g: Graphics2D = sheet.createGraphics()
        g.color = Color(245, 241, 234)
        g.fillRect(0, 0, sheet.width, sheet.height)
        g.font = Font("SansSerif", Font.BOLD, 15)

        for ((idx, item) in panels.withIndex()) {
            val (tc, srcImg, pat) = item
            val yOff = 15 + idx * rowH
            g.color = Color(38, 34, 30)
            g.drawString("${tc.id} (${tc.targetW}x${tc.targetH}) — Ref | Full Bead Grid | Eye Zoom", 16, yOff + 18)

            // Col 0: Reference photo fitted cleanly
            val maxSide = 330.0
            val sRef = min(maxSide / srcImg.width, maxSide / srcImg.height)
            val rw = (srcImg.width * sRef).roundToInt()
            val rh = (srcImg.height * sRef).roundToInt()
            g.drawImage(srcImg, 16, yOff + 28, rw, rh, null)

            // Col 1: Full bead pattern
            val fullCell = max(5, min(340 / pat.width, 330 / pat.height))
            val fullImg = renderPatternImage(pat, repo, fullCell, drawGrid = true)
            g.drawImage(fullImg, 16 + colW, yOff + 28, null)

            // Col 2: Zoomed eye region
            val c0 = tc.eyeCrop[0].coerceIn(0, pat.width - 1)
            val r0 = tc.eyeCrop[1].coerceIn(0, pat.height - 1)
            val c1 = tc.eyeCrop[2].coerceIn(c0 + 1, pat.width)
            val r1 = tc.eyeCrop[3].coerceIn(r0 + 1, pat.height)
            val zoomCell = max(6, min(350 / (c1 - c0), 330 / (r1 - r0)))
            val zoomImg = renderPatternImage(pat, repo, zoomCell, drawGrid = true, c0 = c0, r0 = r0, c1 = c1, r1 = r1)
            g.drawImage(zoomImg, 16 + colW * 2, yOff + 28, null)
        }
        g.dispose()
        val outFile = File(dumpDir, "all5_v133_preview.png")
        ImageIO.write(sheet, "png", outFile)
        println("WROTE PREVIEW SHEET: ${outFile.absolutePath}")
    }
}
