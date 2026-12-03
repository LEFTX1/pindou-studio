package com.pindoustudio.app.ui.viewmodel

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.BeadIntegrityAnalyzer
import com.pindoustudio.app.model.AppLanguage
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.DrawTool
import com.pindoustudio.app.model.MainTab
import com.pindoustudio.app.model.ViewMode
import com.pindoustudio.app.ui.PindouUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Handles canvas cell mutations, primitive-array flood fill, undo/redo stacks,
 * structural risk highlighting/reinforcement, global color substitution, and guided RLE row navigation.
 */
internal class PatternEditorController(
    private val paletteRepo: PaletteRepository,
    private val uiState: MutableStateFlow<PindouUiState>,
    private val onToast: (String) -> Unit
) {
    private val undoStack = ArrayDeque<List<String?>>()
    private val redoStack = ArrayDeque<List<String?>>()

    private fun pushUndo(cells: List<String?>) {
        if (undoStack.size >= 40) undoStack.removeFirst()
        undoStack.addLast(cells)
        redoStack.clear()
    }

    private inline fun commitPatternUpdate(
        updated: BeadPattern,
        crossinline extra: (PindouUiState) -> PindouUiState = { it }
    ) {
        val report = BeadIntegrityAnalyzer.analyze(updated)
        uiState.update { cur ->
            val next = cur.copy(
                pattern = updated,
                bom = paletteRepo.computeBom(updated, cur.brand, cur.diameter),
                integrityReport = report,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(
                    updated, cur.guidedRow, cur.brand, paletteRepo, cur.mirrored
                ),
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
            extra(next)
        }
    }

    fun applyNewPattern(pattern: BeadPattern, toast: String) {
        undoStack.clear()
        redoStack.clear()
        val report = BeadIntegrityAnalyzer.analyze(pattern)
        uiState.update { st ->
            val safeRow = st.guidedRow.coerceIn(0, (pattern.height - 1).coerceAtLeast(0))
            st.copy(
                pattern = pattern,
                bom = paletteRepo.computeBom(pattern, st.brand, st.diameter),
                integrityReport = report,
                highlightRisks = false,
                highlightCode = null,
                canUndo = false,
                canRedo = false,
                guidedRow = safeRow,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(
                    pattern, safeRow, st.brand, paletteRepo, st.mirrored
                ),
                activeTab = MainTab.CANVAS,
                viewMode = ViewMode.GRID,
                toastMessage = toast
            )
        }
    }

    fun stepGuidedRow(delta: Int) {
        uiState.update { st ->
            val maxR = (st.pattern.height - 1).coerceAtLeast(0)
            val nextRow = (st.guidedRow + delta).coerceIn(0, maxR)
            st.copy(
                guidedRow = nextRow,
                guidedRlePrompt = BeadIntegrityAnalyzer.buildRowRlePrompt(
                    st.pattern, nextRow, st.brand, paletteRepo, st.mirrored
                )
            )
        }
    }

    fun toggleHighlightRisks() {
        uiState.update { st ->
            val next = !st.highlightRisks
            val cnt = st.integrityReport.riskCount
            st.copy(
                highlightRisks = next,
                toastMessage = if (next && cnt > 0) {
                    "已标红 $cnt 处易断连接点（建议加固后熨烫）"
                } else if (next) {
                    "当前图纸结构稳固，无易断风险点"
                } else {
                    null
                }
            )
        }
    }

    fun reinforceWeakBeads() {
        val st = uiState.value
        val (reinforced, added) = BeadIntegrityAnalyzer.reinforce(st.pattern, reinforceCode = "H2")
        if (added == 0) {
            onToast("当前结构稳固，无需额外补强")
            return
        }
        pushUndo(st.pattern.cells)
        commitPatternUpdate(reinforced) { cur ->
            cur.copy(
                highlightRisks = cur.integrityReport.riskCount > 0,
                toastMessage = "已用半透加固豆(H2)补强 $added 处易断斜角/细桥"
            )
        }
    }

    fun openColorSubstituteDialog(mardCode: String) {
        val subs = paletteRepo.findTopSubstitutes(
            mardCode,
            limit = 4,
            excludeGreenTraps = uiState.value.suppressGreenCast
        )
        uiState.update { it.copy(replaceTargetCode = mardCode, substituteCandidates = subs) }
    }

    fun dismissColorSubstituteDialog() {
        uiState.update { it.copy(replaceTargetCode = null, substituteCandidates = emptyList()) }
    }

    fun replaceColorGlobally(fromMardCode: String, toMardCode: String) {
        val st = uiState.value
        if (fromMardCode == toMardCode) return
        var replaced = 0
        val nextCells = st.pattern.cells.map { c ->
            if (c == fromMardCode) {
                replaced++
                toMardCode
            } else {
                c
            }
        }
        if (replaced == 0) {
            dismissColorSubstituteDialog()
            return
        }
        pushUndo(st.pattern.cells)
        val updated = st.pattern.withUpdatedCells(nextCells)
        val fromDisp = paletteRepo.translateCode(fromMardCode, st.brand)
        val toDisp = paletteRepo.translateCode(toMardCode, st.brand)
        commitPatternUpdate(updated) { cur ->
            cur.copy(
                highlightCode = if (cur.highlightCode == fromMardCode) toMardCode else cur.highlightCode,
                replaceTargetCode = null,
                substituteCandidates = emptyList(),
                toastMessage = "已将全图 $replaced 颗 $fromDisp 全局替换为 $toDisp"
            )
        }
    }

    fun onStrokeCell(r: Int, c: Int, isStart: Boolean) {
        val st = uiState.value
        val pat = st.pattern
        if (r !in 0 until pat.height || c !in 0 until pat.width) return
        val nextCode = when (st.drawTool) {
            DrawTool.BRUSH -> st.brushCode
            DrawTool.ERASER -> null
            else -> {
                if (isStart) onCellTap(r, c)
                return
            }
        }
        val idx = r * pat.width + c
        val isEn = st.language == AppLanguage.EN
        val disp = if (nextCode != null) {
            "${st.brand.localizedLabel(isEn)} ${paletteRepo.translateCode(nextCode, st.brand)}"
        } else {
            if (isEn) "Clear" else "清空"
        }
        val coordLabel = "R${r + 1} C${c + 1} · ${if (isEn) "Drag" else "连涂"} $disp"
        if (pat.cells[idx] == nextCode) {
            uiState.update { it.copy(lastTappedCoord = coordLabel) }
            return
        }
        if (isStart) pushUndo(pat.cells)
        val nextCells = pat.cells.toMutableList()
        nextCells[idx] = nextCode
        commitPatternUpdate(pat.withUpdatedCells(nextCells)) { it.copy(lastTappedCoord = coordLabel) }
    }

    fun onCellTap(r: Int, c: Int) {
        val st = uiState.value
        val pat = st.pattern
        if (r !in 0 until pat.height || c !in 0 until pat.width) return

        val currentCode = pat.get(r, c)
        val isEn = st.language == AppLanguage.EN
        val entry = paletteRepo.findByMardCode(currentCode)
        val coordLabel = if (entry != null) {
            "R${r + 1} C${c + 1} · ${st.brand.localizedLabel(isEn)} ${entry.codeFor(st.brand)} (${entry.localizedName(isEn)})"
        } else {
            "R${r + 1} C${c + 1} · ${if (isEn) "Empty peg" else "空孔位"}"
        }

        when (st.drawTool) {
            DrawTool.EYEDROPPER -> {
                if (currentCode != null) {
                    val disp = paletteRepo.translateCode(currentCode, st.brand)
                    uiState.update {
                        it.copy(
                            brushCode = currentCode,
                            drawTool = DrawTool.BRUSH,
                            lastTappedCoord = coordLabel,
                            toastMessage = if (isEn) "Picked ${st.brand.localizedLabel(true)} $disp" else "已吸取 ${st.brand.label} $disp"
                        )
                    }
                } else {
                    uiState.update { it.copy(lastTappedCoord = coordLabel) }
                }
            }
            DrawTool.BRUSH -> applyCellMutation(r, c, st.brushCode, coordLabel)
            DrawTool.ERASER -> applyCellMutation(r, c, null, coordLabel)
            DrawTool.FILL -> applyFloodFill(r, c, st.brushCode, coordLabel)
        }
    }

    private fun applyCellMutation(r: Int, c: Int, nextCode: String?, coordLabel: String) {
        val st = uiState.value
        val idx = r * st.pattern.width + c
        if (st.pattern.cells[idx] == nextCode) {
            uiState.update { it.copy(lastTappedCoord = coordLabel) }
            return
        }
        pushUndo(st.pattern.cells)
        val nextCells = st.pattern.cells.toMutableList()
        nextCells[idx] = nextCode
        commitPatternUpdate(st.pattern.withUpdatedCells(nextCells)) { it.copy(lastTappedCoord = coordLabel) }
    }

    private fun applyFloodFill(startR: Int, startC: Int, replacement: String?, coordLabel: String) {
        val st = uiState.value
        val w = st.pattern.width
        val h = st.pattern.height
        val target = st.pattern.get(startR, startC)
        if (target == replacement) return

        pushUndo(st.pattern.cells)
        val nextCells = st.pattern.cells.toMutableList()
        val total = w * h
        val visited = BooleanArray(total)
        // Primitive ringless BFS queue avoids boxing and temporary IntArray(4) per cell
        val queue = IntArray(total)
        var head = 0
        var tail = 0
        val startIdx = startR * w + startC
        visited[startIdx] = true
        queue[tail++] = startIdx
        while (head < tail) {
            val cur = queue[head++]
            nextCells[cur] = replacement
            val r = cur / w
            val c = cur - r * w
            if (r > 0) {
                val up = cur - w
                if (!visited[up] && nextCells[up] == target) {
                    visited[up] = true
                    queue[tail++] = up
                }
            }
            if (r + 1 < h) {
                val dn = cur + w
                if (!visited[dn] && nextCells[dn] == target) {
                    visited[dn] = true
                    queue[tail++] = dn
                }
            }
            if (c > 0) {
                val lf = cur - 1
                if (!visited[lf] && nextCells[lf] == target) {
                    visited[lf] = true
                    queue[tail++] = lf
                }
            }
            if (c + 1 < w) {
                val rt = cur + 1
                if (!visited[rt] && nextCells[rt] == target) {
                    visited[rt] = true
                    queue[tail++] = rt
                }
            }
        }
        commitPatternUpdate(st.pattern.withUpdatedCells(nextCells)) { it.copy(lastTappedCoord = coordLabel) }
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        val cur = uiState.value
        redoStack.addLast(cur.pattern.cells)
        commitPatternUpdate(cur.pattern.withUpdatedCells(prev))
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        val cur = uiState.value
        undoStack.addLast(cur.pattern.cells)
        commitPatternUpdate(cur.pattern.withUpdatedCells(next))
    }
}
