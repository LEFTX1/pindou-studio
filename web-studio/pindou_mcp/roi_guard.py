# -*- coding: utf-8 -*-
"""用户框选局部精修区（edit_roi）坐标转换与强锁定边界守卫。"""

from __future__ import annotations

from typing import Any, Iterable


def clamp_grid_roi(roi: list[int] | tuple[int, int, int, int], gw: int, gh: int) -> list[int]:
    """Clamp [r0, c0, r1, c1] strictly within canvas bounds [0..gh, 0..gw]."""
    if len(roi) != 4:
        raise ValueError("roi must have 4 ints [r0, c0, r1, c1]")
    r0 = max(0, min(gh - 1, int(roi[0])))
    c0 = max(0, min(gw - 1, int(roi[1])))
    r1 = max(r0 + 1, min(gh, int(roi[2])))
    c1 = max(c0 + 1, min(gw, int(roi[3])))
    return [r0, c0, r1, c1]


def norm_box_to_grid_roi(
    norm_box: list[float] | tuple[float, float, float, float],
    gw: int,
    gh: int,
) -> list[int]:
    """Convert normalized [x0, y0, x1, y1] (0..1) into clamped grid [r0, c0, r1, c1]."""
    if len(norm_box) != 4:
        raise ValueError("norm_box must contain 4 floats [x0, y0, x1, y1]")
    x0, y0, x1, y1 = [float(v) for v in norm_box]
    if x1 <= x0 or y1 <= y0:
        raise ValueError(f"Invalid normalized box bounds: {norm_box!r}")
    c0 = max(0, min(gw - 1, int(round(x0 * gw))))
    r0 = max(0, min(gh - 1, int(round(y0 * gh))))
    c1 = max(c0 + 1, min(gw, int(round(x1 * gw))))
    r1 = max(r0 + 1, min(gh, int(round(y1 * gh))))
    return [r0, c0, r1, c1]


def grid_roi_to_norm_box(roi: list[int], gw: int, gh: int) -> list[float]:
    """Convert grid [r0, c0, r1, c1] back into normalized [x0, y0, x1, y1]."""
    r0, c0, r1, c1 = roi
    return [
        round(c0 / max(1, gw), 4),
        round(r0 / max(1, gh), 4),
        round(c1 / max(1, gw), 4),
        round(r1 / max(1, gh), 4),
    ]


def intersect_rois(a: list[int], b: list[int]) -> list[int] | None:
    """Return intersection [r0, c0, r1, c1] of two ROIs, or None if disjoint."""
    r0 = max(a[0], b[0])
    c0 = max(a[1], b[1])
    r1 = min(a[2], b[2])
    c1 = min(a[3], b[3])
    if r1 <= r0 or c1 <= c0:
        return None
    return [r0, c0, r1, c1]


def check_edit_roi_guard(meta: dict[str, Any], coords: Iterable[tuple[int, int]]) -> None:
    """Block any bead mutation outside the user's locked edit_roi `[r0, c0, r1, c1]`."""
    if not meta.get("edit_roi_locked"):
        return
    roi = meta.get("edit_roi")
    if not roi or len(roi) != 4:
        return
    r0, c0, r1, c1 = int(roi[0]), int(roi[1]), int(roi[2]), int(roi[3])
    for r, c in coords:
        if not (r0 <= int(r) < r1 and c0 <= int(c) < c1):
            raise ValueError(
                f"Edit blocked: cell ({r}, {c}) is outside locked user edit_roi {[r0, c0, r1, c1]}. "
                "AI may only edit inside the user-boxed region."
            )
