package com.pindoustudio.app.engine.converter

import com.pindoustudio.app.model.PaletteColor
import kotlin.math.abs
import kotlin.math.pow

/**
 * Post-mapping perceptual color optimization and spatial regularization:
 * - Weighted CIEDE2000 greedy color-cap merge preserving high-protection facial/outline cells;
 * - Discrete K-Medoids palette refinement across MARD 221;
 * - Edge-preserving Iterated Conditional Modes (ICM) smoothing & micro-island consolidation.
 */
internal object BeadGridRefiner {

    fun reduceToColorCap(
        palIdx: IntArray,
        mask: BooleanArray,
        pal: List<PaletteColor>,
        targetColors: Int,
        protectedCodes: Set<String>,
        protection: DoubleArray,
        palDe: DoubleArray
    ) {
        val palSize = pal.size
        while (true) {
            val weightedCounts = HashMap<Int, Double>()
            for (i in palIdx.indices) {
                if (mask[i]) {
                    val p = palIdx[i]
                    val w = 1.0 + 0.65 * protection[i]
                    weightedCounts[p] = (weightedCounts[p] ?: 0.0) + w
                }
            }
            if (weightedCounts.size <= targetColors) break

            val present = weightedCounts.keys.toList()
            var bestSrc = -1
            var bestDst = -1
            var bestCost = Double.MAX_VALUE

            for (pass in 0..1) {
                for (src in present) {
                    if (pass == 0 && pal[src].code in protectedCodes) continue
                    val cSrc = weightedCounts[src] ?: 0.0
                    val srcRow = src * palSize
                    for (dst in present) {
                        if (dst == src) continue
                        val de = palDe[srcRow + dst]
                        val cost = cSrc * de.pow(1.4)
                        if (cost < bestCost) {
                            bestCost = cost
                            bestSrc = src
                            bestDst = dst
                        }
                    }
                }
                if (bestSrc != -1) break
            }
            if (bestSrc == -1) break
            for (i in palIdx.indices) {
                if (mask[i] && palIdx[i] == bestSrc) palIdx[i] = bestDst
            }
        }
    }

    fun refinePaletteKMedoids(
        palIdx: IntArray,
        mask: BooleanArray,
        pal: List<PaletteColor>,
        protectedCodes: Set<String>,
        protection: DoubleArray,
        deAll: DoubleArray,
        iterations: Int = 3
    ) {
        val palSize = pal.size
        val fgIndices = ArrayList<Int>()
        val chosenSet = LinkedHashSet<Int>()
        for (i in palIdx.indices) {
            if (mask[i]) {
                fgIndices.add(i)
                chosenSet.add(palIdx[i])
            }
        }
        if (fgIndices.isEmpty() || chosenSet.size <= 1) return

        var chosen = chosenSet.toIntArray()
        val memberBuckets = Array(chosen.size) { ArrayList<Int>() }

        repeat(iterations) {
            for (b in memberBuckets) b.clear()
            for (fi in fgIndices.indices) {
                val cell = fgIndices[fi]
                val rowOff = cell * palSize
                var bestK = 0
                var bestD = Double.MAX_VALUE
                for (k in chosen.indices) {
                    val d = deAll[rowOff + chosen[k]]
                    if (d < bestD) {
                        bestD = d
                        bestK = k
                    }
                }
                if (bestK < memberBuckets.size) memberBuckets[bestK].add(cell)
            }

            val nextChosen = chosen.copyOf()
            val usedInNext = HashSet<Int>(chosen.size * 2)
            for (c in nextChosen) usedInNext.add(c)

            var changed = false
            for (k in chosen.indices) {
                val curColor = chosen[k]
                if (pal[curColor].code in protectedCodes) continue
                val members = memberBuckets[k]
                if (members.isEmpty()) continue

                var bestMedoid = curColor
                var bestScore = Double.MAX_VALUE
                for (cand in 0 until palSize) {
                    if (cand != curColor && cand in usedInNext) continue
                    var score = 0.0
                    for (mIdx in members.indices) {
                        val cell = members[mIdx]
                        val w = 1.0 + 0.65 * protection[cell]
                        score += deAll[cell * palSize + cand] * w
                        if (score >= bestScore) break
                    }
                    if (score < bestScore) {
                        bestScore = score
                        bestMedoid = cand
                    }
                }
                if (bestMedoid != curColor) {
                    usedInNext.remove(curColor)
                    usedInNext.add(bestMedoid)
                    nextChosen[k] = bestMedoid
                    changed = true
                }
            }
            chosen = nextChosen
            if (!changed) return@repeat
        }

        for (fi in fgIndices.indices) {
            val cell = fgIndices[fi]
            val rowOff = cell * palSize
            var bestColor = chosen[0]
            var bestD = Double.MAX_VALUE
            for (c in chosen) {
                val d = deAll[rowOff + c]
                if (d < bestD) {
                    bestD = d
                    bestColor = c
                }
            }
            palIdx[cell] = bestColor
        }
    }

