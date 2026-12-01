package com.pindoustudio.app

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.PaletteColor
import java.io.File

internal object TestPaletteHelper {

    fun loadRepo(): PaletteRepository {
        val candidates = listOf(
            File("src/main/assets/domestic_standard_palette.json"),
            File("android-app/app/src/main/assets/domestic_standard_palette.json")
        )
        val raw = candidates.firstOrNull { it.isFile }?.readText(Charsets.UTF_8)
            ?: error("Missing domestic_standard_palette.json in ${candidates.map { it.absolutePath }}")

        val entries = raw.split(Regex("""\{\s*"id":\s*"""))
            .drop(1)
            .map { block ->
                val id = Regex("""^(\d+)""").find(block)?.groupValues?.get(1)?.toInt() ?: 0
                val code = extractStr(block, "code")
                val hex = extractStr(block, "hex")
                val r = extractInt(block, "r")
                val g = extractInt(block, "g")
                val b = extractInt(block, "b")
                val series = extractStr(block, "series").ifEmpty { "A" }
                val nameZh = extractStr(block, "name_zh")
                val nameEn = extractStr(block, "name_en")
                val brands = HashMap<String, String>(BeadBrand.entries.size)
                for (brand in BeadBrand.entries) {
                    brands[brand.key] = extractStr(block, brand.key).ifEmpty { code }
                }
                val lab = PaletteRepository.rgbToLab(r, g, b)
                PaletteColor(
                    id = id,
                    code = PaletteRepository.normalizeMardCode(code),
                    hex = hex,
                    r = r,
                    g = g,
                    b = b,
                    argb = (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF),
                    series = series,
                    nameZh = nameZh,
                    brands = brands,
                    labL = lab[0],
                    labA = lab[1],
                    labB = lab[2],
                    nameEn = nameEn
                )
            }
        return PaletteRepository.fromEntries(entries)
    }

    private fun extractStr(block: String, key: String): String =
        Regex(""""${Regex.escape(key)}":\s*"([^"]*)"""").find(block)?.groupValues?.get(1) ?: ""

    private fun extractInt(block: String, key: String): Int =
        Regex(""""${Regex.escape(key)}":\s*(-?\d+)""").find(block)?.groupValues?.get(1)?.toInt() ?: 0
}
