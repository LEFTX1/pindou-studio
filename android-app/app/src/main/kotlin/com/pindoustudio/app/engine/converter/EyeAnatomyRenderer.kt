package com.pindoustudio.app.engine.converter

import com.pindoustudio.app.data.PaletteRepository
import com.pindoustudio.app.model.PaletteColor
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Anatomical eye stamping engine (v1.3.2):
 * - Separates inner catchlight glints on close/dominant eyes while keeping far small eyes crisp;
 * - Clears adjacent quantized dark speckles to prevent L-hooks and deformed shapes;
 * - Preserves rounded pupils + warm upper/lower lid shading on close-up portraits;
 * - Stamps 3-layer eyes (pupil + rice-taupe sclera + black lid border) inside dark fur masks.
 */
internal object EyeAnatomyRenderer {

    fun clearStrayPupilBlack(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        gy: Double,
        gx: Double,
        keepPts: Set<Pair<Int, Int>>,
        radCells: Double,
        chosenPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val r0 = max(0, floor(gy - radCells).toInt())
        val r1 = min(h - 1, ceil(gy + radCells).toInt())
        val c0 = max(0, floor(gx - radCells).toInt())
        val c1 = min(w - 1, ceil(gx + radCells).toInt())
        for (pr in r0..r1) {
            for (pc in c0..c1) {
                if ((pr to pc) in keepPts) continue
                val pos = pr * w + pc
                if (!mask[pos]) continue
                val curCode = gridCodes[pos] ?: continue
                val curLum = paletteRepo.findByMardCode(curCode)?.luminance ?: 200.0
                if (curLum < 62.0) {
                    val raw = rawCellRgb[pos]
                    val rr = argbRed(raw)
                    val gg = argbGreen(raw)
                    val bb = argbBlue(raw)
                    val rLum = 0.299 * rr + 0.587 * gg + 0.114 * bb
                    gridCodes[pos] = if (rLum >= 78.0) {
                        pickNearestCode(rr, gg, bb, chosenPal, emptySet())
                    } else {
                        pickNearestCode(115, 108, 102, chosenPal, emptySet())
                    }
                }
            }
        }
    }

    fun stampCrispSparklingEyes(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        sampledRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        eyes: List<GridEye>,
        isFrontal: Boolean,
        chosenPal: List<PaletteColor>,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val maxRInPair = eyes.maxOfOrNull { max(it.rx, it.ry) } ?: 0.0
        val riceScleraCode = pickNearestCode(168, 162, 150, subPal, emptySet())

        for (e in eyes) {
            when {
                e.kind == "dark_mask" -> stampDarkMaskEye(
                    gridCodes, sampledRgb, mask, w, h, e, riceScleraCode, paletteRepo
                )
                e.rx < 1.15 && e.ry < 1.15 -> if (isFrontal) {
                    stampFrontalSmallEye(gridCodes, rawCellRgb, mask, w, h, e, chosenPal, subPal, paletteRepo)
                } else {
                    stampProfileSmallEye(gridCodes, rawCellRgb, mask, w, h, e, maxRInPair, eyes.size, chosenPal, paletteRepo)
                }
                else -> stampCloseupRoundEye(gridCodes, sampledRgb, mask, w, h, e, chosenPal)
            }
        }
    }

    private fun stampDarkMaskEye(
        gridCodes: Array<String?>,
        sampledRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        riceScleraCode: String,
        paletteRepo: PaletteRepository
    ) {
        val gy = e.gy
        val gx = e.gx
        val rxE = 2.65
        val ryE = 2.05
        val gyAdj = gy - 0.60
        val pgyAdj = e.pGy - 0.55
        val r0 = max(0, floor(gyAdj - ryE - 0.5).toInt())
        val r1 = min(h - 1, ceil(gyAdj + ryE + 0.5).toInt())
        val c0 = max(0, floor(gx - rxE - 0.5).toInt())
        val c1 = min(w - 1, ceil(gx + rxE + 0.5).toInt())

        val pgxClamped = e.pGx.coerceIn(gx - 0.65, gx + 0.65)
        val pgyClamped = pgyAdj.coerceIn(gyAdj - 0.20, gyAdj + 0.20)
        val pR0 = (pgyClamped - 1.0).roundToInt()
        val pC0 = (pgxClamped - 0.5).roundToInt()
        val pupilCells = HashSet<Pair<Int, Int>>()
        for (dr in 0 until 3) {
            for (dc in 0 until 2) {
                val pr = pR0 + dr
                val pc = pC0 + dc
                if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) {
                    pupilCells.add(pr to pc)
                }
            }
        }

