# -*- coding: utf-8 -*-
"""
豆绘工坊（Pindou Studio）本地交互式拼豆工坊后端服务。
统一采用国内 2.6mm 融合豆 + MARD 221 主基准 + 五大品牌（MARD / COCO / 漫漫 / 盼盼 / 咪小窝）对照。
"""

from __future__ import annotations

import base64
from functools import lru_cache
import io
from pathlib import Path
from typing import Any
import urllib.parse

from fastapi import FastAPI, File, Form, HTTPException, UploadFile
from fastapi.responses import FileResponse, JSONResponse, Response
from fastapi.staticfiles import StaticFiles
import numpy as np
from PIL import Image, UnidentifiedImageError
from pydantic import BaseModel, Field

from pindou_core import (
    BEAD_SPECS,
    BOARD_PRESETS,
    DEFAULT_BEAD_MM,
    DEFAULT_BOARD_SIZE,
    DEFAULT_BRAND,
    DOMESTIC_BRANDS,
    PROJECT_ROOT,
    align_pixel_art_to_grid,
    build_pixel_art_prompt,
    call_ai_redraw,
    call_openai_compatible_edit,
    compute_bom,
    convert_image,
    detect_pixel_art_grid,
    export_bom_csv_bytes,
    load_pindou_json,
    load_standard_palette,
    render_baked_preview_jpg,
    render_brand_sheet_png,
    save_pindou_json,
    summarize_prompt_tag,
)

APP_DIR = Path(__file__).resolve().parent
STATIC_DIR = APP_DIR / "static"
REPO_ROOT = PROJECT_ROOT.parent
_LOCAL_GALLERY = REPO_ROOT / "猫咪拼豆图纸汇总"
_ANDROID_SAMPLES = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets" / "samples"
GALLERY_ROOT = _LOCAL_GALLERY if _LOCAL_GALLERY.exists() else _ANDROID_SAMPLES

app = FastAPI(title="豆绘工坊 · 国内标准拼豆 Studio", version="1.0.0")
app.mount("/static", StaticFiles(directory=str(STATIC_DIR)), name="static")


def _attachment_header(filename: str, fallback: str) -> dict[str, str]:
    """生成 RFC 5987 UTF-8 安全下载响应头，避免中文文件名触发 latin-1 编码异常。"""
    quoted = urllib.parse.quote(filename, safe="")
    return {"Content-Disposition": f'attachment; filename="{fallback}"; filename*=UTF-8\'\'{quoted}'}


@lru_cache(maxsize=1)
def _scan_gallery() -> tuple[list[dict[str, Any]], dict[str, Path]]:
    """扫描已交付目录中的 .pindou.json，生成内置作品库索引。"""
    items: list[dict[str, Any]] = []
    id_to_path: dict[str, Path] = {}
    if not GALLERY_ROOT.exists():
        return items, id_to_path

    paths = sorted(GALLERY_ROOT.rglob("*.pindou.json"))
    for idx, p in enumerate(paths):
        rel = p.relative_to(GALLERY_ROOT)
        pid = f"cat_{idx:02d}"
        try:
            doc = load_pindou_json(p)
            bom = compute_bom(doc["grid"], brand=DEFAULT_BRAND, bead_mm=DEFAULT_BEAD_MM)
            group = rel.parts[0] if len(rel.parts) > 1 else "作品集"
            items.append(
                {
                    "id": pid,
                    "name": doc["name"],
                    "group": group,
                    "width": doc["width"],
                    "height": doc["height"],
                    "bead_count": bom["total_beads"],
                    "color_count": bom["color_count"],
                    "physical_26mm": bom["physical"],
                    "rel_path": str(rel).replace("\\", "/"),
                }
            )
            id_to_path[pid] = p
        except Exception:
            continue
    return items, id_to_path


class ExportGridPayload(BaseModel):
    grid: list[list[str | None]]
    title: str = "豆绘工坊拼豆图纸"
    name: str | None = None
    brand: str = DEFAULT_BRAND
    bead_mm: float = DEFAULT_BEAD_MM
    board_size: int | None = Field(default=None)
    lang: str = "zh"
    paper_format: str = "A4"


def _validate_grid(grid: list[list[str | None]]) -> list[list[str | None]]:
    if not grid or not isinstance(grid, list) or not isinstance(grid[0], list):
        raise HTTPException(status_code=400, detail="网格数据不能为空")
    h = len(grid)
    w = len(grid[0])
    if w < 1 or h < 1 or w > 160 or h > 160:
        raise HTTPException(status_code=400, detail="网格尺寸超出允许范围（1~160）")
    return grid


