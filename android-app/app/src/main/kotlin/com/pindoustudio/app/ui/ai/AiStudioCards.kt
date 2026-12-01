package com.pindoustudio.app.ui.ai

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pindoustudio.app.engine.ai.AiBgStrategy
import com.pindoustudio.app.engine.ai.AiContourMode
import com.pindoustudio.app.engine.ai.AiEyeStylePreset
import com.pindoustudio.app.engine.ai.AiPixelStylePreset
import com.pindoustudio.app.engine.ai.AiPromptBuilder
import com.pindoustudio.app.engine.ai.AiStudioState
import com.pindoustudio.app.engine.ai.ConvertPipelineRoute
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.DOMESTIC_BOARD_PRESETS
import com.pindoustudio.app.model.calcPhysicalSpec
import com.pindoustudio.app.ui.GalleryImagePickerContract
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
internal fun PipelineRouteSelector(
    activeRoute: ConvertPipelineRoute,
    isEn: Boolean = false,
    onSelect: (ConvertPipelineRoute) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(if (isEn) "Conversion Workflow" else "转换管线选择", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkCharcoal)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConvertPipelineRoute.entries.forEach { route ->
                val selected = activeRoute == route
                Card(
                    onClick = { onSelect(route) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            if (route == ConvertPipelineRoute.AI_FIRST) TerracottaSoft else SageSoft
                        } else CraftSurface
                    ),
                    border = BorderStroke(
                        1.2.dp,
                        if (selected) {
                            if (route == ConvertPipelineRoute.AI_FIRST) TerracottaAccent else SageCompletion
                        } else HairlineBorder
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            AppStrings.routeLabel(route, isEn),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (selected) InkCharcoal else InkMuted
                        )
                        Text(
                            AppStrings.routeBadge(route, isEn),
                            fontSize = 10.5.sp,
                            color = if (selected && route == ConvertPipelineRoute.AI_FIRST) TerracottaAccent else InkMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AiRedrawFreedomStudio(
    aiState: AiStudioState,
    diameter: BeadDiameter,
    brand: BeadBrand = BeadBrand.MARD,
    isEn: Boolean = false,
    sourceBmpProvider: () -> android.graphics.Bitmap?,
    onSelectLongestEdge: (Int) -> Unit,
    onDecodeAiUri: (android.net.Uri) -> Unit,
    onOpenAiSettings: () -> Unit,
    onRunAiRedraw: () -> Unit,
    onCopyPrompt: () -> Unit,
    onUpdateCust: (
        stylePreset: AiPixelStylePreset?,
        chibiLevel: Float?,
        eyePreset: AiEyeStylePreset?,
        contourMode: AiContourMode?,
        bgStrategy: AiBgStrategy?,
        targetW: Int?,
        targetH: Int?,
        maxColors: Int?,
        preserveNotes: String?,
        customPromptOverride: String?,
        clearCustomPrompt: Boolean
    ) -> Unit,
    onUpdateStage2: (com.pindoustudio.app.engine.ai.Stage2FreedomOptions) -> Unit,
    onCommitToCanvas: () -> Unit
) {
    val cust = aiState.customization
    var showPromptEditor by remember { mutableStateOf(false) }
    val aiImagePicker = rememberLauncherForActivityResult(
        contract = GalleryImagePickerContract()
    ) { uri ->
        if (uri != null) onDecodeAiUri(uri)
    }

    // Step 2: AI Pixel-Art Prompt & Generation Controls
    Card(
        colors = CardDefaults.cardColors(containerColor = CraftSurface),
        border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isEn) "Step 2 · AI Pixel Redraw (Customizable)" else "第 2 步 · AI 像素风精绘（高度自由）",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TerracottaAccent
                    )
                    Text(
                        if (aiState.config.hasKey) {
                            if (isEn) "Configured: ${AppStrings.protoLabel(aiState.config.protocol, true)} (${aiState.config.model})"
                            else "已配置：${aiState.config.protocol.label} (${aiState.config.model})"
                        } else {
                            if (isEn) "No API key yet: set BYOK endpoint or copy Prompt for free external generation"
                            else "未配置 Key：可点右侧配置接口，或复制 Prompt 外部生图导入"
                        },
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
                OutlinedButton(onClick = onOpenAiSettings) {
                    Text(
                        if (aiState.config.hasKey) (if (isEn) "API Setup" else "接口设置") else (if (isEn) "Set Key" else "配 API"),
                        fontSize = 11.5.sp
                    )
                }
            }

            Text(if (isEn) "Pixel Art Style" else "画风预设", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiPixelStylePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = cust.stylePreset == preset,
                        onClick = { onUpdateCust(preset, null, null, null, null, null, null, null, null, null, false) },
                        label = { Text(AppStrings.styleLabel(preset, isEn), fontSize = 12.sp) }
                    )
                }
            }
            Text(AppStrings.styleDesc(cust.stylePreset, isEn), fontSize = 11.sp, color = InkMuted)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isEn) "Chibi Cuteness / Faithfulness" else "Q版萌化 / 原图忠实度", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        cust.chibiLevel >= 0.65f -> if (isEn) "Strong Chibi" else "强 Q 版萌系"
                        cust.chibiLevel >= 0.35f -> if (isEn) "Balanced Cute" else "适度圆润俏皮"
                        else -> if (isEn) "100% Faithful" else "100% 忠实原图"
                    },
                    fontSize = 11.5.sp,
                    color = TerracottaAccent
                )
            }
            Slider(
                value = cust.chibiLevel,
                onValueChange = { onUpdateCust(null, it, null, null, null, null, null, null, null, null, false) },
                valueRange = 0f..1f
            )

            Text(if (isEn) "Eyes & Expression" else "眼部与神态精修", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiEyeStylePreset.entries.forEach { eye ->
                    FilterChip(
                        selected = cust.eyePreset == eye,
                        onClick = { onUpdateCust(null, null, eye, null, null, null, null, null, null, null, false) },
                        label = { Text(AppStrings.eyeLabel(eye, isEn), fontSize = 11.5.sp) }
                    )
                }
            }

            Text(if (isEn) "Outline & Backdrop" else "轮廓描边 & 背景策略", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiContourMode.entries.forEach { cm ->
                    FilterChip(
                        selected = cust.contourMode == cm,
                        onClick = { onUpdateCust(null, null, null, cm, null, null, null, null, null, null, false) },
                        label = { Text(AppStrings.contourLabel(cm, isEn), fontSize = 11.5.sp) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiBgStrategy.entries.forEach { bg ->
                    FilterChip(
                        selected = cust.bgStrategy == bg,
                        onClick = { onUpdateCust(null, null, null, null, bg, null, null, null, null, null, false) },
                        label = { Text(AppStrings.bgLabel(bg, isEn), fontSize = 11.5.sp) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isEn) "Target Bead Resolution" else "目标像素尺度", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (isEn) "${cust.targetW}×${cust.targetH} · ${cust.maxColors} colors" else "${cust.targetW}×${cust.targetH} · ${cust.maxColors}色",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    color = TerracottaAccent
                )
            }
            val longest = max(cust.targetW, cust.targetH)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DOMESTIC_BOARD_PRESETS.forEach { p ->
                    FilterChip(
                        selected = longest == p.width,
                        onClick = { onSelectLongestEdge(p.width) },
                        label = { Text(if (isEn) "${p.width}p" else "${p.width}格", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = cust.preserveNotes,
                onValueChange = { onUpdateCust(null, null, null, null, null, null, null, null, it, null, false) },
                label = { Text(if (isEn) "Custom preservation notes (e.g. keep bow, text, pink nose)" else "自定义额外提示词（如：保留头顶文字、粉鼻头、蝴蝶结）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth().clickable { showPromptEditor = !showPromptEditor },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${if (isEn) "Calibrated Prompt" else "实时标定 Prompt"}：${AiPromptBuilder.summarizeTag(cust, isEn)}",
                    fontSize = 11.sp,
                    color = SageCompletion,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (showPromptEditor) (if (isEn) "Hide ▲" else "收起 Prompt ▲") else (if (isEn) "Edit ▼" else "编辑 Prompt ▼"),
                    fontSize = 11.sp,
                    color = TerracottaAccent
                )
            }

            if (showPromptEditor) {
                OutlinedTextField(
                    value = aiState.generatedPrompt,
                    onValueChange = { onUpdateCust(null, null, null, null, null, null, null, null, null, it, false) },
                    label = { Text(if (isEn) "Editable Prompt" else "完整可编辑 Prompt") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                if (cust.customPromptOverride != null) {
                    TextButton(onClick = { onUpdateCust(null, null, null, null, null, null, null, null, null, null, true) }) {
                        Text(if (isEn) "Reset to synced dials" else "恢复自动同步参数", fontSize = 11.5.sp)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCopyPrompt, modifier = Modifier.weight(1f)) {
                    Text(if (isEn) "Copy Prompt" else "复制 Prompt", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { aiImagePicker.launch(Unit) }, modifier = Modifier.weight(1f)) {
                    Text(if (isEn) "Import AI Image" else "导入 AI 图", fontSize = 12.sp)
                }
            }

            Button(
                onClick = onRunAiRedraw,
                enabled = !aiState.isGeneratingAi && sourceBmpProvider() != null,
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                if (aiState.isGeneratingAi) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CraftSurface, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEn) "Generating Pixel Art…" else "AI 像素风重绘中…")
                } else {
                    Text(
                        if (aiState.aiImageBmp != null) {
                            if (isEn) "Re-roll AI Pixel Art" else "重新抽卡生成 AI 像素图"
                        } else {
                            if (isEn) "Generate AI Pixel Art" else "一键直连 AI 生成像素图"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            aiState.aiErrorText?.let { err ->
                Surface(color = TerracottaSoft, shape = RoundedCornerShape(8.dp)) {
                    Text(err, fontSize = 11.5.sp, color = TerracottaAccent, modifier = Modifier.padding(10.dp))
                }
            }
            aiState.aiStatusText?.let { stTxt ->
                Text(stTxt, fontSize = 11.5.sp, color = SageCompletion, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    // Step 3: Local Alignment & High-Freedom Pattern Customization
    val aiBmp = aiState.aiImageBmp
    val pat = aiState.stage2Pattern
    if (aiBmp != null) {
        val opts = aiState.stage2Options
        Card(
            colors = CardDefaults.cardColors(containerColor = CraftSurface),
            border = BorderStroke(1.2.dp, SageCompletion.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (isEn) "Step 3 · Local Grid Lock & Free Tuning" else "第 3 步 · 本地无损入格与高自由度精调",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SageCompletion
                )
                Text(
                    if (isEn) "Instant offline tuning (zero API cost): grid size, palette cap, denoise, bg removal & outline"
                    else "实时本地调参零 API 消耗：格数 / 色数 / 杂点 / 去底 / 描边即时刷新",
                    fontSize = 11.sp,
                    color = InkMuted
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(8.dp)).background(ParchmentBg)
                        ) {
                            Image(bitmap = aiBmp.asImageBitmap(), contentDescription = "AI Pixel Preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                        }
                        Text(if (isEn) "AI Pixel Image" else "AI 生成像素图", fontSize = 11.sp, color = InkMuted, modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(8.dp)).background(ParchmentBg),
                            contentAlignment = Alignment.Center
                        ) {
                            val prevBmp = aiState.stage2PreviewBmp
                            if (aiState.isRefiningStage2) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            } else if (prevBmp != null) {
                                Image(bitmap = prevBmp.asImageBitmap(), contentDescription = "Aligned Bead Pattern", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                            }
                        }
                        val label = pat?.let { "${it.width}×${it.height} · ${it.cells.filterNotNull().toSet().size}${if (isEn) "c" else "色"}" } ?: "…"
                        Text("${brand.localizedLabel(isEn)} $label", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SageCompletion, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                if (pat != null) {
                    val spec = calcPhysicalSpec(pat.width, pat.height, diameter)
                    Text(
                        "${aiState.stage2Result?.confidenceLabel.orEmpty()} · ${AppStrings.formatPhysicalHeadline(spec, isEn)}",
                        fontSize = 11.sp,
                        color = InkCharcoal
                    )
                }

                HorizontalDivider(color = HairlineBorder)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Auto-Lock Native AI Pitch" else "自动锁定 AI 原生像素节距", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = opts.useNativeDetectedGrid,
                        onCheckedChange = { onUpdateStage2(opts.copy(useNativeDetectedGrid = it, brand = brand)) }
                    )
                }

                if (!opts.useNativeDetectedGrid) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isEn) "Custom Grid Width × Height" else "自定义宽×高格数", fontSize = 12.sp)
                        Text("${opts.customW}×${opts.customH}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                    }
                    Slider(
                        value = opts.customW.toFloat(),
                        onValueChange = { onUpdateStage2(opts.copy(customW = it.roundToInt(), brand = brand)) },
                        valueRange = 12f..128f
                    )
                    Slider(
                        value = opts.customH.toFloat(),
                        onValueChange = { onUpdateStage2(opts.copy(customH = it.roundToInt(), brand = brand)) },
                        valueRange = 12f..128f
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isEn) "Max Palette Colors" else "自由控色上限", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("${opts.maxColors}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                }
                Slider(
                    value = opts.maxColors.toFloat(),
                    onValueChange = { onUpdateStage2(opts.copy(maxColors = it.roundToInt(), brand = brand)) },
                    valueRange = 6f..48f
                )

                Text(if (isEn) "AA / Stray Speckle Cleanup" else "抗锯齿杂点净化强度", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val lvls = if (isEn) listOf(0 to "Raw", 1 to "Gentle", 2 to "Clean Flat") else listOf(0 to "保留原样", 1 to "轻度净噪", 2 to "强力平坦")
                    lvls.forEach { (lvl, lbl) ->
                        FilterChip(
                            selected = opts.denoiseLevel == lvl,
                            onClick = { onUpdateStage2(opts.copy(denoiseLevel = lvl, brand = brand)) },
                            label = { Text(lbl, fontSize = 11.5.sp) }
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Strip Outer Solid Backdrop" else "白底 / 纯色背景自动镂空", fontSize = 12.5.sp)
                    Switch(
                        checked = opts.removeWhiteBg,
                        onCheckedChange = { onUpdateStage2(opts.copy(removeWhiteBg = it, brand = brand)) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Add 1-Bead Charcoal Outline" else "外圈补 1 格 H5 炭灰描边", fontSize = 12.5.sp)
                    Switch(
                        checked = opts.addOutline,
                        onCheckedChange = { onUpdateStage2(opts.copy(addOutline = it, brand = brand)) }
                    )
                }

                Button(
                    onClick = onCommitToCanvas,
                    enabled = pat != null && !aiState.isRefiningStage2,
                    colors = ButtonDefaults.buttonColors(containerColor = SageCompletion),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        if (isEn) "Load into Studio & 1:1 Print PDF" else "载入工作台继续精修 · 1:1 导图打印",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
