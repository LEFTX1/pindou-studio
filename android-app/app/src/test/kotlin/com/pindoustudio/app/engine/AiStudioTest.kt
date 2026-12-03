package com.pindoustudio.app.engine

import com.pindoustudio.app.TestPaletteHelper
import com.pindoustudio.app.engine.ai.AiBgStrategy
import com.pindoustudio.app.engine.ai.AiContourMode
import com.pindoustudio.app.engine.ai.AiEyeStylePreset
import com.pindoustudio.app.engine.ai.AiPixelStylePreset
import com.pindoustudio.app.engine.ai.AiPromptBuilder
import com.pindoustudio.app.engine.ai.AiRedrawCustomization
import com.pindoustudio.app.engine.ai.Stage2FreedomOptions
import com.pindoustudio.app.engine.recognizer.PixelArtGridAligner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import kotlin.math.roundToInt

class AiStudioTest {

    @Test
    fun `prompt builder respects style, chibi level, contours, backdrop and custom override`() {
        val chibi = AiRedrawCustomization(
            targetW = 80,
            targetH = 60,
            maxColors = 24,
            stylePreset = AiPixelStylePreset.CHIBI_CUTE,
            chibiLevel = 0.85f,
            eyePreset = AiEyeStylePreset.SPARKLING_ANIME,
            contourMode = AiContourMode.BLACK_1PX,
            bgStrategy = AiBgStrategy.PURE_WHITE,
            preserveNotes = "保留干嘛字样"
        )
        val p1 = AiPromptBuilder.buildPrompt(chibi)
        assertTrue(p1.contains("80x60"))
        assertTrue(p1.contains("24 solid shades max"))
        assertTrue(p1.contains("2-head Chibi"))
        assertTrue(p1.contains("#FFFFFF"))
        assertTrue(p1.contains("#1E1E1E"))
        assertTrue(p1.contains("保留干嘛字样"))
        assertTrue(p1.contains("SAME upper-left corner of BOTH eyes"))
        assertTrue(p1.contains("NO film haze"))
        assertTrue(!p1.contains("1:1"))

        val faithful = AiRedrawCustomization(
            targetW = 54,
            targetH = 72,
            maxColors = 18,
            stylePreset = AiPixelStylePreset.FAITHFUL_PIXEL,
            chibiLevel = 0.0f,
            eyePreset = AiEyeStylePreset.NATURAL_OPTICAL,
            contourMode = AiContourMode.NONE,
            bgStrategy = AiBgStrategy.PASTEL_BACKDROP
        )
        val p2 = AiPromptBuilder.buildPrompt(faithful)
        assertTrue(p2.contains("54x72"))
        assertTrue(p2.contains("NEVER crop or force a square canvas"))
        assertTrue(p2.contains("Lineless"))
        assertTrue(p2.contains("#F5EFE6"))
        assertTrue(!p2.contains("1:1"))

        val sdxlPrompt = AiPromptBuilder.buildSdxlPrompt(faithful, subjectHint = "calico cat portrait")
        assertTrue(sdxlPrompt.startsWith("pixel art,"))
        assertTrue(!sdxlPrompt.contains("pupil"))
        assertTrue(sdxlPrompt.split(' ').size <= 64)
        assertTrue(AiPromptBuilder.SDXL_NEGATIVE_PROMPT.contains("asymmetric deformed eyes"))
        assertTrue(AiPromptBuilder.SDXL_NEGATIVE_PROMPT.contains("boxy square jaw"))
        assertTrue(AiPromptBuilder.SDXL_NEGATIVE_PROMPT.contains("washed out gray blacks"))
        assertTrue(AiPromptBuilder.SDXL_NEGATIVE_PROMPT.contains("chalky pale bleached skin"))
        assertTrue(p1.contains("Organic Curve Rule"))
        assertTrue(p1.contains("Healthy Lifelike Skin Warmth"))
        assertTrue(!p1.contains("sharp 90-degree edges"))

        val defaultCust = AiRedrawCustomization()
        assertEquals(AiPixelStylePreset.FAITHFUL_PIXEL, defaultCust.stylePreset)
        assertEquals(AiEyeStylePreset.NATURAL_OPTICAL, defaultCust.eyePreset)
        assertEquals(0.0f, defaultCust.chibiLevel, 0.001f)
        val universalEn = AiPromptBuilder.buildPrompt(defaultCust, defaultLang = "en")
        assertTrue(universalEn.contains("Conditional Feature Lock"))
        assertTrue(universalEn.contains("ZERO invented faces or eyes"))
        assertTrue(universalEn.contains("peachy-warm skin undertones"))
        assertTrue(universalEn.contains("NEVER bleach healthy skin into chalky pale white"))
        assertTrue(!universalEn.contains("keep cool fair skin pale"))
        assertTrue(!universalEn.contains("1:1"))
        val universalZh = AiPromptBuilder.buildPrompt(defaultCust, defaultLang = "zh")
        assertTrue(universalZh.contains("原图高保真拼豆像素画转绘"))
        assertTrue(universalZh.contains("红润自然的暖蜜桃肉感"))
        assertTrue(universalZh.contains("竖图保持竖版"))
        assertTrue(universalZh.contains("不添加任何多余五官"))
        listOf("1:1", "强行", "娃娃", "剥离", "圆孔", "白皙").forEach { risky ->
            assertTrue("Unexpected risky token: $risky", !universalZh.contains(risky))
        }

        assertEquals(39 to 52, AiPromptBuilder.computeAspectGrid(768, 1024, 52))
        assertEquals(42 to 56, AiPromptBuilder.computeAspectGrid(768, 1024, 56))
        assertEquals(45 to 60, AiPromptBuilder.computeAspectGrid(768, 1024, 60))
        assertEquals(54 to 72, AiPromptBuilder.computeAspectGrid(768, 1024, 72))
        assertEquals(72 to 41, AiPromptBuilder.computeAspectGrid(1920, 1080, 72))
        val portraitZh = AiPromptBuilder.buildPrompt(defaultCust.copy(targetW = 39, targetH = 52), defaultLang = "zh")
        assertTrue(portraitZh.contains("39×52"))
        assertTrue(portraitZh.contains("原图原始画面长宽比"))

        val overridden = faithful.copy(customPromptOverride = "MY EXACT PROMPT")
        assertEquals("MY EXACT PROMPT", AiPromptBuilder.buildPrompt(overridden))
    }

