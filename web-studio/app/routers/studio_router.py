# -*- coding: utf-8 -*-
"""
Core Studio routes: standards, local gallery, image-to-bead conversion,
project JSON import, and PNG/JPG/CSV/PDF export endpoints.
"""

from __future__ import annotations

from functools import lru_cache
import io
from pathlib import Path
import re
from typing import Any
import urllib.parse
import uuid

import numpy as np
from fastapi import APIRouter, File, Form, HTTPException, Request, UploadFile
from fastapi.concurrency import run_in_threadpool
from fastapi.responses import JSONResponse, Response
from PIL import Image, UnidentifiedImageError
from pydantic import BaseModel, Field

from pindou_core.face_landmarks import detect_all_faces
from pindou_core import (
    ALL_BRANDS,
    BEAD_SPECS,
    BOARD_PRESETS,
    BRAND_DISPLAY_NAMES,
    DEFAULT_BEAD_MM,
    DEFAULT_BOARD_SIZE,
    DEFAULT_BRAND,
    DOMESTIC_BRANDS,
    OVERSEAS_BRANDS,
    PAPER_FORMATS,
    PROJECT_ROOT,
    compute_bom,
    convert_image,
    export_1to1_pdf_bytes,
    export_bom_csv_bytes,
    load_overseas_palettes,
    load_pindou_json,
    load_standard_palette,
    render_baked_preview_jpg,
    render_brand_sheet_png,
    save_pindou_json,
)

REPO_ROOT = PROJECT_ROOT.parent
_LOCAL_GALLERY = REPO_ROOT / "猫咪拼豆图纸汇总"
_ANDROID_SAMPLES = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets" / "samples"
GALLERY_ROOT = _LOCAL_GALLERY if _LOCAL_GALLERY.exists() else _ANDROID_SAMPLES

router = APIRouter(tags=["studio"])


class ExportGridPayload(BaseModel):
    grid: list[list[str | None]]
    title: str = "豆绘工坊拼豆图纸"
    name: str | None = None
    brand: str = DEFAULT_BRAND
    bead_mm: float = DEFAULT_BEAD_MM
    board_size: int | None = Field(default=None)
    lang: str = "zh"
    paper_format: str = "A4"
    edit_roi: list[int] | None = None
    edit_norm_box: list[float] | None = None


class McpHandoffPayload(BaseModel):
    grid: list[list[str | None]]
    name: str = "豆绘工坊拼豆图纸"
    edit_roi: list[int] | None = None
    edit_norm_box: list[float] | None = None
    source_image_data_url: str | None = None
    lock_edits: bool = True
    mode: str = "studio_handoff"


@router.post("/api/mcp/handoff")
async def api_mcp_handoff(payload: McpHandoffPayload, request: Request) -> JSONResponse:
    """将当前 Web Studio 无损网格与用户框选区直接交接为本地 MCP 可精修会话。"""
    _require_loopback(request)
    import base64
    import io
    import os
    from pathlib import Path
    from PIL import Image
    from pindou_mcp.session import SessionManager

    if not payload.grid or not payload.grid[0]:
        raise HTTPException(status_code=400, detail="Empty bead grid")

    src_img: Image.Image | None = None
    if payload.source_image_data_url and "," in payload.source_image_data_url:
        try:
            _, b64 = payload.source_image_data_url.split(",", 1)
            src_img = Image.open(io.BytesIO(base64.b64decode(b64))).convert("RGB")
        except Exception as exc:
            raise HTTPException(status_code=400, detail=f"Invalid source_image_data_url: {exc}") from exc

    data_dir = os.environ.get("PINDOU_MCP_DATA_DIR") or str(
        Path.home() / ".gemini" / "antigravity" / "plugin_data" / "pindou-studio"
    )
    mgr = SessionManager(data_dir)
    info = mgr.create_from_existing_grid(
        grid=payload.grid,
        name=(payload.name or "豆绘工坊拼豆图纸").strip() or "豆绘工坊拼豆图纸",
        source_img=src_img,
        edit_roi=payload.edit_roi,
        edit_norm_box=payload.edit_norm_box,
        lock_edits=bool(payload.lock_edits),
        mode=payload.mode,
    )
    info["data_dir"] = str(data_dir)
    return JSONResponse(info)


def _attachment_header(filename: str, fallback: str) -> dict[str, str]:
    """Generate RFC 5987 UTF-8 Content-Disposition header safe for non-ASCII filenames."""
    quoted = urllib.parse.quote(filename, safe="")
    return {"Content-Disposition": f'attachment; filename="{fallback}"; filename*=UTF-8\'\'{quoted}'}


def _validate_grid(grid: list[list[str | None]]) -> list[list[str | None]]:
    if not grid or not isinstance(grid, list) or not isinstance(grid[0], list):
        raise HTTPException(status_code=400, detail="网格数据不能为空")
    h = len(grid)
    w = len(grid[0])
    if w < 1 or h < 1 or w > 240 or h > 240:
        raise HTTPException(status_code=400, detail="网格尺寸超出允许范围（1~240）")
    return grid


