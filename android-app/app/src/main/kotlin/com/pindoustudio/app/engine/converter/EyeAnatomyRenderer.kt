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
 * Multi-scale photographic pixel-art eye anatomy renderer (v1.3.3):
 * 1. Perspective far eyes never collapse to 1x1 fly-specks — sculpted into 2-3 cohesive dark beads
 *    matching real sub-pixel coverage and tilt without fake bright glints;
 * 2. Dominant compact profile eyes preserve crisp corneal H1 catchlights even at low grid density
 *    with a subtle 1-2 bead soft-shadow cradle so specular highlights gleam on white fur;
 * 3. Compact frontal eyes render crisp, symmetric 2x2 sculpted eyes with subtle inner iris/glint
 *    nuance directly inside clean fur — never bloated brown goggles outside the eye;
 * 4. Close-up bright-fur eyes render rounded glossy pupils, crisp catchlights, and gentle lid shading;
 * 5. Dark-mask cat/pet eyes render organic almond apertures with a 3-tone photo-sampled shaded iris
 *    ramp (upper-lid shadow -> mid iris -> sunlit lower-outer crescent), rounded black pupils, and
 *    symmetric corneal catchlights while preserving surrounding eyebrows and cheek fur.
 */
internal object EyeAnatomyRenderer {

    private data class IrisRamp(
        val brightCode: String,
        val midCode: String,
        val shadowCode: String
    )

