package com.pindoustudio.app.engine.recognizer

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.engine.DetectedSourceType
import com.pindoustudio.app.engine.RecognitionResult
import com.pindoustudio.app.engine.converter.ForegroundSegmenter
import com.pindoustudio.app.engine.converter.argbBlue
import com.pindoustudio.app.engine.converter.argbGreen
import com.pindoustudio.app.engine.converter.argbRed
import com.pindoustudio.app.model.BeadPattern
import com.pindoustudio.app.model.PhotoSlot
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Reconstructs physical completed/ironed bead craft photos by separating tabletop backdrop and sampling bead rings. */
internal object CraftPhotoRecognizer {

    fun recognizeCraftPhoto(
        rgb: IntArray,
        alpha: IntArray,
        hasAlpha: Boolean,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository,
        title: String,
        overrideW: Int?,
        overrideH: Int?,
        craftMaxColors: Int
    ): RecognitionResult {
        val fg = BooleanArray(w * h)
        if (hasAlpha) {
            for (i in fg.indices) fg[i] = alpha[i] >= 128
        } else {
            val borderR = ArrayList<Int>(w * 2 + h * 2)
            val borderG = ArrayList<Int>(w * 2 + h * 2)
            val borderB = ArrayList<Int>(w * 2 + h * 2)
            for (x in 0 until w) {
                val pTop = rgb[x]
                val pBot = rgb[(h - 1) * w + x]
                borderR.add(argbRed(pTop)); borderG.add(argbGreen(pTop)); borderB.add(argbBlue(pTop))
                borderR.add(argbRed(pBot)); borderG.add(argbGreen(pBot)); borderB.add(argbBlue(pBot))
            }
            for (y in 0 until h) {
                val pL = rgb[y * w]
                val pR = rgb[y * w + w - 1]
                borderR.add(argbRed(pL)); borderG.add(argbGreen(pL)); borderB.add(argbBlue(pL))
                borderR.add(argbRed(pR)); borderG.add(argbGreen(pR)); borderB.add(argbBlue(pR))
            }
            val bgR = RecognizerUtils.medianInt(borderR)
            val bgG = RecognizerUtils.medianInt(borderG)
            val bgB = RecognizerUtils.medianInt(borderB)
            val bDist = FloatArray(borderR.size) { i ->
                val dr = borderR[i] - bgR
                val dg = borderG[i] - bgG
                val db = borderB[i] - bgB
                sqrt((dr * dr + dg * dg + db * db).toDouble()).toFloat()
            }
            val bgSpread = RecognizerUtils.percentileSorted(bDist, 0.85f)
            val thresh = (bgSpread * 1.9f + 14f).coerceIn(24f, 58f)

            val scale = min(1f, 320f / max(w, h))
            val sw = max(32, (w * scale).roundToInt())
            val sh = max(32, (h * scale).roundToInt())
            val sdiff = FloatArray(sw * sh)
            for (sy in 0 until sh) {
                val ySrc = ((sy + 0.5f) * h / sh).toInt().coerceIn(0, h - 1)
                for (sx in 0 until sw) {
                    val xSrc = ((sx + 0.5f) * w / sw).toInt().coerceIn(0, w - 1)
                    val p = rgb[ySrc * w + xSrc]
                    val dr = argbRed(p) - bgR
                    val dg = argbGreen(p) - bgG
                    val db = argbBlue(p) - bgB
                    sdiff[sy * sw + sx] = sqrt((dr * dr + dg * dg + db * db).toDouble()).toFloat()
                }
            }
            val bgMaskSmall = BooleanArray(sw * sh)
            val q = ArrayDeque<Int>()
            for (x in 0 until sw) {
                for (y in intArrayOf(0, sh - 1)) {
                    val idx = y * sw + x
                    if (sdiff[idx] <= thresh && !bgMaskSmall[idx]) { bgMaskSmall[idx] = true; q.addLast(idx) }
                }
            }
            for (y in 0 until sh) {
                for (x in intArrayOf(0, sw - 1)) {
                    val idx = y * sw + x
                    if (sdiff[idx] <= thresh && !bgMaskSmall[idx]) { bgMaskSmall[idx] = true; q.addLast(idx) }
                }
            }
            while (q.isNotEmpty()) {
                val cur = q.removeFirst()
                val cy = cur / sw
                val cx = cur % sw
                val curD = sdiff[cur]
                val nbrs = intArrayOf(
                    if (cy > 0) cur - sw else -1,
                    if (cy + 1 < sh) cur + sw else -1,
                    if (cx > 0) cur - 1 else -1,
                    if (cx + 1 < sw) cur + 1 else -1
                )
                for (nIdx in nbrs) {
                    if (nIdx >= 0 && !bgMaskSmall[nIdx]) {
                        val nd = sdiff[nIdx]
                        if (nd <= thresh || (abs(nd - curD) < 10f && nd <= thresh * 1.35f)) {
                            bgMaskSmall[nIdx] = true
                            q.addLast(nIdx)
                        }
                    }
                }
            }
            for (y in 0 until h) {
                val sy = (y * sh / h).coerceIn(0, sh - 1)
                for (x in 0 until w) {
                    val sx = (x * sw / w).coerceIn(0, sw - 1)
                    fg[y * w + x] = !bgMaskSmall[sy * sw + sx]
                }
            }
        }

        ForegroundSegmenter.cleanupIsolatedForeground(fg, w, h, minSize = max(60, (w * h) / 140))

        var x0 = w
        var x1 = 0
        var y0 = h
        var y1 = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (fg[y * w + x]) {
                    if (x < x0) x0 = x
                    if (x + 1 > x1) x1 = x + 1
                    if (y < y0) y0 = y
                    if (y + 1 > y1) y1 = y + 1
                }
            }
        }
        if (x1 <= x0 || y1 <= y0) {
            x0 = 0
            x1 = w
            y0 = 0
            y1 = h
            fg.fill(true)
        }
        val rw = x1 - x0
        val rh = y1 - y0

        var gw: Int
        var gh: Int
        var detectedType: DetectedSourceType
        var pitchPx = 0f

        if (overrideW != null && overrideH != null && overrideW in 10..96 && overrideH in 10..96) {
            gw = overrideW
            gh = overrideH
            detectedType = DetectedSourceType.CRAFT_PITCH_LOCKED
        } else {
            var lumSum = 0.0
            var lumCnt = 0
            val roiGray = FloatArray(rw * rh)
            for (ry in 0 until rh) {
                val sy = y0 + ry
                for (rx in 0 until rw) {
                    val sx = x0 + rx
                    val i = sy * w + sx
                    val p = rgb[i]
                    val l = 0.299f * argbRed(p) + 0.587f * argbGreen(p) + 0.114f * argbBlue(p)
                    roiGray[ry * rw + rx] = l
                    if (fg[i]) { lumSum += l; lumCnt++ }
                }
            }
            val fgMean = (lumSum / max(1, lumCnt)).toFloat()
            for (ry in 0 until rh) {
                for (rx in 0 until rw) {
                    if (!fg[(y0 + ry) * w + (x0 + rx)]) roiGray[ry * rw + rx] = fgMean
                }
            }
            val colSig = FloatArray(max(1, rw - 1))
            for (rx in 0 until rw - 1) {
                var sum = 0f
                for (ry in 0 until rh) sum += abs(roiGray[ry * rw + rx + 1] - roiGray[ry * rw + rx])
                colSig[rx] = sum / rh
            }
            val rowSig = FloatArray(max(1, rh - 1))
            for (ry in 0 until rh - 1) {
                var sum = 0f
                for (rx in 0 until rw) sum += abs(roiGray[(ry + 1) * rw + rx] - roiGray[ry * rw + rx])
                rowSig[ry] = sum / rw
            }
            val minP = max(8f, min(rw, rh) / 56f)
            val maxP = max(minP + 4f, min(rw, rh) / 10f)
            val estX = RecognizerUtils.detectFundamentalPitch(colSig, minP, maxP)
            val estY = RecognizerUtils.detectFundamentalPitch(rowSig, minP, maxP)
            if (estX != null && estY != null && estX.score >= 4.2f && estY.score >= 4.2f &&
                abs(estX.pitch - estY.pitch) / max(estX.pitch, estY.pitch) < 0.16f
            ) {
                pitchPx = 0.5f * (estX.pitch + estY.pitch)
                gw = (rw / pitchPx).roundToInt().coerceIn(12, 64)
                gh = (rh / pitchPx).roundToInt().coerceIn(12, 64)
                detectedType = DetectedSourceType.CRAFT_PITCH_LOCKED
            } else {
                val maxCells = 32
                if (rw >= rh) {
                    gw = maxCells
                    gh = (maxCells.toFloat() * rh / rw).roundToInt().coerceIn(10, maxCells)
                } else {
                    gh = maxCells
                    gw = (maxCells.toFloat() * rw / rh).roundToInt().coerceIn(10, maxCells)
                }
                detectedType = DetectedSourceType.CRAFT_SHAPE_ESTIMATED
            }
        }

        val cw = rw.toFloat() / gw
        val ch = rh.toFloat() / gh
        val subPal = paletteRepo.filteredPalette(suppressGreenCast = true)
        val mask = BooleanArray(gw * gh)
        val sampledR = IntArray(gw * gh)
        val sampledG = IntArray(gw * gh)
        val sampledB = IntArray(gw * gh)

        for (r in 0 until gh) {
            val cy0 = (r * ch).roundToInt().coerceIn(0, rh - 1)
            val cy1 = ((r + 1) * ch).roundToInt().coerceIn(cy0 + 1, rh)
            for (c in 0 until gw) {
                val cx0 = (c * cw).roundToInt().coerceIn(0, rw - 1)
                val cx1 = ((c + 1) * cw).roundToInt().coerceIn(cx0 + 1, rw)
                var fgCnt = 0
                var totCnt = 0
                for (ry in cy0 until cy1) {
                    val sy = y0 + ry
                    for (rx in cx0 until cx1) {
                        totCnt++
                        if (fg[sy * w + x0 + rx]) fgCnt++
                    }
                }
                if (totCnt == 0 || fgCnt.toFloat() / totCnt < 0.42f) continue

                val ph = max(1, cy1 - cy0)
                val pw = max(1, cx1 - cx0)
                val ringPts = ArrayList<Int>(ph * pw)
                val allPts = ArrayList<Int>(ph * pw)
                for (ry in cy0 until cy1) {
                    val dy = (ry - cy0 + 0.5f) / ph - 0.5f
                    val sy = y0 + ry
                    for (rx in cx0 until cx1) {
                        val sx = x0 + rx
                        if (!fg[sy * w + sx]) continue
                        val p = rgb[sy * w + sx]
                        allPts.add(p)
                        val dx = (rx - cx0 + 0.5f) / pw - 0.5f
                        val rad = sqrt((dx * dx + dy * dy).toDouble()).toFloat()
                        if (rad in 0.16f..0.44f) ringPts.add(p)
                    }
                }
                val pts = if (ringPts.size >= 4) ringPts else allPts
                if (pts.isEmpty()) continue
                pts.sortBy { p ->
                    0.299f * argbRed(p) + 0.587f * argbGreen(p) + 0.114f * argbBlue(p)
                }
                val lo = (pts.size * 0.28f).toInt().coerceIn(0, pts.size - 1)
                val hi = (pts.size * 0.88f).toInt().coerceIn(lo + 1, pts.size)
                val rs = ArrayList<Int>(hi - lo)
                val gs = ArrayList<Int>(hi - lo)
                val bs = ArrayList<Int>(hi - lo)
                for (i in lo until hi) {
                    val p = pts[i]
                    rs.add(argbRed(p)); gs.add(argbGreen(p)); bs.add(argbBlue(p))
                }
                var mr = RecognizerUtils.medianInt(rs).roundToInt()
                var mg = RecognizerUtils.medianInt(gs).roundToInt()
                var mb = RecognizerUtils.medianInt(bs).roundToInt()

                val lum = 0.299f * mr + 0.587f * mg + 0.114f * mb
                val sat = max(mr, max(mg, mb)) - min(mr, min(mg, mb))
                if (lum >= 218f && sat <= 15) {
                    mr = (mr * 0.55f + 255f * 0.45f).roundToInt().coerceIn(0, 255)
                    mg = (mg * 0.55f + 255f * 0.45f).roundToInt().coerceIn(0, 255)
                    mb = (mb * 0.55f + 255f * 0.45f).roundToInt().coerceIn(0, 255)
                }

                val cellIdx = r * gw + c
                mask[cellIdx] = true
                sampledR[cellIdx] = mr
                sampledG[cellIdx] = mg
                sampledB[cellIdx] = mb
            }
        }

        val palIdx = IntArray(gw * gh)
        for (i in mask.indices) {
            if (!mask[i]) continue
            palIdx[i] = RecognizerUtils.matchNearestIndex(sampledR[i], sampledG[i], sampledB[i], subPal)
        }
        val protectedCodes = hashSetOf("H1", "H5", "H7", "H16")
        RecognizerUtils.reduceFrequencyColorCap(palIdx, mask, subPal, craftMaxColors.coerceIn(4, 28), protectedCodes)

        val gridCodes = Array<String?>(gw * gh) { i -> if (mask[i]) subPal[palIdx[i]].code else null }
        smoothIsolatedGlare(gridCodes, mask, gw, gh, paletteRepo)

        val pattern = BeadPattern(name = title, width = gw, height = gh, cells = gridCodes.toList())
        return RecognitionResult(
            pattern = pattern,
            detectedType = detectedType,
            confidenceLabel = if (detectedType == DetectedSourceType.CRAFT_PITCH_LOCKED) {
                "已锁定实拍豆距约 ${pitchPx.roundToInt()}px · 避孔去反光采样"
            } else {
                "已自动抠底并按实物长宽比采样（可微调格数）"
            },
            hasCellTextCodes = false,
            detectedPitchPx = pitchPx,
            suggestedSlot = PhotoSlot.IRONED,
            markCompletedByDefault = true
        )
    }

    private fun smoothIsolatedGlare(
        gridCodes: Array<String?>,
        mask: BooleanArray,
        w: Int,
        h: Int,
        paletteRepo: PaletteRepository
    ) {
        val copy = gridCodes.copyOf()
        for (r in 1 until h - 1) {
            for (c in 1 until w - 1) {
                val idx = r * w + c
                if (!mask[idx]) continue
                val cur = copy[idx] ?: continue
                val nbrs = arrayOf(copy[(r - 1) * w + c], copy[(r + 1) * w + c], copy[r * w + (c - 1)], copy[r * w + (c + 1)])
                if (nbrs.any { it == null }) continue
                val uniq = nbrs.filterNotNull().toSet()
                if (uniq.size == 1 && uniq.first() != cur) {
                    val curL = paletteRepo.findByMardCode(cur)?.luminance ?: 128.0
                    val nbrL = paletteRepo.findByMardCode(uniq.first())?.luminance ?: 128.0
                    if (abs(curL - nbrL) < 75.0) {
                        gridCodes[idx] = uniq.first()
                    }
                }
            }
        }
    }
}
