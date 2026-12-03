# -*- coding: utf-8 -*-
"""
国内主流拼豆统一核心库（2.6mm 融合豆 + MARD 221 主基准 + 五大品牌映射 + 52×52 / 29×29 拼板规范）。
"""

from .standards import (
    ALL_BRANDS,
    BEAD_SPECS,
    BOARD_PRESETS,
    BRAND_DISPLAY_NAMES,
    DEFAULT_BEAD_MM,
    DEFAULT_BOARD_SIZE,
    DEFAULT_BRAND,
    DEFAULT_SPARE_RATIO,
    DOMESTIC_BRANDS,
    OVERSEAS_BRANDS,
    PAPER_FORMATS,
    PROJECT_ROOT,
    calc_physical_spec,
)
from .palette import (
    GREEN_CAST_TRAP_CODES,
    delta_e2000_matrix,
    filter_palette_subset,
    get_overseas_entry,
    get_palette_maps,
    load_overseas_palettes,
    load_standard_palette,
    lookup_color_brands,
    normalize_mard_code,
    translate_code,
)
from .ai_redraw import (
    SDXL_NEGATIVE_PROMPT,
    build_pixel_art_prompt,
    build_sdxl_pixel_prompt,
    summarize_prompt_tag,
)
from .pipeline import convert_image
from .pixel_align import align_pixel_art_to_grid, detect_pixel_art_grid
from .pixel_cel import convert_pixel_art_cel
from .exporter import (
    compute_bom,
    export_1to1_pdf_bytes,
    export_bom_csv_bytes,
    grid_to_idx_mask,
    idx_mask_to_grid,
    load_pindou_json,
    render_baked_preview_jpg,
    render_brand_sheet_png,
    save_pindou_json,
)

__all__ = [
    "ALL_BRANDS",
    "BEAD_SPECS",
    "BOARD_PRESETS",
    "BRAND_DISPLAY_NAMES",
    "DEFAULT_BEAD_MM",
    "DEFAULT_BOARD_SIZE",
    "DEFAULT_BRAND",
    "DEFAULT_SPARE_RATIO",
    "DOMESTIC_BRANDS",
    "GREEN_CAST_TRAP_CODES",
    "OVERSEAS_BRANDS",
    "PAPER_FORMATS",
    "PROJECT_ROOT",
    "SDXL_NEGATIVE_PROMPT",
    "align_pixel_art_to_grid",
    "build_pixel_art_prompt",
    "build_sdxl_pixel_prompt",
    "calc_physical_spec",
    "summarize_prompt_tag",
    "compute_bom",
    "convert_image",
    "convert_pixel_art_cel",
    "delta_e2000_matrix",
    "detect_pixel_art_grid",
    "export_1to1_pdf_bytes",
    "export_bom_csv_bytes",
    "filter_palette_subset",
    "get_overseas_entry",
    "get_palette_maps",
    "grid_to_idx_mask",
    "idx_mask_to_grid",
    "load_overseas_palettes",
    "load_pindou_json",
    "load_standard_palette",
    "lookup_color_brands",
    "normalize_mard_code",
    "render_baked_preview_jpg",
    "render_brand_sheet_png",
    "save_pindou_json",
    "translate_code",
]
