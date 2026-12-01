package com.pindoustudio.app.engine.converter

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Advanced GitHub-derived spatial sampling engines:
 * 1. **Gerstner SIGGRAPH/NPAR 2012 Palette-Coupled SLIC Superpixel Abstraction**
 *    (ported from `harry75369/Resample` with fixes: real 3x3 CIE Lab bilateral filter + eyeSocket lock);
 * 2. **Salience- & Darkness-Weighted 6-bit Discrete Mode Voting**
 *    (synthesizing `sedthh/pyxelate` Lab Sobel, `gametorch` darkness priority, and `zwhy149` thin-line continuity).
 */
internal object SlicAbstractionSampler {

    /**
     * Runs fast palette-coupled SLIC superpixel abstraction directly over the super-resolved working image.
     * Mutates `outRgb` and `outRawRgb` for active masked cells while keeping `eyeBoost` cells anchored to raw tones.
     */
    fun applyCoupledSlicAbstraction(
        hiPx: IntArray,
        hw: Int,
        hh: Int,
        fgHi: BooleanArray?,
        tw: Int,
        th: Int,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        subPal: List<PaletteColor>,
        cap: Int,
        outRgb: IntArray,
        outRawRgb: IntArray
    ) {
        val hn = hw * hh
        val inL = FloatArray(hn)
        val inA = FloatArray(hn)
        val inB = FloatArray(hn)
        val isFg = BooleanArray(hn)
        for (i in 0 until hn) {
            val col = hiPx[i]
            isFg[i] = (fgHi == null || fgHi[i]) && argbAlpha(col) >= 128
            val lab = PaletteRepository.rgbToLab(argbRed(col), argbGreen(col), argbBlue(col))
            inL[i] = lab[0].toFloat()
            inA[i] = lab[1].toFloat()
            inB[i] = lab[2].toFloat()
        }

        val grad = FloatArray(hn)
        var maxGrad = 1f
        for (r in 1 until hh - 1) {
            val rOff = r * hw
            for (c in 1 until hw - 1) {
                val i = rOff + c
                if (!isFg[i]) continue
                val gL = abs(inL[i + 1] - inL[i - 1]) + abs(inL[i + hw] - inL[i - hw])
                val ga = abs(inA[i + 1] - inA[i - 1]) + abs(inA[i + hw] - inA[i - hw])
                val gb = abs(inB[i + 1] - inB[i - 1]) + abs(inB[i + hw] - inB[i - hw])
                val g = sqrt(gL * gL + 0.5f * (ga * ga + gb * gb))
                grad[i] = g
                if (g > maxGrad) maxGrad = g
            }
        }

        val nCells = tw * th
        val spX = FloatArray(nCells)
        val spY = FloatArray(nCells)
        val spL = FloatArray(nCells)
        val spA = FloatArray(nCells)
        val spB = FloatArray(nCells)
        val spImportance = DoubleArray(nCells)

        val cellStepX = hw.toFloat() / tw
        val cellStepY = hh.toFloat() / th
        val S = max(2.2f, min(cellStepX, cellStepY))

        for (r in 0 until th) {
            for (c in 0 until tw) {
                val k = r * tw + c
                spX[k] = (c + 0.5f) * cellStepX
                spY[k] = (r + 0.5f) * cellStepY
                if (mask[k]) {
                    val col = outRgb[k]
                    val lab = PaletteRepository.rgbToLab(argbRed(col), argbGreen(col), argbBlue(col))
                    spL[k] = lab[0].toFloat()
                    spA[k] = lab[1].toFloat()
                    spB[k] = lab[2].toFloat()
                    val sx = spX[k].toInt().coerceIn(0, hw - 1)
                    val sy = spY[k].toInt().coerceIn(0, hh - 1)
                    val gNorm = (grad[sy * hw + sx] / maxGrad).coerceIn(0f, 1f)
                    val darkBonus = if (spL[k] < 35f) 0.75 else 0.0
                    spImportance[k] = 1.0 + 1.5 * gNorm + darkBonus + (if (eyeBoost[k]) 2.0 else 0.0)
                }
            }
        }

        // Initialize compact K-cluster palette in CIE Lab via importance-weighted farthest-point + 4 K-Means steps
        val kPal = cap.coerceIn(4, 24)
        val palL = FloatArray(kPal)
        val palA = FloatArray(kPal)
        val palB = FloatArray(kPal)
        val activeCells = (0 until nCells).filter { mask[it] }
        if (activeCells.isEmpty()) return

        var seedCell = activeCells.maxByOrNull { spImportance[it] * (100f - spL[it]) } ?: activeCells[0]
        palL[0] = spL[seedCell]; palA[0] = spA[seedCell]; palB[0] = spB[seedCell]
        val minDistToSeed = DoubleArray(nCells) { Double.MAX_VALUE }
        var actualK = 1
        while (actualK < kPal) {
            var bestNext = -1
            var bestScore = -1.0
            for (c in activeCells) {
                val dl = spL[c] - palL[actualK - 1]
                val da = spA[c] - palA[actualK - 1]
                val db = spB[c] - palB[actualK - 1]
                val d = (dl * dl + da * da + db * db).toDouble()
                if (d < minDistToSeed[c]) minDistToSeed[c] = d
                val sc = minDistToSeed[c] * spImportance[c]
                if (sc > bestScore) {
                    bestScore = sc
                    bestNext = c
                }
            }
            if (bestNext < 0 || bestScore <= 1e-3) break
            seedCell = bestNext
            palL[actualK] = spL[seedCell]
            palA[actualK] = spA[seedCell]
            palB[actualK] = spB[seedCell]
            actualK++
        }

        val assoc = IntArray(nCells)
        val bestDist = FloatArray(hn)
        val owner = IntArray(hn)
        val sumX = DoubleArray(nCells)
        val sumY = DoubleArray(nCells)
        val sumL = DoubleArray(nCells)
        val sumA = DoubleArray(nCells)
        val sumB = DoubleArray(nCells)
        val cnt = IntArray(nCells)

        val bilatL = FloatArray(nCells)
        val bilatA = FloatArray(nCells)
        val bilatB = FloatArray(nCells)
        val nextX = FloatArray(nCells)
        val nextY = FloatArray(nCells)

        val palSize = subPal.size
        val mCompact = 38f
        val spatialWBase = mCompact / S

        val numIters = 7
        for (iter in 0 until numIters) {
            // 1. Update cluster association per superpixel (snap centroids to real MARD beads on final 2 passes)
            for (k in activeCells) {
                var bestM = 0
                var bestD = Float.MAX_VALUE
                for (m in 0 until actualK) {
                    val dl = spL[k] - palL[m]
                    val da = spA[k] - palA[m]
                    val db = spB[k] - palB[m]
                    val d = dl * dl + (da * da + db * db) * 1.85f
                    if (d < bestD) { bestD = d; bestM = m }
                }
                assoc[k] = bestM
            }

            // 2. Coupled SLIC assignment around each superpixel box
            bestDist.fill(Float.MAX_VALUE)
            owner.fill(-1)
            for (k in activeCells) {
                val cx = spX[k]
                val cy = spY[k]
                val m = assoc[k]
                val pL = palL[m]
                val pA = palA[m]
                val pB = palB[m]
                val sw = if (eyeBoost[k]) spatialWBase * 4.0f else spatialWBase
                val y0 = max(0, floor((cy - S * 1.15f).toDouble()).toInt())
                val y1 = min(hh - 1, ceil((cy + S * 1.15f).toDouble()).toInt())
                val x0 = max(0, floor((cx - S * 1.15f).toDouble()).toInt())
                val x1 = min(hw - 1, ceil((cx + S * 1.15f).toDouble()).toInt())

                for (py in y0..y1) {
                    val dy = py + 0.5f - cy
                    val rowOff = py * hw
                    for (px in x0..x1) {
                        val pi = rowOff + px
                        if (!isFg[pi]) continue
                        val dx = px + 0.5f - cx
                        val dl = inL[pi] - pL
                        val da = inA[pi] - pA
                        val db = inB[pi] - pB
                        val d = sqrt(dl * dl + da * da + db * db) + sw * hypot(dx, dy)
                        if (d < bestDist[pi]) {
                            bestDist[pi] = d
                            owner[pi] = k
                        }
                    }
                }
            }

            // 3. Gather superpixel means
            sumX.fill(0.0); sumY.fill(0.0); sumL.fill(0.0); sumA.fill(0.0); sumB.fill(0.0); cnt.fill(0)
            for (pi in 0 until hn) {
                val k = owner[pi]
                if (k >= 0) {
                    sumX[k] += (pi % hw) + 0.5
                    sumY[k] += (pi / hw) + 0.5
                    sumL[k] += inL[pi]
                    sumA[k] += inA[pi]
                    sumB[k] += inB[pi]
                    cnt[k]++
                }
            }
            for (k in activeCells) {
                val nPx = cnt[k]
                if (nPx > 0) {
                    if (!eyeBoost[k]) {
                        spX[k] = (sumX[k] / nPx).toFloat()
                        spY[k] = (sumY[k] / nPx).toFloat()
                    }
                    spL[k] = (sumL[k] / nPx).toFloat()
                    spA[k] = (sumA[k] / nPx).toFloat()
                    spB[k] = (sumB[k] / nPx).toFloat()
                }
            }

            // 4. 60/40 Laplacian center smoothing (keeps grid order intact, prevents tangling)
            for (r in 0 until th) {
                for (c in 0 until tw) {
                    val k = r * tw + c
                    if (!mask[k] || eyeBoost[k]) {
                        nextX[k] = spX[k]; nextY[k] = spY[k]
                        continue
                    }
                    var nSumX = 0f; var nSumY = 0f; var nCnt = 0
                    fun addNbr(nk: Int) {
                        if (mask[nk]) { nSumX += spX[nk]; nSumY += spY[nk]; nCnt++ }
                    }
                    if (r > 0) addNbr(k - tw)
                    if (r + 1 < th) addNbr(k + tw)
                    if (c > 0) addNbr(k - 1)
                    if (c + 1 < tw) addNbr(k + 1)
                    if (nCnt > 0) {
                        nextX[k] = 0.62f * spX[k] + 0.38f * (nSumX / nCnt)
                        nextY[k] = 0.62f * spY[k] + 0.38f * (nSumY / nCnt)
                    } else {
                        nextX[k] = spX[k]; nextY[k] = spY[k]
                    }
                }
            }
            for (k in activeCells) { spX[k] = nextX[k]; spY[k] = nextY[k] }

            // 5. Real 3x3 CIE Lab Bilateral Filter (fixing harry75369's sigma=0 bug)
            val twoSigmaR2 = 2.0f * 12.0f * 12.0f
            for (r in 0 until th) {
                for (c in 0 until tw) {
                    val k = r * tw + c
                    if (!mask[k] || eyeBoost[k]) {
                        bilatL[k] = spL[k]; bilatA[k] = spA[k]; bilatB[k] = spB[k]
                        continue
                    }
                    val l0 = spL[k]; val a0 = spA[k]; val b0 = spB[k]
                    var wSum = 0f; var sL = 0f; var sA = 0f; var sB = 0f
                    for (dr in -1..1) {
                        val nr = r + dr
                        if (nr !in 0 until th) continue
                        for (dc in -1..1) {
                            val nc = c + dc
                            if (nc !in 0 until tw) continue
                            val nk = nr * tw + nc
                            if (!mask[nk]) continue
                            val ws = if (dr == 0 && dc == 0) 1.0f else if (dr == 0 || dc == 0) 0.52f else 0.27f
                            val dl = spL[nk] - l0
                            val da = spA[nk] - a0
                            val db = spB[nk] - b0
                            val wr = kotlin.math.exp(-((dl * dl + da * da + db * db) / twoSigmaR2).toDouble()).toFloat()
                            val w = ws * wr
                            wSum += w
                            sL += spL[nk] * w; sA += spA[nk] * w; sB += spB[nk] * w
                        }
                    }
                    if (wSum > 1e-6f) {
                        bilatL[k] = sL / wSum; bilatA[k] = sA / wSum; bilatB[k] = sB / wSum
                    } else {
                        bilatL[k] = l0; bilatA[k] = a0; bilatB[k] = b0
                    }
                }
            }
            for (k in activeCells) { spL[k] = bilatL[k]; spA[k] = bilatA[k]; spB[k] = bilatB[k] }

            // 6. Update palette cluster centroids in Lab (snapped to nearest MARD physical bead on final 2 passes)
            val cW = DoubleArray(actualK)
            val cL = DoubleArray(actualK)
            val cA = DoubleArray(actualK)
            val cB = DoubleArray(actualK)
            for (k in activeCells) {
                val m = assoc[k]
                val w = spImportance[k]
                cW[m] += w
                cL[m] += spL[k] * w; cA[m] += spA[k] * w; cB[m] += spB[k] * w
            }
            for (m in 0 until actualK) {
                if (cW[m] <= 0.0) continue
                var ml = cL[m] / cW[m]
                var ma = cA[m] / cW[m]
                var mb = cB[m] / cW[m]
                if (iter >= numIters - 2) {
                    // Gently pop saturation before physical snapping per Gerstner Sec 4.2 (skip olive-khaki shadows)
                    if (ma >= -1.0 || mb <= -8.0) {
                        ma *= 1.07
                        mb *= 1.07
                    }
                    var bestP = 0
                    var bestPd = Double.MAX_VALUE
                    for (p in 0 until palSize) {
                        val e = subPal[p]
                        val d = PaletteRepository.labDist(ml, ma, mb, e.labL, e.labA, e.labB)
                        if (d < bestPd) { bestPd = d; bestP = p }
                    }
                    ml = subPal[bestP].labL
                    ma = subPal[bestP].labA
                    mb = subPal[bestP].labB
                }
                palL[m] = ml.toFloat(); palA[m] = ma.toFloat(); palB[m] = mb.toFloat()
            }
        }

        // Emit crisp SLIC-sampled RGB back into outRgb (gently preserving raw eye cues inside eyeBoost)
        for (k in activeCells) {
            var lOut = spL[k].toDouble()
            var aOut = spA[k].toDouble()
            var bOut = spB[k].toDouble()
            val chroma = hypot(aOut, bOut)
            if (!eyeBoost[k] && chroma >= 14.0 && lOut < 86.0 && (aOut >= -0.5 || bOut <= -8.0)) {
                aOut *= 1.07
                bOut *= 1.07
            }
            val slicRgb = labToSrgb(lOut, aOut, bOut)
            if (eyeBoost[k]) {
                val orig = outRgb[k]
                val rM = (argbRed(orig) * 0.72 + argbRed(slicRgb) * 0.28).roundToInt().coerceIn(0, 255)
                val gM = (argbGreen(orig) * 0.72 + argbGreen(slicRgb) * 0.28).roundToInt().coerceIn(0, 255)
                val bM = (argbBlue(orig) * 0.72 + argbBlue(slicRgb) * 0.28).roundToInt().coerceIn(0, 255)
                outRgb[k] = packRgb(rM, gM, bM)
            } else {
                outRgb[k] = slicRgb
                outRawRgb[k] = slicRgb
            }
        }
    }

