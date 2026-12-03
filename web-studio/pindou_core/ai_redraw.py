# -*- coding: utf-8 -*-
"""
AI Pixel-Prompt Calibration Engine (`ai_redraw`):
Builds domain-neutral, aspect-preserving fuse-bead / pixel-art prompts for external AI tools
(ChatGPT, Gemini, Doubao, Qianwen, SDXL), without any remote API calls or secrets.
"""

from __future__ import annotations

STYLE_LABELS = {
    "faithful_pixel": "高保真拼豆画",
    "chibi_cute": "Q版萌化",
    "retro_8bit": "复古 8-bit 硬朗",
    "cel_soft": "扁平赛璐珞",
    "sticker_badge": "白底挂件贴纸",
}

STYLE_LABELS_EN = {
    "faithful_pixel": "Faithful Bead",
    "chibi_cute": "Chibi Cute",
    "retro_8bit": "Retro 8-bit",
    "cel_soft": "Soft Cel",
    "sticker_badge": "Sticker Badge",
}

SDXL_NEGATIVE_PROMPT = (
    "blurry, soft shadow, film haze, gradient, anti-aliased fringe, dithering dots, "
    "neon halo, 3d render, plastic beads, pegboard holes, grid lines, asymmetric deformed eyes, "
    "boxy square jaw, harsh 90-degree sharp chin, angular polygonal face, "
    "washed out gray blacks, chalky pale bleached skin, cream yellow tinted whites, unintended chibi distortion"
)

_PROMPT_STYLE_RULES = {
    "en": {
        "faithful_pixel": (
            "Faithful Perler/fuse-bead craft pixel-art translation: accurately convert exact shapes, lighting depth, "
            "material textures, and fine details into crisp craftable square color blocks while staying true to the source style."
        ),
        "chibi_cute": (
            "Cozy Japanese Chibi fuse-bead pixel sprite (Tamagotchi / indie RPG charm): simplify surface textures into "
            "2-3 cohesive flat color bands per zone with an adorable rounded silhouette while preserving true source hues."
        ),
        "retro_8bit": (
            "Punchy minimalist retro 8-bit console sprite: bold solid color planes (~16-24 colors max), "
            "clean silhouette steps, and zero clutter for small pegboards."
        ),
        "cel_soft": (
            "Clean flat cel-shaded pixel illustration separated strictly by crisp brightness and hue planes without muddy interior ink noise."
        ),
        "sticker_badge": (
            "Centered die-cut fuse-bead keychain charm isolated cleanly inside the frame with a closed smooth silhouette "
            "and accurate surface colors (zero stray single-pixel dust)."
        ),
    },
    "zh": {
        "faithful_pixel": "原图高保真拼豆像素画转绘：准确还原原图造型结构、光影明暗层次与材质色彩，保持原画风与主体特征，呈现适合手工拼豆制作的清晰方格色块。",
        "chibi_cute": "日系 Q 版豆绘像素风：保留真实配色的同时将纹理概括为每区 2-3 阶干净平涂色块，呈现圆润讨喜的手作质感。",
        "retro_8bit": "复古 8-bit 主机硬朗像素风：约 16-24 种高对比纯粹色块，简化细碎纹理以适配小尺寸拼豆网格。",
        "cel_soft": "洁净赛璐珞扁平像素插画：依靠清晰的明度与色相分界区分结构，减少杂乱内部黑线。",
        "sticker_badge": "居中闭合轮廓挂件贴纸像素画：主体完整居中、外缘封闭顺滑、色彩真实，边缘无散落孤立杂点。",
    },
}

_PROMPT_EYE_RULES = {
    "en": {
        "natural_optical": (
            "Conditional Feature Lock: ONLY IF the image depicts people, characters, or animals, faithfully preserve original eye "
            "spacing, gaze angle (including sideways 3/4 glances), lashes, eyelids, and expression details without cartoonish enlargement; "
            "IF the image shows objects, products, food, logos, or landscapes, render structure verbatim with ZERO invented faces or eyes"
        ),
        "sparkling_anime": (
            "Eyes (apply ONLY if eyes/faces exist in reference — ignore for pure objects/landscapes): Symmetrical crisp anime pixel eyes "
            "with solid deep-black (#141414) pupils, distinct iris ring, and crisp matching specular highlight dots in BOTH eyes"
        ),
        "cute_bead_dot": (
            "Eyes (apply ONLY if eyes/faces exist in reference — ignore for pure objects/landscapes): Minimalist symmetrical solid "
            "pure-black (#141414) round bead pupils with zero soft glare or messy lashes"
        ),
    },
    "zh": {
        "natural_optical": (
            "五官判定：若原图含有人物、角色或动物，忠实还原原有的眉眼距离、眼神方向、睫毛与神态轮廓，保持原本透视与大小；"
            "若原图为静物道具、美食、徽标或风景，按实物结构原样描绘，不添加任何多余五官。"
        ),
        "sparkling_anime": (
            "眼部风格（仅当原图有眼睛时生效，静物风景自动忽略）：对称清晰动漫像素眼，深黑瞳孔配清晰虹膜与双眼协调高光点。"
        ),
        "cute_bead_dot": (
            "眼部风格（仅当原图有眼睛时生效，静物风景自动忽略）：极简对称纯黑圆点眼，干净利落。"
        ),
    },
}

