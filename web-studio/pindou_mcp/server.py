# -*- coding: utf-8 -*-
"""
豆绘工坊（Pindou Studio）拼豆图纸无损操作 MCP Server（stdio 传输）。
支持「算法直出 → 人脸定位 → 三联视觉巡检 → 像素级 MARD 精修 → Undo/Redo → 无损导出」。
"""

from __future__ import annotations

import argparse
import os
from pathlib import Path
import sys
from typing import Any

_WEB_STUDIO_ROOT = Path(__file__).resolve().parent.parent
if str(_WEB_STUDIO_ROOT) not in sys.path:
    sys.path.insert(0, str(_WEB_STUDIO_ROOT))

from mcp.server.fastmcp import FastMCP  # noqa: E402

from pindou_mcp.session import SessionManager  # noqa: E402


def build_server(data_dir: str | Path) -> FastMCP:
    """构建并注册全部 15 个拼豆图纸操作工具的 FastMCP Server 实例。"""
    mgr = SessionManager(data_dir)
    mcp = FastMCP(
        "pindou-studio",
        instructions=(
            "Pindou Studio lossless bead pattern MCP server. CRITICAL USER-BOX RULE: "
            "AI must ONLY edit inside the user-selected `edit_roi` (`edit_roi_locked=True`) — never touch outside background/clothes/body. "
            "If `needs_user_edit_roi` is true on a new session, ask the user to box the face (or confirm the suggested `faces[0].roi`) and lock it via `set_edit_roi` BEFORE editing. "
            "Workflow: 1) create_pattern_from_image / open_pattern_file; 2) confirm/lock `set_edit_roi` -> `inspect_region` + `read_file`; "
            "3) `search_palette` -> `paint_cells` / `draw_shape` / `replace_color` / `copy_region` inside locked ROI; "
            "4) `inspect_region` verify (`undo_pattern` if needed); 5) `export_pattern`."
        ),
    )

    @mcp.tool()
    def create_pattern_from_image(
        image_path: str,
        target_w: int = 52,
        target_h: int = 0,
        mode: str = "photo_fusion",
        max_colors: int = 32,
        remove_bg: bool = False,
        focus_face: bool = False,
        face_box: list[float] | None = None,
        edit_box: list[float] | None = None,
        name: str | None = None,
    ) -> dict[str, Any]:
        """Generate a lossless bead pattern session from a photo or pixel-art image. Pass `edit_box` [x0,y0,x1,y1] to lock AI edits strictly inside the user-boxed region while keeping the full portrait."""
        return mgr.create_pattern_from_image(
            image_path=image_path,
            target_w=target_w,
            target_h=target_h,
            mode=mode,
            max_colors=max_colors,
            remove_bg=remove_bg,
            focus_face=focus_face,
            face_box=face_box,
            edit_box=edit_box,
            name=name,
        )

    @mcp.tool()
    def open_pattern_file(
        file_path: str,
        source_image_path: str | None = None,
        edit_roi: list[int] | None = None,
        edit_norm_box: list[float] | None = None,
        lock_edits: bool = True,
        name: str | None = None,
    ) -> dict[str, Any]:
        """Open an existing lossless `.pindou.json` or 1:1 `.png` bead pattern into an editable session (inherits embedded user edit_roi lock)."""
        return mgr.open_pattern_file(
            file_path=file_path,
            source_image_path=source_image_path,
            edit_roi=edit_roi,
            edit_norm_box=edit_norm_box,
            lock_edits=lock_edits,
            name=name,
        )

    @mcp.tool()
    def set_edit_roi(
        session_id: str,
        roi: list[int] | None = None,
        norm_box: list[float] | None = None,
        use_detected_face_index: int | None = None,
        lock_edits: bool = True,
    ) -> dict[str, Any]:
        """Set and lock/unlock the permitted AI edit region (`edit_roi` = `[r0, c0, r1, c1]` or normalized `[x0, y0, x1, y1]`). When locked, edits outside this box are rejected."""
        return mgr.set_edit_roi(
            session_id=session_id,
            roi=roi,
            norm_box=norm_box,
            use_detected_face_index=use_detected_face_index,
            lock_edits=lock_edits,
        )

    @mcp.tool()
    def create_blank_canvas(
        width: int,
        height: int,
        bg_code: str | None = None,
        name: str = "空白拼豆画布",
    ) -> dict[str, Any]:
        """Create a blank or solid-MARD-filled bead canvas session."""
        return mgr.create_blank_canvas(width=width, height=height, bg_code=bg_code, name=name)

    @mcp.tool()
    def list_sessions() -> list[dict[str, Any]]:
        """List saved bead pattern editing sessions in the workspace."""
        return mgr.list_sessions()

    @mcp.tool()
    def get_session_info(session_id: str) -> dict[str, Any]:
        """Return full metadata, dimensions, top BOM colors, detected face ROIs, and undo/redo history."""
        return mgr.get_session_info(session_id=session_id)

    @mcp.tool()
    def detect_face_regions(session_id: str) -> dict[str, Any]:
        """Detect human/animal/anime faces on the session's source image and map landmarks + recommended ROIs onto grid coordinates."""
        return mgr.detect_face_regions(session_id=session_id)

    @mcp.tool()
    def inspect_region(
        session_id: str,
        r0: int | None = None,
        c0: int | None = None,
        r1: int | None = None,
        c1: int | None = None,
        include_grid_rows: bool = True,
    ) -> dict[str, Any]:
        """Render the 4-panel AI visual inspection PNG (Source+Grid | Uncapped MARD 221 Ref | Current MARD Grid | Baked Preview). Defaults to the user's locked `edit_roi` if coordinates are omitted."""
        return mgr.inspect_region(
            session_id=session_id,
            r0=r0,
            c0=c0,
            r1=r1,
            c1=c1,
            include_grid_rows=include_grid_rows,
        )

    @mcp.tool()
    def search_palette(
        query: str | None = None,
        rgb: list[int] | None = None,
        hex_color: str | None = None,
        reference_code: str | None = None,
        variant: str | None = None,
        limit: int = 12,
        brand: str = "MARD",
    ) -> list[dict[str, Any]]:
        """Search the canonical 221-color palette by keyword, RGB/HEX CIEDE2000 proximity, or darker/lighter/warmer/cooler variants of a reference MARD code."""
        return mgr.search_palette(
            query=query,
            rgb=rgb,
            hex_color=hex_color,
            reference_code=reference_code,
            variant=variant,
            limit=limit,
            brand=brand,
        )

    @mcp.tool()
    def paint_cells(
        session_id: str,
        edits: list[dict[str, Any]],
        note: str = "paint_cells",
    ) -> dict[str, Any]:
        """Batch paint exact cells `[{'r': int, 'c': int, 'code': str|None}, ...]` with canonical MARD validation & undo snapshot."""
        return mgr.paint_cells(session_id=session_id, edits=edits, note=note)

    @mcp.tool()
    def draw_shape(
        session_id: str,
        shape: str,
        code: str | None,
        r0: int,
        c0: int,
        r1: int | None = None,
        c1: int | None = None,
        note: str | None = None,
    ) -> dict[str, Any]:
        """Draw geometric primitives or flood fill (`line`, `rect`, `filled_rect`, `ellipse`, `filled_ellipse`, `flood_fill`)."""
        return mgr.draw_shape(session_id=session_id, shape=shape, code=code, r0=r0, c0=c0, r1=r1, c1=c1, note=note)

    @mcp.tool()
    def replace_color(
        session_id: str,
        old_code: str | None,
        new_code: str | None,
        roi: list[int] | None = None,
        note: str | None = None,
    ) -> dict[str, Any]:
        """Replace all cells matching old_code with new_code globally or within optional `[r0, c0, r1, c1]` ROI."""
        return mgr.replace_color(session_id=session_id, old_code=old_code, new_code=new_code, roi=roi, note=note)

    @mcp.tool()
    def copy_region(
        session_id: str,
        src_roi: list[int],
        dst_r: int,
        dst_c: int,
        flip_x: bool = False,
        flip_y: bool = False,
        skip_empty: bool = False,
        note: str = "copy_region",
    ) -> dict[str, Any]:
        """Copy (optionally mirror flip_x/flip_y) cells from src_roi `[r0, c0, r1, c1]` to `(dst_r, dst_c)`."""
        return mgr.copy_region(
            session_id=session_id,
            src_roi=src_roi,
            dst_r=dst_r,
            dst_c=dst_c,
            flip_x=flip_x,
            flip_y=flip_y,
            skip_empty=skip_empty,
            note=note,
        )

    @mcp.tool()
    def undo_pattern(session_id: str, steps: int = 1) -> dict[str, Any]:
        """Undo the last N edits on the pattern session."""
        return mgr.undo(session_id=session_id, steps=steps)

    @mcp.tool()
    def redo_pattern(session_id: str, steps: int = 1) -> dict[str, Any]:
        """Redo N previously undone edits on the pattern session."""
        return mgr.redo(session_id=session_id, steps=steps)

    @mcp.tool()
    def export_pattern(
        session_id: str,
        out_dir: str | None = None,
        formats: list[str] | None = None,
        brand: str = "MARD",
        bead_mm: float = 2.6,
        paper_format: str = "A4",
        lang: str = "zh",
    ) -> dict[str, Any]:
        """Export lossless deliverables (`pindou_json`, `lossless_png`, `baked_jpg`, `sheet_png`, `pdf`, `bom_csv`)."""
        return mgr.export_pattern(
            session_id=session_id,
            out_dir=out_dir,
            formats=formats,
            brand=brand,
            bead_mm=bead_mm,
            paper_format=paper_format,
            lang=lang,
        )

    return mcp


def main(argv: list[str] | None = None) -> None:
    default_dir = os.environ.get("PINDOU_MCP_DATA_DIR") or str(_WEB_STUDIO_ROOT.parent / "scratch" / "mcp_data")
    ap = argparse.ArgumentParser(description="Run Pindou Studio lossless pattern MCP server over stdio.")
    ap.add_argument("--data-dir", default=default_dir, help="Directory for persistent editing sessions & renders")
    args = ap.parse_args(argv)
    server = build_server(args.data_dir)
    server.run(transport="stdio")


if __name__ == "__main__":
    main()
