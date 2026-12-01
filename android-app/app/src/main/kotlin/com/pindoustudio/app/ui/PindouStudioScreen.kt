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
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.model.localizedLabel
import com.pindoustudio.app.ui.components.AboutUpdateDialog
import com.pindoustudio.app.ui.components.ColorSubstituteDialog
import com.pindoustudio.app.ui.components.OnboardingSetupDialog
import com.pindoustudio.app.ui.components.PalettePickerSheet
import com.pindoustudio.app.ui.components.RenameCurrentWorkDialog
import com.pindoustudio.app.ui.components.SamplesLibraryDialog
import com.pindoustudio.app.ui.components.StudioSettingsDialog
import com.pindoustudio.app.ui.components.UpdateDownloadDialog
import com.pindoustudio.app.ui.i18n.AppStrings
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
    val isEn = state.language == AppLanguage.EN
    val snackbarHostState = remember { SnackbarHostState() }

    var showSamplesDialog by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showRenameCurrentDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showOnboardingDialog by rememberSaveable { mutableStateOf(!viewModel.isOnboarded()) }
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
                                AppStrings.appTitle(isEn),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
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
                            Surface(
                                onClick = { showSettingsDialog = true },
                                color = TerracottaSoft,
                                shape = RoundedCornerShape(99.dp)
                            ) {
                                Text(
                                    "${state.diameter.shortLabel}·${state.brand.localizedLabel(isEn)}",
                                    color = TerracottaAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                "✎ ${state.pattern.name} · ${state.pattern.width}×${state.pattern.height}${if (isEn) "" else "格"}",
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Surface(
                            onClick = { showSamplesDialog = true },
                            shape = RoundedCornerShape(7.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                AppStrings.samplesAction(isEn),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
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
                                    AppStrings.exportAction(isEn),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = TerracottaAccent,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                            DropdownMenu(expanded = showExportMenu, onDismissRequest = { showExportMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuRename(isEn), fontWeight = FontWeight.SemiBold, color = InkCharcoal) },
                                    onClick = { showExportMenu = false; showRenameCurrentDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuSaveArchive(isEn), fontWeight = FontWeight.SemiBold, color = TerracottaAccent) },
                                    onClick = { showExportMenu = false; viewModel.saveCurrentWorkToPortfolio() }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuPaperPrefix(isEn, state.paperFormat), fontSize = 12.5.sp, color = InkMuted) },
                                    onClick = { viewModel.togglePaperFormat() }
                                )
                                HorizontalDivider(color = HairlineBorder)
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuExportPng(isEn, state.brand)) },
                                    onClick = { showExportMenu = false; viewModel.exportSheetPng() }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuExportBaked(isEn, state.diameter.mm)) },
                                    onClick = { showExportMenu = false; viewModel.exportBakedJpg() }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuExportCsv(isEn)) },
                                    onClick = { showExportMenu = false; viewModel.exportCsv() }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuExportJson(isEn)) },
                                    onClick = { showExportMenu = false; viewModel.exportPindouJson() }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuExportPdf(isEn, state.paperFormat), fontWeight = FontWeight.SemiBold, color = TerracottaAccent) },
                                    onClick = { showExportMenu = false; viewModel.export1To1Pdf() }
                                )
                                DropdownMenuItem(
                                    text = { Text(AppStrings.menuSharePng(isEn)) },
                                    onClick = { showExportMenu = false; viewModel.shareSheetPng() }
                                )
                            }
                        }
                        Surface(
                            onClick = { showSettingsDialog = true },
                            shape = RoundedCornerShape(7.dp),
                            color = ParchmentBg
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    if (isEn) "Settings" else "设置",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = InkCharcoal,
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
                                MainTab.CANVAS -> if (isEn) "S" else "拼"
                                MainTab.BOM -> "${state.bom.colorCount}"
                                MainTab.CONVERT -> if (isEn) "AI" else "图"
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
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.activeTab == tab) TerracottaAccent else InkMuted
                                )
                            }
                        },
                        label = { Text(tab.localizedLabel(isEn), fontSize = 11.sp, maxLines = 1, fontWeight = FontWeight.SemiBold) }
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
                    onOpenSettings = { showSettingsDialog = true },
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
                    viewModel = viewModel,
                    onOpenSettings = { showSettingsDialog = true }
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
    if (showSettingsDialog) {
        StudioSettingsDialog(
            state = state,
            viewModel = viewModel,
            onRerunOnboarding = { showOnboardingDialog = true },
            onDismiss = { showSettingsDialog = false }
        )
    }
    if (showOnboardingDialog) {
        OnboardingSetupDialog(
            initialLang = state.language,
            onFinish = { brand, mm, lang, paper, route ->
                viewModel.applyOnboarding(brand, mm, lang, paper, route)
                showOnboardingDialog = false
            }
        )
    }
}
