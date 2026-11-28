package com.pindoustudio.app.engine

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.BeadBrand
import com.pindoustudio.app.model.BeadPattern
import kotlin.math.min

data class IntegrityReport(
    val danglingDiagonalCells: Set<Int>,
    val fragileBridgeCells: Set<Int>,
    val componentCount: Int
) {
    val allRiskCells: Set<Int>
        get() = danglingDiagonalCells + fragileBridgeCells

    val riskCount: Int
        get() = allRiskCells.size
}

/**
 * 拼豆物理结构防断裂体检引擎（纯离线图论算法）：
 * 1) 识别仅 8 邻域斜角搭接、4 邻域完全悬空的易断孤角豆（热熨后极易折断）；
 * 2) 在 4 邻域连通图上运行 Tarjan 割点（Articulation Points）算法，定位单豆宽脆弱连接桥；
 * 3) 支持一键物理补强（在薄弱斜角外侧补加加固豆）以及沉浸式跟拼 RLE 游程口令生成。
 */
object BeadIntegrityAnalyzer {

    fun analyze(pattern: BeadPattern): IntegrityReport {
        val w = pattern.width
        val h = pattern.height
        val n = w * h
        val filled = BooleanArray(n) { i -> pattern.cells.getOrNull(i) != null }

        val dangling = HashSet<Int>()
        val orthoNeighbors = Array(n) { ArrayList<Int>(4) }
        for (r in 0 until h) {
            for (c in 0 until w) {
                val i = r * w + c
                if (!filled[i]) continue
                if (r > 0 && filled[i - w]) orthoNeighbors[i].add(i - w)
                if (r + 1 < h && filled[i + w]) orthoNeighbors[i].add(i + w)
                if (c > 0 && filled[i - 1]) orthoNeighbors[i].add(i - 1)
                if (c + 1 < w && filled[i + 1]) orthoNeighbors[i].add(i + 1)

                // 0 个正交邻居但有斜角邻居 -> 仅靠 1 个对角点接触，熨烫必断
                if (orthoNeighbors[i].isEmpty()) {
                    var hasDiag = false
                    for (dr in intArrayOf(-1, 1)) {
                        for (dc in intArrayOf(-1, 1)) {
                            val nr = r + dr
                            val nc = c + dc
                            if (nr in 0 until h && nc in 0 until w && filled[nr * w + nc]) {
                                hasDiag = true
                            }
                        }
                    }
                    if (hasDiag) dangling.add(i)
                }
            }
        }

        // Tarjan 割点算法（迭代式 DFS 防止 96×96 大图递归爆栈）
        val disc = IntArray(n) { -1 }
        val low = IntArray(n)
        val parent = IntArray(n) { -1 }
        val subSize = IntArray(n)
        val isArt = BooleanArray(n)
        var timer = 0
        var compCount = 0

        val stackNode = IntArray(n)
        val stackEdgeIdx = IntArray(n)
        val rootChildren = IntArray(n)

        for (start in 0 until n) {
            if (!filled[start] || disc[start] != -1) continue
            compCount++
            var top = 0
            disc[start] = timer
            low[start] = timer
            timer++
            subSize[start] = 1
            stackNode[top] = start
            stackEdgeIdx[top] = 0
            top++

            while (top > 0) {
                val u = stackNode[top - 1]
                val eIdx = stackEdgeIdx[top - 1]
                val nbrs = orthoNeighbors[u]
                if (eIdx < nbrs.size) {
                    stackEdgeIdx[top - 1] = eIdx + 1
                    val v = nbrs[eIdx]
                    if (disc[v] == -1) {
                        parent[v] = u
                        if (u == start) rootChildren[start]++
                        disc[v] = timer
                        low[v] = timer
                        timer++
                        subSize[v] = 1
                        stackNode[top] = v
                        stackEdgeIdx[top] = 0
                        top++
                    } else if (v != parent[u]) {
                        low[u] = min(low[u], disc[v])
                    }
                } else {
                    top--
                    val p = parent[u]
                    if (p != -1) {
                        subSize[p] += subSize[u]
                        low[p] = min(low[p], low[u])
                        // 仅当断开该割点会让 >=2 颗豆子整块脱落时，才标记为高危易断桥（排除普通 1 颗边缘毛刺）
                        if (p != start && low[u] >= disc[p] && subSize[u] >= 2) {
                            isArt[p] = true
                        }
                    } else {
                        if (rootChildren[u] >= 2) {
                            // 根节点有多个 >=2 颗豆的子分支
                            var bigBranches = 0
                            for (v in nbrs) {
                                if (parent[v] == u && subSize[v] >= 2) bigBranches++
                            }
                            if (bigBranches >= 2) isArt[u] = true
                        }
                    }
                }
            }
        }

        val bridges = HashSet<Int>()
        for (i in 0 until n) {
            // 仅将连接度较窄（正交邻接 <=2 颗）的高危割点标为易断细桥
            if (isArt[i] && orthoNeighbors[i].size <= 2) {
                bridges.add(i)
            }
        }
        return IntegrityReport(
            danglingDiagonalCells = dangling,
            fragileBridgeCells = bridges,
            componentCount = compCount
        )
    }

