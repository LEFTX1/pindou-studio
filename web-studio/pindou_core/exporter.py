# -*- coding: utf-8 -*-
"""
统一拼豆导出与互操作层：
- .pindou.json (schemaVersion 4) 读写
- 5 大国内品牌用豆清点（含 +10% 备豆与物理厘米/拼板规格）
- 高清施工图纸 PNG 渲染（支持任意 5 大品牌直接标注）
- 2.6mm 热熨平融质感 JPG 预览渲染
- UTF-8-SIG 五品牌采购清单 CSV 导出
"""

from __future__ import annotations

import base64
from collections import Counter
import csv
import datetime
import io
import json
import math
import os
from pathlib import Path
from typing import Any
import uuid

import numpy as np
from PIL import Image, ImageDraw, ImageFont

from .palette import get_palette_maps, normalize_mard_code
from .quantize_helpers import render_baked_flat_melt_preview
from .standards import (
    DEFAULT_BEAD_MM,
    DEFAULT_BRAND,
    DEFAULT_SPARE_RATIO,
    calc_physical_spec,
)


def _load_font(size: int, bold: bool = False, mono: bool = False) -> ImageFont.FreeTypeFont | ImageFont.ImageFont:
    """加载 Windows 中文与等宽字体，确保网格色号与表头中文清晰渲染。"""
    if mono:
        candidates = [
            r"C:\Windows\Fonts\consolab.ttf" if bold else r"C:\Windows\Fonts\consola.ttf",
            r"C:\Windows\Fonts\arialbd.ttf" if bold else r"C:\Windows\Fonts\arial.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",
        ]
    else:
        candidates = [
            r"C:\Windows\Fonts\msyhbd.ttc" if bold else r"C:\Windows\Fonts\msyh.ttc",
            r"C:\Windows\Fonts\simhei.ttf",
            r"C:\Windows\Fonts\arial.ttf",
            "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
        ]
    for path in candidates:
        if os.path.exists(path):
            try:
                return ImageFont.truetype(path, size)
            except OSError:
                continue
    return ImageFont.load_default()


def grid_to_idx_mask(grid: list[list[str | None]]) -> tuple[np.ndarray, np.ndarray, list[dict[str, Any]]]:
    """将二维 MARD 色号矩阵转为 (idx_grid, mask, full_palette)。"""
    pal, _, code_to_idx, _, _ = get_palette_maps()
    h = len(grid)
    w = len(grid[0]) if h > 0 else 0
    idx_grid = np.zeros((h, w), dtype=np.int32)
    mask = np.zeros((h, w), dtype=bool)
    fallback_idx = code_to_idx.get("H1", 0)
    for r in range(h):
        row = grid[r]
        for c in range(w):
            cell = row[c] if c < len(row) else None
            if cell is None or str(cell).strip() == "":
                continue
            norm = normalize_mard_code(str(cell))
            idx_grid[r, c] = code_to_idx.get(norm, fallback_idx)
            mask[r, c] = True
    return idx_grid, mask, pal


def idx_mask_to_grid(idx_grid: np.ndarray, mask: np.ndarray, pal: list[dict[str, Any]]) -> list[list[str | None]]:
    """将 (idx_grid, mask) 转回二维 MARD 色号矩阵。"""
    h, w = idx_grid.shape
    return [
        [pal[int(idx_grid[r, c])]["code"] if mask[r, c] else None for c in range(w)]
        for r in range(h)
    ]