        val scleraCells = HashSet<Pair<Int, Int>>()
        for (pr in r0..r1) {
            for (pc in c0..c1) {
                if ((pr to pc) in pupilCells) continue
                val pos = pr * w + pc
                if (!mask[pos]) continue
                val dEye = hypot((pr + 0.5 - gyAdj) / ryE, (pc + 0.5 - gx) / rxE)
                if (dEye <= 0.94) {
                    val col = sampledRgb[pos]
                    val sr = argbRed(col)
                    val sg = argbGreen(col)
                    val sb = argbBlue(col)
                    val sLum = 0.299 * sr + 0.587 * sg + 0.114 * sb
                    val isBrightWhite = sLum >= 182.0
                    val isVividOrange = pr < gyAdj - 0.8 && (sr - sb) >= 34 && sLum >= 100.0
                    if (!isBrightWhite && !isVividOrange) {
                        scleraCells.add(pr to pc)
                    }
                }
            }
        }

        for ((sr, sc) in scleraCells) gridCodes[sr * w + sc] = riceScleraCode
        for ((pr, pc) in pupilCells) gridCodes[pr * w + pc] = "H7"

        val eyeBody = pupilCells + scleraCells
        for ((sr, sc) in eyeBody) {
            for ((ndr, ndc) in arrayOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                val nr = sr + ndr
                val nc = sc + ndc
                if (nr in 0 until h && nc in 0 until w && (nr to nc) !in eyeBody && mask[nr * w + nc]) {
                    val curCode = gridCodes[nr * w + nc] ?: continue
                    val curL = paletteRepo.findByMardCode(curCode)?.luminance ?: 128.0
                    if ((nr < sr && curL < 178.0) || curL < 130.0) {
                        gridCodes[nr * w + nc] = "H7"
                    }
                }
            }
        }
    }

    private fun stampFrontalSmallEye(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        chosenPal: List<PaletteColor>,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val gy = e.gy
        val gx = e.gx
        val rx = e.rx
        val ry = e.ry
        val rc = (gy - 0.5).roundToInt()
        val wCells = if (rx >= 0.52) 2 else 1
        val hCells = if (ry < 0.86) 1 else 2
        val cc0 = (gx - wCells * 0.5).roundToInt()
        val pts = HashSet<Pair<Int, Int>>()
        for (dr in 0 until hCells) {
            for (dc in 0 until wCells) {
                val pr = rc + dr
                val pc = cc0 + dc
                if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) {
                    pts.add(pr to pc)
                }
            }
        }
        clearStrayPupilBlack(
            gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, max(1.6, max(rx, ry) + 0.8), chosenPal, paletteRepo
        )
        for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"

        val baseB = e.warmLidRgb
        if (e.brownFrac >= 0.45 && baseB != null && pts.isNotEmpty()) {
            val lidR = (baseB[0] * 0.82 + 24).roundToInt().coerceIn(90, 165)
            val lidG = (baseB[1] * 0.78 + 16).roundToInt().coerceIn(75, 145)
            val lidB = (baseB[2] * 0.72 + 12).roundToInt().coerceIn(55, 125)
            val lidCode = pickNearestCode(lidR, lidG, lidB, subPal, emptySet())
            val topLidCode = pickNearestCode(
                (lidR * 0.78 + 185 * 0.22).roundToInt().coerceIn(0, 255),
                (lidG * 0.72 + 150 * 0.28).roundToInt().coerceIn(0, 255),
                (lidB * 0.65 + 115 * 0.35).roundToInt().coerceIn(0, 255),
                subPal,
                emptySet()
            )
            val botLidCode = pickNearestCode(
                (lidR * 0.58 + 205 * 0.42).roundToInt().coerceIn(0, 255),
                (lidG * 0.55 + 178 * 0.45).roundToInt().coerceIn(0, 255),
                (lidB * 0.50 + 145 * 0.50).roundToInt().coerceIn(0, 255),
                subPal,
                emptySet()
            )
            val minR = pts.minOf { it.first }
            val maxR = pts.maxOf { it.first }
            val minC = pts.minOf { it.second }
            val maxC = pts.maxOf { it.second }
            fun paintLid(br: Int, bc: Int, code: String, minLum: Double) {
                if (br !in 0 until h || bc !in 0 until w || (br to bc) in pts || !mask[br * w + bc]) return
                val lum = paletteRepo.findByMardCode(gridCodes[br * w + bc])?.luminance ?: 240.0
                if (lum >= minLum) gridCodes[br * w + bc] = code
            }
            paintLid(minR, minC - 1, lidCode, 105.0)
            paintLid(minR, maxC + 1, lidCode, 105.0)
            for (ccL in minC..maxC) {
                paintLid(minR - 1, ccL, topLidCode, 90.0)
                paintLid(maxR + 1, ccL, botLidCode, 48.0)
            }
        }
    }

    private fun stampProfileSmallEye(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        maxRInPair: Double,
        eyeCount: Int,
        chosenPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val gy = e.gy
        val gx = e.gx
        val rx = e.rx
        val ry = e.ry
        val isFar = eyeCount == 2 && max(rx, ry) < maxRInPair * 0.88 && max(rx, ry) < 0.85
        val rc = (gy - 0.5).roundToInt()
        val cc = (gx - 0.5).roundToInt()
        val pts = HashSet<Pair<Int, Int>>()
        if (isFar) {
            val rawPts = if (ry >= 0.70 && rx >= 0.78) {
                listOf(rc to cc, (rc + 1) to cc)
            } else {
                listOf((gy - 0.3).roundToInt() to (gx - 0.3).roundToInt())
            }
            for ((pr, pc) in rawPts) {
                if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) pts.add(pr to pc)
            }
            clearStrayPupilBlack(gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, 1.55, chosenPal, paletteRepo)
            for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"
            return
        }

        for (dr in 0..1) {
            for (dc in 0..1) {
                val pr = rc + dr
                val pc = cc + dc
                if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) pts.add(pr to pc)
            }
        }
        clearStrayPupilBlack(gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, 1.75, chosenPal, paletteRepo)
        for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"

        if (e.hasInnerGlint && max(rx, ry) >= 0.90 && pts.size == 4) {
            val tlR = pts.minOf { it.first }
            val tlC = pts.minOf { it.second }
            val hr = tlR
            val hc = tlC + (if (e.hlDx > 0.0) 1 else 0)
            gridCodes[hr * w + hc] = "H1"
            val lidC = pickNearestCode(125, 102, 90, chosenPal, emptySet())
            for ((lr, lc) in arrayOf((hr - 1) to hc, hr to (if (hc == tlC) tlC - 1 else tlC + 2))) {
                if (lr in 0 until h && lc in 0 until w && (lr to lc) !in pts && mask[lr * w + lc]) {
                    val lum = paletteRepo.findByMardCode(gridCodes[lr * w + lc])?.luminance ?: 240.0
                    if (lum > 140.0) gridCodes[lr * w + lc] = lidC
                }
            }
        }
    }

    private fun stampCloseupRoundEye(
        gridCodes: Array<String?>,
        sampledRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        chosenPal: List<PaletteColor>
    ) {
        val gy = e.gy
        val gx = e.gx
        val wRad = min(3.2, e.rx * 0.90)
        val hRad = min(3.1, e.ry * 0.88)
        val r0 = max(0, floor(gy - hRad - 1.2).toInt())
        val r1 = min(h - 1, ceil(gy + hRad + 1.2).toInt())
        val c0 = max(0, floor(gx - wRad - 1.2).toInt())
        val c1 = min(w - 1, ceil(gx + wRad + 1.2).toInt())
        val corePts = HashSet<Pair<Int, Int>>()
        for (pr in r0..r1) {
            for (pc in c0..c1) {
                val pos = pr * w + pc
                if (!mask[pos]) continue
                val dn = sqrt(((pr - gy) / max(1.0, hRad)).pow(2.0) + ((pc - gx) / max(1.0, wRad)).pow(2.0))
                if (dn <= 0.94) {
                    gridCodes[pos] = "H7"
                    corePts.add(pr to pc)
                } else if (dn <= 1.24) {
                    val sCol = sampledRgb[pos]
                    val sr = argbRed(sCol)
                    val sg = argbGreen(sCol)
                    val sb = argbBlue(sCol)
                    val sLum = 0.299 * sr + 0.587 * sg + 0.114 * sb
                    if (pr <= gy - 0.15) {
                        val lr = (sr * 0.68).roundToInt().coerceIn(35, 255)
                        val lg = (sg * 0.62).roundToInt().coerceIn(26, 255)
                        val lb = (sb * 0.58).roundToInt().coerceIn(22, 255)
                        gridCodes[pos] = pickNearestCode(lr, lg, lb, chosenPal, emptySet())
                    } else if (sLum < 145.0) {
                        val rr = (sr * 0.82).roundToInt().coerceIn(45, 255)
                        val rg = (sg * 0.78).roundToInt().coerceIn(36, 255)
                        val rb = (sb * 0.75).roundToInt().coerceIn(30, 255)
                        gridCodes[pos] = pickNearestCode(rr, rg, rb, chosenPal, emptySet())
                    }
                }
            }
        }
        if (corePts.size >= 5) {
            val hr = (gy - max(1.0, hRad * 0.42)).roundToInt()
            val hc = (gx - max(0.8, wRad * 0.25)).roundToInt()
            if ((hr to hc) in corePts) {
                gridCodes[hr * w + hc] = "H1"
            } else {
                val fb = corePts.minByOrNull { abs(it.first - (gy - hRad * 0.35)) + abs(it.second - (gx - wRad * 0.25)) }
                if (fb != null) gridCodes[fb.first * w + fb.second] = "H1"
            }
        }
    }
}
