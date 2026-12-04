# -*- coding: utf-8 -*-
"""拼豆图纸无损编辑会话管理器（会话持久化 / 人脸区域定位 / 色卡检索 / 像素级工具 / Undo-Redo / 多格式导出）。"""

from __future__ import annotations

from collections import deque
from datetime import datetime
import json
from pathlib import Path
from typing import Any, Iterable
import uuid

import numpy as np
from PIL import Image
from skimage import color as skcolor

from pindou_core.exporter import (
    compute_bom,
    export_1to1_pdf_bytes,
    export_bom_csv_bytes,
    load_pindou_json,
    render_baked_preview_jpg,
    render_brand_sheet_png,
    save_pindou_json,
)
from pindou_core.face_landmarks import detect_all_faces
from pindou_core.palette import delta_e2000_matrix, get_palette_maps, normalize_mard_code, translate_code
from pindou_core.pipeline import convert_image

from .inspector import (
    compute_source_mard_grid,
    load_lossless_png,
    render_inspection_sheet,
    render_lossless_png,
    summarize_roi_palette,
)
from .roi_guard import (
    check_edit_roi_guard,
    clamp_grid_roi,
    grid_roi_to_norm_box,
    intersect_rois,
    norm_box_to_grid_roi,
)


def _now_str() -> str:
    return datetime.now().strftime("%Y-%m-%d %H:%M:%S")


def _validate_code(code: str | None) -> str | None:
    if code is None:
        return None
    clean = str(code).strip()
    if not clean or clean.upper() in ("NONE", "EMPTY", "NULL", "·"):
        return None
    norm = normalize_mard_code(clean)
    _, code_to_entry, _, _, _ = get_palette_maps()
    if norm not in code_to_entry:
        raise ValueError(f"Unknown MARD color code: {code!r}")
    return norm


def _bresenham(r0: int, c0: int, r1: int, c1: int) -> list[tuple[int, int]]:
    pts: list[tuple[int, int]] = []
    dr = abs(r1 - r0)
    dc = abs(c1 - c0)
    sr = 1 if r0 < r1 else -1
    sc = 1 if c0 < c1 else -1
    err = dr - dc
    r, c = r0, c0
    while True:
        pts.append((r, c))
        if r == r1 and c == c1:
            break
        e2 = 2 * err
        if e2 > -dc:
            err -= dc
            r += sr
        if e2 < dr:
            err += dr
            c += sc
    return pts