_PROMPT_CONTOUR_RULES = {
    "en": {
        "black_1px": "Use crisp continuous single-block dark #1E1E1E stair-stepped outlines around major silhouette boundaries and key seams.",
        "soft_tinted": "Use selective hue-matched darker borders along major silhouettes and feature transitions instead of heavy uniform black boxes.",
        "none": "Lineless pure flat color-block separation with zero dark outline strokes.",
    },
    "zh": {
        "black_1px": "主体与核心分界采用连贯清晰的细黑（#1E1E1E）阶梯轮廓线。",
        "soft_tinted": "边缘采用随区域色相变化的柔和深色边界，避免生硬粗黑框。",
        "none": "无外轮廓黑线，仅靠平涂色块明暗直接分界。",
    },
}


def build_pixel_art_prompt(
    target_w: int = 80,
    target_h: int = 60,
    max_colors: int = 36,
    background_mode: str = "keep",
    preserve_notes: str = "",
    style_preset: str = "faithful_pixel",
    chibi_level: float = 0.0,
    eye_preset: str = "natural_optical",
    contour_mode: str = "soft_tinted",
    bg_strategy: str | None = None,
    custom_prompt: str = "",
    prompt_lang: str = "en",
) -> str:
    """Build a universal, aspect-safe fuse-bead pixel-art prompt with rich natural skin/color fidelity."""
    if custom_prompt and custom_prompt.strip():
        return custom_prompt.strip()

    tw = max(16, min(160, int(target_w)))
    th = max(16, min(160, int(target_h)))
    cap = max(6, min(64, int(max_colors)))
    eff_bg = bg_strategy or ("pure_white" if background_mode == "remove" else "keep_simplified")
    q_lvl = max(0.0, min(1.0, float(chibi_level)))
    lang = "zh" if str(prompt_lang).lower().startswith("zh") else "en"
    notes = preserve_notes.strip()

    if lang == "zh":
        if style_preset == "chibi_cute" and q_lvl >= 0.65:
            prop_rule = (
                "若原图为主角或动物，可温和调整为可爱的二头身 Q 版萌系比例，同时锁定视线朝向与服饰佩饰、纹理标记等细节；"
                "若为静物、美食、徽标或风景，保持实物结构做圆润化像素概括，不添加多余五官。"
            )
        elif q_lvl >= 0.35:
            prop_rule = "严格保持原图构图长宽比（不裁切或压成正方形）、裁切范围、朝向角度与文字徽标，仅将外围轮廓柔和为适合拼豆的顺滑像素折线。"
        else:
            prop_rule = (
                "严格保持参考图原始画幅长宽比与完整构图视野（竖图保持竖版、横图保持横版，禁止裁切或压成正方形），"
                "忠实还原拍摄视角、姿态神态、物体朝向与文字徽标，写实人像保持自然比例（不转为 Q 版风格，不添画多余刘海）。"
            )

        if style_preset == "sticker_badge" or eff_bg == "pure_white":
            bg_rule = "移除复杂背景，替换为纯净平涂纯白底（#FFFFFF），不要圆形底座或投影灰底。"
        elif eff_bg == "pastel_backdrop":
            bg_rule = "将背景替换为均匀干净的暖奶油纯色底（#F5EFE6）。"
        else:
            bg_rule = "保留原图背景空间关系并概括为 2-4 层干净平涂色块，去除写真噪点与散景虚化。"

        style_rule = _PROMPT_STYLE_RULES["zh"].get(style_preset, _PROMPT_STYLE_RULES["zh"]["faithful_pixel"])
        eye_rule = _PROMPT_EYE_RULES["zh"].get(eye_preset, _PROMPT_EYE_RULES["zh"]["natural_optical"])
        contour_rule = _PROMPT_CONTOUR_RULES["zh"].get(contour_mode, _PROMPT_CONTOUR_RULES["zh"]["soft_tinted"])
        extra = f"\n6. 重点保留细节（造型、配色与清晰可读字样）：{notes}。" if notes else ""
        return (
            f"将参考图重绘为适合制作手工拼豆图纸的纯平面数字方格像素画，画布密度约 {tw}×{th} 格"
            f"（严格保持原图原始画面长宽比与构图视野，单个色彩单元为等宽等高的正方形纯色块，最多约 {cap} 种颜色）。\n"
            f"1. 画风与结构：{style_rule} {prop_rule} 轮廓几何：面部、曲面弧线采用顺滑阶梯像素弧过渡，"
            f"建筑、边框、道具直线与文字保持笔直利落。\n"
            f"2. 色彩还原与健康肉感：真实保留原图冷暖光线与丰富的自然色感——含有人物或肌肤时必须保留红润自然的暖蜜桃肉感与颊部颈肩暖阴影层次"
            f"（严禁漂白成惨白、粉灰或寡淡冷白，也不过饱和发橙）；米白/奶油衣料维持原有温暖质感，亮白高光保持干净，深黑阴影保持纯粹深黑不发灰，"
            f"清晰保留图案与字样。每个像素格仅填一种纯平涂色，边缘锐利、无抗锯齿半透明羽化、无灰雾、无像素抖动噪点。\n"
            f"3. 五官与轮廓：{eye_rule} {contour_rule}\n"
            f"4. 背景处理：{bg_rule}\n"
            f"5. 画面纯净度：仅输出纯净平面数字色块图——不要物理网格线、不要底板柱点颗粒、不要立体塑料反光。{extra}"
        )

    if style_preset == "chibi_cute" and q_lvl >= 0.65:
        prop_rule = (
            "If the subject depicts people, anime characters, or animals, restyle into adorable 2-head Chibi proportions with plump smoothly rounded "
            "cheeks while strictly locking original aspect ratio, gaze, pose angle, and asymmetrical details (hairlines, scars, emblems, accessories); "
            "if the subject is an object, food, logo, or scenery, keep its true structure as a cozy rounded icon WITHOUT inventing faces."
        )
    elif q_lvl >= 0.35:
        prop_rule = (
            "Strictly preserve the original framing aspect ratio (keep vertical portraits vertical and wide scenes wide — never crop into a square), "
            "pose, orientation, markings layout, and text; gently round organic outer contours into bead-friendly curves without squashing."
        )
    else:
        prop_rule = (
            "Strictly preserve the reference's full uncropped composition and original width:height aspect ratio "
            "(keep vertical portraits vertical and wide shots wide — NEVER crop or squeeze into a square canvas), viewing angle, pose, head tilt, "
            "facial likeness, anatomical/object proportions, orientation, surface emblems, and text — do NOT turn realistic people into chibi/anime dolls or invent cartoon bangs."
        )

    if style_preset == "sticker_badge" or eff_bg == "pure_white":
        bg_rule = (
            "Remove complex background completely onto a pure solid flat #FFFFFF white backdrop "
            "(no circle frame, no floor gradient, no cast shadow)."
        )
    elif eff_bg == "pastel_backdrop":
        bg_rule = "Replace complex background with a uniform solid flat warm cream #F5EFE6 backdrop."
    else:
        bg_rule = "Keep original background layout simplified into 2-4 clean flat color planes with zero photographic noise."

    style_rule = _PROMPT_STYLE_RULES["en"].get(style_preset, _PROMPT_STYLE_RULES["en"]["faithful_pixel"])
    eye_rule = _PROMPT_EYE_RULES["en"].get(eye_preset, _PROMPT_EYE_RULES["en"]["natural_optical"])
    contour_rule = _PROMPT_CONTOUR_RULES["en"].get(contour_mode, _PROMPT_CONTOUR_RULES["en"]["soft_tinted"])
    extra = f"\n5. Preserve strictly (shape, color & clean readable glyphs without tint bleed): {notes}." if notes else ""
    return (
        f"Transform this reference image into clean, craft-ready PERLER / FUSE BEAD STYLE PIXEL ART at "
        f"~{tw}x{th} bead-grid density (uniform square color tiles while strictly maintaining the source image's exact original width:height aspect ratio and full framing — NEVER crop or force a square canvas).\n"
        f"1. Style, Geometry & Identity Lock: {style_rule} {prop_rule} "
        f"Organic Curve Rule: trace curved biological contours cleanly as gradual multi-step diagonal pixel arcs "
        f"(e.g. 3-2-1-1-2-3 steps, NEVER boxy 90-degree corners), while keeping straight architectural, prop, and text edges crisp and aligned.\n"
        f"2. True Color Depth & Healthy Lifelike Skin Warmth (~{cap} solid shades max): Reproduce authentic color temperature, contrast, and tonal richness from the source — "
        f"when portraits appear, preserve rich healthy peachy-warm skin undertones, lifelike blush depth, and soft warm neck/shoulder shadow transitions "
        f"(NEVER bleach healthy skin into chalky pale white, drained pink-gray, or cold lavender, and avoid harsh orange saturation). Keep cream/ivory garments true to their warm sheen, "
        f"bright whites crisp clean (#F7F7F7-#FFFFFF), and deep blacks/hair/ink true jet-black (#060606-#121212, NEVER washed gray). Preserve markings, accessories & text crisply. "
        f"Each grid cell is one uniform solid flat color — NO blur, NO anti-aliasing fringe, NO film haze, NO dithering dots, NO neon glow halos.\n"
        f"3. Subject Features & Contours: {eye_rule}. {contour_rule}\n"
        f"4. Backdrop: {bg_rule}\n"
        f"Strict Output Rule: Flat digital square-pixel artwork ONLY — NO visible grid lines, NO pegboard pegs, "
        f"NO circular bead holes, NO 3D plastic sheen.{extra}"
    )


