package com.pindoustudio.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.R
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.ui.components.AboutUpdateDialog
import com.pindoustudio.app.ui.components.ColorSubstituteDialog
import com.pindoustudio.app.ui.components.PalettePickerSheet
import com.pindoustudio.app.ui.components.RenameCurrentWorkDialog
import com.pindoustudio.app.ui.components.SamplesLibraryDialog
import com.pindoustudio.app.ui.components.UpdateDownloadDialog
import com.pindoustudio.app.ui.tabs.BomChecklistTab
import com.pindoustudio.app.ui.tabs.CanvasWorkspaceTab
import com.pindoustudio.app.ui.tabs.PhotoConvertTab
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft

/** Top-level app scaffold coordinating workspace, BOM, photo conversion, portfolio, and overlays. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PindouStudioScreen(viewModel: PindouViewModel) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSamplesDialog by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showRenameCurrentDialog by remember { mutableStateOf(false) }
    var fitTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Scaffold(
        containerColor = ParchmentBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CraftSurface),
                title = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable { viewModel.openAboutUpdateDialog() }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_brand_logo),
                                contentDescription = "豆绘工坊 Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                            )
                            Text(
                                "豆绘工坊",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = InkCharcoal,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(color = TerracottaSoft, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    "${state.diameter.shortLabel}·${state.brand.label}",
                                    color = TerracottaAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                "✎ ${state.pattern.name} · ${state.pattern.width}×${state.pattern.height}格",
                                fontSize = 10.5.sp,
                                color = InkMuted,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { showRenameCurrentDialog = true }
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Surface(
                            onClick = viewModel::openAboutUpdateDialog,
                            shape = RoundedCornerShape(7.dp),
                            color = Color.Transparent
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    "更新",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = TerracottaAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (state.hasAvailableUpdate) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(TerracottaAccent)
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { showSamplesDialog = true },
                            shape = RoundedCornerShape(7.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                "作品库",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = InkCharcoal,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            )
                        }
                        Box {
                            Surface(
                                onClick = { showExportMenu = true },
                                shape = RoundedCornerShape(7.dp),
                                color = TerracottaSoft
                            ) {
                                Text(
                                    "导出",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = TerracottaAccent,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                            DropdownMenu(expanded = showExportMenu, onDismissRequest = { showExportMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text("重命名当前作品", fontWeight = FontWeight.SemiBold, color = InkCharcoal) },
                                    onClick = { showExportMenu = false; showRenameCurrentDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("收录到作品馆（存图纸/实物对照）", fontWeight = FontWeight.SemiBold, color = TerracottaAccent) },
                                    onClick = { showExportMenu = false; viewModel.saveCurrentWorkToPortfolio() }
                                )
                                HorizontalDivider(color = HairlineBorder)
                                DropdownMenuItem(
                                    text = { Text("保存 ${state.brand.label} 施工图到相册 (PNG)") },
                                    onClick = { showExportMenu = false; viewModel.exportSheetPng() }
                                )
                                DropdownMenuItem(
                                    text = { Text("保存 2.6mm 熨烫图到相册 (JPG)") },
                                    onClick = { showExportMenu = false; viewModel.exportBakedJpg() }
                                )
                                DropdownMenuItem(
                                    text = { Text("保存五品牌清单到下载 (CSV)") },
                                    onClick = { showExportMenu = false; viewModel.exportCsv() }
                                )
                                DropdownMenuItem(
                                    text = { Text("保存 .pindou.json 工程到下载") },
                                    onClick = { showExportMenu = false; viewModel.exportPindouJson() }
                                )
                                DropdownMenuItem(
                                    text = { Text("导出 1:1 真实尺寸垫板 (A4 PDF)", fontWeight = FontWeight.SemiBold, color = TerracottaAccent) },
                                    onClick = { showExportMenu = false; viewModel.export1To1Pdf() }
                                )
                                DropdownMenuItem(
                                    text = { Text("分享施工图给其他应用…") },
                                    onClick = { showExportMenu = false; viewModel.shareSheetPng() }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = CraftSurface) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            val badge = when (tab) {
                                MainTab.CANVAS -> "拼"
                                MainTab.BOM -> "${state.bom.colorCount}"
                                MainTab.CONVERT -> "图"
                                MainTab.ARCHIVE -> "${state.portfolioWorks.size}"
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (state.activeTab == tab) TerracottaSoft else ParchmentBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    badge,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.activeTab == tab) TerracottaAccent else InkMuted
                                )
                            }
                        },
                        label = { Text(tab.label, fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.activeTab) {
                MainTab.CANVAS -> CanvasWorkspaceTab(
                    state = state,
                    viewModel = viewModel,
                    fitTrigger = fitTrigger,
                    onFitClick = { fitTrigger++ },
                    onOpenPalette = { showPaletteSheet = true }
                )
                MainTab.BOM -> BomChecklistTab(
                    state = state,
                    onSelectBrand = viewModel::selectBrand,
                    onSelectDiameter = viewModel::selectDiameter,
                    onColorClick = { code ->
                        viewModel.toggleHighlightColor(code)
                        viewModel.selectTab(MainTab.CANVAS)
                    },
                    onClearHighlight = viewModel::clearHighlight,
                    onCopyBom = viewModel::copyBomToClipboard,
                    onOpenPalette = { showPaletteSheet = true },
                    onSubstituteClick = viewModel::openColorSubstituteDialog
                )
                MainTab.CONVERT -> PhotoConvertTab(
                    state = state,
                    viewModel = viewModel
                )
                MainTab.ARCHIVE -> ArchivePortfolioTab(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }

    if (showSamplesDialog) {
        SamplesLibraryDialog(state = state, viewModel = viewModel, onDismiss = { showSamplesDialog = false })
    }
    if (state.showAboutUpdateDialog) {
        AboutUpdateDialog(state = state, viewModel = viewModel)
    }
    val updManifest = state.updateManifest
    if (state.showUpdateDialog && updManifest != null) {
        UpdateDownloadDialog(state = state, updManifest = updManifest, viewModel = viewModel)
    }
    if (showPaletteSheet) {
        PalettePickerSheet(state = state, viewModel = viewModel, onDismiss = { showPaletteSheet = false })
    }
    ExternalImportDialog(state = state, viewModel = viewModel)
    if (showRenameCurrentDialog) {
        RenameCurrentWorkDialog(
            currentName = state.pattern.name,
            onConfirm = viewModel::renameCurrentPattern,
            onDismiss = { showRenameCurrentDialog = false }
        )
    }
    state.replaceTargetCode?.let { targetCode ->
        ColorSubstituteDialog(targetCode = targetCode, state = state, viewModel = viewModel)
    }
}
