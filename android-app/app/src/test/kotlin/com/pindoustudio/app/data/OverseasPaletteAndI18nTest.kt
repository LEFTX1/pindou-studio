package com.pindoustudio.app.data

import com.pindoustudio.app.TestPaletteHelper
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PaperFormat
import com.pindoustudio.app.model.calcPhysicalSpec
import com.pindoustudio.app.ui.i18n.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OverseasPaletteAndI18nTest {

    @Test
    fun `overseas brand mappings and english color names are populated for all 221 entries`() {
        val repo = TestPaletteHelper.loadRepo()
        assertEquals(221, repo.palette.size)

        for (entry in repo.palette) {
            assertTrue("Missing nameEn for ${entry.code}", entry.nameEn.isNotBlank())
            for (brand in BeadBrand.entries) {
                assertTrue("Missing ${brand.key} for ${entry.code}", entry.codeFor(brand).isNotBlank())
            }
        }

        // Canonical Pure White / Pure Black overseas matches
        assertEquals("19001", repo.translateCode("H1", BeadBrand.PERLER))
        assertEquals("H01", repo.translateCode("H1", BeadBrand.HAMA))
        assertEquals("C01", repo.translateCode("H1", BeadBrand.ARTKAL_C))
        assertEquals("S01", repo.translateCode("H1", BeadBrand.ARTKAL_S))
        assertEquals("19018", repo.translateCode("H7", BeadBrand.PERLER))
        assertEquals("H18", repo.translateCode("H7", BeadBrand.HAMA))
    }

    @Test
    fun `bom merges duplicate overseas skus cleanly and calculates inches plus letter pdf size`() {
        val repo = TestPaletteHelper.loadRepo()
        // H1 and H2 both collapse to Perler 19001; H7 is Perler 19018
        val pattern = BeadPattern(
            name = "PerlerCat",
            width = 3,
            height = 2,
            cells = listOf("H1", "H2", "H7", "H1", null, "F15")
        )
        val perlerBom = repo.computeBom(pattern, BeadBrand.PERLER, BeadDiameter.MM_50)
        assertEquals(5, perlerBom.totalBeads)
        val distinctDisplayCodes = perlerBom.items.map { it.displayCode }.toSet()
        assertEquals(perlerBom.items.size, distinctDisplayCodes.size)

        val whiteItem = perlerBom.items.first { it.displayCode == "19001" }
        assertEquals(3, whiteItem.count)
        assertTrue(whiteItem.mergedMardCodes.containsAll(listOf("H1", "H2")))

        // Filtered overseas subset has zero duplicate display SKUs
        val uniquePerlerPool = repo.filteredPalette(suppressGreenCast = true, brand = BeadBrand.PERLER)
        assertEquals(uniquePerlerPool.size, uniquePerlerPool.map { it.codeFor(BeadBrand.PERLER) }.toSet().size)

        // Inch calculation and PaperFormat dimensions
        val phys29 = calcPhysicalSpec(29, 29, BeadDiameter.MM_50)
        assertEquals(14.5, phys29.widthCm, 0.01)
        assertEquals(5.71, phys29.widthIn, 0.02)
        assertEquals(612, PaperFormat.LETTER.widthPt)
        assertEquals(792, PaperFormat.LETTER.heightPt)
        assertEquals(AppStrings.appTitle(true), "Bead Studio")

        val enClipboard = AppStrings.buildBomClipboardText(pattern.name, pattern.width, pattern.height, perlerBom, isEn = true)
        assertTrue(enClipboard.contains("Perler:19001"))
        assertTrue(enClipboard.contains("Active Brand: Perler"))
    }
}