    /**
     * Anime / illustration discrete 6-bit salience- & darkness-weighted mode sampler.
     * Preserves 1px dark line art and tiny bright accents without gradient averaging blur.
     */
    fun sampleCartoonSalienceGrid(
        hiPx: IntArray,
        hw: Int,
        hh: Int,
        fgHi: BooleanArray?,
        tw: Int,
        th: Int,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        outRgb: IntArray,
        outRawRgb: IntArray
    ) {
        val hn = hw * hh
        val lum = FloatArray(hn)
        val sat = FloatArray(hn)
        val isFg = BooleanArray(hn)
        for (i in 0 until hn) {
            val col = hiPx[i]
            isFg[i] = (fgHi == null || fgHi[i]) && argbAlpha(col) >= 128
            val r = argbRed(col).toFloat()
            val g = argbGreen(col).toFloat()
            val b = argbBlue(col).toFloat()
            val mx = max(r, max(g, b))
            val mn = min(r, min(g, b))
            lum[i] = 0.2126f * r + 0.7152f * g + 0.0722f * b
            sat[i] = if (mx > 1f) (mx - mn) / mx else 0f
        }
        val grad = FloatArray(hn)
        for (r in 1 until hh - 1) {
            val rowOff = r * hw
            for (c in 1 until hw - 1) {
                val i = rowOff + c
                if (!isFg[i]) continue
                grad[i] = (abs(lum[i + 1] - lum[i - 1]) + abs(lum[i + hw] - lum[i - hw])) * 0.5f / 255f
            }
        }

        val binWeights = HashMap<Int, Double>(32)
        val binSumR = HashMap<Int, Double>(32)
        val binSumG = HashMap<Int, Double>(32)
        val binSumB = HashMap<Int, Double>(32)
        val binSumCnt = HashMap<Int, Double>(32)

        for (r in 0 until th) {
            val sy0 = floor(r.toDouble() * hh / th).toInt().coerceIn(0, hh - 1)
            val sy1 = ceil((r + 1).toDouble() * hh / th).toInt().coerceIn(sy0 + 1, hh)
            for (c in 0 until tw) {
                val cellIdx = r * tw + c
                if (!mask[cellIdx] || eyeBoost[cellIdx]) continue
                val sx0 = floor(c.toDouble() * hw / tw).toInt().coerceIn(0, hw - 1)
                val sx1 = ceil((c + 1).toDouble() * hw / tw).toInt().coerceIn(sx0 + 1, hw)

                binWeights.clear(); binSumR.clear(); binSumG.clear(); binSumB.clear(); binSumCnt.clear()
                var totalCnt = 0
                var darkOutlineRows = 0
                var darkOutlineCols = 0
                var darkCnt = 0
                val rowHasDark = BooleanArray(sy1 - sy0)
                val colHasDark = BooleanArray(sx1 - sx0)

                for (sy in sy0 until sy1) {
                    val rOff = sy * hw
                    for (sx in sx0 until sx1) {
                        val idx = rOff + sx
                        if (!isFg[idx]) continue
                        totalCnt++
                        val col = hiPx[idx]
                        val rr = argbRed(col)
                        val gg = argbGreen(col)
                        val bb = argbBlue(col)
                        val lv = lum[idx]
                        val sv = sat[idx]
                        val gv = grad[idx]

                        val isOutline = lv <= 68f && sv < 0.25f && gv >= 0.06f
                        if (isOutline) {
                            darkCnt++
                            rowHasDark[sy - sy0] = true
                            colHasDark[sx - sx0] = true
                        }
                        val w = when {
                            isOutline -> 1.65 + min(1.15, gv * 2.2)
                            sv >= 0.25f -> 1.40 + sv * 1.1 + min(0.6, gv * 1.4)
                            lv >= 225f -> 0.92
                            else -> 1.0 + min(0.8, gv * 1.2)
                        }
                        val key = ((rr ushr 4) shl 8) or ((gg ushr 4) shl 4) or (bb ushr 4)
                        binWeights[key] = (binWeights[key] ?: 0.0) + w
                        binSumR[key] = (binSumR[key] ?: 0.0) + rr * w
                        binSumG[key] = (binSumG[key] ?: 0.0) + gg * w
                        binSumB[key] = (binSumB[key] ?: 0.0) + bb * w
                        binSumCnt[key] = (binSumCnt[key] ?: 0.0) + w
                    }
                }
                if (totalCnt == 0 || binWeights.isEmpty()) continue
                for (b in rowHasDark) if (b) darkOutlineRows++
                for (b in colHasDark) if (b) darkOutlineCols++
                val rowCont = darkOutlineRows.toDouble() / max(1, sy1 - sy0)
                val colCont = darkOutlineCols.toDouble() / max(1, sx1 - sx0)
                val darkCov = darkCnt.toDouble() / totalCnt

                val ranked = binWeights.entries.sortedByDescending { it.value }
                var winKey = ranked[0].key
                val winR = ((binSumR[winKey] ?: 0.0) / (binSumCnt[winKey] ?: 1.0)).roundToInt()
                val winG = ((binSumG[winKey] ?: 0.0) / (binSumCnt[winKey] ?: 1.0)).roundToInt()
                val winB = ((binSumB[winKey] ?: 0.0) / (binSumCnt[winKey] ?: 1.0)).roundToInt()
                val winLum = 0.2126 * winR + 0.7152 * winG + 0.0722 * winB

                // zwhy149 thin-line continuity guard: reject isolated non-continuous outline fringes
                if (winLum <= 76.0 && darkCov < 0.45 && max(rowCont, colCont) < 0.78 && ranked.size > 1) {
                    winKey = ranked[1].key
                }

                val denom = max(1e-6, binSumCnt[winKey] ?: 1.0)
                val rOut = ((binSumR[winKey] ?: 0.0) / denom).roundToInt().coerceIn(0, 255)
                val gOut = ((binSumG[winKey] ?: 0.0) / denom).roundToInt().coerceIn(0, 255)
                val bOut = ((binSumB[winKey] ?: 0.0) / denom).roundToInt().coerceIn(0, 255)
                val packed = packRgb(rOut, gOut, bOut)
                outRgb[cellIdx] = packed
                outRawRgb[cellIdx] = packed
            }
        }
    }

    private fun labToSrgb(l: Double, a: Double, b: Double): Int {
        val fy = (l + 16.0) / 116.0
        val fx = a / 500.0 + fy
        val fz = fy - b / 200.0
        fun invF(t: Double): Double {
            val t3 = t * t * t
            return if (t3 > 0.008856) t3 else (t - 16.0 / 116.0) / 7.787
        }
        val x = 0.95047 * invF(fx)
        val y = 1.00000 * invF(fy)
        val z = 1.08883 * invF(fz)

        val lr = (+3.2404542 * x - 1.5371385 * y - 0.4985314 * z).coerceIn(0.0, 1.0)
        val lg = (-0.9692660 * x + 1.8760108 * y + 0.0415560 * z).coerceIn(0.0, 1.0)
        val lb = (+0.0556434 * x - 0.2040259 * y + 1.0572252 * z).coerceIn(0.0, 1.0)
        fun gamma(u: Double): Int {
            val v = if (u <= 0.0031308) 12.92 * u else 1.055 * Math.pow(u, 1.0 / 2.4) - 0.055
            return (v * 255.0).roundToInt().coerceIn(0, 255)
        }
        return packRgb(gamma(lr), gamma(lg), gamma(lb))
    }
}
