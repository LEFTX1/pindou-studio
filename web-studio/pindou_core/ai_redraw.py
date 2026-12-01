# -*- coding: utf-8 -*-
"""
Multi-Protocol AI Pixel-Art Redraw Helper (`ai_redraw`):
1. Builds calibrated bead-scale pixel-art prompts with style, chibi factor, eyes, contours & backdrop dials;
2. Calls user-chosen protocol (`gemini_native`, `openai_images_edit`, `openai_chat_image`, `managed_cloud`)
   without storing any secrets on disk.
"""

from __future__ import annotations

import base64
import io
import json
import re
from typing import Any
import urllib.error
import urllib.request

from PIL import Image

STYLE_LABELS = {
    "chibi_cute": "Q版萌化",
    "faithful_pixel": "写实忠实像素",
    "retro_8bit": "复古 8-bit 硬朗",
    "cel_soft": "扁平赛璐珞",
    "sticker_badge": "白底挂件贴纸",
}


def build_pixel_art_prompt(
    target_w: int = 80,
    target_h: int = 60,
    max_colors: int = 20,
    background_mode: str = "keep",
    preserve_notes: str = "",
    style_preset: str = "chibi_cute",
    chibi_level: float = 0.45,
    eye_preset: str = "sparkling_anime",
    contour_mode: str = "soft_tinted",
    bg_strategy: str | None = None,
    custom_prompt: str = "",
) -> str:
    """Build a crisp flat-square-block Perler-bead pixel-art redraw prompt calibrated for MARD alignment."""
    if custom_prompt and custom_prompt.strip():
        return custom_prompt.strip()

    tw = max(16, min(160, int(target_w)))
    th = max(16, min(160, int(target_h)))
    cap = max(6, min(48, int(max_colors)))
    eff_bg = bg_strategy or ("pure_white" if background_mode == "remove" else "keep_simplified")
    q_lvl = max(0.0, min(1.0, float(chibi_level)))

    if style_preset == "chibi_cute" and q_lvl >= 0.65:
        prop_rule = (
            "Restyle into adorable cute 2-head Chibi mascot proportions with softly rounded cheeks and "
            "larger expressive head while keeping recognizable markings and colors."
        )
    elif q_lvl >= 0.35:
        prop_rule = (
            "Keep the recognizable pose and silhouette, slightly endearing and rounding facial proportions "
            "into charming pixel-art appeal."
        )
    else:
        prop_rule = (
            "Preserve 100% of the exact original composition, camera angle, proportions, markings, and text/signs if present."
        )

    style_rules = {
        "chibi_cute": "Clean cozy Japanese Chibi fuse-bead pixel art aesthetic with harmonious joyful tones.",
        "faithful_pixel": "Faithful photo-to-pixel-art illustration with clean 2-3 band cel shading.",
        "retro_8bit": "Crisp retro 16-bit / 8-bit console sprite aesthetic with punchy high-contrast flat planes.",
        "cel_soft": "Clean soft-toned anime cel pixel art with smooth stepped color regions.",
        "sticker_badge": "Compact die-cut charm badge pixel art isolated cleanly for physical fuse-bead keychains.",
    }
    eye_rules = {
        "sparkling_anime": "Expressive dark anime pixel eyes with sharp 1-block pure-white corneal catchlights",
        "natural_optical": "Keep natural iris tint and subtle life-like glint faithful to the subject",
        "cute_bead_dot": "Clean minimalist round pure-black bead eyes without clutter",
    }
    contour_rules = {
        "black_1px": "Use crisp continuous 1-block dark #1E1E1E stair-stepped outlines around the main silhouette and key facial features.",
        "soft_tinted": "Use selective hue-matched darker borders along major silhouettes instead of heavy harsh black outlines.",
        "none": "Lineless pure flat color-block separation with zero dark outline strokes.",
    }

    if style_preset == "sticker_badge" or eff_bg == "pure_white":
        bg_rule = "Remove cluttered background onto a pure solid flat #FFFFFF white backdrop (no circle frame, no shadow)."
    elif eff_bg == "pastel_backdrop":
        bg_rule = "Replace cluttered background with a uniform solid flat warm cream #F5EFE6 backdrop."
    else:
        bg_rule = "Keep the original scene framing and props cleanly simplified into 2-4 cohesive flat color planes without photographic texture."

    notes = preserve_notes.strip()
    extra = f"\n5. Preserve specifically: {notes}." if notes else ""
    return (
        f"Transform this reference photo into hand-crafted PERLER / FUSE BEAD STYLE PIXEL ART at "
        f"chunky ~{tw}x{th} uniform square-pixel block resolution.\n"
        f"1. Style & Proportions: {style_rules.get(style_preset, style_rules['chibi_cute'])} {prop_rule}\n"
        f"2. Crisp Blocks & Palette (~{cap} colors max): Every logical cell MUST be a uniform solid flat square color block "
        f"with sharp 90-degree edges — NO anti-aliasing, NO blur, NO gradients inside blocks.\n"
        f"3. Eyes & Contours: {eye_rules.get(eye_preset, eye_rules['sparkling_anime'])}. "
        f"{contour_rules.get(contour_mode, contour_rules['soft_tinted'])}\n"
        f"4. Backdrop: {bg_rule}\n"
        f"Strict Output Rule: Flat digital square-pixel artwork ONLY — NO visible grid lines, NO pegboard pegs, "
        f"NO circular bead holes, NO 3D plastic sheen.{extra}"
    )


