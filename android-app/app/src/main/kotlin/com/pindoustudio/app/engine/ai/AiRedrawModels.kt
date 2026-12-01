package com.pindoustudio.app.engine.ai

import android.graphics.Bitmap
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadPattern

enum class ConvertPipelineRoute(val label: String, val badge: String, val labelEn: String, val badgeEn: String) {
    AI_FIRST("AI 像素精绘（推荐最佳效果）", "效果最接近手绘", "AI Pixel Studio (Best Quality)", "Hand-Pixelled Look"),
    PIXEL_ALIGN("已有 AI / 像素画无损入格", "1:1 锁定节距", "Import AI / Pixel Art (1:1 Grid)", "Exact Pitch Lock"),
    OFFLINE_FALLBACK("极速纯离线转图", "无网零成本兜底", "Offline Fast Converter", "Zero Cost Offline")
}

enum class AiApiProtocol(
    val label: String,
    val labelEn: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val modelHints: List<String>
) {
    GEMINI_NATIVE(
        label = "Gemini 原生多模态",
        labelEn = "Gemini Native Multimodal",
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
        defaultModel = "gemini-2.5-flash-image",
        modelHints = listOf("gemini-2.5-flash-image", "gemini-2.0-flash-preview-image-generation", "gemini-3-pro-image-preview")
    ),
    OPENAI_IMAGES_EDIT(
        label = "OpenAI /images/edits",
        labelEn = "OpenAI /images/edits",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-image-1",
        modelHints = listOf("gpt-image-1", "gpt-image-1.5")
    ),
    OPENAI_CHAT_IMAGE(
        label = "OpenAI 兼容 Chat 中转",
        labelEn = "OpenAI Compatible Chat",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gemini-2.5-flash-image",
        modelHints = listOf("gemini-2.5-flash-image", "gpt-4o-image", "gpt-image-1")
    ),
    MANAGED_CLOUD(
        label = "托管付费网关（卡密/Token）",
        labelEn = "Managed Paid Gateway (Token)",
        defaultBaseUrl = "https://api.pindoustudio.example/v1",
        defaultModel = "pindou-pixel-pro",
        modelHints = listOf("pindou-pixel-pro", "pindou-chibi-v2")
    )
}

enum class AiPixelStylePreset(val label: String, val desc: String, val labelEn: String, val descEn: String) {
    CHIBI_CUTE("Q版萌化", "圆润萌系比例 + 灵动亮晶大眼 · 最讨喜", "Chibi Cute", "Adorable rounded mascot proportions + sparkling eyes"),
    FAITHFUL_PIXEL("写实忠实像素", "保留原图透视、神态与文字招牌细节", "Faithful Pixel", "Preserve exact framing, pose, colors & details"),
    RETRO_8BIT("复古 8-bit 硬朗", "高对比色块 + 利落 1 格深色轮廓", "Retro 8-bit", "High-contrast console sprite planes + crisp 1-bead lines"),
    CEL_SOFT("扁平赛璐珞", "洁净明暗分阶大色面 · 温和无重黑边", "Flat Anime Cel", "Clean soft-toned anime planes with gentle borders"),
    STICKER_BADGE("白底挂件贴纸", "自动剥离杂乱背景 · 适合做挂件徽章", "Sticker / Keychain", "Clean isolated sprite on pure #FFFFFF backdrop")
}

enum class AiEyeStylePreset(val label: String, val labelEn: String, val shortHint: String) {
    SPARKLING_ANIME("水灵动漫大眼 + 高光", "Sparkling Anime Eyes", "Expressive dark anime pixel eyes with sharp 1-block pure-white corneal catchlights"),
    NATURAL_OPTICAL("自然贴实原眼神态", "Natural Faithful Eyes", "Keep natural iris tint and subtle life-like glint faithful to the subject"),
    CUTE_BEAD_DOT("极简豆豆黑圆瞳", "Minimal Dot Eyes", "Clean minimalist round pure-black bead eyes without clutter")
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

data class AiEndpointConfig(
    val protocol: AiApiProtocol = AiApiProtocol.GEMINI_NATIVE,
    val baseUrl: String = AiApiProtocol.GEMINI_NATIVE.defaultBaseUrl,
    val apiKey: String = "",
    val model: String = AiApiProtocol.GEMINI_NATIVE.defaultModel
) {
    val hasKey: Boolean get() = apiKey.isNotBlank()
}

data class AiRedrawCustomization(
    val targetW: Int = 80,
    val targetH: Int = 60,
    val maxColors: Int = 20,
    val stylePreset: AiPixelStylePreset = AiPixelStylePreset.CHIBI_CUTE,
    val chibiLevel: Float = 0.45f,
    val eyePreset: AiEyeStylePreset = AiEyeStylePreset.SPARKLING_ANIME,
    val contourMode: AiContourMode = AiContourMode.SOFT_TINTED,
    val bgStrategy: AiBgStrategy = AiBgStrategy.KEEP_SIMPLIFIED,
    val preserveNotes: String = "",
    val customPromptOverride: String? = null
)

data class Stage2FreedomOptions(
    val useNativeDetectedGrid: Boolean = true,
    val customW: Int = 80,
    val customH: Int = 60,
    val maxColors: Int = 20,
    val denoiseLevel: Int = 1,
    val suppressGreenCast: Boolean = true,
    val removeWhiteBg: Boolean = false,
    val addOutline: Boolean = false,
    val brand: BeadBrand = BeadBrand.MARD
)

data class AiStudioState(
    val route: ConvertPipelineRoute = ConvertPipelineRoute.AI_FIRST,
    val config: AiEndpointConfig = AiEndpointConfig(),
    val customization: AiRedrawCustomization = AiRedrawCustomization(),
    val stage2Options: Stage2FreedomOptions = Stage2FreedomOptions(),
    val generatedPrompt: String = "",
    val isGeneratingAi: Boolean = false,
    val isRefiningStage2: Boolean = false,
    val isTestingConnection: Boolean = false,
    val connectionTestMsg: String? = null,
    val aiStatusText: String? = null,
    val aiErrorText: String? = null,
    val aiImageBmp: Bitmap? = null,
    val stage2Result: RecognitionResult? = null,
    val stage2Pattern: BeadPattern? = null,
    val stage2PreviewBmp: Bitmap? = null,
    val showSettingsDialog: Boolean = false
)