    private fun pickIrisRamp(irisRgb: IntArray?, subPal: List<PaletteColor>): IrisRamp {
        // Extract gentle photo-faithful hue bias and cap candidate chroma so smoky/olive eyes never jump to neon/moss green.
        val baseR = irisRgb?.getOrNull(0)?.toDouble() ?: 88.0
        val baseG = irisRgb?.getOrNull(1)?.toDouble() ?: 92.0
        val baseB = irisRgb?.getOrNull(2)?.toDouble() ?: 82.0
        val baseL = max(1.0, 0.299 * baseR + 0.587 * baseG + 0.114 * baseB)
        val baseChroma = max(baseR, max(baseG, baseB)) - min(baseR, min(baseG, baseB))
        val maxAllowedChroma = (baseChroma + 18.0).coerceIn(18.0, 48.0)
        val dr = ((baseR - baseL) * 0.45).coerceIn(-10.0, 10.0)
        val dg = ((baseG - baseL) * 0.50).coerceIn(-8.0, 10.0)
        val db = ((baseB - baseL) * 0.45).coerceIn(-12.0, 10.0)
        val naturalPal = subPal.filter { e ->
            val ch = max(e.r, max(e.g, e.b)) - min(e.r, min(e.g, e.b))
            ch <= maxAllowedChroma
        }.ifEmpty { subPal }

        fun toneAt(targetL: Double): String {
            val r = (targetL + dr).roundToInt().coerceIn(32, 215)
            val g = (targetL + dg).roundToInt().coerceIn(32, 215)
            val b = (targetL + db).roundToInt().coerceIn(28, 210)
            return pickNearestCode(r, g, b, naturalPal, emptySet())
        }
        return IrisRamp(
            brightCode = toneAt(152.0),
            midCode = toneAt(122.0),
            shadowCode = toneAt(68.0)
        )
    }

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
        paletteRepo: PaletteRepository,
        lumCutoff: Double = 62.0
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
                if (curLum < lumCutoff) {
                    val raw = rawCellRgb[pos]
                    val rr = argbRed(raw)
                    val gg = argbGreen(raw)
                    val bb = argbBlue(raw)
                    val rLum = 0.299 * rr + 0.587 * gg + 0.114 * bb
                    gridCodes[pos] = if (rLum >= 78.0) {
                        pickNearestCode(rr, gg, bb, chosenPal, emptySet())
                    } else {
                        pickNearestCode(125, 118, 112, chosenPal, emptySet())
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
        val pairMidX = if (eyes.size == 2) 0.5 * (eyes[0].gx + eyes[1].gx) else w * 0.5
        val pairDx = if (eyes.size == 2) abs(eyes[0].gx - eyes[1].gx) else 99.0

        for (e in eyes) {
            val isLeftEye = e.gx <= pairMidX
            when {
                e.kind == "dark_mask" -> stampDarkMaskShadedEye(
                    gridCodes = gridCodes,
                    sampledRgb = sampledRgb,
                    mask = mask,
                    w = w,
                    h = h,
                    e = e,
                    isLeftEye = isLeftEye,
                    subPal = subPal,
                    paletteRepo = paletteRepo
                )
                e.rx < 1.22 && e.ry < 1.22 -> if (isFrontal) {
                    stampFrontalCompactEye(
                        gridCodes = gridCodes,
                        rawCellRgb = rawCellRgb,
                        mask = mask,
                        w = w,
                        h = h,
                        e = e,
                        pairDx = pairDx,
                        chosenPal = chosenPal,
                        subPal = subPal,
                        paletteRepo = paletteRepo
                    )
                } else {
                    stampProfileCompactEye(
                        gridCodes = gridCodes,
                        rawCellRgb = rawCellRgb,
                        mask = mask,
                        w = w,
                        h = h,
                        e = e,
                        maxRInPair = maxRInPair,
                        eyeCount = eyes.size,
                        chosenPal = chosenPal,
                        subPal = subPal,
                        paletteRepo = paletteRepo
                    )
                }
                else -> stampCloseupRoundEye(
                    gridCodes = gridCodes,
                    sampledRgb = sampledRgb,
                    mask = mask,
                    w = w,
                    h = h,
                    e = e,
                    chosenPal = chosenPal,
                    subPal = subPal
                )
            }
        }
    }

    /**
     * Expressive shaded-iris eye for dark-fur masks (e.g. calico/tuxedo cats):
     * organic almond aperture + 3-tone photo-sampled iris gradient + rounded glossy pupil + corneal catchlight.
     */
    private fun stampDarkMaskShadedEye(
        gridCodes: Array<String?>,
        sampledRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        isLeftEye: Boolean,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val gy = e.gy - 0.30
        val gx = e.gx
        val rxE = e.rx.coerceIn(2.65, 3.45)
        val ryE = e.ry.coerceIn(2.15, 2.75)
        val ramp = pickIrisRamp(e.irisRgb, subPal)
        val glintSoftCode = pickNearestCode(205, 208, 206, subPal, emptySet())

        val pGy = (e.pGy - 0.30).coerceIn(gy - 0.30, gy + 0.15)
        val pGx = e.pGx.coerceIn(gx - rxE * 0.22, gx + rxE * 0.22)
        val pRx = max(1.20, rxE * 0.45)
        val pRy = max(1.25, ryE * 0.52)

        val r0 = max(0, floor(gy - ryE - 1.0).toInt())
        val r1 = min(h - 1, ceil(gy + ryE + 1.0).toInt())
        val c0 = max(0, floor(gx - rxE - 1.0).toInt())
        val c1 = min(w - 1, ceil(gx + rxE + 1.0).toInt())

        val pupilCells = HashSet<Pair<Int, Int>>()
        val irisCells = HashSet<Pair<Int, Int>>()
        for (pr in r0..r1) {
            for (pc in c0..c1) {
                val pos = pr * w + pc
                if (!mask[pos]) continue
                val dy = (pr + 0.5) - gy
                val dx = (pc + 0.5) - gx
                // Gently taper vertical radius toward outer/inner corners for an organic cat-eye almond shape.
                val xNorm = abs(dx) / rxE
                val cornerTaper = 1.0 - 0.16 * xNorm * xNorm
                val dEye = hypot(dy / max(1.0, ryE * cornerTaper), dx / rxE)
                if (dEye > 0.96) continue

                val col = sampledRgb[pos]
                val sr = argbRed(col)
                val sg = argbGreen(col)
                val sb = argbBlue(col)
                val sLum = 0.299 * sr + 0.587 * sg + 0.114 * sb
                val isBrightWhiteFur = sLum >= 184.0 && abs(sr - sb) < 26
                val isWarmOrangeFur = (sr - sb) >= 34 && sLum >= 102.0 && (dy < -ryE * 0.40 || dEye > 0.65)
                if (isBrightWhiteFur || isWarmOrangeFur) continue

                val dPupil = hypot(((pr + 0.5) - pGy) / pRy, ((pc + 0.5) - pGx) / pRx)
                if (dPupil <= 0.95) {
                    pupilCells.add(pr to pc)
                } else {
                    irisCells.add(pr to pc)
                }
            }
        }

        // Shade iris with 3D spherical upper-lid falloff + sunlit lower-outer crescent.
        for ((ir, ic) in irisCells) {
            val pos = ir * w + ic
            val dy = ((ir + 0.5) - gy) / ryE
            val dx = ((ic + 0.5) - gx) / rxE
            val outwardBias = if (isLeftEye) -dx else dx
            val col = sampledRgb[pos]
            val sLum = 0.299 * argbRed(col) + 0.587 * argbGreen(col) + 0.114 * argbBlue(col)
            // Upper iris under eyelid hood is shadowed; lower & outer crescent glows softly.
            val shadeScore = 0.55 * dy + 0.25 * outwardBias + 0.25 * ((sLum - 70.0) / 80.0).coerceIn(-0.6, 0.8)
            gridCodes[pos] = when {
                dy < -0.45 || shadeScore < -0.18 -> ramp.shadowCode
                shadeScore >= 0.18 -> ramp.brightCode
                else -> ramp.midCode
            }
        }

        for ((pr, pc) in pupilCells) {
            gridCodes[pr * w + pc] = "H7"
        }

        // Crisp corneal specular catchlight on upper-left pupil/iris junction (brings instant soulful life).
        if (pupilCells.size >= 4) {
            val targetR = pGy - pRy * 0.42
            val targetC = pGx - pRx * 0.40
            val bestGlint = pupilCells.minByOrNull { (r, c) ->
                hypot((r + 0.5) - targetR, (c + 0.5) - targetC)
            }
            if (bestGlint != null) {
                gridCodes[bestGlint.first * w + bestGlint.second] = if (pupilCells.size >= 6) "H1" else glintSoftCode
                // Subtle dimmer corneal sheen pixel immediately below/beside catchlight on wide eyes.
                if (rxE >= 3.1) {
                    val sheen = (bestGlint.first + 1) to bestGlint.second
                    if (sheen in irisCells) {
                        gridCodes[sheen.first * w + sheen.second] = glintSoftCode
                    }
                }
            }
        }

        // Clean curved upper-lid lash arch only on dark surrounding fur (never overwrite golden brow or bright cheek).
        val eyeBody = pupilCells + irisCells
        for ((sr, sc) in eyeBody) {
            val nr = sr - 1
            if (nr in 0 until h && (nr to sc) !in eyeBody && mask[nr * w + sc]) {
                val col = sampledRgb[nr * w + sc]
                val srR = argbRed(col)
                val srB = argbBlue(col)
                val curL = paletteRepo.findByMardCode(gridCodes[nr * w + sc])?.luminance ?: 160.0
                val isWarmBrow = (srR - srB) >= 28 && curL >= 90.0
                if (!isWarmBrow && curL < 115.0) {
                    gridCodes[nr * w + sc] = "H7"
                }
            }
        }
    }

    /**
     * Compact frontal eye (e.g. white cat on blue bed):
     * clean symmetric 2x2 sculpted round eye with subtle inner iris/glint nuance — ZERO thick brown goggles outside!
     */
    private fun stampFrontalCompactEye(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        pairDx: Double,
        chosenPal: List<PaletteColor>,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val gy = e.gy
        val gx = e.gx
        val use2x2 = pairDx >= 3.2 && max(e.rx, e.ry) >= 0.50
        val rc = (gy - 0.5).roundToInt()
        val cc = (gx - 0.5).roundToInt()
        val pts = HashSet<Pair<Int, Int>>()
        if (use2x2) {
            for (dr in 0..1) {
                for (dc in 0..1) {
                    val pr = rc + dr
                    val pc = cc + dc
                    if (pr in 0 until h && pc in 0 until w && mask[pr * w + pc]) {
                        pts.add(pr to pc)
                    }
                }
            }
        } else {
            val wCells = if (e.rx >= 0.52) 2 else 1
            val cc0 = (gx - wCells * 0.5).roundToInt()
            for (dc in 0 until wCells) {
                val pc = cc0 + dc
                if (rc in 0 until h && pc in 0 until w && mask[rc * w + pc]) {
                    pts.add(rc to pc)
                }
            }
        }

        // Clear adjacent dark speckles AND restore bright white cheek fur that got muddied around the socket.
        clearStrayPupilBlack(
            gridCodes = gridCodes,
            rawCellRgb = rawCellRgb,
            mask = mask,
            w = w,
            h = h,
            gy = gy,
            gx = gx,
            keepPts = pts,
            radCells = max(1.85, max(e.rx, e.ry) + 1.0),
            chosenPal = chosenPal,
            paletteRepo = paletteRepo,
            lumCutoff = 92.0
        )

        // Restore genuinely bright fur cells directly adjacent to the compact eye so eyelids never look oversized.
        if (e.ringLum >= 175.0 && pts.isNotEmpty()) {
            val minR = pts.minOf { it.first }
            val maxR = pts.maxOf { it.first }
            val minC = pts.minOf { it.second }
            val maxC = pts.maxOf { it.second }
            for (rr in max(0, minR - 1)..min(h - 1, maxR + 1)) {
                for (cc2 in max(0, minC - 1)..min(w - 1, maxC + 1)) {
                    if ((rr to cc2) in pts) continue
                    val pos = rr * w + cc2
                    if (!mask[pos]) continue
                    val raw = rawCellRgb[pos]
                    val rL = 0.299 * argbRed(raw) + 0.587 * argbGreen(raw) + 0.114 * argbBlue(raw)
                    val curL = paletteRepo.findByMardCode(gridCodes[pos])?.luminance ?: 240.0
                    if (rL >= 165.0 && curL < rL - 28.0) {
                        gridCodes[pos] = pickNearestCode(argbRed(raw), argbGreen(raw), argbBlue(raw), chosenPal, emptySet())
                    }
                }
            }
        }

        for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"

        // Inside a compact 2x2 eye, keep 3 cohesive H7 black beads + 1 unified top-left specular/iris highlight
        // (avoids 2-bead checkerboard splitting while giving both eyes expressive aligned light direction).
        if (pts.size == 4) {
            val minR = pts.minOf { it.first }
            val minC = pts.minOf { it.second }
            val hc = minC + if (e.hasInnerGlint && e.hlDx > 0.25) 1 else 0
            gridCodes[minR * w + hc] = if (e.hasInnerGlint) {
                "H1"
            } else {
                // Soft silver-pearl specular sheen: visibly gleams inside the dark eye without melting into white fur.
                pickNearestCode(168, 170, 166, subPal, emptySet())
            }
        }
    }

    /**
     * Compact profile eye pair (e.g. 3/4 view cat in box):
     * - Far perspective eye: 2-3 cohesive dark sculpted beads following true sub-pixel darkness & tilt (never a 1x1 dot!);
     * - Dominant near eye: crisp 2x2 glossy dark eye with H1 catchlight even at lower grid density + soft shadow cradle.
     */
    private fun stampProfileCompactEye(
        gridCodes: Array<String?>,
        rawCellRgb: IntArray,
        mask: BooleanArray,
        w: Int,
        h: Int,
        e: GridEye,
        maxRInPair: Double,
        eyeCount: Int,
        chosenPal: List<PaletteColor>,
        subPal: List<PaletteColor>,
        paletteRepo: PaletteRepository
    ) {
        val gy = e.gy
        val gx = e.gx
        val rx = e.rx
        val ry = e.ry
        val isFar = eyeCount == 2 && max(rx, ry) < maxRInPair * 0.88 && max(rx, ry) < 0.88
        val rc = (gy - 0.5).roundToInt()
        val cc = (gx - 0.5).roundToInt()
        val pts = HashSet<Pair<Int, Int>>()

        if (isFar) {
            // Build a 2x2 candidate anchor around the sub-pixel center and keep the 2-3 darkest coherent cells.
            val rBase = floor(gy - 0.45).toInt()
            val cBase = floor(gx - 0.45).toInt()
            val block = ArrayList<Pair<Pair<Int, Int>, Double>>(4)
            for (dr in 0..1) {
                for (dc in 0..1) {
                    val pr = rBase + dr
                    val pc = cBase + dc
                    if (pr !in 0 until h || pc !in 0 until w || !mask[pr * w + pc]) continue
                    val raw = rawCellRgb[pr * w + pc]
                    val rawLum = 0.299 * argbRed(raw) + 0.587 * argbGreen(raw) + 0.114 * argbBlue(raw)
                    val dist = hypot((pr + 0.5) - gy, (pc + 0.5) - gx)
                    // Lower score = stronger eye coverage (dark raw cell + close to sub-pixel center).
                    block.add((pr to pc) to (rawLum * 0.012 + dist * 1.15))
                }
            }
            block.sortBy { it.second }
            val targetDark = if (maxRInPair >= 0.90 || max(rx, ry) >= 0.72) 3 else 2
            for (k in 0 until min(targetDark, block.size)) {
                pts.add(block[k].first)
            }
            // Guarantee at least 2 connected dark cells if available in mask.
            if (pts.size < 2 && block.size >= 2) {
                pts.add(block[0].first)
                pts.add(block[1].first)
            }
            clearStrayPupilBlack(gridCodes, rawCellRgb, mask, w, h, gy, gx, pts, 1.55, chosenPal, paletteRepo)
            for ((pr, pc) in pts) gridCodes[pr * w + pc] = "H7"

            // Softly anti-alias the next darkest adjacent corner so 2- or 3-bead far eyes read as rounded curves, never sticks.
            if (block.size > targetDark) {
                val corner = block[targetDark].first
                val pos = corner.first * w + corner.second
                val raw = rawCellRgb[pos]
                val rawLum = 0.299 * argbRed(raw) + 0.587 * argbGreen(raw) + 0.114 * argbBlue(raw)
                if (rawLum < 195.0) {
                    gridCodes[pos] = pickNearestCode(98, 92, 88, chosenPal, emptySet())
                }
            }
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

        // Dominant glossy near eye: allow crisp H1 catchlight even on zoomed-out 2x2 eyes (#02) whenever glint is present.
        val wantsCatchlight = e.hasInnerGlint || (e.glintStrength >= 15.0 && e.ringLum >= 165.0)
        if (wantsCatchlight && pts.size == 4) {
            val tlR = pts.minOf { it.first }
            val tlC = pts.minOf { it.second }
            val hr = tlR
            val hc = tlC + (if (e.hlDx > 0.15) 1 else 0)
            gridCodes[hr * w + hc] = "H1"
            // Subtle soft taupe cradle only on pure bright fur directly framing the H1 glint so the sparkle pops cleanly.
            val lidC = pickNearestCode(148, 128, 118, subPal, emptySet())
            val outerCol = if (hc == tlC) tlC - 1 else tlC + 2
            for ((lr, lc) in arrayOf((hr - 1) to hc, hr to outerCol)) {
                if (lr in 0 until h && lc in 0 until w && (lr to lc) !in pts && mask[lr * w + lc]) {
                    val lum = paletteRepo.findByMardCode(gridCodes[lr * w + lc])?.luminance ?: 240.0
                    if (lum > 175.0) gridCodes[lr * w + lc] = lidC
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
        chosenPal: List<PaletteColor>,
        subPal: List<PaletteColor>
    ) {
        val gy = e.gy
        val gx = e.gx
        val wRad = min(3.2, e.rx * 0.90)
        val hRad = min(3.0, e.ry * 0.88)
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
                        val lr = (sr * 0.70).roundToInt().coerceIn(36, 255)
                        val lg = (sg * 0.65).roundToInt().coerceIn(28, 255)
                        val lb = (sb * 0.60).roundToInt().coerceIn(24, 255)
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
            // Subtle warm-charcoal lower-right depth sheen on large glossy eyes (>= 12 beads).
            if (corePts.size >= 12) {
                val sr = (gy + hRad * 0.48).roundToInt()
                val sc = (gx + wRad * 0.45).roundToInt()
                if ((sr to sc) in corePts && gridCodes[sr * w + sc] == "H7") {
                    gridCodes[sr * w + sc] = pickNearestCode(48, 38, 36, subPal, emptySet())
                }
            }
        }
    }
}