@app.get("/")
def serve_index() -> FileResponse:
    return FileResponse(STATIC_DIR / "index.html")


@app.get("/api/standards")
def api_standards() -> dict[str, Any]:
    from pindou_core import ALL_BRANDS, BRAND_DISPLAY_NAMES, OVERSEAS_BRANDS, PAPER_FORMATS, load_overseas_palettes
    return {
        "brands": list(ALL_BRANDS),
        "domestic_brands": list(DOMESTIC_BRANDS),
        "overseas_brands": list(OVERSEAS_BRANDS),
        "brand_display_names": BRAND_DISPLAY_NAMES,
        "paper_formats": PAPER_FORMATS,
        "default_brand": DEFAULT_BRAND,
        "bead_specs": BEAD_SPECS,
        "default_bead_mm": DEFAULT_BEAD_MM,
        "default_board_size": DEFAULT_BOARD_SIZE,
        "board_presets": BOARD_PRESETS,
        "palette": load_standard_palette(),
        "overseas_palettes": load_overseas_palettes(),
    }


@app.get("/api/gallery")
def api_gallery() -> dict[str, Any]:
    items, _ = _scan_gallery()
    return {"items": items}


@app.get("/api/gallery/{project_id}")
def api_gallery_item(project_id: str) -> dict[str, Any]:
    _, id_to_path = _scan_gallery()
    p = id_to_path.get(project_id)
    if p is None or not p.exists():
        raise HTTPException(status_code=404, detail=f"未找到作品: {project_id}")
    doc = load_pindou_json(p)
    bom = compute_bom(doc["grid"], brand=DEFAULT_BRAND, bead_mm=DEFAULT_BEAD_MM)
    return {
        "id": project_id,
        "name": doc["name"],
        "width": doc["width"],
        "height": doc["height"],
        "grid": doc["grid"],
        "bom": bom,
        "physical": bom["physical"],
    }


@app.post("/api/convert")
async def api_convert(
    file: UploadFile = File(...),
    mode: str = Form("photo_fusion"),
    style: str = Form("photo_refined"),
    width: int = Form(52),
    height: int = Form(52),
    max_colors: int = Form(18),
    remove_bg: bool = Form(False),
    add_outline: bool = Form(False),
    suppress_green_cast: bool = Form(True),
    smooth_eyes: bool = Form(True),
    auto_detect_grid: bool = Form(False),
    brand: str = Form(DEFAULT_BRAND),
    bead_mm: float = Form(DEFAULT_BEAD_MM),
    board_size: int = Form(DEFAULT_BOARD_SIZE),
) -> JSONResponse:
    raw = await file.read()
    if not raw or len(raw) > 25 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 25MB 以内的有效图片")
    try:
        img = Image.open(io.BytesIO(raw))
        img.load()
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法识别图片格式: {exc}") from exc

    res = convert_image(
        img,
        mode=mode,
        target_w=width,
        target_h=height,
        max_colors=max_colors,
        suppress_green_cast=suppress_green_cast,
        smooth_eyes=smooth_eyes,
        remove_bg=remove_bg,
        add_outline=add_outline,
        style=style,
        auto_detect_grid=auto_detect_grid,
        brand=brand,
    )
    stem = Path(file.filename or "新建拼豆图").stem
    bom = compute_bom(res["grid"], brand=brand, bead_mm=bead_mm, board_size=board_size)
    payload: dict[str, Any] = {
        "name": f"{stem}_{res['width']}x{res['height']}",
        "width": res["width"],
        "height": res["height"],
        "mode": res["mode"],
        "grid": res["grid"],
        "bom": bom,
        "physical": bom["physical"],
    }
    if "detection" in res:
        payload["detection"] = res["detection"]
    return JSONResponse(payload)


@app.post("/api/detect-pixel-grid")
async def api_detect_pixel_grid(
    file: UploadFile = File(...),
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(20),
    remove_bg: bool = Form(False),
) -> JSONResponse:
    raw = await file.read()
    if not raw or len(raw) > 25 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 25MB 以内的有效图片")
    try:
        img = Image.open(io.BytesIO(raw)).convert("RGB")
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法识别图片格式: {exc}") from exc

    det = detect_pixel_art_grid(np.array(img))
    prompt = build_pixel_art_prompt(
        target_w=target_w,
        target_h=target_h,
        max_colors=max_colors,
        background_mode="remove" if remove_bg else "keep",
    )
    return JSONResponse({**det, "suggested_prompt": prompt})