def load_pindou_json(source: str | Path | bytes | dict[str, Any]) -> dict[str, Any]:
    """解析 schemaVersion 4 `.pindou.json` 并返回标准网格结构。"""
    if isinstance(source, dict):
        data = source
    elif isinstance(source, bytes):
        data = json.loads(source.decode("utf-8"))
    else:
        data = json.loads(Path(source).read_text(encoding="utf-8"))

    proj = (data.get("projects") or [{}])[0]
    pattern = proj.get("pattern") or {}
    snap = pattern.get("snapshot") or {}
    w = int(snap.get("w", 0))
    h = int(snap.get("h", 0))
    comp = snap.get("c") or {}
    p_codes = [normalize_mard_code(c) for c in (comp.get("p") or [])]
    size = int(comp.get("s", 1))
    raw = base64.b64decode(comp.get("d", ""))

    grid: list[list[str | None]] = []
    for r in range(h):
        row: list[str | None] = []
        for c in range(w):
            idx = r * w + c
            if size == 1:
                val = raw[idx] if idx < len(raw) else 0
            else:
                off = 2 * idx
                val = (raw[off] | (raw[off + 1] << 8)) if off + 1 < len(raw) else 0
            if val == 0 or val > len(p_codes):
                row.append(None)
            else:
                row.append(p_codes[val - 1])
        grid.append(row)

    name = str(pattern.get("name") or proj.get("name") or "未命名拼豆图纸")
    settings = proj.get("settings") or {}
    out: dict[str, Any] = {"name": name, "width": w, "height": h, "grid": grid}
    if isinstance(settings.get("editRoi"), list) and len(settings["editRoi"]) == 4:
        out["edit_roi"] = [int(v) for v in settings["editRoi"]]
    if isinstance(settings.get("editNormBox"), list) and len(settings["editNormBox"]) == 4:
        out["edit_norm_box"] = [float(v) for v in settings["editNormBox"]]
    return out


def save_pindou_json(
    grid: list[list[str | None]],
    name: str = "豆绘工坊作品",
    out_path: str | Path | None = None,
    edit_roi: list[int] | None = None,
    edit_norm_box: list[float] | None = None,
) -> bytes:
    """将二维 MARD 网格序列化为兼容 Pin Dou / image-to-pindou 的 schemaVersion 4 JSON。"""
    idx_grid, mask, pal = grid_to_idx_mask(grid)
    h, w = idx_grid.shape
    used_codes = sorted({pal[int(idx_grid[r, c])]["code"] for r in range(h) for c in range(w) if mask[r, c]})
    code_to_one = {c: i + 1 for i, c in enumerate(used_codes)}
    size = 1 if len(used_codes) < 255 else 2
    buf = bytearray(h * w * size)

    # 同步构造一张轻量缩略 PNG 作为 sources[0]
    thumb_rgba = np.zeros((max(1, h), max(1, w), 4), dtype=np.uint8)
    for r in range(h):
        for c in range(w):
            pos = r * w + c
            if mask[r, c]:
                entry = pal[int(idx_grid[r, c])]
                val = code_to_one[entry["code"]]
                thumb_rgba[r, c] = [entry["r"], entry["g"], entry["b"], 255]
            else:
                val = 0
            if size == 1:
                buf[pos] = val
            else:
                buf[2 * pos] = val & 255
                buf[2 * pos + 1] = val >> 8

    png_buf = io.BytesIO()
    Image.fromarray(thumb_rgba, "RGBA").resize(
        (max(64, w * 4), max(64, h * 4)),
        Image.Resampling.NEAREST,
    ).save(png_buf, format="PNG")
    src_b64 = base64.b64encode(png_buf.getvalue()).decode("ascii")
    now = datetime.datetime.now(datetime.timezone.utc).isoformat()

    payload = {
        "schemaVersion": 4,
        "exportedAt": now,
        "sources": [f"data:image/png;base64,{src_b64}"],
        "projects": [
            {
                "id": str(uuid.uuid4()),
                "name": name,
                "createdAt": now,
                "updatedAt": now,
                "sourceName": f"{name}.png",
                "source": 0,
                "transform": {"rotation": 0, "flipX": False, "flipY": False, "zoom": 1, "offsetX": 0, "offsetY": 0},
                "settings": {
                    "longestEdge": max(w, h),
                    "maxColors": len(used_codes),
                    "paletteSize": 221,
                    "excludedColorIds": [],
                    "processingMode": "domestic_standard",
                    "colorMerge": 5,
                    "background": "plain",
                    "mirror": False,
                    "mode": "local",
                    **({"editRoi": [int(v) for v in edit_roi]} if edit_roi and len(edit_roi) == 4 else {}),
                    **({"editNormBox": [round(float(v), 4) for v in edit_norm_box]} if edit_norm_box and len(edit_norm_box) == 4 else {}),
                },
                "pattern": {
                    "id": str(uuid.uuid4()),
                    "name": name,
                    "createdAt": now,
                    "snapshot": {
                        "w": w,
                        "h": h,
                        "c": {"p": used_codes, "d": base64.b64encode(bytes(buf)).decode("ascii"), "s": size},
                        "o": {"x": 0, "y": 0, "width": w, "height": h},
                    },
                },
            }
        ],
    }
    raw_bytes = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    if out_path is not None:
        Path(out_path).write_bytes(raw_bytes)
    return raw_bytes


