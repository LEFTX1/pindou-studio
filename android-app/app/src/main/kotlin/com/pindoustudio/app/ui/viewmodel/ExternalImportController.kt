package com.pindoustudio.app.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.data.PortfolioRepository
import com.pindoustudio.app.data.StudioPrefsStore
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.ExternalBeadRecognizer
import com.pindoustudio.app.engine.ExternalImportHint
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.ui.PindouUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Manages external bead chart / pixel-art / finished craft photo import, crop state,
 * async background recognition, and commit to portfolio or active canvas.
 */
internal class ExternalImportController(
    private val app: Application,
    private val scope: CoroutineScope,
    private val paletteRepo: PaletteRepository,
    private val portfolioRepo: PortfolioRepository,
    private val uiState: MutableStateFlow<PindouUiState>,
    private val onToast: (String) -> Unit,
    private val onCommitToCanvas: (BeadPattern, Bitmap?, String) -> Unit
) {
    fun openDialog(hint: ExternalImportHint = ExternalImportHint.AUTO) {
        uiState.update { it.copy(showExternalImportDialog = true, externalImportHint = hint) }
    }

    fun dismissDialog() {
        uiState.update { it.copy(showExternalImportDialog = false) }
    }

    fun pickUri(uri: Uri) {
        scope.launch {
            val (bmp, fileName) = withContext(Dispatchers.IO) {
                val decoded = ExternalBeadRecognizer.decodeBoundedBitmap(app, uri, maxSide = 2048)
                val name = StudioPrefsStore.resolveCleanTitleFromUri(app, uri)
                decoded to name
            }
            if (bmp == null) {
                onToast("读取图片失败")
                return@launch
            }
            uiState.update {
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
            runRecognition()
        }
    }

    fun openCropDialog() {
        val st = uiState.value
        if (st.externalImportOriginalBmp == null && st.externalImportSourceBmp == null) {
            onToast("请先从相册选图")
            return
        }
        uiState.update { it.copy(showExternalCropDialog = true) }
    }

    fun dismissCropDialog() {
        uiState.update { it.copy(showExternalCropDialog = false) }
    }

    fun applyCrop(cropped: Bitmap) {
        uiState.update {
            it.copy(
                externalImportSourceBmp = cropped,
                isExternalCropped = true,
                showExternalCropDialog = false,
                externalImportCustomW = null,
                externalImportCustomH = null,
                isRecognizingExternal = true
            )
        }
        runRecognition()
    }

    fun resetCropToOriginal() {
        val st = uiState.value
        val orig = st.externalImportOriginalBmp ?: st.externalImportSourceBmp ?: return
        uiState.update {
            it.copy(
                externalImportSourceBmp = orig,
                isExternalCropped = false,
                showExternalCropDialog = false,
                externalImportCustomW = null,
                externalImportCustomH = null,
                isRecognizingExternal = true
            )
        }
        runRecognition()
    }

    fun updateOptions(
        title: String? = null,
        hint: ExternalImportHint? = null,
        customW: Int? = null,
        customH: Int? = null,
        clearCustomSize: Boolean = false,
        craftColors: Int? = null,
        markCompleted: Boolean? = null
    ) {
        val prev = uiState.value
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

        uiState.update {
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
            runRecognition()
        } else if (title != null && prev.externalImportResult != null) {
            val r = prev.externalImportResult
            uiState.update {
                it.copy(externalImportResult = r.copy(pattern = r.pattern.copy(name = nextTitle)))
            }
        }
    }

    private fun runRecognition() {
        val st = uiState.value
        val bmp = st.externalImportSourceBmp ?: return
        scope.launch {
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
            } else {
                result
            }
            uiState.update {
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

    fun saveToPortfolio() {
        val st = uiState.value
        val res = st.externalImportResult ?: return
        val srcBmp = st.externalImportSourceBmp ?: return
        val finalTitle = st.externalImportTitle.ifBlank { res.pattern.name }
        val finalPattern = res.pattern.copy(name = finalTitle)
        val isChart = res.detectedType == DetectedSourceType.EXTERNAL_CHART
        val markDone = st.externalImportMarkCompleted

        scope.launch {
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
            uiState.update {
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

    fun loadToCanvas() {
        val st = uiState.value
        val res = st.externalImportResult ?: return
        val finalTitle = st.externalImportTitle.ifBlank { res.pattern.name }
        val finalPattern = res.pattern.copy(name = finalTitle)
        val srcBmp = st.externalImportSourceBmp
        uiState.update { it.copy(showExternalImportDialog = false) }
        onCommitToCanvas(
            finalPattern,
            srcBmp,
            "已载入识别图纸《$finalTitle》(${finalPattern.width}×${finalPattern.height})"
        )
    }
}
