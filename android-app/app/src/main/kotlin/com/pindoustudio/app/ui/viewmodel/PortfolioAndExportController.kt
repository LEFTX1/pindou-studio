package com.pindoustudio.app.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.data.PortfolioRepository
import com.pindoustudio.app.data.PortfolioWork
import com.pindoustudio.app.export.AndroidSheetExporter
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.model.PhotoSlot
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.i18n.AppStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Coordinates pattern export actions (PNG, baked JPG, CSV, JSON, 1:1 printable PDF, BOM clipboard)
 * and Archive portfolio mutations with IO offloading.
 */
internal class PortfolioAndExportController(
    private val app: Application,
    private val scope: CoroutineScope,
    private val paletteRepo: PaletteRepository,
    private val portfolioRepo: PortfolioRepository,
    private val uiState: MutableStateFlow<PindouUiState>,
    private val onToast: (String) -> Unit,
    private val onApplyLoadedPattern: (BeadPattern, String) -> Unit,
    private val getRefBitmapIfMatching: (String) -> Bitmap?
) {
    private inline fun runIoExportAction(
        successPrefix: String,
        failurePrefix: String,
        crossinline block: () -> String
    ) {
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) { block() }
            }.onSuccess { path ->
                onToast("$successPrefix$path")
            }.onFailure { err ->
                onToast("$failurePrefix${err.message ?: "未知错误"}")
            }
        }
    }

    private inline fun runPortfolioMutation(
        toastMsg: String? = null,
        crossinline block: () -> List<PortfolioWork>
    ) {
        scope.launch {
            val updated = withContext(Dispatchers.IO) { block() }
            val stats = withContext(Dispatchers.Default) { portfolioRepo.computeStats(updated) }
            uiState.update {
                it.copy(
                    portfolioWorks = updated,
                    portfolioStats = stats,
                    toastMessage = toastMsg ?: it.toastMessage
                )
            }
        }
    }

    fun exportSheetPng() {
        val st = uiState.value
        runIoExportAction("已保存到系统相册：", "保存失败：") {
            AndroidSheetExporter.exportPngToGallery(app, st.pattern, paletteRepo, st.brand, st.diameter, st.language)
        }
    }

    fun exportBakedJpg() {
        val st = uiState.value
        runIoExportAction("已保存成品效果图到相册：", "保存失败：") {
            AndroidSheetExporter.exportBakedJpgToGallery(app, st.pattern, paletteRepo, st.diameter, st.language)
        }
    }

    fun shareSheetPng() {
        val st = uiState.value
        AndroidSheetExporter.sharePng(app, st.pattern, paletteRepo, st.brand, st.diameter, st.language)
    }

    fun exportCsv() {
        val st = uiState.value
        runIoExportAction("已保存到文件下载：", "导出失败：") {
            AndroidSheetExporter.exportCsvToDownloads(app, st.pattern, paletteRepo, st.brand, st.diameter, st.language)
        }
    }

    fun exportPindouJson() {
        val st = uiState.value
        runIoExportAction("已保存工程到下载：", "保存失败：") {
            AndroidSheetExporter.exportPindouJsonToDownloads(app, st.pattern, paletteRepo)
        }
    }

    fun export1To1Pdf() {
        val st = uiState.value
        runIoExportAction("已导出 1:1 物理打印垫板 PDF：", "PDF 导出失败：") {
            AndroidSheetExporter.export1To1PdfToDownloads(
                app, st.pattern, paletteRepo, st.brand, st.diameter, st.language, st.paperFormat
            )
        }
    }

    fun copyBomToClipboard() {
        val st = uiState.value
        val isEn = st.language == AppLanguage.EN
        val text = AppStrings.buildBomClipboardText(st.pattern.name, st.pattern.width, st.pattern.height, st.bom, isEn)
        val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Pindou BOM", text))
        onToast(
            if (isEn) "Copied ${st.brand.localizedLabel(true)} 9-brand BOM"
            else "已复制 ${st.brand.label} 采购清单（含 9 品牌对照）"
        )
    }

    fun saveCurrentWorkToPortfolio() {
        val st = uiState.value
        val refBmp = getRefBitmapIfMatching(st.pattern.name)
        scope.launch {
            val updated = withContext(Dispatchers.IO) {
                portfolioRepo.saveNewWork(st.pattern, st.diameter, paletteRepo, refBmp)
            }
            val stats = withContext(Dispatchers.Default) { portfolioRepo.computeStats(updated) }
            uiState.update {
                it.copy(
                    portfolioWorks = updated,
                    portfolioStats = stats,
                    activeTab = MainTab.ARCHIVE,
                    toastMessage = "已收录《${st.pattern.name}》到作品馆（可随时补传参考图或实物照）"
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
        scope.launch {
            val loaded = withContext(Dispatchers.IO) { portfolioRepo.loadPattern(work) }
            if (loaded != null) {
                onApplyLoadedPattern(loaded, "已从作品馆载入《${work.title}》")
            } else {
                onToast("载入图纸文件失败")
            }
        }
    }
}
