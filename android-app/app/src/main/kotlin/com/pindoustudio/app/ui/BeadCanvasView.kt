package com.pindoustudio.app.ui

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.BakedPhysicsRenderer
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PaletteColor
import com.pindoustudio.app.model.ViewMode
import com.pindoustudio.app.ui.theme.LinenTray
import com.pindoustudio.app.ui.theme.TerracottaAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private class PatternCellRenderCache(
    val cellArgb: IntArray,
    val cellPrefersDark: BooleanArray,
    val cellWcagLum: DoubleArray,
    val cellDispCode: Array<String?>,
    val cellHighlighted: BooleanArray
)

@Composable
fun BeadCanvasView(
    pattern: BeadPattern,
    paletteRepo: PaletteRepository,
    brand: BeadBrand,
    viewMode: ViewMode,
    highlightCode: String?,
    showCodes: Boolean,
    showGrid: Boolean,
    fitTrigger: Int,
    cylindricalBeads: Boolean = true,
    boardSize: Int = 52,
    ironingHeat: Float = 0.72f,
    mirrored: Boolean = false,
    guidedRow: Int? = null,
    riskCells: Set<Int> = emptySet(),
    continuousDraw: Boolean = false,
    onCellTap: (Int, Int) -> Unit,
    onStrokeCell: (Int, Int, Boolean) -> Unit = { r, c, _ -> onCellTap(r, c) },
    modifier: Modifier = Modifier
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var scale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val baseCellPx = 24f

    // 在成品预览模式下异步渲染真实像素级物理高度场 + 光学材质图并缓存（随熨烫火候/镜像实时更新）
    val bakedBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = viewMode,
        key2 = pattern,
        key3 = "${(ironingHeat * 20).roundToInt()}_$mirrored"
    ) {
        if (viewMode != ViewMode.BAKED) {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            val renderPat = if (mirrored) {
                val flipped = MutableList<String?>(pattern.width * pattern.height) { idx ->
                    val r = idx / pattern.width
                    val c = idx % pattern.width
                    pattern.get(r, pattern.width - 1 - c)
                }
                pattern.withUpdatedCells(flipped)
            } else {
                pattern
            }
            BakedPhysicsRenderer.render(
                pattern = renderPat,
                paletteRepo = paletteRepo,
                maxCanvasPx = 680,
                ironingHeat = ironingHeat
            )
        }
    }

    fun resetFit(sz: IntSize) {
        if (sz.width <= 0 || sz.height <= 0 || pattern.width <= 0 || pattern.height <= 0) return
        val margin = 56f
        val availW = (sz.width - margin).coerceAtLeast(100f)
        val availH = (sz.height - margin).coerceAtLeast(100f)
        val fit = min(availW / pattern.width, availH / pattern.height)
        scale = (fit / baseCellPx).coerceIn(0.22f, 4.5f)
        val gw = pattern.width * baseCellPx * scale
        val gh = pattern.height * baseCellPx * scale
        panX = (sz.width - gw) / 2f
        panY = (sz.height - gh) / 2f
    }

    LaunchedEffect(pattern.name, pattern.width, pattern.height, fitTrigger, boxSize) {
        if (boxSize.width > 0 && boxSize.height > 0) {
            resetFit(boxSize)
        }
    }

    val codeTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.MONOSPACE
            isFakeBoldText = true
        }
    }
    val axisTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 22f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
    }
    val pathBoardHalo = remember { Path() }
    val pathBoardCore = remember { Path() }
    val pathMajor10 = remember { Path() }
    val pathMinor5 = remember { Path() }
    val pathFine = remember { Path() }

    val renderCache = remember(pattern, brand, highlightCode) {
        val total = pattern.width * pattern.height
        val cellArgb = IntArray(total) { -1 }
        val cellPrefersDark = BooleanArray(total)
        val cellWcagLum = DoubleArray(total)
        val cellDispCode = arrayOfNulls<String>(total)
        val cellHighlighted = BooleanArray(total)
        val lookup = HashMap<String, PaletteColor>(48)
        val highlightDisplay = if (highlightCode != null && brand.isOverseas) {
            paletteRepo.findByMardCode(highlightCode)?.codeFor(brand)
        } else {
            null
        }
        for (i in 0 until total) {
            val code = pattern.cells[i] ?: continue
            val entry = lookup.getOrPut(code) { paletteRepo.findByMardCode(code) ?: continue }
            val disp = entry.codeFor(brand)
            cellArgb[i] = entry.argb
            cellPrefersDark[i] = entry.prefersDarkText
            cellWcagLum[i] = entry.wcagLuminance
            cellDispCode[i] = disp
            cellHighlighted[i] = highlightCode != null && (
                highlightCode == entry.code || (highlightDisplay != null && disp == highlightDisplay)
                )
        }
        PatternCellRenderCache(cellArgb, cellPrefersDark, cellWcagLum, cellDispCode, cellHighlighted)
    }

    fun mapOffsetToCell(x: Float, y: Float): Pair<Int, Int>? {
        val cellPx = baseCellPx * scale
        val displayC = floor((x - panX) / cellPx).toInt()
        val r = floor((y - panY) / cellPx).toInt()
        if (r !in 0 until pattern.height || displayC !in 0 until pattern.width) return null
        val patC = if (mirrored) (pattern.width - 1 - displayC) else displayC
        return r to patC
    }

    Box(
        modifier = modifier
            .background(if (viewMode == ViewMode.BAKED) Color(0xFFE5DDD0) else LinenTray)
            .onSizeChanged { newSize ->
                val needFit = boxSize == IntSize.Zero
                boxSize = newSize
                if (needFit) resetFit(newSize)
            }
            .pointerInput(pattern.width, pattern.height, viewMode, mirrored, continuousDraw) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startTime = System.currentTimeMillis()
                    val startPos = down.position
                    var movedTotal = 0f
                    var isDrawingStroke = false
                    var lastCell: Pair<Int, Int>? = null

                    if (continuousDraw && viewMode == ViewMode.GRID) {
                        val firstCell = mapOffsetToCell(startPos.x, startPos.y)
                        if (firstCell != null) {
                            isDrawingStroke = true
                            lastCell = firstCell
                            onStrokeCell(firstCell.first, firstCell.second, true)
                            down.consume()
                        }
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        if (pressed.size >= 2 || !(isDrawingStroke || (continuousDraw && viewMode == ViewMode.GRID))) {
                            isDrawingStroke = false
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            val centroid = event.changes.fold(Offset.Zero) { acc, ch -> acc + ch.position } / event.changes.size.toFloat()
                            val dPan = pan.getDistance()
                            if (zoom != 1f || dPan > 0.5f) {
                                movedTotal += dPan + kotlin.math.abs(zoom - 1f) * 100f
                                val oldScale = scale
                                val newScale = (oldScale * zoom).coerceIn(0.45f, 5.0f)
                                val factor = newScale / oldScale
                                panX = centroid.x - (centroid.x - panX) * factor + pan.x
                                panY = centroid.y - (centroid.y - panY) * factor + pan.y
                                scale = newScale
                                event.changes.forEach { it.consume() }
                            }
                        } else {
                            val ch = pressed.first()
                            val curCell = mapOffsetToCell(ch.position.x, ch.position.y)
                            if (curCell != null && curCell != lastCell) {
                                lastCell = curCell
                                onStrokeCell(curCell.first, curCell.second, false)
                            }
                            ch.consume()
                        }
                    }

                    if (!isDrawingStroke && !continuousDraw && viewMode == ViewMode.GRID) {
                        val elapsed = System.currentTimeMillis() - startTime
                        if (movedTotal < 14f && elapsed < 400L) {
                            mapOffsetToCell(startPos.x, startPos.y)?.let { (r, c) -> onCellTap(r, c) }
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (viewMode == ViewMode.BAKED) {
                val bmp = bakedBitmap ?: return@Canvas
                val imgBmp = bmp.asImageBitmap()
                // 按画布缩放比例自适应平铺/缩放显示真实物理渲染位图
                val fitScale = min(
                    (size.width * 0.94f) / bmp.width,
                    (size.height * 0.94f) / bmp.height
                ) * (scale / (min((size.width - 56f) / pattern.width, (size.height - 56f) / pattern.height) / baseCellPx).coerceAtLeast(0.1f))
                val drawW = (bmp.width * fitScale).roundToInt().coerceAtLeast(1)
                val drawH = (bmp.height * fitScale).roundToInt().coerceAtLeast(1)
                val cx = (panX + (pattern.width * baseCellPx * scale) / 2f - drawW / 2f).roundToInt()
                val cy = (panY + (pattern.height * baseCellPx * scale) / 2f - drawH / 2f).roundToInt()
                drawImage(
                    image = imgBmp,
                    dstOffset = IntOffset(cx, cy),
                    dstSize = IntSize(drawW, drawH)
                )
                return@Canvas
            }

            val cellPx = baseCellPx * scale
            val gridW = pattern.width * cellPx
            val gridH = pattern.height * cellPx
            val useCylinders = cylindricalBeads && cellPx >= 9f

            drawRect(
                color = if (useCylinders) Color(0xFFF3ECE0) else Color(0xFFFFFDF9),
                topLeft = Offset(panX, panY),
                size = Size(gridW, gridH)
            )

            val drawCodes = showCodes && cellPx >= 24f
            val aoShadowBase = Color(0xFF211B17)
            val holeFillBase = Color(0xFFEAE2D4)
            val holeInnerBore = Color(0xFF28221E)
            val pegLight = Color(0xFFFAF7F1)
            val pegDark = Color(0xFFF0EAE0)
            val riskColor = Color(0xFFE53935)
            val rimStroke = Stroke(width = (cellPx * 0.032f).coerceAtLeast(0.75f))
            val boreStroke = Stroke(width = (cellPx * 0.028f).coerceAtLeast(0.6f))
            val hlStroke = Stroke(width = (cellPx * 0.1f).coerceAtLeast(2f))
            val riskStroke = Stroke(width = (cellPx * 0.12f).coerceAtLeast(2.2f))

            val rStart = max(0, floor(-panY / cellPx).toInt())
            val rEnd = min(pattern.height - 1, ceil((size.height - panY) / cellPx).toInt())
            val cStart = max(0, floor(-panX / cellPx).toInt())
            val cEnd = min(pattern.width - 1, ceil((size.width - panX) / cellPx).toInt())

            for (r in rStart..rEnd) {
                val cy = panY + r * cellPx
                val rowDimmed = guidedRow != null && guidedRow != r
                val rowBase = r * pattern.width

                for (displayC in cStart..cEnd) {
                    val cx = panX + displayC * cellPx
                    val patC = if (mirrored) (pattern.width - 1 - displayC) else displayC
                    val cellIdx = rowBase + patC

                    val argb = renderCache.cellArgb[cellIdx]
                    if (argb == -1) {
                        drawRect(
                            color = if (((r + displayC) and 1) == 0) pegLight else pegDark,
                            topLeft = Offset(cx, cy),
                            size = Size(cellPx + 0.5f, cellPx + 0.5f)
                        )
                        continue
                    }

                    val isMatchedHighlight = renderCache.cellHighlighted[cellIdx]
                    val codeAlpha = if (highlightCode != null && !isMatchedHighlight) 0.14f else 1f
                    val guideAlpha = if (rowDimmed) 0.24f else 1f
                    val alpha = min(codeAlpha, guideAlpha)
                    val beadCol = if (alpha >= 0.999f) Color(argb) else Color(argb).copy(alpha = alpha)

                    if (useCylinders) {
                        val halfCell = cellPx * 0.5f
                        val center = Offset(cx + halfCell, cy + halfCell)
                        val bodyRad = cellPx * 0.455f
                        val wcagLum = renderCache.cellWcagLum[cellIdx]

                        drawCircle(
                            color = aoShadowBase.copy(alpha = 0.14f * alpha),
                            radius = bodyRad,
                            center = Offset(center.x + cellPx * 0.04f, center.y + cellPx * 0.04f)
                        )
                        drawCircle(
                            color = beadCol,
                            radius = bodyRad,
                            center = center
                        )
                        drawCircle(
                            color = aoShadowBase.copy(alpha = (if (wcagLum > 0.72) 0.20f else 0.13f) * alpha),
                            radius = bodyRad,
                            center = center,
                            style = rimStroke
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = (if (wcagLum > 0.78) 0.34f else 0.22f) * alpha),
                            radius = cellPx * 0.135f,
                            center = Offset(center.x - cellPx * 0.165f, center.y - cellPx * 0.165f)
                        )
                        val holeRad = cellPx * 0.145f
                        val holeAlpha = if (drawCodes) 0.16f * alpha else 0.76f * alpha
                        drawCircle(
                            color = holeFillBase.copy(alpha = holeAlpha),
                            radius = holeRad,
                            center = center
                        )
                        drawCircle(
                            color = holeInnerBore.copy(alpha = holeAlpha * 0.52f),
                            radius = holeRad,
                            center = Offset(center.x - cellPx * 0.012f, center.y - cellPx * 0.012f),
                            style = boreStroke
                        )
                    } else {
                        drawRect(
                            color = beadCol,
                            topLeft = Offset(cx, cy),
                            size = Size(cellPx + 0.5f, cellPx + 0.5f)
                        )
                    }

                    if (isMatchedHighlight) {
                        drawRect(
                            color = TerracottaAccent,
                            topLeft = Offset(cx + 1f, cy + 1f),
                            size = Size(cellPx - 2f, cellPx - 2f),
                            style = hlStroke
                        )
                    }
                    if (cellIdx in riskCells) {
                        drawRect(
                            color = riskColor,
                            topLeft = Offset(cx + 1.5f, cy + 1.5f),
                            size = Size(cellPx - 3f, cellPx - 3f),
                            style = riskStroke
                        )
                    }
                    if (drawCodes) {
                        val dispCode = renderCache.cellDispCode[cellIdx] ?: ""
                        codeTextPaint.color = if (renderCache.cellPrefersDark[cellIdx]) {
                            android.graphics.Color.argb((alpha * 255).toInt(), 25, 22, 20)
                        } else {
                            android.graphics.Color.argb((alpha * 255).toInt(), 255, 255, 255)
                        }
                        codeTextPaint.textSize = (cellPx * when {
                            dispCode.length >= 5 -> 0.18f
                            dispCode.length == 4 -> 0.23f
                            else -> 0.34f
                        }).coerceAtLeast(8f)
                        val fm = codeTextPaint.fontMetrics
                        val ty = cy + cellPx / 2f - (fm.ascent + fm.descent) / 2f
                        drawContext.canvas.nativeCanvas.drawText(dispCode, cx + cellPx / 2f, ty, codeTextPaint)
                    }
                }
            }

            if (guidedRow != null && guidedRow in 0 until pattern.height) {
                val gy = panY + guidedRow * cellPx
                drawRect(
                    color = TerracottaAccent,
                    topLeft = Offset(panX, gy),
                    size = Size(gridW, cellPx),
                    style = Stroke(width = 3f)
                )
            }

            if (showGrid) {
                val effBoard = boardSize.coerceAtLeast(1)
                val gridAlpha = if (useCylinders) 0.72f else 1f
                pathBoardHalo.reset()
                pathBoardCore.reset()
                pathMajor10.reset()
                pathMinor5.reset()
                pathFine.reset()

                val visX0 = max(panX, 0f)
                val visX1 = min(panX + gridW, size.width)
                val visY0 = max(panY, 0f)
                val visY1 = min(panY + gridH, size.height)

                val gxStart = max(0, cStart)
                val gxEnd = min(pattern.width, cEnd + 1)
                for (c in gxStart..gxEnd) {
                    val x = panX + c * cellPx
                    if (x < -4f || x > size.width + 4f) continue
                    val target = when {
                        c > 0 && c < pattern.width && c % effBoard == 0 -> pathBoardHalo
                        c % 10 == 0 -> pathMajor10
                        c % 5 == 0 -> pathMinor5
                        else -> pathFine
                    }
                    target.moveTo(x, visY0)
                    target.lineTo(x, visY1)
                    if (target === pathBoardHalo) {
                        pathBoardCore.moveTo(x, visY0)
                        pathBoardCore.lineTo(x, visY1)
                    }
                }

                val gyStart = max(0, rStart)
                val gyEnd = min(pattern.height, rEnd + 1)
                for (r in gyStart..gyEnd) {
                    val y = panY + r * cellPx
                    if (y < -4f || y > size.height + 4f) continue
                    val target = when {
                        r > 0 && r < pattern.height && r % effBoard == 0 -> pathBoardHalo
                        r % 10 == 0 -> pathMajor10
                        r % 5 == 0 -> pathMinor5
                        else -> pathFine
                    }
                    target.moveTo(visX0, y)
                    target.lineTo(visX1, y)
                    if (target === pathBoardHalo) {
                        pathBoardCore.moveTo(visX0, y)
                        pathBoardCore.lineTo(visX1, y)
                    }
                }

                drawPath(pathFine, Color(0xFF231F1D).copy(alpha = 0.11f * gridAlpha), style = Stroke(width = 0.75f))
                drawPath(pathMinor5, Color(0xFF231F1D).copy(alpha = 0.30f * gridAlpha), style = Stroke(width = 1.3f))
                drawPath(pathMajor10, Color(0xFF231F1D).copy(alpha = 0.56f * gridAlpha), style = Stroke(width = 2.1f))
                if (!pathBoardHalo.isEmpty) {
                    drawPath(pathBoardHalo, Color(0xFFFFFDF9).copy(alpha = 0.85f), style = Stroke(width = 3.8f))
                    drawPath(pathBoardCore, Color(0xFF9C3E24).copy(alpha = 0.92f), style = Stroke(width = 2.0f))
                }
            }

            if (cellPx >= 12f) {
                axisTextPaint.textSize = (cellPx * 0.34f).coerceIn(13f, 22f)
                val step = if (cellPx >= 24f) 1 else 5
                val topSticky = panY < 26f
                val leftSticky = panX < 32f
                val stickyRulerY = if (topSticky) 20f else panY - 8f
                val stickyRulerX = if (leftSticky) 28f else panX - 8f

                if (topSticky) {
                    drawRect(
                        color = Color(0xFFF6F1E7).copy(alpha = 0.90f),
                        topLeft = Offset(0f, 0f),
                        size = Size(size.width, 26f)
                    )
                }
                if (leftSticky) {
                    drawRect(
                        color = Color(0xFFF6F1E7).copy(alpha = 0.90f),
                        topLeft = Offset(0f, if (topSticky) 26f else 0f),
                        size = Size(32f, size.height)
                    )
                }

                axisTextPaint.textAlign = Paint.Align.CENTER
                axisTextPaint.color = android.graphics.Color.rgb(92, 83, 75)
                for (displayC in cStart..cEnd) {
                    val labelNum = if (mirrored) (pattern.width - displayC) else (displayC + 1)
                    if (step > 1 && labelNum % 5 != 0 && displayC != 0) continue
                    val tx = panX + (displayC + 0.5f) * cellPx
                    if (tx < (if (leftSticky) 34f else 0f) || tx > size.width) continue
                    drawContext.canvas.nativeCanvas.drawText("$labelNum", tx, stickyRulerY, axisTextPaint)
                }
                axisTextPaint.textAlign = Paint.Align.RIGHT
                for (r in rStart..rEnd) {
                    if (step > 1 && (r + 1) % 5 != 0 && r != 0) continue
                    val ty = panY + (r + 0.62f) * cellPx
                    if (ty < (if (topSticky) 34f else 0f) || ty > size.height) continue
                    drawContext.canvas.nativeCanvas.drawText("${r + 1}", stickyRulerX, ty, axisTextPaint)
                }
            }
        }

        if (viewMode == ViewMode.BAKED && bakedBitmap == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), color = TerracottaAccent, strokeWidth = 2.5.dp)
                Spacer(Modifier.height(8.dp))
                Text("正在渲染实物物理光影…", fontSize = 12.sp, color = Color(0xFF6B625B))
            }
        }
    }
}
