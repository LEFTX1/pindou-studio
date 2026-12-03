# -*- coding: utf-8 -*-
"""
AI Pixel Studio routes:
Pixel-grid auto-detection, prompt compilation, and Stage-2 lossless realignment.
"""

from __future__ import annotations

import base64
import io
from typing import Any

from fastapi import APIRouter, File, Form, HTTPException, UploadFile
from fastapi.concurrency import run_in_threadpool
from fastapi.responses import JSONResponse
import numpy as np
from PIL import Image, UnidentifiedImageError

from pindou_core import (
    DEFAULT_BEAD_MM,
    DEFAULT_BOARD_SIZE,
    DEFAULT_BRAND,
    SDXL_NEGATIVE_PROMPT,
    align_pixel_art_to_grid,
    build_pixel_art_prompt,
    build_sdxl_pixel_prompt,
    compute_bom,
    detect_pixel_art_grid,
    summarize_prompt_tag,
)

router = APIRouter(tags=["ai"])


@router.post("/api/detect-pixel-grid")
async def api_detect_pixel_grid(
    file: UploadFile = File(...),
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(36),
    remove_bg: bool = Form(False),
) -> JSONResponse:
    raw = await file.read()
    if not raw or len(raw) > 25 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 25MB 以内的有效图片")
    try:
        img = Image.open(io.BytesIO(raw)).convert("RGB")
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法识别图片格式: {exc}") from exc

    det = await run_in_threadpool(detect_pixel_art_grid, np.array(img))
    prompt = build_pixel_art_prompt(
        target_w=target_w,
        target_h=target_h,
        max_colors=max_colors,
        background_mode="remove" if remove_bg else "keep",
    )
    return JSONResponse({**det, "suggested_prompt": prompt})


@router.post("/api/ai-prompt")
def api_ai_prompt(
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(36),
    style_preset: str = Form("faithful_pixel"),
    chibi_level: float = Form(0.0),
    eye_preset: str = Form("natural_optical"),
    contour_mode: str = Form("soft_tinted"),
    bg_strategy: str = Form("keep_simplified"),
    preserve_notes: str = Form(""),
    custom_prompt: str = Form(""),
    prompt_lang: str = Form("en"),
) -> JSONResponse:
    shared_kwargs = dict(
        target_w=target_w,
        target_h=target_h,
        max_colors=max_colors,
        preserve_notes=preserve_notes,
        style_preset=style_preset,
        chibi_level=chibi_level,
        eye_preset=eye_preset,
        contour_mode=contour_mode,
        bg_strategy=bg_strategy,
        custom_prompt=custom_prompt,
    )
    prompt = build_pixel_art_prompt(prompt_lang=prompt_lang, **shared_kwargs)
    prompt_zh = build_pixel_art_prompt(prompt_lang="zh", **shared_kwargs)
    prompt_en = build_pixel_art_prompt(prompt_lang="en", **shared_kwargs)
    summary = summarize_prompt_tag(
        target_w=target_w,
        target_h=target_h,
        max_colors=max_colors,
        style_preset=style_preset,
        bg_strategy=bg_strategy,
        prompt_lang=prompt_lang,
    )
    sdxl_prompt = build_sdxl_pixel_prompt(
        subject_hint=preserve_notes,
        max_colors=max_colors,
        style_preset=style_preset,
        eye_preset=eye_preset,
        contour_mode=contour_mode,
        bg_strategy=bg_strategy,
    )
    return JSONResponse(
        {
            "prompt": prompt,
            "prompt_zh": prompt_zh,
            "prompt_en": prompt_en,
            "summary": summary,
            "sdxl_prompt": sdxl_prompt,
            "negative_prompt": SDXL_NEGATIVE_PROMPT,
        }
    )


@router.post("/api/realign-pixel-art")
async def api_realign_pixel_art(
    ai_image_data_url: str = Form(""),
    file: UploadFile | None = File(None),
    name: str = Form("AI像素精绘"),
    use_native_grid: bool = Form(True),
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(36),
    denoise_level: int = Form(0),
    suppress_green_cast: bool = Form(True),
    remove_bg: bool = Form(False),
    add_outline: bool = Form(False),
    brand: str = Form(DEFAULT_BRAND),
    bead_mm: float = Form(DEFAULT_BEAD_MM),
    board_size: int = Form(DEFAULT_BOARD_SIZE),
) -> JSONResponse:
    raw: bytes | None = None
    if file is not None:
        raw = await file.read()
    elif ai_image_data_url.strip():
        payload_b64 = ai_image_data_url.split(",", 1)[-1].strip()
        try:
            raw = base64.b64decode(payload_b64)
        except Exception as exc:
            raise HTTPException(status_code=400, detail=f"无效的 Base64 图像数据: {exc}") from exc
    if not raw:
        raise HTTPException(status_code=400, detail="请提供待重新入格的 AI 像素图片或数据")

    try:
        img = Image.open(io.BytesIO(raw))
        img.load()
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法解码图片: {exc}") from exc

    def _realign_sync() -> dict[str, Any]:
        res = align_pixel_art_to_grid(
            img,
            target_w=None if use_native_grid else target_w,
            target_h=None if use_native_grid else target_h,
            max_colors=max_colors,
            suppress_green_cast=suppress_green_cast,
            remove_bg=remove_bg,
            add_outline=add_outline,
            denoise_level=denoise_level,
            brand=brand,
        )
        bom = compute_bom(res["grid"], brand=brand, bead_mm=bead_mm, board_size=board_size)
        return {
            "status": "ok",
            "name": f"{name}_{res['width']}x{res['height']}",
            "width": res["width"],
            "height": res["height"],
            "mode": res["mode"],
            "grid": res["grid"],
            "bom": bom,
            "physical": bom["physical"],
            "detection": res["detection"],
        }

    return JSONResponse(await run_in_threadpool(_realign_sync))
