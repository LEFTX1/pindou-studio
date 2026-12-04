# -*- coding: utf-8 -*-
"""无损 1:1 像素图存取与 AI 视觉三联巡检渲染器（原图网格对照 / 色号矩阵 / 融豆实物放大）。"""

from __future__ import annotations

import io
import json
from pathlib import Path
from typing import Any

import numpy as np
from PIL import Image, ImageDraw, PngImagePlugin
from skimage import color as skcolor

from pindou_core.exporter import _load_font, grid_to_idx_mask, render_baked_preview_jpg
from pindou_core.palette import delta_e2000_matrix, get_palette_maps, normalize_mard_code


def render_lossless_png(
    grid: list[list[str | None]],
    out_path: str | Path | None = None,
) -> bytes:
    """生成 1 像素 = 1 颗豆的无损 PNG，并嵌入精确 MARD 色号元数据以确保零色差往返。"""
    h = len(grid)
    w = len(grid[0]) if h > 0 else 0
    idx_grid, mask, pal = grid_to_idx_mask(grid)
    rgba = np.zeros((max(1, h), max(1, w), 4), dtype=np.uint8)
    for r in range(h):
        for c in range(w):
            if mask[r, c]:
                entry = pal[int(idx_grid[r, c])]
                rgba[r, c] = [entry["r"], entry["g"], entry["b"], 255]

    img = Image.fromarray(rgba, "RGBA")
    meta = PngImagePlugin.PngInfo()
    meta.add_text("pindou_grid_json", json.dumps({"w": w, "h": h, "grid": grid}, ensure_ascii=False, separators=(",", ":")))
    buf = io.BytesIO()
    img.save(buf, format="PNG", pnginfo=meta, compress_level=6)
    data = buf.getvalue()
    if out_path is not None:
        Path(out_path).write_bytes(data)
    return data


def load_lossless_png(png_path: str | Path) -> dict[str, Any]:
    """读取 1:1 拼豆 PNG：优先无损恢复嵌入 MARD 网格，否则按 CIEDE2000 映射每像素至最近 MARD 色号。"""
    p = Path(png_path)
    with Image.open(p) as im:
        raw_json = im.info.get("pindou_grid_json") if hasattr(im, "info") else None
        if raw_json:
            parsed = json.loads(raw_json)
            raw_grid = parsed.get("grid") or []
            norm_grid = [
                [normalize_mard_code(str(cell)) if cell else None for cell in row]
                for row in raw_grid
            ]
            gh = len(norm_grid)
            gw = len(norm_grid[0]) if gh > 0 else 0
            return {"name": p.stem, "width": gw, "height": gh, "grid": norm_grid, "exact_metadata": True}

        rgba = np.array(im.convert("RGBA"), dtype=np.uint8)

    h, w = rgba.shape[:2]
    pal, _, _, pal_lab, _ = get_palette_maps()
    rgb_to_code = {(e["r"], e["g"], e["b"]): e["code"] for e in pal}
    grid: list[list[str | None]] = []
    cache: dict[tuple[int, int, int], str] = {}

    for r in range(h):
        row: list[str | None] = []
        for c in range(w):
            pr, pg, pb, pa = int(rgba[r, c, 0]), int(rgba[r, c, 1]), int(rgba[r, c, 2]), int(rgba[r, c, 3])
            if pa < 64:
                row.append(None)
                continue
            key = (pr, pg, pb)
            if key in rgb_to_code:
                row.append(rgb_to_code[key])
                continue
            if key not in cache:
                lab = skcolor.rgb2lab(np.array([[[pr / 255.0, pg / 255.0, pb / 255.0]]], dtype=np.float64)).reshape(1, 3)
                de = delta_e2000_matrix(lab, pal_lab)[0]
                cache[key] = pal[int(np.argmin(de))]["code"]
            row.append(cache[key])
        grid.append(row)

    return {"name": p.stem, "width": w, "height": h, "grid": grid, "exact_metadata": False}