@lru_cache(maxsize=1)
def _scan_gallery() -> tuple[list[dict[str, Any]], dict[str, Path]]:
    """Scan local .pindou.json deliverables to build cached sample gallery index."""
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


@router.get("/api/standards")
def api_standards() -> dict[str, Any]:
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


@router.get("/api/gallery")
def api_gallery() -> dict[str, Any]:
    items, _ = _scan_gallery()
    return {"items": items}


@router.get("/api/gallery/{project_id}")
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


@router.post("/api/convert")
async def api_convert(
    file: UploadFile = File(...),
    mode: str = Form("photo_fusion"),
    style: str = Form("photo_refined"),
    width: int = Form(52),
    height: int = Form(52),
    max_colors: int = Form(32),
    remove_bg: bool = Form(False),
    add_outline: bool = Form(False),
    suppress_green_cast: bool = Form(True),
    smooth_eyes: bool = Form(True),
    auto_detect_grid: bool = Form(False),
    brand: str = Form(DEFAULT_BRAND),
    bead_mm: float = Form(DEFAULT_BEAD_MM),
    board_size: int = Form(DEFAULT_BOARD_SIZE),
    focus_face: bool = Form(False),
    face_box: str = Form(""),
) -> JSONResponse:
    raw = await file.read()
    if not raw or len(raw) > 25 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 25MB 以内的有效图片")
    try:
        img = Image.open(io.BytesIO(raw))
        img.load()
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法识别图片格式: {exc}") from exc

    face_box_tuple: tuple[float, float, float, float] | None = None
    if face_box:
        try:
            parts = [float(v) for v in face_box.split(",")]
            if len(parts) == 4 and all(0.0 <= v <= 1.0 for v in parts):
                x0, y0, x1, y1 = parts
                if x1 > x0 and y1 > y0:
                    face_box_tuple = (x0, y0, x1, y1)
        except ValueError:
            face_box_tuple = None

    def _run_convert_sync() -> dict[str, Any]:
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
            focus_face=focus_face,
            face_box=face_box_tuple,
        )
        stem = Path(file.filename or "新建拼豆图").stem
        bom = compute_bom(res["grid"], brand=brand, bead_mm=bead_mm, board_size=board_size)
        out: dict[str, Any] = {
            "name": f"{stem}_{res['width']}x{res['height']}",
            "width": res["width"],
            "height": res["height"],
            "mode": res["mode"],
            "grid": res["grid"],
            "bom": bom,
            "physical": bom["physical"],
        }
        if "detection" in res:
            out["detection"] = res["detection"]
        return out

    return JSONResponse(await run_in_threadpool(_run_convert_sync))


@router.post("/api/detect-face")
async def api_detect_face(file: UploadFile = File(...)) -> JSONResponse:
    """检测图片中的人脸/动物脸/动漫脸，返回归一化建议框（供前端「框选脸部」预填）。"""
    raw = await file.read()
    if not raw or len(raw) > 25 * 1024 * 1024:
        raise HTTPException(status_code=400, detail="请上传 25MB 以内的有效图片")
    try:
        img = Image.open(io.BytesIO(raw))
        img.load()
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无法识别图片格式: {exc}") from exc

    def _detect_sync() -> dict[str, Any]:
        rgb = np.asarray(img.convert("RGB"))
        faces = detect_all_faces(rgb)
        if not faces:
            return {"face_box": None}
        f = faces[0]
        # bbox 不可靠（Haar/LBP 级联粗检）不预填，让前端回退「从零画框」
        if not getattr(f, "bbox_reliable", True):
            return {"face_box": None}
        fx, fy, fw, fh = f.bbox
        h, w = rgb.shape[:2]
        mx, my = fw * 0.35, fh * 0.40
        x0 = max(0.0, (fx - mx) / w)
        y0 = max(0.0, (fy - my) / h)
        x1 = min(1.0, (fx + fw + mx) / w)
        y1 = min(1.0, (fy + fh + my) / h)
        return {
            "face_box": [round(x0, 4), round(y0, 4), round(x1, 4), round(y1, 4)],
            "category": getattr(f, "category", "human"),
            "score": round(float(f.score), 3),
        }

    return JSONResponse(await run_in_threadpool(_detect_sync))


@router.post("/api/import-pindou")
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
    out: dict[str, Any] = {
        "name": doc["name"],
        "width": doc["width"],
        "height": doc["height"],
        "grid": doc["grid"],
        "bom": bom,
        "physical": bom["physical"],
    }
    if "edit_roi" in doc:
        out["edit_roi"] = doc["edit_roi"]
    if "edit_norm_box" in doc:
        out["edit_norm_box"] = doc["edit_norm_box"]
    return JSONResponse(out)


@router.post("/api/export/sheet")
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


@router.post("/api/export/baked")
def api_export_baked(payload: ExportGridPayload) -> Response:
    grid = _validate_grid(payload.grid)
    title = payload.title or payload.name or "豆绘工坊作品"
    jpg_bytes = render_baked_preview_jpg(grid, cell_px=20)
    fname = f"{title}_2.6mm熨烫平融预览.jpg"
    return Response(content=jpg_bytes, media_type="image/jpeg", headers=_attachment_header(fname, "pindou_baked.jpg"))


