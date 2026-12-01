# -*- coding: utf-8 -*-
"""
国内拼豆物理规格与五大品牌通用标准定义。
以 2.6mm 融合豆（mini 豆）+ MARD 221 常规纯色为主基准，兼容 COCO / 漫漫 / 盼盼 / 咪小窝。
"""

from __future__ import annotations

import math
from pathlib import Path
from typing import Any

PROJECT_ROOT = Path(__file__).resolve().parent.parent

DOMESTIC_BRANDS: tuple[str, ...] = ("MARD", "COCO", "漫漫", "盼盼", "咪小窝")
OVERSEAS_BRANDS: tuple[str, ...] = ("PERLER", "HAMA", "ARTKAL_C", "ARTKAL_S")
ALL_BRANDS: tuple[str, ...] = DOMESTIC_BRANDS + OVERSEAS_BRANDS
BRAND_DISPLAY_NAMES: dict[str, dict[str, str]] = {
    "MARD": {"zh": "MARD", "en": "MARD"},
    "COCO": {"zh": "COCO", "en": "COCO"},
    "漫漫": {"zh": "漫漫", "en": "Manman"},
    "盼盼": {"zh": "盼盼", "en": "Panpan"},
    "咪小窝": {"zh": "咪小窝", "en": "Mixiaowo"},
    "PERLER": {"zh": "Perler (美规)", "en": "Perler (US)"},
    "HAMA": {"zh": "Hama Midi (欧规)", "en": "Hama Midi (EU)"},
    "ARTKAL_C": {"zh": "Artkal-C (2.6mm)", "en": "Artkal-C (2.6mm)"},
    "ARTKAL_S": {"zh": "Artkal-S (5.0mm)", "en": "Artkal-S (5.0mm)"},
}
PAPER_FORMATS: dict[str, dict[str, Any]] = {
    "A4": {"key": "A4", "label_zh": "A4 (210×297mm)", "label_en": "A4 (210×297mm)", "width_pt": 595, "height_pt": 842},
    "LETTER": {"key": "LETTER", "label_zh": "US Letter (8.5×11\")", "label_en": "US Letter (8.5×11\")", "width_pt": 612, "height_pt": 792},
}
DEFAULT_BRAND: str = "MARD"
DEFAULT_BEAD_MM: float = 2.6
DEFAULT_BOARD_SIZE: int = 52
DEFAULT_SPARE_RATIO: float = 0.10

BEAD_SPECS: dict[str, dict[str, Any]] = {
    "2.6mm": {
        "mm": 2.6,
        "label": "2.6mm 融合豆（国内主流 / Artkal-C）",
        "label_en": "2.6mm Mini Beads (MARD / Artkal-C)",
        "short_label": "2.6mm 融合豆",
        "short_label_en": "2.6mm Mini",
        "default_board": 52,
    },
    "5.0mm": {
        "mm": 5.0,
        "label": "5.0mm 大豆（Perler / Hama Midi）",
        "label_en": "5.0mm Midi Beads (Perler / Hama)",
        "short_label": "5.0mm 大豆",
        "short_label_en": "5.0mm Midi",
        "default_board": 29,
    },
}

BOARD_PRESETS: list[dict[str, Any]] = [
    {
        "id": "mini_29",
        "label": "29×29 迷你板 / Perler标准板",
        "label_en": "29×29 Standard Pegboard",
        "w": 29,
        "h": 29,
        "desc": "挂件 / Perler·Hama 5mm 标准单板",
        "desc_en": "Keychain / Classic Perler & Hama 1-board",
    },
    {
        "id": "cutout_40",
        "label": "40×40 异形小图",
        "label_en": "40×40 Sprite",
        "w": 40,
        "h": 40,
        "desc": "手拼轻松 · 适合异形描边",
        "desc_en": "Clean small sprite with optional outline",
    },
    {
        "id": "medium_48",
        "label": "48×48 精致中图",
        "label_en": "48×48 Detailed Mid",
        "w": 48,
        "h": 48,
        "desc": "单块 52 大板轻松容纳",
        "desc_en": "Fits comfortably on 1× 52-peg Mini board",
    },
    {
        "id": "standard_52",
        "label": "52×52 标准大板",
        "label_en": "52×52 Full Mini Board",
        "w": 52,
        "h": 52,
        "desc": "2.6mm 单板满格基准",
        "desc_en": "Full 52×52 mini-bead pegboard standard",
    },
    {
        "id": "fine_72",
        "label": "72×72 高精大图",
        "label_en": "72×72 Fine Portrait",
        "w": 72,
        "h": 72,
        "desc": "约 2×2 拼板 · 照片高还原",
        "desc_en": "Multi-board HD portrait & crisp eyes",
    },
]


def calc_physical_spec(
    width: int,
    height: int,
    bead_mm: float = DEFAULT_BEAD_MM,
    board_size: int | None = None,
) -> dict[str, Any]:
    """根据网格行列数与豆径（2.6mm 或 5.0mm）计算成品厘米数和拼板需求。"""
    w = max(1, int(width))
    h = max(1, int(height))
    mm = float(bead_mm) if bead_mm in (2.6, 5.0) else DEFAULT_BEAD_MM
    if board_size is None:
        board = 29 if abs(mm - 5.0) < 0.2 else 52
    else:
        board = max(1, int(board_size))

    boards_x = math.ceil(w / board)
    boards_y = math.ceil(h / board)
    w_cm = round(w * mm / 10.0, 1)
    h_cm = round(h * mm / 10.0, 1)
    return {
        "width": w,
        "height": h,
        "bead_mm": mm,
        "board_size": board,
        "width_cm": w_cm,
        "height_cm": h_cm,
        "width_in": round(w * mm / 25.4, 2),
        "height_in": round(h * mm / 25.4, 2),
        "boards_x": boards_x,
        "boards_y": boards_y,
        "total_boards": boards_x * boards_y,
        "fits_single_52": bool(w <= 52 and h <= 52),
        "fits_single_29": bool(w <= 29 and h <= 29),
    }
