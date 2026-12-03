package com.pindoustudio.app.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.update.AppUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Handles in-app GitHub / domestic mirror OTA manifest checks, APK download with SHA-256 verification,
 * installation intents, and repository disclosure links.
 */
internal class AppUpdateController(
    private val app: Application,
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<PindouUiState>,
    private val onToast: (String) -> Unit
) {
    fun checkForUpdate(manual: Boolean = true, overrideManifestUrl: String? = null) {
        val st = uiState.value
        if (st.isCheckingUpdate) return
        val urls = if (!overrideManifestUrl.isNullOrBlank()) {
            listOf(overrideManifestUrl)
        } else {
            AppUpdater.DEFAULT_MANIFEST_URLS
        }
        if (overrideManifestUrl.isNullOrBlank() && !AppUpdater.isManifestConfigured(urls)) {
            if (manual) {
                onToast("当前 v${st.appVersionName} · 请先配置 AppUpdater 云端仓库地址即可启用自动推送更新")
            }
            return
        }
        uiState.update {
            it.copy(
                isCheckingUpdate = true,
                updateError = null,
                updateCheckStatusText = if (manual) "正在连接 GitHub / 国内镜像检测新版本…" else it.updateCheckStatusText
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { AppUpdater.fetchManifest(urls) }
            res.onSuccess { manifest ->
                val curVer = AppUpdater.getCurrentVersion(app).versionCode
                if (manifest.versionCode > curVer) {
                    val merged = manifest.buildMergedSummary(curVer)
                    val spanHint = if (merged.skippedCount > 1) {
                        "发现新版本 v${manifest.versionName}（含中间 ${merged.skippedCount} 个版本更新，一次直达）"
                    } else {
                        "发现新版本 v${manifest.versionName}"
                    }
                    uiState.update {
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
                    uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            hasAvailableUpdate = false,
                            updateCheckStatusText = "当前已是最新版本 v${st.appVersionName}（无需更新）"
                        )
                    }
                    if (manual) onToast("当前已是最新版本 v${st.appVersionName}")
                }
            }.onFailure { err ->
                val reason = err.message ?: "请检查网络"
                uiState.update {
                    it.copy(
                        isCheckingUpdate = false,
                        updateCheckStatusText = if (manual) "检测失败：$reason" else it.updateCheckStatusText
                    )
                }
                if (manual) onToast("检查更新失败：$reason")
            }
        }
    }

    fun openAboutDialog() {
        uiState.update { it.copy(showAboutUpdateDialog = true) }
    }

    fun dismissAboutDialog() {
        uiState.update { it.copy(showAboutUpdateDialog = false) }
    }

    fun openGitHubRepo() {
        val url = uiState.value.updateManifest?.repoUrl?.ifBlank { AppUpdater.GITHUB_REPO_URL }
            ?: AppUpdater.GITHUB_REPO_URL
        AppUpdater.openUrlInBrowser(app, url)
    }

    fun copyGitHubRepoUrl() {
        val url = uiState.value.updateManifest?.repoUrl?.ifBlank { AppUpdater.GITHUB_REPO_URL }
            ?: AppUpdater.GITHUB_REPO_URL
        val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("豆绘工坊 GitHub 仓库", url))
        onToast("已复制仓库地址：$url")
    }

    fun startUpdateDownload() {
        val st = uiState.value
        val manifest = st.updateManifest ?: return
        if (st.updateProgress != null && st.downloadedApk == null) return
        uiState.update { it.copy(updateProgress = 0f, updateError = null, downloadedApk = null) }
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                AppUpdater.downloadAndVerifyApk(app, manifest) { p ->
                    uiState.update { cur -> cur.copy(updateProgress = p) }
                }
            }
            res.onSuccess { apkFile ->
                uiState.update { it.copy(updateProgress = 1f, downloadedApk = apkFile, updateError = null) }
                installDownloadedApk()
            }.onFailure { err ->
                uiState.update {
                    it.copy(
                        updateProgress = null,
                        updateError = err.message ?: "镜像下载失败，建议使用下方浏览器备用下载"
                    )
                }
            }
        }
    }

    fun installDownloadedApk() {
        val apk = uiState.value.downloadedApk ?: return
        val started = AppUpdater.installApk(app, apk)
        if (!started) {
            onToast("请先开启「允许安装未知应用」权限后返回点击「立即安装」")
        }
    }

    fun openFallbackUpdatePage() {
        val url = uiState.value.updateManifest?.fallbackPageUrl ?: return
        AppUpdater.openFallbackDownloadPage(app, url)
    }

    fun dismissUpdateDialog() {
        val st = uiState.value
        if (st.updateManifest?.forceUpdate == true) return
        uiState.update { it.copy(showUpdateDialog = false) }
    }
}