def summarize_prompt_tag(
    target_w: int = 80,
    target_h: int = 60,
    max_colors: int = 20,
    style_preset: str = "chibi_cute",
    bg_strategy: str = "keep_simplified",
) -> str:
    """Return a concise localized label describing active prompt freedom controls."""
    s_lbl = STYLE_LABELS.get(style_preset, "像素重绘")
    bg_lbl = {"pure_white": "纯白底", "pastel_backdrop": "奶油底"}.get(bg_strategy, "简化背景")
    return f"{s_lbl} · {int(target_w)}×{int(target_h)} · {int(max_colors)}色 · {bg_lbl}"


def _encode_png_bytes(img: Image.Image, max_side: int = 1024) -> bytes:
    work = img.convert("RGBA")
    if max(work.size) > max_side:
        scale = max_side / float(max(work.size))
        work = work.resize(
            (max(1, int(round(work.width * scale))), max(1, int(round(work.height * scale)))),
            Image.Resampling.LANCZOS,
        )
    buf = io.BytesIO()
    work.save(buf, format="PNG")
    return buf.getvalue()


def _closest_api_size(w: int, h: int) -> str:
    ratio = w / float(max(1, h))
    if ratio >= 1.2:
        return "1536x1024"
    if ratio <= 0.83:
        return "1024x1536"
    return "1024x1024"


def _extract_data_or_url(text: str, timeout_sec: int = 45) -> bytes | None:
    if not text:
        return None
    m = re.search(r"data:image/[a-zA-Z0-9.+-]+;base64,([A-Za-z0-9+/=\r\n]+)", text)
    if m:
        return base64.b64decode(m.group(1).replace("\r", "").replace("\n", ""))
    u = re.search(r"!\[[^]]*]\((https?://[^)\s]+)\)", text) or re.search(
        r"(https?://[^\s)\"']+\.(?:png|jpe?g|webp)[^\s)\"']*)", text, flags=re.IGNORECASE
    )
    if u:
        with urllib.request.urlopen(u.group(1), timeout=timeout_sec) as resp:
            return resp.read()
    return None


def _post_json(url: str, payload: dict[str, Any], headers: dict[str, str], timeout_sec: int) -> dict[str, Any]:
    body = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=body,
        method="POST",
        headers={"Content-Type": "application/json; charset=utf-8", **headers},
    )
    try:
        with urllib.request.urlopen(req, timeout=timeout_sec) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        detail = exc.read().decode("utf-8", errors="replace")[:320]
        raise RuntimeError(f"AI 接口返回 HTTP {exc.code}: {detail}") from exc
    except Exception as exc:
        raise RuntimeError(f"请求 AI 接口失败: {exc}") from exc


