package com.pindoustudio.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.PaperFormat

internal data class StudioPrefs(
    val onboarded: Boolean = false,
    val brand: BeadBrand = BeadBrand.MARD,
    val diameter: BeadDiameter = BeadDiameter.MM_26,
    val language: AppLanguage = AppLanguage.ZH,
    val paperFormat: PaperFormat = PaperFormat.A4,
    val route: ConvertPipelineRoute = ConvertPipelineRoute.OFFLINE_FALLBACK
)

internal object StudioPrefsStore {
    private const val PREF_NAME = "pindou_studio_prefs_v1"
    private const val KEY_ONBOARDED = "onboarded"
    private const val KEY_BRAND = "brand"
    private const val KEY_DIAMETER = "diameter"
    private const val KEY_LANG = "language"
    private const val KEY_PAPER = "paper"
    private const val KEY_ROUTE = "route"

    fun load(context: Context): StudioPrefs {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val brandKey = sp.getString(KEY_BRAND, BeadBrand.MARD.key)
        val brand = BeadBrand.entries.find { it.key == brandKey } ?: BeadBrand.MARD
        val mm = sp.getFloat(KEY_DIAMETER, BeadDiameter.MM_26.mm)
        val diameter = if (mm > 4.0f) BeadDiameter.MM_50 else BeadDiameter.MM_26
        val langName = sp.getString(KEY_LANG, AppLanguage.ZH.name)
        val language = if (langName == AppLanguage.EN.name) AppLanguage.EN else AppLanguage.ZH
        val paperKey = sp.getString(KEY_PAPER, PaperFormat.A4.key)
        val paperFormat = if (paperKey == PaperFormat.LETTER.key) PaperFormat.LETTER else PaperFormat.A4
        val routeName = sp.getString(KEY_ROUTE, ConvertPipelineRoute.OFFLINE_FALLBACK.name)
        val route = ConvertPipelineRoute.entries.find { it.name == routeName } ?: ConvertPipelineRoute.OFFLINE_FALLBACK
        return StudioPrefs(
            onboarded = sp.getBoolean(KEY_ONBOARDED, false),
            brand = brand,
            diameter = diameter,
            language = language,
            paperFormat = paperFormat,
            route = route
        )
    }

    fun save(context: Context, prefs: StudioPrefs) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ONBOARDED, prefs.onboarded)
            .putString(KEY_BRAND, prefs.brand.key)
            .putFloat(KEY_DIAMETER, prefs.diameter.mm)
            .putString(KEY_LANG, prefs.language.name)
            .putString(KEY_PAPER, prefs.paperFormat.key)
            .putString(KEY_ROUTE, prefs.route.name)
            .apply()
    }

    fun resolveCleanTitleFromUri(context: Context, uri: Uri): String {
        val rawName = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
        val clean = rawName?.substringBeforeLast('.')?.trim().orEmpty()
        val isJunkId = clean.isEmpty() ||
            clean.matches(Regex("^\\d+$")) ||
            clean.startsWith("image:", ignoreCase = true) ||
            clean.startsWith("IMG_", ignoreCase = true) ||
            clean.startsWith("Screenshot_", ignoreCase = true) ||
            clean.startsWith("mmexport", ignoreCase = true)
        return if (isJunkId) "" else clean
    }
}
