package com.pindoustudio.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pindoustudio.app.R
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.PaperFormat
import com.pindoustudio.app.model.localizedLabel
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
import kotlin.math.roundToInt

/** First-run 2-question welcome setup dialog: locks defaults once so subsequent screens stay clean. */
@Composable
internal fun OnboardingSetupDialog(
    initialLang: AppLanguage,
    onFinish: (brand: BeadBrand, diameter: BeadDiameter, lang: AppLanguage, paper: PaperFormat, route: ConvertPipelineRoute) -> Unit
) {
    val isEn = initialLang == AppLanguage.EN
    var region by remember { mutableIntStateOf(0) } // 0 = CN MARD, 1 = Overseas, 2 = CN Other
    var overseasBrand by remember { mutableStateOf(BeadBrand.PERLER) }
    var cnOtherBrand by remember { mutableStateOf(BeadBrand.COCO) }

    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CraftSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = painterResource(R.drawable.ic_brand_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, HairlineBorder, RoundedCornerShape(8.dp))
                    )
                    Column {
                        Text(
                            if (isEn) "10s Quick Setup" else "10 秒定好常用规格",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = InkCharcoal
                        )
                        Text(
                            if (isEn) "Saved locally · Change anytime in Settings" else "以后打开直接按此习惯显示，随时可在「设置」修改",
                            fontSize = 11.5.sp,
                            color = InkMuted
                        )
                    }
                }

                Text(if (isEn) "Which beads do you usually use?" else "选择常用地区与拼豆品牌：", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val cards = listOf(
                        Triple(0, if (isEn) "Domestic 2.6mm (MARD · Best)" else "国内常规 2.6mm（MARD · 推荐）", if (isEn) "Chinese · MARD · A4 · cm" else "简体中文 · MARD 基准 · A4 打印"),
                        Triple(1, if (isEn) "Overseas 5mm (Perler / Hama)" else "海外主流 5mm（Perler / Hama）", if (isEn) "English · Perler/Hama/Artkal · inches" else "English · Perler / Hama / Artkal · 英寸"),
                        Triple(2, if (isEn) "Other CN Brands" else "其他国内品牌", "COCO / 漫漫 / 盼盼 / 咪小窝")
                    )
                    cards.forEach { (idx, title, sub) ->
                        val active = region == idx
                        Card(
                            onClick = { region = idx },
                            colors = CardDefaults.cardColors(containerColor = if (active) TerracottaSoft else ParchmentBg),
                            border = BorderStroke(1.2.dp, if (active) TerracottaAccent else HairlineBorder)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(11.dp)) {
                                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (active) TerracottaAccent else InkCharcoal)
                                Text(sub, fontSize = 11.sp, color = InkMuted)
                            }
                        }
                    }
                }

                if (region == 1) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(BeadBrand.PERLER, BeadBrand.HAMA, BeadBrand.ARTKAL_C, BeadBrand.ARTKAL_S).forEach { b ->
                            FilterChip(
                                selected = overseasBrand == b,
                                onClick = { overseasBrand = b },
                                label = { Text(b.localizedLabel(true), fontSize = 12.sp) }
                            )
                        }
                    }
                } else if (region == 2) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(BeadBrand.COCO, BeadBrand.MANMAN, BeadBrand.PANPAN, BeadBrand.MIXIAOWO).forEach { b ->
                            FilterChip(
                                selected = cnOtherBrand == b,
                                onClick = { cnOtherBrand = b },
                                label = { Text(b.localizedLabel(isEn), fontSize = 12.sp) }
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        onFinish(BeadBrand.MARD, BeadDiameter.MM_26, AppLanguage.ZH, PaperFormat.A4, ConvertPipelineRoute.OFFLINE_FALLBACK)
                    }) {
                        Text(if (isEn) "Use Defaults" else "直接用默认", color = InkMuted, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val choice = when (region) {
                                1 -> OnboardingChoice(
                                    overseasBrand,
                                    if (overseasBrand == BeadBrand.ARTKAL_C) BeadDiameter.MM_26 else BeadDiameter.MM_50,
                                    AppLanguage.EN,
                                    if (overseasBrand == BeadBrand.PERLER) PaperFormat.LETTER else PaperFormat.A4
                                )
                                2 -> OnboardingChoice(cnOtherBrand, BeadDiameter.MM_26, AppLanguage.ZH, PaperFormat.A4)
                                else -> OnboardingChoice(BeadBrand.MARD, BeadDiameter.MM_26, AppLanguage.ZH, PaperFormat.A4)
                            }
                            onFinish(
                                choice.brand,
                                choice.diameter,
                                choice.language,
                                choice.paperFormat,
                                ConvertPipelineRoute.OFFLINE_FALLBACK
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(if (isEn) "Enter Studio →" else "进入工作台 →", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** Unified Settings modal holding Brand/Language/Paper, Pattern Tuning, AI API & Update checks. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudioSettingsDialog(
    state: PindouUiState,
    viewModel: PindouViewModel,
    onRerunOnboarding: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = state.language == AppLanguage.EN
    val aiState by viewModel.aiState.collectAsState()
    var activeTab by remember { mutableIntStateOf(0) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CraftSurface,
            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isEn) "Studio Settings" else "工作台设置", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(if (isEn) "Saved automatically" else "修改后自动记住偏好", fontSize = 11.5.sp, color = InkMuted)
                    }
                    TextButton(onClick = onDismiss) {
                        Text(if (isEn) "Done" else "完成", fontWeight = FontWeight.Bold, color = TerracottaAccent)
                    }
                }

                TabRow(selectedTabIndex = activeTab, containerColor = ParchmentBg) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text(if (isEn) "Brand & Print" else "品牌与打印", fontSize = 12.sp) })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text(if (isEn) "Tuning" else "出图效果", fontSize = 12.sp) })
                    Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text(if (isEn) "AI & App" else "AI与更新", fontSize = 12.sp) })
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            Text(if (isEn) "Language" else "界面语言", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = !isEn,
                                    onClick = { if (isEn) viewModel.toggleLanguage() },
                                    label = { Text("简体中文") }
                                )
                                FilterChip(
                                    selected = isEn,
                                    onClick = { if (!isEn) viewModel.toggleLanguage() },
                                    label = { Text("English") }
                                )
                            }

                            Text(if (isEn) "Primary Bead Brand" else "常用拼豆品牌", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                BeadBrand.entries.forEach { b ->
                                    FilterChip(
                                        selected = state.brand == b,
                                        onClick = { viewModel.selectBrand(b) },
                                        label = { Text(b.localizedLabel(isEn), fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = if (b.isOverseas) SageSoft else TerracottaSoft,
                                            selectedLabelColor = if (b.isOverseas) SageCompletion else TerracottaAccent
                                        )
                                    )
                                }
                            }

                            Text(if (isEn) "Bead Size & Print Paper" else "豆径规格 & 打印纸张", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BeadDiameter.entries.forEach { d ->
                                    FilterChip(
                                        selected = state.diameter == d,
                                        onClick = { viewModel.selectDiameter(d) },
                                        label = { Text(d.shortLabel, fontFamily = FontFamily.Monospace) }
                                    )
                                }
                                PaperFormat.entries.forEach { pf ->
                                    FilterChip(
                                        selected = state.paperFormat == pf,
                                        onClick = { if (state.paperFormat != pf) viewModel.togglePaperFormat() },
                                        label = { Text(pf.key) }
                                    )
                                }
                            }

                            HorizontalDivider(color = HairlineBorder)
                            OutlinedButton(
                                onClick = { onDismiss(); onRerunOnboarding() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isEn) "Re-run Welcome Setup Wizard" else "重新运行新手选择向导", fontSize = 12.sp)
                            }
                        }
                        1 -> {
                            Text(if (isEn) "Default Creation Flow" else "默认出图方式", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    ConvertPipelineRoute.OFFLINE_FALLBACK to (if (isEn) "Direct Photo" else "照片直转"),
                                    ConvertPipelineRoute.AI_FIRST to (if (isEn) "AI Redraw" else "AI 萌化重绘"),
                                    ConvertPipelineRoute.PIXEL_ALIGN to (if (isEn) "Align Pixel Art" else "像素图对齐")
                                ).forEach { (r, lbl) ->
                                    FilterChip(
                                        selected = aiState.route == r,
                                        onClick = { viewModel.setPreferredRoute(r) },
                                        label = { Text(lbl, fontSize = 12.sp) }
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Max Colors" else "最大用色数上限", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                Text("${state.maxColors}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                            }
                            Slider(
                                value = state.maxColors.toFloat(),
                                onValueChange = { viewModel.updateConvertSettings(maxColors = it.roundToInt()) },
                                valueRange = 6f..28f
                            )

                            SettingSwitchRow(
                                label = if (isEn) "Protect Whites (Avoid Green Cast)" else "防白毛偏绿",
                                checked = state.suppressGreenCast,
                                onToggle = { viewModel.updateConvertSettings(suppressGreenCast = it) }
                            )
                            SettingSwitchRow(
                                label = if (isEn) "Bright Eyes Enhancement" else "圆眼高光优化",
                                checked = state.smoothEyes,
                                onToggle = { viewModel.updateConvertSettings(smoothEyes = it) }
                            )
                            SettingSwitchRow(
                                label = if (isEn) "Add 1-Bead Dark Outline" else "主体加 1 格深灰描边",
                                checked = state.addOutline,
                                onToggle = { viewModel.updateConvertSettings(addOutline = it) }
                            )
                            SettingSwitchRow(
                                label = if (isEn) "Soft OKLab Dithering" else "柔光阶梯抖动",
                                checked = state.ditherAtkinson,
                                onToggle = { viewModel.updateConvertSettings(ditherAtkinson = it) }
                            )
                        }
                        2 -> {
                            Text(if (isEn) "AI Image API (Optional)" else "AI 生图接口配置（可选）", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Text(
                                if (aiState.config.hasKey) {
                                    if (isEn) "Connected: ${aiState.config.model}" else "已配置模型：${aiState.config.model}"
                                } else {
                                    if (isEn) "No API key set — you can still copy prompts for external generators." else "不配 Key 也可以直接复制提示词到免费 AI 平台生图后导回。"
                                },
                                fontSize = 11.5.sp,
                                color = InkMuted
                            )
                            Button(
                                onClick = { onDismiss(); viewModel.ai.openSettingsDialog() },
                                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isEn) "Configure AI Protocol & Key" else "配置 API 协议与 Key", fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = HairlineBorder)
                            Text(
                                "${if (isEn) "App Version" else "当前版本"}: v${state.appVersionName} (Build ${state.appVersionCode})",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkMuted
                            )
                            OutlinedButton(
                                onClick = { onDismiss(); viewModel.openAboutUpdateDialog() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (state.hasAvailableUpdate) (if (isEn) "Update Available · Tap to View" else "发现新版本 · 查看更新")
                                    else (if (isEn) "Check App Updates & About" else "检查更新与关于"),
                                    color = if (state.hasAvailableUpdate) TerracottaAccent else InkCharcoal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.5.sp, color = InkCharcoal)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

private data class OnboardingChoice(
    val brand: BeadBrand,
    val diameter: BeadDiameter,
    val language: AppLanguage,
    val paperFormat: PaperFormat
)
