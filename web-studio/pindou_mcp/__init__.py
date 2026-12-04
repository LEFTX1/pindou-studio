# -*- coding: utf-8 -*-
"""
豆绘工坊拼豆图纸 MCP 引擎：无损 `.pindou.json` / 1:1 无损 PNG 存取、4 联 AI 视觉巡检、
色卡语义检索与像素级无损编辑（支持完整 Undo/Redo 与多格式图纸导出）。
"""

from .inspector import (
    compute_source_mard_grid,
    load_lossless_png,
    render_inspection_sheet,
    render_lossless_png,
    summarize_roi_palette,
)
from .session import SessionManager

__all__ = [
    "SessionManager",
    "compute_source_mard_grid",
    "load_lossless_png",
    "render_inspection_sheet",
    "render_lossless_png",
    "summarize_roi_palette",
]
