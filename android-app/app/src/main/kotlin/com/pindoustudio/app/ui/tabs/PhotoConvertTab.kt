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
import com.pindoustudio.app.model.DOMESTIC_BOARD_PRESETS
import com.pindoustudio.app.model.calcPhysicalSpec
import com.pindoustudio.app.ui.GalleryImagePickerContract
import com.pindoustudio.app.ui.ImageCropDialog
import com.pindoustudio.app.ui.PindouUiState
import com.pindoustudio.app.ui.PindouViewModel
import com.pindoustudio.app.ui.ai.AiRedrawFreedomStudio
import com.pindoustudio.app.ui.ai.AiSettingsDialog
import com.pindoustudio.app.ui.ai.PipelineRouteSelector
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
    viewModel: PindouViewModel
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = GalleryImagePickerContract()
    ) { uri ->
        if (uri != null) viewModel.setConvertSourceUri(uri)
    }
    val aiState by viewModel.aiState.collectAsState()
    val isEn = state.language == AppLanguage.EN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            onClick = { viewModel.openExternalImportDialog() },
            colors = CardDefaults.cardColors(containerColor = SageSoft),
            border = BorderStroke(1.dp, SageCompletion.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isEn) "Have an existing Pattern Sheet / AI Pixel Image?" else "已有拼豆图纸 / AI 像素画 / 成品照？",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = SageCompletion
                    )
                    Text(
                        if (isEn) "Auto-detect grid & ungridded pixel pitch → 1:1 grid lock" else "自动识别网格与无网格像素节距 · 1:1 精准落格 →",
                        fontSize = 11.5.sp,
                        color = InkCharcoal
                    )
                }
                Text(if (isEn) "Import" else "去识别", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = SageCompletion)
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

        PipelineRouteSelector(
            activeRoute = aiState.route,
            isEn = isEn,
            onSelect = viewModel.ai::selectRoute
        )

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
                Text(if (isEn) "Offline Conversion Mode" else "转换算法模式", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        ConvertMode.entries.forEach { mode ->
            val active = state.convertMode == mode
            Card(
                onClick = {
                    viewModel.updateConvertSettings(
                        mode = mode,
                        addOutline = mode == ConvertMode.CUTOUT_OUTLINE
                    )
                },
                colors = CardDefaults.cardColors(containerColor = if (active) TerracottaSoft else CraftSurface),
                border = BorderStroke(1.dp, if (active) TerracottaAccent else HairlineBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(AppStrings.convModeLabel(mode, isEn), fontWeight = FontWeight.Bold, color = if (active) TerracottaAccent else InkCharcoal)
                    Text(AppStrings.convModeDesc(mode, isEn), fontSize = 12.sp, color = InkMuted)
                }
            }
        }

        Text(if (isEn) "Quantization & Abstraction Engine" else "量化与像素抽象引擎", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConvertStyle.entries.forEach { style ->
                val active = state.convertStyle == style
                FilterChip(
                    selected = active,
                    onClick = { viewModel.updateConvertSettings(style = style) },
                    label = { Text(AppStrings.convStyleLabel(style, isEn), fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) }
                )
            }
        }
        Text(AppStrings.convStyleDesc(state.convertStyle, isEn), fontSize = 11.5.sp, color = InkMuted)

        val targetSpec = calcPhysicalSpec(state.targetWidth, state.targetHeight, state.diameter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (isEn) "Target Bead Grid" else "目标拼豆尺寸", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                "${state.targetWidth}×${state.targetHeight} · ${AppStrings.formatPhysicalHeadline(targetSpec, isEn)}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = TerracottaAccent
            )
        }
        val longestEdgeNow = max(state.targetWidth, state.targetHeight)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DOMESTIC_BOARD_PRESETS.forEach { p ->
                FilterChip(
                    selected = longestEdgeNow == p.width,
                    onClick = { viewModel.selectLongestEdgePreset(p.width) },
                    label = {
                        Text(
                            if (state.lockConvertAspect) {
                                if (isEn) "Edge ${p.width}" else "最长边 ${p.width}格"
                            } else "${p.width}×${p.height}",
                            fontFamily = FontFamily.Monospace
                        )
                    }
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CraftSurface),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isEn) "Lock Aspect Ratio to Crop" else "按裁剪比例自适应长方形格数", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = state.lockConvertAspect,
                        onCheckedChange = viewModel::toggleLockConvertAspect
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Grid Width" else "宽度格数", fontSize = 12.sp, color = InkMuted)
                    Text("${state.targetWidth}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = InkCharcoal)
                }
                Slider(
                    value = state.targetWidth.toFloat(),
                    onValueChange = { viewModel.updateConvertSettings(width = it.roundToInt(), lockAspect = false) },
                    valueRange = 12f..128f
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Grid Height" else "高度格数", fontSize = 12.sp, color = InkMuted)
                    Text("${state.targetHeight}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = InkCharcoal)
                }
                Slider(
                    value = state.targetHeight.toFloat(),
                    onValueChange = { viewModel.updateConvertSettings(height = it.roundToInt(), lockAspect = false) },
                    valueRange = 12f..128f
                )
                HorizontalDivider(color = HairlineBorder)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Max Colors" else "最大用色上限", fontWeight = FontWeight.SemiBold)
                    Text("${state.maxColors}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                }
                Slider(
                    value = state.maxColors.toFloat(),
                    onValueChange = { viewModel.updateConvertSettings(maxColors = it.roundToInt()) },
                    valueRange = 6f..28f
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Protect Whites (Avoid Green/Olive Cast)" else "抑制白毛偏绿 (排除 G15/H18/M1-7)", fontSize = 12.5.sp)
                    Switch(
                        checked = state.suppressGreenCast,
                        onCheckedChange = { viewModel.updateConvertSettings(suppressGreenCast = it) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Bright Eyes (Black Pupil + White Glint)" else "灵动大眼优化（纯黑瞳孔+眼神高光）", fontSize = 12.5.sp)
                    Switch(
                        checked = state.smoothEyes,
                        onCheckedChange = { viewModel.updateConvertSettings(smoothEyes = it) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(if (isEn) "Soft OKLab Dither (Atkinson 75%)" else "柔光阶梯抖动 (OKLab Atkinson 75%)", fontSize = 12.5.sp)
                        Text(if (isEn) "Off by default for crisp flat bead blocks" else "低色数下平滑渐变与发丝光影，默认关闭以保色块利落", fontSize = 11.sp, color = InkMuted)
                    }
                    Switch(
                        checked = state.ditherAtkinson,
                        onCheckedChange = { viewModel.updateConvertSettings(ditherAtkinson = it) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Add 1-Bead Charcoal Outline" else "外圈加 1 格 H5 炭灰描边", fontSize = 12.5.sp)
                    Switch(
                        checked = state.addOutline,
                        onCheckedChange = { viewModel.updateConvertSettings(addOutline = it) }
                    )
                }
                if (state.convertMode == ConvertMode.CUTOUT_OUTLINE) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(if (isEn) "Deep Subject Cutout" else "深度去底（只留萌宠/纯主体）", fontSize = 12.5.sp)
                            Text(if (isEn) "Strips secondary floor/bed corners for charms" else "开启后自动剥离纸箱/床单边角，保留悬空贴纸", fontSize = 11.sp, color = InkMuted)
                        }
                        Switch(
                            checked = state.stripSecondaryBg,
                            onCheckedChange = { viewModel.updateConvertSettings(stripSecondaryBg = it) }
                        )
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
