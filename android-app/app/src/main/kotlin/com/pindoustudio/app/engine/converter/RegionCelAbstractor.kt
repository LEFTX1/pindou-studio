package com.pindoustudio.app.engine.converter

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

internal class CelRegionResult(
    val regionIds: IntArray,
    val regionSizes: IntArray,
    val flatL: FloatArray,
    val flatA: FloatArray,
    val flatB: FloatArray,
    val flatRgb: IntArray
)

/**
 * Pure-offline region-level pixel-art abstraction helpers:
 * 1. Low-res edge-aware unsharp + cel vibrancy & crisp white-muzzle highlight polish;
 * 2. Multi-pass OKLab edge-stopping bilateral smoothing;
 * 3. Linear-time O(N) bucket-sorted Felzenszwalb-Huttenlocher region merging in OKLab.
 */
internal object RegionCelAbstractor {

    fun rgbArrayToOklabPlanes(px: IntArray): Array<FloatArray> {
        val n = px.size
        val okL = FloatArray(n)
        val okA = FloatArray(n)
        val okB = FloatArray(n)
        for (i in 0 until n) {
            val col = px[i]
            val ok = OklabQuantizer.rgbToOklab(argbRed(col), argbGreen(col), argbBlue(col))
            okL[i] = ok[0].toFloat()
            okA[i] = ok[1].toFloat()
            okB[i] = ok[2].toFloat()
        }
        return arrayOf(okL, okA, okB)
    }

    private fun boxMeanPlane(src: FloatArray, w: Int, h: Int, radius: Int): FloatArray {
        val n = w * h
        val tmp = FloatArray(n)
        val out = FloatArray(n)
        val pRow = DoubleArray(w + 1)
        for (r in 0 until h) {
            val rowOff = r * w
            pRow[0] = 0.0
            for (c in 0 until w) pRow[c + 1] = pRow[c] + src[rowOff + c]
            for (c in 0 until w) {
                val x0 = max(0, c - radius)
                val x1 = min(w, c + radius + 1)
                tmp[rowOff + c] = ((pRow[x1] - pRow[x0]) / (x1 - x0)).toFloat()
            }
        }
        val pCol = DoubleArray(h + 1)
        for (c in 0 until w) {
            pCol[0] = 0.0
            for (r in 0 until h) pCol[r + 1] = pCol[r] + tmp[r * w + c]
            for (r in 0 until h) {
                val y0 = max(0, r - radius)
                val y1 = min(h, r + radius + 1)
                out[r * w + c] = ((pCol[y1] - pCol[y0]) / (y1 - y0)).toFloat()
            }
        }
        return out
    }

    fun computeLocalOklabContrast(
        okL: FloatArray,
        okA: FloatArray,
        okB: FloatArray,
        w: Int,
        h: Int,
        radius: Int = 2
    ): FloatArray {
        val mL = boxMeanPlane(okL, w, h, radius)
        val mA = boxMeanPlane(okA, w, h, radius)
        val mB = boxMeanPlane(okB, w, h, radius)
        val n = w * h
        return FloatArray(n) { i ->
            val dl = okL[i] - mL[i]
            val da = okA[i] - mA[i]
            val db = okB[i] - mB[i]
            sqrt(1.25f * dl * dl + 2.40f * (da * da + db * db))
        }
    }

    private fun buildRawEyeMask(w: Int, h: Int, rawEyes: List<RawEyeCand>): BooleanArray {
        val lock = BooleanArray(w * h)
        for (e in rawEyes) {
            val radY = max(3.5, e.ryPx * 1.45)
            val radX = max(3.5, e.rxPx * 1.45)
            val y0 = max(0, floor(e.cy - radY).toInt())
            val y1 = min(h - 1, ceil(e.cy + radY).toInt())
            val x0 = max(0, floor(e.cx - radX).toInt())
            val x1 = min(w - 1, ceil(e.cx + radX).toInt())
            for (r in y0..y1) {
                for (c in x0..x1) {
                    if (((r - e.cy) / radY).pow(2.0) + ((c - e.cx) / radX).pow(2.0) <= 1.0) {
                        lock[r * w + c] = true
                    }
                }
            }
        }
        return lock
    }

