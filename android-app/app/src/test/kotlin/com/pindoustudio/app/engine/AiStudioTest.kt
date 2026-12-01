package com.pindoustudio.app.engine

import com.pindoustudio.app.TestPaletteHelper
import com.pindoustudio.app.engine.ai.AiBgStrategy
import com.pindoustudio.app.engine.ai.AiContourMode
import com.pindoustudio.app.engine.ai.AiEyeStylePreset
import com.pindoustudio.app.engine.ai.AiPixelRedrawClient
import com.pindoustudio.app.engine.ai.AiPixelStylePreset
import com.pindoustudio.app.engine.ai.AiPromptBuilder
import com.pindoustudio.app.engine.ai.AiRedrawCustomization
import com.pindoustudio.app.engine.ai.Stage2FreedomOptions
import com.pindoustudio.app.engine.recognizer.PixelArtGridAligner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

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
        assertTrue(p1.contains("24 colors max"))
        assertTrue(p1.contains("2-head Chibi"))
        assertTrue(p1.contains("#FFFFFF"))
        assertTrue(p1.contains("#1E1E1E"))
        assertTrue(p1.contains("保留干嘛字样"))

        val faithful = AiRedrawCustomization(
            targetW = 52,
            targetH = 52,
            maxColors = 18,
            stylePreset = AiPixelStylePreset.FAITHFUL_PIXEL,
            chibiLevel = 0.1f,
            eyePreset = AiEyeStylePreset.NATURAL_OPTICAL,
            contourMode = AiContourMode.NONE,
            bgStrategy = AiBgStrategy.PASTEL_BACKDROP
        )
        val p2 = AiPromptBuilder.buildPrompt(faithful)
        assertTrue(p2.contains("100% of the exact original composition"))
        assertTrue(p2.contains("Lineless"))
        assertTrue(p2.contains("#F5EFE6"))

        val overridden = faithful.copy(customPromptOverride = "MY EXACT PROMPT")
        assertEquals("MY EXACT PROMPT", AiPromptBuilder.buildPrompt(overridden))
    }

    @Test
    fun `endpoint validation enforces https while allowing local debug hosts`() {
        assertEquals("https://api.openai.com/v1", AiPixelRedrawClient.validateEndpointUrl("https://api.openai.com/v1/"))
        assertEquals("http://10.0.2.2:18080/v1", AiPixelRedrawClient.validateEndpointUrl("http://10.0.2.2:18080/v1"))
        assertEquals("http://127.0.0.1:8000", AiPixelRedrawClient.validateEndpointUrl("http://127.0.0.1:8000/"))
        try {
            AiPixelRedrawClient.validateEndpointUrl("http://untrusted-remote.example/v1")
            fail("Expected IllegalArgumentException for non-local cleartext HTTP")
        } catch (_: IllegalArgumentException) {
            // expected
        }
        assertEquals("1536x1024", AiPixelRedrawClient.closestApiSize(1600, 900))
        assertEquals("1024x1536", AiPixelRedrawClient.closestApiSize(768, 1280))
        assertEquals("1024x1024", AiPixelRedrawClient.closestApiSize(1000, 1000))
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
}
