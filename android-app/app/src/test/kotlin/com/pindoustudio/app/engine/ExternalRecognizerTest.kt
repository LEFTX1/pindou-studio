package com.pindoustudio.app.engine

import com.pindoustudio.app.TestPaletteHelper
import com.pindoustudio.app.engine.converter.packRgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExternalRecognizerTest {

    @Test
    fun `recognizePixels detects gridded external chart and recovers foreground cells`() {
        val repo = TestPaletteHelper.loadRepo()
        val cells = 32
        val pitch = 16
        val size = cells * pitch + 1
        val pixels = IntArray(size * size)
        val gridLine = packRgb(40, 40, 40)
        val bg = packRgb(255, 255, 255)
        val coral = packRgb(230, 95, 75)
        val gold = packRgb(245, 200, 65)

        for (y in 0 until size) {
            val gy = (y / pitch).coerceAtMost(cells - 1)
            val ly = y % pitch
            for (x in 0 until size) {
                val gx = (x / pitch).coerceAtMost(cells - 1)
                val lx = x % pitch
                val isLine = ly == 0 || lx == 0 || y == size - 1 || x == size - 1
                val isSubject = gx in 1 until (cells - 1) && gy in 1 until (cells - 1)
                pixels[y * size + x] = when {
                    isLine -> gridLine
                    isSubject -> if (gx < cells / 2) coral else gold
                    else -> bg
                }
            }
        }

        val res = ExternalBeadRecognizer.recognizePixels(
            pixels = pixels,
            w = size,
            h = size,
            paletteRepo = repo,
            title = "synthetic_chart",
            hint = ExternalImportHint.AUTO
        )

        assertEquals(DetectedSourceType.EXTERNAL_CHART, res.detectedType)
        assertTrue(
            "Expected grid near 30x30..32x32, got ${res.pattern.width}x${res.pattern.height} pitch=${res.detectedPitchPx}",
            res.pattern.width in 28..32 && res.pattern.height in 28..32
        )
        assertTrue("Expected detected pitch near 16px, got ${res.detectedPitchPx}", res.detectedPitchPx in 15.2f..16.8f)
        val nonNullCells = res.pattern.cells.count { it != null }
        assertTrue("Expected non-empty recognized beads, got $nonNullCells", nonNullCells >= 700)
    }
}
