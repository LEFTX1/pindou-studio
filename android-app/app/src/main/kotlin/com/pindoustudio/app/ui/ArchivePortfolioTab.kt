package com.pindoustudio.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.data.PortfolioWork
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.PhotoSlot
import com.pindoustudio.app.ui.portfolio.CraftStatsDashboardCard
import com.pindoustudio.app.ui.portfolio.PhotoSlotLightboxDialog
import com.pindoustudio.app.ui.portfolio.PortfolioWorkCard
import com.pindoustudio.app.ui.portfolio.RenameWorkDialog
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.SageCompletion
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.update.AppUpdater

/** Portfolio tab coordinating stats dashboard, work archive list, slot photo lightbox, and app updates. */
@Composable
fun ArchivePortfolioTab(
    state: PindouUiState,
    viewModel: PindouViewModel
) {
    var pendingPickTarget by remember { mutableStateOf<Pair<String, PhotoSlot>?>(null) }
    var lightboxTarget by remember { mutableStateOf<Pair<PortfolioWork, PhotoSlot>?>(null) }
    var renameTarget by remember { mutableStateOf<PortfolioWork?>(null) }
    val isEn = state.language == AppLanguage.EN

    val slotPhotoPicker = rememberLauncherForActivityResult(
        contract = GalleryImagePickerContract()
    ) { uri ->
        val target = pendingPickTarget
        pendingPickTarget = null
        if (uri != null && target != null) {
            viewModel.attachPortfolioPhoto(target.first, target.second, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            CraftStatsDashboardCard(
                stats = state.portfolioStats,
                brand = state.brand,
                viewModel = viewModel,
                isEn = isEn
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CraftSurface),
                border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isEn) "Save Current Pattern to Portfolio" else "收录当前图纸到作品馆",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = InkCharcoal
                            )
                            Text(
                                if (isEn) "${state.pattern.name} · ${state.bom.totalBeads} beads (${state.bom.colorCount} colors)" else "《${state.pattern.name}》· ${state.bom.totalBeads}颗 (${state.bom.colorCount}色) · 自动记入统计盘",
                                fontSize = 11.5.sp,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = viewModel::saveCurrentWorkToPortfolio,
                            colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(if (isEn) "+ Save" else "+ 收录", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    HorizontalDivider(color = HairlineBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isEn) "Import External Sheet / Finished Photo" else "导入历史外部图纸 / 成品照",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = InkCharcoal
                            )
                            Text(
                                if (isEn) "OCR gridded charts or pegboard photos to editable patterns" else "小红书图纸 / 实拍成品自动识别格数与色号",
                                fontSize = 11.sp,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = viewModel::openExternalImportDialog,
                            border = BorderStroke(1.dp, SageCompletion),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(if (isEn) "OCR Scan" else "智能识别", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = SageCompletion)
                        }
                    }
                }
            }
        }

        if (state.portfolioWorks.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CraftSurface),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(if (isEn) "No saved patterns yet" else "还没有收录的拼豆作品", fontWeight = FontWeight.Bold, color = InkCharcoal)
                        Text(
                            if (isEn) "Tap '+ Save' above to archive the pattern plus Reference / Sheet / Pegged / Ironed photos." else "点击上方「+ 收录」，即可把当前图纸连同【参考图 / 拼豆图纸 / 拼好的图 / 烫好的图】存成组合档案（4张图均为选填），点亮你的专属拼豆成就统计盘。",
                            fontSize = 12.sp,
                            color = InkMuted
                        )
                    }
                }
            }
        } else {
            items(state.portfolioWorks, key = { it.id }) { work ->
                PortfolioWorkCard(
                    work = work,
                    onSlotClick = { slot ->
                        val existing = work.photoPathFor(slot)
                        if (existing != null) {
                            lightboxTarget = work to slot
                        } else {
                            pendingPickTarget = work.id to slot
                            slotPhotoPicker.launch(Unit)
                        }
                    },
                    onToggleCompleted = { viewModel.togglePortfolioCompleted(work.id) },
                    onRename = { renameTarget = work },
                    onLoadToCanvas = { viewModel.loadPortfolioWorkToCanvas(work) },
                    onDelete = { viewModel.deletePortfolioWork(work.id) }
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CraftSurface),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isEn) "About Bead Studio · Open Source" else "关于豆绘工坊 · 版本与开源主页",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = InkCharcoal
                        )
                        Text(
                            "v${state.appVersionName}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = TerracottaAccent
                        )
                    }
                    Text(
                        "GitHub: ${AppUpdater.GITHUB_REPO_URL}",
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkMuted,
                        modifier = Modifier.clickable { viewModel.openGitHubRepo() }
                    )
                    if (!state.updateCheckStatusText.isNullOrBlank()) {
                        Text(
                            state.updateCheckStatusText,
                            fontSize = 11.5.sp,
                            color = if (state.hasAvailableUpdate) TerracottaAccent else SageCompletion,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.checkForUpdate(manual = true) },
                            enabled = !state.isCheckingUpdate,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(
                                if (state.isCheckingUpdate) (if (isEn) "Checking…" else "正在检测…")
                                else if (state.hasAvailableUpdate) (if (isEn) "Update Now" else "立即更新")
                                else (if (isEn) "Check Update" else "检查更新"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                        OutlinedButton(
                            onClick = viewModel::openGitHubRepo,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, TerracottaAccent),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Text(if (isEn) "Open GitHub" else "打开 GitHub", color = TerracottaAccent, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }
    }

    val lb = lightboxTarget
    if (lb != null) {
        val (work, slot) = lb
        val latestWork = state.portfolioWorks.find { it.id == work.id } ?: work
        val photoPath = latestWork.photoPathFor(slot)
        if (photoPath == null) {
            lightboxTarget = null
        } else {
            PhotoSlotLightboxDialog(
                workTitle = latestWork.title,
                slot = slot,
                photoPath = photoPath,
                onReplace = {
                    lightboxTarget = null
                    pendingPickTarget = latestWork.id to slot
                    slotPhotoPicker.launch(Unit)
                },
                onRemove = {
                    lightboxTarget = null
                    viewModel.removePortfolioPhoto(latestWork.id, slot)
                },
                onDismiss = { lightboxTarget = null }
            )
        }
    }

    val rt = renameTarget
    if (rt != null) {
        RenameWorkDialog(
            initialTitle = rt.title,
            onConfirm = { newTitle ->
                viewModel.renamePortfolioWork(rt.id, newTitle)
                renameTarget = null
            },
            onDismiss = { renameTarget = null }
        )
    }
}
