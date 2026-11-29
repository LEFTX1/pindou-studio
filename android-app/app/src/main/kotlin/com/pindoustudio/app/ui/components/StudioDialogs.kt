package com.pindoustudio.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.R
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.PindouViewModel
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.SageCompletion
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft
import com.pindoustudio.app.update.AppUpdater
import com.pindoustudio.app.update.UpdateManifest
import kotlin.math.roundToInt

@Composable
internal fun SamplesLibraryDialog(
    state: PindouUiState,
    viewModel: PindouViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CraftSurface,
        title = { Text("内置猫咪作品库 & 空白拼板", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.samples.forEach { sample ->
                    Card(
                        onClick = { onDismiss(); viewModel.loadSample(sample) },
                        colors = CardDefaults.cardColors(containerColor = ParchmentBg),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(sample.title, fontWeight = FontWeight.Bold, color = InkCharcoal)
                            Text(sample.subtitle, fontSize = 12.sp, color = InkMuted)
                        }
                    }
                }
                HorizontalDivider(color = HairlineBorder)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onDismiss(); viewModel.createBlankPattern(29, 29) },
                        modifier = Modifier.weight(1f)
                    ) { Text("空白 29×29") }
                    OutlinedButton(
                        onClick = { onDismiss(); viewModel.createBlankPattern(52, 52) },
                        modifier = Modifier.weight(1f)
                    ) { Text("空白 52×52") }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onDismiss(); viewModel.checkForUpdate(manual = true) },
                enabled = !state.isCheckingUpdate
            ) {
                Text(if (state.isCheckingUpdate) "检查更新中…" else "检查更新 v${state.appVersionName}")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )
}

@Composable
internal fun AboutUpdateDialog(
    state: PindouUiState,
    viewModel: PindouViewModel
) {
    AlertDialog(
        onDismissRequest = viewModel::dismissAboutUpdateDialog,
        containerColor = CraftSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_brand_logo),
                    contentDescription = "豆绘工坊 Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .border(1.dp, HairlineBorder, RoundedCornerShape(9.dp))
                )
                Column {
                    Text("豆绘工坊 v${state.appVersionName}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkCharcoal)
                    Text("免费开源 · 纯离线 · 零广告（Build ${state.appVersionCode}）", fontSize = 11.sp, color = InkMuted)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ParchmentBg),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("GitHub 开源仓库地址", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = InkCharcoal)
                        Text(
                            AppUpdater.GITHUB_REPO_URL,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TerracottaAccent,
                            modifier = Modifier.clickable { viewModel.openGitHubRepo() }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = viewModel::copyGitHubRepoUrl,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 6.dp)
                            ) { Text("复制地址", fontSize = 12.sp) }
                            OutlinedButton(
                                onClick = viewModel::openGitHubRepo,
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, TerracottaAccent),
                                contentPadding = PaddingValues(vertical = 6.dp)
                            ) { Text("打开 GitHub", fontSize = 12.sp, color = TerracottaAccent) }
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = ParchmentBg),
                    border = BorderStroke(1.dp, if (state.hasAvailableUpdate) TerracottaAccent else HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("云端版本检测（跨版本合并直达）", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = InkCharcoal)
                        Text(
                            "即使隔了多个版本才打开，点击检查更新也会一次性拉取最新版直装并保留全部本地作品。",
                            fontSize = 11.5.sp,
                            color = InkMuted
                        )
                        val statusText = state.updateCheckStatusText
                        if (!statusText.isNullOrBlank()) {
                            Text(
                                statusText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (state.hasAvailableUpdate) TerracottaAccent else SageCompletion
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = viewModel::dismissAboutUpdateDialog) { Text("关闭", color = InkMuted) }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.checkForUpdate(manual = true) },
                enabled = !state.isCheckingUpdate,
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
            ) {
                if (state.isCheckingUpdate) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = CraftSurface)
                    Spacer(Modifier.width(6.dp))
                    Text("正在检测…")
                } else {
                    Text(if (state.hasAvailableUpdate) "立即更新到最新版" else "检查更新", fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}

@Composable
internal fun UpdateDownloadDialog(
    state: PindouUiState,
    updManifest: UpdateManifest,
    viewModel: PindouViewModel
) {
    val mergedSummary = remember(updManifest, state.appVersionCode) {
        updManifest.buildMergedSummary(state.appVersionCode)
    }
    AlertDialog(
        onDismissRequest = viewModel::dismissUpdateDialog,
        containerColor = CraftSurface,
        title = { Text("发现新版本 v${updManifest.versionName}", fontWeight = FontWeight.Bold, color = InkCharcoal) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (mergedSummary.skippedCount > 1) {
                    Surface(
                        color = TerracottaSoft,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            "已为您合并跳过期间的 ${mergedSummary.skippedCount} 个版本，一次更新直达 v${updManifest.versionName}（保留作品数据）",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TerracottaAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(mergedSummary.mergedChangelog, fontSize = 13.sp, color = InkCharcoal)
                }
                Text(
                    "开源主页：${updManifest.repoUrl}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkMuted,
                    modifier = Modifier.clickable { viewModel.openGitHubRepo() }
                )
                val prog = state.updateProgress
                if (prog != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { prog.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = TerracottaAccent
                        )
                        Text(
                            if (state.downloadedApk != null) "校验通过，准备安装 (SHA-256 已验证)"
                            else "正在从国内高速节点下载… ${(prog * 100).roundToInt()}%",
                            fontSize = 11.5.sp,
                            color = InkMuted
                        )
                    }
                }
                if (!state.updateError.isNullOrBlank()) {
                    Text(state.updateError, fontSize = 12.sp, color = TerracottaAccent)
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (updManifest.fallbackPageUrl.isNotBlank()) {
                    TextButton(onClick = viewModel::openFallbackUpdatePage) {
                        Text("浏览器备用下载")
                    }
                }
                if (!updManifest.forceUpdate) {
                    TextButton(onClick = viewModel::dismissUpdateDialog) { Text("稍后") }
                }
            }
        },
        confirmButton = {
            when {
                state.downloadedApk != null -> {
                    Button(
                        onClick = viewModel::installDownloadedApk,
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
                    ) { Text("立即安装") }
                }
                state.updateProgress != null -> {
                    Button(onClick = {}, enabled = false) { Text("下载中…") }
                }
                else -> {
                    Button(
                        onClick = viewModel::startUpdateDownload,
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
                    ) { Text("立即更新") }
                }
            }
        }
    )
}

@Composable
internal fun RenameCurrentWorkDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draftTitle by remember(currentName) { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CraftSurface,
        title = { Text("重命名当前作品", fontWeight = FontWeight.Bold, color = InkCharcoal) },
        text = {
            OutlinedTextField(
                value = draftTitle,
                onValueChange = { draftTitle = it },
                label = { Text("作品名称") },
                placeholder = { Text("例如：蓝床单小白猫") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = InkMuted) }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draftTitle); onDismiss() },
                enabled = draftTitle.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
            ) { Text("保存") }
        }
    )
}

