package com.pindoustudio.app.engine.converter

import android.graphics.Bitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Multi-scale eye-pair localization engine:
 * - High-contrast dark pupils in fur (`bright_ring`), measuring strict inner-core catchlights (`hasInnerGlint`)
 *   and warm brown eyelid fractions (`brownFrac`, `warmLidRgb`);
 * - Dark-fur mask sclera+pupil pair detection (`detectDarkMaskEyePair`, e.g., calico masks);
 * - Frontal horizontal alignment (`unifyFrontalEyePair`).
 */
internal object EyeDetector {

    private fun scaleBitmapArgb(srcPx: IntArray, w: Int, h: Int, dw: Int, dh: Int): IntArray {
        val tmpBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        tmpBmp.setPixels(srcPx, 0, w, 0, 0, w, h)
        val upBmp = Bitmap.createScaledBitmap(tmpBmp, dw, dh, true)
        val out = IntArray(dw * dh)
        upBmp.getPixels(out, 0, dw, 0, 0, dw, dh)
        tmpBmp.recycle()
        upBmp.recycle()
        return out
    }

    fun detectDarkMaskEyePair(
        lum: FloatArray,
        ch: FloatArray,
        dw: Int,
        dh: Int,
        scaleD: Double,
        fg: BooleanArray
    ): List<RawEyeCand> {
        val dn = dw * dh
        val yLo = (dh * 0.35).toInt()
        val yHi = (dh * 0.68).toInt()
        var midTotal = 0
        var midDark = 0
        for (r in yLo until yHi) {
            val rowOff = r * dw
            for (c in 0 until dw) {
                val i = rowOff + c
                if (fg[i]) {
                    midTotal++
                    if (lum[i] < 48f) midDark++
                }
            }
        }
        if (midTotal == 0 || midDark.toFloat() / midTotal < 0.12f) return emptyList()

        val locBg = ColorPhotoEnhancer.computeLocalMeanMask(lum, fg, dw, dh, max(6, (min(dh, dw) * 0.045f).toInt()))
        val locMin = ColorPhotoEnhancer.computeSlidingMinMask(lum, fg, dw, dh, max(3, (min(dh, dw) * 0.032f).toInt()))
        val scleraMask = BooleanArray(dn)
        val bandY0 = (dh * 0.42).toInt()
        val bandY1 = (dh * 0.66).toInt()
        for (r in bandY0..min(dh - 1, bandY1)) {
            val rowOff = r * dw
            for (c in 0 until dw) {
                val i = rowOff + c
                if (!fg[i]) continue
                if (lum[i] in 22f..120f && ch[i] <= 34f && locBg[i] <= 52f && locMin[i] <= 22f && (lum[i] - locMin[i]) >= 7f) {
                    scleraMask[i] = true
                }
            }
        }

        val visited = BooleanArray(dn)
        val queue = IntArray(dn)
        val minA = max(20, (dn * 0.00025).toInt())
        val maxA = (dn * 0.055).toInt()
        val cands = ArrayList<RawEyeCand>()

        for (start in 0 until dn) {
            if (!scleraMask[start] || visited[start]) continue
            var head = 0
            var tail = 0
            visited[start] = true
            queue[tail++] = start
            while (head < tail) {
                val cur = queue[head++]
                val cr = cur / dw
                val cc = cur % dw
                for (dr in -1..1) {
                    val nr = cr + dr
                    if (nr !in 0 until dh) continue
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nc = cc + dc
                        if (nc in 0 until dw) {
                            val ni = nr * dw + nc
                            if (scleraMask[ni] && !visited[ni]) {
                                visited[ni] = true
                                queue[tail++] = ni
                            }
                        }
                    }
                }
            }
            val area = tail
            if (area !in minA..maxA) continue
            var cMin = dw
            var cMax = -1
            val compLums = FloatArray(area)
            for (k in 0 until area) {
                val pos = queue[k]
                val pc = pos % dw
                if (pc < cMin) cMin = pc
                if (pc > cMax) cMax = pc
                compLums[k] = lum[pos]
            }
            if (cMin <= dw * 0.14 || cMax >= dw * 0.88) continue
            val scP40 = percentileFloat(compLums, 0.40f)
            var sSumY = 0.0
            var sSumX = 0.0
            var bCnt = 0
            var br0 = dh
            var br1 = -1
            var bc0 = dw
            var bc1 = -1
            var scChSum = 0.0
            var scLumSum = 0.0
            for (k in 0 until area) {
                val pos = queue[k]
                scLumSum += lum[pos]
                if (lum[pos] >= scP40) {
                    val pr = pos / dw
                    val pc = pos % dw
                    sSumY += pr
                    sSumX += pc
                    bCnt++
                    if (pr < br0) br0 = pr
                    if (pr > br1) br1 = pr
                    if (pc < bc0) bc0 = pc
                    if (pc > bc1) bc1 = pc
                    scChSum += ch[pos]
                }
            }
            if (bCnt < 10) continue
            val cyS = sSumY / bCnt
            val cxS = sSumX / bCnt
            val bh = br1 - br0 + 1
            val bw = bc1 - bc0 + 1
            val scleraMidY = 0.55 * br0 + 0.45 * br1

            val win = max(14, (min(dh, dw) * 0.095).toInt())
            val pr0 = max((dh * 0.42).toInt(), cyS.toInt() - win)
            val pr1 = min((dh * 0.64).toInt(), cyS.toInt() + win)
            val pc0 = max((dw * 0.24).toInt(), cxS.toInt() - win)
            val pc1 = min((dw * 0.84).toInt(), cxS.toInt() + win)
            if (pr1 <= pr0 || pc1 <= pc0) continue

            var darkCnt = 0
            var wSum = 0.0
            var pyNum = 0.0
            var pxNum = 0.0
            var patchMin = 255.0
            for (pr in pr0..pr1) {
                val rowOff = pr * dw
                for (pc in pc0..pc1) {
                    val idx = rowOff + pc
                    val lv = lum[idx].toDouble()
                    if (lv < patchMin) patchMin = lv
                    if (lv <= 20.0 && ch[idx] <= 18f) {
                        darkCnt++
                        val dS = hypot((pr - scleraMidY) * 1.4, pc - cxS)
                        val wP = (24.0 - lv) / (dS + 5.0)
                        wSum += wP
                        pyNum += pr * wP
                        pxNum += pc * wP
                    }
                }
            }
            if (darkCnt < 12 || wSum <= 1e-6) continue
            val pY = pyNum / wSum
            val pX = pxNum / wSum
            val eyC = 0.65 * pY + 0.35 * scleraMidY
            val exC = 0.62 * pX + 0.38 * cxS

            val estRy = max(min(dh * 0.064, max(bh * 0.50, 4.8)), 4.6)
            val estRx = max(min(dw * 0.064, max(bw * 0.54, 5.2)), 5.0)
            val contrastS = (scLumSum / area) - patchMin
            if (contrastS < 10.0) continue
            val rEst = max(4.5, min(min(dw, dh) * 0.065, sqrt(area / PI)))
            val effArea = min(area.toDouble(), dw * dh * 0.008)
            val score = effArea * min(55.0, contrastS + 10.0)
            cands.add(
                RawEyeCand(
                    cy = eyC / scaleD,
                    cx = exC / scaleD,
                    rxPx = estRx / scaleD,
                    ryPx = estRy / scaleD,
                    rPx = rEst / scaleD,
                    fill = 0.7,
                    coreLum = patchMin,
                    ringLum = locBg[eyC.toInt().coerceIn(0, dh - 1) * dw + exC.toInt().coerceIn(0, dw - 1)].toDouble(),
                    contrast = contrastS,
                    chroma = scChSum / bCnt,
                    hlDy = -0.35,
                    hlDx = -0.30,
                    score = score,
                    kind = "dark_mask",
                    pCy = pY / scaleD,
                    pCx = pX / scaleD
                )
            )
        }

