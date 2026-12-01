package com.pindoustudio.app.engine.ai

/**
 * Calibrated bead-scale pixel-art prompt generator shared conceptually with Web `ai_redraw.py`.
 * Translates user freedom controls (style preset, chibi exaggeration, eyes, contour, backdrop,
 * grid target & preservation notes) into crisp flat-square-block image-edit instructions.
 */
internal object AiPromptBuilder {

    fun buildPrompt(cust: AiRedrawCustomization): String {
        val override = cust.customPromptOverride?.trim()
        if (!override.isNullOrEmpty()) return override

        val tw = cust.targetW.coerceIn(16, 160)
        val th = cust.targetH.coerceIn(16, 160)
        val cap = cust.maxColors.coerceIn(6, 48)

        val proportionRule = when {
            cust.stylePreset == AiPixelStylePreset.CHIBI_CUTE && cust.chibiLevel >= 0.65f ->
                "Restyle into adorable cute 2-head Chibi mascot proportions with softly rounded cheeks and larger expressive head while keeping recognizable markings and colors."
            cust.chibiLevel >= 0.35f ->
                "Keep the recognizable pose and silhouette, slightly endearing and rounding facial proportions into charming pixel-art appeal."
            else ->
                "Preserve 100% of the exact original composition, camera angle, proportions, markings, and text/signs if present."
        }

        val styleRule = when (cust.stylePreset) {
            AiPixelStylePreset.CHIBI_CUTE ->
                "Clean cozy Japanese Chibi fuse-bead pixel art aesthetic with harmonious joyful tones."
            AiPixelStylePreset.FAITHFUL_PIXEL ->
                "Faithful photo-to-pixel-art illustration with clean 2-3 band cel shading."
            AiPixelStylePreset.RETRO_8BIT ->
                "Crisp retro 16-bit / 8-bit console sprite aesthetic with punchy high-contrast flat planes."
            AiPixelStylePreset.CEL_SOFT ->
                "Clean soft-toned anime cel pixel art with smooth stepped color regions."
            AiPixelStylePreset.STICKER_BADGE ->
                "Compact die-cut charm badge pixel art isolated cleanly for physical fuse-bead keychains."
        }

        val contourRule = when (cust.contourMode) {
            AiContourMode.BLACK_1PX ->
                "Use crisp continuous 1-block dark #1E1E1E stair-stepped outlines around the main silhouette and key facial features."
            AiContourMode.SOFT_TINTED ->
                "Use selective hue-matched darker borders along major silhouettes instead of heavy harsh black outlines."
            AiContourMode.NONE ->
                "Lineless pure flat color-block separation with zero dark outline strokes."
        }

        val bgRule = when {
            cust.stylePreset == AiPixelStylePreset.STICKER_BADGE || cust.bgStrategy == AiBgStrategy.PURE_WHITE ->
                "Remove background completely onto a pure solid flat #FFFFFF white backdrop (no circle frame, no shadow)."
            cust.bgStrategy == AiBgStrategy.PASTEL_BACKDROP ->
                "Replace cluttered background with a uniform solid flat warm cream #F5EFE6 backdrop."
            else ->
                "Keep the original scene framing and props cleanly simplified into 2-4 cohesive flat color planes without photographic texture."
        }

        val notes = cust.preserveNotes.trim()
        val notesLine = if (notes.isNotEmpty()) "\n5. Preserve specifically: $notes." else ""

        return buildString {
            append("Transform this reference photo into hand-crafted PERLER / FUSE BEAD STYLE PIXEL ART at chunky ~${tw}x${th} uniform square-pixel block resolution.\n")
            append("1. Style & Proportions: $styleRule $proportionRule\n")
            append("2. Crisp Blocks & Palette (~$cap colors max): Every logical cell MUST be a uniform solid flat square color block with sharp 90-degree edges — NO anti-aliasing, NO blur, NO gradients inside blocks.\n")
            append("3. Eyes & Contours: ${cust.eyePreset.shortHint}. $contourRule\n")
            append("4. Backdrop: $bgRule\n")
            append("Strict Output Rule: Flat digital square-pixel artwork ONLY — NO visible grid lines, NO pegboard pegs, NO circular bead holes, NO 3D plastic sheen.$notesLine")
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