    fun buildEyeAndFeatureProtectMask(
        px: IntArray,
        w: Int,
        h: Int,
        rawEyes: List<RawEyeCand>
    ): BooleanArray {
        val n = w * h
        val prot = buildRawEyeMask(w, h, rawEyes)
        val lum = FloatArray(n)
        val ch = IntArray(n)
        for (i in 0 until n) {
            val col = px[i]
            val r = argbRed(col)
            val g = argbGreen(col)
            val b = argbBlue(col)
            lum[i] = 0.299f * r + 0.587f * g + 0.114f * b
            ch[i] = max(r, max(g, b)) - min(r, min(g, b))
        }
        val okPlanes = rgbArrayToOklabPlanes(px)
        val localC = computeLocalOklabContrast(okPlanes[0], okPlanes[1], okPlanes[2], w, h, radius = 2)
        for (r in 0 until h) {
            val rowOff = r * w
            for (c in 0 until w) {
                val i = rowOff + c
                if (prot[i]) continue
                val l = lum[i]
                val dlY = max(
                    if (r > 0) abs(l - lum[i - w]) else 0f,
                    if (r + 1 < h) abs(l - lum[i + w]) else 0f
                )
                val dlX = max(
                    if (c > 0) abs(l - lum[i - 1]) else 0f,
                    if (c + 1 < w) abs(l - lum[i + 1]) else 0f
                )
                val edge = dlY + dlX
                val okL = okPlanes[0][i]
                val okA = okPlanes[1][i]
                val okC = hypot(okA, okPlanes[2][i])
                if (
                    localC[i] >= 0.110f ||
                    (l <= 68f && edge >= 24f) ||
                    (l >= 220f && ch[i] <= 34 && edge >= 34f) ||
                    (okA >= 0.052f && okL >= 0.52f) ||
                    (okC >= 0.085f && localC[i] >= 0.065f)
                ) {
                    prot[i] = true
                }
            }
        }
        return prot
    }

    fun applyCelToneAndVibrancy(
        enhPx: IntArray,
        w: Int,
        h: Int,
        valid: BooleanArray?,
        rawEyes: List<RawEyeCand>,
        suppressGreen: Boolean,
        wasUpscaled: Boolean
    ): IntArray {
        val n = w * h
        val working = if (wasUpscaled) {
            ColorPhotoEnhancer.unsharpMaskRgb(enhPx, w, h, amount = 0.45f, rawEyes = rawEyes)
        } else {
            enhPx.copyOf()
        }
        val eyeLock = buildRawEyeMask(w, h, rawEyes)
        val okPre = rgbArrayToOklabPlanes(working)
        val localC7 = computeLocalOklabContrast(okPre[0], okPre[1], okPre[2], w, h, radius = 3)

        var validCnt = 0
        var whiteCnt = 0
        var orangeCnt = 0
        var blackCnt = 0
        val lums = FloatArray(n)
        val chromas = IntArray(n)
        for (i in 0 until n) {
            val col = working[i]
            val r = argbRed(col)
            val g = argbGreen(col)
            val b = argbBlue(col)
            val l = 0.299f * r + 0.587f * g + 0.114f * b
            val ch = max(r, max(g, b)) - min(r, min(g, b))
            lums[i] = l
            chromas[i] = ch
            if (valid == null || valid[i]) {
                validCnt++
                if (l >= 198f && ch <= 40) whiteCnt++
                if (r - b >= 36 && l >= 105f && ch >= 38) orangeCnt++
                if (l <= 58f) blackCnt++
            }
        }
        val vf = max(1, validCnt).toFloat()
        val isWhitePet = suppressGreen &&
            (whiteCnt / vf >= 0.055f) &&
            (orangeCnt / vf <= 0.18f) &&
            (blackCnt / vf <= 0.18f)

        val out = IntArray(n)
        for (i in 0 until n) {
            val a = argbAlpha(working[i])
            if (a < 128 || (valid != null && !valid[i])) {
                out[i] = working[i]
                continue
            }
            var r = argbRed(working[i]).toFloat()
            var g = argbGreen(working[i]).toFloat()
            var b = argbBlue(working[i]).toFloat()
            if (!eyeLock[i]) {
                val l = lums[i]
                val ch = chromas[i]
                val mx = max(r, max(g, b))
                if (isWhitePet && l >= 172f && ch <= 38) {
                    val tgt = if (l >= 198f) min(255f, l + 22f) else min(252f, l + 14f)
                    val bw = if (l >= 196f) 0.68f else 0.48f
                    r = r * (1f - bw) + tgt * bw
                    g = g * (1f - bw) + tgt * bw
                    b = b * (1f - bw) + tgt * bw
                } else if (isWhitePet && l in 105f..200f && ch / max(mx, 1f) <= 0.34f) {
                    val lift = min(236f, l + (22f * ((l - 105f) / 95f)).coerceIn(4f, 22f))
                    r = r * 0.30f + lift * 0.70f
                    g = g * 0.30f + lift * 0.70f
                    b = b * 0.30f + (lift + 1f) * 0.70f
                } else if (!isWhitePet && l >= 204f && ch <= 28) {
                    val tgt = min(255f, l + 22f)
                    r = r * 0.32f + tgt * 0.68f
                    g = g * 0.32f + tgt * 0.68f
                    b = b * 0.32f + tgt * 0.68f
                }
            }
            val rc = r.roundToInt().coerceIn(0, 255)
            val gc = g.roundToInt().coerceIn(0, 255)
            val bc = b.roundToInt().coerceIn(0, 255)
            if (eyeLock[i]) {
                out[i] = packArgb(a, rc, gc, bc)
            } else {
                val ok = OklabQuantizer.rgbToOklab(rc, gc, bc)
                val okC = hypot(ok[1], ok[2])
                val boost = if (okC >= 0.032) 1.0 + ((okC - 0.032) * 2.8).coerceIn(0.0, 0.25) else 1.0
                val darkIris = ok[0] in 0.22..0.46 && localC7[i] >= 0.075f
                val okL = when {
                    darkIris -> min(0.54, ok[0] + 0.08)
                    ok[0] < 0.20 -> ok[0] * 0.88
                    else -> ok[0]
                }
                val vib = OklabQuantizer.oklabToRgb(okL, ok[1] * boost, ok[2] * boost)
                out[i] = (a shl 24) or (vib and 0x00FFFFFF)
            }
        }
        return out
    }

