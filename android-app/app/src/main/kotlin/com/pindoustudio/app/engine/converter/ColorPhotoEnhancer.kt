package com.pindoustudio.app.engine.converter

import com.pindoustudio.app.data.PaletteRepository
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** Studio white-balance, eye-socket-protected enhancement, OKLab bilateral smoothing, and unsharp filtering. */
internal object ColorPhotoEnhancer {

    fun computeLocalMeanMask(lum: FloatArray, valid: BooleanArray?, w: Int, h: Int, rad: Int): FloatArray {
        val stride = w + 1
        val prefSum = DoubleArray((h + 1) * stride)
        val prefCnt = IntArray((h + 1) * stride)
        for (r in 0 until h) {
            var rowSum = 0.0
            var rowCnt = 0
            for (c in 0 until w) {
                val i = r * w + c
                if (valid == null || valid[i]) {
                    rowSum += lum[i]
                    rowCnt++
                }
                val pIdx = (r + 1) * stride + (c + 1)
                prefSum[pIdx] = prefSum[r * stride + (c + 1)] + rowSum
                prefCnt[pIdx] = prefCnt[r * stride + (c + 1)] + rowCnt
            }
        }
        val out = FloatArray(w * h)
        for (r in 0 until h) {
            val y0 = max(0, r - rad)
            val y1 = min(h, r + rad + 1)
            for (c in 0 until w) {
                val x0 = max(0, c - rad)
                val x1 = min(w, c + rad + 1)
                val cnt = prefCnt[y1 * stride + x1] - prefCnt[y0 * stride + x1] -
                    prefCnt[y1 * stride + x0] + prefCnt[y0 * stride + x0]
                out[r * w + c] = if (cnt > 0) {
                    val sum = prefSum[y1 * stride + x1] - prefSum[y0 * stride + x1] -
                        prefSum[y1 * stride + x0] + prefSum[y0 * stride + x0]
                    (sum / cnt).toFloat()
                } else {
                    lum[r * w + c]
                }
            }
        }
        return out
    }

    fun computeSlidingMinMask(lum: FloatArray, valid: BooleanArray?, w: Int, h: Int, rad: Int): FloatArray {
        val tmp = FloatArray(w * h)
        for (r in 0 until h) {
            val rowOff = r * w
            for (c in 0 until w) {
                var m = 255f
                for (cc in max(0, c - rad)..min(w - 1, c + rad)) {
                    val i = rowOff + cc
                    if ((valid == null || valid[i]) && lum[i] < m) m = lum[i]
                }
                tmp[rowOff + c] = m
            }
        }
        val out = FloatArray(w * h)
        for (r in 0 until h) {
            for (c in 0 until w) {
                var m = 255f
                for (rr in max(0, r - rad)..min(h - 1, r + rad)) {
                    val v = tmp[rr * w + c]
                    if (v < m) m = v
                }
                out[r * w + c] = m
            }
        }
        return out
    }