def build_sdxl_pixel_prompt(
    subject_hint: str = "",
    max_colors: int = 24,
    style_preset: str = "faithful_pixel",
    eye_preset: str = "natural_optical",
    contour_mode: str = "soft_tinted",
    bg_strategy: str = "keep_simplified",
) -> str:
    """Build a CLIP-budgeted (<= 75 tokens) compact prompt for SDXL / FLUX workflows."""
    cap = max(6, min(64, int(max_colors)))
    style_tag = {
        "chibi_cute": "pixel art, cute chibi kawaii sprite, plump round cheeks",
        "faithful_pixel": "pixel art, faithful craft bead sprite mosaic, exact proportions, solid flat colors",
        "retro_8bit": "pixel art, crisp 8-bit icon sprite, smooth curved pixel arcs",
        "cel_soft": "pixel art, clean flat cel pixel illustration, crisp color planes",
        "sticker_badge": "pixel art, isolated charm sticker sprite, clean closed silhouette",
    }.get(style_preset, "pixel art, faithful craft bead sprite mosaic, solid flat colors")
    eye_tag = {
        "sparkling_anime": "symmetrical dark pupils with crisp specular catchlight dot",
        "natural_optical": "",
        "cute_bead_dot": "minimalist round black bead eyes",
    }.get(eye_preset, "")
    outline_tag = {
        "black_1px": "bold #1E1E1E pixel outline",
        "soft_tinted": "clean hue-matched contour",
        "none": "lineless flat color blocks",
    }.get(contour_mode, "clean contour")
    bg_tag = (
        "pure #FFFFFF solid white backdrop"
        if (style_preset == "sticker_badge" or bg_strategy == "pure_white")
        else ("solid cream #F5EFE6 backdrop" if bg_strategy == "pastel_backdrop" else "simplified flat scene")
    )
    parts: list[str] = [style_tag]
    if subject_hint and subject_hint.strip():
        parts.append(" ".join(subject_hint.strip().split())[:120])
    parts.extend([eye_tag, outline_tag, bg_tag, f"{cap} flat colors, no haze, no gradient"])
    joined = ", ".join(p for p in parts if p)
    words = joined.split()
    return " ".join(words[:62]) if len(words) > 62 else joined


def summarize_prompt_tag(
    target_w: int = 80,
    target_h: int = 60,
    max_colors: int = 36,
    style_preset: str = "faithful_pixel",
    bg_strategy: str = "keep_simplified",
    prompt_lang: str = "zh",
) -> str:
    """Return a concise localized label describing active prompt controls."""
    is_en = str(prompt_lang).lower().startswith("en")
    if is_en:
        s_lbl = STYLE_LABELS_EN.get(style_preset, "Bead Prompt")
        bg_lbl = {"pure_white": "Pure White BG", "pastel_backdrop": "Cream BG"}.get(bg_strategy, "Simplified BG")
        return f"{s_lbl} · {int(target_w)}×{int(target_h)} · {int(max_colors)} colors · {bg_lbl}"
    s_lbl = STYLE_LABELS.get(style_preset, "拼豆提示词")
    bg_lbl = {"pure_white": "纯白底", "pastel_backdrop": "奶油底"}.get(bg_strategy, "简化背景")
    return f"{s_lbl} · {int(target_w)}×{int(target_h)} · {int(max_colors)}色 · {bg_lbl}"