    fun multiPassOklabBilateral(
        px: IntArray,
        w: Int,
        h: Int,
        valid: BooleanArray?,
        protectMask: BooleanArray,
        passes: Int = 3,
        radius: Int = 2,
        sigmaR: Float = 0.044f
    ): Array<FloatArray> {
        val n = w * h
        var curL = FloatArray(n)
        var curA = FloatArray(n)
        var curB = FloatArray(n)
        val isOk = BooleanArray(n) { i -> argbAlpha(px[i]) >= 128 && (valid == null || valid[i]) }
        for (i in 0 until n) {
            val ok = OklabQuantizer.rgbToOklab(argbRed(px[i]), argbGreen(px[i]), argbBlue(px[i]))
            curL[i] = ok[0].toFloat()
            curA[i] = ok[1].toFloat()
            curB[i] = ok[2].toFloat()
        }

        val inv2Sr2 = -0.5f / (sigmaR * sigmaR)
        val inv2Ss2 = -0.5f / (max(1f, radius * 0.9f).pow(2))
        val kSize = (2 * radius + 1) * (2 * radius + 1)
        val offDy = IntArray(kSize)
        val offDx = IntArray(kSize)
        val offSw = FloatArray(kSize)
        var oi = 0
        for (dy in -radius..radius) {
            for (dx in -radius..radius) {
                offDy[oi] = dy
                offDx[oi] = dx
                offSw[oi] = exp(((dy * dy + dx * dx) * inv2Ss2).toDouble()).toFloat()
                oi++
            }
        }

        repeat(passes) {
            val nextL = FloatArray(n)
            val nextA = FloatArray(n)
            val nextB = FloatArray(n)
            for (r in 0 until h) {
                val rOff = r * w
                for (c in 0 until w) {
                    val i = rOff + c
                    if (!isOk[i] || protectMask[i]) {
                        nextL[i] = curL[i]
                        nextA[i] = curA[i]
                        nextB[i] = curB[i]
                        continue
                    }
                    val l0 = curL[i]
                    val a0 = curA[i]
                    val b0 = curB[i]
                    var wSum = 0f
                    var lSum = 0f
                    var aSum = 0f
                    var bSum = 0f
                    for (k in 0 until kSize) {
                        val nr = (r + offDy[k]).coerceIn(0, h - 1)
                        val nc = (c + offDx[k]).coerceIn(0, w - 1)
                        val ni = nr * w + nc
                        if (!isOk[ni]) continue
                        val dl = curL[ni] - l0
                        val da = curA[ni] - a0
                        val db = curB[ni] - b0
                        val d2 = dl * dl * 1.15f + da * da + db * db
                        val wt = offSw[k] * exp((d2 * inv2Sr2).toDouble()).toFloat()
                        wSum += wt
                        lSum += wt * curL[ni]
                        aSum += wt * curA[ni]
                        bSum += wt * curB[ni]
                    }
                    if (wSum > 1e-6f) {
                        nextL[i] = lSum / wSum
                        nextA[i] = aSum / wSum
                        nextB[i] = bSum / wSum
                    } else {
                        nextL[i] = l0
                        nextA[i] = a0
                        nextB[i] = b0
                    }
                }
            }
            curL = nextL
            curA = nextA
            curB = nextB
        }
        return arrayOf(curL, curA, curB)
    }