def compute_bom(
    grid: list[list[str | None]],
    brand: str = DEFAULT_BRAND,
    bead_mm: float = DEFAULT_BEAD_MM,
    board_size: int | None = None,
) -> dict[str, Any]:
    """统计任意二维网格的用豆清单、+10% 建议备豆量、9大国内外品牌对照与物理尺寸规格。"""
    from .palette import get_overseas_entry
    from .standards import ALL_BRANDS, BRAND_DISPLAY_NAMES, OVERSEAS_BRANDS

    target_brand = brand if brand in ALL_BRANDS else DEFAULT_BRAND
    is_overseas = target_brand in OVERSEAS_BRANDS
    _, code_to_entry, _, _, _ = get_palette_maps()
    h = len(grid)
    w = len(grid[0]) if h > 0 else 0

    counts: Counter[str] = Counter()
    for row in grid:
        for cell in row:
            if cell is not None and str(cell).strip() != "":
                counts[normalize_mard_code(str(cell))] += 1

    # When mapping onto narrower overseas palettes (e.g. Perler 103 / Hama 92),
    # merge duplicate translated SKUs cleanly while retaining canonical representative MARD key.
    grouped: dict[str, dict[str, Any]] = {}
    for mard_code, cnt in counts.most_common():
        entry = code_to_entry.get(mard_code)
        if not entry:
            continue
        disp = entry["brands"].get(target_brand, mard_code)
        group_key = disp if is_overseas else mard_code
        bucket = grouped.get(group_key)
        if bucket is None:
            ovs_entry = get_overseas_entry(target_brand, disp) if is_overseas else None
            grouped[group_key] = {
                "mard_code": mard_code,
                "merged_mard_codes": [mard_code],
                "display_code": disp,
                "brand": target_brand,
                "hex": (ovs_entry["hex"] if ovs_entry else entry["hex"]),
                "rgb": (ovs_entry["rgb"] if ovs_entry else entry["rgb"]),
                "series": entry["series"],
                "name_zh": entry["name_zh"],
                "name_en": (ovs_entry["name"] if ovs_entry else (entry.get("name_en") or entry["name_zh"])),
                "sku": (ovs_entry["sku"] if ovs_entry else disp),
                "count": cnt,
                "brands": entry["brands"],
            }
        else:
            bucket["count"] += cnt
            bucket["merged_mard_codes"].append(mard_code)

    items = sorted(grouped.values(), key=lambda x: x["count"], reverse=True)
    total_beads = 0
    total_spare_beads = 0
    for item in items:
        cnt = item["count"]
        spare = cnt + max(2, math.ceil(cnt * DEFAULT_SPARE_RATIO))
        item["spare_count"] = spare
        total_beads += cnt
        total_spare_beads += spare

    brand_names = BRAND_DISPLAY_NAMES.get(target_brand, {"zh": target_brand, "en": target_brand})
    return {
        "brand": target_brand,
        "brand_label_zh": brand_names["zh"],
        "brand_label_en": brand_names["en"],
        "is_overseas": is_overseas,
        "total_beads": total_beads,
        "total_spare_beads": total_spare_beads,
        "color_count": len(items),
        "items": items,
        "physical": calc_physical_spec(w, h, bead_mm=bead_mm, board_size=board_size),
    }


