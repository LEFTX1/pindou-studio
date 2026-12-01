package com.pindoustudio.app.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.DrawTool
import com.pindoustudio.app.model.ViewMode
import com.pindoustudio.app.model.localizedLabel
import com.pindoustudio.app.ui.BeadCanvasView
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.PindouViewModel
import com.pindoustudio.app.ui.i18n.AppStrings
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.SageCompletion
import com.pindoustudio.app.ui.theme.SageSoft
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft
import kotlin.math.roundToInt

@Composable
private fun CompactPillAction(
    label: String,
    onClick: () -> Unit,
    containerColor: Color = Color.Transparent,
    contentColor: Color = InkCharcoal,
    border: BorderStroke? = null,
    fontWeight: FontWeight = FontWeight.Medium,
    fontSizeSp: Float = 11.5f,
    horizontalPadDp: Int = 8,
    verticalPadDp: Int = 4,
    cornerDp: Int = 7
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerDp.dp),
        color = containerColor,
        border = border
    ) {
        Text(
            label,
            fontSize = fontSizeSp.sp,
            fontWeight = fontWeight,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = horizontalPadDp.dp, vertical = verticalPadDp.dp)
        )
    }
}

@Composable
internal fun CanvasWorkspaceTab(
    state: PindouUiState,
    viewModel: PindouViewModel,
    fitTrigger: Int,
    onFitClick: () -> Unit,
    onOpenPalette: () -> Unit
) {
    var showBrandMenu by remember { mutableStateOf(false) }
    val isEn = state.language == AppLanguage.EN

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CraftSurface)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ViewMode.entries.forEach { vm ->
                    val selected = state.viewMode == vm
                    CompactPillAction(
                        label = vm.localizedLabel(isEn),
                        onClick = { viewModel.selectViewMode(vm) },
                        containerColor = if (selected) InkCharcoal else ParchmentBg,
                        contentColor = if (selected) CraftSurface else InkCharcoal,
                        border = BorderStroke(1.dp, if (selected) InkCharcoal else HairlineBorder),
                        fontWeight = FontWeight.SemiBold,
                        fontSizeSp = 12f,
                        horizontalPadDp = 10,
                        verticalPadDp = 5,
                        cornerDp = 8
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    CompactPillAction(
                        label = "${state.brand.localizedLabel(isEn)} ▾",
                        onClick = { showBrandMenu = true },
                        contentColor = TerracottaAccent,
                        fontWeight = FontWeight.SemiBold,
                        fontSizeSp = 12f,
                        horizontalPadDp = 6,
                        verticalPadDp = 5
                    )
                    DropdownMenu(expanded = showBrandMenu, onDismissRequest = { showBrandMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(AppStrings.brandSectionHeader(isEn, false), fontSize = 11.sp, color = InkMuted, fontWeight = FontWeight.Bold) },
                            enabled = false,
                            onClick = {}
                        )
                        BeadBrand.entries.filter { !it.isOverseas }.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b.localizedLabel(isEn), fontWeight = if (b == state.brand) FontWeight.Bold else FontWeight.Normal) },
                                onClick = { showBrandMenu = false; viewModel.selectBrand(b) }
                            )
                        }
                        HorizontalDivider(color = HairlineBorder)
                        DropdownMenuItem(
                            text = { Text(AppStrings.brandSectionHeader(isEn, true), fontSize = 11.sp, color = SageCompletion, fontWeight = FontWeight.Bold) },
                            enabled = false,
                            onClick = {}
                        )
                        BeadBrand.entries.filter { it.isOverseas }.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b.detailLabel(isEn), fontWeight = if (b == state.brand) FontWeight.Bold else FontWeight.Normal, color = if (b == state.brand) SageCompletion else InkCharcoal) },
                                onClick = { showBrandMenu = false; viewModel.selectBrand(b) }
                            )
                        }
                    }
                }
                if (state.viewMode == ViewMode.GRID) {
                    CompactPillAction(
                        label = if (state.showCodes) (if (isEn) "Hide" else "隐号") else (if (isEn) "Codes" else "显号"),
                        onClick = viewModel::toggleShowCodes,
                        fontWeight = FontWeight.Normal,
                        fontSizeSp = 12f,
                        horizontalPadDp = 6,
                        verticalPadDp = 5
                    )
                }
                CompactPillAction(
                    label = if (isEn) "Fit" else "居中",
                    onClick = onFitClick,
                    fontWeight = FontWeight.Normal,
                    fontSizeSp = 12f,
                    horizontalPadDp = 6,
                    verticalPadDp = 5
                )
            }
        }
        HorizontalDivider(color = HairlineBorder)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CraftSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactPillAction(
                label = if (state.mirrored) (if (isEn) "Mirror:ON" else "镜像:已开") else (if (isEn) "Mirror" else "镜像"),
                onClick = viewModel::toggleMirrored,
                containerColor = if (state.mirrored) TerracottaSoft else ParchmentBg,
                contentColor = if (state.mirrored) TerracottaAccent else InkCharcoal,
                border = BorderStroke(1.dp, if (state.mirrored) TerracottaAccent else HairlineBorder)
            )
            if (state.viewMode == ViewMode.GRID) {
                CompactPillAction(
                    label = if (state.cylindricalBeads) (if (isEn) "3D Bead" else "立体豆") else (if (isEn) "Blocks" else "色块图"),
                    onClick = viewModel::toggleCylindricalBeads,
                    containerColor = if (state.cylindricalBeads) SageSoft else ParchmentBg,
                    contentColor = if (state.cylindricalBeads) SageCompletion else InkCharcoal,
                    border = BorderStroke(1.dp, if (state.cylindricalBeads) SageCompletion.copy(alpha = 0.65f) else HairlineBorder),
                    fontWeight = FontWeight.SemiBold
                )
                CompactPillAction(
                    label = if (state.showGuidedMode) (if (isEn) "Guide R${state.guidedRow + 1}" else "跟拼 R${state.guidedRow + 1}") else (if (isEn) "Guide" else "跟拼"),
                    onClick = viewModel::toggleGuidedMode,
                    containerColor = if (state.showGuidedMode) TerracottaSoft else ParchmentBg,
                    contentColor = if (state.showGuidedMode) TerracottaAccent else InkCharcoal,
                    border = BorderStroke(1.dp, if (state.showGuidedMode) TerracottaAccent else HairlineBorder)
                )
                val riskCount = state.integrityReport.riskCount
                CompactPillAction(
                    label = if (riskCount > 0) (if (isEn) "Weak:$riskCount" else "体检:易断${riskCount}处") else (if (isEn) "Solid✓" else "体检:稳固✓"),
                    onClick = viewModel::toggleHighlightRisks,
                    containerColor = when {
                        state.highlightRisks -> TerracottaSoft
                        riskCount == 0 -> SageSoft
                        else -> ParchmentBg
                    },
                    contentColor = if (riskCount > 0) TerracottaAccent else SageCompletion,
                    border = BorderStroke(
                        1.dp,
                        when {
                            state.highlightRisks || riskCount > 0 -> TerracottaAccent.copy(alpha = 0.65f)
                            else -> SageCompletion.copy(alpha = 0.55f)
                        }
                    ),
                    fontWeight = FontWeight.SemiBold
                )
                if (riskCount > 0) {
                    CompactPillAction(
                        label = if (isEn) "Reinforce" else "加固(H2)",
                        onClick = viewModel::reinforceWeakBeads,
                        containerColor = TerracottaAccent,
                        contentColor = CraftSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        HorizontalDivider(color = HairlineBorder)

        if (state.showGuidedMode && state.viewMode == ViewMode.GRID) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentBg)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactPillAction(
                    label = if (isEn) "Prev" else "上行",
                    onClick = { viewModel.stepGuidedRow(-1) },
                    containerColor = CraftSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    fontWeight = FontWeight.SemiBold,
                    horizontalPadDp = 7,
                    cornerDp = 6
                )
                Text(
                    "R${state.guidedRow + 1}/${state.pattern.height}",
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TerracottaAccent,
                    maxLines = 1,
                    softWrap = false
                )
                CompactPillAction(
                    label = if (isEn) "Next" else "下行",
                    onClick = { viewModel.stepGuidedRow(1) },
                    containerColor = TerracottaAccent,
                    contentColor = CraftSurface,
                    fontWeight = FontWeight.SemiBold,
                    horizontalPadDp = 7,
                    cornerDp = 6
                )
                Text(
                    state.guidedRlePrompt,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = InkCharcoal,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                )
            }
            HorizontalDivider(color = HairlineBorder)
        }

        if (state.highlightCode != null && state.viewMode == ViewMode.GRID) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TerracottaSoft)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isEn) "Focus: ${state.brand.localizedLabel(true)} ${viewModel.paletteRepo.translateCode(state.highlightCode, state.brand)}"
                    else "正在单独高亮：${state.brand.label} ${viewModel.paletteRepo.translateCode(state.highlightCode, state.brand)}",
                    color = TerracottaAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                CompactPillAction(
                    label = if (isEn) "Clear" else "取消高亮",
                    onClick = viewModel::clearHighlight,
                    contentColor = TerracottaAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSizeSp = 12f,
                    horizontalPadDp = 6,
                    verticalPadDp = 3,
                    cornerDp = 6
                )
            }
        }

        BeadCanvasView(
            pattern = state.pattern,
            paletteRepo = viewModel.paletteRepo,
            brand = state.brand,
            viewMode = state.viewMode,
            highlightCode = state.highlightCode,
            showCodes = state.showCodes,
            showGrid = state.showGrid,
            cylindricalBeads = state.cylindricalBeads,
            boardSize = state.diameter.boardSize,
            fitTrigger = fitTrigger,
            ironingHeat = state.ironingHeat,
            mirrored = state.mirrored,
            guidedRow = if (state.showGuidedMode && state.viewMode == ViewMode.GRID) state.guidedRow else null,
            riskCells = if (state.highlightRisks && state.viewMode == ViewMode.GRID) state.integrityReport.allRiskCells else emptySet(),
            continuousDraw = state.continuousDraw,
            onCellTap = viewModel::onCellTap,
            onStrokeCell = viewModel::onStrokeCell,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        if (state.viewMode == ViewMode.GRID) {
            HorizontalDivider(color = HairlineBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CraftSurface)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val coordDisplay = if (state.lastTappedCoord == "轻点网格涂色 · 双指缩放拖拽") {
                    if (isEn) "Tap grid to paint · Pinch to zoom & pan" else state.lastTappedCoord
                } else state.lastTappedCoord
                Text(
                    coordDisplay,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DrawTool.entries.forEach { tool ->
                            val active = state.drawTool == tool
                            CompactPillAction(
                                label = tool.localizedLabel(isEn),
                                onClick = { viewModel.selectDrawTool(tool) },
                                containerColor = if (active) TerracottaAccent else ParchmentBg,
                                contentColor = if (active) CraftSurface else InkCharcoal,
                                fontWeight = FontWeight.SemiBold,
                                verticalPadDp = 5
                            )
                        }
                        CompactPillAction(
                            label = if (state.continuousDraw) (if (isEn) "Drag:ON" else "连涂:开") else (if (isEn) "Drag" else "连涂"),
                            onClick = viewModel::toggleContinuousDraw,
                            containerColor = if (state.continuousDraw) SageSoft else ParchmentBg,
                            contentColor = if (state.continuousDraw) SageCompletion else InkCharcoal,
                            border = BorderStroke(1.dp, if (state.continuousDraw) SageCompletion else HairlineBorder),
                            fontWeight = FontWeight.SemiBold,
                            verticalPadDp = 5
                        )
                        CompactPillAction(
                            label = if (isEn) "Undo" else "撤销",
                            onClick = { if (state.canUndo) viewModel.undo() },
                            contentColor = if (state.canUndo) InkCharcoal else InkMuted.copy(alpha = 0.45f),
                            horizontalPadDp = 6,
                            verticalPadDp = 5
                        )
                        CompactPillAction(
                            label = if (isEn) "Redo" else "重做",
                            onClick = { if (state.canRedo) viewModel.redo() },
                            contentColor = if (state.canRedo) InkCharcoal else InkMuted.copy(alpha = 0.45f),
                            horizontalPadDp = 6,
                            verticalPadDp = 5
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    val brushEntry = viewModel.paletteRepo.findByMardCode(state.brushCode)
                    Surface(
                        onClick = onOpenPalette,
                        shape = RoundedCornerShape(8.dp),
                        color = ParchmentBg,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.widthIn(min = 56.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(Color(brushEntry?.argb ?: android.graphics.Color.WHITE))
                                    .border(1.dp, HairlineBorder, CircleShape)
                            )
                            Text(
                                viewModel.paletteRepo.translateCode(state.brushCode, state.brand),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        } else {
            HorizontalDivider(color = HairlineBorder)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CraftSurface)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (isEn) "Ironing Heat Preview (Raw ↔ Melted)" else "熨烫火候实时预览（未熨 ↔ 满熨）",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${(state.ironingHeat * 100).roundToInt()}%",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = TerracottaAccent,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Slider(
                    value = state.ironingHeat,
                    onValueChange = viewModel::setIroningHeat,
                    valueRange = 0f..1f,
                    modifier = Modifier.height(32.dp)
                )
            }
        }
    }
}