@router.post("/api/export/csv")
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


@router.post("/api/export/pindou")
def api_export_pindou(payload: ExportGridPayload) -> Response:
    grid = _validate_grid(payload.grid)
    name = payload.name or payload.title or "豆绘工坊作品"
    json_bytes = save_pindou_json(
        grid,
        name=name,
        edit_roi=payload.edit_roi,
        edit_norm_box=payload.edit_norm_box,
    )
    fname = f"{name}.pindou.json"
    return Response(
        content=json_bytes,
        media_type="application/json; charset=utf-8",
        headers=_attachment_header(fname, "pattern.pindou.json"),
    )


@router.post("/api/export/pdf")
def api_export_pdf(payload: ExportGridPayload) -> Response:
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


_MAX_STAGED_BYTES = 20 * 1024 * 1024
_MAX_STAGED_ITEMS = 16
_SAFE_SLOT_RE = re.compile(r"^[A-Za-z0-9_-]{1,40}$")
_STAGED_UPLOADS: dict[str, dict[str, Any]] = {}
_LATEST_STAGED_BY_ROLE: dict[str, str] = {}


def _require_loopback(request: Request) -> None:
    host = (request.client.host if request.client else "") or ""
    if host not in {"127.0.0.1", "::1", "localhost", "testclient"}:
        raise HTTPException(status_code=403, detail="Staged upload API is restricted to localhost")


def _staged_meta(entry: dict[str, Any]) -> dict[str, Any]:
    uid = entry["id"]
    return {
        "id": uid,
        "role": entry["role"],
        "filename": entry["filename"],
        "width": entry["width"],
        "height": entry["height"],
        "media_type": entry["media_type"],
        "url": f"/api/staged-uploads/{uid}",
    }


@router.post("/api/staged-uploads")
async def api_push_staged_upload(
    request: Request,
    file: UploadFile = File(...),
    role: str = Form("photo"),
    slot: str | None = Form(None),
) -> JSONResponse:
    """Store an image bytes payload in loopback memory for zero-prompt HTTP/UI loading."""
    _require_loopback(request)
    clean_role = "ai" if role.strip().lower() == "ai" else "photo"
    raw = await file.read()
    if not raw or len(raw) > _MAX_STAGED_BYTES:
        raise HTTPException(status_code=400, detail="上传图片为空或超过 20MB 限制")
    try:
        with Image.open(io.BytesIO(raw)) as im:
            im_w, im_h = im.size
            fmt = (im.format or "PNG").upper()
            im.verify()
    except (UnidentifiedImageError, OSError) as exc:
        raise HTTPException(status_code=400, detail=f"无效图像文件: {exc}") from exc

    if slot and slot.strip():
        uid = slot.strip()
        if uid == "latest" or not _SAFE_SLOT_RE.fullmatch(uid):
            raise HTTPException(status_code=400, detail="slot 仅支持 1-40 位字母/数字/下划线/短横线")
    else:
        uid = uuid.uuid4().hex[:12]

    media_type = {"PNG": "image/png", "WEBP": "image/webp", "GIF": "image/gif"}.get(fmt, "image/jpeg")
    clean_name = Path(file.filename or f"{uid}.png").name or f"{uid}.png"

    _STAGED_UPLOADS.pop(uid, None)
    _STAGED_UPLOADS[uid] = {
        "id": uid,
        "role": clean_role,
        "filename": clean_name,
        "width": im_w,
        "height": im_h,
        "media_type": media_type,
        "bytes": raw,
    }
    _LATEST_STAGED_BY_ROLE[clean_role] = uid
    while len(_STAGED_UPLOADS) > _MAX_STAGED_ITEMS:
        oldest = next(iter(_STAGED_UPLOADS))
        _STAGED_UPLOADS.pop(oldest, None)

    return JSONResponse(_staged_meta(_STAGED_UPLOADS[uid]))


@router.get("/api/staged-uploads/latest")
def api_get_latest_staged_uploads(request: Request) -> JSONResponse:
    _require_loopback(request)
    out: dict[str, Any] = {}
    for role_key in ("photo", "ai"):
        uid = _LATEST_STAGED_BY_ROLE.get(role_key)
        entry = _STAGED_UPLOADS.get(uid) if uid else None
        out[role_key] = _staged_meta(entry) if entry else None
    return JSONResponse(out)


@router.get("/api/staged-uploads/{upload_id}")
def api_get_staged_upload(upload_id: str, request: Request) -> Response:
    _require_loopback(request)
    if not _SAFE_SLOT_RE.fullmatch(upload_id) or upload_id not in _STAGED_UPLOADS:
        raise HTTPException(status_code=404, detail="暂存图片不存在")
    entry = _STAGED_UPLOADS[upload_id]
    return Response(
        content=entry["bytes"],
        media_type=entry["media_type"],
        headers={"Cache-Control": "no-store"},
    )
