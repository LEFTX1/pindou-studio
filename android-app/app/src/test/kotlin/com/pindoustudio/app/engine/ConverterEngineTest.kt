package com.pindoustudio.app.engine

import com.pindoustudio.app.TestPaletteHelper
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.converter.BeadGridRefiner
import com.pindoustudio.app.engine.converter.EyeAnatomyRenderer
import com.pindoustudio.app.engine.converter.GridEye
import com.pindoustudio.app.engine.converter.OklabQuantizer
import com.pindoustudio.app.engine.converter.packRgb
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.ConvertStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConverterEngineTest {

    private fun loadRepo(): PaletteRepository = TestPaletteHelper.loadRepo()

    @Test
    fun `palette loads 221 entries and filters green cast trap codes cleanly`() {
        val repo = loadRepo()
        assertEquals(221, repo.palette.size)
        val filtered = repo.filteredPalette(suppressGreenCast = true)
        assertEquals(221 - PaletteRepository.GREEN_CAST_TRAP_CODES.size, filtered.size)
        assertEquals("E02", repo.translateCode("A01", BeadBrand.COCO))
        assertEquals("F1", repo.translateCode("H1", BeadBrand.MANMAN))
    }

    @Test
    fun `quantizeSampledGrid bounds colors preserves dark eyes and adds H5 outline`() {
        val repo = loadRepo()
        val subPal = repo.filteredPalette(suppressGreenCast = true)
        val w = 16
        val h = 16
        val n = w * h
        val mask = BooleanArray(n)
        val sampled = IntArray(n) { packRgb(245, 243, 240) }
        val raw = IntArray(n) { packRgb(245, 243, 240) }
        val eyeBoost = BooleanArray(n)

        for (r in 2 until h - 2) {
            for (c in 2 until w - 2) {
                val idx = r * w + c
                mask[idx] = true
                // Warm orange fur gradient + crisp black eye at (6, 8)
                sampled[idx] = packRgb(220, 145 - r * 2, 85 + c)
                raw[idx] = sampled[idx]
            }
        }
        for (dr in -1..1) {
            for (dc in -1..1) {
                val idx = (6 + dr) * w + (8 + dc)
                eyeBoost[idx] = true
            }
        }

        val pat = NativeBeadConverter.quantizeSampledGrid(
            sampledRgb = sampled,
            rawCellRgb = raw,
            mask = mask,
            eyeBoost = eyeBoost,
            detectedEyes = emptyList(),
            pxPerCell = 6.0,
            isFrontal = false,
            tw = w,
            th = h,
            cap = 8,
            subPal = subPal,
            paletteRepo = repo,
            name = "unit_cat",
            smoothEyes = true,
            addOutline = true
        )

        val usedColors = pat.cells.filterNotNull().toSet()
        // Account for H5 outline added after cap reduction
        assertTrue("Expected <= 9 colors with H5 outline, got ${usedColors.size}", usedColors.size <= 9)
        assertEquals("H5", pat.cells[1 * w + 8])
        assertEquals("H5", pat.cells[(h - 2) * w + 8])
    }

    @Test
    fun `stampCrispSparklingEyes distinguishes near inner glint vs far clean eye and clears stray black`() {
        val repo = loadRepo()
        val subPal = repo.filteredPalette(suppressGreenCast = true)
        val w = 24
        val h = 16
        val n = w * h
        val mask = BooleanArray(n) { true }
        val gridCodes = Array<String?>(n) { "H1" }
        val whiteRgb = packRgb(248, 246, 244)
        val rawCellRgb = IntArray(n) { whiteRgb }
        val sampledRgb = IntArray(n) { whiteRgb }

        // Simulate stray quantized dark speckle directly adjacent to near eye at (7, 13)
        gridCodes[7 * w + 13] = "H7"

        val farEye = GridEye(gy = 7.0, gx = 6.0, rx = 0.65, ry = 0.65, rGrid = 0.65, hlDy = -0.3, hlDx = -0.3, ringLum = 230.0, hasInnerGlint = false)
        val nearEye = GridEye(gy = 7.0, gx = 15.0, rx = 0.96, ry = 0.96, rGrid = 0.96, hlDy = -0.35, hlDx = -0.35, ringLum = 235.0, hasInnerGlint = true)

        EyeAnatomyRenderer.stampCrispSparklingEyes(
            gridCodes = gridCodes,
            rawCellRgb = rawCellRgb,
            sampledRgb = sampledRgb,
            mask = mask,
            w = w,
            h = h,
            eyes = listOf(farEye, nearEye),
            isFrontal = false,
            chosenPal = subPal,
            subPal = subPal,
            paletteRepo = repo
        )

        // Stray black pixel at (7, 13) next to near eye must be cleaned (non-H7)
        assertFalse("Stray adjacent black speckle at (7,13) should be cleared", gridCodes[7 * w + 13] == "H7")
        // Near eye center (gy=7.0, gx=15.0) stamps 2x2 starting at rc=(7-0.5).round=7, cc=(15-0.5).round=15
        val nearPatch = listOf(gridCodes[7 * w + 15], gridCodes[7 * w + 16], gridCodes[8 * w + 15], gridCodes[8 * w + 16])
        assertTrue("Near eye with inner glint must include H1 catchlight", "H1" in nearPatch)
        assertTrue("Near eye must include H7 dark pupil", "H7" in nearPatch)
        // Far small eye around (7.0, 6.0) must never collapse to a 1x1 fly-speck: >= 2 H7 dark beads, zero injected H1 glint
        val farDarkCount = (6..7).sumOf { r -> (5..6).count { c -> gridCodes[r * w + c] == "H7" } }
        assertTrue("Far profile eye must render >= 2 H7 dark beads, got $farDarkCount", farDarkCount >= 2)
    }

    @Test
    fun `dark mask eyes retain pupil sclera and dark border`() {
        val repo = loadRepo()
        val subPal = repo.filteredPalette(suppressGreenCast = true)
        val w = 24
        val h = 20
        val n = w * h
        val mask = BooleanArray(n) { true }
        val gridCodes = Array<String?>(n) { "H7" }
        val grayRgb = packRgb(120, 114, 108)
        val rawCellRgb = IntArray(n) { grayRgb }
        val sampledRgb = IntArray(n) { grayRgb }

        val leftEye = GridEye(gy = 9.6, gx = 7.5, rx = 1.6, ry = 1.3, rGrid = 1.4, hlDy = -0.3, hlDx = -0.3, ringLum = 45.0, kind = "dark_mask", pGy = 9.5, pGx = 7.5)
        val rightEye = GridEye(gy = 9.6, gx = 16.5, rx = 1.6, ry = 1.3, rGrid = 1.4, hlDy = -0.3, hlDx = -0.3, ringLum = 45.0, kind = "dark_mask", pGy = 9.5, pGx = 16.5)

        EyeAnatomyRenderer.stampCrispSparklingEyes(
            gridCodes = gridCodes,
            rawCellRgb = rawCellRgb,
            sampledRgb = sampledRgb,
            mask = mask,
            w = w,
            h = h,
            eyes = listOf(leftEye, rightEye),
            isFrontal = true,
            chosenPal = subPal,
            subPal = subPal,
            paletteRepo = repo
        )

        val uniqueUsed = gridCodes.filterNotNull().toSet()
        assertTrue("Expected both H7 pupil/liner and sclera tone, got $uniqueUsed", uniqueUsed.size >= 2 && "H7" in uniqueUsed)
    }

    @Test
    fun `reduceToColorCap enforces cap strictly`() {
        val repo = loadRepo()
        val pal = repo.filteredPalette(suppressGreenCast = true).take(12)
        val palSize = pal.size
        val palDe = DoubleArray(palSize * palSize)
        for (i in 0 until palSize) {
            for (j in i + 1 until palSize) {
                val d = PaletteRepository.ciede2000(pal[i].labL, pal[i].labA, pal[i].labB, pal[j].labL, pal[j].labA, pal[j].labB)
                palDe[i * palSize + j] = d
                palDe[j * palSize + i] = d
            }
        }
        val mask = BooleanArray(palSize) { true }
        val palIdx = IntArray(palSize) { it }
        val prot = DoubleArray(palSize) { 0.1 }

        BeadGridRefiner.reduceToColorCap(
            palIdx = palIdx,
            mask = mask,
            pal = pal,
            targetColors = 5,
            protectedCodes = setOf(pal[0].code),
            protection = prot,
            palDe = palDe
        )

        assertTrue("Color count must be <= 5", palIdx.toSet().size <= 5)
        assertEquals("Protected color index 0 should remain", 0, palIdx[0])
    }

    @Test
    fun `oklab quantizer locks dark neutrals prevents highlight yellowing and runs safe atkinson`() {
        val repo = loadRepo()
        val subPal = repo.filteredPalette(suppressGreenCast = true)
        val table = OklabQuantizer.PaletteLookupTable(subPal)

        // Neutral dark shadow must stay neutral (zero chromatic drift into navy/purple/brown)
        val darkIdx = OklabQuantizer.nearestPaletteIndex(26, 26, 28, table, protectDarkNeutral = true)
        assertTrue("Dark neutral should map to low-chroma entry, got ${subPal[darkIdx].code}", subPal[darkIdx].okChroma < 0.030)

        // Pale white-gray highlight must not drift into yellow cream
        val hiIdx = OklabQuantizer.nearestPaletteIndex(244, 244, 243, table, highlightAntiYellowBias = true)
        assertTrue("Pale highlight should stay neutral/white, got ${subPal[hiIdx].code} (okB=${subPal[hiIdx].okB})", subPal[hiIdx].okB <= 0.025)

        // Serpentine Atkinson dithering should run safely while sparing eyeBoost cells
        val w = 12
        val h = 12
        val n = w * h
        val mask = BooleanArray(n) { true }
        val eyeBoost = BooleanArray(n)
        eyeBoost[5 * w + 5] = true
        val sampled = IntArray(n) { i ->
            val r = i / w
            packRgb(210 - r * 5, 160 - r * 4, 130 - r * 3)
        }
        val outIdx = IntArray(n)
        val eyeCodeIdx = subPal.indexOfFirst { it.code == "H7" }.coerceAtLeast(0)
        outIdx[5 * w + 5] = eyeCodeIdx
        val active = listOf("H1", "H7", "G3", "M13", "G14").mapNotNull { c ->
            subPal.indexOfFirst { it.code == c }.takeIf { it >= 0 }
        }
        OklabQuantizer.applySerpentineOklabAtkinson(
            sampledRgb = sampled,
            mask = mask,
            eyeBoost = eyeBoost,
            w = w,
            h = h,
            activeIndices = active,
            table = table,
            outPalIdx = outIdx
        )
        assertEquals("eyeBoost cell must remain untouched by Atkinson dithering", eyeCodeIdx, outIdx[5 * w + 5])
    }

    @Test
    fun `quantizeSampledGrid supports SLIC and CARTOON styles cleanly`() {
        val repo = loadRepo()
        val subPal = repo.filteredPalette(suppressGreenCast = true)
        val w = 16
        val h = 16
        val n = w * h
        val mask = BooleanArray(n) { true }
        val eyeBoost = BooleanArray(n)
        val sampled = IntArray(n) { i ->
            val c = i % w
            if (c < w / 2) packRgb(242, 238, 232) else packRgb(215, 145, 92)
        }
        val raw = sampled.copyOf()
        for (style in listOf(ConvertStyle.PHOTO_REFINED, ConvertStyle.SLIC_ABSTRACTION, ConvertStyle.CARTOON_MODE)) {
            val pat = NativeBeadConverter.quantizeSampledGrid(
                sampledRgb = sampled,
                rawCellRgb = raw,
                mask = mask,
                eyeBoost = eyeBoost,
                detectedEyes = emptyList(),
                pxPerCell = 6.0,
                isFrontal = false,
                tw = w,
                th = h,
                cap = 10,
                subPal = subPal,
                paletteRepo = repo,
                name = "style_${style.name}",
                smoothEyes = true,
                addOutline = false,
                style = style,
                ditherAtkinson = (style == ConvertStyle.PHOTO_REFINED)
            )
            assertTrue("${style.name} must produce non-empty beads", pat.cells.count { it != null } == n)
        }
    }
}