    /**
     * 一键物理加固：
     * - 对仅斜角接触的悬孤豆，在斜角共享正交空位补加 1 颗加固豆；
     * - 对 1 格宽细桥（割点），在桥旁同时贴合至少 2 颗前景豆的凹角空位补加 1 颗加固豆。
     * 返回 (加固后图纸, 新增豆数)。
     */
    fun reinforce(pattern: BeadPattern, reinforceCode: String = "H2"): Pair<BeadPattern, Int> {
        val report = analyze(pattern)
        if (report.riskCount == 0) return pattern to 0

        val w = pattern.width
        val h = pattern.height
        val next = pattern.cells.toMutableList()
        var added = 0

        // 1) 补强斜角悬孤连接
        for (idx in report.danglingDiagonalCells) {
            val r = idx / w
            val c = idx % w
            var fixed = false
            for (dr in intArrayOf(-1, 1)) {
                for (dc in intArrayOf(-1, 1)) {
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until h && nc in 0 until w && next[nr * w + nc] != null) {
                        val cand1 = r * w + nc
                        val cand2 = nr * w + c
                        val target = when {
                            next[cand1] == null -> cand1
                            next[cand2] == null -> cand2
                            else -> -1
                        }
                        if (target >= 0) {
                            next[target] = reinforceCode
                            added++
                            fixed = true
                            break
                        }
                    }
                }
                if (fixed) break
            }
        }

        // 2) 补强单豆细桥：找紧邻割点且接触 >=2 颗实豆的空位加厚成 2 豆宽
        for (idx in report.fragileBridgeCells) {
            val r = idx / w
            val c = idx % w
            var bestEmpty = -1
            var bestTouch = 1
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr
                    val nc = c + dc
                    if (nr !in 0 until h || nc !in 0 until w) continue
                    val nIdx = nr * w + nc
                    if (next[nIdx] != null) continue
                    var touch = 0
                    if (nr > 0 && next[(nr - 1) * w + nc] != null) touch++
                    if (nr + 1 < h && next[(nr + 1) * w + nc] != null) touch++
                    if (nc > 0 && next[nr * w + (nc - 1)] != null) touch++
                    if (nc + 1 < w && next[nr * w + (nc + 1)] != null) touch++
                    if (touch > bestTouch) {
                        bestTouch = touch
                        bestEmpty = nIdx
                    }
                }
            }
            if (bestEmpty >= 0) {
                next[bestEmpty] = reinforceCode
                added++
            }
        }

        return pattern.withUpdatedCells(next) to added
    }

    /**
     * 生成沉浸式跟拼 RLE 游程串行口令（例：「第11行：空4 · H5×1 · H1×6 · H7×2 · H5×1」）。
     */
    fun buildRowRlePrompt(
        pattern: BeadPattern,
        row: Int,
        brand: BeadBrand,
        paletteRepo: PaletteRepository,
        mirrored: Boolean = false
    ): String {
        if (row !in 0 until pattern.height) return ""
        val w = pattern.width
        val runs = ArrayList<String>()
        var c = 0
        while (c < w) {
            val colIdx = if (mirrored) (w - 1 - c) else c
            val cur = pattern.get(row, colIdx)
            var len = 1
            while (c + len < w) {
                val nextColIdx = if (mirrored) (w - 1 - (c + len)) else (c + len)
                if (pattern.get(row, nextColIdx) == cur) len++ else break
            }
            if (cur == null) {
                // 跳过整行末尾空白，只报前导/中间空位
                if (c + len < w) runs.add("空$len")
            } else {
                val disp = paletteRepo.translateCode(cur, brand)
                runs.add("$disp×$len")
            }
            c += len
        }
        val prefix = if (mirrored) "第${row + 1}行(镜像右→左)：" else "第${row + 1}行："
        return if (runs.isEmpty()) "${prefix}整行空" else prefix + runs.joinToString(" · ")
    }
}
