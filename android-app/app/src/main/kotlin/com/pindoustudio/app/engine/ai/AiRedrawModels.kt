package com.pindoustudio.app.engine.ai

import android.graphics.Bitmap
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.model.BeadPattern

enum class ConvertPipelineRoute(val label: String, val badge: String) {
    AI_FIRST("AI 像素精绘（推荐最佳效果）", "效果最接近手绘"),
    PIXEL_ALIGN("已有 AI / 像素画无损入格", "1:1 锁定节距"),
    OFFLINE_FALLBACK("极速纯离线转图", "无网零成本兜底")
}

enum class AiApiProtocol(
    val label: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val modelHints: List<String>
) {
    GEMINI_NATIVE(
        label = "Gemini 原生多模态",
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
        defaultModel = "gemini-2.5-flash-image",
        modelHints = listOf("gemini-2.5-flash-image", "gemini-2.0-flash-preview-image-generation", "gemini-3-pro-image-preview")
    ),
    OPENAI_IMAGES_EDIT(
        label = "OpenAI /images/edits",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-image-1",
        modelHints = listOf("gpt-image-1", "gpt-image-1.5")
    ),
    OPENAI_CHAT_IMAGE(
        label = "OpenAI 兼容 Chat 中转",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gemini-2.5-flash-image",
        modelHints = listOf("gemini-2.5-flash-image", "gpt-4o-image", "gpt-image-1")
    ),
    MANAGED_CLOUD(
        label = "托管付费网关（卡密/Token）",
        defaultBaseUrl = "https://api.pindoustudio.example/v1",
        defaultModel = "pindou-pixel-pro",
        modelHints = listOf("pindou-pixel-pro", "pindou-chibi-v2")
    )
}

enum class AiPixelStylePreset(val label: String, val desc: String) {
    CHIBI_CUTE("Q版萌化", "圆润萌系比例 + 灵动亮晶大眼 · 最讨喜"),
    FAITHFUL_PIXEL("写实忠实像素", "保留原图透视、神态与文字招牌细节"),
    RETRO_8BIT("复古 8-bit 硬朗", "高对比色块 + 利落 1 格深色轮廓"),
    CEL_SOFT("扁平赛璐珞", "洁净明暗分阶大色面 · 温和无重黑边"),
    STICKER_BADGE("白底挂件贴纸", "自动剥离杂乱背景 · 适合做挂件徽章")
}

enum class AiEyeStylePreset(val label: String, val shortHint: String) {
    SPARKLING_ANIME("水灵动漫大眼 + 高光", "Expressive dark anime pixel eyes with sharp 1-block pure-white corneal catchlights"),
    NATURAL_OPTICAL("自然贴实原眼神态", "Keep natural iris tint and subtle life-like glint faithful to the subject"),
    CUTE_BEAD_DOT("极简豆豆黑圆瞳", "Clean minimalist round pure-black bead eyes without clutter")
}

enum class AiContourMode(val label: String) {
    SOFT_TINTED("深色色相柔边"),
    BLACK_1PX("经典 1 格深黑轮廓"),
    NONE("无轮廓纯色块")
}

enum class AiBgStrategy(val label: String) {
    KEEP_SIMPLIFIED("保留并简化原背景"),
    PURE_WHITE("纯白底抠图（无外圈边框）"),
    PASTEL_BACKDROP("淡奶油纯色背景板")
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
    val addOutline: Boolean = false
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