@app.post("/api/ai-prompt")
def api_ai_prompt(
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(20),
    style_preset: str = Form("chibi_cute"),
    chibi_level: float = Form(0.45),
    eye_preset: str = Form("sparkling_anime"),
    contour_mode: str = Form("soft_tinted"),
    bg_strategy: str = Form("keep_simplified"),
    preserve_notes: str = Form(""),
    custom_prompt: str = Form(""),
) -> JSONResponse:
    prompt = build_pixel_art_prompt(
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
    summary = summarize_prompt_tag(
        target_w=target_w,
        target_h=target_h,
        max_colors=max_colors,
        style_preset=style_preset,
        bg_strategy=bg_strategy,
    )
    return JSONResponse({"prompt": prompt, "summary": summary})


@app.post("/api/ai-redraw")
async def api_ai_redraw(
    file: UploadFile = File(...),
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(20),
    remove_bg: bool = Form(False),
    add_outline: bool = Form(False),
    denoise_level: int = Form(1),
    style_preset: str = Form("chibi_cute"),
    chibi_level: float = Form(0.45),
    eye_preset: str = Form("sparkling_anime"),
    contour_mode: str = Form("soft_tinted"),
    bg_strategy: str = Form("keep_simplified"),
    preserve_notes: str = Form(""),
    custom_prompt: str = Form(""),
    protocol: str = Form("gemini_native"),
    api_key: str = Form(""),
    base_url: str = Form(""),
    model: str = Form(""),
    brand: str = Form(DEFAULT_BRAND),
    bead_mm: float = Form(DEFAULT_BEAD_MM),
    board_size: int = Form(DEFAULT_BOARD_SIZE),
) -> JSONResponse:
    raw = await file.read()
    if not raw or len(raw) > 25 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 25MB 以内的有效图片")
    try:
        img = Image.open(io.BytesIO(raw))
        img.load()
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法识别图片格式: {exc}") from exc

    eff_bg = bg_strategy or ("pure_white" if remove_bg else "keep_simplified")
    prompt = build_pixel_art_prompt(
        target_w=target_w,
        target_h=target_h,
        max_colors=max_colors,
        background_mode="remove" if remove_bg else "keep",
        preserve_notes=preserve_notes,
        style_preset=style_preset,
        chibi_level=chibi_level,
        eye_preset=eye_preset,
        contour_mode=contour_mode,
        bg_strategy=eff_bg,
        custom_prompt=custom_prompt,
    )
    if not api_key.strip():
        return JSONResponse({"status": "prompt_only", "prompt": prompt})

    try:
        if protocol == "openai_images_edit" and not base_url.strip() and not model.strip():
            ai_img = call_openai_compatible_edit(img=img, prompt=prompt, api_key=api_key)
        else:
            ai_img = call_ai_redraw(
                img=img,
                prompt=prompt,
                api_key=api_key,
                protocol=protocol,
                base_url=base_url,
                model=model,
            )
    except Exception as exc:
        raise HTTPException(status_code=502, detail=str(exc)) from exc

    res = align_pixel_art_to_grid(
        ai_img,
        target_w=None,
        target_h=None,
        max_colors=max_colors,
        suppress_green_cast=True,
        remove_bg=remove_bg or eff_bg == "pure_white" or style_preset == "sticker_badge",
        add_outline=add_outline,
        denoise_level=denoise_level,
        brand=brand,
    )
    buf = io.BytesIO()
    ai_img.convert("RGB").save(buf, format="PNG")
    b64_png = base64.b64encode(buf.getvalue()).decode("ascii")

    stem = Path(file.filename or "AI像素重绘").stem
    bom = compute_bom(res["grid"], brand=brand, bead_mm=bead_mm, board_size=board_size)
    return JSONResponse(
        {
            "status": "ok",
            "name": f"{stem}_AI像素_{res['width']}x{res['height']}",
            "width": res["width"],
            "height": res["height"],
            "mode": res["mode"],
            "grid": res["grid"],
            "bom": bom,
            "physical": bom["physical"],
            "detection": res["detection"],
            "prompt": prompt,
            "ai_preview_data_url": f"data:image/png;base64,{b64_png}",
        }
    )


@app.post("/api/realign-pixel-art")
async def api_realign_pixel_art(
    ai_image_data_url: str = Form(""),
    file: UploadFile | None = File(None),
    name: str = Form("AI像素精绘"),
    use_native_grid: bool = Form(True),
    target_w: int = Form(80),
    target_h: int = Form(60),
    max_colors: int = Form(20),
    denoise_level: int = Form(1),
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
    return JSONResponse(
        {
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
    )


@app.post("/api/import-pindou")
async def api_import_pindou(file: UploadFile = File(...)) -> JSONResponse:
    raw = await file.read()
    if not raw or len(raw) > 10 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 10MB 以内的 .pindou.json 工程文件")
    try:
        doc = load_pindou_json(raw)
    except Exception as exc:
        raise HTTPException(status_code=400, detail=f"无法解析 .pindou.json: {exc}") from exc
    if doc["width"] < 1 or doc["height"] < 1:
        raise HTTPException(status_code=400, detail="工程文件网格为空")
    bom = compute_bom(doc["grid"], brand=DEFAULT_BRAND, bead_mm=DEFAULT_BEAD_MM)
    return JSONResponse(
        {
            "name": doc["name"],
            "width": doc["width"],
            "height": doc["height"],
            "grid": doc["grid"],
            "bom": bom,
            "physical": bom["physical"],
        }
    )


@app.post("/api/export/sheet")
def api_export_sheet(payload: ExportGridPayload) -> Response:
    grid = _validate_grid(payload.grid)
    title = payload.title or payload.name or ("Bead Craft Studio Pattern" if payload.lang.startswith("en") else "豆绘工坊拼豆施工图纸")
    png_bytes = render_brand_sheet_png(
        grid,
        title=title,
        brand=payload.brand,
        bead_mm=payload.bead_mm,
        board_size=payload.board_size,
        lang=payload.lang,
    )
    fname = f"{title}_{payload.brand}_sheet.png" if payload.lang.startswith("en") else f"{title}_{payload.brand}版_施工图.png"
    return Response(content=png_bytes, media_type="image/png", headers=_attachment_header(fname, "pindou_sheet.png"))


@app.post("/api/export/baked")
def api_export_baked(payload: ExportGridPayload) -> Response:
    grid = _validate_grid(payload.grid)
    title = payload.title or payload.name or "豆绘工坊作品"
    jpg_bytes = render_baked_preview_jpg(grid, cell_px=20)
    fname = f"{title}_2.6mm熨烫平融预览.jpg"
    return Response(content=jpg_bytes, media_type="image/jpeg", headers=_attachment_header(fname, "pindou_baked.jpg"))


@app.post("/api/export/csv")
def api_export_csv(payload: ExportGridPayload) -> Response:
    grid = _validate_grid(payload.grid)
    title = payload.title or payload.name or ("Bead Craft Studio" if payload.lang.startswith("en") else "豆绘工坊作品")
    csv_bytes = export_bom_csv_bytes(grid, brand=payload.brand, lang=payload.lang)
    fname = f"{title}_{payload.brand}_BOM.csv" if payload.lang.startswith("en") else f"{title}_{payload.brand}版_多品牌采购清单.csv"
    return Response(
        content=csv_bytes,
        media_type="text/csv; charset=utf-8",
        headers=_attachment_header(fname, "pindou_bom.csv"),
    )


@app.post("/api/export/pindou")
def api_export_pindou(payload: ExportGridPayload) -> Response:
    grid = _validate_grid(payload.grid)
    name = payload.name or payload.title or "豆绘工坊作品"
    json_bytes = save_pindou_json(grid, name=name)
    fname = f"{name}.pindou.json"
    return Response(
        content=json_bytes,
        media_type="application/json; charset=utf-8",
        headers=_attachment_header(fname, "pattern.pindou.json"),
    )


@app.post("/api/export/pdf")
def api_export_pdf(payload: ExportGridPayload) -> Response:
    from pindou_core import export_1to1_pdf_bytes

    grid = _validate_grid(payload.grid)
    title = payload.title or payload.name or ("Bead Craft Studio" if payload.lang.startswith("en") else "豆绘工坊作品")
    pdf_bytes = export_1to1_pdf_bytes(
        grid,
        title=title,
        brand=payload.brand,
        bead_mm=payload.bead_mm,
        paper_format=payload.paper_format,
        lang=payload.lang,
    )
    fmt = payload.paper_format.upper()
    fname = f"{title}_1to1_{fmt}_{payload.bead_mm}mm.pdf" if payload.lang.startswith("en") else f"{title}_1比1真尺寸_{fmt}_{payload.bead_mm}mm.pdf"
    return Response(
        content=pdf_bytes,
        media_type="application/pdf",
        headers=_attachment_header(fname, "pindou_1to1.pdf"),
    )
