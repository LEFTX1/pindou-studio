# -*- coding: utf-8 -*-
"""
AI Pixel-Art Redraw helper (`ai_redraw`):
1. Builds calibrated bead-scale pixel-art prompts tailored to aspect ratio, style, and preserved features;
2. Optionally invokes user-supplied OpenAI-compatible `/images/edits` endpoints (never storing keys in repo).
"""

from __future__ import annotations

import base64
import io
import json
from typing import Any
import urllib.error
import urllib.request

from PIL import Image


def build_pixel_art_prompt(
    target_w: int = 80,
    target_h: int = 60,
    max_colors: int = 20,
    background_mode: str = "keep",
    preserve_notes: str = "",
) -> str:
    """Build a crisp flat-square-block Perler-bead pixel-art redraw prompt calibrated for MARD alignment."""
    tw = max(16, min(160, int(target_w)))
    th = max(16, min(160, int(target_h)))
    cap = max(8, min(32, int(max_colors)))
    bg_rule = (
        "Remove cluttered background and place the subject on a pure solid #FFFFFF white backdrop "
        "(no outer sticker circle)."
        if background_mode == "remove"
        else "Keep the original scene, framing, and background props cleanly simplified into cohesive flat color regions."
    )
    extra = f" Extra details to preserve faithfully: {preserve_notes.strip()}." if preserve_notes.strip() else ""
    return (
        f"Transform this exact photo into a clean, hand-crafted PERLER BEAD / FUSE BEAD STYLE PIXEL ART at "
        f"chunky ~{tw}x{th} square-pixel block resolution, keeping 100% of the original composition, pose, "
        f"proportions, and facial expression.\n"
        f"1. Crisp uniform square pixel blocks ONLY — every block a solid flat color with razor-sharp 90-degree edges, "
        f"NO anti-aliasing, NO blur, NO gradients inside blocks, NO thin 1px hair lines.\n"
        f"2. Harmonious limited palette (~{cap} colors max): pure luminous highlights, 2-3 clean cel-shading bands, "
        f"expressive dark eyes with sharp 1-block white specular catchlights, and crisp 1-block dark stair-stepped "
        f"contours along major object boundaries.\n"
        f"3. {bg_rule}{extra}\n"
        f"4. Surface: pure flat square color blocks ONLY — NO visible grid lines, NO pegboard pegs, "
        f"NO circular bead holes, NO 3D plastic beads."
    )


def _encode_png_bytes(img: Image.Image, max_side: int = 1024) -> bytes:
    """Encode PIL Image as bounded RGB/RGBA PNG bytes for image-edit API upload."""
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


def call_openai_compatible_edit(
    img: Image.Image,
    prompt: str,
    api_key: str,
    base_url: str = "https://api.openai.com/v1",
    model: str = "gpt-image-1",
    timeout_sec: int = 90,
) -> Image.Image:
    """
    Call an OpenAI-compatible `/images/edits` multipart endpoint with user-supplied credentials.
    Raises RuntimeError with a clear message if the remote endpoint fails.
    """
    clean_key = (api_key or "").strip()
    if not clean_key:
        raise ValueError("请先提供有效的 API Key，或复制下方调优提示词后上传 AI 生成的像素图。")

    clean_base = (base_url or "https://api.openai.com/v1").strip().rstrip("/")
    url = f"{clean_base}/images/edits"
    png_bytes = _encode_png_bytes(img)
    size_str = _closest_api_size(*img.size)

    boundary = "----PindouStudioBoundary7e9a3c"
    parts: list[bytes] = []

    def add_field(name: str, val: str) -> None:
        parts.append(
            f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="{name}"\r\n\r\n'
            f"{val}\r\n".encode("utf-8")
        )

    add_field("model", model.strip() or "gpt-image-1")
    add_field("prompt", prompt)
    add_field("size", size_str)
    add_field("n", "1")
    parts.append(
        f"--{boundary}\r\n"
        f'Content-Disposition: form-data; name="image"; filename="source.png"\r\n'
        f"Content-Type: image/png\r\n\r\n".encode("utf-8")
        + png_bytes
        + b"\r\n"
    )
    parts.append(f"--{boundary}--\r\n".encode("utf-8"))
    body = b"".join(parts)

    req = urllib.request.Request(
        url,
        data=body,
        method="POST",
        headers={
            "Authorization": f"Bearer {clean_key}",
            "Content-Type": f"multipart/form-data; boundary={boundary}",
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=timeout_sec) as resp:
            payload: dict[str, Any] = json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as exc:
        detail = exc.read().decode("utf-8", errors="replace")[:320]
        raise RuntimeError(f"AI 图像接口返回 HTTP {exc.code}: {detail}") from exc
    except Exception as exc:
        raise RuntimeError(f"请求 AI 图像接口失败: {exc}") from exc

    data_list = payload.get("data") or []
    if not data_list:
        raise RuntimeError("AI 接口返回成功但未包含图像数据")
    first = data_list[0]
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
