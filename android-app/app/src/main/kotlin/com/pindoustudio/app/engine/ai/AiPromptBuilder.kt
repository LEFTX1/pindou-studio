package com.pindoustudio.app.engine.ai

import kotlin.math.roundToInt

/**
 * Calibrated bead-scale pixel-art prompt generator shared conceptually with Web `ai_redraw.py`.
 * Translates user freedom controls (style preset, chibi exaggeration, eyes, contour, backdrop,
 * grid target & preservation notes) into crisp flat-square-block image-edit instructions.
 */
internal object AiPromptBuilder {

    const val SDXL_NEGATIVE_PROMPT: String =
        "blurry, soft shadow, film haze, gradient, anti-aliased fringe, dithering dots, " +
            "neon halo, 3d render, plastic beads, pegboard holes, grid lines, asymmetric deformed eyes, " +
            "boxy square jaw, harsh 90-degree sharp chin, angular polygonal face, " +
            "washed out gray blacks, chalky pale bleached skin, cream yellow tinted whites, unintended chibi distortion"

    fun buildPrompt(cust: AiRedrawCustomization, defaultLang: String = "en"): String {
        val override = cust.customPromptOverride?.trim()
        if (!override.isNullOrEmpty()) return override

        val tw = cust.targetW.coerceIn(16, 160)
        val th = cust.targetH.coerceIn(16, 160)
        val cap = cust.maxColors.coerceIn(6, 64)
        val rawLang = if (cust.promptLang == "zh" || cust.promptLang == "en") cust.promptLang else defaultLang
        val isZh = rawLang.lowercase().startsWith("zh")
        val notes = cust.preserveNotes.trim()

        if (isZh) {
            return buildZhPrompt(cust, tw, th, cap, notes)
        }

        val proportionRule = when {
            cust.stylePreset == AiPixelStylePreset.CHIBI_CUTE && cust.chibiLevel >= 0.65f ->
                "If the subject depicts people, anime characters, or animals, restyle into adorable 2-head Chibi proportions with plump smoothly rounded cheeks while strictly locking original aspect ratio, gaze, pose angle, and asymmetrical details (hairlines, scars, emblems, accessories); if the subject is an object, food, logo, or scenery, keep its true structure as a cozy rounded icon WITHOUT inventing faces."
            cust.chibiLevel >= 0.35f ->
                "Strictly preserve the original framing aspect ratio (keep vertical portraits vertical and wide scenes wide — never crop into a square), pose, orientation, markings layout, and text; gently round organic outer contours into bead-friendly curves without squashing."
            else ->
                "Strictly preserve the reference's full uncropped composition and original width:height aspect ratio (keep vertical portraits vertical and wide shots wide — NEVER crop or squeeze into a square canvas), viewing angle, pose, head tilt, facial likeness, anatomical/object proportions, orientation, surface emblems, and text — do NOT turn realistic people into chibi/anime dolls or invent cartoon bangs."
        }

        val styleRule = when (cust.stylePreset) {
            AiPixelStylePreset.FAITHFUL_PIXEL ->
                "Faithful Perler/fuse-bead craft pixel-art translation: accurately convert exact shapes, lighting depth, material textures, and fine details into crisp craftable square color blocks while staying true to the source style."
            AiPixelStylePreset.CHIBI_CUTE ->
                "Cozy Japanese Chibi fuse-bead pixel sprite (Tamagotchi / indie RPG charm): simplify surface textures into 2-3 cohesive flat color bands per zone with an adorable rounded silhouette while preserving true source hues."
            AiPixelStylePreset.RETRO_8BIT ->
                "Punchy minimalist retro 8-bit console sprite: bold solid color planes (~16-24 colors max), clean silhouette steps, and zero clutter for small pegboards."
            AiPixelStylePreset.CEL_SOFT ->
                "Clean flat cel-shaded pixel illustration separated strictly by crisp brightness and hue planes without muddy interior ink noise."
            AiPixelStylePreset.STICKER_BADGE ->
                "Centered die-cut fuse-bead keychain charm isolated cleanly inside the frame with a closed smooth silhouette and accurate surface colors (zero stray single-pixel dust)."
        }

        val eyeRule = when (cust.eyePreset) {
            AiEyeStylePreset.NATURAL_OPTICAL ->
                "Conditional Feature Lock: ONLY IF the image depicts people, characters, or animals, faithfully preserve original eye spacing, gaze angle (including sideways 3/4 glances), lashes, eyelids, and expression details without cartoonish enlargement; IF the image shows objects, products, food, logos, or landscapes, render structure verbatim with ZERO invented faces or eyes"
            AiEyeStylePreset.SPARKLING_ANIME ->
                "Eyes (apply ONLY if eyes/faces exist in reference — ignore for pure objects/landscapes): ${cust.eyePreset.shortHint}"
            AiEyeStylePreset.CUTE_BEAD_DOT ->
                "Eyes (apply ONLY if eyes/faces exist in reference — ignore for pure objects/landscapes): ${cust.eyePreset.shortHint}"
        }

        val contourRule = when (cust.contourMode) {
            AiContourMode.BLACK_1PX ->
                "Use crisp continuous single-block dark #1E1E1E stair-stepped outlines around major silhouette boundaries and key seams."
            AiContourMode.SOFT_TINTED ->
                "Use selective hue-matched darker borders along major silhouettes and feature transitions instead of heavy uniform black boxes."
            AiContourMode.NONE ->
                "Lineless pure flat color-block separation with zero dark outline strokes."
        }

        val bgRule = when {
            cust.stylePreset == AiPixelStylePreset.STICKER_BADGE || cust.bgStrategy == AiBgStrategy.PURE_WHITE ->
                "Remove complex background completely onto a pure solid flat #FFFFFF white backdrop (no circle frame, no floor gradient, no cast shadow)."
            cust.bgStrategy == AiBgStrategy.PASTEL_BACKDROP ->
                "Replace complex background with a uniform solid flat warm cream #F5EFE6 backdrop."
            else ->
                "Keep original background layout simplified into 2-4 clean flat color planes with zero photographic noise."
        }

        val notesLine = if (notes.isNotEmpty()) {
            "\n5. Preserve strictly (shape, color & clean readable glyphs without tint bleed): $notes."
        } else {
            ""
        }

        return buildString {
            append("Transform this reference image into clean, craft-ready PERLER / FUSE BEAD STYLE PIXEL ART at ~${tw}x${th} bead-grid density (uniform square color tiles while strictly maintaining the source image's exact original width:height aspect ratio and full framing — NEVER crop or force a square canvas).\n")
            append("1. Style, Geometry & Identity Lock: $styleRule $proportionRule Organic Curve Rule: trace curved biological contours cleanly as gradual multi-step diagonal pixel arcs (e.g. 3-2-1-1-2-3 steps, NEVER boxy 90-degree corners), while keeping straight architectural, prop, and text edges crisp and aligned.\n")
            append("2. True Color Depth & Healthy Lifelike Skin Warmth (~$cap solid shades max): Reproduce authentic color temperature, contrast, and tonal richness from the source — when portraits appear, preserve rich healthy peachy-warm skin undertones, lifelike blush depth, and soft warm neck/shoulder shadow transitions (NEVER bleach healthy skin into chalky pale white, drained pink-gray, or cold lavender, and avoid harsh orange saturation). Keep cream/ivory garments true to their warm sheen, bright whites crisp clean (#F7F7F7-#FFFFFF), and deep blacks/hair/ink true jet-black (#060606-#121212, NEVER washed gray). Preserve markings, accessories & text crisply. Each grid cell is one uniform solid flat color — NO blur, NO anti-aliasing fringe, NO film haze, NO dithering dots, NO neon glow halos.\n")
            append("3. Subject Features & Contours: $eyeRule. $contourRule\n")
            append("4. Backdrop: $bgRule\n")
            append("Strict Output Rule: Flat digital square-pixel artwork ONLY — NO visible grid lines, NO pegboard pegs, NO circular bead holes, NO 3D plastic sheen.$notesLine")
        }
    }

