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
import com.pindoustudio.app.model.BeadDiameter
import com.pindoustudio.app.model.DOMESTIC_BOARD_PRESETS
import com.pindoustudio.app.model.calcPhysicalSpec
import com.pindoustudio.app.ui.GalleryImagePickerContract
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
    onSelect: (ConvertPipelineRoute) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("转换管线选择", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkCharcoal)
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
                            route.label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = if (selected) InkCharcoal else InkMuted
                        )
                        Text(
                            route.badge,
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
                    Text("第 2 步 · AI 像素风精绘（高度自由）", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TerracottaAccent)
                    Text(
                        if (aiState.config.hasKey) "已配置：${aiState.config.protocol.label} (${aiState.config.model})"
                        else "未配置 Key：可点右侧配置接口，或复制 Prompt 外部生图导入",
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
                OutlinedButton(onClick = onOpenAiSettings) {
                    Text(if (aiState.config.hasKey) "接口设置" else "配 API", fontSize = 11.5.sp)
                }
            }

            Text("画风预设", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiPixelStylePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = cust.stylePreset == preset,
                        onClick = { onUpdateCust(preset, null, null, null, null, null, null, null, null, null, false) },
                        label = { Text(preset.label, fontSize = 12.sp) }
                    )
                }
            }
            Text(cust.stylePreset.desc, fontSize = 11.sp, color = InkMuted)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Q版萌化 / 原图忠实度", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        cust.chibiLevel >= 0.65f -> "强 Q 版萌系"
                        cust.chibiLevel >= 0.35f -> "适度圆润俏皮"
                        else -> "100% 忠实原图"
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

            Text("眼部与神态精修", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiEyeStylePreset.entries.forEach { eye ->
                    FilterChip(
                        selected = cust.eyePreset == eye,
                        onClick = { onUpdateCust(null, null, eye, null, null, null, null, null, null, null, false) },
                        label = { Text(eye.label, fontSize = 11.5.sp) }
                    )
                }
            }

            Text("轮廓描边 & 背景策略", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiContourMode.entries.forEach { cm ->
                    FilterChip(
                        selected = cust.contourMode == cm,
                        onClick = { onUpdateCust(null, null, null, cm, null, null, null, null, null, null, false) },
                        label = { Text(cm.label, fontSize = 11.5.sp) }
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
                        label = { Text(bg.label, fontSize = 11.5.sp) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("目标像素尺度", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("${cust.targetW}×${cust.targetH} · ${cust.maxColors}色", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = TerracottaAccent)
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
                        label = { Text("${p.width}格", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = cust.preserveNotes,
                onValueChange = { onUpdateCust(null, null, null, null, null, null, null, null, it, null, false) },
                label = { Text("自定义额外提示词（如：保留头顶白字干嘛、粉鼻头、蝴蝶结）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth().clickable { showPromptEditor = !showPromptEditor },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "实时标定 Prompt：${AiPromptBuilder.summarizeTag(cust)}",
                    fontSize = 11.sp,
                    color = SageCompletion,
                    modifier = Modifier.weight(1f)
                )
                Text(if (showPromptEditor) "收起 Prompt ▲" else "编辑 Prompt ▼", fontSize = 11.sp, color = TerracottaAccent)
            }

            if (showPromptEditor) {
                OutlinedTextField(
                    value = aiState.generatedPrompt,
                    onValueChange = { onUpdateCust(null, null, null, null, null, null, null, null, null, it, false) },
                    label = { Text("完整可编辑 Prompt") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                if (cust.customPromptOverride != null) {
                    TextButton(onClick = { onUpdateCust(null, null, null, null, null, null, null, null, null, null, true) }) {
                        Text("恢复自动同步参数", fontSize = 11.5.sp)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCopyPrompt, modifier = Modifier.weight(1f)) {
                    Text("复制 Prompt", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { aiImagePicker.launch(Unit) }, modifier = Modifier.weight(1f)) {
                    Text("导入 AI 图", fontSize = 12.sp)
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
                    Text("AI 像素风重绘中…")
                } else {
                    Text(
                        if (aiState.aiImageBmp != null) "重新抽卡生成 AI 像素图" else "一键直连 AI 生成像素图",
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
                Text("第 3 步 · 本地无损入格与高自由度精调", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = SageCompletion)
                Text("实时本地调参零 API 消耗：格数 / 色数 / 杂点 / 去底 / 描边即时刷新", fontSize = 11.sp, color = InkMuted)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(8.dp)).background(ParchmentBg)
                        ) {
                            Image(bitmap = aiBmp.asImageBitmap(), contentDescription = "AI像素原图", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                        }
                        Text("AI 生成像素图", fontSize = 11.sp, color = InkMuted, modifier = Modifier.padding(top = 4.dp))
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
                                Image(bitmap = prevBmp.asImageBitmap(), contentDescription = "MARD 落格效果", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                            }
                        }
                        val label = pat?.let { "${it.width}×${it.height} · ${it.cells.filterNotNull().toSet().size}色" } ?: "计算中…"
                        Text("MARD 图纸 $label", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = SageCompletion, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                if (pat != null) {
                    val spec = calcPhysicalSpec(pat.width, pat.height, diameter)
                    Text(
                        "${aiState.stage2Result?.confidenceLabel.orEmpty()} · 实物尺寸约 ${spec.widthCm}×${spec.heightCm}cm",
                        fontSize = 11.sp,
                        color = InkCharcoal
                    )
                }

                HorizontalDivider(color = HairlineBorder)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("自动锁定 AI 原生像素节距", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = opts.useNativeDetectedGrid,
                        onCheckedChange = { onUpdateStage2(opts.copy(useNativeDetectedGrid = it)) }
                    )
                }

                if (!opts.useNativeDetectedGrid) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("自定义宽×高格数", fontSize = 12.sp)
                        Text("${opts.customW}×${opts.customH} 格", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                    }
                    Slider(
                        value = opts.customW.toFloat(),
                        onValueChange = { onUpdateStage2(opts.copy(customW = it.roundToInt())) },
                        valueRange = 12f..128f
                    )
                    Slider(
                        value = opts.customH.toFloat(),
                        onValueChange = { onUpdateStage2(opts.copy(customH = it.roundToInt())) },
                        valueRange = 12f..128f
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("自由控色上限", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("${opts.maxColors} 色", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                }
                Slider(
                    value = opts.maxColors.toFloat(),
                    onValueChange = { onUpdateStage2(opts.copy(maxColors = it.roundToInt())) },
                    valueRange = 6f..48f
                )

                Text("抗锯齿杂点净化强度", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "保留原样", 1 to "轻度净噪", 2 to "强力平坦").forEach { (lvl, lbl) ->
                        FilterChip(
                            selected = opts.denoiseLevel == lvl,
                            onClick = { onUpdateStage2(opts.copy(denoiseLevel = lvl)) },
                            label = { Text(lbl, fontSize = 11.5.sp) }
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("白底 / 纯色背景自动镂空", fontSize = 12.5.sp)
                    Switch(
                        checked = opts.removeWhiteBg,
                        onCheckedChange = { onUpdateStage2(opts.copy(removeWhiteBg = it)) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("外圈补 1 格 H5 炭灰描边", fontSize = 12.5.sp)
                    Switch(
                        checked = opts.addOutline,
                        onCheckedChange = { onUpdateStage2(opts.copy(addOutline = it)) }
                    )
                }

                Button(
                    onClick = onCommitToCanvas,
                    enabled = pat != null && !aiState.isRefiningStage2,
                    colors = ButtonDefaults.buttonColors(containerColor = SageCompletion),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("载入工作台继续精修 · 1:1 导图打印", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