    @Test
    fun `drawn dark bead grid lines are stripped cleanly without black cell contamination`() {
        val repo = TestPaletteHelper.loadRepo()
        val gw = 32
        val gh = 32
        val cellPx = 16
        val w = gw * cellPx
        val h = gh * cellPx
        val px = IntArray(w * h)
        val alpha = IntArray(w * h) { 255 }
        val skinColor = (0xFF shl 24) or (224 shl 16) or (152 shl 8) or 118
        val gridLineColor = (0xFF shl 24) or (20 shl 16) or (20 shl 8) or 20
        for (y in 0 until h) {
            val onH = (y % cellPx == 0) || (y % cellPx == cellPx - 1)
            for (x in 0 until w) {
                val onV = (x % cellPx == 0) || (x % cellPx == cellPx - 1)
                px[y * w + x] = if (onH || onV) gridLineColor else skinColor
            }
        }
        val res = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = px,
            alpha = alpha,
            hasAlpha = false,
            w = w,
            h = h,
            paletteRepo = repo,
            title = "gridded_chart",
            options = Stage2FreedomOptions(useNativeDetectedGrid = true, maxColors = 8),
            forcePixelArt = true
        )!!
        assertEquals(32, res.pattern.width)
        assertEquals(32, res.pattern.height)
        val darkContam = res.pattern.cells.count { it == "H7" || it == "H6" || it == "H23" }
        assertEquals("Dark grid line bled into cells", 0, darkContam)
    }

    @Test
    fun `stage 2 freedom options support backdrop removal, outline, and custom resampling`() {
        val repo = TestPaletteHelper.loadRepo()
        val gw = 30
        val gh = 24
        val w = 307
        val h = 246
        val pitchX = w.toDouble() / gw
        val pitchY = h.toDouble() / gh
        val pixels = IntArray(w * h)
        val alpha = IntArray(w * h) { 255 }

        val whiteBg = 0xFFFFFFFF.toInt()
        val contour = 0xFF282422.toInt()
        val orange = 0xFFE8843C.toInt()
        val cream = 0xFFF7E5C8.toInt()
        val pink = 0xFFE89098.toInt()
        val eye = 0xFF1A1A1A.toInt()
        for (y in 0 until h) {
            val gy = (y / pitchY).toInt().coerceIn(0, gh - 1)
            for (x in 0 until w) {
                val gx = (x / pitchX).toInt().coerceIn(0, gw - 1)
                val inCat = gx in 6..23 && gy in 5..18
                val isBorder = inCat && (gx == 6 || gx == 23 || gy == 5 || gy == 18)
                val isEar = (gy in 3..4 && ((gx in 7..9) || (gx in 20..22)))
                val isEye = (gx == 11 || gx == 18) && gy == 10
                val isNose = gx in 14..15 && gy == 13
                val isBlush = ((gx == 9 || gx == 20) && gy == 12)
                val isStripe = inCat && gy == 7 && (gx in 10..12 || gx in 17..19)
                pixels[y * w + x] = when {
                    isBorder -> contour
                    isEye -> eye
                    isNose || isBlush -> pink
                    isStripe -> contour
                    isEar -> orange
                    inCat -> if (gy >= 12 && gx in 11..18) cream else orange
                    else -> whiteBg
                }
            }
        }

        val resCutout = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = pixels,
            alpha = alpha,
            hasAlpha = false,
            w = w,
            h = h,
            paletteRepo = repo,
            title = "ai_cutout_test",
            options = Stage2FreedomOptions(
                useNativeDetectedGrid = true,
                maxColors = 16,
                denoiseLevel = 1,
                suppressGreenCast = true,
                removeWhiteBg = true,
                addOutline = true
            ),
            forcePixelArt = true
        )!!
        assertEquals(gw, resCutout.pattern.width)
        assertEquals(gh, resCutout.pattern.height)
        assertNull("Top-left white backdrop corner should be removed", resCutout.pattern.cells[0])
        assertTrue("Expected H5 outline cells around isolated subject", resCutout.pattern.cells.count { it == "H5" } >= 20)

        val resCustom = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = pixels,
            alpha = alpha,
            hasAlpha = false,
            w = w,
            h = h,
            paletteRepo = repo,
            title = "ai_custom_test",
            options = Stage2FreedomOptions(
                useNativeDetectedGrid = false,
                customW = 48,
                customH = 38,
                maxColors = 8,
                denoiseLevel = 2,
                suppressGreenCast = true,
                removeWhiteBg = false,
                addOutline = false
            ),
            forcePixelArt = true
        )!!
        assertEquals(48, resCustom.pattern.width)
        assertEquals(38, resCustom.pattern.height)
        assertTrue(resCustom.pattern.cells.filterNotNull().toSet().size <= 8)
    }

    @Test
    fun `detailed 48x48 sprite preserves native grid, thin accents, and high color cap`() {
        val repo = TestPaletteHelper.loadRepo()
        val img48 = BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB)
        val white = 0xFFFFFFFF.toInt()
        val blue = 0xFF488AE0.toInt()
        val dark = 0xFF18181C.toInt()
        val eye = 0xFF1C1C20.toInt()
        val gold = 0xFFE8BC34.toInt()
        val ruby = 0xFFE0303A.toInt()
        val shade = 0xFF2E62B2.toInt()

        for (y in 0 until 48) {
            for (x in 0 until 48) {
                var c = white
                if (y in 8 until 40 && x in 14 until 34) c = blue
                if (y in 12 until 36 && x == 15) c = shade
                if (y in 8 until 40 && (x == 14 || x == 33)) c = dark
                if ((y == 8 || y == 39) && x in 14 until 34) c = dark
                if (y in 14 until 19 && x in 18 until 22) c = eye
                if (y == 15 && x == 19) c = white
                if (y == 26 && x in 15 until 33) c = gold
                if (y == 26 && (x == 23 || x == 24)) c = ruby
                img48.setRGB(x, y, c)
            }
        }

        // Scale crisp 48->528 (11x) and resample fractional 500x500 (~10.417px pitch) with bilinear smoothing
        val near528 = BufferedImage(528, 528, BufferedImage.TYPE_INT_ARGB).apply {
            val g = createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR)
            g.drawImage(img48, 0, 0, 528, 528, null)
            g.dispose()
        }
        val frac500 = BufferedImage(500, 500, BufferedImage.TYPE_INT_ARGB).apply {
            val g = createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.drawImage(near528, 0, 0, 500, 500, null)
            g.dispose()
        }

        for ((label, bmp) in listOf("nearest528" to near528, "frac500" to frac500)) {
            val bw = bmp.width
            val bh = bmp.height
            val px = bmp.getRGB(0, 0, bw, bh, null, 0, bw)
            val alpha = IntArray(bw * bh) { 255 }
            val nativeRes = PixelArtGridAligner.alignWithFreedomOptions(
                rgb = px,
                alpha = alpha,
                hasAlpha = false,
                w = bw,
                h = bh,
                paletteRepo = repo,
                title = "sprite_$label",
                options = Stage2FreedomOptions(useNativeDetectedGrid = true, maxColors = 36, denoiseLevel = 0),
                forcePixelArt = true
            )!!
            assertEquals("$label width must recover 48", 48, nativeRes.pattern.width)
            assertEquals("$label height must recover 48", 48, nativeRes.pattern.height)
            val nw = nativeRes.pattern.width
            val topContour = nativeRes.pattern.cells[8 * nw + 20]
            assertTrue("$label contour should be dark ($topContour)", topContour == "H7" || topContour == "H16")
            assertEquals("$label eye catchlight must survive", "H1", nativeRes.pattern.cells[15 * nw + 19])
            assertNotEquals("$label belt row must differ from body", nativeRes.pattern.cells[26 * nw + 20], nativeRes.pattern.cells[24 * nw + 20])
            assertNotEquals("$label ruby gem must differ from belt", nativeRes.pattern.cells[26 * nw + 23], nativeRes.pattern.cells[26 * nw + 20])
        }

        val fw = frac500.width
        val fh = frac500.height
        val fpx = frac500.getRGB(0, 0, fw, fh, null, 0, fw)
        val fAlpha = IntArray(fw * fh) { 255 }
        val down34 = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = fpx,
            alpha = fAlpha,
            hasAlpha = false,
            w = fw,
            h = fh,
            paletteRepo = repo,
            title = "sprite_down34",
            options = Stage2FreedomOptions(
                useNativeDetectedGrid = false,
                customW = 34,
                customH = 34,
                maxColors = 36,
                denoiseLevel = 0
            ),
            forcePixelArt = true
        )!!
        assertEquals(34, down34.pattern.width)
        assertEquals(34, down34.pattern.height)
        assertTrue(down34.pattern.cells.filterNotNull().toSet().size <= 12)
        for (r in 0 until 34) {
            for (c in 0 until 34) {
                if (r < 4 || r > 30) {
                    assertEquals("Outer margin should stay white at ($r,$c)", "H1", down34.pattern.cells[r * 34 + c])
                }
            }
        }

        // High-color photo test (>32 budget should not truncate down to <=24 colors)
        val rW = 64
        val rH = 64
        val rainbowPx = IntArray(rW * rH)
        for (idx in 0 until 40) {
            val r0 = (idx / 8) * 12
            val c0 = (idx % 8) * 8
            val col = (0xFF shl 24) or (((idx * 37) % 240) shl 16) or (((idx * 73) % 240) shl 8) or ((idx * 131) % 240)
            for (y in r0 until minOf(rH, r0 + 12)) {
                for (x in c0 until minOf(rW, c0 + 8)) {
                    rainbowPx[y * rW + x] = col
                }
            }
        }
        val photoPat = NativeBeadConverter.convertPhotoPixels(
            srcPx = rainbowPx,
            srcW = rW,
            srcH = rH,
            paletteRepo = repo,
            name = "high_color_photo",
            targetW = 32,
            targetH = 32,
            maxColors = 44,
            suppressGreenCast = true,
            smoothEyes = false,
            addOutline = false,
            scaleArgb = { px, w, h, tw, th ->
                val out = IntArray(tw * th)
                for (ry in 0 until th) {
                    val sy = (ry * h / th).coerceIn(0, h - 1)
                    for (cx in 0 until tw) {
                        val sx = (cx * w / tw).coerceIn(0, w - 1)
                        out[ry * tw + cx] = px[sy * w + sx]
                    }
                }
                out
            }
        )
        assertTrue(
            "Expected > 24 colors when maxColors=44, got ${photoPat.cells.filterNotNull().toSet().size}",
            photoPat.cells.filterNotNull().toSet().size > 24
        )

        // Fake PNG checkerboard + 1px AA grey halo must strip clean via Two-Stage Purifier
        val cw = 320; val ch = 320
        val chkPx = IntArray(cw * ch)
        for (ry in 0 until ch) {
            val br = ry / 10
            for (cx in 0 until cw) {
                val bc = cx / 10
                val bgV = if (((br / 2 + bc / 2) % 2) == 0) 255 else 212
                var rgb = (0xFF shl 24) or (bgV shl 16) or (bgV shl 8) or bgV
                if (br in 7..24 && bc in 7..24) {
                    rgb = if (br == 7 || br == 24 || bc == 7 || bc == 24) {
                        (0xFF shl 24) or (24 shl 16) or (24 shl 8) or 28
                    } else {
                        (0xFF shl 24) or (238 shl 16) or (152 shl 8) or 74
                    }
                } else if (br in 6..25 && bc in 6..25 && (br == 6 || br == 25 || bc == 6 || bc == 25)) {
                    rgb = (0xFF shl 24) or (196 shl 16) or (196 shl 8) or 198
                }
                chkPx[ry * cw + cx] = rgb
            }
        }
        val chkAligned = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = chkPx,
            alpha = IntArray(cw * ch) { 255 },
            hasAlpha = false,
            w = cw,
            h = ch,
            paletteRepo = repo,
            title = "checker_ai_sticker",
            options = Stage2FreedomOptions(
                useNativeDetectedGrid = false,
                customW = 24,
                customH = 24,
                maxColors = 12,
                removeWhiteBg = true
            ),
            forcePixelArt = true
        )!!
        assertEquals(24, chkAligned.pattern.width)
        assertNull("Checker square (0,0) should be stripped", chkAligned.pattern.cells[0])
        assertNull("Alternate checker square (1,2) should be stripped", chkAligned.pattern.cells[24 + 2])
        assertTrue(chkAligned.pattern.cells.filterNotNull().toSet().size <= 6)

        // Exact 50/50 checkerboard split (64x64 with 4x4 checks -> equal counts of #FFF and #D4D4D4 along border)
        val c50 = 384
        val px50 = IntArray(c50 * c50)
        for (ry in 0 until c50) {
            val br = ry / 6
            for (cx in 0 until c50) {
                val bc = cx / 6
                val bgV = if (((br / 4 + bc / 4) % 2) == 0) 255 else 212
                px50[ry * c50 + cx] = when {
                    (br in 16..47 && bc in 16..47) && (br == 16 || br == 47 || bc == 16 || bc == 47) ->
                        (0xFF shl 24) or (24 shl 16) or (24 shl 8) or 28
                    br in 17..46 && bc in 17..46 -> (0xFF shl 24) or (238 shl 16) or (152 shl 8) or 74
                    else -> (0xFF shl 24) or (bgV shl 16) or (bgV shl 8) or bgV
                }
            }
        }
        val al50 = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = px50,
            alpha = IntArray(c50 * c50) { 255 },
            hasAlpha = false,
            w = c50,
            h = c50,
            paletteRepo = repo,
            title = "checker50_split",
            options = Stage2FreedomOptions(
                useNativeDetectedGrid = false,
                customW = 32,
                customH = 32,
                maxColors = 12,
                removeWhiteBg = true
            ),
            forcePixelArt = true
        )!!
        assertNull("Top-left 50/50 checker should be stripped", al50.pattern.cells[0])
        assertNull("Top-right 50/50 checker should be stripped", al50.pattern.cells[31])
        assertTrue("Expected < 500 foreground beads after stripping 50/50 checker", al50.pattern.cells.count { it != null } < 500)

        // Progressive row pitch drift (60x40 oval: 20 rows @ 22px + 20 rows @ 21px = 1260x860) + detached debris cleanup
        val drW = 60 * 21
        val drH = 20 * 22 + 20 * 21
        val drPx = IntArray(drW * drH)
        var yAccum = 0
        for (r in 0 until 40) {
            val rh = if (r < 20) 22 else 21
            for (c in 0 until 60) {
                val dx = (c - 30.0) / 22.0
                val dy = (r - 20.0) / 14.0
                val dist2 = dx * dx + dy * dy
                val col = when {
                    dist2 <= 1.0 && dist2 >= 0.84 -> (0xFF shl 24) or (24 shl 16) or (24 shl 8) or 28
                    dist2 <= 1.0 && c >= 34 && r <= 24 -> (0xFF shl 24) or (228 shl 16) or (134 shl 8) or 62
                    dist2 <= 1.0 -> (0xFF shl 24) or (248 shl 16) or (248 shl 8) or 248
                    r == 38 && c == 55 -> (0xFF shl 24) or (60 shl 16) or (56 shl 8) or 54
                    else -> (0xFF shl 24) or (255 shl 16) or (255 shl 8) or 255
                }
                for (yy in yAccum until yAccum + rh) {
                    val rowBase = yy * drW + c * 21
                    for (xx in 0 until 21) drPx[rowBase + xx] = col
                }
            }
            yAccum += rh
        }
        val drRes = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = drPx,
            alpha = IntArray(drW * drH) { 255 },
            hasAlpha = false,
            w = drW,
            h = drH,
            paletteRepo = repo,
            title = "drift_oval_60x40",
            options = Stage2FreedomOptions(useNativeDetectedGrid = true, removeWhiteBg = true, addOutline = true),
            forcePixelArt = true
        )!!
        assertEquals(60, drRes.pattern.width)
        assertEquals(40, drRes.pattern.height)
        assertNull("Detached debris must be pruned before outline", drRes.pattern.cells[38 * 60 + 55])
        assertNull("No outline ring around pruned debris", drRes.pattern.cells[39 * 60 + 55])

        // True deep black (#1C1C1E) stays H7/H16 (never lightened to H6 gray) & neutral white stays H1/H2
        val tcDim = 240
        val tcPx = IntArray(tcDim * tcDim)
        for (ry in 0 until tcDim) {
            val br = ry / 10
            for (cx in 0 until tcDim) {
                val bc = cx / 10
                tcPx[ry * tcDim + cx] = when {
                    br in 4..19 && bc in 4..19 && (br == 4 || br == 19 || bc == 4 || bc == 19 || br < 10) -> (0xFF shl 24) or (28 shl 16) or (28 shl 8) or 30
                    br in 4..19 && bc in 4..19 && br < 15 -> (0xFF shl 24) or (138 shl 16) or (66 shl 8) or 24
                    br in 4..19 && bc in 4..19 -> (0xFF shl 24) or (249 shl 16) or (246 shl 8) or 236
                    else -> 0xFFFFFFFF.toInt()
                }
            }
        }
        val tcRes = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = tcPx,
            alpha = IntArray(tcDim * tcDim) { 255 },
            hasAlpha = false,
            w = tcDim,
            h = tcDim,
            paletteRepo = repo,
            title = "true_color_guard",
            options = Stage2FreedomOptions(useNativeDetectedGrid = true, removeWhiteBg = true),
            forcePixelArt = true
        )!!
        assertTrue("Expected jet black (H7/H16), got ${tcRes.pattern.cells[6 * 24 + 8]}", tcRes.pattern.cells[6 * 24 + 8] in setOf("H7", "H16"))
        assertTrue("Expected pure/neutral white (H1/H2/H19), got ${tcRes.pattern.cells[17 * 24 + 8]}", tcRes.pattern.cells[17 * 24 + 8] in setOf("H1", "H2", "H19"))

        // Smooth vignette studio backdrop gradient (TL 164 -> BR 128) must strip all 4 quadrants cleanly
        val vgDim = 384
        val vgPx = IntArray(vgDim * vgDim)
        for (ry in 0 until vgDim) {
            val br = ry / 8
            for (cx in 0 until vgDim) {
                val bc = cx / 8
                val dist2 = (br - 24) * (br - 24) + (bc - 24) * (bc - 24)
                vgPx[ry * vgDim + cx] = if (dist2 <= 196) {
                    if (dist2 >= 121) (0xFF shl 24) or (24 shl 16) or (24 shl 8) or 28
                    else if (bc < 24) (0xFF shl 24) or (220 shl 16) or (140 shl 8) or 64
                    else (0xFF shl 24) or (250 shl 16) or (250 shl 8) or 250
                } else {
                    val bgr = (164 - 0.38 * br - 0.38 * bc).roundToInt().coerceIn(0, 255)
                    val bgg = (161 - 0.36 * br - 0.36 * bc).roundToInt().coerceIn(0, 255)
                    val bgb = (133 - 0.26 * br - 0.26 * bc).roundToInt().coerceIn(0, 255)
                    (0xFF shl 24) or (bgr shl 16) or (bgg shl 8) or bgb
                }
            }
        }
        val vgRes = PixelArtGridAligner.alignWithFreedomOptions(
            rgb = vgPx,
            alpha = IntArray(vgDim * vgDim) { 255 },
            hasAlpha = false,
            w = vgDim,
            h = vgDim,
            paletteRepo = repo,
            title = "vignette_grad",
            options = Stage2FreedomOptions(useNativeDetectedGrid = true, removeWhiteBg = true),
            forcePixelArt = true
        )!!
        assertNull("Top-left vignette must strip", vgRes.pattern.cells[0])
        assertNull("Bottom-right darker vignette must strip", vgRes.pattern.cells[47 * 48 + 47])
        assertNull("Right-edge darker vignette must strip", vgRes.pattern.cells[24 * 48 + 46])
        assertNotNull("Center sprite must remain", vgRes.pattern.cells[24 * 48 + 24])
    }
}
