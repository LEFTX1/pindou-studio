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
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.components.DomesticStandardStrip
import com.pindoustudio.app.ui.components.KpiCard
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            DomesticStandardStrip(
                selectedBrand = state.brand,
                selectedDiameter = state.diameter,
                bomSummaryText = "国内 5 品牌色号实时转换 · ${phys.width}×${phys.height}格",
                onSelectBrand = onSelectBrand,
                onSelectDiameter = onSelectDiameter
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("网格尺寸", "${phys.width}×${phys.height} 格", Modifier.weight(1f))
                KpiCard("实拼 / 备豆", "${state.bom.totalBeads} / ${state.bom.totalSpareBeads}", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KpiCard("${phys.beadMm}mm 成品", "${phys.widthCm}×${phys.heightCm} cm", Modifier.weight(1f))
                KpiCard("${phys.boardSize}×${phys.boardSize} 拼板", "${phys.boardsX}×${phys.boardsY} (${phys.totalBoards}块)", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "共 ${state.bom.colorCount} 色 · 点击定位",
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
                                "取消高亮",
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
                            "复制清单",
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
                            "全色卡",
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
            val isolated = state.highlightCode == item.mardCode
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
                                Text("MARD ${item.mardCode}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = InkMuted)
                            }
                        }
                        Text(
                            "${item.color.nameZh} · COCO:${item.color.brands["COCO"]} · 漫漫:${item.color.brands["漫漫"]} · 盼盼:${item.color.brands["盼盼"]}",
                            fontSize = 11.sp,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${item.count} 颗", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text("备 ${item.spareCount}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = InkMuted)
                    }
                    Surface(
                        onClick = { onSubstituteClick(item.mardCode) },
                        shape = RoundedCornerShape(7.dp),
                        color = ParchmentBg,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            "平替",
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
