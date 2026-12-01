package com.pindoustudio.app.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.pindoustudio.app.ui.PindouUiState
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
    onOpenSettings: () -> Unit,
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
            Card(
                colors = CardDefaults.cardColors(containerColor = CraftSurface),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${state.brand.localizedLabel(isEn)} · ${state.diameter.shortLabel}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkCharcoal
                            )
                            Text(
                                if (isEn) "${phys.width}×${phys.height} · ${AppStrings.formatPhysicalHeadline(phys, true)}"
                                else "${phys.width}×${phys.height} 格 · ${AppStrings.formatPhysicalHeadline(phys, false)}",
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                        }
                        Surface(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(7.dp),
                            color = TerracottaSoft
                        ) {
                            Text(
                                if (isEn) "Change Spec" else "切换规格",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TerracottaAccent,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Text(
                        if (isEn) {
                            "${state.bom.totalBeads} beads (+10%: ${state.bom.totalSpareBeads}) · ${phys.totalBoards}× ${phys.boardSize}p board"
                        } else {
                            "共 ${state.bom.totalBeads} 颗（含备豆 ${state.bom.totalSpareBeads} 颗）· ${phys.totalBoards} 块 ${phys.boardSize} 拼板"
                        },
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TerracottaAccent
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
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
