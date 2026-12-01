package com.pindoustudio.app.ui.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pindoustudio.app.engine.ai.AiApiProtocol
import com.pindoustudio.app.engine.ai.AiEndpointConfig
import com.pindoustudio.app.engine.ai.AiStudioState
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
internal fun AiSettingsDialog(
    state: AiStudioState,
    onSave: (AiEndpointConfig) -> Unit,
    onTest: (AiEndpointConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var proto by remember(state.config) { mutableStateOf(state.config.protocol) }
    var baseUrl by remember(state.config) { mutableStateOf(state.config.baseUrl) }
    var apiKey by remember(state.config) { mutableStateOf(state.config.apiKey) }
    var model by remember(state.config) { mutableStateOf(state.config.model) }
    var showKey by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = ParchmentBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AI 生图接口配置 (BYOK)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkCharcoal)
                        Text("密钥通过系统 KeyStore AES 加密仅存于本机 · 不经过任何第三方作者服务器", fontSize = 11.5.sp, color = InkMuted)
                    }
                    TextButton(onClick = onDismiss) { Text("关闭", color = TerracottaAccent) }
                }

                Text("接入协议", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiApiProtocol.entries.forEach { item ->
                        FilterChip(
                            selected = proto == item,
                            onClick = {
                                proto = item
                                baseUrl = item.defaultBaseUrl
                                model = item.defaultModel
                            },
                            label = { Text(item.label, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base URL（如中转站需包含 /v1）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key（留空则退回到纯本地/手动导入模式）") },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showKey = !showKey }) {
                            Text(if (showKey) "隐藏" else "显示", fontSize = 11.5.sp)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("模型 ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    proto.modelHints.forEach { hint ->
                        FilterChip(
                            selected = model == hint,
                            onClick = { model = hint },
                            label = { Text(hint, fontSize = 11.sp, fontFamily = FontFamily.Monospace) }
                        )
                    }
                }

                val testMsg = state.connectionTestMsg
                if (testMsg != null) {
                    val isErr = testMsg.startsWith("连接失败")
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isErr) TerracottaSoft else SageSoft),
                        border = BorderStroke(1.dp, if (isErr) TerracottaAccent else SageCompletion)
                    ) {
                        Text(
                            testMsg,
                            fontSize = 11.5.sp,
                            color = InkCharcoal,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CraftSurface),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        "零成本免费方案：若不想配 Key，可直接关闭此窗口，在「AI 像素精绘」中点击「复制定制 Prompt」，发给豆包/即梦/Gemini/ChatGPT 免费生成像素图后，点击「导入 AI 图入格」同样 1:1 无损出图纸！",
                        fontSize = 11.5.sp,
                        color = InkMuted,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onTest(AiEndpointConfig(proto, baseUrl, apiKey, model)) },
                        enabled = !state.isTestingConnection,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (state.isTestingConnection) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text("测试连通性")
                    }
                    Button(
                        onClick = { onSave(AiEndpointConfig(proto, baseUrl, apiKey, model)) },
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("保存配置", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