def render_brand_sheet_png(
    grid: list[list[str | None]],
    title: str = "豆绘工坊拼豆施工图纸",
    brand: str = DEFAULT_BRAND,
    bead_mm: float = DEFAULT_BEAD_MM,
    board_size: int | None = None,
    out_path: str | Path | None = None,
    lang: str = "zh",
) -> bytes:
    """
    渲染支持国内 5 大品牌与海外 Perler / Hama / Artkal 品牌直标的施工高清图 PNG。
    """
    is_en = str(lang).lower().startswith("en")
    bom = compute_bom(grid, brand=brand, bead_mm=bead_mm, board_size=board_size)
    phys = bom["physical"]
    w, h = phys["width"], phys["height"]
    target_brand = bom["brand"]
    brand_title = bom["brand_label_en"] if is_en else bom["brand_label_zh"]
    _, code_to_entry, _, _, _ = get_palette_maps()

    max_dim = max(w, h, 1)
    cell_px = 38 if max_dim <= 44 else (32 if max_dim <= 64 else 26)
    ruler = 34
    header_h = 74
    margin_l = 24
    margin_b = 24
    legend_gap = 28
    legend_w = 375 if is_en or bom["is_overseas"] else 345
    grid_px_w = w * cell_px
    grid_px_h = h * cell_px

    row_h = 26
    legend_content_h = 64 + max(1, len(bom["items"])) * row_h + 24
    canvas_w = margin_l + ruler * 2 + grid_px_w + legend_gap + legend_w + 24
    canvas_h = max(header_h + ruler * 2 + grid_px_h + margin_b, header_h + legend_content_h + margin_b)

    img = Image.new("RGB", (canvas_w, canvas_h), (249, 246, 240))
    draw = ImageDraw.Draw(img)

    f_title = _load_font(22, bold=True)
    f_sub = _load_font(13, bold=False)
    f_axis = _load_font(11, bold=True, mono=True)
    f_cell = _load_font(max(9, int(cell_px * 0.34)), bold=True, mono=True)
    f_cell_4 = _load_font(max(8, int(cell_px * 0.27)), bold=True, mono=True)
    f_cell_5 = _load_font(max(7, int(cell_px * 0.21)), bold=True, mono=True)
    f_leg_hdr = _load_font(15, bold=True)
    f_leg = _load_font(12, bold=False)
    f_leg_b = _load_font(12, bold=True, mono=True)

    # 顶栏标题与物理尺寸（兼顾国内 cm 与海外 inches）
    draw.text((margin_l, 16), title, fill=(35, 31, 29), font=f_title)
    if is_en:
        subtitle = (
            f"Brand: {brand_title}  |  Grid: {w}x{h}  |  Beads: {bom['total_beads']} ({bom['color_count']} colors)  |  "
            f"{phys['bead_mm']}mm: {phys['width_in']}x{phys['height_in']} in ({phys['width_cm']}x{phys['height_cm']} cm)  |  "
            f"{phys['board_size']}x{phys['board_size']} Boards: {phys['boards_x']}x{phys['boards_y']}"
        )
    else:
        subtitle = (
            f"品牌色卡: {brand_title}  |  规格: {w}×{h} 格  |  实拼: {bom['total_beads']} 颗 ({bom['color_count']} 色)  |  "
            f"{phys['bead_mm']}mm 约 {phys['width_cm']}×{phys['height_cm']} cm ({phys['width_in']}×{phys['height_in']} in)  |  "
            f"{phys['board_size']}×{phys['board_size']} 拼板 {phys['boards_x']}×{phys['boards_y']} 块"
        )
    draw.text((margin_l, 48), subtitle, fill=(107, 98, 91), font=f_sub)

    gx0 = margin_l + ruler
    gy0 = header_h + ruler

    # 网格底框
    draw.rectangle([gx0, gy0, gx0 + grid_px_w, gy0 + grid_px_h], fill=(255, 255, 255))

    for r in range(h):
        for c in range(w):
            x0 = gx0 + c * cell_px
            y0 = gy0 + r * cell_px
            x1 = x0 + cell_px
            y1 = y0 + cell_px
            cell = grid[r][c] if c < len(grid[r]) else None
            if cell is None or str(cell).strip() == "":
                bg = (248, 245, 239) if ((r + c) % 2 == 0) else (241, 236, 227)
                draw.rectangle([x0, y0, x1, y1], fill=bg)
                continue

            mard_code = normalize_mard_code(str(cell))
            entry = code_to_entry.get(mard_code)
            if not entry:
                continue
            cr, cg, cb = entry["rgb"]
            draw.rectangle([x0, y0, x1, y1], fill=(cr, cg, cb))
            disp = entry["brands"].get(target_brand, mard_code)
            lum = 0.299 * cr + 0.587 * cg + 0.114 * cb
            ink = (25, 22, 20) if lum > 142 else (255, 255, 255)
            cell_font = f_cell if len(disp) <= 3 else (f_cell_4 if len(disp) == 4 else f_cell_5)
            draw.text((x0 + cell_px / 2, y0 + cell_px / 2), disp, fill=ink, font=cell_font, anchor="mm")

    # 网格线（1格浅灰 / 5格中灰 / 10格加粗）
    for c in range(w + 1):
        x = gx0 + c * cell_px
        if c % 10 == 0:
            col, width_px = (55, 48, 43), 2
        elif c % 5 == 0:
            col, width_px = (125, 115, 106), 1
        else:
            col, width_px = (210, 202, 193), 1
        draw.line([(x, gy0), (x, gy0 + grid_px_h)], fill=col, width=width_px)

    for r in range(h + 1):
        y = gy0 + r * cell_px
        if r % 10 == 0:
            col, width_px = (55, 48, 43), 2
        elif r % 5 == 0:
            col, width_px = (125, 115, 106), 1
        else:
            col, width_px = (210, 202, 193), 1
        draw.line([(gx0, y), (gx0 + grid_px_w, y)], fill=col, width=width_px)

    # 行列标尺
    for c in range(w):
        cx = gx0 + c * cell_px + cell_px / 2
        lbl = str(c + 1)
        if w <= 56 or (c + 1) % 2 == 1 or (c + 1) % 5 == 0:
            draw.text((cx, gy0 - 12), lbl, fill=(95, 86, 78), font=f_axis, anchor="mm")
            draw.text((cx, gy0 + grid_px_h + 12), lbl, fill=(95, 86, 78), font=f_axis, anchor="mm")

    for r in range(h):
        cy = gy0 + r * cell_px + cell_px / 2
        lbl = str(r + 1)
        if h <= 56 or (r + 1) % 2 == 1 or (r + 1) % 5 == 0:
            draw.text((gx0 - 15, cy), lbl, fill=(95, 86, 78), font=f_axis, anchor="mm")
            draw.text((gx0 + grid_px_w + 15, cy), lbl, fill=(95, 86, 78), font=f_axis, anchor="mm")

    # 右侧采购与色卡图例栏
    lx0 = gx0 + grid_px_w + ruler + legend_gap
    ly0 = gy0
    draw.rounded_rectangle(
        [lx0, ly0, lx0 + legend_w, ly0 + legend_content_h],
        radius=12,
        fill=(255, 253, 249),
        outline=(225, 216, 204),
        width=1,
    )
    leg_hdr = (
        f"{brand_title} BOM ({bom['color_count']} Colors)"
        if is_en else f"{brand_title} 采购清单（{bom['color_count']} 色）"
    )
    leg_sub = (
        f"{bom['total_beads']} beads · +10% Spare Rec: {bom['total_spare_beads']}"
        if is_en else f"实拼 {bom['total_beads']} 颗 · 含10%备豆建议 {bom['total_spare_beads']} 颗"
    )
    draw.text((lx0 + 16, ly0 + 16), leg_hdr, fill=(35, 31, 29), font=f_leg_hdr)
    draw.text((lx0 + 16, ly0 + 38), leg_sub, fill=(107, 98, 91), font=_load_font(11))

    for i, item in enumerate(bom["items"]):
        iy = ly0 + 64 + i * row_h
        cr, cg, cb = item["rgb"]
        draw.rounded_rectangle(
            [lx0 + 16, iy + 3, lx0 + 36, iy + row_h - 3],
            radius=4,
            fill=(cr, cg, cb),
            outline=(180, 172, 162),
        )
        code_txt = item["display_code"]
        if target_brand != "MARD":
            code_txt = f"{code_txt} ({item['mard_code']})"
        draw.text((lx0 + 44, iy + row_h / 2), code_txt, fill=(35, 31, 29), font=f_leg_b, anchor="lm")
        color_name = (item.get("name_en") or item["name_zh"])[:14] if is_en else item["name_zh"][:7]
        draw.text((lx0 + 160, iy + row_h / 2), color_name, fill=(107, 98, 91), font=f_leg, anchor="lm")
        qty_txt = f"{item['count']} (+{item['spare_count']})" if is_en else f"{item['count']} 颗 (备{item['spare_count']})"
        draw.text(
            (lx0 + legend_w - 16, iy + row_h / 2),
            qty_txt,
            fill=(35, 31, 29),
            font=f_leg_b,
            anchor="rm",
        )

    out_buf = io.BytesIO()
    img.save(out_buf, format="PNG")
    data = out_buf.getvalue()
    if out_path is not None:
        Path(out_path).write_bytes(data)
    return data