    private fun buildZhPrompt(
        cust: AiRedrawCustomization,
        tw: Int,
        th: Int,
        cap: Int,
        notes: String
    ): String {
        val styleRule = when (cust.stylePreset) {
            AiPixelStylePreset.FAITHFUL_PIXEL ->
                "原图高保真拼豆像素画转绘：准确还原原图造型结构、光影明暗层次与材质色彩，保持原画风与主体特征，呈现适合手工拼豆制作的清晰方格色块。"
            AiPixelStylePreset.CHIBI_CUTE ->
                "日系 Q 版豆绘像素风：保留真实配色的同时将纹理概括为每区 2-3 阶干净平涂色块，呈现圆润讨喜的手作质感。"
            AiPixelStylePreset.RETRO_8BIT ->
                "复古 8-bit 主机硬朗像素风：约 16-24 种高对比纯粹色块，简化细碎纹理以适配小尺寸拼豆网格。"
            AiPixelStylePreset.CEL_SOFT ->
                "洁净赛璐珞扁平像素插画：依靠清晰的明度与色相分界区分结构，减少杂乱内部黑线。"
            AiPixelStylePreset.STICKER_BADGE ->
                "居中闭合轮廓挂件贴纸像素画：主体完整居中、外缘封闭顺滑、色彩真实，边缘无散落孤立杂点。"
        }
        val propRule = when {
            cust.stylePreset == AiPixelStylePreset.CHIBI_CUTE && cust.chibiLevel >= 0.65f ->
                "若原图为主角或动物，可温和调整为可爱的二头身 Q 版萌系比例，同时锁定视线朝向与服饰佩饰、纹理标记等细节；若为静物、美食、徽标或风景，保持实物结构做圆润化像素概括，不添加多余五官。"
            cust.chibiLevel >= 0.35f ->
                "严格保持原图构图长宽比（不裁切或压成正方形）、裁切范围、朝向角度与文字徽标，仅将外围轮廓柔和为适合拼豆的顺滑像素折线。"
            else ->
                "严格保持参考图原始画幅长宽比与完整构图视野（竖图保持竖版、横图保持横版，禁止裁切或压成正方形），忠实还原拍摄视角、姿态神态、物体朝向与文字徽标，写实人像保持自然比例（不转为 Q 版风格，不添画多余刘海）。"
        }
        val eyeRule = when (cust.eyePreset) {
            AiEyeStylePreset.NATURAL_OPTICAL ->
                "五官判定：若原图含有人物、角色或动物，忠实还原原有的眉眼距离、眼神方向、睫毛与神态轮廓，保持原本透视与大小；若原图为静物道具、美食、徽标或风景，按实物结构原样描绘，不添加任何多余五官。"
            AiEyeStylePreset.SPARKLING_ANIME ->
                "眼部风格（仅当原图有眼睛时生效，静物风景自动忽略）：对称清晰动漫像素眼，深黑瞳孔（#141414）配清晰虹膜与双眼左上角对称 1 格纯白高光点（#FFFFFF）。"
            AiEyeStylePreset.CUTE_BEAD_DOT ->
                "眼部风格（仅当原图有眼睛时生效，静物风景自动忽略）：极简对称纯黑（#141414）圆点眼，干净利落。"
        }
        val contourRule = when (cust.contourMode) {
            AiContourMode.BLACK_1PX -> "主体与核心分界采用连贯清晰的细黑（#1E1E1E）阶梯轮廓线。"
            AiContourMode.SOFT_TINTED -> "边缘采用随区域色相变化的柔和深色边界，避免生硬粗黑框。"
            AiContourMode.NONE -> "无外轮廓黑线，仅靠平涂色块明暗直接分界。"
        }
        val bgRule = when {
            cust.stylePreset == AiPixelStylePreset.STICKER_BADGE || cust.bgStrategy == AiBgStrategy.PURE_WHITE ->
                "移除复杂背景，替换为纯净平涂纯白底（#FFFFFF），不要圆形底座或投影灰底。"
            cust.bgStrategy == AiBgStrategy.PASTEL_BACKDROP ->
                "将背景替换为均匀干净的暖奶油纯色底（#F5EFE6）。"
            else ->
                "保留原图背景空间关系并概括为 2-4 层干净平涂色块，去除写真噪点与散景虚化。"
        }
        val extra = if (notes.isNotEmpty()) "\n6. 重点保留细节（造型、配色与清晰可读字样）：$notes。" else ""
        return (
            "将参考图重绘为适合制作手工拼豆图纸的纯平面数字方格像素画，画布密度约 ${tw}×${th} 格" +
                "（严格保持原图原始画面长宽比与构图视野，单个色彩单元为等宽等高的正方形纯色块，最多约 ${cap} 种颜色）。\n" +
                "1. 画风与结构：$styleRule $propRule 轮廓几何：面部、曲面弧线采用顺滑阶梯像素弧过渡，" +
                "建筑、边框、道具直线与文字保持笔直利落。\n" +
                "2. 色彩还原与健康肉感：真实保留原图冷暖光线与丰富的自然色感——含有人物或肌肤时必须保留红润自然的暖蜜桃肉感与颊部颈肩暖阴影层次" +
                "（严禁漂白成惨白、粉灰或寡淡冷白，也不过饱和发橙）；米白/奶油衣料维持原有温暖质感，亮白高光保持干净，深黑阴影保持纯粹深黑不发灰，" +
                "清晰保留图案与字样。每个像素格仅填一种纯平涂色，边缘锐利、无抗锯齿半透明羽化、无灰雾、无像素抖动噪点。\n" +
                "3. 五官与轮廓：$eyeRule $contourRule\n" +
                "4. 背景处理：$bgRule\n" +
                "5. 画面纯净度：仅输出纯净平面数字色块图——不要物理网格线、不要底板柱点颗粒、不要立体塑料反光。$extra"
        )
    }

