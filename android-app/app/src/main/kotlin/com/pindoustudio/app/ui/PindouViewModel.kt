package com.pindoustudio.app.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.ExternalBeadRecognizer
import com.pindoustudio.app.engine.ExternalImportHint
import com.pindoustudio.app.engine.IntegrityReport
import com.pindoustudio.app.engine.NativeBeadConverter
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.ai.AiStudioState
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.export.AndroidSheetExporter
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.BomSummary
import com.pindoustudio.app.model.ConvertMode
import com.pindoustudio.app.model.ConvertStyle
import com.pindoustudio.app.model.DrawTool
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.model.PaletteColor
import com.pindoustudio.app.model.PhotoSlot
import com.pindoustudio.app.model.SampleEntry
import com.pindoustudio.app.model.ViewMode
import com.pindoustudio.app.ui.ai.AiPipelineDelegate
import com.pindoustudio.app.update.AppUpdater
import com.pindoustudio.app.update.UpdateManifest
import kotlinx.coroutines.Dispatchers
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.PaperFormat
import com.pindoustudio.app.ui.i18n.AppStrings
import kotlin.math.roundToInt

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
    val convertSourceName: String = "内置猫咪示例照片",
    val convertWorkTitle: String = "",
    val convertMode: ConvertMode = ConvertMode.PHOTO_FUSION,
    val convertStyle: ConvertStyle = ConvertStyle.PIXEL_ART_CEL,
    val ditherAtkinson: Boolean = false,
    val cylindricalBeads: Boolean = false,
    val targetWidth: Int = 40,
    val targetHeight: Int = 40,
    val lockConvertAspect: Boolean = true,
    val maxColors: Int = 22,
    val suppressGreenCast: Boolean = true,
    val smoothEyes: Boolean = true,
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
    private val undoStack = ArrayDeque<List<String?>>()
    private val redoStack = ArrayDeque<List<String?>>()

    private val _uiState: MutableStateFlow<PindouUiState>
    val uiState: StateFlow<PindouUiState>
    private val _aiState: MutableStateFlow<AiStudioState>
    val aiState: StateFlow<AiStudioState>
    internal val ai: AiPipelineDelegate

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
                appVersionName = ver.versionName,
                appVersionCode = ver.versionCode,
                portfolioWorks = initialWorks,
                portfolioStats = initialStats,
                integrityReport = initialIntegrity,
                guidedRlePrompt = initialRle
            )
        )
        uiState = _uiState.asStateFlow()
        ai = AiPipelineDelegate(
            app = application,
            scope = viewModelScope,
            paletteRepo = paletteRepo,
            portfolioRepo = portfolioRepo,
            aiStateFlow = _aiState,
            onToast = { showToast(it) },
            onCommitToCanvas = { pat, ref, msg ->
                lastConvertedPatternName = pat.name
                lastConvertedRefBmp = ref
                applyNewPattern(pat, msg)
            }
        )
        if (AppUpdater.isManifestConfigured()) {
            checkForUpdate(manual = false)
        }
    }

    private fun persistPrefs(onboarded: Boolean = true) {
        val st = _uiState.value
        StudioPrefsStore.save(getApplication(), StudioPrefs(onboarded, st.brand, st.diameter, st.language, st.paperFormat, _aiState.value.route))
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
            st.copy(brand = brand, bom = paletteRepo.computeBom(st.pattern, brand, st.diameter), guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, st.guidedRow, brand, paletteRepo, st.mirrored), toastMessage = msg)
        }
        persistPrefs()
    }

    fun toggleLanguage() {
        _uiState.update { st -> val next = if (st.language == AppLanguage.ZH) AppLanguage.EN else AppLanguage.ZH; st.copy(language = next, toastMessage = AppStrings.langSwitchedToast(next)) }
        persistPrefs()
    }

    fun togglePaperFormat() {
        _uiState.update { st -> val next = if (st.paperFormat == PaperFormat.A4) PaperFormat.LETTER else PaperFormat.A4; st.copy(paperFormat = next, toastMessage = AppStrings.paperSwitchedToast(next, st.language == AppLanguage.EN)) }
        persistPrefs()
    }

    fun selectDiameter(diameter: BeadDiameter) {
        _uiState.update { st -> st.copy(diameter = diameter, bom = paletteRepo.computeBom(st.pattern, st.brand, diameter)) }
        persistPrefs()
    }

    fun setIroningHeat(heat: Float) {
        _uiState.update { it.copy(ironingHeat = heat.coerceIn(0f, 1f)) }
    }

    fun toggleCylindricalBeads() {
        _uiState.update { it.copy(cylindricalBeads = !it.cylindricalBeads) }
    }

    fun toggleMirrored() {
        _uiState.update { st ->
            val nextMirror = !st.mirrored
            val isEn = st.language == AppLanguage.EN
            st.copy(
                mirrored = nextMirror,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, st.guidedRow, st.brand, paletteRepo, nextMirror),
                toastMessage = if (isEn) (if (nextMirror) "Back-tape mirror ON" else "Front view restored") else if (nextMirror) "已切换背面镜像模式（适配胶带反面拼法）" else "已切回正面视角"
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

    fun stepGuidedRow(delta: Int) {
        _uiState.update { st ->
            val maxR = (st.pattern.height - 1).coerceAtLeast(0)
            val nextRow = (st.guidedRow + delta).coerceIn(0, maxR)
            st.copy(
                guidedRow = nextRow,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(st.pattern, nextRow, st.brand, paletteRepo, st.mirrored)
            )
        }
    }

    fun toggleHighlightRisks() {
        _uiState.update { st ->
            val next = !st.highlightRisks
            val cnt = st.integrityReport.riskCount
            st.copy(
                highlightRisks = next,
                toastMessage = if (next && cnt > 0) "已标红 $cnt 处易断连接点（建议加固后熨烫）" else if (next) "当前图纸结构稳固，无易断风险点" else null
            )
        }
    }

    fun reinforceWeakBeads() {
        val st = _uiState.value
        val (reinforced, added) = BeadIntegrityAnalyzer.reinforce(st.pattern, reinforceCode = "H2")
        if (added == 0) {
            showToast("当前结构稳固，无需额外补强")
            return
        }
        pushUndo(st.pattern.cells)
        val report = BeadIntegrityAnalyzer.analyze(reinforced)
        _uiState.update { cur ->
            cur.copy(
                pattern = reinforced,
                bom = paletteRepo.computeBom(reinforced, cur.brand, cur.diameter),
                integrityReport = report,
                highlightRisks = report.riskCount > 0,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(reinforced, cur.guidedRow, cur.brand, paletteRepo, cur.mirrored),
                toastMessage = "已用半透加固豆(H2)补强 $added 处易断斜角/细桥"
            )
        }
    }

    fun openColorSubstituteDialog(mardCode: String) {
        val subs = paletteRepo.findTopSubstitutes(mardCode, limit = 4, excludeGreenTraps = _uiState.value.suppressGreenCast)
        _uiState.update { it.copy(replaceTargetCode = mardCode, substituteCandidates = subs) }
    }

    fun dismissColorSubstituteDialog() {
        _uiState.update { it.copy(replaceTargetCode = null, substituteCandidates = emptyList()) }
    }

    fun replaceColorGlobally(fromMardCode: String, toMardCode: String) {
        val st = _uiState.value
        if (fromMardCode == toMardCode) return
        var replaced = 0
        val nextCells = st.pattern.cells.map { c ->
            if (c == fromMardCode) {
                replaced++
                toMardCode
            } else c
        }
        if (replaced == 0) {
            dismissColorSubstituteDialog()
            return
        }
        pushUndo(st.pattern.cells)
        val updated = st.pattern.withUpdatedCells(nextCells)
        val report = BeadIntegrityAnalyzer.analyze(updated)
        val fromDisp = paletteRepo.translateCode(fromMardCode, st.brand)
        val toDisp = paletteRepo.translateCode(toMardCode, st.brand)
        _uiState.update { cur ->
            cur.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, cur.brand, cur.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(updated, cur.guidedRow, cur.brand, paletteRepo, cur.mirrored),
                highlightCode = if (cur.highlightCode == fromMardCode) toMardCode else cur.highlightCode,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                replaceTargetCode = null,
                substituteCandidates = emptyList(),
                toastMessage = "已将全图 $replaced 颗 $fromDisp 全局替换为 $toDisp"
            )
        }
    }

    fun selectViewMode(mode: ViewMode) {
        _uiState.update { it.copy(viewMode = mode) }
    }

    fun selectDrawTool(tool: DrawTool) {
        _uiState.update { it.copy(drawTool = tool) }
    }

    fun selectBrushCode(code: String) {
        _uiState.update { it.copy(brushCode = code, drawTool = DrawTool.BRUSH) }
    }

    fun toggleHighlightColor(mardCode: String) {
        _uiState.update { st ->
            val next = if (st.highlightCode == mardCode) null else mardCode
            st.copy(highlightCode = next, brushCode = mardCode)
        }
    }

    fun clearHighlight() {
        _uiState.update { it.copy(highlightCode = null) }
    }

    fun toggleShowCodes() {
        _uiState.update { it.copy(showCodes = !it.showCodes) }
    }

    fun toggleShowGrid() {
        _uiState.update { it.copy(showGrid = !it.showGrid) }
    }

    fun loadSample(sample: SampleEntry) {
        val ctx = getApplication<Application>()
        val loaded = PindouJsonCodec.loadFromAsset(ctx, sample.file)
            .copy(name = sample.title.substringBefore(" · "))
        applyNewPattern(loaded, "已切换作品：${sample.title}")
    }

    fun createBlankPattern(w: Int, h: Int) {
        val blank = BeadPattern("新建空白板_${w}x${h}", w, h, List(w * h) { null })
        applyNewPattern(blank, "已新建 ${w}×${h} 空白拼板")
    }

    private fun applyNewPattern(pattern: BeadPattern, toast: String) {
        undoStack.clear()
        redoStack.clear()
        val report = BeadIntegrityAnalyzer.analyze(pattern)
        _uiState.update { st ->
            val safeRow = st.guidedRow.coerceIn(0, (pattern.height - 1).coerceAtLeast(0))
            st.copy(
                pattern = pattern,
                bom = paletteRepo.computeBom(pattern, st.brand, st.diameter),
                integrityReport = report,
                highlightRisks = false,
                highlightCode = null,
                canUndo = false,
                canRedo = false,
                guidedRow = safeRow,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(pattern, safeRow, st.brand, paletteRepo, st.mirrored),
                activeTab = MainTab.CANVAS,
                viewMode = ViewMode.GRID,
                toastMessage = toast
            )
        }
    }

    fun onStrokeCell(r: Int, c: Int, isStart: Boolean) {
        val st = _uiState.value
        val pat = st.pattern
        if (r !in 0 until pat.height || c !in 0 until pat.width) return
        val nextCode = when (st.drawTool) {
            DrawTool.BRUSH -> st.brushCode
            DrawTool.ERASER -> null
            else -> {
                if (isStart) onCellTap(r, c)
                return
            }
        }
        val idx = r * pat.width + c
        val isEn = st.language == AppLanguage.EN
        val disp = if (nextCode != null) "${st.brand.localizedLabel(isEn)} ${paletteRepo.translateCode(nextCode, st.brand)}" else (if (isEn) "Clear" else "清空")
        val coordLabel = "R${r + 1} C${c + 1} · ${if (isEn) "Drag" else "连涂"} $disp"
        if (pat.cells[idx] == nextCode) {
            _uiState.update { it.copy(lastTappedCoord = coordLabel) }
            return
        }
        if (isStart) pushUndo(pat.cells)
        val nextCells = pat.cells.toMutableList()
        nextCells[idx] = nextCode
        val updated = pat.withUpdatedCells(nextCells)
        val report = BeadIntegrityAnalyzer.analyze(updated)
        _uiState.update { cur ->
            cur.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, cur.brand, cur.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(updated, cur.guidedRow, cur.brand, paletteRepo, cur.mirrored),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                lastTappedCoord = coordLabel
            )
        }
    }

    fun onCellTap(r: Int, c: Int) {
        val st = _uiState.value
        val pat = st.pattern
        if (r !in 0 until pat.height || c !in 0 until pat.width) return

        val currentCode = pat.get(r, c)
        val isEn = st.language == AppLanguage.EN
        val entry = paletteRepo.findByMardCode(currentCode)
        val coordLabel = if (entry != null) {
            "R${r + 1} C${c + 1} · ${st.brand.localizedLabel(isEn)} ${entry.codeFor(st.brand)} (${entry.localizedName(isEn)})"
        } else {
            "R${r + 1} C${c + 1} · ${if (isEn) "Empty peg" else "空孔位"}"
        }

        when (st.drawTool) {
            DrawTool.EYEDROPPER -> {
                if (currentCode != null) {
                    val disp = paletteRepo.translateCode(currentCode, st.brand)
                    _uiState.update {
                        it.copy(
                            brushCode = currentCode,
                            drawTool = DrawTool.BRUSH,
                            lastTappedCoord = coordLabel,
                            toastMessage = if (isEn) "Picked ${st.brand.localizedLabel(true)} $disp" else "已吸取 ${st.brand.label} $disp"
                        )
                    }
                } else {
                    _uiState.update { it.copy(lastTappedCoord = coordLabel) }
                }
            }
            DrawTool.BRUSH -> applyCellMutation(r, c, st.brushCode, coordLabel)
            DrawTool.ERASER -> applyCellMutation(r, c, null, coordLabel)
            DrawTool.FILL -> applyFloodFill(r, c, st.brushCode, coordLabel)
        }
    }

    private fun applyCellMutation(r: Int, c: Int, nextCode: String?, coordLabel: String) {
        val st = _uiState.value
        val idx = r * st.pattern.width + c
        if (st.pattern.cells[idx] == nextCode) {
            _uiState.update { it.copy(lastTappedCoord = coordLabel) }
            return
        }
        pushUndo(st.pattern.cells)
        val nextCells = st.pattern.cells.toMutableList()
        nextCells[idx] = nextCode
        val updated = st.pattern.withUpdatedCells(nextCells)
        val report = BeadIntegrityAnalyzer.analyze(updated)
        _uiState.update {
            it.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, it.brand, it.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(updated, it.guidedRow, it.brand, paletteRepo, it.mirrored),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                lastTappedCoord = coordLabel
            )
        }
    }

    private fun applyFloodFill(startR: Int, startC: Int, replacement: String?, coordLabel: String) {
        val st = _uiState.value
        val w = st.pattern.width
        val h = st.pattern.height
        val target = st.pattern.get(startR, startC)
        if (target == replacement) return

        pushUndo(st.pattern.cells)
        val nextCells = st.pattern.cells.toMutableList()
        val visited = BooleanArray(w * h)
        val queue = ArrayDeque<Int>()
        val startIdx = startR * w + startC
        visited[startIdx] = true
        queue.addLast(startIdx)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            nextCells[cur] = replacement
            val r = cur / w
            val c = cur % w
            val nbrs = intArrayOf(
                if (r > 0) cur - w else -1,
                if (r + 1 < h) cur + w else -1,
                if (c > 0) cur - 1 else -1,
                if (c + 1 < w) cur + 1 else -1
            )
            for (n in nbrs) {
                if (n >= 0 && !visited[n] && nextCells[n] == target) {
                    visited[n] = true
                    queue.addLast(n)
                }
            }
        }
        val updated = st.pattern.withUpdatedCells(nextCells)
        val report = BeadIntegrityAnalyzer.analyze(updated)
        _uiState.update {
            it.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, it.brand, it.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(updated, it.guidedRow, it.brand, paletteRepo, it.mirrored),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                lastTappedCoord = coordLabel
            )
        }
    }

    private fun pushUndo(cells: List<String?>) {
        if (undoStack.size >= 40) undoStack.removeFirst()
        undoStack.addLast(cells)
        redoStack.clear()
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        val cur = _uiState.value
        redoStack.addLast(cur.pattern.cells)
        val updated = cur.pattern.withUpdatedCells(prev)
        val report = BeadIntegrityAnalyzer.analyze(updated)
        _uiState.update {
            it.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, it.brand, it.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(updated, it.guidedRow, it.brand, paletteRepo, it.mirrored),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        val cur = _uiState.value
        undoStack.addLast(cur.pattern.cells)
        val updated = cur.pattern.withUpdatedCells(next)
        val report = BeadIntegrityAnalyzer.analyze(updated)
        _uiState.update {
            it.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, it.brand, it.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(updated, it.guidedRow, it.brand, paletteRepo, it.mirrored),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
    }

    private fun computeAspectGrid(bmpW: Int, bmpH: Int, longestEdge: Int): Pair<Int, Int> {
        val edge = longestEdge.coerceIn(16, 128)
        val w = bmpW.coerceAtLeast(1)
        val h = bmpH.coerceAtLeast(1)
        return if (w >= h) {
            edge to (edge * h.toFloat() / w).roundToInt().coerceIn(12, 128)
        } else {
            (edge * w.toFloat() / h).roundToInt().coerceIn(12, 128) to edge
        }
    }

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
                    val (gw, gh) = if (st.lockConvertAspect) {
                        computeAspectGrid(bmp.width, bmp.height, longest)
                    } else st.targetWidth to st.targetHeight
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
        _uiState.update { it.copy(showConvertCropDialog = true) }
    }

    fun dismissConvertCropDialog() {
        _uiState.update { it.copy(showConvertCropDialog = false) }
    }

    fun applyConvertCrop(cropped: Bitmap) {
        _uiState.update { st ->
            val longest = maxOf(st.targetWidth, st.targetHeight)
            val (gw, gh) = if (st.lockConvertAspect) {
                computeAspectGrid(cropped.width, cropped.height, longest)
            } else st.targetWidth to st.targetHeight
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
            val (gw, gh) = if (st.lockConvertAspect && orig != null) {
                computeAspectGrid(orig.width, orig.height, longest)
            } else st.targetWidth to st.targetHeight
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
        _uiState.update { st ->
            val bmp = st.convertPreviewBmp
            val (gw, gh) = if (st.lockConvertAspect && bmp != null) {
                computeAspectGrid(bmp.width, bmp.height, edge)
            } else edge.coerceIn(12, 128) to edge.coerceIn(12, 128)
            st.copy(targetWidth = gw, targetHeight = gh)
        }
        val after = _uiState.value
        ai.syncGridDimsFromSource(after.targetWidth, after.targetHeight)
    }

    fun toggleLockConvertAspect(locked: Boolean) {
        _uiState.update { st ->
            val bmp = st.convertPreviewBmp
            val (gw, gh) = if (locked && bmp != null) {
                computeAspectGrid(bmp.width, bmp.height, maxOf(st.targetWidth, st.targetHeight))
            } else st.targetWidth to st.targetHeight
            st.copy(lockConvertAspect = locked, targetWidth = gw, targetHeight = gh)
        }
    }

    fun updateConvertWorkTitle(title: String) {
        _uiState.update { it.copy(convertWorkTitle = title) }
    }

    fun updateConvertSettings(
        mode: ConvertMode = _uiState.value.convertMode,
        style: ConvertStyle = _uiState.value.convertStyle,
        width: Int = _uiState.value.targetWidth,
        height: Int = _uiState.value.targetHeight,
        lockAspect: Boolean = _uiState.value.lockConvertAspect,
        maxColors: Int = _uiState.value.maxColors,
        suppressGreenCast: Boolean = _uiState.value.suppressGreenCast,
        smoothEyes: Boolean = _uiState.value.smoothEyes,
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
                maxColors = maxColors.coerceIn(4, 32),
                suppressGreenCast = suppressGreenCast,
                smoothEyes = smoothEyes,
                addOutline = addOutline,
                stripSecondaryBg = stripSecondaryBg,
                ditherAtkinson = ditherAtkinson
            )
        }
    }

    fun runOfflineConversion() {
        val st = _uiState.value
        val src = st.convertPreviewBmp ?: run {
            showToast("请先选择一张图片")
            return
        }
        val outTitle = st.convertWorkTitle.trim().ifBlank { "我的拼豆画_${st.targetWidth}x${st.targetHeight}" }
        _uiState.update { it.copy(isConverting = true) }
        viewModelScope.launch {
            val converted = withContext(Dispatchers.Default) {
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
                    addOutline = st.addOutline,
                    stripSecondaryBg = st.stripSecondaryBg,
                    style = st.convertStyle,
                    ditherAtkinson = st.ditherAtkinson,
                    brand = st.brand
                )
            }
            _uiState.update { it.copy(isConverting = false) }
            lastConvertedPatternName = converted.name
            lastConvertedRefBmp = src
            applyNewPattern(converted, "已离线生成 ${converted.width}×${converted.height} 拼豆图纸")
        }
    }

    private inline fun runIoExportAction(
        successPrefix: String,
        failurePrefix: String,
        crossinline block: () -> String
    ) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { block() }
            }.onSuccess { path ->
                showToast("$successPrefix$path")
            }.onFailure { err ->
                showToast("$failurePrefix${err.message ?: "未知错误"}")
            }
        }
    }

    fun exportSheetPng() {
        val st = _uiState.value
        runIoExportAction("已保存到系统相册：", "保存失败：") {
            AndroidSheetExporter.exportPngToGallery(getApplication(), st.pattern, paletteRepo, st.brand, st.diameter, st.language)
        }
    }

    fun exportBakedJpg() {
        val st = _uiState.value
        runIoExportAction("已保存成品效果图到相册：", "保存失败：") {
            AndroidSheetExporter.exportBakedJpgToGallery(getApplication(), st.pattern, paletteRepo, st.diameter, st.language)
        }
    }

    fun shareSheetPng() {
        val st = _uiState.value
        AndroidSheetExporter.sharePng(getApplication(), st.pattern, paletteRepo, st.brand, st.diameter, st.language)
    }

    fun exportCsv() {
        val st = _uiState.value
        runIoExportAction("已保存到文件下载：", "导出失败：") {
            AndroidSheetExporter.exportCsvToDownloads(getApplication(), st.pattern, paletteRepo, st.brand, st.diameter, st.language)
        }
    }

    fun exportPindouJson() {
        val st = _uiState.value
        runIoExportAction("已保存工程到下载：", "保存失败：") {
            AndroidSheetExporter.exportPindouJsonToDownloads(getApplication(), st.pattern, paletteRepo)
        }
    }

    fun export1To1Pdf() {
        val st = _uiState.value
        runIoExportAction("已导出 1:1 物理打印垫板 PDF：", "PDF 导出失败：") {
            AndroidSheetExporter.export1To1PdfToDownloads(
                getApplication(), st.pattern, paletteRepo, st.brand, st.diameter, st.language, st.paperFormat
            )
        }
    }

    fun copyBomToClipboard() {
        val st = _uiState.value
        val isEn = st.language == AppLanguage.EN
        val text = AppStrings.buildBomClipboardText(st.pattern.name, st.pattern.width, st.pattern.height, st.bom, isEn)
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Pindou BOM", text))
        showToast(if (isEn) "Copied ${st.brand.localizedLabel(true)} 9-brand BOM" else "已复制 ${st.brand.label} 采购清单（含 9 品牌对照）")
    }

    fun checkForUpdate(manual: Boolean = true, overrideManifestUrl: String? = null) {
        val st = _uiState.value
        if (st.isCheckingUpdate) return
        val urls = if (!overrideManifestUrl.isNullOrBlank()) {
            listOf(overrideManifestUrl)
        } else {
            AppUpdater.DEFAULT_MANIFEST_URLS
        }
        if (overrideManifestUrl.isNullOrBlank() && !AppUpdater.isManifestConfigured(urls)) {
            if (manual) {
                showToast("当前 v${st.appVersionName} · 请先配置 AppUpdater 云端仓库地址即可启用自动推送更新")
            }
            return
        }
        _uiState.update {
            it.copy(
                isCheckingUpdate = true,
                updateError = null,
                updateCheckStatusText = if (manual) "正在连接 GitHub / 国内镜像检测新版本…" else it.updateCheckStatusText
            )
        }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) { AppUpdater.fetchManifest(urls) }
            res.onSuccess { manifest ->
                val curVer = AppUpdater.getCurrentVersion(getApplication()).versionCode
                if (manifest.versionCode > curVer) {
                    val merged = manifest.buildMergedSummary(curVer)
                    val spanHint = if (merged.skippedCount > 1) {
                        "发现新版本 v${manifest.versionName}（含中间 ${merged.skippedCount} 个版本更新，一次直达）"
                    } else {
                        "发现新版本 v${manifest.versionName}"
                    }
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            hasAvailableUpdate = true,
                            updateCheckStatusText = spanHint,
                            updateManifest = manifest,
                            downloadedApk = null,
                            updateProgress = null,
                            updateError = null,
                            showAboutUpdateDialog = if (manual) false else it.showAboutUpdateDialog,
                            showUpdateDialog = manual || manifest.forceUpdate
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            hasAvailableUpdate = false,
                            updateCheckStatusText = "当前已是最新版本 v${st.appVersionName}（无需更新）"
                        )
                    }
                    if (manual) showToast("当前已是最新版本 v${st.appVersionName}")
                }
            }.onFailure { err ->
                val reason = err.message ?: "请检查网络"
                _uiState.update {
                    it.copy(
                        isCheckingUpdate = false,
                        updateCheckStatusText = if (manual) "检测失败：$reason" else it.updateCheckStatusText
                    )
                }
                if (manual) showToast("检查更新失败：$reason")
            }
        }
    }

    fun openAboutUpdateDialog() {
        _uiState.update { it.copy(showAboutUpdateDialog = true) }
    }

    fun dismissAboutUpdateDialog() {
        _uiState.update { it.copy(showAboutUpdateDialog = false) }
    }

    fun openGitHubRepo() {
        val url = _uiState.value.updateManifest?.repoUrl?.ifBlank { AppUpdater.GITHUB_REPO_URL }
            ?: AppUpdater.GITHUB_REPO_URL
        AppUpdater.openUrlInBrowser(getApplication(), url)
    }

    fun copyGitHubRepoUrl() {
        val url = _uiState.value.updateManifest?.repoUrl?.ifBlank { AppUpdater.GITHUB_REPO_URL }
            ?: AppUpdater.GITHUB_REPO_URL
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("豆绘工坊 GitHub 仓库", url))
        showToast("已复制仓库地址：$url")
    }

    fun startUpdateDownload() {
        val st = _uiState.value
        val manifest = st.updateManifest ?: return
        if (st.updateProgress != null && st.downloadedApk == null) return
        _uiState.update { it.copy(updateProgress = 0f, updateError = null, downloadedApk = null) }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                AppUpdater.downloadAndVerifyApk(getApplication(), manifest) { p ->
                    _uiState.update { cur -> cur.copy(updateProgress = p) }
                }
            }
            res.onSuccess { apkFile ->
                _uiState.update { it.copy(updateProgress = 1f, downloadedApk = apkFile, updateError = null) }
                installDownloadedApk()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateProgress = null,
                        updateError = err.message ?: "镜像下载失败，建议使用下方浏览器备用下载"
                    )
                }
            }
        }
    }

    fun installDownloadedApk() {
        val apk = _uiState.value.downloadedApk ?: return
        val started = AppUpdater.installApk(getApplication(), apk)
        if (!started) {
            showToast("请先开启「允许安装未知应用」权限后返回点击「立即安装」")
        }
    }

    fun openFallbackUpdatePage() {
        val url = _uiState.value.updateManifest?.fallbackPageUrl ?: return
        AppUpdater.openFallbackDownloadPage(getApplication(), url)
    }

    fun dismissUpdateDialog() {
        val st = _uiState.value
        if (st.updateManifest?.forceUpdate == true) return
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun saveCurrentWorkToPortfolio() {
        val st = _uiState.value
        val refBmp = if (st.pattern.name == lastConvertedPatternName) lastConvertedRefBmp else null
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) {
                portfolioRepo.saveNewWork(st.pattern, st.diameter, paletteRepo, refBmp)
            }
            val stats = withContext(Dispatchers.Default) { portfolioRepo.computeStats(updated) }
            _uiState.update {
                it.copy(
                    portfolioWorks = updated,
                    portfolioStats = stats,
                    activeTab = MainTab.ARCHIVE,
                    toastMessage = "已收录《${st.pattern.name}》到作品馆（可随时补传参考图或实物照）"
                )
            }
        }
    }

    private inline fun runPortfolioMutation(
        toastMsg: String? = null,
        crossinline block: () -> List<PortfolioWork>
    ) {
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) { block() }
            val stats = withContext(Dispatchers.Default) { portfolioRepo.computeStats(updated) }
            _uiState.update {
                it.copy(
                    portfolioWorks = updated,
                    portfolioStats = stats,
                    toastMessage = toastMsg ?: it.toastMessage
                )
            }
        }
    }

    fun attachPortfolioPhoto(workId: String, slot: PhotoSlot, uri: Uri) {
        runPortfolioMutation(toastMsg = "已更新「${slot.label}」照片") {
            portfolioRepo.attachPhotoFromUri(workId, slot, uri)
        }
    }

    fun removePortfolioPhoto(workId: String, slot: PhotoSlot) {
        runPortfolioMutation {
            portfolioRepo.removePhotoSlot(workId, slot)
        }
    }

    fun renameCurrentPattern(newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        _uiState.update { st ->
            if (st.pattern.name == lastConvertedPatternName) {
                lastConvertedPatternName = clean
            }
            st.copy(
                pattern = st.pattern.copy(name = clean),
                toastMessage = "已重命名为《$clean》"
            )
        }
    }

    fun renamePortfolioWork(workId: String, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        runPortfolioMutation(toastMsg = "已重命名为《$clean》") {
            portfolioRepo.renameWork(workId, clean)
        }
    }

    fun togglePortfolioCompleted(workId: String) {
        runPortfolioMutation {
            portfolioRepo.toggleCompleted(workId)
        }
    }

    fun deletePortfolioWork(workId: String) {
        runPortfolioMutation(toastMsg = "已从作品馆移除") {
            portfolioRepo.deleteWork(workId)
        }
    }

    fun loadPortfolioWorkToCanvas(work: PortfolioWork) {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { portfolioRepo.loadPattern(work) }
            if (loaded != null) {
                applyNewPattern(loaded, "已从作品馆载入《${work.title}》")
            } else {
                showToast("载入图纸文件失败")
            }
        }
    }

    fun openExternalImportDialog(hint: ExternalImportHint = ExternalImportHint.AUTO) {
        _uiState.update { it.copy(showExternalImportDialog = true, externalImportHint = hint) }
    }

    fun dismissExternalImportDialog() {
        _uiState.update { it.copy(showExternalImportDialog = false) }
    }

    fun pickExternalImportUri(uri: Uri) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val (bmp, fileName) = withContext(Dispatchers.IO) {
                val decoded = ExternalBeadRecognizer.decodeBoundedBitmap(ctx, uri, maxSide = 2048)
                val name = StudioPrefsStore.resolveCleanTitleFromUri(ctx, uri)
                decoded to name
            }
            if (bmp == null) {
                showToast("读取图片失败")
                return@launch
            }
            _uiState.update {
                it.copy(
                    externalImportOriginalBmp = bmp,
                    externalImportSourceBmp = bmp,
                    isExternalCropped = false,
                    showExternalCropDialog = false,
                    externalImportTitle = fileName,
                    externalImportCustomW = null,
                    externalImportCustomH = null,
                    externalImportResult = null,
                    externalImportPreviewBmp = null,
                    isRecognizingExternal = true
                )
            }
            runExternalRecognition()
        }
    }

    fun openExternalCropDialog() {
        val st = _uiState.value
        if (st.externalImportOriginalBmp == null && st.externalImportSourceBmp == null) {
            showToast("请先从相册选图")
            return
        }
        _uiState.update { it.copy(showExternalCropDialog = true) }
    }

    fun dismissExternalCropDialog() {
        _uiState.update { it.copy(showExternalCropDialog = false) }
    }

    fun applyExternalCrop(cropped: Bitmap) {
        _uiState.update {
            it.copy(
                externalImportSourceBmp = cropped,
                isExternalCropped = true,
                showExternalCropDialog = false,
                externalImportCustomW = null,
                externalImportCustomH = null,
                isRecognizingExternal = true
            )
        }
        runExternalRecognition()
    }

    fun resetExternalCropToOriginal() {
        val st = _uiState.value
        val orig = st.externalImportOriginalBmp ?: st.externalImportSourceBmp ?: return
        _uiState.update {
            it.copy(
                externalImportSourceBmp = orig,
                isExternalCropped = false,
                showExternalCropDialog = false,
                externalImportCustomW = null,
                externalImportCustomH = null,
                isRecognizingExternal = true
            )
        }
        runExternalRecognition()
    }

    fun updateExternalImportOptions(
        title: String? = null,
        hint: ExternalImportHint? = null,
        customW: Int? = null,
        customH: Int? = null,
        clearCustomSize: Boolean = false,
        craftColors: Int? = null,
        markCompleted: Boolean? = null
    ) {
        val prev = _uiState.value
        val nextW = if (clearCustomSize) null else (customW ?: prev.externalImportCustomW)
        val nextH = if (clearCustomSize) null else (customH ?: prev.externalImportCustomH)
        val nextHint = hint ?: prev.externalImportHint
        val nextCap = craftColors ?: prev.externalImportCraftColors
        val nextTitle = title ?: prev.externalImportTitle
        val nextDone = markCompleted ?: prev.externalImportMarkCompleted
        val needReRun = (nextHint != prev.externalImportHint ||
            nextW != prev.externalImportCustomW ||
            nextH != prev.externalImportCustomH ||
            nextCap != prev.externalImportCraftColors) && prev.externalImportSourceBmp != null

        _uiState.update {
            it.copy(
                externalImportTitle = nextTitle,
                externalImportHint = nextHint,
                externalImportCustomW = nextW,
                externalImportCustomH = nextH,
                externalImportCraftColors = nextCap,
                externalImportMarkCompleted = nextDone,
                isRecognizingExternal = if (needReRun) true else it.isRecognizingExternal
            )
        }
        if (needReRun) {
            runExternalRecognition()
        } else if (title != null && prev.externalImportResult != null) {
            val r = prev.externalImportResult
            _uiState.update {
                it.copy(externalImportResult = r.copy(pattern = r.pattern.copy(name = nextTitle)))
            }
        }
    }

    private fun runExternalRecognition() {
        val st = _uiState.value
        val bmp = st.externalImportSourceBmp ?: return
        viewModelScope.launch {
            val (result, prevBmp) = withContext(Dispatchers.Default) {
                val r = ExternalBeadRecognizer.recognize(
                    bitmap = bmp,
                    paletteRepo = paletteRepo,
                    title = st.externalImportTitle.ifBlank { "导入拼豆作品" },
                    hint = st.externalImportHint,
                    overrideWidth = st.externalImportCustomW,
                    overrideHeight = st.externalImportCustomH,
                    craftMaxColors = st.externalImportCraftColors
                )
                val p = portfolioRepo.renderPatternPreviewBitmap(r.pattern, paletteRepo, maxSide = 520)
                r to p
            }
            val friendlyTitle = st.externalImportTitle.ifBlank {
                val tag = when (result.detectedType) {
                    DetectedSourceType.EXTERNAL_CHART -> "导入图纸"
                    DetectedSourceType.PIXEL_ART_ALIGNED -> "像素画对齐"
                    else -> "实拍成品"
                }
                "$tag ${result.pattern.width}×${result.pattern.height}"
            }
            val finalRes = if (result.pattern.name != friendlyTitle) {
                result.copy(pattern = result.pattern.copy(name = friendlyTitle))
            } else result
            _uiState.update {
                it.copy(
                    externalImportTitle = friendlyTitle,
                    externalImportResult = finalRes,
                    externalImportPreviewBmp = prevBmp,
                    externalImportMarkCompleted = result.markCompletedByDefault,
                    isRecognizingExternal = false
                )
            }
        }
    }

    fun saveRecognizedWorkToPortfolio() {
        val st = _uiState.value
        val res = st.externalImportResult ?: return
        val srcBmp = st.externalImportSourceBmp ?: return
        val finalTitle = st.externalImportTitle.ifBlank { res.pattern.name }
        val finalPattern = res.pattern.copy(name = finalTitle)
        val isChart = res.detectedType == DetectedSourceType.EXTERNAL_CHART
        val markDone = st.externalImportMarkCompleted

        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) {
                portfolioRepo.saveNewWork(
                    pattern = finalPattern,
                    diameter = st.diameter,
                    paletteRepo = paletteRepo,
                    refBitmap = if (isChart) srcBmp else null,
                    ironedBitmap = if (!isChart) srcBmp else null,
                    markCompleted = markDone
                )
            }
            val stats = withContext(Dispatchers.Default) { portfolioRepo.computeStats(updated) }
            _uiState.update {
                it.copy(
                    portfolioWorks = updated,
                    portfolioStats = stats,
                    showExternalImportDialog = false,
                    activeTab = MainTab.ARCHIVE,
                    toastMessage = "已智能识别并收录《$finalTitle》(${finalPattern.width}×${finalPattern.height})"
                )
            }
        }
    }

    fun loadRecognizedWorkToCanvas() {
        val st = _uiState.value
        val res = st.externalImportResult ?: return
        val finalTitle = st.externalImportTitle.ifBlank { res.pattern.name }
        val finalPattern = res.pattern.copy(name = finalTitle)
        lastConvertedPatternName = finalPattern.name
        lastConvertedRefBmp = st.externalImportSourceBmp
        _uiState.update { it.copy(showExternalImportDialog = false) }
        applyNewPattern(finalPattern, "已载入识别图纸《$finalTitle》(${finalPattern.width}×${finalPattern.height})")
    }

    fun clearToast() { _uiState.update { it.copy(toastMessage = null) } }

    private fun showToast(msg: String) { _uiState.update { it.copy(toastMessage = msg) } }

    fun searchPalette(series: String, query: String): List<PaletteColor> {
        val q = query.trim().uppercase()
        return paletteRepo.palette.filter { entry ->
            (series == "ALL" || entry.series == series) && (q.isEmpty() || entry.code.contains(q) ||
                entry.nameZh.uppercase().contains(q) || entry.nameEn.uppercase().contains(q) ||
                entry.brands.values.any { it.uppercase().contains(q) })
        }
    }
}