def render_baked_preview_jpg(
    grid: list[list[str | None]],
    cell_px: int = 20,
    seed: int = 42,
    out_path: str | Path | None = None,
) -> bytes:
    """渲染真实热熨平融质感 JPG 预览图（纯内存编码并自适应超大画布上限，秒级出图）。"""
    idx_grid, mask, pal = grid_to_idx_mask(grid)
    h, w = idx_grid.shape
    eff_px = min(cell_px, max(10, 1440 // max(1, w, h))) if max(w, h) > 72 else cell_px
    buf = io.BytesIO()
    render_baked_flat_melt_preview(idx_grid, mask, pal, buf, cell_px=eff_px, seed=seed)
    data = buf.getvalue()
    if out_path is not None:
        Path(out_path).write_bytes(data)
    return data


def export_bom_csv_bytes(
    grid: list[list[str | None]],
    brand: str = DEFAULT_BRAND,
    lang: str = "zh",
) -> bytes:
    """导出包含当前品牌、MARD基准与全 9 大国内外品牌对照的 UTF-8-SIG 采购清单 CSV。"""
    is_en = str(lang).lower().startswith("en")
    bom = compute_bom(grid, brand=brand)
    target_brand = bom["brand"]
    buf = io.StringIO()
    writer = csv.writer(buf)
    if is_en:
        writer.writerow(
            [
                f"Active Code ({target_brand})",
                "MARD Canonical",
                "Series",
                "English Name",
                "Chinese Name",
                "HEX",
                "Bead Count",
                "Spare +10%",
                "MARD",
                "COCO",
                "Manman",
                "Panpan",
                "Mixiaowo",
                "Perler",
                "Hama",
                "Artkal-C",
                "Artkal-S",
            ]
        )
    else:
        writer.writerow(
            [
                f"当前品牌({target_brand})色号",
                "MARD基准色号",
                "色系",
                "中文色名",
                "英文色名",
                "HEX",
                "实拼颗数",
                "建议采购含10%备豆",
                "MARD",
                "COCO",
                "漫漫",
                "盼盼",
                "咪小窝",
                "Perler",
                "Hama",
                "Artkal-C",
                "Artkal-S",
            ]
        )
    for item in bom["items"]:
        b = item["brands"]
        writer.writerow(
            [
                item["display_code"],
                item["mard_code"],
                item["series"],
                item.get("name_en", "") if is_en else item["name_zh"],
                item["name_zh"] if is_en else item.get("name_en", ""),
                item["hex"],
                item["count"],
                item["spare_count"],
                b.get("MARD", ""),
                b.get("COCO", ""),
                b.get("漫漫", ""),
                b.get("盼盼", ""),
                b.get("咪小窝", ""),
                b.get("PERLER", ""),
                b.get("HAMA", ""),
                b.get("ARTKAL_C", ""),
                b.get("ARTKAL_S", ""),
            ]
        )
    return buf.getvalue().encode("utf-8-sig")


def export_1to1_pdf_bytes(
    grid: list[list[str | None]],
    title: str = "豆绘工坊拼豆图纸",
    brand: str = DEFAULT_BRAND,
    bead_mm: float = DEFAULT_BEAD_MM,
    paper_format: str = "A4",
    lang: str = "zh",
) -> bytes:
    """生成支持 A4 (210×297mm) 与美规 US Letter (8.5×11\") 的 1:1 物理原比例可打印垫板 PDF。"""
    from .standards import PAPER_FORMATS

    is_en = str(lang).lower().startswith("en")
    fmt_key = str(paper_format).upper()
    fmt = PAPER_FORMATS.get(fmt_key, PAPER_FORMATS["A4"])
    # Render at 150 DPI so 1mm = 150 / 25.4 px -> crisp edges & fast browser PDF generation
    dpi = 150.0
    px_per_pt = dpi / 72.0
    px_per_mm = dpi / 25.4
    page_w = int(round(fmt["width_pt"] * px_per_pt))
    page_h = int(round(fmt["height_pt"] * px_per_pt))
    pitch_px = float(bead_mm) * px_per_mm
    margin_px = int(round(28 * px_per_pt))
    header_px = int(round(44 * px_per_pt))

    bom = compute_bom(grid, brand=brand, bead_mm=bead_mm)
    phys = bom["physical"]
    w, h = phys["width"], phys["height"]
    target_brand = bom["brand"]
    _, code_to_entry, _, _, _ = get_palette_maps()

    cols_per_page = max(10, int((page_w - margin_px * 2) / pitch_px))
    rows_per_page = max(10, int((page_h - margin_px * 2 - header_px) / pitch_px))
    pages_x = max(1, math.ceil(w / cols_per_page))
    pages_y = max(1, math.ceil(h / rows_per_page))

    f_title = _load_font(22, bold=True)
    f_sub = _load_font(15, bold=False)
    f_code = _load_font(max(7, int(pitch_px * 0.30)), bold=True, mono=True)
    f_code_sm = _load_font(max(6, int(pitch_px * 0.21)), bold=True, mono=True)

    pages: list[Image.Image] = []
    board_span = phys["board_size"]
    for py in range(pages_y):
        for px_i in range(pages_x):
            page = Image.new("RGB", (page_w, page_h), (255, 255, 255))
            draw = ImageDraw.Draw(page)
            c0 = px_i * cols_per_page
            c1 = min(w, c0 + cols_per_page)
            r0 = py * rows_per_page
            r1 = min(h, r0 + rows_per_page)
            hdr = (
                f"{title} · 1:1 Mat ({bead_mm}mm / {target_brand} / {fmt['key']}) [Tile {py + 1}-{px_i + 1}]"
                if is_en
                else f"{title} · 1:1 真尺寸垫板 ({bead_mm}mm / {target_brand} / {fmt['key']}) [分块 {py + 1}-{px_i + 1}]"
            )
            sub = (
                f"Print 100% Actual Size · Rows {r0 + 1}-{r1}, Cols {c0 + 1}-{c1} · Seam = {board_span}x{board_span} board"
                if is_en
                else f"打印选「100%原比例/实际大小」· 第{r0 + 1}~{r1}行 / 第{c0 + 1}~{c1}列 · 红线为{board_span}×{board_span}拼板接缝"
            )
            draw.text((margin_px, margin_px), hdr, fill=(35, 31, 29), font=f_title)
            draw.text((margin_px, margin_px + 28), sub, fill=(107, 98, 91), font=f_sub)

            gx0 = float(margin_px)
            gy0 = float(margin_px + header_px)
            span_w = (c1 - c0) * pitch_px
            span_h = (r1 - r0) * pitch_px
            for r in range(r0, r1):
                y = gy0 + (r - r0) * pitch_px
                for c in range(c0, c1):
                    x = gx0 + (c - c0) * pitch_px
                    cell = grid[r][c] if c < len(grid[r]) else None
                    if not cell:
                        continue
                    entry = code_to_entry.get(normalize_mard_code(str(cell)))
                    if not entry:
                        continue
                    cr, cg, cb = entry["rgb"]
                    draw.rectangle([x, y, x + pitch_px, y + pitch_px], fill=(cr, cg, cb))
                    disp = entry["brands"].get(target_brand, entry["code"])
                    ink = (25, 22, 20) if (0.299 * cr + 0.587 * cg + 0.114 * cb) > 142 else (255, 255, 255)
                    draw.text(
                        (x + pitch_px / 2, y + pitch_px / 2),
                        disp,
                        fill=ink,
                        font=f_code if len(disp) <= 3 else f_code_sm,
                        anchor="mm",
                    )

            for c in range(c0, c1 + 1):
                x = gx0 + (c - c0) * pitch_px
                if 0 < c < w and c % board_span == 0:
                    draw.line([(x, gy0), (x, gy0 + span_h)], fill=(201, 90, 58), width=3)
                elif c % 10 == 0:
                    draw.line([(x, gy0), (x, gy0 + span_h)], fill=(65, 58, 53), width=2)
                else:
                    draw.line([(x, gy0), (x, gy0 + span_h)], fill=(210, 204, 198), width=1)
            for r in range(r0, r1 + 1):
                y = gy0 + (r - r0) * pitch_px
                if 0 < r < h and r % board_span == 0:
                    draw.line([(gx0, y), (gx0 + span_w, y)], fill=(201, 90, 58), width=3)
                elif r % 10 == 0:
                    draw.line([(gx0, y), (gx0 + span_w, y)], fill=(65, 58, 53), width=2)
                else:
                    draw.line([(gx0, y), (gx0 + span_w, y)], fill=(210, 204, 198), width=1)

            cal_y = min(float(page_h - 30), gy0 + span_h + 22.0)
            two_cm = 20.0 * px_per_mm
            draw.line([(gx0, cal_y), (gx0 + two_cm, cal_y)], fill=(35, 31, 29), width=2)
            draw.line([(gx0, cal_y - 6), (gx0, cal_y + 6)], fill=(35, 31, 29), width=2)
            draw.line([(gx0 + two_cm, cal_y - 6), (gx0 + two_cm, cal_y + 6)], fill=(35, 31, 29), width=2)
            cal_lbl = (
                f"2.0 cm Scale Check ({bom['total_beads']} beads)"
                if is_en
                else f"2.0 cm 打印校准尺 · 共 {bom['total_beads']} 颗"
            )
            draw.text((gx0 + two_cm + 10, cal_y - 8), cal_lbl, fill=(35, 31, 29), font=f_sub)
            pages.append(page)

    pdf_buf = io.BytesIO()
    pages[0].save(pdf_buf, format="PDF", resolution=dpi, save_all=True, append_images=pages[1:])
    return pdf_buf.getvalue()
