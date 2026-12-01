package com.pindoustudio.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.PindouViewModel
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.SageCompletion
import com.pindoustudio.app.ui.theme.SageSoft
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft

@Composable
internal fun DomesticStandardStrip(
    selectedBrand: BeadBrand,
    selectedDiameter: BeadDiameter,
    bomSummaryText: String,
    isEn: Boolean = false,
    onSelectBrand: (BeadBrand) -> Unit,
    onSelectDiameter: (BeadDiameter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CraftSurface)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BeadBrand.entries.forEach { b ->
                FilterChip(
                    selected = selectedBrand == b,
                    onClick = { onSelectBrand(b) },
                    label = { Text(b.localizedLabel(isEn), fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (b.isOverseas) SageSoft else TerracottaSoft,
                        selectedLabelColor = if (b.isOverseas) SageCompletion else TerracottaAccent
                    )
                )
            }
            Spacer(Modifier.width(4.dp))
            BeadDiameter.entries.forEach { d ->
                FilterChip(
                    selected = selectedDiameter == d,
                    onClick = { onSelectDiameter(d) },
                    label = { Text(d.shortLabel, fontSize = 12.sp, fontFamily = FontFamily.Monospace) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SageSoft,
                        selectedLabelColor = SageCompletion
                    )
                )
            }
        }
        Text(
            bomSummaryText,
            fontSize = 11.5.sp,
            fontFamily = FontFamily.Monospace,
            color = InkMuted
        )
    }
}

@Composable
internal fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CraftSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 11.sp, color = InkMuted)
            Text(
                value,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = InkCharcoal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PalettePickerSheet(
    state: PindouUiState,
    viewModel: PindouViewModel,
    onDismiss: () -> Unit
) {
    val isEn = state.language == AppLanguage.EN
    var query by remember { mutableStateOf("") }
    var series by remember { mutableStateOf("ALL") }
    val filtered = remember(query, series) { viewModel.searchPalette(series, query) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = CraftSurface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (isEn) "Universal 221-Shade Chart (Brand: ${state.brand.localizedLabel(true)})"
                else "MARD 221 基准全色卡（当前品牌：${state.brand.label}）",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        if (isEn) "Search SKU or EN/CN color (e.g. 19001, H01, White, Peach)"
                        else "输入 9 品牌色号或中英文色名（如 19001 / H1 / White / 橙棕）"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = if (isEn) listOf(
                    "ALL" to "All", "A" to "A Warm", "B" to "B Green", "C" to "C Blue", "D" to "D Purple",
                    "E" to "E Pink", "F" to "F Red", "G" to "G Earth", "H" to "H Neutral", "M" to "M Muted"
                ) else listOf(
                    "ALL" to "全部", "A" to "A黄橙", "B" to "B绿", "C" to "C蓝", "D" to "D紫",
                    "E" to "E粉", "F" to "F红", "G" to "G棕肤", "H" to "H黑白灰", "M" to "M灰阶"
                )
                tabs.forEach { (sKey, sLabel) ->
                    FilterChip(
                        selected = series == sKey,
                        onClick = { series = sKey },
                        label = { Text(sLabel, fontSize = 12.sp) }
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.code }) { entry ->
                    val disp = entry.codeFor(state.brand)
                    Card(
                        onClick = { viewModel.selectBrushCode(entry.code); onDismiss() },
                        colors = CardDefaults.cardColors(containerColor = ParchmentBg),
                        border = BorderStroke(1.dp, if (state.brushCode == entry.code) TerracottaAccent else HairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(entry.argb))
                                    .border(1.dp, HairlineBorder, RoundedCornerShape(6.dp))
                            )
                            Text(
                                if (state.brand == BeadBrand.MARD) disp else "$disp (${entry.code})",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Text(entry.localizedName(isEn), fontSize = 11.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