    fun mergeCelRegions(
        srcPx: IntArray,
        smPlanes: Array<FloatArray>,
        w: Int,
        h: Int,
        valid: BooleanArray?,
        protectMask: BooleanArray,
        kScale: Float = 0.085f,
        minRegionPx: Int = max(3, (w * h) / 6400)
    ): CelRegionResult {
        val n = w * h
        val lArr = smPlanes[0]
        val aArr = smPlanes[1]
        val bArr = smPlanes[2]
        val isOk = BooleanArray(n) { i -> argbAlpha(srcPx[i]) >= 128 && (valid == null || valid[i]) }

        val maxW = 0.14f
        val bins = 256
        val maxEdges = 2 * n
        val edgeU = IntArray(maxEdges)
        val edgeV = IntArray(maxEdges)
        val edgeW = FloatArray(maxEdges)
        val edgeBin = IntArray(maxEdges)
        val binCounts = IntArray(bins)
        var edgeCount = 0

        fun addEdge(u: Int, v: Int) {
            if (!isOk[u] || !isOk[v] || protectMask[u] || protectMask[v]) return
            val dl = lArr[u] - lArr[v]
            val da = aArr[u] - aArr[v]
            val db = bArr[u] - bArr[v]
            val wt = sqrt(1.25f * dl * dl + 2.40f * (da * da + db * db))
            if (wt <= maxW) {
                val bin = ((wt / maxW) * (bins - 1)).toInt().coerceIn(0, bins - 1)
                edgeU[edgeCount] = u
                edgeV[edgeCount] = v
                edgeW[edgeCount] = wt
                edgeBin[edgeCount] = bin
                binCounts[bin]++
                edgeCount++
            }
        }

        for (r in 0 until h) {
            val rOff = r * w
            for (c in 0 until w) {
                val i = rOff + c
                if (c + 1 < w) addEdge(i, i + 1)
                if (r + 1 < h) addEdge(i, i + w)
            }
        }

        val binStart = IntArray(bins + 1)
        for (b in 0 until bins) binStart[b + 1] = binStart[b] + binCounts[b]
        val binCursor = binStart.copyOf()
        val sortedEdges = IntArray(edgeCount)
        for (e in 0 until edgeCount) {
            val pos = binCursor[edgeBin[e]]++
            sortedEdges[pos] = e
        }

        val parent = IntArray(n) { it }
        val size = IntArray(n) { 1 }
        val internal = FloatArray(n)

        fun find(xInit: Int): Int {
            var x = xInit
            while (parent[x] != x) {
                parent[x] = parent[parent[x]]
                x = parent[x]
            }
            return x
        }

        for (ei in sortedEdges) {
            var ru = find(edgeU[ei])
            var rv = find(edgeV[ei])
            if (ru == rv) continue
            val wt = edgeW[ei]
            val thU = internal[ru] + kScale / size[ru]
            val thV = internal[rv] + kScale / size[rv]
            if (wt <= min(thU, thV)) {
                if (size[ru] < size[rv]) {
                    val tmp = ru; ru = rv; rv = tmp
                }
                parent[rv] = ru
                size[ru] += size[rv]
                internal[ru] = max(internal[ru], max(internal[rv], wt))
            }
        }

        if (minRegionPx > 1) {
            for (ei in sortedEdges) {
                if (edgeW[ei] > 0.060f) break
                var ru = find(edgeU[ei])
                var rv = find(edgeV[ei])
                if (ru != rv && (size[ru] < minRegionPx || size[rv] < minRegionPx)) {
                    if (size[ru] < size[rv]) {
                        val tmp = ru; ru = rv; rv = tmp
                    }
                    parent[rv] = ru
                    size[ru] += size[rv]
                }
            }
        }

        val roots = IntArray(n) { find(it) }
        val sumL = FloatArray(n)
        val sumA = FloatArray(n)
        val sumB = FloatArray(n)
        val cnt = IntArray(n)
        for (i in 0 until n) {
            val rt = roots[i]
            sumL[rt] += lArr[i]
            sumA[rt] += aArr[i]
            sumB[rt] += bArr[i]
            cnt[rt]++
        }

        val flatL = FloatArray(n)
        val flatA = FloatArray(n)
        val flatB = FloatArray(n)
        val flatRgb = IntArray(n)
        val regSizes = IntArray(n)
        for (i in 0 until n) {
            val rt = roots[i]
            regSizes[i] = cnt[rt]
            if (isOk[i] && !protectMask[i]) {
                val cInv = 1f / max(1, cnt[rt])
                val ml = sumL[rt] * cInv
                val ma = sumA[rt] * cInv
                val mb = sumB[rt] * cInv
                flatL[i] = ml
                flatA[i] = ma
                flatB[i] = mb
                val rgb = OklabQuantizer.oklabToRgb(ml.toDouble(), ma.toDouble(), mb.toDouble())
                flatRgb[i] = (argbAlpha(srcPx[i]) shl 24) or (rgb and 0x00FFFFFF)
            } else {
                flatL[i] = lArr[i]
                flatA[i] = aArr[i]
                flatB[i] = bArr[i]
                flatRgb[i] = srcPx[i]
            }
        }
        return CelRegionResult(roots, regSizes, flatL, flatA, flatB, flatRgb)
    }
}