    fun autoWbAndExposure(px: IntArray, w: Int, h: Int, fgMask: BooleanArray?): RgbPlanes {
        val n = w * h
        val valid = BooleanArray(n) { i -> argbAlpha(px[i]) >= 128 && (fgMask == null || fgMask[i]) }
        val lums = FloatArray(n)
        val chromas = FloatArray(n)
        val validLums = FloatArray(n)
        var validCnt = 0
        for (i in 0 until n) {
            val col = px[i]
            val r = argbRed(col).toFloat()
            val g = argbGreen(col).toFloat()
            val b = argbBlue(col).toFloat()
            val l = 0.299f * r + 0.587f * g + 0.114f * b
            val ch = max(r, max(g, b)) - min(r, min(g, b))
            lums[i] = l
            chromas[i] = ch
            if (valid[i]) validLums[validCnt++] = l
        }
        val rF = FloatArray(n)
        val gF = FloatArray(n)
        val bF = FloatArray(n)
        if (validCnt == 0) {
            for (i in 0 until n) {
                rF[i] = argbRed(px[i]).toFloat()
                gF[i] = argbGreen(px[i]).toFloat()
                bF[i] = argbBlue(px[i]).toFloat()
            }
            return RgbPlanes(rF, gF, bF)
        }

        val lumP82 = percentileFloat(validLums.copyOf(validCnt), 0.82f)
        val hiR = FloatArray(validCnt)
        val hiG = FloatArray(validCnt)
        val hiB = FloatArray(validCnt)
        var hiCnt = 0
        for (i in 0 until n) {
            if (valid[i] && lums[i] >= lumP82 && chromas[i] <= 55f) {
                val col = px[i]
                hiR[hiCnt] = argbRed(col).toFloat()
                hiG[hiCnt] = argbGreen(col).toFloat()
                hiB[hiCnt] = argbBlue(col).toFloat()
                hiCnt++
            }
        }
        var gainR = 1f
        var gainG = 1f
        var gainB = 1f
        if (hiCnt >= 30) {
            val wr = percentileFloat(hiR.copyOf(hiCnt), 0.5f)
            val wg = percentileFloat(hiG.copyOf(hiCnt), 0.5f)
            val wb = percentileFloat(hiB.copyOf(hiCnt), 0.5f)
            val wMean = (wr + wg + wb) / 3f
            if (wMean > 120f) {
                gainR = 1f + ((wMean / max(wr, 1f)).coerceIn(0.88f, 1.16f) - 1f) * 0.50f
                gainG = 1f + ((wMean / max(wg, 1f)).coerceIn(0.88f, 1.16f) - 1f) * 0.50f
                gainB = 1f + ((wMean / max(wb, 1f)).coerceIn(0.88f, 1.16f) - 1f) * 0.50f
            }
        }

        val postLums = FloatArray(validCnt)
        var pk = 0
        for (i in 0 until n) {
            val col = px[i]
            rF[i] = (argbRed(col) * gainR).coerceIn(0f, 255f)
            gF[i] = (argbGreen(col) * gainG).coerceIn(0f, 255f)
            bF[i] = (argbBlue(col) * gainB).coerceIn(0f, 255f)
            if (valid[i]) postLums[pk++] = 0.299f * rF[i] + 0.587f * gF[i] + 0.114f * bF[i]
        }
        val medLum = percentileFloat(postLums, 0.50f)
        val p95Lum = percentileFloat(postLums, 0.95f)
        val maxStretch = when {
            medLum < 115f -> 1.14f
            medLum < 134f -> 1.07f
            else -> 1.02f
        }
        val rawStretch = if (p95Lum in 80f..234f) min(maxStretch, 238f / p95Lum) else 1f
        val gamma = if (medLum < 134f) max(0.80f, 1f - (134f - medLum) / 270f) else 1f

        for (i in 0 until n) {
            // Hue-preserving highlight rolloff prevents single-channel clipping from twisting peach/cream into yellow-white.
            val mx = max(rF[i], max(gF[i], bF[i]))
            val rolloff = ((255f - mx) / 68f).coerceIn(0f, 1f)
            val effStretch = 1f + (rawStretch - 1f) * rolloff
            var rv = (rF[i] * effStretch).coerceIn(0f, 255f)
            var gv = (gF[i] * effStretch).coerceIn(0f, 255f)
            var bv = (bF[i] * effStretch).coerceIn(0f, 255f)
            if (gamma < 0.999f) {
                val nr = rv / 255f
                val ng = gv / 255f
                val nb = bv / 255f
                val lNorm = 0.299f * nr + 0.587f * ng + 0.114f * nb
                val liftW = ((lNorm - 0.18f) / 0.24f).coerceIn(0f, 1f) * rolloff
                rv = ((nr * (1f - liftW) + max(nr, 1e-6f).pow(gamma) * liftW) * 255f).coerceIn(0f, 255f)
                gv = ((ng * (1f - liftW) + max(ng, 1e-6f).pow(gamma) * liftW) * 255f).coerceIn(0f, 255f)
                bv = ((nb * (1f - liftW) + max(nb, 1e-6f).pow(gamma) * liftW) * 255f).coerceIn(0f, 255f)
            }
            rF[i] = rv
            gF[i] = gv
            bF[i] = bv
        }
        return RgbPlanes(rF, gF, bF)
    }