@Composable
internal fun ColorSubstituteDialog(
    targetCode: String,
    state: PindouUiState,
    viewModel: PindouViewModel
) {
    val targetColor = viewModel.paletteRepo.findByMardCode(targetCode)
    val targetLabel = viewModel.paletteRepo.translateCode(targetCode, state.brand)
    AlertDialog(
        onDismissRequest = viewModel::dismissColorSubstituteDialog,
        containerColor = CraftSurface,
        title = { Text("缺豆平替与全局换色", fontWeight = FontWeight.Bold, color = InkCharcoal) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(targetColor?.argb ?: android.graphics.Color.WHITE))
                            .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                    )
                    Text(
                        "原色：${state.brand.label} $targetLabel (${targetColor?.nameZh ?: targetCode})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkCharcoal
                    )
                }
                Text(
                    "基于 CIEDE2000 感知色差推荐最接近的可替代色号，点击即可将整幅图纸中的该色号一键替换（支持撤销）：",
                    fontSize = 12.sp,
                    color = InkMuted
                )
                if (state.substituteCandidates.isEmpty()) {
                    Text("暂无更多可替换的色号候选", fontSize = 12.sp, color = InkMuted)
                } else {
                    state.substituteCandidates.forEach { (cand, deltaE) ->
                        val candLabel = viewModel.paletteRepo.translateCode(cand.code, state.brand)
                        Card(
                            onClick = { viewModel.replaceColorGlobally(targetCode, cand.code) },
                            colors = CardDefaults.cardColors(containerColor = ParchmentBg),
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(cand.argb))
                                        .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${state.brand.label} $candLabel · ${cand.nameZh}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkCharcoal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "MARD ${cand.code} · 感知色差 ΔE = ${"%.1f".format(deltaE)}",
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                }
                                Text(
                                    "替换",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TerracottaAccent
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::dismissColorSubstituteDialog) {
                Text("关闭", color = InkMuted)
            }
        }
    )
}
