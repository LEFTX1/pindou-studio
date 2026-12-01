package com.pindoustudio.app.ui.tabs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.engine.ExternalImportHint
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.ConvertMode
import com.pindoustudio.app.model.ConvertStyle
import com.pindoustudio.app.model.calcPhysicalSpec
import com.pindoustudio.app.ui.GalleryImagePickerContract
import com.pindoustudio.app.ui.ImageCropDialog
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.PindouViewModel
import com.pindoustudio.app.ui.ai.AiRedrawFreedomStudio
import com.pindoustudio.app.ui.ai.AiSettingsDialog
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
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
internal fun PhotoConvertTab(
    state: PindouUiState,
    viewModel: PindouViewModel,
    onOpenSettings: () -> Unit
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = GalleryImagePickerContract()
    ) { uri ->
        if (uri != null) viewModel.setConvertSourceUri(uri)
    }
    val aiState by viewModel.aiState.collectAsState()
    val isEn = state.language == AppLanguage.EN
    var showCustomGrid by remember { mutableStateOf(false) }
    var showAdvancedTuning by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = CraftSurface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    AppStrings.routeLabel(aiState.route, isEn),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = InkCharcoal
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { viewModel.openExternalImportDialog() },
                        shape = RoundedCornerShape(7.dp),
                        color = SageSoft
                    ) {
                        Text(
                            if (isEn) "OCR Chart" else "识别图纸",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SageCompletion,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(7.dp),
                        color = TerracottaSoft
                    ) {
                        Text(
                            if (isEn) "Mode ▾" else "切模式 ▾",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TerracottaAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CraftSurface),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val bmp = state.convertPreviewBmp
                if (bmp != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ParchmentBg)
                            .clickable { viewModel.openConvertCropDialog() }
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Source Preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = InkCharcoal.copy(alpha = 0.78f)
                        ) {
                            Text(
                                if (state.isConvertCropped) {
                                    if (isEn) "Cropped ${bmp.width}×${bmp.height} · Adjust" else "已框选 ${bmp.width}×${bmp.height} · 调整"
                                } else {
                                    if (isEn) "Tap to crop region" else "点击放大框选区域"
                                },
                                color = Color.White,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${if (isEn) "Photo" else "当前图片"}：${state.convertSourceName}",
                            fontSize = 12.sp,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.isConvertCropped) {
                            TextButton(
                                onClick = viewModel::resetConvertCropToOriginal,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(if (isEn) "Reset Crop" else "恢复原图", fontSize = 11.5.sp, color = TerracottaAccent)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.openConvertCropDialog() },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, TerracottaAccent)
                        ) {
                            Text(if (isEn) "Zoom Crop" else "放大框选", color = TerracottaAccent, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = { photoPicker.launch(Unit) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isEn) "Pick Photo" else "从相册换图")
                        }
                    }
                }
                OutlinedTextField(
                    value = state.convertWorkTitle,
                    onValueChange = viewModel::updateConvertWorkTitle,
                    label = { Text(if (isEn) "Pattern Name (optional)" else "作品名称（选填）") },
                    placeholder = { Text(if (isEn) "e.g. Chibi Box Cat" else "例如：蓝床单小白猫") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (aiState.route) {
            ConvertPipelineRoute.AI_FIRST -> {
                AiRedrawFreedomStudio(
                    aiState = aiState,
                    diameter = state.diameter,
                    brand = state.brand,
                    isEn = isEn,
                    sourceBmpProvider = { state.convertPreviewBmp },
                    onSelectLongestEdge = viewModel::selectLongestEdgePreset,
                    onDecodeAiUri = { uri -> viewModel.ai.importExternalAiBitmapFromUri(uri, state.convertWorkTitle) },
                    onOpenAiSettings = viewModel.ai::openSettingsDialog,
                    onRunAiRedraw = {
                        val src = state.convertPreviewBmp ?: return@AiRedrawFreedomStudio
                        viewModel.ai.runAiRedraw(src, state.convertWorkTitle)
                    },
                    onCopyPrompt = viewModel.ai::copyPromptToClipboard,
                    onUpdateCust = viewModel.ai::updateCustomization,
                    onUpdateStage2 = { opts -> viewModel.ai.updateStage2Options(opts.copy(brand = state.brand), state.convertWorkTitle) },
                    onCommitToCanvas = { viewModel.ai.applyStage2PatternToCanvas(state.convertPreviewBmp) }
                )
            }
            ConvertPipelineRoute.PIXEL_ALIGN -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SageSoft),
                    border = BorderStroke(1.dp, SageCompletion.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            if (isEn) "Import AI / Ungridded Pixel Art · 1:1 Pitch Lock" else "已有 AI / 无网格像素画 · 1:1 节距无损入格",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = SageCompletion
                        )
                        Text(
                            if (isEn) "FFT spectral pitch & sub-pixel phase scanner recovers exact sprites (e.g. 90×50 / 80×60) with free resize, color cap & backdrop strip."
                            else "自动用 FFT 频谱与亚节距相位扫描还原原生像素网格（如 90×50 / 100×100），支持自定改格数、自由控色与一键去白底。",
                            fontSize = 12.sp,
                            color = InkCharcoal
                        )
                        val externalAiPicker = rememberLauncherForActivityResult(
                            contract = GalleryImagePickerContract()
                        ) { uri ->
                            if (uri != null) {
                                viewModel.ai.selectRoute(ConvertPipelineRoute.AI_FIRST)
                                viewModel.ai.importExternalAiBitmapFromUri(uri, state.convertWorkTitle)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { externalAiPicker.launch(Unit) },
                                colors = ButtonDefaults.buttonColors(containerColor = SageCompletion),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isEn) "Pick Pixel Image" else "从相册导入像素图精调", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                            OutlinedButton(
                                onClick = { viewModel.openExternalImportDialog(ExternalImportHint.PIXEL_ART) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (isEn) "Chart OCR Dialog" else "历史图纸识别弹窗", fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
            ConvertPipelineRoute.OFFLINE_FALLBACK -> {
                val targetSpec = calcPhysicalSpec(state.targetWidth, state.targetHeight, state.diameter)
                val longestEdgeNow = max(state.targetWidth, state.targetHeight)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isEn) "1. Finished Size" else "1. 选择成品尺寸", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "${state.targetWidth}×${state.targetHeight} · ${AppStrings.formatPhysicalHeadline(targetSpec, isEn)}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = TerracottaAccent
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        29 to (if (isEn) "Mini · 29" else "迷你小号 · 29"),
                        52 to (if (isEn) "Standard · 52" else "日常中号 · 52"),
                        72 to (if (isEn) "Large · 72" else "精致大号 · 72")
                    ).forEach { (size, label) ->
                        val active = longestEdgeNow == size
                        Card(
                            onClick = { viewModel.selectLongestEdgePreset(size) },
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = if (active) TerracottaSoft else CraftSurface),
                            border = BorderStroke(1.dp, if (active) TerracottaAccent else HairlineBorder)
                        ) {
                            Text(
                                label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) TerracottaAccent else InkCharcoal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showCustomGrid = !showCustomGrid },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isEn) "Custom Width / Height" else "自定义宽高格数",
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                    Text(if (showCustomGrid) "▲" else "▼", fontSize = 11.sp, color = TerracottaAccent)
                }
                if (showCustomGrid) {
                    Card(colors = CardDefaults.cardColors(containerColor = CraftSurface), border = BorderStroke(1.dp, HairlineBorder)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isEn) "Lock Aspect Ratio" else "按裁剪比例自适应", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Switch(checked = state.lockConvertAspect, onCheckedChange = viewModel::toggleLockConvertAspect)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Width" else "宽", fontSize = 12.sp, color = InkMuted)
                                Text("${state.targetWidth}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = state.targetWidth.toFloat(),
                                onValueChange = { viewModel.updateConvertSettings(width = it.roundToInt(), lockAspect = false) },
                                valueRange = 12f..128f
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Height" else "高", fontSize = 12.sp, color = InkMuted)
                                Text("${state.targetHeight}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = state.targetHeight.toFloat(),
                                onValueChange = { viewModel.updateConvertSettings(height = it.roundToInt(), lockAspect = false) },
                                valueRange = 12f..128f
                            )
                        }
                    }
                }

                Text(if (isEn) "2. Pattern Look" else "2. 画面风格", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(ConvertMode.PHOTO_FUSION, ConvertStyle.PIXEL_ART_CEL, if (isEn) "Clean Blocks" else "卡通色块"),
                        Triple(ConvertMode.PHOTO_FUSION, ConvertStyle.PHOTO_REFINED, if (isEn) "True Photo" else "还原原图"),
                        Triple(ConvertMode.CUTOUT_OUTLINE, ConvertStyle.PIXEL_ART_CEL, if (isEn) "Charm Cutout" else "抠图挂件")
                    ).forEach { (mode, style, label) ->
                        val active = if (mode == ConvertMode.CUTOUT_OUTLINE) {
                            state.convertMode == ConvertMode.CUTOUT_OUTLINE
                        } else {
                            state.convertMode == ConvertMode.PHOTO_FUSION && (
                                state.convertStyle == style ||
                                    (style == ConvertStyle.PIXEL_ART_CEL && state.convertStyle != ConvertStyle.PHOTO_REFINED)
                                )
                        }
                        Card(
                            onClick = {
                                viewModel.updateConvertSettings(
                                    mode = mode,
                                    style = style,
                                    addOutline = mode == ConvertMode.CUTOUT_OUTLINE
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = if (active) TerracottaSoft else CraftSurface),
                            border = BorderStroke(1.dp, if (active) TerracottaAccent else HairlineBorder)
                        ) {
                            Text(
                                label,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) TerracottaAccent else InkCharcoal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                if (state.convertMode == ConvertMode.CUTOUT_OUTLINE) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Deep Subject Cutout" else "深度去底（只留主体贴纸）", fontSize = 12.5.sp)
                        Switch(checked = state.stripSecondaryBg, onCheckedChange = { viewModel.updateConvertSettings(stripSecondaryBg = it) })
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showAdvancedTuning = !showAdvancedTuning },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isEn) "Fine Tuning (Colors / Outline / Dither)" else "更多效果微调（色数 / 描边 / 护眼）",
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                    Text(if (showAdvancedTuning) "▲" else "▼", fontSize = 11.sp, color = TerracottaAccent)
                }
                if (showAdvancedTuning) {
                    Card(colors = CardDefaults.cardColors(containerColor = CraftSurface), border = BorderStroke(1.dp, HairlineBorder)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ConvertStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = state.convertStyle == style,
                                        onClick = { viewModel.updateConvertSettings(style = style) },
                                        label = { Text(AppStrings.convStyleLabel(style, isEn), fontSize = 11.5.sp) }
                                    )
                                }
                            }
                            HorizontalDivider(color = HairlineBorder)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (isEn) "Max Colors" else "最大用色上限", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                                Text("${state.maxColors}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                            }
                            Slider(
                                value = state.maxColors.toFloat(),
                                onValueChange = { viewModel.updateConvertSettings(maxColors = it.roundToInt()) },
                                valueRange = 6f..28f
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isEn) "Protect Whites" else "防白毛偏绿", fontSize = 12.5.sp)
                                Switch(checked = state.suppressGreenCast, onCheckedChange = { viewModel.updateConvertSettings(suppressGreenCast = it) })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isEn) "Bright Eyes" else "圆眼高光优化", fontSize = 12.5.sp)
                                Switch(checked = state.smoothEyes, onCheckedChange = { viewModel.updateConvertSettings(smoothEyes = it) })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isEn) "Soft OKLab Dither" else "柔光阶梯抖动", fontSize = 12.5.sp)
                                Switch(checked = state.ditherAtkinson, onCheckedChange = { viewModel.updateConvertSettings(ditherAtkinson = it) })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isEn) "1-Bead Dark Outline" else "外圈加 1 格深灰描边", fontSize = 12.5.sp)
                                Switch(checked = state.addOutline, onCheckedChange = { viewModel.updateConvertSettings(addOutline = it) })
                            }
                        }
                    }
                }

        Button(
            onClick = viewModel::runOfflineConversion,
            enabled = !state.isConverting,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
        ) {
            if (state.isConverting) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CraftSurface, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text(if (isEn) "Generating Offline Pattern…" else "正在离线量化生成…")
            } else {
                Text(
                    if (isEn) "Generate ${state.brand.localizedLabel(true)} Pattern Offline" else "开始离线生成 ${state.brand.label} 拼豆图纸",
                    fontWeight = FontWeight.Bold
                )
            }
        }
            }
        }
    }

    if (aiState.showSettingsDialog) {
        AiSettingsDialog(
            state = aiState,
            isEn = isEn,
            onSave = viewModel.ai::saveEndpointConfig,
            onTest = viewModel.ai::testEndpointConfig,
            onDismiss = viewModel.ai::dismissSettingsDialog
        )
    }

    val cropSrc = state.convertOriginalBmp ?: state.convertPreviewBmp
    if (state.showConvertCropDialog && cropSrc != null) {
        ImageCropDialog(
            sourceBitmap = cropSrc,
            title = if (isEn) "Crop Target Area" else "放大框选目标区域",
            onConfirmCrop = viewModel::applyConvertCrop,
            onUseOriginal = viewModel::resetConvertCropToOriginal,
            onDismiss = viewModel::dismissConvertCropDialog
        )
    }
}