def call_gemini_native_edit(
    img: Image.Image,
    prompt: str,
    api_key: str,
    base_url: str = "https://generativelanguage.googleapis.com/v1beta",
    model: str = "gemini-2.5-flash-image",
    timeout_sec: int = 110,
) -> Image.Image:
    clean_base = (base_url or "https://generativelanguage.googleapis.com/v1beta").strip().rstrip("/")
    clean_model = (model or "gemini-2.5-flash-image").strip().removeprefix("models/")
    b64_in = base64.b64encode(_encode_png_bytes(img)).decode("ascii")
    payload = {
        "contents": [
            {
                "role": "user",
                "parts": [
                    {"text": prompt},
                    {"inlineData": {"mimeType": "image/png", "data": b64_in}},
                ],
            }
        ],
        "generationConfig": {"responseModalities": ["TEXT", "IMAGE"]},
    }
    data = _post_json(
        f"{clean_base}/models/{clean_model}:generateContent",
        payload,
        {"x-goog-api-key": api_key.strip()},
        timeout_sec,
    )
    for cand in data.get("candidates") or []:
        parts = (cand.get("content") or {}).get("parts") or []
        for part in parts:
            inline = part.get("inlineData") or part.get("inline_data")
            if inline and inline.get("data"):
                raw = base64.b64decode(inline["data"])
                out = Image.open(io.BytesIO(raw))
                out.load()
                return out
            raw_txt = _extract_data_or_url(part.get("text") or "", timeout_sec)
            if raw_txt:
                out = Image.open(io.BytesIO(raw_txt))
                out.load()
                return out
    raise RuntimeError("Gemini 返回成功但未包含图像数据，请检查所选模型是否支持生图")


def call_openai_compatible_edit(
    img: Image.Image,
    prompt: str,
    api_key: str,
    base_url: str = "https://api.openai.com/v1",
    model: str = "gpt-image-1",
    timeout_sec: int = 110,
) -> Image.Image:
    clean_key = (api_key or "").strip()
    if not clean_key:
        raise ValueError("请先提供有效的 API Key，或复制标定提示词后上传 AI 生成的像素图。")
    clean_base = (base_url or "https://api.openai.com/v1").strip().rstrip("/")
    png_bytes = _encode_png_bytes(img)
    size_str = _closest_api_size(*img.size)
    boundary = "----PindouStudioBoundary7e9a3c"
    parts: list[bytes] = []

    def add_field(name: str, val: str) -> None:
        parts.append(f"--{boundary}\r\nContent-Disposition: form-data; name=\"{name}\"\r\n\r\n{val}\r\n".encode("utf-8"))

    add_field("model", model.strip() or "gpt-image-1")
    add_field("prompt", prompt)
    add_field("size", size_str)
    add_field("n", "1")
    parts.append(
        f"--{boundary}\r\nContent-Disposition: form-data; name=\"image\"; filename=\"source.png\"\r\n"
        f"Content-Type: image/png\r\n\r\n".encode("utf-8") + png_bytes + b"\r\n--{boundary}--\r\n".replace(b"{boundary}", boundary.encode("utf-8"))
    )
    req = urllib.request.Request(
        f"{clean_base}/images/edits",
        data=b"".join(parts),
        method="POST",
        headers={"Authorization": f"Bearer {clean_key}", "Content-Type": f"multipart/form-data; boundary={boundary}"},
    )
    try:
        with urllib.request.urlopen(req, timeout=timeout_sec) as resp:
            payload: dict[str, Any] = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        detail = exc.read().decode("utf-8", errors="replace")[:320]
        raise RuntimeError(f"AI 图像接口返回 HTTP {exc.code}: {detail}") from exc
    except Exception as exc:
        raise RuntimeError(f"请求 AI 图像接口失败: {exc}") from exc

    first = (payload.get("data") or [{}])[0]
    if first.get("b64_json"):
        raw_out = base64.b64decode(first["b64_json"])
    elif first.get("url"):
        with urllib.request.urlopen(first["url"], timeout=timeout_sec) as img_resp:
            raw_out = img_resp.read()
    else:
        raise RuntimeError("AI 返回结果缺少 b64_json 或 url 字段")
    out_img = Image.open(io.BytesIO(raw_out))
    out_img.load()
    return out_img


