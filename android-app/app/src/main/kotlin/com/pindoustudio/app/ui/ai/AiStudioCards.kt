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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.pindoustudio.app.ui.theme.TerracottaAccent
import com.pindoustudio.app.ui.theme.TerracottaSoft
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
internal fun AiRedrawFreedomStudio(
    aiState: AiStudioState,
    diameter: BeadDiameter,
    brand: BeadBrand = BeadBrand.MARD,
    isEn: Boolean = false,
    sourceBmpProvider: () -> android.graphics.Bitmap?,
    onSelectLongestEdge: (Int) -> Unit,
    onDecodeAiUri: (android.net.Uri) -> Unit,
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
    onSelectPromptLang: (String) -> Unit = {},
    onUpdateStage2: (com.pindoustudio.app.engine.ai.Stage2FreedomOptions) -> Unit,
    onCommitToCanvas: () -> Unit
) {
    val cust = aiState.customization
    var showAdvancedDials by remember { mutableStateOf(false) }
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
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isEn) "AI Prompt Studio & External Import" else "AI 提示词定制 · 生图导回",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TerracottaAccent
                )
                Text(
                    if (isEn) "Copy tailored prompt → generate in Gemini/ChatGPT/Doubao → import image to snap grid"
                    else "复制提示词 → 去 Gemini / ChatGPT / 豆包出图 → 点导入无损入格",
                    fontSize = 11.sp,
                    color = InkMuted
                )
            }

            Text(if (isEn) "Pixel Art Style" else "画风选择", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiPixelStylePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = cust.stylePreset == preset,
                        onClick = {
                            val autoChibi = when (preset) {
                                AiPixelStylePreset.CHIBI_CUTE -> 0.65f
                                else -> 0.0f
                            }
                            val autoEye = when (preset) {
                                AiPixelStylePreset.CHIBI_CUTE -> AiEyeStylePreset.SPARKLING_ANIME
                                else -> AiEyeStylePreset.NATURAL_OPTICAL
                            }
                            onUpdateCust(preset, autoChibi, autoEye, null, null, null, null, null, null, null, false)
                        },
                        label = { Text(AppStrings.styleLabel(preset, isEn), fontSize = 12.sp) }
                    )
                }
            }
            Text(AppStrings.styleDesc(cust.stylePreset, isEn), fontSize = 11.sp, color = InkMuted)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isEn) "Target Bead Size" else "目标尺寸", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (isEn) "${cust.targetW}×${cust.targetH} · ${cust.maxColors} colors" else "${cust.targetW}×${cust.targetH} · ${cust.maxColors}色",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    color = TerracottaAccent
                )
            }
            val longest = max(cust.targetW, cust.targetH)
            val srcBmp = sourceBmpProvider()
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(29, 52, 72).forEach { edge ->
                    val dims = if (srcBmp != null) {
                        AiPromptBuilder.computeAspectGrid(srcBmp.width, srcBmp.height, edge)
                    } else {
                        edge to edge
                    }
                    FilterChip(
                        selected = longest == edge,
                        onClick = { onSelectLongestEdge(edge) },
                        label = {
                            Text(
                                if (srcBmp != null) "${dims.first}×${dims.second}" else if (isEn) "${edge}p" else "${edge}格",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp
                            )
                        }
                    )
                }
            }

            ProportionalGridStepperBar(
                currentW = cust.targetW,
                currentH = cust.targetH,
                longestEdge = longest,
                isEn = isEn,
                onSelectEdge = onSelectLongestEdge
            )

            OutlinedTextField(
                value = cust.preserveNotes,
                onValueChange = { onUpdateCust(null, null, null, null, null, null, null, null, it, null, false) },
                label = { Text(if (isEn) "Extra Notes (e.g. glasses, text, logo)" else "补充要求（可选，如：眼镜、文字字样、配饰颜色）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth().clickable { showAdvancedDials = !showAdvancedDials },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (isEn) "More Style Dials & Prompt" else "更多画风细节与 Prompt 编辑",
                    fontSize = 11.5.sp,
                    color = InkMuted
                )
                Text(if (showAdvancedDials) "▲" else "▼", fontSize = 11.sp, color = TerracottaAccent)
            }

            if (showAdvancedDials) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showPromptEditor = !showPromptEditor },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${if (isEn) "Prompt" else "实时 Prompt"}：${AiPromptBuilder.summarizeTag(cust, isEn)}",
                            fontSize = 11.sp,
                            color = SageCompletion,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            if (showPromptEditor) (if (isEn) "Hide ▲" else "收起 ▲") else (if (isEn) "Edit ▼" else "编辑 ▼"),
                            fontSize = 11.sp,
                            color = TerracottaAccent
                        )
                    }

                    if (showPromptEditor) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isEn) "Prompt Lang:" else "提示词语言:", fontSize = 11.sp, color = InkMuted)
                            listOf(
                                "auto" to (if (isEn) "Auto" else "跟随界面"),
                                "zh" to "中文",
                                "en" to "EN"
                            ).forEach { (code, lbl) ->
                                FilterChip(
                                    selected = cust.promptLang == code,
                                    onClick = { onSelectPromptLang(code) },
                                    label = { Text(lbl, fontSize = 11.sp) }
                                )
                            }
                        }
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
                }
            }

            Button(
                onClick = onCopyPrompt,
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Text(
                    if (isEn) "Copy Prompt (${cust.targetW}×${cust.targetH})" else "复制定制 Prompt (${cust.targetW}×${cust.targetH})",
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = { aiImagePicker.launch(Unit) },
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Text(
                    if (isEn) "Import AI Image & Snap Grid" else "导入 AI 像素图并无损入格",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SageCompletion
                )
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

                val activeStage2W = if (opts.useNativeDetectedGrid) (pat?.width ?: opts.customW) else opts.customW
                val activeStage2H = if (opts.useNativeDetectedGrid) (pat?.height ?: opts.customH) else opts.customH
                ProportionalGridStepperBar(
                    currentW = activeStage2W,
                    currentH = activeStage2H,
                    longestEdge = max(activeStage2W, activeStage2H),
                    isEn = isEn,
                    title = if (isEn) "Step Grid & Re-roll Sweet Spot" else "按比例增减格数 · 抽卡找甜品点",
                    onSelectEdge = { edge ->
                        val dims = AiPromptBuilder.computeAspectGrid(aiBmp.width, aiBmp.height, edge)
                        onUpdateStage2(
                            opts.copy(
                                useNativeDetectedGrid = false,
                                customW = dims.first,
                                customH = dims.second,
                                brand = brand
                            )
                        )
                    }
                )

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
                    valueRange = 6f..64f
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Filter AI Edge Speckles" else "过滤 AI 边缘杂点（颜色更纯净）", fontSize = 12.5.sp)
                    Switch(
                        checked = opts.denoiseLevel > 0,
                        onCheckedChange = { onUpdateStage2(opts.copy(denoiseLevel = if (it) 1 else 0, brand = brand)) }
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Remove Solid Backdrop (Keychain)" else "纯色/白底自动抠成挂件", fontSize = 12.5.sp)
                    Switch(
                        checked = opts.removeWhiteBg,
                        onCheckedChange = { onUpdateStage2(opts.copy(removeWhiteBg = it, brand = brand)) }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isEn) "Add 1-Bead Dark Outline" else "外圈加 1 格深灰描边", fontSize = 12.5.sp)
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

@Composable
internal fun ProportionalGridStepperBar(
    currentW: Int,
    currentH: Int,
    longestEdge: Int,
    isEn: Boolean,
    title: String = if (isEn) "Step Grid · Hunt Sweet Spot" else "按比例增减格数 · 找甜品点",
    onSelectEdge: (Int) -> Unit,
    onSlideFinished: (() -> Unit)? = null
) {
    val clamped = longestEdge.coerceIn(16, 128)
    Surface(
        color = ParchmentBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.5.sp, color = InkMuted, fontWeight = FontWeight.SemiBold)
                Text(
                    if (isEn) "${currentW}×${currentH}" else "${currentW}×${currentH} 格",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TerracottaAccent
                )
            }
            Slider(
                value = clamped.toFloat(),
                onValueChange = { onSelectEdge(it.roundToInt()) },
                onValueChangeFinished = { onSlideFinished?.invoke() },
                valueRange = 16f..128f,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(-4, -1, 1, 4).forEach { delta ->
                    OutlinedButton(
                        onClick = {
                            onSelectEdge((clamped + delta).coerceIn(16, 128))
                            onSlideFinished?.invoke()
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Text(
                            if (delta > 0) "+$delta" else "$delta",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