class SessionManager:
    """管理无损拼豆图纸工作区会话（磁盘持久化，支持多步 Undo/Redo 与视觉巡检）。"""

    def __init__(self, data_dir: str | Path) -> None:
        self.data_dir = Path(data_dir).resolve()
        self.sessions_dir = self.data_dir / "sessions"
        self.sessions_dir.mkdir(parents=True, exist_ok=True)

    def _sdir(self, session_id: str) -> Path:
        clean = str(session_id or "").strip()
        if not clean or any(sep in clean for sep in ("/", "\\", "..")):
            raise ValueError(f"Invalid session_id: {session_id!r}")
        sdir = self.sessions_dir / clean
        if not sdir.is_dir():
            raise FileNotFoundError(f"Session not found: {session_id!r}")
        return sdir

    def _load_meta(self, sdir: Path) -> dict[str, Any]:
        return json.loads((sdir / "meta.json").read_text(encoding="utf-8"))

    def _save_meta(self, sdir: Path, meta: dict[str, Any]) -> None:
        (sdir / "meta.json").write_text(json.dumps(meta, ensure_ascii=False, indent=2), encoding="utf-8")

    def _step_path(self, sdir: Path, idx: int) -> Path:
        return sdir / "history" / f"step_{idx:03d}.json"

    def _load_current_grid(self, sdir: Path, meta: dict[str, Any]) -> list[list[str | None]]:
        cursor = int(meta["history_cursor"])
        payload = json.loads(self._step_path(sdir, cursor).read_text(encoding="utf-8"))
        return payload["grid"]

    def _write_lossless_artifacts(self, sdir: Path, meta: dict[str, Any], grid: list[list[str | None]]) -> None:
        save_pindou_json(
            grid,
            name=meta["name"],
            out_path=sdir / "pattern.pindou.json",
            edit_roi=meta.get("edit_roi"),
            edit_norm_box=meta.get("edit_norm_box"),
        )
        render_lossless_png(grid, out_path=sdir / "pattern_1to1.png")

    def _guard_coords(self, meta: dict[str, Any], coords: Iterable[tuple[int, int]]) -> None:
        check_edit_roi_guard(meta, coords)

    def _commit_grid_step(
        self,
        sdir: Path,
        meta: dict[str, Any],
        grid: list[list[str | None]],
        note: str,
    ) -> int:
        cursor = int(meta["history_cursor"])
        history = meta["history"][: cursor + 1]
        # Clean obsolete redo steps if branching from middle of history
        for old_idx in range(cursor + 1, 999):
            old_p = self._step_path(sdir, old_idx)
            if not old_p.exists():
                break
            old_p.unlink()

        new_idx = len(history)
        (sdir / "history").mkdir(parents=True, exist_ok=True)
        self._step_path(sdir, new_idx).write_text(
            json.dumps({"grid": grid}, ensure_ascii=False, separators=(",", ":")),
            encoding="utf-8",
        )
        history.append({"index": new_idx, "note": note, "timestamp": _now_str()})
        meta["history"] = history
        meta["history_cursor"] = new_idx
        meta["updated_at"] = _now_str()
        meta["width"] = len(grid[0]) if grid else 0
        meta["height"] = len(grid)
        self._save_meta(sdir, meta)
        self._write_lossless_artifacts(sdir, meta, grid)
        return new_idx

    def _load_source_image(self, meta: dict[str, Any]) -> Image.Image | None:
        src_path = meta.get("source_image_path")
        if src_path and Path(src_path).is_file():
            return Image.open(src_path).convert("RGB")
        return None

    def _bom_summary(self, grid: list[list[str | None]], brand: str = "MARD", top_n: int = 12) -> dict[str, Any]:
        bom = compute_bom(grid, brand=brand)
        return {
            "brand": bom["brand"],
            "total_beads": bom["total_beads"],
            "color_count": bom["color_count"],
            "physical": bom["physical"],
            "top_colors": [
                {"code": it["display_code"], "name_zh": it["name_zh"], "hex": it["hex"], "count": it["count"]}
                for it in bom["items"][:top_n]
            ],
        }

    def _init_session(
        self,
        name: str,
        grid: list[list[str | None]],
        source_img: Image.Image | None = None,
        note: str = "initial",
        extra_meta: dict[str, Any] | None = None,
    ) -> dict[str, Any]:
        session_id = f"pindou_{datetime.now().strftime('%Y%m%d_%H%M%S')}_{uuid.uuid4().hex[:6]}"
        sdir = self.sessions_dir / session_id
        (sdir / "history").mkdir(parents=True, exist_ok=True)
        (sdir / "renders").mkdir(parents=True, exist_ok=True)

        src_save_path: str | None = None
        if source_img is not None:
            dest = sdir / "source.png"
            source_img.convert("RGB").save(dest, format="PNG")
            src_save_path = str(dest)

        h = len(grid)
        w = len(grid[0]) if h > 0 else 0
        self._step_path(sdir, 0).write_text(
            json.dumps({"grid": grid}, ensure_ascii=False, separators=(",", ":")),
            encoding="utf-8",
        )
        meta: dict[str, Any] = {
            "session_id": session_id,
            "name": name,
            "width": w,
            "height": h,
            "source_image_path": src_save_path,
            "created_at": _now_str(),
            "updated_at": _now_str(),
            "history_cursor": 0,
            "history": [{"index": 0, "note": note, "timestamp": _now_str()}],
        }
        if extra_meta:
            meta.update(extra_meta)
        self._save_meta(sdir, meta)
        self._write_lossless_artifacts(sdir, meta, grid)
        return self.get_session_info(session_id)

    def create_pattern_from_image(
        self,
        image_path: str | Path,
        target_w: int = 52,
        target_h: int = 0,
        mode: str = "photo_fusion",
        max_colors: int = 32,
        remove_bg: bool = False,
        focus_face: bool = False,
        face_box: tuple[float, float, float, float] | list[float] | None = None,
        edit_box: tuple[float, float, float, float] | list[float] | None = None,
        name: str | None = None,
    ) -> dict[str, Any]:
        """从本地照片/像素图算法直出并创建 100% 无损拼豆会话，同时定位人脸五官 ROI。"""
        p = Path(image_path)
        if not p.is_file():
            raise FileNotFoundError(f"Source image not found: {image_path}")

        im = Image.open(p).convert("RGB")
        tw = max(8, min(256, int(target_w)))
        th = int(target_h) if target_h and int(target_h) > 0 else max(8, min(256, round(tw * im.height / im.width)))
        box_tuple: tuple[float, float, float, float] | None = None
        if face_box is not None:
            if len(face_box) != 4:
                raise ValueError("face_box must contain exactly 4 normalized floats [x0, y0, x1, y1]")
            box_tuple = (float(face_box[0]), float(face_box[1]), float(face_box[2]), float(face_box[3]))

        res = convert_image(
            im,
            mode=mode,
            target_w=tw,
            target_h=th,
            max_colors=int(max_colors),
            remove_bg=bool(remove_bg),
            focus_face=bool(focus_face),
            face_box=box_tuple,
        )
        grid = res["grid"]
        gw_cur = len(grid[0]) if grid else 0
        gh_cur = len(grid)
        resolved_edit_roi: list[int] | None = None
        resolved_edit_box: list[float] | None = None
        if edit_box is not None and gw_cur > 0 and gh_cur > 0:
            resolved_edit_roi = norm_box_to_grid_roi(edit_box, gw_cur, gh_cur)
            resolved_edit_box = grid_roi_to_norm_box(resolved_edit_roi, gw_cur, gh_cur)

        crop_src = im
        if focus_face:
            faces_check = detect_all_faces(np.array(im))
            if box_tuple is not None:
                x0, y0, x1, y1 = box_tuple
                crop_src = im.crop((int(x0 * im.width), int(y0 * im.height), int(x1 * im.width), int(y1 * im.height)))
            elif faces_check and faces_check[0].bbox_reliable:
                bx, by, bw, bh = faces_check[0].bbox
                cx0 = max(0, int(bx - bw * 0.30))
                cy0 = max(0, int(by - bh * 0.35))
                cx1 = min(im.width, int(bx + bw * 1.30))
                cy1 = min(im.height, int(by + bh * 1.30))
                crop_src = im.crop((cx0, cy0, cx1, cy1))

        info = self._init_session(
            name=name or p.stem,
            grid=grid,
            source_img=crop_src,
            note=f"algo:{mode} {len(grid[0])}x{len(grid)} c={max_colors}",
            extra_meta={
                "mode": mode,
                "max_colors": int(max_colors),
                "original_image_path": str(p.resolve()),
                "edit_roi": resolved_edit_roi,
                "edit_norm_box": resolved_edit_box,
                "edit_roi_locked": bool(resolved_edit_roi is not None),
            },
        )
        sdir = self._sdir(info["session_id"])
        cell_px = max(8, min(18, 640 // max(1, info["width"], info["height"])))
        render_baked_preview_jpg(grid, cell_px=cell_px, seed=42, out_path=sdir / "renders" / "preview_full.jpg")
        info["preview_jpg_path"] = str(sdir / "renders" / "preview_full.jpg")
        return info

    def open_pattern_file(
        self,
        file_path: str | Path,
        source_image_path: str | Path | None = None,
        edit_roi: list[int] | None = None,
        edit_norm_box: list[float] | None = None,
        lock_edits: bool = True,
        name: str | None = None,
    ) -> dict[str, Any]:
        """导入已有 `.pindou.json` 或 1:1 `.png` 图纸进入无损会话（继承或锁定用户局部精修区）。"""
        p = Path(file_path)
        if not p.is_file():
            raise FileNotFoundError(f"Pattern file not found: {file_path}")

        src_img: Image.Image | None = None
        if source_image_path and Path(source_image_path).is_file():
            src_img = Image.open(source_image_path).convert("RGB")

        if p.suffix.lower() == ".png":
            loaded = load_lossless_png(p)
        else:
            loaded = load_pindou_json(p)

        grid = loaded["grid"]
        gh_cur = len(grid)
        gw_cur = len(grid[0]) if gh_cur > 0 else 0
        raw_roi = edit_roi if edit_roi is not None else loaded.get("edit_roi")
        raw_box = edit_norm_box if edit_norm_box is not None else loaded.get("edit_norm_box")
        resolved_roi: list[int] | None = None
        resolved_box: list[float] | None = None
        if raw_roi is not None and gw_cur > 0 and gh_cur > 0:
            resolved_roi = clamp_grid_roi(raw_roi, gw_cur, gh_cur)
            resolved_box = grid_roi_to_norm_box(resolved_roi, gw_cur, gh_cur)
        elif raw_box is not None and gw_cur > 0 and gh_cur > 0:
            resolved_roi = norm_box_to_grid_roi(raw_box, gw_cur, gh_cur)
            resolved_box = grid_roi_to_norm_box(resolved_roi, gw_cur, gh_cur)

        return self._init_session(
            name=name or loaded.get("name") or p.stem,
            grid=grid,
            source_img=src_img,
            note=f"opened:{p.name}",
            extra_meta={
                "opened_from": str(p.resolve()),
                "edit_roi": resolved_roi,
                "edit_norm_box": resolved_box,
                "edit_roi_locked": bool(lock_edits and resolved_roi is not None),
            },
        )

    def create_from_existing_grid(
        self,
        grid: list[list[str | None]],
        name: str = "Studio Handoff Pattern",
        source_img: Image.Image | None = None,
        edit_roi: list[int] | None = None,
        edit_norm_box: list[float] | None = None,
        lock_edits: bool = True,
        mode: str = "studio_handoff",
    ) -> dict[str, Any]:
        """直接将 Web Studio 转换好的网格与用户框选 ROI 创建为可局部锁定精修的 MCP 会话。"""
        gh_cur = len(grid)
        gw_cur = len(grid[0]) if gh_cur > 0 else 0
        resolved_roi: list[int] | None = None
        resolved_box: list[float] | None = None
        if edit_roi is not None and gw_cur > 0 and gh_cur > 0:
            resolved_roi = clamp_grid_roi(edit_roi, gw_cur, gh_cur)
            resolved_box = grid_roi_to_norm_box(resolved_roi, gw_cur, gh_cur)
        elif edit_norm_box is not None and gw_cur > 0 and gh_cur > 0:
            resolved_roi = norm_box_to_grid_roi(edit_norm_box, gw_cur, gh_cur)
            resolved_box = grid_roi_to_norm_box(resolved_roi, gw_cur, gh_cur)

        info = self._init_session(
            name=name,
            grid=grid,
            source_img=source_img,
            note=f"handoff:{mode} {gw_cur}x{gh_cur}",
            extra_meta={
                "mode": mode,
                "edit_roi": resolved_roi,
                "edit_norm_box": resolved_box,
                "edit_roi_locked": bool(lock_edits and resolved_roi is not None),
            },
        )
        sdir = self._sdir(info["session_id"])
        cell_px = max(8, min(18, 640 // max(1, info["width"], info["height"])))
        render_baked_preview_jpg(grid, cell_px=cell_px, seed=42, out_path=sdir / "renders" / "preview_full.jpg")
        info["preview_jpg_path"] = str(sdir / "renders" / "preview_full.jpg")
        return info

    def set_edit_roi(
        self,
        session_id: str,
        roi: list[int] | None = None,
        norm_box: list[float] | None = None,
        use_detected_face_index: int | None = None,
        lock_edits: bool = True,
    ) -> dict[str, Any]:
        """设置并锁定/解锁 AI 允许精修的局部框选区域。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0

        resolved_roi: list[int] | None = None
        if roi is not None:
            resolved_roi = clamp_grid_roi(roi, gw, gh)
        elif norm_box is not None:
            resolved_roi = norm_box_to_grid_roi(norm_box, gw, gh)
        elif use_detected_face_index is not None:
            faces = self.detect_face_regions(session_id)["faces"]
            idx = int(use_detected_face_index)
            if not (0 <= idx < len(faces)):
                raise ValueError(f"Detected face index {idx} out of range (found {len(faces)} faces)")
            resolved_roi = clamp_grid_roi(faces[idx]["roi"], gw, gh)
        elif meta.get("edit_roi") is not None:
            resolved_roi = clamp_grid_roi(meta["edit_roi"], gw, gh)

        if resolved_roi is not None:
            meta["edit_roi"] = resolved_roi
            meta["edit_norm_box"] = grid_roi_to_norm_box(resolved_roi, gw, gh)
            meta["edit_roi_locked"] = bool(lock_edits)
        else:
            if lock_edits:
                raise ValueError("Cannot lock edit_roi without roi, norm_box, or use_detected_face_index")
            meta["edit_roi"] = None
            meta["edit_norm_box"] = None
            meta["edit_roi_locked"] = False

        meta["updated_at"] = _now_str()
        self._save_meta(sdir, meta)
        self._write_lossless_artifacts(sdir, meta, grid)
        return {
            "session_id": session_id,
            "edit_roi": meta["edit_roi"],
            "edit_norm_box": meta["edit_norm_box"],
            "edit_roi_locked": bool(meta["edit_roi_locked"]),
            "needs_user_edit_roi": not bool(meta["edit_roi_locked"] and meta["edit_roi"]),
        }

    def create_blank_canvas(
        self,
        width: int,
        height: int,
        bg_code: str | None = None,
        name: str = "空白拼豆画布",
    ) -> dict[str, Any]:
        """创建空白或纯色打底拼豆画布。"""
        w = max(4, min(256, int(width)))
        h = max(4, min(256, int(height)))
        norm_bg = _validate_code(bg_code)
        grid = [[norm_bg for _ in range(w)] for _ in range(h)]
        return self._init_session(name=name, grid=grid, source_img=None, note=f"blank:{w}x{h}")

    def list_sessions(self) -> list[dict[str, Any]]:
        """列出工作区全部拼豆会话摘要。"""
        items: list[dict[str, Any]] = []
        for sdir in sorted(self.sessions_dir.iterdir(), reverse=True):
            meta_p = sdir / "meta.json"
            if not sdir.is_dir() or not meta_p.is_file():
                continue
            try:
                m = self._load_meta(sdir)
                items.append(
                    {
                        "session_id": m["session_id"],
                        "name": m["name"],
                        "width": m["width"],
                        "height": m["height"],
                        "history_cursor": m["history_cursor"],
                        "updated_at": m["updated_at"],
                        "edit_roi": m.get("edit_roi"),
                        "edit_roi_locked": bool(m.get("edit_roi_locked", False)),
                    }
                )
            except Exception:
                continue
        return items

    def get_session_info(self, session_id: str) -> dict[str, Any]:
        """返回完整会话状态、尺寸、色号统计、人脸 ROI 与操作历史。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        faces = self.detect_face_regions(session_id)["faces"]
        return {
            "session_id": meta["session_id"],
            "name": meta["name"],
            "width": len(grid[0]) if grid else 0,
            "height": len(grid),
            "history_cursor": meta["history_cursor"],
            "history": meta["history"],
            "has_source_image": bool(meta.get("source_image_path")),
            "edit_roi": meta.get("edit_roi"),
            "edit_norm_box": meta.get("edit_norm_box"),
            "edit_roi_locked": bool(meta.get("edit_roi_locked", False)),
            "needs_user_edit_roi": not bool(meta.get("edit_roi_locked") and meta.get("edit_roi")),
            "pindou_json_path": str(sdir / "pattern.pindou.json"),
            "lossless_png_path": str(sdir / "pattern_1to1.png"),
            "bom_summary": self._bom_summary(grid),
            "faces": faces,
        }

    def detect_face_regions(self, session_id: str) -> dict[str, Any]:
        """在关联原图上检测人脸/猫脸/动漫脸并映射到当前拼豆网格坐标与推荐巡检 ROI。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        src = self._load_source_image(meta)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0
        if src is None or gw <= 0 or gh <= 0:
            return {"session_id": session_id, "faces": []}

        sw, sh = src.size
        faces_raw = detect_all_faces(np.array(src))
        out_faces: list[dict[str, Any]] = []
        for idx, f in enumerate(faces_raw):
            bx, by, bw, bh = f.bbox
            pad_x, pad_y = bw * 0.32, bh * 0.32
            c0 = max(0, int(np.floor((bx - pad_x) / sw * gw)))
            r0 = max(0, int(np.floor((by - pad_y) / sh * gh)))
            c1 = min(gw, int(np.ceil((bx + bw + pad_x) / sw * gw)))
            r1 = min(gh, int(np.ceil((by + bh + pad_y) / sh * gh)))
            if c1 <= c0:
                c1 = min(gw, c0 + 1)
            if r1 <= r0:
                r1 = min(gh, r0 + 1)

            def _pt(pt_xy: tuple[float, float]) -> list[int]:
                return [
                    max(0, min(gh - 1, int(round(pt_xy[1] / sh * gh)))),
                    max(0, min(gw - 1, int(round(pt_xy[0] / sw * gw)))),
                ]

            out_faces.append(
                {
                    "face_index": idx,
                    "category": f.category,
                    "score": round(float(f.score), 3),
                    "bbox_reliable": bool(f.bbox_reliable),
                    "norm_bbox": [round(bx / sw, 3), round(by / sh, 3), round((bx + bw) / sw, 3), round((by + bh) / sh, 3)],
                    "roi": [r0, c0, r1, c1],
                    "landmarks_rc": {
                        "le": _pt(f.le),
                        "re": _pt(f.re),
                        "brow_le": _pt(f.brow_le),
                        "brow_re": _pt(f.brow_re),
                        "nose": _pt(f.nose),
                        "lmouth": _pt(f.lmouth),
                        "rmouth": _pt(f.rmouth),
                    },
                }
            )
        return {"session_id": session_id, "faces": out_faces}

    def inspect_region(
        self,
        session_id: str,
        r0: int | None = None,
        c0: int | None = None,
        r1: int | None = None,
        c1: int | None = None,
        include_grid_rows: bool = True,
    ) -> dict[str, Any]:
        """渲染指定 ROI 区域的三联视觉巡检 PNG（缺省时默认聚焦用户锁定的 edit_roi），并返回精确逐格 MARD 色号。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0
        default_roi = meta.get("edit_roi") or [0, 0, gh, gw]
        cr0 = max(0, min(gh - 1, int(default_roi[0] if r0 is None else r0)))
        cc0 = max(0, min(gw - 1, int(default_roi[1] if c0 is None else c0)))
        cr1 = max(cr0 + 1, min(gh, int(default_roi[2] if r1 is None else r1)))
        cc1 = max(cc0 + 1, min(gw, int(default_roi[3] if c1 is None else c1)))

        src = self._load_source_image(meta)
        cursor = int(meta["history_cursor"])
        inspect_path = sdir / "renders" / f"inspect_s{cursor:03d}_r{cr0}_{cr1}_c{cc0}_{cc1}.png"
        render_inspection_sheet(grid, src, cr0, cc0, cr1, cc1, out_path=inspect_path)
        pal_info = summarize_roi_palette(grid, src, cr0, cc0, cr1, cc1)

        out: dict[str, Any] = {
            "session_id": session_id,
            "history_cursor": cursor,
            "roi": [cr0, cc0, cr1, cc1],
            "col_range": [cc0, cc1 - 1],
            "row_range": [cr0, cr1 - 1],
            "image_path": str(inspect_path),
            "used_in_roi": pal_info["used_in_roi"],
            "source_nearest_mard": pal_info["source_nearest_mard"],
        }
        if include_grid_rows:
            out["grid_rows"] = [{"r": r, "codes": grid[r][cc0:cc1]} for r in range(cr0, cr1)]
            if src is not None:
                src_info = compute_source_mard_grid(src, gw, gh, cr0, cc0, cr1, cc1)
                out["source_mard_rows"] = src_info["source_mard_rows"]
                out["cell_luminance"] = src_info["cell_luminance"]
        return out

    def search_palette(
        self,
        query: str | None = None,
        rgb: list[int] | tuple[int, int, int] | None = None,
        hex_color: str | None = None,
        reference_code: str | None = None,
        variant: str | None = None,
        limit: int = 12,
        brand: str = "MARD",
    ) -> list[dict[str, Any]]:
        """检索 MARD 221 色卡（支持关键词、RGB/HEX 最近 CIEDE2000、或参照某色号查找更深/更浅/更暖/更冷变体）。"""
        pal, code_to_entry, code_to_idx, pal_lab, pal_de_mat = get_palette_maps()
        max_n = max(1, min(40, int(limit)))

        def _fmt(entry: dict[str, Any], dist: float | None = None) -> dict[str, Any]:
            rec = {
                "code": entry["code"],
                "display_code": translate_code(entry["code"], brand=brand),
                "name_zh": entry["name_zh"],
                "name_en": entry.get("name_en", ""),
                "hex": entry["hex"],
                "rgb": entry["rgb"],
                "series": entry["series"],
            }
            if dist is not None:
                rec["delta_e"] = round(float(dist), 2)
            return rec

        if reference_code:
            ref_norm = _validate_code(reference_code)
            assert ref_norm is not None
            r_idx = code_to_idx[ref_norm]
            ref_lab = pal_lab[r_idx]
            dists = pal_de_mat[r_idx]
            var_key = str(variant or "similar").strip().lower()
            candidates: list[tuple[float, dict[str, Any]]] = []
            for idx, entry in enumerate(pal):
                if idx == r_idx and var_key != "similar":
                    continue
                l_val, a_val, b_val = pal_lab[idx]
                if var_key == "darker" and not (l_val <= ref_lab[0] - 2.0):
                    continue
                if var_key == "lighter" and not (l_val >= ref_lab[0] + 2.0):
                    continue
                if var_key == "warmer" and not (a_val + b_val > ref_lab[1] + ref_lab[2] + 2.0):
                    continue
                if var_key == "cooler" and not (a_val + b_val < ref_lab[1] + ref_lab[2] - 2.0):
                    continue
                candidates.append((float(dists[idx]), entry))
            candidates.sort(key=lambda x: x[0])
            return [_fmt(e, d) for d, e in candidates[:max_n]]

        if hex_color and not rgb:
            hx = str(hex_color).strip().lstrip("#")
            if len(hx) != 6:
                raise ValueError(f"Invalid hex_color: {hex_color!r}")
            rgb = [int(hx[0:2], 16), int(hx[2:4], 16), int(hx[4:6], 16)]

        if rgb is not None:
            if len(rgb) != 3:
                raise ValueError("rgb must have 3 channels [r, g, b]")
            arr = np.array([[[int(rgb[0]) / 255.0, int(rgb[1]) / 255.0, int(rgb[2]) / 255.0]]], dtype=np.float64)
            lab = skcolor.rgb2lab(arr).reshape(1, 3)
            de = delta_e2000_matrix(lab, pal_lab)[0]
            order = np.argsort(de)[:max_n]
            return [_fmt(pal[int(i)], float(de[int(i)])) for i in order]

        q = str(query or "").strip().lower()
        if not q:
            return [_fmt(e) for e in pal[:max_n]]

        exact: list[dict[str, Any]] = []
        partial: list[dict[str, Any]] = []
        for entry in pal:
            fields = [
                entry["code"].lower(),
                entry["name_zh"].lower(),
                str(entry.get("name_en", "")).lower(),
                entry["series"].lower(),
            ] + [str(v).lower() for v in (entry.get("brands") or {}).values()]
            if q in fields:
                exact.append(_fmt(entry))
            elif any(q in f for f in fields):
                partial.append(_fmt(entry))
        return (exact + partial)[:max_n]

    def paint_cells(
        self,
        session_id: str,
        edits: list[dict[str, Any]],
        note: str = "paint_cells",
    ) -> dict[str, Any]:
        """按精确行列坐标批量修改单颗拼豆色号（自动生成历史快照并刷新无损导出）。"""
        if not edits:
            raise ValueError("edits must be non-empty")
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0

        validated: list[tuple[int, int, str | None]] = []
        for item in edits:
            r = int(item["r"])
            c = int(item["c"])
            if not (0 <= r < gh and 0 <= c < gw):
                raise IndexError(f"Cell ({r}, {c}) out of bounds for {gh}x{gw}")
            code = _validate_code(item.get("code"))
            validated.append((r, c, code))

        self._guard_coords(meta, ((r, c) for r, c, _ in validated))

        changes: list[dict[str, Any]] = []
        for r, c, code in validated:
            old = grid[r][c]
            if old != code:
                grid[r][c] = code
                if len(changes) < 40:
                    changes.append({"r": r, "c": c, "old": old, "new": code})

        if not changes:
            return {
                "session_id": session_id,
                "changed_count": 0,
                "changes": [],
                "history_cursor": meta["history_cursor"],
                "bom_summary": self._bom_summary(grid),
            }

        cursor = self._commit_grid_step(sdir, meta, grid, note=note)
        return {
            "session_id": session_id,
            "changed_count": len(changes),
            "changes": changes,
            "history_cursor": cursor,
            "bom_summary": self._bom_summary(grid),
        }

    def draw_shape(
        self,
        session_id: str,
        shape: str,
        code: str | None,
        r0: int,
        c0: int,
        r1: int | None = None,
        c1: int | None = None,
        note: str | None = None,
    ) -> dict[str, Any]:
        """在图纸上绘制几何结构或区域填充（line / rect / filled_rect / ellipse / filled_ellipse / flood_fill）。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0
        norm_code = _validate_code(code)
        kind = str(shape or "").strip().lower()
        sr0, sc0 = int(r0), int(c0)
        if not (0 <= sr0 < gh and 0 <= sc0 < gw):
            raise IndexError(f"Start ({sr0}, {sc0}) out of bounds")

        targets: set[tuple[int, int]] = set()
        if kind == "flood_fill":
            self._guard_coords(meta, [(sr0, sc0)])
            locked_roi = meta.get("edit_roi") if meta.get("edit_roi_locked") else None
            lr0, lc0, lr1, lc1 = (int(locked_roi[0]), int(locked_roi[1]), int(locked_roi[2]), int(locked_roi[3])) if locked_roi else (0, 0, gh, gw)
            target_val = grid[sr0][sc0]
            q = deque([(sr0, sc0)])
            seen = {(sr0, sc0)}
            while q:
                cr, cc = q.popleft()
                targets.add((cr, cc))
                for nr, nc in ((cr - 1, cc), (cr + 1, cc), (cr, cc - 1), (cr, cc + 1)):
                    if lr0 <= nr < lr1 and lc0 <= nc < lc1 and 0 <= nr < gh and 0 <= nc < gw and (nr, nc) not in seen and grid[nr][nc] == target_val:
                        seen.add((nr, nc))
                        q.append((nr, nc))
        else:
            if r1 is None or c1 is None:
                raise ValueError(f"shape={kind!r} requires r1 and c1")
            sr1, sc1 = int(r1), int(c1)
            if kind == "line":
                for pr, pc in _bresenham(sr0, sc0, sr1, sc1):
                    if 0 <= pr < gh and 0 <= pc < gw:
                        targets.add((pr, pc))
            elif kind in ("rect", "filled_rect"):
                ra, rb = max(0, min(sr0, sr1)), min(gh - 1, max(sr0, sr1))
                ca, cb = max(0, min(sc0, sc1)), min(gw - 1, max(sc0, sc1))
                for rr in range(ra, rb + 1):
                    for cc in range(ca, cb + 1):
                        if kind == "filled_rect" or rr in (ra, rb) or cc in (ca, cb):
                            targets.add((rr, cc))
            elif kind in ("ellipse", "filled_ellipse"):
                ra, rb = min(sr0, sr1), max(sr0, sr1)
                ca, cb = min(sc0, sc1), max(sc0, sc1)
                cy, cx = (ra + rb) / 2.0, (ca + cb) / 2.0
                ry = max(0.5, (rb - ra) / 2.0)
                rx = max(0.5, (cb - ca) / 2.0)
                for rr in range(max(0, ra), min(gh, rb + 1)):
                    for cc in range(max(0, ca), min(gw, cb + 1)):
                        d = ((rr - cy) / ry) ** 2 + ((cc - cx) / rx) ** 2
                        if kind == "filled_ellipse":
                            if d <= 1.05:
                                targets.add((rr, cc))
                        elif 0.55 <= d <= 1.25:
                            targets.add((rr, cc))
            else:
                raise ValueError(f"Unsupported shape: {shape!r}")

        self._guard_coords(meta, targets)

        changed = 0
        for rr, cc in targets:
            if grid[rr][cc] != norm_code:
                grid[rr][cc] = norm_code
                changed += 1

        cursor = meta["history_cursor"]
        if changed > 0:
            cursor = self._commit_grid_step(sdir, meta, grid, note=note or f"shape:{kind}->{norm_code}")
        return {
            "session_id": session_id,
            "shape": kind,
            "changed_count": changed,
            "history_cursor": cursor,
            "bom_summary": self._bom_summary(grid),
        }

    def replace_color(
        self,
        session_id: str,
        old_code: str | None,
        new_code: str | None,
        roi: list[int] | tuple[int, int, int, int] | None = None,
        note: str | None = None,
    ) -> dict[str, Any]:
        """在整图或指定 ROI 内将某一色号整体替换为另一色号（或擦除为 None）。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0
        old_norm = _validate_code(old_code)
        new_norm = _validate_code(new_code)

        if roi is not None:
            req_roi = clamp_grid_roi(roi, gw, gh)
            if meta.get("edit_roi_locked") and meta.get("edit_roi"):
                eroi = [int(v) for v in meta["edit_roi"]]
                if intersect_rois(req_roi, eroi) != req_roi:
                    raise ValueError(
                        f"Edit blocked: replace_color roi {req_roi} extends outside locked user edit_roi {eroi}."
                    )
            r0, c0, r1, c1 = req_roi
        elif meta.get("edit_roi_locked") and meta.get("edit_roi"):
            r0, c0, r1, c1 = [int(v) for v in meta["edit_roi"]]
        else:
            r0, c0, r1, c1 = 0, 0, gh, gw

        changed = 0
        for rr in range(r0, r1):
            for cc in range(c0, c1):
                if grid[rr][cc] == old_norm and old_norm != new_norm:
                    grid[rr][cc] = new_norm
                    changed += 1

        cursor = meta["history_cursor"]
        if changed > 0:
            cursor = self._commit_grid_step(sdir, meta, grid, note=note or f"replace:{old_norm}->{new_norm}")
        return {
            "session_id": session_id,
            "changed_count": changed,
            "history_cursor": cursor,
            "bom_summary": self._bom_summary(grid),
        }

    def copy_region(
        self,
        session_id: str,
        src_roi: list[int] | tuple[int, int, int, int],
        dst_r: int,
        dst_c: int,
        flip_x: bool = False,
        flip_y: bool = False,
        skip_empty: bool = False,
        note: str = "copy_region",
    ) -> dict[str, Any]:
        """复制（并可水平/垂直镜像）源区域拼豆至目标坐标，适合左右眼睛/花纹对称对齐。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        gh = len(grid)
        gw = len(grid[0]) if gh > 0 else 0
        r0, c0, r1, c1 = max(0, int(src_roi[0])), max(0, int(src_roi[1])), min(gh, int(src_roi[2])), min(gw, int(src_roi[3]))
        sub = [row[c0:c1] for row in grid[r0:r1]]
        if flip_y:
            sub = list(reversed(sub))
        if flip_x:
            sub = [list(reversed(row)) for row in sub]

        pending: list[tuple[int, int, str | None]] = []
        for lr, row in enumerate(sub):
            tr = int(dst_r) + lr
            if not (0 <= tr < gh):
                continue
            for lc, val in enumerate(row):
                tc = int(dst_c) + lc
                if not (0 <= tc < gw):
                    continue
                if skip_empty and val is None:
                    continue
                pending.append((tr, tc, val))

        self._guard_coords(meta, ((tr, tc) for tr, tc, _ in pending))

        changed = 0
        for tr, tc, val in pending:
            if grid[tr][tc] != val:
                grid[tr][tc] = val
                changed += 1

        cursor = meta["history_cursor"]
        if changed > 0:
            cursor = self._commit_grid_step(sdir, meta, grid, note=note)
        return {
            "session_id": session_id,
            "changed_count": changed,
            "history_cursor": cursor,
            "bom_summary": self._bom_summary(grid),
        }

    def undo(self, session_id: str, steps: int = 1) -> dict[str, Any]:
        """回退最近 N 步修改并恢复完整无损图纸状态。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        new_cursor = max(0, int(meta["history_cursor"]) - max(1, int(steps)))
        meta["history_cursor"] = new_cursor
        meta["updated_at"] = _now_str()
        self._save_meta(sdir, meta)
        grid = self._load_current_grid(sdir, meta)
        self._write_lossless_artifacts(sdir, meta, grid)
        return {"session_id": session_id, "history_cursor": new_cursor, "bom_summary": self._bom_summary(grid)}

    def redo(self, session_id: str, steps: int = 1) -> dict[str, Any]:
        """重做被回退的编辑步骤。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        max_cursor = max(0, len(meta["history"]) - 1)
        new_cursor = min(max_cursor, int(meta["history_cursor"]) + max(1, int(steps)))
        meta["history_cursor"] = new_cursor
        meta["updated_at"] = _now_str()
        self._save_meta(sdir, meta)
        grid = self._load_current_grid(sdir, meta)
        self._write_lossless_artifacts(sdir, meta, grid)
        return {"session_id": session_id, "history_cursor": new_cursor, "bom_summary": self._bom_summary(grid)}

    def export_pattern(
        self,
        session_id: str,
        out_dir: str | Path | None = None,
        formats: list[str] | None = None,
        brand: str = "MARD",
        bead_mm: float = 2.6,
        paper_format: str = "A4",
        lang: str = "zh",
    ) -> dict[str, Any]:
        """无损导出多格式成果（.pindou.json / 1:1 无损 PNG / 实物预览 JPG / 施工图纸 PNG / 1:1 PDF / BOM CSV）。"""
        sdir = self._sdir(session_id)
        meta = self._load_meta(sdir)
        grid = self._load_current_grid(sdir, meta)
        dest_dir = Path(out_dir).resolve() if out_dir else (sdir / "exports")
        dest_dir.mkdir(parents=True, exist_ok=True)
        stem = "".join(ch if ch.isalnum() or ch in ("-", "_") else "_" for ch in str(meta["name"])) or "pattern"
        fmts = formats or ["pindou_json", "lossless_png", "baked_jpg", "sheet_png", "bom_csv"]

        exported: dict[str, str] = {}
        for fmt in fmts:
            k = str(fmt).strip().lower()
            if k == "pindou_json":
                p = dest_dir / f"{stem}.pindou.json"
                save_pindou_json(
                    grid,
                    name=meta["name"],
                    out_path=p,
                    edit_roi=meta.get("edit_roi"),
                    edit_norm_box=meta.get("edit_norm_box"),
                )
                exported["pindou_json"] = str(p)
            elif k == "lossless_png":
                p = dest_dir / f"{stem}_1to1.png"
                render_lossless_png(grid, out_path=p)
                exported["lossless_png"] = str(p)
            elif k == "baked_jpg":
                p = dest_dir / f"{stem}_preview.jpg"
                cell_px = max(8, min(18, 640 // max(1, len(grid[0]), len(grid))))
                render_baked_preview_jpg(grid, cell_px=cell_px, seed=42, out_path=p)
                exported["baked_jpg"] = str(p)
            elif k == "sheet_png":
                p = dest_dir / f"{stem}_sheet.png"
                render_brand_sheet_png(grid, title=meta["name"], brand=brand, bead_mm=bead_mm, out_path=p, lang=lang)
                exported["sheet_png"] = str(p)
            elif k == "pdf":
                p = dest_dir / f"{stem}_1to1.pdf"
                p.write_bytes(
                    export_1to1_pdf_bytes(
                        grid, title=meta["name"], brand=brand, bead_mm=bead_mm, paper_format=paper_format, lang=lang
                    )
                )
                exported["pdf"] = str(p)
            elif k == "bom_csv":
                p = dest_dir / f"{stem}_bom.csv"
                p.write_bytes(export_bom_csv_bytes(grid, brand=brand, lang=lang))
                exported["bom_csv"] = str(p)
            else:
                raise ValueError(f"Unsupported export format: {fmt!r}")

        return {
            "session_id": session_id,
            "history_cursor": meta["history_cursor"],
            "exported": exported,
            "bom_summary": self._bom_summary(grid, brand=brand),
        }