    /**
     * Studio post-WB enhancement: protects detected `eyeSocket` regions from white-fur bleaching,
     * and applies local Retinex lift to dark-mask eyes so sclera and pupil stay cleanly separated.
     */
    fun finishStudioEnhance(
        wb: RgbPlanes,
        origPx: IntArray,
        w: Int,
        h: Int,
        fgMask: BooleanArray?,
        rawEyes: List<RawEyeCand>,
        suppressGreen: Boolean
    ): IntArray {
        val n = w * h
        val valid = BooleanArray(n) { i -> argbAlpha(origPx[i]) >= 128 && (fgMask == null || fgMask[i]) }
        val rF = wb.r.copyOf()
        val gF = wb.g.copyOf()
        val bF = wb.b.copyOf()
        val lum = FloatArray(n)
        val chroma = FloatArray(n)
        var validCnt = 0
        for (i in 0 until n) {
            val rv = rF[i]
            val gv = gF[i]
            val bv = bF[i]
            lum[i] = 0.299f * rv + 0.587f * gv + 0.114f * bv
            chroma[i] = max(rv, max(gv, bv)) - min(rv, min(gv, bv))
            if (valid[i]) validCnt++
        }
        if (validCnt == 0) return origPx.copyOf()

        val eyeSocket = BooleanArray(n)
        val isDarkMaskEyes = rawEyes.any { it.kind == "dark_mask" }
        val socketScale = if (isDarkMaskEyes) 1.15 else 1.95
        for (e in rawEyes) {
            val radY = max(4.0, e.ryPx * socketScale)
            val radX = max(4.0, e.rxPx * socketScale)
            val y0 = max(0, floor(e.cy - radY).toInt())
            val y1 = min(h - 1, ceil(e.cy + radY).toInt())
            val x0 = max(0, floor(e.cx - radX).toInt())
            val x1 = min(w - 1, ceil(e.cx + radX).toInt())
            for (r in y0..y1) {
                for (c in x0..x1) {
                    val d2 = ((r - e.cy) / radY).pow(2.0) + ((c - e.cx) / radX).pow(2.0)
                    if (d2 <= 1.0) eyeSocket[r * w + c] = true
                }
            }
        }

        if (isDarkMaskEyes) {
            val locMin = computeSlidingMinMask(lum, valid, w, h, max(2, min(w, h) / 26))
            for (i in 0 until n) {
                if (!valid[i] || !eyeSocket[i]) continue
                val l = lum[i]
                if (l in 22f..120f && (l - locMin[i]) >= 6f && chroma[i] <= 48f) {
                    val targetIrisL = (88f + (l - 22f) * 0.65f).coerceIn(88f, 150f)
                    // Lift luminance while capping chroma scale to 1.25x so subtle dark olive shadows never blow up into moss green.
                    val chromaScale = min(1.25f, targetIrisL / max(l, 1f))
                    rF[i] = (targetIrisL + (rF[i] - l) * chromaScale).coerceIn(0f, 255f)
                    gF[i] = (targetIrisL + (gF[i] - l) * chromaScale).coerceIn(0f, 255f)
                    bF[i] = (targetIrisL + (bF[i] - l) * chromaScale).coerceIn(0f, 255f)
                }
            }
        }

        var whiteFurCnt = 0
        var richOrangeCnt = 0
        var deepBlackCnt = 0
        val lumPost = FloatArray(n)
        for (i in 0 until n) {
            val rv = rF[i]
            val gv = gF[i]
            val bv = bF[i]
            val lf = 0.299f * rv + 0.587f * gv + 0.114f * bv
            val ch = max(rv, max(gv, bv)) - min(rv, min(gv, bv))
            lumPost[i] = lf
            if (!valid[i]) continue
            if (lf >= 198f && ch <= 40f) whiteFurCnt++
            if (rv - bv >= 36f && lf >= 105f && ch >= 38f) richOrangeCnt++
            if (lf <= 58f) deepBlackCnt++
        }

        val vf = validCnt.toFloat()
        val isTrulyWhitePet = suppressGreen &&
            (whiteFurCnt / vf >= 0.16f) &&
            (richOrangeCnt / vf <= 0.18f) &&
            (deepBlackCnt / vf <= 0.18f)

        val out = IntArray(n)
        for (i in 0 until n) {
            val a = argbAlpha(origPx[i])
            if (a < 128) {
                out[i] = origPx[i]
                continue
            }
            var rv = rF[i]
            var gv = gF[i]
            var bv = bF[i]
            if (suppressGreen && !eyeSocket[i]) {
                val lf = lumPost[i]
                val mx = max(rv, max(gv, bv))
                val mn = min(rv, min(gv, bv))
                val ch = mx - mn
                if (isTrulyWhitePet && lf >= 188f && ch <= 40f) {
                    if (gv >= rv && gv >= bv) gv = min(gv, min(rv, bv) + 3f)
                    val targetW = if (lf >= 216f) min(255f, lf + 14f) else min(248f, lf + 6f)
                    val blendW = if (lf >= 210f) 0.58f else 0.36f
                    rv = rv * (1f - blendW) + targetW * blendW
                    gv = gv * (1f - blendW) + targetW * blendW
                    bv = bv * (1f - blendW) + targetW * blendW
                } else if (isTrulyWhitePet) {
                    val satNow = ch / max(mx, 1f)
                    if (lf in 88f..212f && satNow <= 0.45f) {
                        // Continuous neutral-silver transition across shadows avoids cheek mustache cliffs
                        val liftL = min(232f, lf + (12f * ((lf - 88f) / 124f)).coerceIn(0f, 12f))
                        val tBlend = 0.42f
                        rv = rv * (1f - tBlend) + liftL * tBlend
                        gv = gv * (1f - tBlend) + liftL * tBlend
                        bv = bv * (1f - tBlend) + (liftL + 1f) * tBlend
                    }
                } else if (lf >= 210f && ch <= 16f && gv > max(rv, bv)) {
                    // For non-white pets, suppress green cast only on true neutral highlights without bleaching warm cream fur.
                    gv = min(gv, max(rv, bv))
                }
            }
            out[i] = packArgb(
                a,
                rv.roundToInt().coerceIn(0, 255),
                gv.roundToInt().coerceIn(0, 255),
                bv.roundToInt().coerceIn(0, 255)
            )
        }
        return out
    }