def _nearest_codes_for_rgb_array(rgb_arr: np.ndarray, top_k: int = 12) -> list[dict[str, Any]]:
    """Quantize sampled RGB pixels into top authentic MARD color candidates sorted by frequency."""
    if rgb_arr.size == 0:
        return []
    pal, _, _, pal_lab, _ = get_palette_maps()
    flat = rgb_arr.reshape(-1, 3)
    if len(flat) > 2500:
        step = max(1, len(flat) // 2500)
        flat = flat[::step]
    lab = skcolor.rgb2lab((flat.astype(np.float64) / 255.0).reshape(1, -1, 3)).reshape(-1, 3)
    de = delta_e2000_matrix(lab, pal_lab)
    nearest_idx = np.argmin(de, axis=1)
    uniq, counts = np.unique(nearest_idx, return_counts=True)
    order = np.argsort(-counts)[:top_k]
    out: list[dict[str, Any]] = []
    total = int(counts.sum()) or 1
    for i in order:
        entry = pal[int(uniq[i])]
        cnt = int(counts[i])
        out.append(
            {
                "code": entry["code"],
                "name_zh": entry["name_zh"],
                "hex": entry["hex"],
                "rgb": entry["rgb"],
                "share": round(cnt / total, 3),
            }
        )
    return out


def summarize_roi_palette(
    grid: list[list[str | None]],
    source_img: Image.Image | None,
    r0: int,
    c0: int,
    r1: int,
    c1: int,
) -> dict[str, Any]:
    """汇总当前 ROI 区域已使用的 MARD 色号统计，以及原图对应局部区域的真实推荐 MARD 色号。"""
    h = len(grid)
    w = len(grid[0]) if h > 0 else 0
    _, code_to_entry, _, _, _ = get_palette_maps()
    counts: dict[str, int] = {}
    for r in range(r0, r1):
        for c in range(c0, c1):
            code = grid[r][c]
            if code:
                counts[code] = counts.get(code, 0) + 1

    used = []
    for code, cnt in sorted(counts.items(), key=lambda kv: -kv[1]):
        entry = code_to_entry.get(code)
        used.append(
            {
                "code": code,
                "name_zh": entry["name_zh"] if entry else code,
                "hex": entry["hex"] if entry else "#000000",
                "rgb": entry["rgb"] if entry else [0, 0, 0],
                "count": cnt,
            }
        )

    source_nearest: list[dict[str, Any]] = []
    if source_img is not None and w > 0 and h > 0:
        sw, sh = source_img.size
        sx0 = max(0, min(sw - 1, int(round(c0 / w * sw))))
        sy0 = max(0, min(sh - 1, int(round(r0 / h * sh))))
        sx1 = max(sx0 + 1, min(sw, int(round(c1 / w * sw))))
        sy1 = max(sy0 + 1, min(sh, int(round(r1 / h * sh))))
        crop = np.array(source_img.crop((sx0, sy0, sx1, sy1)).convert("RGB"), dtype=np.uint8)
        source_nearest = _nearest_codes_for_rgb_array(crop, top_k=12)

    return {"used_in_roi": used, "source_nearest_mard": source_nearest}


def _draw_axes_and_gridlines(
    canvas: Image.Image,
    gx0: int,
    gy0: int,
    cell_px: int,
    r0: int,
    c0: int,
    rows: int,
    cols: int,
    f_axis: Any,
    grid_color: tuple[int, int, int] = (70, 62, 56),
) -> None:
    """Draw coordinate tick labels (global r/c indices) and thin cell boundary lines."""
    draw = ImageDraw.Draw(canvas)
    step_c = 1 if cols <= 16 else (2 if cols <= 32 else 5)
    step_r = 1 if rows <= 16 else (2 if rows <= 32 else 5)

    for lc in range(cols + 1):
        x = gx0 + lc * cell_px
        draw.line([(x, gy0), (x, gy0 + rows * cell_px)], fill=grid_color, width=1)
        if lc < cols and lc % step_c == 0:
            draw.text((x + cell_px / 2, gy0 - 12), str(c0 + lc), fill=(45, 40, 36), font=f_axis, anchor="mm")

    for lr in range(rows + 1):
        y = gy0 + lr * cell_px
        draw.line([(gx0, y), (gx0 + cols * cell_px, y)], fill=grid_color, width=1)
        if lr < rows and lr % step_r == 0:
            draw.text((gx0 - 14, y + cell_px / 2), str(r0 + lr), fill=(45, 40, 36), font=f_axis, anchor="mm")


def render_inspection_sheet(
    grid: list[list[str | None]],
    source_img: Image.Image | None,
    r0: int,
    c0: int,
    r1: int,
    c1: int,
    out_path: str | Path | None = None,
) -> bytes:
    """
    生成 AI 视觉精细校对三联图：
    [左：原图对应区域+网格坐标线] | [中：格内真实 MARD 色号矩阵] | [右：融豆实物放大特写]
    """
    h = len(grid)
    w = len(grid[0]) if h > 0 else 0
    sub_grid = [row[c0:c1] for row in grid[r0:r1]]
    rows = len(sub_grid)
    cols = len(sub_grid[0]) if rows > 0 else 0
    if rows <= 0 or cols <= 0:
        raise ValueError("ROI region is empty")

    _, code_to_entry, _, _, _ = get_palette_maps()
    max_dim = max(rows, cols)
    cell_px = max(24, min(42, 480 // max_dim))
    panel_w = cols * cell_px
    panel_h = rows * cell_px

    ruler = 28
    pad = 18
    gap = 24
    hdr_h = 48
    panel_title_h = 24

    has_src = source_img is not None and w > 0 and h > 0
    num_panels = 3 if has_src else 2
    canvas_w = pad * 2 + num_panels * (ruler + panel_w) + (num_panels - 1) * gap
    canvas_h = hdr_h + panel_title_h + ruler + panel_h + pad

    canvas = Image.new("RGB", (canvas_w, canvas_h), (249, 246, 240))
    draw = ImageDraw.Draw(canvas)

    f_title = _load_font(17, bold=True)
    f_sub = _load_font(13, bold=True)
    f_axis = _load_font(10, bold=True, mono=True)
    f_code = _load_font(max(8, int(cell_px * 0.34)), bold=True, mono=True)
    f_code_sm = _load_font(max(7, int(cell_px * 0.27)), bold=True, mono=True)

    header_txt = f"AI Inspection ROI: rows [{r0}..{r1 - 1}] × cols [{c0}..{c1 - 1}] ({cols}×{rows} cells / full {w}×{h})"
    draw.text((pad, 14), header_txt, fill=(35, 31, 29), font=f_title)

    y_title = hdr_h
    gy0 = hdr_h + panel_title_h + ruler
    cur_x = pad

    # 1. 左栏：原图裁剪 + 透明坐标系
    if has_src and source_img is not None:
        gx0 = cur_x + ruler
        draw.text((gx0, y_title), "1. Source Crop + (r, c) Grid", fill=(90, 78, 68), font=f_sub)
        sw, sh = source_img.size
        sx0 = max(0, min(sw - 1, int(round(c0 / w * sw))))
        sy0 = max(0, min(sh - 1, int(round(r0 / h * sh))))
        sx1 = max(sx0 + 1, min(sw, int(round(c1 / w * sw))))
        sy1 = max(sy0 + 1, min(sh, int(round(r1 / h * sh))))
        src_crop = source_img.crop((sx0, sy0, sx1, sy1)).convert("RGB").resize(
            (panel_w, panel_h), Image.Resampling.BILINEAR
        )
        canvas.paste(src_crop, (gx0, gy0))
        _draw_axes_and_gridlines(canvas, gx0, gy0, cell_px, r0, c0, rows, cols, f_axis, grid_color=(255, 255, 255))
        cur_x = gx0 + panel_w + gap

    # 2. 中栏：无损 MARD 色号矩阵（每格直标色号 + 坐标）
    gx_mid = cur_x + ruler
    draw.text((gx_mid, y_title), "2. Lossless Bead Grid (Exact MARD)", fill=(35, 31, 29), font=f_sub)
    draw.rectangle([gx_mid, gy0, gx_mid + panel_w, gy0 + panel_h], fill=(242, 236, 226))
    for lr in range(rows):
        for lc in range(cols):
            code = sub_grid[lr][lc]
            x0 = gx_mid + lc * cell_px
            y0 = gy0 + lr * cell_px
            if not code:
                draw.rectangle([x0, y0, x0 + cell_px, y0 + cell_px], fill=(242, 236, 226))
                draw.text((x0 + cell_px / 2, y0 + cell_px / 2), "·", fill=(160, 150, 140), font=f_code, anchor="mm")
                continue
            entry = code_to_entry.get(code)
            cr, cg, cb = entry["rgb"] if entry else (128, 128, 128)
            draw.rectangle([x0, y0, x0 + cell_px, y0 + cell_px], fill=(cr, cg, cb))
            ink = (22, 20, 18) if (0.299 * cr + 0.587 * cg + 0.114 * cb) > 142 else (255, 255, 255)
            draw.text(
                (x0 + cell_px / 2, y0 + cell_px / 2),
                code,
                fill=ink,
                font=f_code if len(code) <= 3 else f_code_sm,
                anchor="mm",
            )
    _draw_axes_and_gridlines(canvas, gx_mid, gy0, cell_px, r0, c0, rows, cols, f_axis, grid_color=(85, 75, 68))
    cur_x = gx_mid + panel_w + gap

    # 3. 右栏：真实热熨融豆预览特写
    gx_right = cur_x + ruler
    draw.text((gx_right, y_title), "3. Baked Physical Preview", fill=(61, 110, 82), font=f_sub)
    baked_bytes = render_baked_preview_jpg(sub_grid, cell_px=max(16, cell_px), seed=42)
    baked_im = Image.open(io.BytesIO(baked_bytes)).convert("RGB").resize((panel_w, panel_h), Image.Resampling.LANCZOS)
    canvas.paste(baked_im, (gx_right, gy0))
    _draw_axes_and_gridlines(canvas, gx_right, gy0, cell_px, r0, c0, rows, cols, f_axis, grid_color=(190, 182, 170))

    out_buf = io.BytesIO()
    canvas.save(out_buf, format="PNG", compress_level=6)
    data = out_buf.getvalue()
    if out_path is not None:
        Path(out_path).write_bytes(data)
    return data
