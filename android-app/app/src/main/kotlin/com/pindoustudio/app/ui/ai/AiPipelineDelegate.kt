package com.pindoustudio.app.ui.ai

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.data.PortfolioRepository
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.ExternalBeadRecognizer
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.ai.AiBgStrategy
import com.pindoustudio.app.engine.ai.AiConfigStore
import com.pindoustudio.app.engine.ai.AiContourMode
import com.pindoustudio.app.engine.ai.AiEndpointConfig
import com.pindoustudio.app.engine.ai.AiEyeStylePreset
import com.pindoustudio.app.engine.ai.AiPixelRedrawClient
import com.pindoustudio.app.engine.ai.AiPixelStylePreset
import com.pindoustudio.app.engine.ai.AiPromptBuilder
import com.pindoustudio.app.engine.ai.AiRedrawCustomization
import com.pindoustudio.app.engine.ai.AiStudioState
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.engine.ai.Stage2FreedomOptions
import com.pindoustudio.app.engine.recognizer.PixelArtGridAligner
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PhotoSlot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Modular controller owning Stage-1 AI pixel redraw, BYOK config persistence, prompt customization,
 * and Stage-2 real-time local MARD alignment/freedom dials so PindouViewModel stays lean.
 */
internal class AiPipelineDelegate(
    private val app: Application,
    private val scope: CoroutineScope,
    private val paletteRepo: PaletteRepository,
    private val portfolioRepo: PortfolioRepository,
    private val aiStateFlow: MutableStateFlow<AiStudioState>,
    private val onToast: (String) -> Unit,
    private val onCommitToCanvas: (pattern: BeadPattern, refBmp: Bitmap?, message: String) -> Unit
) {
    private var cachedPixels: IntArray? = null
    private var cachedAlpha: IntArray? = null
    private var cachedHasAlpha: Boolean = false
    private var cachedW: Int = 0
    private var cachedH: Int = 0

    init {
        val loaded = runCatching { AiConfigStore.loadConfig(app) }.getOrDefault(AiEndpointConfig())
        val cust = AiRedrawCustomization()
        aiStateFlow.value = AiStudioState(
            config = loaded,
            customization = cust,
            generatedPrompt = AiPromptBuilder.buildPrompt(cust)
        )
    }

    fun selectRoute(route: ConvertPipelineRoute) {
        aiStateFlow.update { it.copy(route = route) }
    }

    fun openSettingsDialog() {
        aiStateFlow.update { it.copy(showSettingsDialog = true, connectionTestMsg = null) }
    }

    fun dismissSettingsDialog() {
        aiStateFlow.update { it.copy(showSettingsDialog = false) }
    }

    fun saveEndpointConfig(cfg: AiEndpointConfig) {
        AiConfigStore.saveConfig(app, cfg)
        aiStateFlow.update { it.copy(config = cfg, showSettingsDialog = false) }
        onToast("已加密保存 AI 接口配置（${cfg.protocol.label}）")
    }

    fun testEndpointConfig(cfg: AiEndpointConfig) {
        aiStateFlow.update { it.copy(isTestingConnection = true, connectionTestMsg = null) }
        scope.launch {
            val resText = withContext(Dispatchers.IO) {
                runCatching { AiPixelRedrawClient.testConnection(cfg) }
                    .getOrElse { err -> "连接失败：${err.message ?: "请检查网络或配置"}" }
            }
            aiStateFlow.update { it.copy(isTestingConnection = false, connectionTestMsg = resText) }
        }
    }

    fun syncGridDimsFromSource(w: Int, h: Int) {
        aiStateFlow.update { st ->
            val cust = st.customization.copy(targetW = w.coerceIn(16, 128), targetH = h.coerceIn(16, 128))
            st.copy(
                customization = cust,
                stage2Options = st.stage2Options.copy(customW = w.coerceIn(12, 128), customH = h.coerceIn(12, 128)),
                generatedPrompt = AiPromptBuilder.buildPrompt(cust)
            )
        }
    }

    fun updateCustomization(
        stylePreset: AiPixelStylePreset? = null,
        chibiLevel: Float? = null,
        eyePreset: AiEyeStylePreset? = null,
        contourMode: AiContourMode? = null,
        bgStrategy: AiBgStrategy? = null,
        targetW: Int? = null,
        targetH: Int? = null,
        maxColors: Int? = null,
        preserveNotes: String? = null,
        customPromptOverride: String? = null,
        clearCustomPrompt: Boolean = false
    ) {
        aiStateFlow.update { st ->
            val nextStyle = stylePreset ?: st.customization.stylePreset
            val autoBg = if (stylePreset == AiPixelStylePreset.STICKER_BADGE) AiBgStrategy.PURE_WHITE else (bgStrategy ?: st.customization.bgStrategy)
            val nextCust = st.customization.copy(
                stylePreset = nextStyle,
                chibiLevel = chibiLevel ?: st.customization.chibiLevel,
                eyePreset = eyePreset ?: st.customization.eyePreset,
                contourMode = contourMode ?: st.customization.contourMode,
                bgStrategy = autoBg,
                targetW = targetW ?: st.customization.targetW,
                targetH = targetH ?: st.customization.targetH,
                maxColors = maxColors ?: st.customization.maxColors,
                preserveNotes = preserveNotes ?: st.customization.preserveNotes,
                customPromptOverride = if (clearCustomPrompt) null else (customPromptOverride ?: st.customization.customPromptOverride)
            )
            st.copy(
                customization = nextCust,
                generatedPrompt = AiPromptBuilder.buildPrompt(nextCust)
            )
        }
    }

    fun copyPromptToClipboard() {
        val st = aiStateFlow.value
        val prompt = st.generatedPrompt.ifBlank { AiPromptBuilder.buildPrompt(st.customization) }
        val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("pindou_ai_prompt", prompt))
        onToast("已复制定制 AI 像素重绘提示词（${st.customization.targetW}×${st.customization.targetH}）")
    }

    fun runAiRedraw(sourceBmp: Bitmap, workTitle: String) {
        val st = aiStateFlow.value
        val prompt = st.generatedPrompt.ifBlank { AiPromptBuilder.buildPrompt(st.customization) }
        if (!st.config.hasKey) {
            aiStateFlow.update { it.copy(showSettingsDialog = true, aiErrorText = "请先填写 API Key（支持 Gemini 原生或 OpenAI 兼容接口）") }
            return
        }
        aiStateFlow.update {
            it.copy(
                isGeneratingAi = true,
                aiErrorText = null,
                aiStatusText = "正在调用 ${st.config.protocol.label} 重绘像素画…"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { AiPixelRedrawClient.redrawPixelArt(sourceBmp, prompt, st.config) }
            }
            result.onSuccess { aiBmp ->
                val defaultRemoveBg = st.customization.bgStrategy == AiBgStrategy.PURE_WHITE ||
                    st.customization.stylePreset == AiPixelStylePreset.STICKER_BADGE
                val defaultOutline = st.customization.contourMode == AiContourMode.BLACK_1PX && defaultRemoveBg
                aiStateFlow.update { cur ->
                    cur.copy(
                        isGeneratingAi = false,
                        aiStatusText = "AI 重绘完成（${aiBmp.width}×${aiBmp.height}px），正在本地 1:1 对齐入格…",
                        stage2Options = cur.stage2Options.copy(
                            maxColors = cur.customization.maxColors,
                            removeWhiteBg = defaultRemoveBg,
                            addOutline = defaultOutline
                        )
                    )
                }
                ingestAiBitmapAndAlign(aiBmp, workTitle)
            }.onFailure { err ->
                aiStateFlow.update { cur ->
                    cur.copy(
                        isGeneratingAi = false,
                        aiStatusText = null,
                        aiErrorText = err.message ?: "AI 重绘调用失败"
                    )
                }
                onToast("AI 生成失败，请检查配置或改用「复制 Prompt」导入外部图")
            }
        }
    }

    fun importExternalAiBitmapFromUri(uri: Uri, workTitle: String) {
        scope.launch {
            val bmp = withContext(Dispatchers.IO) {
                ExternalBeadRecognizer.decodeBoundedBitmap(app, uri, maxSide = 2048)
            }
            if (bmp == null) {
                onToast("无法读取所选 AI 像素图")
                return@launch
            }
            ingestAiBitmapAndAlign(bmp, workTitle)
        }
    }

    fun ingestAiBitmapAndAlign(aiBmp: Bitmap, workTitle: String) {
        val st = aiStateFlow.value
        aiStateFlow.update {
            it.copy(
                aiImageBmp = aiBmp,
                isRefiningStage2 = true,
                aiErrorText = null
            )
        }
        scope.launch {
            val w = aiBmp.width
            val h = aiBmp.height
            val (px, al, hasA) = withContext(Dispatchers.Default) {
                val arr = IntArray(w * h)
                aiBmp.getPixels(arr, 0, w, 0, 0, w, h)
                val alArr = IntArray(w * h) { (arr[it] ushr 24) and 0xFF }
                val alphaPresent = alArr.any { it < 245 }
                Triple(arr, alArr, alphaPresent)
            }
            cachedPixels = px; cachedAlpha = al; cachedHasAlpha = hasA; cachedW = w; cachedH = h
            runStage2Recompute(workTitle, st.stage2Options)
        }
    }

    fun updateStage2Options(options: Stage2FreedomOptions, workTitle: String) {
        aiStateFlow.update { it.copy(stage2Options = options) }
        if (cachedPixels != null) {
            scope.launch {
                runStage2Recompute(workTitle, options)
            }
        }
    }

    private suspend fun runStage2Recompute(workTitle: String, options: Stage2FreedomOptions) {
        val px = cachedPixels ?: return
        val al = cachedAlpha ?: return
        aiStateFlow.update { it.copy(isRefiningStage2 = true) }
        val cleanName = workTitle.trim().ifBlank { "AI像素精绘" }
        val pair = withContext(Dispatchers.Default) {
            val res = PixelArtGridAligner.alignWithFreedomOptions(
                rgb = px,
                alpha = al,
                hasAlpha = cachedHasAlpha,
                w = cachedW,
                h = cachedH,
                paletteRepo = paletteRepo,
                title = cleanName,
                options = options,
                forcePixelArt = true
            ) ?: RecognitionResult(
                pattern = BeadPattern(cleanName, 12, 12, List(144) { null }),
                detectedType = DetectedSourceType.PIXEL_ART_ALIGNED,
                confidenceLabel = "像素对齐",
                hasCellTextCodes = false,
                detectedPitchPx = 8f,
                suggestedSlot = PhotoSlot.CHART,
                markCompletedByDefault = false
            )
            val prev = portfolioRepo.renderPatternPreviewBitmap(res.pattern, paletteRepo, maxSide = 560)
            res to prev
        }
        val (recRes, previewBmp) = pair
        aiStateFlow.update { cur ->
            cur.copy(
                isRefiningStage2 = false,
                stage2Result = recRes,
                stage2Pattern = recRes.pattern,
                stage2PreviewBmp = previewBmp,
                stage2Options = cur.stage2Options.copy(
                    customW = if (cur.stage2Options.useNativeDetectedGrid) recRes.pattern.width else cur.stage2Options.customW,
                    customH = if (cur.stage2Options.useNativeDetectedGrid) recRes.pattern.height else cur.stage2Options.customH
                ),
                aiStatusText = "已完成 本地对齐 · ${recRes.pattern.width}×${recRes.pattern.height} 格 · 实际用色 ${recRes.pattern.cells.filterNotNull().toSet().size} 色"
            )
        }
    }

    fun applyStage2PatternToCanvas(sourceRefBmp: Bitmap?) {
        val st = aiStateFlow.value
        val pat = st.stage2Pattern ?: return
        val ref = st.aiImageBmp ?: sourceRefBmp
        onCommitToCanvas(
            pat,
            ref,
            "已生成并载入 ${pat.width}×${pat.height} AI 精绘拼豆图纸"
        )
    }
}