def call_openai_chat_image_edit(
    img: Image.Image,
    prompt: str,
    api_key: str,
    base_url: str = "https://api.openai.com/v1",
    model: str = "gemini-2.5-flash-image",
    timeout_sec: int = 110,
) -> Image.Image:
    clean_base = (base_url or "https://api.openai.com/v1").strip().rstrip("/")
    b64_in = base64.b64encode(_encode_png_bytes(img)).decode("ascii")
    payload = {
        "model": (model or "gemini-2.5-flash-image").strip(),
        "messages": [
            {
                "role": "user",
                "content": [
                    {"type": "text", "text": prompt},
                    {"type": "image_url", "image_url": {"url": f"data:image/png;base64,{b64_in}"}},
                ],
            }
        ],
        "max_tokens": 4096,
    }
    data = _post_json(
        f"{clean_base}/chat/completions",
        payload,
        {"Authorization": f"Bearer {api_key.strip()}"},
        timeout_sec,
    )
    for choice in data.get("choices") or []:
        msg = choice.get("message") or {}
        for im_item in msg.get("images") or []:
            u = (im_item.get("image_url") or {}).get("url") or im_item.get("url") or ""
            raw = _extract_data_or_url(u, timeout_sec)
            if raw:
                out = Image.open(io.BytesIO(raw))
                out.load()
                return out
        content = msg.get("content")
        texts = [content] if isinstance(content, str) else [
            (p.get("image_url") or {}).get("url") or p.get("text") or ""
            for p in (content or [])
            if isinstance(p, dict)
        ]
        for txt in texts:
            raw = _extract_data_or_url(txt, timeout_sec)
            if raw:
                out = Image.open(io.BytesIO(raw))
                out.load()
                return out
    raise RuntimeError("Chat 中转接口返回中未找到生成图片数据")


def call_managed_cloud_edit(
    img: Image.Image,
    prompt: str,
    token: str,
    base_url: str,
    model: str = "pindou-pixel-pro",
    timeout_sec: int = 110,
) -> Image.Image:
    clean_base = (base_url or "").strip().rstrip("/")
    if not clean_base:
        raise ValueError("请填写托管云端网关 Base URL")
    b64_in = base64.b64encode(_encode_png_bytes(img)).decode("ascii")
    data = _post_json(
        f"{clean_base}/pindou/redraw",
        {"model": model, "prompt": prompt, "image_b64": b64_in},
        {"Authorization": f"Bearer {token.strip()}"},
        timeout_sec,
    )
    if data.get("image_b64"):
        raw = base64.b64decode(data["image_b64"])
    else:
        raw = _extract_data_or_url(data.get("image_url") or "", timeout_sec)
    if not raw:
        raise RuntimeError("托管网关未返回 image_b64 或 image_url")
    out = Image.open(io.BytesIO(raw))
    out.load()
    return out


def call_ai_redraw(
    img: Image.Image,
    prompt: str,
    api_key: str,
    protocol: str = "gemini_native",
    base_url: str = "",
    model: str = "",
    timeout_sec: int = 110,
) -> Image.Image:
    """Unified multi-protocol dispatcher for AI pixel-art redraw."""
    clean_key = (api_key or "").strip()
    if not clean_key:
        raise ValueError("请先提供有效的 API Key / 授权码，或复制标定提示词后上传 AI 生成图。")
    proto = (protocol or "gemini_native").strip().lower()
    if proto == "gemini_native":
        return call_gemini_native_edit(img, prompt, clean_key, base_url or "https://generativelanguage.googleapis.com/v1beta", model or "gemini-2.5-flash-image", timeout_sec)
    if proto == "openai_chat_image":
        return call_openai_chat_image_edit(img, prompt, clean_key, base_url or "https://api.openai.com/v1", model or "gemini-2.5-flash-image", timeout_sec)
    if proto == "managed_cloud":
        return call_managed_cloud_edit(img, prompt, clean_key, base_url, model or "pindou-pixel-pro", timeout_sec)
    return call_openai_compatible_edit(img, prompt, clean_key, base_url or "https://api.openai.com/v1", model or "gpt-image-1", timeout_sec)