    fun buildSdxlPrompt(cust: AiRedrawCustomization, subjectHint: String = ""): String {
        val cap = cust.maxColors.coerceIn(6, 64)
        val styleTag = when (cust.stylePreset) {
            AiPixelStylePreset.FAITHFUL_PIXEL -> "pixel art, faithful 16-bit sprite mosaic, exact proportions, solid flat colors"
            AiPixelStylePreset.CHIBI_CUTE -> "pixel art, cute chibi kawaii sprite, plump round cheeks"
            AiPixelStylePreset.RETRO_8BIT -> "pixel art, crisp 8-bit icon sprite, smooth curved pixel arcs"
            AiPixelStylePreset.CEL_SOFT -> "pixel art, clean flat cel pixel illustration, crisp color planes"
            AiPixelStylePreset.STICKER_BADGE -> "pixel art, isolated charm sticker sprite, clean closed silhouette"
        }
        val eyeTag = when (cust.eyePreset) {
            AiEyeStylePreset.NATURAL_OPTICAL -> null
            AiEyeStylePreset.SPARKLING_ANIME -> "symmetrical jet black pupils with 1px white catchlight dot"
            AiEyeStylePreset.CUTE_BEAD_DOT -> "minimalist round black bead eyes"
        }
        val outlineTag = when (cust.contourMode) {
            AiContourMode.BLACK_1PX -> "bold 1px #1E1E1E dark outline"
            AiContourMode.SOFT_TINTED -> "clean hue-matched contour"
            AiContourMode.NONE -> "lineless flat color blocks"
        }
        val bgTag = when {
            cust.stylePreset == AiPixelStylePreset.STICKER_BADGE || cust.bgStrategy == AiBgStrategy.PURE_WHITE ->
                "pure #FFFFFF solid white backdrop"
            cust.bgStrategy == AiBgStrategy.PASTEL_BACKDROP -> "solid cream #F5EFE6 backdrop"
            else -> "simplified flat scene"
        }
        val cleanHint = subjectHint.trim().replace(Regex("\\s+"), " ").take(120)
        val joined = listOfNotNull(
            styleTag,
            cleanHint.ifEmpty { null },
            eyeTag,
            outlineTag,
            bgTag,
            "$cap flat colors, no haze, no gradient"
        ).joinToString(", ")
        val words = joined.split(' ').filter { it.isNotEmpty() }
        return if (words.size > 62) words.take(62).joinToString(" ") else joined
    }

    fun computeAspectGrid(srcW: Int, srcH: Int, longestEdge: Int, minSide: Int = 12, maxSide: Int = 128): Pair<Int, Int> {
        val edge = longestEdge.coerceIn(16, maxSide)
        val w = srcW.coerceAtLeast(1)
        val h = srcH.coerceAtLeast(1)
        return if (w >= h) {
            edge to (edge * h.toFloat() / w).roundToInt().coerceIn(minSide, maxSide)
        } else {
            (edge * w.toFloat() / h).roundToInt().coerceIn(minSide, maxSide) to edge
        }
    }

    fun summarizeTag(cust: AiRedrawCustomization, isEn: Boolean = false): String {
        return if (isEn) {
            "${cust.stylePreset.labelEn} · ${cust.targetW}×${cust.targetH} · ${cust.maxColors} colors · ${cust.contourMode.labelEn} · ${cust.bgStrategy.labelEn}"
        } else {
            "${cust.stylePreset.label} · ${cust.targetW}×${cust.targetH} · ${cust.maxColors}色 · ${cust.contourMode.label} · ${cust.bgStrategy.label}"
        }
    }
}