    fun rescaleRawEyes(rawEyes: List<RawEyeCand>, fromW: Int, fromH: Int, toW: Int, toH: Int): List<RawEyeCand> {
        val sx = toW.toDouble() / max(1, fromW)
        val sy = toH.toDouble() / max(1, fromH)
        val sr = min(sx, sy)
        return rawEyes.map { e ->
            e.copy(
                cy = e.cy * sy,
                cx = e.cx * sx,
                pCy = e.pCy * sy,
                pCx = e.pCx * sx,
                rxPx = e.rxPx * sx,
                ryPx = e.ryPx * sy,
                rPx = e.rPx * sr
            )
        }
    }

    /**
     * Edge-preserving 3x3 OKLab bilateral filter (adapted from `a31521424/pixel-to-beads`):
     * suppresses film/fur grain across flat cheeks & backgrounds without muddying eye sockets or crisp contours.
     */
    fun oklabBilateralFilterRgb(
        px: IntArray,
        w: Int,
        h: Int,
        rawEyes: List<RawEyeCand> = emptyList(),
        sigmaS: Float = 1.35f,
        sigmaR: Float = 0.044f,
        strength: Float = 0.56f
    ): IntArray {
        val n = w * h
        val eyeLock = BooleanArray(n)
        for (e in rawEyes) {
            val ry = max(3.5, e.ryPx * 1.45)
            val rx = max(3.5, e.rxPx * 1.45)
            val y0 = max(0, floor(e.cy - ry).toInt())
            val y1 = min(h - 1, ceil(e.cy + ry).toInt())
            val x0 = max(0, floor(e.cx - rx).toInt())
            val x1 = min(w - 1, ceil(e.cx + rx).toInt())
            for (r in y0..y1) {
                for (c in x0..x1) {
                    if (((r - e.cy) / ry).pow(2.0) + ((c - e.cx) / rx).pow(2.0) <= 1.0) {
                        eyeLock[r * w + c] = true
                    }
                }
            }
        }
        val invTwoS2 = 1f / (2f * sigmaS * sigmaS)
        val invTwoR2 = 1f / (2f * sigmaR * sigmaR)
        val baseStep = max(1, (min(w, h) / 145f).roundToInt())

        var curPx = px
        val okL = FloatArray(n)
        val okA = FloatArray(n)
        val okB = FloatArray(n)
        for (pass in 0 until 2) {
            val step = if (pass == 0) baseStep else max(1, baseStep - 1)
            for (i in 0 until n) {
                val col = curPx[i]
                val ok = OklabQuantizer.rgbToOklab(argbRed(col), argbGreen(col), argbBlue(col))
                okL[i] = ok[0].toFloat()
                okA[i] = ok[1].toFloat()
                okB[i] = ok[2].toFloat()
            }
            val next = IntArray(n)
            for (r in 0 until h) {
                for (c in 0 until w) {
                    val idx = r * w + c
                    val a = argbAlpha(curPx[idx])
                    if (a < 128 || eyeLock[idx]) {
                        next[idx] = curPx[idx]
                        continue
                    }
                    val l0 = okL[idx]; val a0 = okA[idx]; val b0 = okB[idx]
                    var wSum = 0f; var rSum = 0f; var gSum = 0f; var bSum = 0f
                    for (dr in -1..1) {
                        val nr = r + dr * step
                        if (nr !in 0 until h) continue
                        for (dc in -1..1) {
                            val nc = c + dc * step
                            if (nc !in 0 until w) continue
                            val ni = nr * w + nc
                            if (argbAlpha(curPx[ni]) < 128) continue
                            val dS2 = (dr * dr + dc * dc).toFloat()
                            val dl = okL[ni] - l0
                            val da = okA[ni] - a0
                            val db = okB[ni] - b0
                            val dR2 = dl * dl + da * da + db * db
                            val wgt = kotlin.math.exp(-(dS2 * invTwoS2 + dR2 * invTwoR2).toDouble()).toFloat()
                            val ncol = curPx[ni]
                            wSum += wgt
                            rSum += argbRed(ncol) * wgt
                            gSum += argbGreen(ncol) * wgt
                            bSum += argbBlue(ncol) * wgt
                        }
                    }
                    if (wSum <= 1e-6f) {
                        next[idx] = curPx[idx]
                    } else {
                        val cur = curPx[idx]
                        val fr = (argbRed(cur) * (1f - strength) + (rSum / wSum) * strength).roundToInt().coerceIn(0, 255)
                        val fg = (argbGreen(cur) * (1f - strength) + (gSum / wSum) * strength).roundToInt().coerceIn(0, 255)
                        val fb = (argbBlue(cur) * (1f - strength) + (bSum / wSum) * strength).roundToInt().coerceIn(0, 255)
                        next[idx] = packArgb(a, fr, fg, fb)
                    }
                }
            }
            curPx = next
        }
        return curPx
    }