        if (cands.size < 2) return emptyList()
        val ow = dw / scaleD
        var bestPair: Pair<RawEyeCand, RawEyeCand>? = null
        var bestP = -1.0
        for (i in cands.indices) {
            for (j in i + 1 until cands.size) {
                val a = cands[i]
                val b = cands[j]
                val dx = abs(a.cx - b.cx)
                val dy = abs(a.cy - b.cy)
                if (dx < ow * 0.25 || dx > ow * 0.72 || dy > dx * 0.20) continue
                if (min(a.cx, b.cx) > ow * 0.45 || max(a.cx, b.cx) < ow * 0.55) continue
                val rr = min(a.rPx, b.rPx) / max(a.rPx, b.rPx)
                if (rr < 0.35) continue
                val ps = (a.score + b.score) * (1.0 - 0.5 * dy / max(1.0, dx))
                if (ps > bestP) {
                    bestP = ps
                    bestPair = a to b
                }
            }
        }
        return bestPair?.let { listOf(it.first, it.second) } ?: emptyList()
    }

    fun detectHighResEyePair(
        wb: RgbPlanes,
        origPx: IntArray,
        w: Int,
        h: Int,
        fgMask: BooleanArray?,
        upscaleArgb: (IntArray, Int, Int, Int, Int) -> IntArray = ::scaleBitmapArgb
    ): List<RawEyeCand> {
        val wbPx = IntArray(w * h) { i ->
            val a = argbAlpha(origPx[i])
            if (a < 128) origPx[i] else packArgb(
                a,
                wb.r[i].roundToInt().coerceIn(0, 255),
                wb.g[i].roundToInt().coerceIn(0, 255),
                wb.b[i].roundToInt().coerceIn(0, 255)
            )
        }
        val scale = max(1f, 360f / min(w, h))
        val dw = max(w, (w * scale).roundToInt())
        val dh = max(h, (h * scale).roundToInt())
        val scaleD = dw.toDouble() / w
        val detPx: IntArray
        val detFg: BooleanArray?
        if (dw != w || dh != h) {
            detPx = upscaleArgb(wbPx, w, h, dw, dh)
            detFg = fgMask?.let { srcMask ->
                BooleanArray(dw * dh) { i ->
                    val rr = ((i / dw) / scaleD).roundToInt().coerceIn(0, h - 1)
                    val cc = ((i % dw) / scaleD).roundToInt().coerceIn(0, w - 1)
                    srcMask[rr * w + cc]
                }
            }
        } else {
            detPx = wbPx
            detFg = fgMask
        }

        val dn = dw * dh
        val lum = FloatArray(dn)
        val chroma = FloatArray(dn)
        val fg = BooleanArray(dn) { i -> (detFg == null || detFg[i]) && argbAlpha(detPx[i]) >= 128 }
        var fgArea = 0
        var fgY0 = dh
        var fgY1 = -1
        var fgX0 = dw
        var fgX1 = -1
        for (r in 0 until dh) {
            for (c in 0 until dw) {
                val i = r * dw + c
                val col = detPx[i]
                val rv = argbRed(col).toFloat()
                val gv = argbGreen(col).toFloat()
                val bv = argbBlue(col).toFloat()
                lum[i] = 0.299f * rv + 0.587f * gv + 0.114f * bv
                chroma[i] = max(rv, max(gv, bv)) - min(rv, min(gv, bv))
                if (fg[i]) {
                    fgArea++
                    if (r < fgY0) fgY0 = r
                    if (r > fgY1) fgY1 = r
                    if (c < fgX0) fgX0 = c
                    if (c > fgX1) fgX1 = c
                }
            }
        }
        if (fgArea < 64 || fgY1 <= fgY0) return emptyList()
        val fgH = max(1.0, (fgY1 - fgY0 + 1).toDouble())

        val meanSm = ColorPhotoEnhancer.computeLocalMeanMask(lum, fg, dw, dh, max(9, (min(dh, dw) * 0.06f).toInt()))
        val meanLg = ColorPhotoEnhancer.computeLocalMeanMask(lum, fg, dw, dh, max(18, (min(dh, dw) * 0.13f).toInt()))

        val candMask = BooleanArray(dn)
        for (i in 0 until dn) {
            if (!fg[i] || lum[i] >= 78f || chroma[i] >= 46f) continue
            val localRef = max(meanSm[i], meanLg[i])
            if (localRef - lum[i] >= 34f) candMask[i] = true
        }

        val visited = BooleanArray(dn)
        val queue = IntArray(dn)
        val cands = ArrayList<RawEyeCand>()
        val minArea = max(14, (dn * 0.00010).toInt())
        val maxArea = (dn * 0.045).toInt()

        for (start in 0 until dn) {
            if (!candMask[start] || visited[start]) continue
            var head = 0
            var tail = 0
            visited[start] = true
            queue[tail++] = start
            while (head < tail) {
                val cur = queue[head++]
                val cr = cur / dw
                val cc = cur % dw
                for (dr in -1..1) {
                    val nr = cr + dr
                    if (nr !in 0 until dh) continue
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val nc = cc + dc
                        if (nc in 0 until dw) {
                            val ni = nr * dw + nc
                            if (candMask[ni] && !visited[ni]) {
                                visited[ni] = true
                                queue[tail++] = ni
                            }
                        }
                    }
                }
            }
            val area = tail
            if (area !in minArea..maxArea) continue
            var r0 = dh
            var r1 = -1
            var c0 = dw
            var c1 = -1
            var sumY = 0.0
            var sumX = 0.0
            var sumLum = 0.0
            var minLumVal = 255.0
            var sumChroma = 0.0
            for (k in 0 until area) {
                val pos = queue[k]
                val pr = pos / dw
                val pc = pos % dw
                if (pr < r0) r0 = pr
                if (pr > r1) r1 = pr
                if (pc < c0) c0 = pc
                if (pc > c1) c1 = pc
                sumY += pr
                sumX += pc
                sumLum += lum[pos]
                if (lum[pos] < minLumVal) minLumVal = lum[pos].toDouble()
                sumChroma += chroma[pos]
            }
            if (r0 <= (dh * 0.04).toInt() || r1 >= (dh * 0.96).toInt() || c0 <= (dw * 0.04).toInt() || c1 >= (dw * 0.96).toInt()) continue
            val bh = r1 - r0 + 1
            val bw = c1 - c0 + 1
            if (max(bh, bw).toDouble() / max(1, min(bh, bw)) > 2.35) continue
            val fill = area.toDouble() / max(1, bh * bw)
            if (fill < 0.43) continue
            val cy = sumY / area
            val cx = sumX / area
            if ((cy - fgY0) / fgH > 0.72) continue
            val coreLum = sumLum / area
            val coreChroma = sumChroma / area
            if (coreLum > 68.0 || minLumVal > 46.0 || coreChroma > 40.0) continue

            val padR = max(5, (max(bh, bw) * 0.90).toInt())
            val ry0 = max(0, r0 - padR)
            val ry1 = min(dh - 1, r1 + padR)
            val rx0 = max(0, c0 - padR)
            val rx1 = min(dw - 1, c1 + padR)

            fun wingBright(yr0: Int, yr1: Int, xc0: Int, xc1: Int): Boolean {
                var sum = 0.0
                var cnt = 0
                for (rr in yr0..yr1) {
                    for (cc in xc0..xc1) {
                        val idx = rr * dw + cc
                        if (fg[idx]) {
                            sum += lum[idx]
                            cnt++
                        }
                    }
                }
                return cnt > 0 && (sum / cnt) >= coreLum + 32.0
            }
            var sidesBright = 0
            if (r0 > ry0 && wingBright(ry0, r0 - 1, c0, c1)) sidesBright++
            if (ry1 > r1 && wingBright(r1 + 1, ry1, c0, c1)) sidesBright++
            if (c0 > rx0 && wingBright(r0, r1, rx0, c0 - 1)) sidesBright++
            if (rx1 > c1 && wingBright(r0, r1, c1 + 1, rx1)) sidesBright++
            if (sidesBright < 3) continue

            val ringList = FloatArray((ry1 - ry0 + 1) * (rx1 - rx0 + 1))
            var ringCnt = 0
            var ringLumSum = 0.0
            var ringRSum = 0.0
            var ringBSum = 0.0
            for (rr in ry0..ry1) {
                for (cc in rx0..rx1) {
                    if (rr in r0..r1 && cc in c0..c1) continue
                    val idx = rr * dw + cc
                    if (!fg[idx]) continue
                    val lv = lum[idx]
                    ringList[ringCnt++] = lv
                    ringLumSum += lv
                    val col = detPx[idx]
                    ringRSum += argbRed(col)
                    ringBSum += argbBlue(col)
                }
            }
            if (ringCnt < 16) continue
            val ringLum = ringLumSum / ringCnt
            val ringP80 = percentileFloat(ringList.copyOf(ringCnt), 0.80f).toDouble()
            val contrast = max(ringLum - coreLum, (ringP80 - coreLum) * 0.85)
            if (ringLum < 78.0 || contrast < 44.0) continue
            val ringBlueRatio = ringBSum / max(1.0, ringRSum)
            if (ringLum < 118.0 && ringBlueRatio < 0.50) continue

            val rxPx = bw * 0.5
            val ryPx = bh * 0.5
            var maxIn = -1.0
            var minIn = 255.0
            var hlR = r0
            var hlC = c0
            for (rr in r0..r1) {
                for (cc in c0..c1) {
                    val dnIn = hypot((rr - cy) / max(1.0, ryPx), (cc - cx) / max(1.0, rxPx))
                    if (dnIn <= 0.68) {
                        val lv = lum[rr * dw + cc].toDouble()
                        if (lv > maxIn) { maxIn = lv; hlR = rr; hlC = cc }
                        if (lv < minIn) minIn = lv
                    }
                }
            }
            if (maxIn < 0.0) {
                for (rr in r0..r1) {
                    for (cc in c0..c1) {
                        val lv = lum[rr * dw + cc].toDouble()
                        if (lv > maxIn) { maxIn = lv; hlR = rr; hlC = cc }
                        if (lv < minIn) minIn = lv
                    }
                }
            }
            val hasInnerGlint = (maxIn - minIn) >= 34.0 && maxIn >= max(52.0, minIn * 2.5)
            val hlDy = (hlR - cy) / max(1.0, ryPx)
            val hlDx = (hlC - cx) / max(1.0, rxPx)

            val maxLidN = (ry1 - ry0 + 1) * (rx1 - rx0 + 1)
            val bRList = FloatArray(maxLidN)
            val bGList = FloatArray(maxLidN)
            val bBList = FloatArray(maxLidN)
            var lidTot = 0
            var warmBCnt = 0
            for (rr in ry0..ry1) {
                for (cc in rx0..rx1) {
                    val dnS = hypot((rr - cy) / max(1.0, ryPx), (cc - cx) / max(1.0, rxPx))
                    if (dnS !in 0.88..1.65) continue
                    val idx = rr * dw + cc
                    if (!fg[idx]) continue
                    lidTot++
                    val col = detPx[idx]
                    val cr = argbRed(col)
                    val cg = argbGreen(col)
                    val cb = argbBlue(col)
                    if (lum[idx] < 165f && (cr - cb) >= 10) {
                        bRList[warmBCnt] = cr.toFloat()
                        bGList[warmBCnt] = cg.toFloat()
                        bBList[warmBCnt] = cb.toFloat()
                        warmBCnt++
                    }
                }
            }
            val brownFrac = if (lidTot > 0) warmBCnt.toDouble() / lidTot else 0.0
            val warmLidRgb = if (warmBCnt > 0) intArrayOf(
                percentileFloat(bRList.copyOf(warmBCnt), 0.5f).roundToInt(),
                percentileFloat(bGList.copyOf(warmBCnt), 0.5f).roundToInt(),
                percentileFloat(bBList.copyOf(warmBCnt), 0.5f).roundToInt()
            ) else null

            val rPx = sqrt(area / PI)
            val score = contrast * sqrt(sqrt(area.toDouble())) * (1.0 - coreChroma / 70.0) * (if (hasInnerGlint) 1.28 else 1.0)
            cands.add(
                RawEyeCand(
                    cy = cy / scaleD,
                    cx = cx / scaleD,
                    rxPx = rxPx / scaleD,
                    ryPx = ryPx / scaleD,
                    rPx = rPx / scaleD,
                    fill = fill,
                    coreLum = coreLum,
                    ringLum = ringLum,
                    contrast = contrast,
                    chroma = coreChroma,
                    hlDy = hlDy,
                    hlDx = hlDx,
                    score = score,
                    kind = "bright_ring",
                    hasInnerGlint = hasInnerGlint,
                    brownFrac = brownFrac,
                    warmLidRgb = warmLidRgb
                )
            )
        }

        val wDouble = w.toDouble()
        val hDouble = h.toDouble()
        if (cands.isNotEmpty()) {
            var bestPair: Pair<RawEyeCand, RawEyeCand>? = null
            var bestPairScore = -1.0
            for (i in cands.indices) {
                for (j in i + 1 until cands.size) {
                    val a = cands[i]
                    val b = cands[j]
                    val dx = abs(a.cx - b.cx)
                    val dy = abs(a.cy - b.cy)
                    val dist = hypot(dx, dy)
                    val avgR = 0.5 * (a.rPx + b.rPx)
                    if (dx < max(avgR * 1.4, wDouble * 0.04)) continue
                    if (dy > hDouble * 0.25 || (dx >= wDouble * 0.20 && dy > dx * 0.65) || dy > dx * 1.65) continue
                    if (dist < avgR * 2.2 || dist > min(wDouble * 0.72, avgR * 26.0)) continue
                    val rRatio = min(a.rPx, b.rPx) / max(a.rPx, b.rPx)
                    if (rRatio < 0.45) continue
                    if (abs(a.ringLum - b.ringLum) > 85.0) continue
                    val alignBonus = 1.0 - 0.35 * (dy / max(1.0, dx))
                    val sizeBonus = 0.5 + 0.5 * rRatio
                    val pScore = (a.score + b.score) * alignBonus * sizeBonus
                    if (pScore > bestPairScore) {
                        bestPairScore = pScore
                        bestPair = a to b
                    }
                }
            }
            if (bestPair != null) return listOf(bestPair.first, bestPair.second)
        }

        val dmEyes = detectDarkMaskEyePair(lum, chroma, dw, dh, scaleD, fg)
        if (dmEyes.isNotEmpty()) return dmEyes

        if (cands.isNotEmpty()) {
            val top = cands.maxByOrNull { it.score } ?: return emptyList()
            return if (top.cy / hDouble >= 0.24 && top.ringLum >= 150.0 && top.contrast >= 90.0 && top.fill >= 0.58 && top.chroma <= 18.0) {
                listOf(top)
            } else {
                emptyList()
            }
        }
        return emptyList()
    }

    fun unifyFrontalEyePair(eyes: MutableList<GridEye>): Boolean {
        if (eyes.size != 2) return false
        val a = eyes[0]
        val b = eyes[1]
        val dx = abs(a.gx - b.gx)
        val dy = abs(a.gy - b.gy)
        if (dx > 1.0 && dy / dx < 0.22) {
            val meanRx = 0.5 * (a.rx + b.rx)
            val meanRy = 0.5 * (a.ry + b.ry)
            val meanR = 0.5 * (a.rGrid + b.rGrid)
            a.rx = meanRx
            b.rx = meanRx
            a.ry = meanRy
            b.ry = meanRy
            a.rGrid = meanR
            b.rGrid = meanR
            if (dy < 1.35) {
                val meanGy = 0.5 * (a.gy + b.gy)
                a.gy = meanGy
                b.gy = meanGy
                if (a.kind == "dark_mask" && b.kind == "dark_mask") {
                    val meanPgy = 0.5 * (a.pGy + b.pGy)
                    a.pGy = meanPgy
                    b.pGy = meanPgy
                }
            }
            return true
        }
        return false
    }
}