    fun icmSmoothGrid(
        palIdx: IntArray,
        mask: BooleanArray,
        protection: DoubleArray,
        deAll: DoubleArray,
        palDe: DoubleArray,
        palSize: Int,
        w: Int,
        h: Int,
        iterations: Int = 4,
        spatialWeight: Double = 0.16
    ) {
        val cands = IntArray(9)
        val nbrLabels = IntArray(8)
        val nbrWeights = DoubleArray(8)
        repeat(iterations) {
            val prev = palIdx.copyOf()
            for (r in 0 until h) {
                for (c in 0 until w) {
                    val i = r * w + c
                    if (!mask[i] || protection[i] >= 0.80) continue

                    val curLabel = prev[i]
                    var candCount = 1
                    cands[0] = curLabel
                    var nbrCount = 0
                    var weightSum = 0.0

                    for (dr in -1..1) {
                        val nr = r + dr
                        if (nr !in 0 until h) continue
                        for (dc in -1..1) {
                            if (dr == 0 && dc == 0) continue
                            val nc = c + dc
                            if (nc !in 0 until w) continue
                            val ni = nr * w + nc
                            if (!mask[ni]) continue
                            val nl = prev[ni]
                            val nw = if (dr == 0 || dc == 0) 1.0 else 0.65
                            nbrLabels[nbrCount] = nl
                            nbrWeights[nbrCount] = nw
                            nbrCount++
                            weightSum += nw

                            var seen = false
                            for (k in 0 until candCount) {
                                if (cands[k] == nl) {
                                    seen = true
                                    break
                                }
                            }
                            if (!seen && candCount < 9) {
                                cands[candCount++] = nl
                            }
                        }
                    }

                    if (candCount <= 1 || nbrCount == 0 || weightSum <= 0.0) continue

                    val rowOff = i * palSize
                    val fidelityMult = 1.0 + 0.55 * protection[i]
                    var bestLabel = curLabel
                    var bestScore = Double.MAX_VALUE
                    for (k in 0 until candCount) {
                        val cand = cands[k]
                        val dataCost = deAll[rowOff + cand] * fidelityMult
                        var pairSum = 0.0
                        val candRow = cand * palSize
                        for (m in 0 until nbrCount) {
                            pairSum += palDe[candRow + nbrLabels[m]] * nbrWeights[m]
                        }
                        val score = dataCost + spatialWeight * (pairSum / weightSum)
                        if (score < bestScore) {
                            bestScore = score
                            bestLabel = cand
                        }
                    }
                    palIdx[i] = bestLabel
                }
            }
        }
    }

    fun mergeMicroIslands(
        palIdx: IntArray,
        mask: BooleanArray,
        protection: DoubleArray,
        palDe: DoubleArray,
        palSize: Int,
        w: Int,
        h: Int,
        maxIslandSize: Int = 3,
        maxProtection: Double = 0.56,
        maxDe: Double = 7.5
    ) {
        val n = w * h
        val visited = BooleanArray(n)
        val queue = IntArray(n)
        for (start in 0 until n) {
            if (!mask[start] || visited[start]) continue
            val color = palIdx[start]
            var head = 0
            var tail = 0
            visited[start] = true
            queue[tail++] = start
            var maxProt = protection[start]

            while (head < tail) {
                val cur = queue[head++]
                val cr = cur / w
                val cc = cur % w
                fun tryPush(ni: Int) {
                    if (mask[ni] && !visited[ni] && palIdx[ni] == color) {
                        visited[ni] = true
                        queue[tail++] = ni
                        if (protection[ni] > maxProt) maxProt = protection[ni]
                    }
                }
                if (cr > 0) tryPush(cur - w)
                if (cr + 1 < h) tryPush(cur + w)
                if (cc > 0) tryPush(cur - 1)
                if (cc + 1 < w) tryPush(cur + 1)
            }

            if (tail > maxIslandSize || maxProt > maxProtection) continue

            val nbrCounts = HashMap<Int, Int>()
            for (k in 0 until tail) {
                val cur = queue[k]
                val cr = cur / w
                val cc = cur % w
                fun collectNbr(ni: Int) {
                    if (mask[ni] && palIdx[ni] != color) {
                        val nc = palIdx[ni]
                        nbrCounts[nc] = (nbrCounts[nc] ?: 0) + 1
                    }
                }
                if (cr > 0) collectNbr(cur - w)
                if (cr + 1 < h) collectNbr(cur + w)
                if (cc > 0) collectNbr(cur - 1)
                if (cc + 1 < w) collectNbr(cur + 1)
            }

            if (nbrCounts.isEmpty()) continue
            var bestTarget = -1
            var bestDe = Double.MAX_VALUE
            var bestContact = -1
            val srcRow = color * palSize
            for ((target, contact) in nbrCounts) {
                val d = palDe[srcRow + target]
                if (d < bestDe - 1e-6 || (abs(d - bestDe) <= 1e-6 && contact > bestContact)) {
                    bestDe = d
                    bestTarget = target
                    bestContact = contact
                }
            }
            if (bestTarget != -1 && bestDe < maxDe) {
                for (k in 0 until tail) {
                    palIdx[queue[k]] = bestTarget
                }
            }
        }
    }
}
