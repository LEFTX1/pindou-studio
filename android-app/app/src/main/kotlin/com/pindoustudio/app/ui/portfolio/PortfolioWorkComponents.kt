package com.pindoustudio.app.ui.portfolio

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pindoustudio.app.data.PortfolioWork
import com.pindoustudio.app.model.PhotoSlot
import com.pindoustudio.app.ui.theme.CraftSurface
import com.pindoustudio.app.ui.theme.HairlineBorder
import com.pindoustudio.app.ui.theme.InkCharcoal
import com.pindoustudio.app.ui.theme.InkMuted
import com.pindoustudio.app.ui.theme.ParchmentBg
import com.pindoustudio.app.ui.theme.SageCompletion
import com.pindoustudio.app.ui.theme.SageSoft
import com.pindoustudio.app.ui.theme.TerracottaAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun PortfolioWorkCard(
    work: PortfolioWork,
    onSlotClick: (PhotoSlot) -> Unit,
    onToggleCompleted: () -> Unit,
    onRename: () -> Unit,
    onLoadToCanvas: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(work.createdAt) {
        SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(work.createdAt))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CraftSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onRename() }
                ) {
                    Text(
                        "${work.title} ✎",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "$dateStr · ${work.width}×${work.height}格 · ${work.totalBeads}颗 (${work.colorCount}色)",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkMuted
                    )
                }
                Surface(
                    onClick = onToggleCompleted,
                    shape = RoundedCornerShape(99.dp),
                    color = if (work.isCompleted) SageSoft else ParchmentBg,
                    border = BorderStroke(1.dp, if (work.isCompleted) SageCompletion else HairlineBorder)
                ) {
                    Text(
                        if (work.isCompleted) "✓ 已完工" else "待拼豆",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (work.isCompleted) SageCompletion else InkMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PhotoSlot.entries.forEach { slot ->
                    PhotoSlotThumbnail(
                        slot = slot,
                        path = work.photoPathFor(slot),
                        onClick = { onSlotClick(slot) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("点击槽位看图 / 补传", fontSize = 10.5.sp, color = InkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    TextButton(onClick = onRename, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("重命名", fontSize = 12.sp, color = InkCharcoal)
                    }
                    TextButton(onClick = onLoadToCanvas, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("载入画布", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TerracottaAccent)
                    }
                    TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)) {
                        Text("删除", fontSize = 12.sp, color = InkMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoSlotThumbnail(
    slot: PhotoSlot,
    path: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bmp by produceState<ImageBitmap?>(initialValue = null, key1 = path) {
        value = if (path.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }
    }

    Surface(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(8.dp),
        color = ParchmentBg,
        border = BorderStroke(1.dp, if (bmp != null) TerracottaAccent.copy(alpha = 0.35f) else HairlineBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (bmp != null) {
                Image(
                    bitmap = bmp!!,
                    contentDescription = slot.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0x99231F1D))
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(slot.label, fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(CraftSurface)
                            .border(1.dp, HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TerracottaAccent)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(slot.label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = InkCharcoal, maxLines = 1)
                    Text(slot.optionalHint, fontSize = 9.sp, color = InkMuted)
                }
            }
        }
    }
}

@Composable
internal fun PhotoSlotLightboxDialog(
    workTitle: String,
    slot: PhotoSlot,
    photoPath: String,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    val bmp by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(photoPath)?.asImageBitmap() }.getOrNull()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(8.dp),
            colors = CardDefaults.cardColors(containerColor = CraftSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${slot.label} · $workTitle", fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    TextButton(onClick = onDismiss) { Text("关闭") }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp!!,
                        contentDescription = slot.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ParchmentBg)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onRemove, modifier = Modifier.weight(1f)) {
                        Text("清除此图")
                    }
                    Button(
                        onClick = onReplace,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
                    ) {
                        Text("从相册替换")
                    }
                }
            }
        }
    }
}

@Composable
internal fun RenameWorkDialog(
    initialTitle: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(initialTitle) { mutableStateOf(initialTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CraftSurface,
        title = { Text("重命名作品", fontWeight = FontWeight.Bold, color = InkCharcoal) },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("作品名称") },
                placeholder = { Text("输入容易辨认的名字") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = InkMuted) }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(draft) },
                enabled = draft.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = TerracottaAccent)
            ) { Text("保存") }
        }
    )
}
