package com.pindoustudio.app.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RectF
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.data.PindouJsonCodec
import com.pindoustudio.app.data.PortfolioRepository
import com.pindoustudio.app.data.PortfolioStats
import com.pindoustudio.app.data.PortfolioWork
import com.pindoustudio.app.data.StudioPrefs
import com.pindoustudio.app.data.StudioPrefsStore
import com.pindoustudio.app.engine.BeadIntegrityAnalyzer
import com.pindoustudio.app.engine.ExternalBeadRecognizer
import com.pindoustudio.app.engine.ExternalImportHint
import com.pindoustudio.app.engine.IntegrityReport
import com.pindoustudio.app.engine.NativeBeadConverter
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.ai.AiPromptBuilder
import com.pindoustudio.app.engine.ai.AiStudioState
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.engine.converter.AnimeFaceDetector
import com.pindoustudio.app.engine.converter.FaceLandmarkDetector
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.BomSummary
import com.pindoustudio.app.model.ConvertMode
import com.pindoustudio.app.model.ConvertStyle
import com.pindoustudio.app.model.DrawTool
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.model.PaletteColor
import com.pindoustudio.app.model.PaperFormat
import com.pindoustudio.app.model.PhotoSlot
import com.pindoustudio.app.model.SampleEntry
import com.pindoustudio.app.model.ViewMode
import com.pindoustudio.app.ui.ai.AiPipelineDelegate
import com.pindoustudio.app.ui.i18n.AppStrings
import com.pindoustudio.app.ui.viewmodel.AppUpdateController
import com.pindoustudio.app.ui.viewmodel.ExternalImportController
import com.pindoustudio.app.ui.viewmodel.PatternEditorController
import com.pindoustudio.app.ui.viewmodel.PortfolioAndExportController
import com.pindoustudio.app.update.AppUpdater
import com.pindoustudio.app.update.UpdateManifest
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PindouUiState(
    val activeTab: MainTab = MainTab.CANVAS,
    val brand: BeadBrand = BeadBrand.MARD,
    val diameter: BeadDiameter = BeadDiameter.MM_26,
    val language: AppLanguage = AppLanguage.ZH,
    val paperFormat: PaperFormat = PaperFormat.A4,
    val viewMode: ViewMode = ViewMode.GRID,
    val drawTool: DrawTool = DrawTool.BRUSH,
    val brushCode: String = "H1",
    val highlightCode: String? = null,
    val showCodes: Boolean = true,
    val showGrid: Boolean = true,
    val pattern: BeadPattern,
    val bom: BomSummary,
    val samples: List<SampleEntry> = emptyList(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val lastTappedCoord: String = "轻点网格涂色 · 双指缩放拖拽",
    val isConverting: Boolean = false,
    val convertOriginalBmp: Bitmap? = null,
    val convertPreviewBmp: Bitmap? = null,
    val isConvertCropped: Boolean = false,
    val showConvertCropDialog: Boolean = false,
    val convertSuggestCrop: RectF? = null,
    val convertSourceName: String = "内置猫咪示例照片",
    val convertWorkTitle: String = "",
    val convertMode: ConvertMode = ConvertMode.PHOTO_FUSION,
    val convertStyle: ConvertStyle = ConvertStyle.PIXEL_ART_CEL,
    val ditherAtkinson: Boolean = false,
    val cylindricalBeads: Boolean = false,
    val targetWidth: Int = 40,
    val targetHeight: Int = 40,
    val lockConvertAspect: Boolean = true,
    val maxColors: Int = 32,
    val suppressGreenCast: Boolean = true,
    val smoothEyes: Boolean = true,
    val focusFace: Boolean = false,
    val addOutline: Boolean = false,
    val stripSecondaryBg: Boolean = false,
    val ironingHeat: Float = 0.72f,
    val mirrored: Boolean = false,
    val continuousDraw: Boolean = false,
    val showGuidedMode: Boolean = false,
    val guidedRow: Int = 0,
    val guidedRlePrompt: String = "",
    val integrityReport: IntegrityReport = IntegrityReport(emptySet(), emptySet(), 0),
    val highlightRisks: Boolean = false,
    val replaceTargetCode: String? = null,
    val substituteCandidates: List<Pair<PaletteColor, Double>> = emptyList(),
    val appVersionName: String = "1.0",
    val appVersionCode: Long = 1L,
    val isCheckingUpdate: Boolean = false,
    val hasAvailableUpdate: Boolean = false,
    val updateCheckStatusText: String? = null,
    val showAboutUpdateDialog: Boolean = false,
    val updateManifest: UpdateManifest? = null,
    val updateProgress: Float? = null,
    val downloadedApk: File? = null,
    val updateError: String? = null,
    val showUpdateDialog: Boolean = false,
    val portfolioWorks: List<PortfolioWork> = emptyList(),
    val portfolioStats: PortfolioStats,
    val showExternalImportDialog: Boolean = false,
    val externalImportOriginalBmp: Bitmap? = null,
    val externalImportSourceBmp: Bitmap? = null,
    val isExternalCropped: Boolean = false,
    val showExternalCropDialog: Boolean = false,
    val externalImportTitle: String = "",
    val externalImportHint: ExternalImportHint = ExternalImportHint.AUTO,
    val externalImportCustomW: Int? = null,
    val externalImportCustomH: Int? = null,
    val externalImportCraftColors: Int = 14,
    val externalImportMarkCompleted: Boolean = false,
    val externalImportResult: RecognitionResult? = null,
    val externalImportPreviewBmp: Bitmap? = null,
    val isRecognizingExternal: Boolean = false,
    val toastMessage: String? = null
)

class PindouViewModel(application: Application) : AndroidViewModel(application) {

    val paletteRepo = PaletteRepository(application)
    private val portfolioRepo = PortfolioRepository(application)
    private var lastConvertedPatternName: String? = null
    private var lastConvertedRefBmp: Bitmap? = null
    private var offlineConvertJob: Job? = null
    private var offlineConvertSeq: Long = 0L

    private val _uiState: MutableStateFlow<PindouUiState>
    val uiState: StateFlow<PindouUiState>
    private val _aiState: MutableStateFlow<AiStudioState>
    val aiState: StateFlow<AiStudioState>

    internal val ai: AiPipelineDelegate
    private val editorController: PatternEditorController
    private val portfolioExportController: PortfolioAndExportController
    private val externalImportController: ExternalImportController
    private val updateController: AppUpdateController

    init {
        val prefs = StudioPrefsStore.load(application)
        val samples = PindouJsonCodec.loadSamplesIndex(application)
        val firstPattern = if (samples.isNotEmpty()) {
            PindouJsonCodec.loadFromAsset(application, samples.first().file)
                .copy(name = samples.first().title.substringBefore(" · "))
        } else {
            BeadPattern("空白拼板", 40, 40, List(1600) { null })
        }
        val demoPhoto = runCatching {
            application.assets.open("samples/demo_cat.jpg").use { BitmapFactory.decodeStream(it) }
        }.getOrNull()

        val initialGrid = if (demoPhoto != null) {
            AiPromptBuilder.computeAspectGrid(demoPhoto.width, demoPhoto.height, 52)
        } else {
            52 to 52
        }

        val initialBom = paletteRepo.computeBom(firstPattern, prefs.brand, prefs.diameter)
        val initialIntegrity = BeadIntegrityAnalyzer.analyze(firstPattern)
        val initialRle = BeadIntegrityAnalyzer.buildRowRlePrompt(firstPattern, 0, prefs.brand, paletteRepo, false)
        val ver = AppUpdater.getCurrentVersion(application)
        val initialWorks = portfolioRepo.loadAll()
        val initialStats = portfolioRepo.computeStats(initialWorks)
        _aiState = MutableStateFlow(AiStudioState(route = prefs.route))
        aiState = _aiState.asStateFlow()
        _uiState = MutableStateFlow(
            PindouUiState(
                brand = prefs.brand,
                diameter = prefs.diameter,
                language = prefs.language,
                paperFormat = prefs.paperFormat,
                pattern = firstPattern,
                bom = initialBom,
                samples = samples,
                convertOriginalBmp = demoPhoto,
                convertPreviewBmp = demoPhoto,
                targetWidth = initialGrid.first,
                targetHeight = initialGrid.second,
                appVersionName = ver.versionName,
                appVersionCode = ver.versionCode,
                portfolioWorks = initialWorks,
                portfolioStats = initialStats,
                integrityReport = initialIntegrity,
                guidedRlePrompt = initialRle
            )
        )
        uiState = _uiState.asStateFlow()

        editorController = PatternEditorController(paletteRepo, _uiState, ::showToast)
        portfolioExportController = PortfolioAndExportController(
            app = application,
            scope = viewModelScope,
            paletteRepo = paletteRepo,
            portfolioRepo = portfolioRepo,
            uiState = _uiState,
            onToast = ::showToast,
            onApplyLoadedPattern = editorController::applyNewPattern,
            getRefBitmapIfMatching = { patName ->
                if (patName == lastConvertedPatternName) lastConvertedRefBmp else null
            }
        )
        externalImportController = ExternalImportController(
            app = application,
            scope = viewModelScope,
            paletteRepo = paletteRepo,
            portfolioRepo = portfolioRepo,
            uiState = _uiState,
            onToast = ::showToast,
            onCommitToCanvas = { pat, ref, msg ->
                lastConvertedPatternName = pat.name
                lastConvertedRefBmp = ref
                editorController.applyNewPattern(pat, msg)
            }
        )
        updateController = AppUpdateController(application, viewModelScope, _uiState, ::showToast)
        ai = AiPipelineDelegate(
            app = application,
            scope = viewModelScope,
            paletteRepo = paletteRepo,
            portfolioRepo = portfolioRepo,
            aiStateFlow = _aiState,
            onToast = ::showToast,
            onCommitToCanvas = { pat, ref, msg ->
                lastConvertedPatternName = pat.name
                lastConvertedRefBmp = ref
                editorController.applyNewPattern(pat, msg)
            }
        )
        ai.syncGridDimsFromSource(initialGrid.first, initialGrid.second)
        ai.syncLanguage(prefs.language)
        if (AppUpdater.isManifestConfigured()) {
            updateController.checkForUpdate(manual = false)
        }
    }

    private fun persistPrefs(onboarded: Boolean = true) {
        val st = _uiState.value
        StudioPrefsStore.save(
            getApplication(),
            StudioPrefs(onboarded, st.brand, st.diameter, st.language, st.paperFormat, _aiState.value.route)
        )
    }

    fun isOnboarded(): Boolean = StudioPrefsStore.load(getApplication()).onboarded

    fun applyOnboarding(brand: BeadBrand, diameter: BeadDiameter, lang: AppLanguage, paper: PaperFormat, route: ConvertPipelineRoute) {
        _uiState.update { st ->
            st.copy(
                brand = brand,
                diameter = diameter,
                language = lang,
                paperFormat = paper,
                bom = paletteRepo.computeBom(st.pattern, brand, diameter),
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, st.guidedRow, brand, paletteRepo, st.mirrored)
            )
        }
        ai.selectRoute(route)
        ai.syncLanguage(lang)
        persistPrefs(onboarded = true)
    }

    fun setPreferredRoute(route: ConvertPipelineRoute) {
        ai.selectRoute(route)
        persistPrefs()
    }

    fun selectTab(tab: MainTab) = _uiState.update { it.copy(activeTab = tab) }

    fun selectBrand(brand: BeadBrand) {
        _uiState.update { st ->
            val msg = if (st.language == AppLanguage.EN) "Brand: ${brand.localizedLabel(true)}" else "已切换为 ${brand.label}"
            st.copy(
                brand = brand,
                bom = paletteRepo.computeBom(st.pattern, brand, st.diameter),
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, st.guidedRow, brand, paletteRepo, st.mirrored),
                toastMessage = msg
            )
        }
        persistPrefs()
    }

    fun toggleLanguage() {
        var nextLang = AppLanguage.ZH
        _uiState.update { st ->
            nextLang = if (st.language == AppLanguage.ZH) AppLanguage.EN else AppLanguage.ZH
            st.copy(language = nextLang, toastMessage = AppStrings.langSwitchedToast(nextLang))
        }
        ai.syncLanguage(nextLang)
        persistPrefs()
    }

    fun togglePaperFormat() {
        _uiState.update { st ->
            val next = if (st.paperFormat == PaperFormat.A4) PaperFormat.LETTER else PaperFormat.A4
            st.copy(paperFormat = next, toastMessage = AppStrings.paperSwitchedToast(next, st.language == AppLanguage.EN))
        }
        persistPrefs()
    }

    fun selectDiameter(diameter: BeadDiameter) {
        _uiState.update { st -> st.copy(diameter = diameter, bom = paletteRepo.computeBom(st.pattern, st.brand, diameter)) }
        persistPrefs()
    }

    fun setIroningHeat(heat: Float) = _uiState.update { it.copy(ironingHeat = heat.coerceIn(0f, 1f)) }

    fun toggleCylindricalBeads() = _uiState.update { it.copy(cylindricalBeads = !it.cylindricalBeads) }

    fun toggleMirrored() {
        _uiState.update { st ->
            val nextMirror = !st.mirrored
            val isEn = st.language == AppLanguage.EN
            st.copy(
                mirrored = nextMirror,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, st.guidedRow, st.brand, paletteRepo, nextMirror),
                toastMessage = if (isEn) {
                    if (nextMirror) "Back-tape mirror ON" else "Front view restored"
                } else if (nextMirror) {
                    "已切换背面镜像模式（适配胶带反面拼法）"
                } else {
                    "已切回正面视角"
                }
            )
        }
    }

    fun toggleContinuousDraw() {
        _uiState.update { st ->
            val next = !st.continuousDraw
            st.copy(
                continuousDraw = next,
                toastMessage = if (next) "已开启单指滑动连涂/连擦（双指仍可缩放）" else "已切回浏览模式（单指拖拽平移）"
            )
        }
    }

    fun toggleGuidedMode() {
        _uiState.update { st ->
            val next = !st.showGuidedMode
            val row = st.guidedRow.coerceIn(0, (st.pattern.height - 1).coerceAtLeast(0))
            st.copy(
                showGuidedMode = next,
                guidedRow = row,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, row, st.brand, paletteRepo, st.mirrored)
            )
        }
    }

    fun stepGuidedRow(delta: Int) = editorController.stepGuidedRow(delta)
    fun toggleHighlightRisks() = editorController.toggleHighlightRisks()
    fun reinforceWeakBeads() = editorController.reinforceWeakBeads()
    fun openColorSubstituteDialog(mardCode: String) = editorController.openColorSubstituteDialog(mardCode)
    fun dismissColorSubstituteDialog() = editorController.dismissColorSubstituteDialog()
    fun replaceColorGlobally(fromMardCode: String, toMardCode: String) =
        editorController.replaceColorGlobally(fromMardCode, toMardCode)

    fun selectViewMode(mode: ViewMode) = _uiState.update { it.copy(viewMode = mode) }
    fun selectDrawTool(tool: DrawTool) = _uiState.update { it.copy(drawTool = tool) }
    fun selectBrushCode(code: String) = _uiState.update { it.copy(brushCode = code, drawTool = DrawTool.BRUSH) }

    fun toggleHighlightColor(mardCode: String) {
        _uiState.update { st ->
            val next = if (st.highlightCode == mardCode) null else mardCode
            st.copy(highlightCode = next, brushCode = mardCode)
        }
    }

    fun clearHighlight() = _uiState.update { it.copy(highlightCode = null) }
    fun toggleShowCodes() = _uiState.update { it.copy(showCodes = !it.showCodes) }
    fun toggleShowGrid() = _uiState.update { it.copy(showGrid = !it.showGrid) }

    fun loadSample(sample: SampleEntry) {
        val loaded = PindouJsonCodec.loadFromAsset(getApplication(), sample.file)
            .copy(name = sample.title.substringBefore(" · "))
        editorController.applyNewPattern(loaded, "已切换作品：${sample.title}")
    }

    fun createBlankPattern(w: Int, h: Int) {
        val blank = BeadPattern("新建空白板_${w}x${h}", w, h, List(w * h) { null })
        editorController.applyNewPattern(blank, "已新建 ${w}×${h} 空白拼板")
    }

    fun onStrokeCell(r: Int, c: Int, isStart: Boolean) = editorController.onStrokeCell(r, c, isStart)
    fun onCellTap(r: Int, c: Int) = editorController.onCellTap(r, c)
    fun undo() = editorController.undo()
    fun redo() = editorController.redo()

    private fun computeAspectGrid(bmpW: Int, bmpH: Int, longestEdge: Int): Pair<Int, Int> =
        AiPromptBuilder.computeAspectGrid(bmpW, bmpH, longestEdge)

    fun setConvertSourceUri(uri: Uri) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val (bmp, name) = withContext(Dispatchers.IO) {
                val decoded = ExternalBeadRecognizer.decodeBoundedBitmap(ctx, uri, maxSide = 2048)
                val cleanName = StudioPrefsStore.resolveCleanTitleFromUri(ctx, uri).ifBlank { "相册图片" }
                decoded to cleanName
            }
            if (bmp != null) {
                _uiState.update { st ->
                    val longest = maxOf(st.targetWidth, st.targetHeight)
                    val (gw, gh) = if (st.lockConvertAspect) computeAspectGrid(bmp.width, bmp.height, longest) else st.targetWidth to st.targetHeight
                    st.copy(
                        convertOriginalBmp = bmp,
                        convertPreviewBmp = bmp,
                        isConvertCropped = false,
                        showConvertCropDialog = true,
                        convertSourceName = name,
                        targetWidth = gw,
                        targetHeight = gh
                    )
                }
                val after = _uiState.value
                ai.syncGridDimsFromSource(after.targetWidth, after.targetHeight)
            } else {
                showToast("读取相册图片失败")
            }
        }
    }

    fun openConvertCropDialog() {
        val st = _uiState.value
        if (st.convertOriginalBmp == null && st.convertPreviewBmp == null) {
            showToast("请先选择一张图片")
            return
        }
        _uiState.update { it.copy(showConvertCropDialog = true, convertSuggestCrop = null) }
        // 后台检测脸框，预填建议框（未检出则从默认居中框开始）
        val bmp = st.convertPreviewBmp ?: st.convertOriginalBmp ?: return
        viewModelScope.launch {
            val suggest = withContext(Dispatchers.Default) {
                try {
                    AnimeFaceDetector.ensureLoaded(getApplication())
                    val faces = FaceLandmarkDetector.detectAllFaces(bmp, maxFaces = 1)
                    if (faces.isEmpty()) return@withContext null
                    val f = faces[0]
                    val bw = bmp.width.toFloat()
                    val bh = bmp.height.toFloat()
                    val mx = f.bbox.w * 0.35f
                    val my = f.bbox.h * 0.40f
                    val l = ((f.bbox.x - mx) / bw).coerceIn(0f, 1f)
                    val t = ((f.bbox.y - my) / bh).coerceIn(0f, 1f)
                    val r = ((f.bbox.x + f.bbox.w + mx) / bw).coerceIn(0f, 1f)
                    val b = ((f.bbox.y + f.bbox.h + my) / bh).coerceIn(0f, 1f)
                    if (r - l < 0.05f || b - t < 0.05f) null else RectF(l, t, r, b)
                } catch (_: Exception) {
                    null
                }
            }
            _uiState.update { it.copy(convertSuggestCrop = suggest) }
        }
    }

    fun dismissConvertCropDialog() = _uiState.update { it.copy(showConvertCropDialog = false) }

    fun applyConvertCrop(cropped: Bitmap) {
        _uiState.update { st ->
            val longest = maxOf(st.targetWidth, st.targetHeight)
            val (gw, gh) = if (st.lockConvertAspect) computeAspectGrid(cropped.width, cropped.height, longest) else st.targetWidth to st.targetHeight
            st.copy(
                convertPreviewBmp = cropped,
                isConvertCropped = true,
                showConvertCropDialog = false,
                targetWidth = gw,
                targetHeight = gh,
                toastMessage = "已框选 ${cropped.width}×${cropped.height} px · 匹配 ${gw}×${gh} 格"
            )
        }
        val after = _uiState.value
        ai.syncGridDimsFromSource(after.targetWidth, after.targetHeight)
    }

    fun resetConvertCropToOriginal() {
        _uiState.update { st ->
            val orig = st.convertOriginalBmp ?: st.convertPreviewBmp
            val longest = maxOf(st.targetWidth, st.targetHeight)
            val (gw, gh) = if (st.lockConvertAspect && orig != null) computeAspectGrid(orig.width, orig.height, longest) else st.targetWidth to st.targetHeight
            st.copy(
                convertPreviewBmp = orig,
                isConvertCropped = false,
                showConvertCropDialog = false,
                targetWidth = gw,
                targetHeight = gh,
                toastMessage = "已恢复原图范围"
            )
        }
        val after = _uiState.value
        ai.syncGridDimsFromSource(after.targetWidth, after.targetHeight)
    }

    fun selectLongestEdgePreset(edge: Int) {
        val edgeClamped = edge.coerceIn(16, 128)
        _uiState.update { st ->
            val bmp = st.convertPreviewBmp
            val (gw, gh) = when {
                st.lockConvertAspect && bmp != null -> computeAspectGrid(bmp.width, bmp.height, edgeClamped)
                st.lockConvertAspect -> computeAspectGrid(st.targetWidth, st.targetHeight, edgeClamped)
                else -> edgeClamped to edgeClamped
            }
            st.copy(targetWidth = gw, targetHeight = gh)
        }
        val after = _uiState.value
        ai.syncGridDimsFromSource(after.targetWidth, after.targetHeight)
    }

    fun toggleLockConvertAspect(locked: Boolean) {
        _uiState.update { st ->
            val bmp = st.convertPreviewBmp
            val (gw, gh) = if (locked && bmp != null) computeAspectGrid(bmp.width, bmp.height, maxOf(st.targetWidth, st.targetHeight)) else st.targetWidth to st.targetHeight
            st.copy(lockConvertAspect = locked, targetWidth = gw, targetHeight = gh)
        }
    }

    fun updateConvertWorkTitle(title: String) = _uiState.update { it.copy(convertWorkTitle = title) }

    fun updateConvertSettings(
        mode: ConvertMode = _uiState.value.convertMode,
        style: ConvertStyle = _uiState.value.convertStyle,
        width: Int = _uiState.value.targetWidth,
        height: Int = _uiState.value.targetHeight,
        lockAspect: Boolean = _uiState.value.lockConvertAspect,
        maxColors: Int = _uiState.value.maxColors,
        suppressGreenCast: Boolean = _uiState.value.suppressGreenCast,
        smoothEyes: Boolean = _uiState.value.smoothEyes,
        focusFace: Boolean = _uiState.value.focusFace,
        addOutline: Boolean = _uiState.value.addOutline,
        stripSecondaryBg: Boolean = _uiState.value.stripSecondaryBg,
        ditherAtkinson: Boolean = _uiState.value.ditherAtkinson
    ) {
        _uiState.update {
            it.copy(
                convertMode = mode,
                convertStyle = style,
                targetWidth = width.coerceIn(12, 128),
                targetHeight = height.coerceIn(12, 128),
                lockConvertAspect = lockAspect,
                maxColors = maxColors.coerceIn(4, 64),
                suppressGreenCast = suppressGreenCast,
                smoothEyes = smoothEyes,
                focusFace = focusFace,
                addOutline = addOutline,
                stripSecondaryBg = stripSecondaryBg,
                ditherAtkinson = ditherAtkinson
            )
        }
    }

    fun runOfflineConversion(debounceMs: Long = 0L) {
        val st = _uiState.value
        val src = st.convertPreviewBmp ?: run {
            showToast("请先选择一张图片")
            return
        }
        val outTitle = st.convertWorkTitle.trim().ifBlank { "我的拼豆画_${st.targetWidth}x${st.targetHeight}" }
        val mySeq = ++offlineConvertSeq
        _uiState.update { it.copy(isConverting = true) }
        offlineConvertJob?.cancel()
        offlineConvertJob = viewModelScope.launch {
            try {
                if (debounceMs > 0L) delay(debounceMs)
                val converted = withContext(Dispatchers.Default) {
                    // 预加载动漫/动物 YOLO 模型（懒加载，session 缓存，失败优雅降级）
                    AnimeFaceDetector.ensureLoaded(getApplication())
                    NativeBeadConverter.convert(
                        bitmap = src,
                        paletteRepo = paletteRepo,
                        name = outTitle,
                        mode = st.convertMode,
                        targetW = st.targetWidth,
                        targetH = st.targetHeight,
                        maxColors = st.maxColors,
                        suppressGreenCast = st.suppressGreenCast,
                        smoothEyes = st.smoothEyes,
                        focusFace = st.focusFace,
                        addOutline = st.addOutline,
                        stripSecondaryBg = st.stripSecondaryBg,
                        style = st.convertStyle,
                        ditherAtkinson = st.ditherAtkinson,
                        brand = st.brand
                    )
                }
                if (offlineConvertSeq == mySeq) {
                    lastConvertedPatternName = converted.name
                    lastConvertedRefBmp = src
                    editorController.applyNewPattern(converted, "已离线生成 ${converted.width}×${converted.height} 拼豆图纸")
                }
            } finally {
                if (offlineConvertSeq == mySeq) {
                    _uiState.update { it.copy(isConverting = false) }
                }
            }
        }
    }

    fun exportSheetPng() = portfolioExportController.exportSheetPng()
    fun exportBakedJpg() = portfolioExportController.exportBakedJpg()
    fun shareSheetPng() = portfolioExportController.shareSheetPng()
    fun exportCsv() = portfolioExportController.exportCsv()
    fun exportPindouJson() = portfolioExportController.exportPindouJson()
    fun export1To1Pdf() = portfolioExportController.export1To1Pdf()
    fun copyBomToClipboard() = portfolioExportController.copyBomToClipboard()

    fun checkForUpdate(manual: Boolean = true, overrideManifestUrl: String? = null) =
        updateController.checkForUpdate(manual, overrideManifestUrl)

    fun openAboutUpdateDialog() = updateController.openAboutDialog()
    fun dismissAboutUpdateDialog() = updateController.dismissAboutDialog()
    fun openGitHubRepo() = updateController.openGitHubRepo()
    fun copyGitHubRepoUrl() = updateController.copyGitHubRepoUrl()
    fun startUpdateDownload() = updateController.startUpdateDownload()
    fun installDownloadedApk() = updateController.installDownloadedApk()
    fun openFallbackUpdatePage() = updateController.openFallbackUpdatePage()
    fun dismissUpdateDialog() = updateController.dismissUpdateDialog()

    fun saveCurrentWorkToPortfolio() = portfolioExportController.saveCurrentWorkToPortfolio()
    fun attachPortfolioPhoto(workId: String, slot: PhotoSlot, uri: Uri) =
        portfolioExportController.attachPortfolioPhoto(workId, slot, uri)
    fun removePortfolioPhoto(workId: String, slot: PhotoSlot) =
        portfolioExportController.removePortfolioPhoto(workId, slot)

    fun renameCurrentPattern(newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        _uiState.update { st ->
            if (st.pattern.name == lastConvertedPatternName) {
                lastConvertedPatternName = clean
            }
            st.copy(pattern = st.pattern.copy(name = clean), toastMessage = "已重命名为《$clean》")
        }
    }

    fun renamePortfolioWork(workId: String, newTitle: String) =
        portfolioExportController.renamePortfolioWork(workId, newTitle)
    fun togglePortfolioCompleted(workId: String) =
        portfolioExportController.togglePortfolioCompleted(workId)
    fun deletePortfolioWork(workId: String) =
        portfolioExportController.deletePortfolioWork(workId)
    fun loadPortfolioWorkToCanvas(work: PortfolioWork) =
        portfolioExportController.loadPortfolioWorkToCanvas(work)

    fun openExternalImportDialog(hint: ExternalImportHint = ExternalImportHint.AUTO) =
        externalImportController.openDialog(hint)
    fun dismissExternalImportDialog() = externalImportController.dismissDialog()
    fun pickExternalImportUri(uri: Uri) = externalImportController.pickUri(uri)
    fun openExternalCropDialog() = externalImportController.openCropDialog()
    fun dismissExternalCropDialog() = externalImportController.dismissCropDialog()
    fun applyExternalCrop(cropped: Bitmap) = externalImportController.applyCrop(cropped)
    fun resetExternalCropToOriginal() = externalImportController.resetCropToOriginal()

    fun updateExternalImportOptions(
        title: String? = null,
        hint: ExternalImportHint? = null,
        customW: Int? = null,
        customH: Int? = null,
        clearCustomSize: Boolean = false,
        craftColors: Int? = null,
        markCompleted: Boolean? = null
    ) = externalImportController.updateOptions(title, hint, customW, customH, clearCustomSize, craftColors, markCompleted)

    fun saveRecognizedWorkToPortfolio() = externalImportController.saveToPortfolio()
    fun loadRecognizedWorkToCanvas() = externalImportController.loadToCanvas()

    fun clearToast() = _uiState.update { it.copy(toastMessage = null) }
    private fun showToast(msg: String) = _uiState.update { it.copy(toastMessage = msg) }

    fun searchPalette(series: String, query: String): List<PaletteColor> {
        val q = query.trim().uppercase()
        return paletteRepo.palette.filter { entry ->
            (series == "ALL" || entry.series == series) && (q.isEmpty() || entry.code.contains(q) ||
                entry.nameZh.uppercase().contains(q) || entry.nameEn.uppercase().contains(q) ||
                entry.brands.values.any { it.uppercase().contains(q) })
        }
    }
}
