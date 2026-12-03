package com.pindoustudio.app.engine.ai

import android.graphics.Bitmap
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadPattern

enum class ConvertPipelineRoute(val label: String, val badge: String, val labelEn: String, val badgeEn: String) {
    AI_FIRST("AI 提示词 + 入格（推荐最佳）", "高保真拼豆画", "AI Prompt + Snap (Best)", "Craft Bead Style"),
    PIXEL_ALIGN("已有 AI / 像素画无损入格", "锁定原生格数", "Import AI / Pixel Art", "Native Grid Snap"),
    OFFLINE_FALLBACK("极速纯离线转图", "本地直接计算", "Offline Fast Converter", "Instant Local")
}

enum class AiPixelStylePreset(val label: String, val desc: String, val labelEn: String, val descEn: String) {
    FAITHFUL_PIXEL("高保真拼豆画", "保留原图构图、健康红润肤色与材质细节 · 通用推荐", "Faithful Bead", "Preserve exact framing, lifelike colors & details"),
    CHIBI_CUTE("Q版萌化", "圆润萌系比例 · 适合人物/角色/萌宠二创", "Chibi Cute", "Adorable rounded mascot proportions + sparkling eyes"),
    RETRO_8BIT("复古 8-bit 硬朗", "高对比色块 + 利落 1 格深色轮廓", "Retro 8-bit", "High-contrast console sprite planes + crisp 1-bead lines"),
    CEL_SOFT("扁平赛璐珞", "洁净明暗分阶大色面 · 温和无重黑边", "Flat Anime Cel", "Clean soft-toned anime planes with gentle borders"),
    STICKER_BADGE("白底挂件贴纸", "自动剥离杂乱背景 · 适合做挂件徽章", "Sticker / Keychain", "Clean isolated sprite on pure #FFFFFF backdrop")
}

enum class AiEyeStylePreset(val label: String, val labelEn: String, val shortHint: String) {
    NATURAL_OPTICAL(
        "原图自然神态（无脸自动跳过）",
        "Natural / Auto-Skip",
        "Natural optical eye proportions and exact gaze angle when faces/eyes exist, or verbatim object rendering with zero invented faces"
    ),
    SPARKLING_ANIME(
        "水灵动漫大眼 + 高光",
        "Sparkling Anime Eyes",
        "Symmetrical crisp anime pixel eyes (only when eyes/faces exist in reference) with solid jet-black (#141414) pupils, distinct iris ring, and an IDENTICAL 1-block pure #FFFFFF specular catchlight dot in the SAME upper-left corner of BOTH eyes"
    ),
    CUTE_BEAD_DOT(
        "极简豆豆黑圆瞳",
        "Minimal Dot Eyes",
        "Minimalist symmetrical solid pure-black (#141414) round bead pupils (only when eyes/faces exist) with zero soft gradient glare or messy lashes"
    )
}

enum class AiContourMode(val label: String, val labelEn: String) {
    SOFT_TINTED("深色色相柔边", "Hue-Matched Contour"),
    BLACK_1PX("经典 1 格深黑轮廓", "Classic 1-Bead Black"),
    NONE("无轮廓纯色块", "Lineless Flat Blocks")
}

enum class AiBgStrategy(val label: String, val labelEn: String) {
    KEEP_SIMPLIFIED("保留并简化原背景", "Keep Simplified Scene"),
    PURE_WHITE("纯白底抠图（无外圈边框）", "Pure #FFFFFF Cutout"),
    PASTEL_BACKDROP("淡奶油纯色背景板", "Warm Cream Backdrop")
}

data class AiRedrawCustomization(
    val targetW: Int = 80,
    val targetH: Int = 60,
    val maxColors: Int = 36,
    val stylePreset: AiPixelStylePreset = AiPixelStylePreset.FAITHFUL_PIXEL,
    val chibiLevel: Float = 0.0f,
    val eyePreset: AiEyeStylePreset = AiEyeStylePreset.NATURAL_OPTICAL,
    val contourMode: AiContourMode = AiContourMode.SOFT_TINTED,
    val bgStrategy: AiBgStrategy = AiBgStrategy.KEEP_SIMPLIFIED,
    val preserveNotes: String = "",
    val customPromptOverride: String? = null,
    val promptLang: String = "auto"
)

data class Stage2FreedomOptions(
    val useNativeDetectedGrid: Boolean = true,
    val customW: Int = 80,
    val customH: Int = 60,
    val maxColors: Int = 36,
    val denoiseLevel: Int = 0,
    val suppressGreenCast: Boolean = true,
    val removeWhiteBg: Boolean = false,
    val addOutline: Boolean = false,
    val brand: BeadBrand = BeadBrand.MARD
)

data class AiStudioState(
    val route: ConvertPipelineRoute = ConvertPipelineRoute.AI_FIRST,
    val customization: AiRedrawCustomization = AiRedrawCustomization(),
    val stage2Options: Stage2FreedomOptions = Stage2FreedomOptions(),
    val generatedPrompt: String = "",
    val isRefiningStage2: Boolean = false,
    val aiStatusText: String? = null,
    val aiErrorText: String? = null,
    val aiImageBmp: Bitmap? = null,
    val stage2Result: RecognitionResult? = null,
    val stage2Pattern: BeadPattern? = null,
    val stage2PreviewBmp: Bitmap? = null
)
