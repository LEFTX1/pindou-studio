package com.pindoustudio.app.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.components.DomesticStandardStrip
import com.pindoustudio.app.ui.components.KpiCard
import com.pindoustudio.app.ui.i18n.AppStrings
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft

@Composable
internal fun BomChecklistTab(
    state: PindouUiState,
    onSelectBrand: (BeadBrand) -> Unit,
    onSelectDiameter: (BeadDiameter) -> Unit,
    onColorClick: (String) -> Unit,
    onClearHighlight: () -> Unit,
    onCopyBom: () -> Unit,
    onOpenPalette: () -> Unit,
    onSubstituteClick: (String) -> Unit
) {
    val phys = state.bom.physical
    val isEn = state.language == AppLanguage.EN
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            DomesticStandardStrip(
                selectedBrand = state.brand,
                selectedDiameter = state.diameter,
                bomSummaryText = AppStrings.bomHeaderSummary(phys, isEn),
                isEn = isEn,
                onSelectBrand = onSelectBrand,
                onSelectDiameter = onSelectDiameter
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard(
                    if (isEn) "Peg Grid" else "网格尺寸",
                    if (isEn) "${phys.width}×${phys.height} pegs" else "${phys.width}×${phys.height} 格",
                    Modifier.weight(1f)
                )
                KpiCard(
                    if (isEn) "Beads / +10%" else "实拼 / 备豆",
                    "${state.bom.totalBeads} / ${state.bom.totalSpareBeads}",
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard(
                    if (isEn) "${phys.beadMm}mm Size" else "${phys.beadMm}mm 成品",
                    AppStrings.formatPhysicalHeadline(phys, isEn),
                    Modifier.weight(1f)
                )
                KpiCard(
                    if (isEn) "${phys.boardSize}×${phys.boardSize} Board" else "${phys.boardSize}×${phys.boardSize} 拼板",
                    if (isEn) "${phys.boardsX}×${phys.boardsY} (${phys.totalBoards})" else "${phys.boardsX}×${phys.boardsY} (${phys.totalBoards}块)",
                    Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isEn) "${state.bom.colorCount} Colors · Tap to highlight" else "共 ${state.bom.colorCount} 色 · 点击定位",
                    fontSize = 12.sp,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (state.highlightCode != null) {
                        Surface(
                            onClick = onClearHighlight,
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                if (isEn) "Clear" else "取消高亮",
                                fontSize = 12.sp,
                                color = InkCharcoal,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onCopyBom,
                        shape = RoundedCornerShape(6.dp),
                        color = TerracottaSoft
                    ) {
                        Text(
                            if (isEn) "Copy BOM" else "复制清单",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TerracottaAccent,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        onClick = onOpenPalette,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent
                    ) {
                        Text(
                            if (isEn) "Palette" else "全色卡",
                            fontSize = 12.sp,
                            color = InkCharcoal,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        items(state.bom.items, key = { it.mardCode }) { item ->
            val isolated = state.highlightCode != null && (state.highlightCode == item.mardCode || item.mergedMardCodes.contains(state.highlightCode))
            Card(
                onClick = { onColorClick(item.mardCode) },
                colors = CardDefaults.cardColors(containerColor = if (isolated) TerracottaSoft else CraftSurface),
                border = BorderStroke(1.dp, if (isolated) TerracottaAccent else HairlineBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(item.color.argb))
                            .border(1.dp, HairlineBorder, RoundedCornerShape(7.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.displayCode, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (state.brand != BeadBrand.MARD) {
                                val mardRef = if (item.mergedMardCodes.size > 1) item.mergedMardCodes.joinToString("+") else item.mardCode
                                Text("MARD $mardRef", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = InkMuted)
                            }
                        }
                        val crossRef = if (isEn || state.brand.isOverseas) {
                            "Perler:${item.color.brands["PERLER"]} · Hama:${item.color.brands["HAMA"]} · C:${item.color.brands["ARTKAL_C"]}"
                        } else {
                            "COCO:${item.color.brands["COCO"]} · 漫漫:${item.color.brands["漫漫"]} · Perler:${item.color.brands["PERLER"]}"
                        }
                        Text(
                            "${item.color.localizedName(isEn)} · $crossRef",
                            fontSize = 11.sp,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (isEn) "${item.count}" else "${item.count} 颗", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text(if (isEn) "+${item.spareCount}" else "备 ${item.spareCount}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = InkMuted)
                    }
                    Surface(
                        onClick = { onSubstituteClick(item.mardCode) },
                        shape = RoundedCornerShape(7.dp),
                        color = ParchmentBg,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            if (isEn) "Swap" else "平替",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TerracottaAccent,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