    fun unsharpMaskRgb(
        px: IntArray,
        w: Int,
        h: Int,
        amount: Float = 0.52f,
        rawEyes: List<RawEyeCand> = emptyList()
    ): IntArray {
        val eyeBoostPx = BooleanArray(w * h)
        for (e in rawEyes) {
            val radY = max(4.0, e.ryPx * 1.9)
            val radX = max(4.0, e.rxPx * 1.9)
            val y0 = max(0, floor(e.cy - radY).toInt())
            val y1 = min(h - 1, ceil(e.cy + radY).toInt())
            val x0 = max(0, floor(e.cx - radX).toInt())
            val x1 = min(w - 1, ceil(e.cx + radX).toInt())
            for (r in y0..y1) {
                for (c in x0..x1) {
                    val d2 = ((r - e.cy) / radY).pow(2.0) + ((c - e.cx) / radX).pow(2.0)
                    if (d2 <= 1.0) eyeBoostPx[r * w + c] = true
                }
            }
        }
        val out = IntArray(w * h)
        for (r in 0 until h) {
            for (c in 0 until w) {
                val idx = r * w + c
                val a = argbAlpha(px[idx])
                if (a < 128) {
                    out[idx] = px[idx]
                    continue
                }
                var br = 0
                var bg = 0
                var bb = 0
                for (dr in -1..1) {
                    val rr = (r + dr).coerceIn(0, h - 1) * w
                    for (dc in -1..1) {
                        val cc = (c + dc).coerceIn(0, w - 1)
                        val p = px[rr + cc]
                        val k = if (dr == 0 && dc == 0) 4 else if (dr == 0 || dc == 0) 2 else 1
                        br += argbRed(p) * k
                        bg += argbGreen(p) * k
                        bb += argbBlue(p) * k
                    }
                }
                val blurR = br / 16f
                val blurG = bg / 16f
                val blurB = bb / 16f
                val cr = argbRed(px[idx])
                val cg = argbGreen(px[idx])
                val cb = argbBlue(px[idx])
                val inEye = eyeBoostPx[idx]
                // Edge-aware sharpening: keep eyes razor-sharp while sparing smooth facial fur gradients from pale blotches.
                val thresh = if (inEye) 2.2f else 6.8f
                val effAmt = if (inEye) amount else amount * 0.52f
                val nr = if (abs(cr - blurR) >= thresh) (cr + (cr - blurR) * effAmt).roundToInt().coerceIn(0, 255) else cr
                val ng = if (abs(cg - blurG) >= thresh) (cg + (cg - blurG) * effAmt).roundToInt().coerceIn(0, 255) else cg
                val nb = if (abs(cb - blurB) >= thresh) (cb + (cb - blurB) * effAmt).roundToInt().coerceIn(0, 255) else cb
                out[idx] = packArgb(a, nr, ng, nb)
            }
        }
        return out
    }

    fun cleanupIsolatedSpeckles(
        gridCodes: Array<String?>,
        mask: BooleanArray,
        eyeBoost: BooleanArray,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository
    ) {
        if (w < 6 || h < 6) return
        val snapshot = gridCodes.copyOf()
        for (r in 1 until h - 1) {
            for (c in 1 until w - 1) {
                val pos = r * w + c
                if (eyeBoost[pos]) continue
                val cur = snapshot[pos] ?: continue
                if (!mask[pos]) continue
                val entry = paletteRepo.findByMardCode(cur) ?: continue
                if (entry.luminance < 76.0 || entry.luminance > 235.0) continue

                // umbra-w/Beadify diagonal line guard: preserve isolated 1-cell beads connected along 8-diagonal strokes.
                var hasSameDiag = false
                for (dr in intArrayOf(-1, 1)) {
                    for (dc in intArrayOf(-1, 1)) {
                        if (snapshot[(r + dr) * w + (c + dc)] == cur) {
                            hasSameDiag = true
                            break
                        }
                    }
                    if (hasSameDiag) break
                }
                if (hasSameDiag) continue

                val nbrs = arrayOf(
                    snapshot[(r - 1) * w + c],
                    snapshot[(r + 1) * w + c],
                    snapshot[r * w + (c - 1)],
                    snapshot[r * w + (c + 1)]
                )
                if (nbrs.any { it == cur || it == null }) continue
                val counts = HashMap<String, Int>(4)
                var maxContrastL = 0.0
                for (n in nbrs) {
                    if (n != null) {
                        counts[n] = (counts[n] ?: 0) + 1
                        val nEntry = paletteRepo.findByMardCode(n)
                        if (nEntry != null) {
                            val dL = abs(entry.labL - nEntry.labL)
                            if (dL > maxContrastL) maxContrastL = dL
                        }
                    }
                }
                // LunarXuan/Pindo high-contrast guard (ΔL >= 42): never erase deliberate glints/markings.
                if (maxContrastL >= 42.0) continue

                val maxCnt = counts.values.maxOrNull() ?: 0
                if (maxCnt >= 3) {
                    val best = counts.filterValues { it == maxCnt }.keys.minByOrNull { cand ->
                        val ce = paletteRepo.findByMardCode(cand) ?: return@minByOrNull Double.MAX_VALUE
                        PaletteRepository.ciede2000(entry.labL, entry.labA, entry.labB, ce.labL, ce.labA, ce.labB)
                    } ?: continue
                    gridCodes[pos] = best
                }
            }
        }
    }
}
