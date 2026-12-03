# -*- coding: utf-8 -*-
"""
统一拼豆转图流水线：
1. photo_fusion    : 照片融合精修（显著性/边缘加权 Lab K-means++ + CIEDE2000 + ICM 平滑）
2. pixel_art_cel   : 像素画风抽象（多轮 OKLab 双边平坦 + Felzenszwalb 区域合并 + 尺度自适应轮廓）
3. cutout_outline  : 异形描边镂空（自动抠底去背景 + 1 格 H5 炭灰描边 + 白毛防偏绿）
4. grid_extract    : 网格参考图直提（去白边/字幕 + 格内中心采样 + MARD 量化）
5. pixel_art_align : AI/像素图 FFT 浮点节距自动对齐直转
"""

from __future__ import annotations

from collections import deque
from typing import Any

import numpy as np
from PIL import Image, ImageOps
from skimage import color as skcolor

from .palette import (
    delta_e2000_matrix,
    filter_palette_subset,
    get_palette_maps,
    normalize_mard_code,
)
from .pixel_align import align_pixel_art_to_grid
from .pixel_cel import convert_pixel_art_cel
from .face_landmarks import Face, _face_from_bbox, _iou, detect_all_faces
from .quantize_helpers import (
    keep_exact_color_count_reduce,
    pindou_studio_photo_quantize,
    sample_photo_tiles,
)


def _neutralize_pale_green_cast(rgba: np.ndarray) -> np.ndarray:
    """消除高光白毛或浅灰背景中偏绿（G > max(R, B)）的相机色偏，防止误映射为 B/C/D/G15。"""
    out = rgba.copy()
    rgb = out[:, :, :3].astype(np.int16)
    alpha = out[:, :, 3]
    r, g, b = rgb[:, :, 0], rgb[:, :, 1], rgb[:, :, 2]
    max_c = np.maximum(np.maximum(r, g), b)
    min_c = np.minimum(np.minimum(r, g), b)
    lum = 0.299 * r + 0.587 * g + 0.114 * b

    pale_neutral = (alpha >= 128) & (lum >= 195.0) & ((max_c - min_c) <= 30) & (g >= r) & (g >= b)
    if np.any(pale_neutral):
        target_g = np.clip(np.minimum(r, b) + 1, 0, 255)
        # 温和消除纯绿偏移并略提亮中性白
        rgb[:, :, 1] = np.where(pale_neutral, np.minimum(g, target_g + 2), g)
        out[:, :, :3] = np.clip(rgb, 0, 255).astype(np.uint8)
    return out


def _auto_remove_backdrop_rgba(rgba: np.ndarray, dist_thresh: float = 28.0) -> np.ndarray:
    """
    若原图无有效透明通道，从四角泛洪填充去除统一浅色/纯色背景。
    """
    h, w, _ = rgba.shape
    alpha = rgba[:, :, 3]
    if float((alpha < 128).mean()) >= 0.04:
        # 已有透明区域，保留透明通道并做二值硬化边缘
        out = rgba.copy()
        out[:, :, 3] = np.where(alpha >= 128, 255, 0).astype(np.uint8)
        return out

    rgb = rgba[:, :, :3].astype(np.float32)
    # 采样四角 4x4 邻域中位数作为背景参考色
    corners = [
        rgb[0:min(4, h), 0:min(4, w)].reshape(-1, 3),
        rgb[0:min(4, h), max(0, w - 4):w].reshape(-1, 3),
        rgb[max(0, h - 4):h, 0:min(4, w)].reshape(-1, 3),
        rgb[max(0, h - 4):h, max(0, w - 4):w].reshape(-1, 3),
    ]
    bg_rgb = np.median(np.vstack(corners), axis=0)

    visited = np.zeros((h, w), dtype=bool)
    is_bg = np.zeros((h, w), dtype=bool)
    q: deque[tuple[int, int]] = deque()
    for sr, sc in ((0, 0), (0, w - 1), (h - 1, 0), (h - 1, w - 1)):
        visited[sr, sc] = True
        q.append((sr, sc))

    thresh_sq = dist_thresh * dist_thresh * 3.0
    while q:
        r, c = q.popleft()
        diff = rgb[r, c] - bg_rgb
        if float(np.dot(diff, diff)) <= thresh_sq:
            is_bg[r, c] = True
            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                nr, nc = r + dr, c + dc
                if 0 <= nr < h and 0 <= nc < w and not visited[nr, nc]:
                    visited[nr, nc] = True
                    q.append((nr, nc))

    # 若误抠超过 92% 画面，回退不抠底以免主体丢失
    if float(is_bg.mean()) > 0.92 or float(is_bg.mean()) < 0.01:
        return rgba

    out = rgba.copy()
    out[is_bg, 3] = 0
    return out


def _crop_to_foreground(rgba: np.ndarray, pad_ratio: float = 0.04) -> np.ndarray:
    """裁剪掉外围全透明留白，仅保留主体外接框加少量边距。"""
    fg = rgba[:, :, 3] >= 128
    if not fg.any():
        return rgba
    ys, xs = np.where(fg)
    h, w, _ = rgba.shape
    y0, y1 = int(ys.min()), int(ys.max()) + 1
    x0, x1 = int(xs.min()), int(xs.max()) + 1
    pad = max(1, int(round(max(y1 - y0, x1 - x0) * pad_ratio)))
    y0 = max(0, y0 - pad)
    y1 = min(h, y1 + pad)
    x0 = max(0, x0 - pad)
    x1 = min(w, x1 + pad)
    return rgba[y0:y1, x0:x1]


def _fit_rgba_to_canvas(rgba: np.ndarray, target_w: int, target_h: int, margin: int = 0) -> np.ndarray:
    """等比缩放 RGBA 主体并居中放入透明背景画布（用于采样前的对齐准备）。"""
    scale_px = 8  # 先在 8× 超采样画布上做透明隔离采样，减少网格混色
    cw, ch = target_w * scale_px, target_h * scale_px
    inner_w = max(scale_px, (target_w - 2 * margin) * scale_px)
    inner_h = max(scale_px, (target_h - 2 * margin) * scale_px)

    pil_fg = Image.fromarray(rgba, "RGBA")
    src_w, src_h = pil_fg.size
    ratio = min(inner_w / max(1, src_w), inner_h / max(1, src_h))
    new_w = max(1, int(round(src_w * ratio)))
    new_h = max(1, int(round(src_h * ratio)))
    resized = pil_fg.resize((new_w, new_h), Image.Resampling.LANCZOS)

    canvas = Image.new("RGBA", (cw, ch), (255, 255, 255, 0))
    off_x = (cw - new_w) // 2
    off_y = (ch - new_h) // 2
    canvas.paste(resized, (off_x, off_y), resized)
    return np.array(canvas)


def _sample_tiles_exact(rgba: np.ndarray, out_w: int, out_h: int) -> tuple[np.ndarray, np.ndarray]:
    """按目标 (out_h, out_w) 进行边缘感知前景超采样，确保任意长宽比下瞳孔、唇彩与高光都清晰锐利。"""
    return sample_photo_tiles(rgba, longest_edge=max(out_w, out_h), force_size=(out_w, out_h), mode="edge_aware")


def _patch_extreme(
    canvas_rgb: np.ndarray, cx: float, cy: float, r: float, take: str
) -> np.ndarray | None:
    """在画布坐标 (cx, cy) 半径 r 的邻域内取「最暗 / 最亮 / 中位」颜色。"""
    h, w = canvas_rgb.shape[:2]
    y0, y1 = max(0, int(cy - r)), min(h, int(cy + r) + 1)
    x0, x1 = max(0, int(cx - r)), min(w, int(cx + r) + 1)
    patch = canvas_rgb[y0:y1, x0:x1].reshape(-1, 3)
    if patch.size == 0:
        return None
    if take == "dark":
        return patch[int(np.argmin(patch.sum(axis=1)))].astype(np.uint8)
    if take == "bright":
        return patch[int(np.argmax(patch.sum(axis=1)))].astype(np.uint8)
    return np.median(patch, axis=0).astype(np.uint8)


def _locate_eyes_by_bbox(
    canvas_rgb: np.ndarray,
    bbox: tuple[float, float, float, float],
) -> tuple[tuple[float, float], tuple[float, float]] | None:
    """在脸框上半部内区对称搜索深色瞳孔/虹膜团，自主定位左/右眼中心（画布像素坐标）。"""
    from scipy import ndimage

    h_img, w_img = canvas_rgb.shape[:2]
    x, y, bw, bh = bbox
    x0 = max(0, int(round(x)))
    y0 = max(0, int(round(y)))
    x1 = min(w_img, int(round(x + bw)))
    y1 = min(h_img, int(round(y + bh)))
    rw, rh = x1 - x0, y1 - y0
    if rw < 10 or rh < 10:
        return None

    # 内缩 14% 水平边距与 31%~56% 高度带，避开刘海/帽檐与外缘黑发、嘴部阴影
    x0_in = x0 + int(rw * 0.14)
    x1_in = x0 + int(rw * 0.86)
    y0_in = y0 + int(rh * 0.31)
    y1_in = y0 + int(rh * 0.56)
    inner_w = x1_in - x0_in
    inner_h = y1_in - y0_in
    if inner_w < 6 or inner_h < 3:
        return None

    sub = canvas_rgb[y0_in:y1_in, x0_in:x1_in].astype(np.float32)
    zone = 0.299 * sub[..., 0] + 0.587 * sub[..., 1] + 0.114 * sub[..., 2]

    # 尺度自适应局部均值核：避免大脸上小核完全落进深色虹膜内部而漏检
    k = max(5, int(round(bw * 0.16)) | 1)
    k = min(k, max(3, min(inner_h, inner_w) | 1))
    local = ndimage.uniform_filter(zone, size=k)

    min_area = max(2.0, bw * bh * 0.00025)
    max_area = max(96.0, bw * bh * 0.035)

    def _collect_cands(diff_th: float, abs_th: float) -> list[tuple[float, float, float, float]]:
        dark = (zone < (local - diff_th)) & (zone < abs_th)
        lbl, n = ndimage.label(dark)
        out_cands: list[tuple[float, float, float, float]] = []
        for idx in range(1, n + 1):
            ys, xs = np.where(lbl == idx)
            area = float(len(xs))
            if area < min_area or area > max_area:
                continue
            out_cands.append((area, float(xs.mean()), float(ys.mean()), float(zone[ys, xs].min())))
        return out_cands

    cands = _collect_cands(14.0, 118.0)
    if len(cands) < 2:
        cands = _collect_cands(10.0, 135.0)
    if len(cands) < 2:
        return None

    left_cands = [c for c in cands if c[1] < inner_w * 0.52]
    right_cands = [c for c in cands if c[1] > inner_w * 0.48]
    if not left_cands or not right_cands:
        return None

    min_dx = bw * 0.22
    max_dx = bw * 0.72
    best: tuple[float, tuple[float, float, float, float], tuple[float, float, float, float]] | None = None
    for a in left_cands:
        for b in right_cands:
            if a[1] >= b[1]:
                continue
            dx = b[1] - a[1]
            dy = abs(b[2] - a[2])
            if dx < min_dx or dx > max_dx or dy > dx * 0.60:
                continue
            area_term = min(a[0], b[0]) * 1.5 + 0.5 * (a[0] + b[0])
            align_term = max(0.25, 1.0 - 0.5 * dy / max(1.0, dx))
            dark_term = 1.0 + 0.015 * max(0.0, 120.0 - 0.5 * (a[3] + b[3]))
            center_err = abs(0.5 * (a[1] + b[1]) - 0.5 * inner_w) / max(1.0, inner_w)
            center_term = max(0.3, 1.0 - 0.5 * center_err)
            score = area_term * align_term * dark_term * center_term
            if best is None or score > best[0]:
                best = (score, a, b)

    if best is None:
        return None
    _, l_c, r_c = best
    return (
        (x0_in + l_c[1], y0_in + l_c[2]),
        (x0_in + r_c[1], y0_in + r_c[2]),
    )


def _resolve_face_eyes(
    canvas_rgb: np.ndarray,
    face: Face,
) -> tuple[tuple[float, float], tuple[float, float]]:
    """结合 YuNet 关键点与 bbox 暗斑定位，返回左右眼画布坐标 (le, re)。"""
    le, re = (face.le, face.re) if face.le[0] <= face.re[0] else (face.re, face.le)
    bw = max(1.0, float(face.bbox[2]))
    eye_sep = float(np.hypot(re[0] - le[0], re[1] - le[1]))

    # 非人类或侧头/动漫大眼导致 YuNet 眼距严重塌缩（< 0.28*bw）时，改用 bbox 自主搜眼
    if getattr(face, "category", "human") != "human" or eye_sep < bw * 0.28:
        located = _locate_eyes_by_bbox(canvas_rgb, face.bbox)
        if located is not None:
            return located
        return le, re

    # YuNet 眼距正常：在每只眼 ±0.12*eye_sep 小邻域内微调到最暗瞳孔质心（仅当确有暗核时）
    h_img, w_img = canvas_rgb.shape[:2]
    r_win = max(2, int(round(eye_sep * 0.12)))
    refined: list[tuple[float, float]] = []
    for ex, ey in (le, re):
        x0 = max(0, int(round(ex)) - r_win)
        x1 = min(w_img, int(round(ex)) + r_win + 1)
        y0 = max(0, int(round(ey)) - r_win)
        y1 = min(h_img, int(round(ey)) + r_win + 1)
        if x1 - x0 < 2 or y1 - y0 < 2:
            refined.append((ex, ey))
            continue
        sub = canvas_rgb[y0:y1, x0:x1].astype(np.float32)
        lum = 0.299 * sub[..., 0] + 0.587 * sub[..., 1] + 0.114 * sub[..., 2]
        p15 = float(np.percentile(lum, 15))
        dark = (lum <= min(95.0, p15 + 15.0)) & (lum < 95.0)
        if int(dark.sum()) >= 2:
            ys, xs = np.where(dark)
            refined.append((float(x0 + xs.mean()), float(y0 + ys.mean())))
        else:
            refined.append((ex, ey))
    return refined[0], refined[1]


def _cell_src_bounds(
    r: int, c: int, scale_x: float, scale_y: float, h_img: int, w_img: int
) -> tuple[int, int, int, int]:
    y0 = max(0, int(np.floor(r * scale_y)))
    y1 = min(h_img, max(y0 + 1, int(np.ceil((r + 1) * scale_y))))
    x0 = max(0, int(np.floor(c * scale_x)))
    x1 = min(w_img, max(x0 + 1, int(np.ceil((c + 1) * scale_x))))
    return y0, y1, x0, x1


def _refine_face_features_grid(
    canvas_rgb: np.ndarray,
    grid_rgb: np.ndarray,
    mask: np.ndarray,
    faces: list[Face],
    scale: float = 8.0,
    scale_x: float | None = None,
    scale_y: float | None = None,
    roi_box: tuple[float, float, float, float] | None = None,
) -> tuple[np.ndarray, np.ndarray]:
    """
    依据人脸关键点与原图高分辨子格采样做「忠实于原片」的多尺度五官保真：
    1) 全尺度注入五官/面部优先级图，保护微格眼睛/眉/唇不被平滑与限色裁切吞掉；
    2) 低中格数下逐格比对高分辨原图子块，按真实比例重现瞳仁/虹膜/眼白/高光、眉弓与红唇；
    3) 严格闭眼守卫：闭眼/低对比睡眼绝不强行涂黑瞳或点假高光，也绝不把竖瞳或白条画到真脸上。
    """
    sx = float(scale_x if scale_x is not None else scale)
    sy = float(scale_y if scale_y is not None else scale)
    h, w = grid_rgb.shape[:2]
    h_img, w_img = canvas_rgb.shape[:2]
    priority = np.zeros((h, w), dtype=np.float32)

    work_faces: list[Face] = list(faces) if faces else []
    if roi_box is not None and len(roi_box) == 4:
        rx0 = max(0.0, min(1.0, float(roi_box[0]))) * w_img
        ry0 = max(0.0, min(1.0, float(roi_box[1]))) * h_img
        rx1 = max(0.0, min(1.0, float(roi_box[2]))) * w_img
        ry1 = max(0.0, min(1.0, float(roi_box[3]))) * h_img
        rb = (rx0, ry0, rx1 - rx0, ry1 - ry0)
        if rb[2] >= 8.0 and rb[3] >= 8.0:
            if not any(_iou(f.bbox, rb) > 0.25 for f in work_faces):
                work_faces.append(_face_from_bbox("roi", rb, 0.90, bbox_reliable=True))

    if not work_faces:
        return grid_rgb, priority

    out = grid_rgb.copy()
    yy_g, xx_g = np.mgrid[0:h, 0:w].astype(np.float32)

    for f in work_faces:
        cat = getattr(f, "category", "human")
        is_animal = cat == "animal"
        is_roi = cat == "roi"

        le_px, re_px = _resolve_face_eyes(canvas_rgb, f)
        eye_sep_px = max(2.0, abs(re_px[0] - le_px[0]))
        eye_sep_cells = eye_sep_px / max(1e-3, sx)

        # 估计脸颊/非眼局部参考肤色（毛色），用于从肤色中精准识别有色虹膜
        fx, fy, fw, fh = f.bbox
        sx0 = max(0, int(fx + fw * 0.22))
        sx1 = min(w_img, int(fx + fw * 0.78))
        sy0 = max(0, int(fy + fh * 0.48))
        sy1 = min(h_img, int(fy + fh * 0.78))
        if sx1 > sx0 and sy1 > sy0:
            cheek_pts = canvas_rgb[sy0:sy1, sx0:sx1].reshape(-1, 3).astype(np.float32)
            c_lum = 0.299 * cheek_pts[:, 0] + 0.587 * cheek_pts[:, 1] + 0.114 * cheek_pts[:, 2]
            mid_pts = cheek_pts[(c_lum >= 45.0) & (c_lum <= 235.0)]
            skin_med = np.median(mid_pts if len(mid_pts) >= 8 else cheek_pts, axis=0)
        else:
            skin_med = np.array([180.0, 150.0, 130.0], dtype=np.float32)

        # 1) 全尺度构建面部优先级图（高格数下不涂改格色，但同样保护五官预算）
        for ex, ey in (re_px, le_px):
            gc_e, gr_e = ex / sx, ey / sy
            rr_e = max(0.55, eye_sep_cells * 0.30)
            g_eye = np.exp(-(((xx_g - gc_e) / rr_e) ** 2 + ((yy_g - gr_e) / (rr_e * 0.85)) ** 2))
            priority = np.maximum(priority, g_eye * 0.96)

        for bx, by in (f.brow_re, f.brow_le):
            gc_b, gr_b = bx / sx, by / sy
            rr_b = max(0.5, eye_sep_cells * 0.30)
            g_brow = np.exp(-(((xx_g - gc_b) / rr_b) ** 2 + ((yy_g - gr_b) / (rr_b * 0.75)) ** 2))
            priority = np.maximum(priority, g_brow * 0.82)

        if is_animal or is_roi:
            n_gx, n_gy = f.nose[0] / sx, f.nose[1] / sy
            n_r = max(0.5, eye_sep_cells * 0.26)
            g_nose = np.exp(-(((xx_g - n_gx) / n_r) ** 2 + ((yy_g - n_gy) / (n_r * 0.8)) ** 2))
            priority = np.maximum(priority, g_nose * 0.78)
        else:
            mx = (f.rmouth[0] + f.lmouth[0]) / 2.0
            my = (f.rmouth[1] + f.lmouth[1]) / 2.0
            mw_g = max(0.55, abs(f.rmouth[0] - f.lmouth[0]) / sx * 0.58)
            g_lip = np.exp(-(((xx_g - mx / sx) / mw_g) ** 2 + ((yy_g - my / sy) / max(0.45, mw_g * 0.55)) ** 2))
            priority = np.maximum(priority, g_lip * 0.84)

        face_cx = (fx + fw / 2.0) / sx
        face_cy = (fy + fh / 2.0) / sy
        g_face = np.exp(-(((xx_g - face_cx) / max(1.0, fw / sx * 0.5)) ** 2 + ((yy_g - face_cy) / max(1.0, fh / sy * 0.5)) ** 2))
        priority = np.maximum(priority, g_face * 0.22)

        # 2) 低中分辨率下，逐眼忠实子格重构
        if 1.6 <= eye_sep_cells < 9.5:
            # 严格互不碰撞的眼睛半径，绝不会左右眼合并或画到眉弓/脸颊上
            rx = min(2, max(0, int(eye_sep_cells * 0.20)))
            ry = min(2, max(0, int(round(rx * 0.85))))
            r_patch = max(2.0, eye_sep_px * 0.24)

            for ex, ey in (re_px, le_px):
                px0 = max(0, int(ex - r_patch))
                px1 = min(w_img, int(ex + r_patch) + 1)
                py0 = max(0, int(ey - r_patch))
                py1 = min(h_img, int(ey + r_patch) + 1)
                eye_patch = canvas_rgb[py0:py1, px0:px1].reshape(-1, 3).astype(np.float32)
                if len(eye_patch) < 4:
                    continue

                ep_lum = 0.299 * eye_patch[:, 0] + 0.587 * eye_patch[:, 1] + 0.114 * eye_patch[:, 2]
                p08 = float(np.percentile(ep_lum, 8))
                p92 = float(np.percentile(ep_lum, 92))
                # 闭眼 / 低对比守卫：闭合睡眼/糊成一片绝不硬画瞳孔或假高光
                if (p92 - p08) < 42.0 or p08 > 92.0:
                    continue

                dark_thresh = min(72.0, p08 + 38.0)
                ep_ch = eye_patch.max(axis=1) - eye_patch.min(axis=1)
                ep_glint_n = int(((eye_patch.min(axis=1) >= 210.0) & (ep_ch <= 26.0)).sum())
                has_src_glint = ep_glint_n >= max(2, int(0.015 * len(eye_patch)))

                dark_cands = eye_patch[ep_lum <= dark_thresh]
                fallback_dark = (
                    np.median(dark_cands, axis=0).round().clip(0, 255).astype(np.uint8)
                    if len(dark_cands) > 0
                    else np.array([18, 18, 20], dtype=np.uint8)
                )

                gc = max(0, min(w - 1, int(round((ex + 0.0) / sx - 0.5)))) if eye_sep_cells >= 2.2 else max(0, min(w - 1, int(ex / sx)))
                gr = max(0, min(h - 1, int(round(ey / sy - 0.5)))) if eye_sep_cells >= 2.2 else max(0, min(h - 1, int(ey / sy)))
                # 用中心浮点索引对齐格子中心
                gc = max(0, min(w - 1, int(np.floor(ex / sx))))
                gr = max(0, min(h - 1, int(np.floor(ey / sy))))
                if not mask[gr, gc]:
                    continue

                skin_lum = float(0.299 * skin_med[0] + 0.587 * skin_med[1] + 0.114 * skin_med[2])

                # 统计眼框内每个网格子块的真实像素组成
                pupil_best = (0.0, gr, gc, fallback_dark)
                glint_best: tuple[float, int, int] | None = None
                cell_stats: dict[tuple[int, int], tuple[float, np.ndarray | None, float, np.ndarray | None, float, np.ndarray | None]] = {}

                for rr in range(max(0, gr - ry), min(h, gr + ry + 1)):
                    for cc in range(max(0, gc - rx), min(w, gc + rx + 1)):
                        if not mask[rr, cc]:
                            continue
                        cy0, cy1, cx0, cx1 = _cell_src_bounds(rr, cc, sx, sy, h_img, w_img)
                        tile = canvas_rgb[cy0:cy1, cx0:cx1].reshape(-1, 3).astype(np.float32)
                        if len(tile) == 0:
                            continue
                        t_lum = 0.299 * tile[:, 0] + 0.587 * tile[:, 1] + 0.114 * tile[:, 2]
                        t_ch = tile.max(axis=1) - tile.min(axis=1)
                        t_min = tile.min(axis=1)

                        m_dark = t_lum <= dark_thresh
                        m_glint = (t_min >= 210.0) & (t_ch <= 26.0)
                        m_sclera = (t_lum >= 175.0) & (t_ch <= 32.0)
                        d_skin = np.linalg.norm(tile - skin_med[None, :], axis=1)
                        m_iris = (t_ch >= 26.0) & (t_lum >= 50.0) & (t_lum <= 220.0) & (d_skin >= 28.0)

                        n_tot = float(len(tile))
                        f_dark = float(m_dark.sum()) / n_tot
                        f_glint = float(m_glint.sum()) / n_tot
                        f_sclera = float(m_sclera.sum()) / n_tot
                        f_iris = float(m_iris.sum()) / n_tot

                        c_dark = np.median(tile[m_dark], axis=0).round().clip(0, 255).astype(np.uint8) if m_dark.any() else None
                        c_sclera = np.median(tile[m_sclera], axis=0).round().clip(0, 255).astype(np.uint8) if m_sclera.any() else None
                        c_iris = np.median(tile[m_iris], axis=0).round().clip(0, 255).astype(np.uint8) if m_iris.any() else None

                        cell_stats[(rr, cc)] = (f_dark, c_dark, f_sclera, c_sclera, f_iris, c_iris)

                        if max(abs(rr - gr), abs(cc - gc)) <= 1:
                            # 加权中心距离避免瞳孔中心飘到眼框边缘
                            score_p = f_dark - 0.08 * (abs(rr - gr) + abs(cc - gc))
                            if score_p > pupil_best[0]:
                                pupil_best = (score_p, rr, cc, c_dark if c_dark is not None else fallback_dark)

                        if has_src_glint and f_glint >= 0.08:
                            if glint_best is None or f_glint > glint_best[0]:
                                glint_best = (f_glint, rr, cc)

                pr, pc, p_col = pupil_best[1], pupil_best[2], pupil_best[3]
                if pupil_best[0] >= 0.18:
                    out[pr, pc] = p_col
                    priority[pr, pc] = 1.0

                for (rr, cc), (f_dark, c_dark, f_sclera, c_sclera, f_iris, c_iris) in cell_stats.items():
                    if (rr, cc) == (pr, pc):
                        continue
                    # 优先保深色眼线/睫毛与有色虹膜，再检真眼白（防止白皙肤色误充当眼白抹掉睫毛）
                    if f_iris >= 0.28 and c_iris is not None:
                        out[rr, cc] = c_iris
                        priority[rr, cc] = max(priority[rr, cc], 0.92)
                    elif f_dark >= 0.30 and c_dark is not None:
                        out[rr, cc] = c_dark
                        priority[rr, cc] = max(priority[rr, cc], 0.90)
                    elif abs(rr - gr) <= 1 and f_sclera >= 0.30 and c_sclera is not None:
                        s_lum = 0.299 * float(c_sclera[0]) + 0.587 * float(c_sclera[1]) + 0.114 * float(c_sclera[2])
                        if s_lum >= max(195.0, skin_lum + 18.0):
                            out[rr, cc] = c_sclera
                            priority[rr, cc] = max(priority[rr, cc], 0.90)

                if has_src_glint and eye_sep_cells >= 3.2 and glint_best is not None:
                    _, hr, hc = glint_best
                    if (hr, hc) != (pr, pc):
                        out[hr, hc] = np.array([255, 255, 255], dtype=np.uint8)
                        priority[hr, hc] = 1.0

        # 3) 眉弓、嘴唇、动物鼻头的原图子块忠实锁定
        if eye_sep_cells < 7.5:
            # 眉弓：比对下方肤色格，仅当原图子块确有足够深色眉像素时才锁
            for bx, by in (f.brow_re, f.brow_le):
                gc_b = max(0, min(w - 1, int(np.floor(bx / sx))))
                gr_b = max(0, min(h - 1, int(np.floor(by / sy))))
                if not mask[gr_b, gc_b]:
                    continue
                cy0, cy1, cx0, cx1 = _cell_src_bounds(gr_b, gc_b, sx, sy, h_img, w_img)
                tile = canvas_rgb[cy0:cy1, cx0:cx1].reshape(-1, 3).astype(np.float32)
                if len(tile) == 0:
                    continue
                t_lum = 0.299 * tile[:, 0] + 0.587 * tile[:, 1] + 0.114 * tile[:, 2]
                m_b = t_lum < 98.0
                if float(m_b.mean()) < 0.22:
                    continue
                brow_col = np.median(tile[m_b], axis=0)
                brow_lum = float(0.299 * brow_col[0] + 0.587 * brow_col[1] + 0.114 * brow_col[2])
                if gr_b + 1 < h and mask[gr_b + 1, gc_b]:
                    by0, by1, bx0, bx1 = _cell_src_bounds(gr_b + 1, gc_b, sx, sy, h_img, w_img)
                    below = canvas_rgb[by0:by1, bx0:bx1].reshape(-1, 3).astype(np.float32)
                    if len(below) > 0:
                        below_lum = float(np.median(0.299 * below[:, 0] + 0.587 * below[:, 1] + 0.114 * below[:, 2]))
                        if below_lum - brow_lum < 26.0:
                            continue
                out[gr_b, gc_b] = np.clip(np.round(brow_col), 0, 255).astype(np.uint8)
                priority[gr_b, gc_b] = max(priority[gr_b, gc_b], 0.85)

            if is_animal or is_roi:
                gc_n = max(0, min(w - 1, int(np.floor(f.nose[0] / sx))))
                gr_n = max(0, min(h - 1, int(np.floor(f.nose[1] / sy))))
                if mask[gr_n, gc_n]:
                    cy0, cy1, cx0, cx1 = _cell_src_bounds(gr_n, gc_n, sx, sy, h_img, w_img)
                    tile = canvas_rgb[cy0:cy1, cx0:cx1].reshape(-1, 3).astype(np.float32)
                    if len(tile) > 0:
                        t_lum = 0.299 * tile[:, 0] + 0.587 * tile[:, 1] + 0.114 * tile[:, 2]
                        m_dark_n = t_lum < 105.0
                        m_pink_n = ((tile[:, 0] - tile[:, 1]) >= 26.0) & (tile[:, 0] >= 145.0)
                        if float(m_dark_n.mean()) >= 0.22:
                            out[gr_n, gc_n] = np.median(tile[m_dark_n], axis=0).round().clip(0, 255).astype(np.uint8)
                            priority[gr_n, gc_n] = max(priority[gr_n, gc_n], 0.86)
                        elif float(m_pink_n.mean()) >= 0.25:
                            out[gr_n, gc_n] = np.median(tile[m_pink_n], axis=0).round().clip(0, 255).astype(np.uint8)
                            priority[gr_n, gc_n] = max(priority[gr_n, gc_n], 0.86)
            else:
                # 唇：按真实嘴角跨度在源子块中寻找红润唇像素（显著红于上下肤色才锁）
                lx_m, rx_m = min(f.lmouth[0], f.rmouth[0]), max(f.lmouth[0], f.rmouth[0])
                mx = 0.5 * (lx_m + rx_m)
                my = 0.5 * (f.lmouth[1] + f.rmouth[1])
                half_span = max(0.0, 0.25 * (rx_m - lx_m))
                seen_lip_cells: set[tuple[int, int]] = set()
                for mpx in (mx - half_span, mx, mx + half_span):
                    gc_m = max(0, min(w - 1, int(np.floor(mpx / sx))))
                    gr_m = max(0, min(h - 1, int(np.floor(my / sy))))
                    if (gr_m, gc_m) in seen_lip_cells or not mask[gr_m, gc_m]:
                        continue
                    seen_lip_cells.add((gr_m, gc_m))
                    cy0, cy1, cx0, cx1 = _cell_src_bounds(gr_m, gc_m, sx, sy, h_img, w_img)
                    tile = canvas_rgb[cy0:cy1, cx0:cx1].reshape(-1, 3).astype(np.float32)
                    if len(tile) == 0:
                        continue
                    m_lip = ((tile[:, 0] - tile[:, 1]) >= 20.0) & ((tile[:, 0] - tile[:, 2]) >= 16.0)
                    if float(m_lip.mean()) < 0.25:
                        continue
                    lip_col = np.median(tile[m_lip], axis=0)
                    lip_rg = float(lip_col[0] - lip_col[1])
                    ref_rg: list[float] = []
                    for nr in (gr_m - 1, gr_m + 1):
                        if 0 <= nr < h and mask[nr, gc_m]:
                            ny0, ny1, nx0, nx1 = _cell_src_bounds(nr, gc_m, sx, sy, h_img, w_img)
                            nt = canvas_rgb[ny0:ny1, nx0:nx1].reshape(-1, 3).astype(np.float32)
                            if len(nt) > 0:
                                ref_rg.append(float(np.median(nt[:, 0] - nt[:, 1])))
                    if ref_rg and (lip_rg - min(ref_rg)) < 10.0:
                        continue
                    out[gr_m, gc_m] = np.clip(np.round(lip_col), 0, 255).astype(np.uint8)
                    priority[gr_m, gc_m] = max(priority[gr_m, gc_m], 0.88)

    return out, np.clip(priority, 0.0, 1.0)


def _cleanup_isolated_fg(mask: np.ndarray, min_component: int = 8) -> np.ndarray:
    """清除异形抠底后的微小孤立噪点连通域。"""
    h, w = mask.shape
    visited = np.zeros((h, w), dtype=bool)
    out = np.zeros((h, w), dtype=bool)
    for r in range(h):
        for c in range(w):
            if not mask[r, c] or visited[r, c]:
                continue
            comp: list[tuple[int, int]] = []
            q = deque([(r, c)])
            visited[r, c] = True
            while q:
                cr, cc = q.popleft()
                comp.append((cr, cc))
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = cr + dr, cc + dc
                    if 0 <= nr < h and 0 <= nc < w and mask[nr, nc] and not visited[nr, nc]:
                        visited[nr, nc] = True
                        q.append((nr, nc))
            if len(comp) >= min_component:
                for cr, cc in comp:
                    out[cr, cc] = True
    return out if out.any() else mask


def _apply_one_bead_outline(
    idx_grid: np.ndarray,
    mask: np.ndarray,
    outline_idx: int,
) -> tuple[np.ndarray, np.ndarray]:
    """围绕有效豆子主体外侧生成 1 格 4-邻域深色描边。"""
    h, w = mask.shape
    new_mask = mask.copy()
    new_grid = idx_grid.copy()
    outline_coords: list[tuple[int, int]] = []
    for r in range(h):
        for c in range(w):
            if mask[r, c]:
                continue
            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                nr, nc = r + dr, c + dc
                if 0 <= nr < h and 0 <= nc < w and mask[nr, nc]:
                    outline_coords.append((r, c))
                    break
    for r, c in outline_coords:
        new_mask[r, c] = True
        new_grid[r, c] = outline_idx
    return new_grid, new_mask


def _extract_grid_reference_cells(rgba: np.ndarray, target_w: int, target_h: int) -> tuple[np.ndarray, np.ndarray]:
    """从网格参考图提取中心稳定色彩：先裁去底部字幕与白边，再取每格中心 50% 中位数。"""
    rgb = rgba[:, :, :3]
    alpha = rgba[:, :, 3]
    # 若右下/底部存在明显全白字幕栏，从底部上扫裁剪白条
    h, w, _ = rgb.shape
    non_white = (np.min(rgb, axis=2) < 245) | (alpha < 250)
    if non_white.any():
        ys, xs = np.where(non_white)
        y0, y1 = max(0, int(ys.min()) - 2), min(h, int(ys.max()) + 3)
        x0, x1 = max(0, int(xs.min()) - 2), min(w, int(xs.max()) + 3)
        rgb = rgb[y0:y1, x0:x1]
        alpha = alpha[y0:y1, x0:x1]

    ch, cw, _ = rgb.shape
    grid_rgb = np.zeros((target_h, target_w, 3), dtype=np.uint8)
    mask = np.zeros((target_h, target_w), dtype=bool)
    for oy in range(target_h):
        cy0 = oy * ch / target_h
        cy1 = (oy + 1) * ch / target_h
        sy0 = max(0, int(round(cy0 + 0.25 * (cy1 - cy0))))
        sy1 = min(ch, max(sy0 + 1, int(round(cy1 - 0.25 * (cy1 - cy0)))))
        for ox in range(target_w):
            cx0 = ox * cw / target_w
            cx1 = (ox + 1) * cw / target_w
            sx0 = max(0, int(round(cx0 + 0.25 * (cx1 - cx0))))
            sx1 = min(cw, max(sx0 + 1, int(round(cx1 - 0.25 * (cx1 - cx0)))))
            fg = alpha[sy0:sy1, sx0:sx1] >= 128
            if float(fg.mean()) < 0.4:
                continue
            med = np.median(rgb[sy0:sy1, sx0:sx1][fg], axis=0)
            grid_rgb[oy, ox] = np.clip(np.round(med), 0, 255).astype(np.uint8)
            mask[oy, ox] = True
    return grid_rgb, mask


def _pick_nearest_palette_idx(
    rgb: np.ndarray,
    full_pal_lab: np.ndarray,
    allowed_indices: list[int],
    used_set: set[int],
) -> int:
    """将目标混合色映射至最接近的允许色卡索引，并轻微偏好图纸已用颜色避免过度增色。"""
    lab = skcolor.rgb2lab((rgb.astype(np.float64) / 255.0).reshape(1, 1, 3)).reshape(1, 3)
    cand_labs = full_pal_lab[allowed_indices]
    dists = delta_e2000_matrix(lab, cand_labs).reshape(-1)
    # 若图纸已有极近色，略微减权优先复用已有色号
    adjusted = np.array(
        [d - (2.4 if allowed_indices[i] in used_set else 0.0) for i, d in enumerate(dists)],
        dtype=np.float64,
    )
    return allowed_indices[int(np.argmin(adjusted))]


def _smooth_round_eyes_and_aa(
    idx_grid: np.ndarray,
    mask: np.ndarray,
    full_pal: list[dict[str, Any]],
    full_pal_lab: np.ndarray,
    code_to_idx: dict[str, int],
    allowed_indices: list[int],
) -> np.ndarray:
    """
    圆润大眼与圆形特征抗锯齿优化：
    1) 自动识别紧凑深色圆形/椭圆区域（眼睛、瞳孔、鼻头），过滤细长外描边与大块阴影；
    2) 削去生硬直角并收束核心圆弧，在外斜角 L 型凹槽自动填补约 44% 过渡抗锯齿珠；
    3) 对成对眼睛保留/点亮干净的 H1 纯白高光眼神光，消除像素锯齿与棱角感。
    """
    out = idx_grid.copy()
    h, w = out.shape
    if h < 12 or w < 12:
        return out

    pal_rgb = np.array([e["rgb"] for e in full_pal], dtype=np.float64)
    pal_lum = pal_rgb[:, 0] * 0.299 + pal_rgb[:, 1] * 0.587 + pal_rgb[:, 2] * 0.114
    lum_grid = np.where(mask, pal_lum[out], 255.0)
    used_set = {int(x) for x in out[mask]}

    dark_mask = mask & (lum_grid < 88.0)
    visited = np.zeros((h, w), dtype=bool)
    candidates: list[dict[str, Any]] = []

    for r in range(h):
        for c in range(w):
            if not dark_mask[r, c] or visited[r, c]:
                continue
            comp: list[tuple[int, int]] = []
            q: deque[tuple[int, int]] = deque([(r, c)])
            visited[r, c] = True
            while q:
                cr, cc = q.popleft()
                comp.append((cr, cc))
                for dr in (-1, 0, 1):
                    for dc in (-1, 0, 1):
                        if dr == 0 and dc == 0:
                            continue
                        nr, nc = cr + dr, cc + dc
                        if 0 <= nr < h and 0 <= nc < w and dark_mask[nr, nc] and not visited[nr, nc]:
                            visited[nr, nc] = True
                            q.append((nr, nc))

            if len(comp) < 1 or len(comp) > max(64, int(w * h * 0.055)):
                continue
            rs = [p[0] for p in comp]
            cs = [p[1] for p in comp]
            r0, r1, c0, c1 = min(rs), max(rs), min(cs), max(cs)
            if r0 == 0 or r1 == h - 1 or c0 == 0 or c1 == w - 1:
                continue
            bh, bw = r1 - r0 + 1, c1 - c0 + 1
            if bh > max(11, int(h * 0.24)) or bw > max(11, int(w * 0.24)):
                continue
            if max(bh, bw) / max(1, min(bh, bw)) > 2.2:
                continue

            comp_set = set(comp)
            interior_bright: list[tuple[int, int]] = []
            touch_unmasked = 0
            for pr in range(r0, r1 + 1):
                for pc in range(c0, c1 + 1):
                    if (pr, pc) in comp_set:
                        for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                            nr, nc = pr + dr, pc + dc
                            if not (0 <= nr < h and 0 <= nc < w and mask[nr, nc]):
                                touch_unmasked += 1
                                break
                    elif mask[pr, pc] and lum_grid[pr, pc] >= 160.0:
                        dark_nbrs = sum(
                            1
                            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1))
                            if (pr + dr, pc + dc) in comp_set
                        )
                        if dark_nbrs >= 3:
                            interior_bright.append((pr, pc))

            raw_fill = len(comp) / max(1, bh * bw)
            fill_ratio = (len(comp) + len(interior_bright)) / max(1, bh * bw)
            if raw_fill < 0.50 or fill_ratio < 0.54 or touch_unmasked > 1:
                continue

            comp_indices = [int(out[pr, pc]) for pr, pc in comp_set]
            dark_idx = max(set(comp_indices), key=lambda ix: (comp_indices.count(ix), -pal_lum[ix]))

            bg_rgbs: list[np.ndarray] = []
            bg_indices: list[int] = []
            ring_total = 0
            ring_bright = 0
            ring_lum_sum = 0.0
            for rr in range(max(0, r0 - 2), min(h, r1 + 3)):
                for cc in range(max(0, c0 - 2), min(w, c1 + 3)):
                    if not mask[rr, cc] or (rr, cc) in comp_set or (rr, cc) in interior_bright:
                        continue
                    lum = float(lum_grid[rr, cc])
                    ring_total += 1
                    ring_lum_sum += lum
                    if lum >= 115.0:
                        ring_bright += 1
                    if lum >= 95.0:
                        bg_rgbs.append(pal_rgb[int(out[rr, cc])])
                        bg_indices.append(int(out[rr, cc]))
            if not bg_rgbs or ring_total == 0:
                continue
            ring_bright_ratio = ring_bright / ring_total
            ring_avg_lum = ring_lum_sum / ring_total
            if len(comp) <= 2 and (ring_bright_ratio < 0.62 or ring_avg_lum < 125.0):
                continue

            candidates.append(
                {
                    "comp": comp_set,
                    "r0": r0,
                    "r1": r1,
                    "c0": c0,
                    "c1": c1,
                    "bh": bh,
                    "bw": bw,
                    "cy": (r0 + r1) / 2.0,
                    "cx": (c0 + c1) / 2.0,
                    "area": len(comp) + len(interior_bright),
                    "raw_fill": raw_fill,
                    "bright": interior_bright,
                    "ring_bright_ratio": ring_bright_ratio,
                    "ring_avg_lum": ring_avg_lum,
                    "dark_idx": dark_idx,
                    "dom_bg_idx": max(set(bg_indices), key=bg_indices.count),
                    "local_bg_rgb": np.median(np.array(bg_rgbs), axis=0),
                }
            )

    if not candidates:
        return out

    # 配对验证对称双眼，优先选择亮度对比最清晰、高度对齐最紧密的对组
    pair_scores: list[tuple[int, int, float]] = []
    for i, ci in enumerate(candidates):
        if ci["ring_bright_ratio"] < 0.50 or ci["cy"] > h * 0.74:
            continue
        for j in range(i + 1, len(candidates)):
            cj = candidates[j]
            if cj["ring_bright_ratio"] < 0.50 or cj["cy"] > h * 0.74:
                continue
            dy = abs(ci["cy"] - cj["cy"])
            dx = abs(ci["cx"] - cj["cx"])
            ratio = min(ci["area"], cj["area"]) / max(1, max(ci["area"], cj["area"]))
            if dy <= max(2.2, h * 0.055) and 3.0 <= dx <= w * 0.45 and ratio >= 0.25 and abs(ci["ring_avg_lum"] - cj["ring_avg_lum"]) <= 58.0:
                score = (ci["ring_bright_ratio"] + cj["ring_bright_ratio"]) * 10.0 - dy * 2.0 + min(ci["area"], cj["area"]) * 0.4
                pair_scores.append((i, j, score))
    pair_scores.sort(key=lambda x: -x[2])

    paired_used: set[int] = set()
    eye_pairs: list[tuple[int, int]] = []
    for i, j, _ in pair_scores:
        if i not in paired_used and j not in paired_used:
            paired_used.add(i)
            paired_used.add(j)
            eye_pairs.append((i, j))

    confirmed_eye_ids: set[int] = set()
    for i, j in eye_pairs:
        confirmed_eye_ids.add(i)
        confirmed_eye_ids.add(j)
    for i, ci in enumerate(candidates):
        if ci["bright"] and ci["area"] >= 6:
            confirmed_eye_ids.add(i)

    white_idx = code_to_idx.get("H1", allowed_indices[0])

    # 1) 成对眼睛执行尺寸、高度对齐与瞳孔色深等大对称校准
    for i, j in eye_pairs:
        ci, cj = candidates[i], candidates[j]
        left, right = (ci, cj) if ci["cx"] <= cj["cx"] else (cj, ci)
        shared_dark = left["dark_idx"] if pal_lum[left["dark_idx"]] <= pal_lum[right["dark_idx"]] else right["dark_idx"]
        dx = abs(left["cx"] - right["cx"])
        max_area = max(left["area"], right["area"])

        if max_area <= 4:
            th, tw = (1, 1) if (dx <= 5.2 or max_area <= 2) else (2, 2)
            same_row = abs(left["cy"] - right["cy"]) <= 1.15
            l_r = int(round((left["cy"] + right["cy"]) / 2.0)) if same_row else left["r0"]
            r_r = l_r if same_row else right["r0"]
            for feat_item, tc_r in ((left, l_r), (right, r_r)):
                for pr, pc in feat_item["comp"]:
                    if mask[pr, pc]:
                        out[pr, pc] = feat_item["dom_bg_idx"]
                rs0 = tc_r if th == 1 else int(round(tc_r - (th - 1) / 2.0))
                cs0 = int(round(feat_item["cx"])) if tw == 1 else int(round(feat_item["cx"] - (tw - 1) / 2.0))
                for dr in range(th):
                    for dc in range(tw):
                        rr, cc = rs0 + dr, cs0 + dc
                        if 0 <= rr < h and 0 <= cc < w and mask[rr, cc]:
                            out[rr, cc] = shared_dark
        elif (
            pal_lum[shared_dark] <= 48.0
            and left["raw_fill"] >= 0.70
            and right["raw_fill"] >= 0.70
            and left["ring_bright_ratio"] >= 0.72
            and right["ring_bright_ratio"] >= 0.72
            and 0.72 <= (left["bh"] / max(1, left["bw"])) <= 1.38
            and 0.72 <= (right["bh"] / max(1, right["bw"])) <= 1.38
        ):
            target_h = max(3, int(round((left["bh"] + right["bh"]) / 2.0)))
            target_w = max(3, int(round((left["bw"] + right["bw"]) / 2.0)))
            same_row = abs(left["cy"] - right["cy"]) <= 1.15
            shared_cy = (left["cy"] + right["cy"]) / 2.0 if same_row else left["cy"]
            for feat_item, t_cy in ((left, shared_cy), (right, shared_cy if same_row else right["cy"])):
                for pr, pc in feat_item["comp"]:
                    if mask[pr, pc]:
                        out[pr, pc] = feat_item["dom_bg_idx"]
                r0 = max(1, min(h - target_h - 1, int(round(t_cy - (target_h - 1) / 2.0))))
                c0 = max(1, min(w - target_w - 1, int(round(feat_item["cx"] - (target_w - 1) / 2.0))))
                r1, c1 = r0 + target_h - 1, c0 + target_w - 1
                cy, cx = (r0 + r1) / 2.0, (c0 + c1) / 2.0
                ry, rx = max(1.0, target_h / 2.0), max(1.0, target_w / 2.0)
                core_set: set[tuple[int, int]] = set()
                for rr in range(r0, r1 + 1):
                    for cc in range(c0, c1 + 1):
                        if not mask[rr, cc]:
                            continue
                        if target_h == 3 and target_w == 3:
                            if rr in (r0, r1) and cc in (c0, c1):
                                continue
                            core_set.add((rr, cc))
                        elif ((rr - cy) / ry) ** 2 + ((cc - cx) / rx) ** 2 <= 0.90:
                            core_set.add((rr, cc))
                for rr, cc in core_set:
                    out[rr, cc] = shared_dark
                if target_h >= 5 and target_w >= 5:
                    for rr in range(max(0, r0 - 1), min(h, r1 + 2)):
                        for cc in range(max(0, c0 - 1), min(w, c1 + 2)):
                            if not mask[rr, cc] or (rr, cc) in core_set:
                                continue
                            ortho = sum(1 for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)) if (rr + dr, cc + dc) in core_set)
                            if ortho >= 2 and lum_grid[rr, cc] >= 95.0:
                                blend = 0.26 * pal_rgb[shared_dark] + 0.74 * feat_item["local_bg_rgb"]
                                aa_idx = _pick_nearest_palette_idx(blend, full_pal_lab, allowed_indices, used_set)
                                out[rr, cc] = aa_idx
                                used_set.add(aa_idx)
                if target_h >= 4 and target_w >= 4 and len(core_set) >= 10:
                    hr = max(r0, min(r1, int(round(cy - max(0.5, target_h * 0.22)))))
                    hc = max(c0, min(c1, int(round(cx - max(0.5, target_w * 0.22)))))
                    if (hr, hc) in core_set:
                        out[hr, hc] = white_idx

    # 2) 未成对的孤立正圆卡通特征（如大号动漫眼/鼻头，绝不对真实人眼或棕色眼眶强盖圆形）
    for cid, feat in enumerate(candidates):
        if cid in paired_used:
            continue
        bh, bw = feat["bh"], feat["bw"]
        if bh < 3 or bw < 3 or bh > 6 or bw > 6:
            continue
        dark_idx = feat["dark_idx"]
        if (
            pal_lum[dark_idx] > 46.0
            or feat["raw_fill"] < 0.72
            or feat["ring_bright_ratio"] < 0.74
            or abs(bh - bw) > 1
        ):
            continue
        r0, r1, c0, c1 = feat["r0"], feat["r1"], feat["c0"], feat["c1"]
        cy, cx = feat["cy"], feat["cx"]
        comp_set = feat["comp"]
        dark_rgb = pal_rgb[dark_idx]
        local_bg_rgb = feat["local_bg_rgb"]
        dom_bg_idx = feat["dom_bg_idx"]

        ry = max(1.0, bh / 2.0)
        rx = max(1.0, bw / 2.0)
        core_set = set()
        for rr in range(r0, r1 + 1):
            for cc in range(c0, c1 + 1):
                if not mask[rr, cc]:
                    continue
                if bh == 3 and bw == 3:
                    if (rr in (r0, r1)) and (cc in (c0, c1)):
                        continue
                    core_set.add((rr, cc))
                elif ((rr - cy) / ry) ** 2 + ((cc - cx) / rx) ** 2 <= 0.90:
                    core_set.add((rr, cc))
        if not core_set:
            continue

        preserved_bright = {pt for pt in feat["bright"] if pt in core_set}
        for rr, cc in core_set:
            if (rr, cc) not in preserved_bright:
                out[rr, cc] = dark_idx

        apply_soft_aa = (bh >= 5 and bw >= 5)
        for rr in range(max(0, r0 - 1), min(h, r1 + 2)):
            for cc in range(max(0, c0 - 1), min(w, c1 + 2)):
                if not mask[rr, cc] or (rr, cc) in core_set:
                    continue
                core_ortho = sum(1 for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)) if (rr + dr, cc + dc) in core_set)
                is_corner = (rr in (r0, r1)) and (cc in (c0, c1))
                if apply_soft_aa and (core_ortho >= 2 or (is_corner and (rr, cc) in comp_set and core_ortho >= 1)):
                    blend = 0.26 * dark_rgb + 0.74 * local_bg_rgb
                    aa_idx = _pick_nearest_palette_idx(blend, full_pal_lab, allowed_indices, used_set)
                    out[rr, cc] = aa_idx
                    used_set.add(aa_idx)
                elif (rr, cc) in comp_set:
                    out[rr, cc] = dom_bg_idx

        if cid in confirmed_eye_ids and (preserved_bright or (bh >= 4 and bw >= 4 and len(core_set) >= 10)):
            if preserved_bright:
                for br, bc in preserved_bright:
                    out[br, bc] = white_idx
            else:
                hr = max(r0, min(r1, int(round(cy - max(0.5, bh * 0.22)))))
                hc = max(c0, min(c1, int(round(cx - max(0.5, bw * 0.22)))))
                if (hr, hc) in core_set:
                    out[hr, hc] = white_idx

    return out


def convert_image(
    img: Image.Image,
    mode: str = "photo_fusion",
    target_w: int = 52,
    target_h: int = 52,
    max_colors: int = 32,
    suppress_green_cast: bool = True,
    smooth_eyes: bool = True,
    remove_bg: bool = False,
    add_outline: bool = False,
    outline_code: str = "H5",
    seed: int = 42,
    style: str = "photo_refined",
    auto_detect_grid: bool = False,
    brand: str | None = None,
    use_face_landmarks: bool = True,
    focus_face: bool = False,
    face_box: tuple[float, float, float, float] | None = None,
) -> dict[str, Any]:
    """
    统一图像转拼豆网格入口：返回标准化的 MARD 221 网格 (`grid[r][c]`) 及统计信息。
    """
    if mode == "pixel_art_align":
        align_img = img
        if focus_face and face_box is not None and len(face_box) == 4:
            aw, ah = img.size
            ax0 = max(0, int(face_box[0] * aw))
            ay0 = max(0, int(face_box[1] * ah))
            ax1 = min(aw, int(face_box[2] * aw))
            ay1 = min(ah, int(face_box[3] * ah))
            if ax1 - ax0 >= 12 and ay1 - ay0 >= 12:
                align_img = img.crop((ax0, ay0, ax1, ay1))
        return align_pixel_art_to_grid(
            align_img,
            target_w=None if auto_detect_grid else target_w,
            target_h=None if auto_detect_grid else target_h,
            max_colors=max_colors,
            suppress_green_cast=suppress_green_cast,
            remove_bg=remove_bg,
            add_outline=add_outline,
            outline_code=outline_code,
            brand=brand,
        )

    tw = max(12, min(256, int(target_w)))
    th = max(12, min(256, int(target_h)))
    cap = max(4, min(64, int(max_colors)))
    valid_modes = ("photo_fusion", "cutout_outline", "grid_extract", "pixel_art_cel")
    clean_mode = mode if mode in valid_modes else "photo_fusion"

    full_pal, code_to_entry, full_code_to_idx, full_pal_lab, _ = get_palette_maps()
    sub_pal_raw, sub_pal_lab, sub_de_mat = filter_palette_subset(suppress_green_cast=suppress_green_cast, brand=brand)
    # 兼容 legacy 量化函数（其内部会调用 entry["rgb"].astype(int)）
    sub_pal = [{**e, "rgb": np.array(e["rgb"], dtype=np.int16)} for e in sub_pal_raw]

    rgba_src = img.convert("RGBA")
    rgba_arr = np.array(rgba_src)
    if suppress_green_cast:
        rgba_arr = _neutralize_pale_green_cast(rgba_arr)

    # 是否已通过真实人脸关键点做过五官精修（若为 True 则不再走暗斑猜眼启发式）
    face_detected = False
    is_pixel_cel = clean_mode == "pixel_art_cel" or (
        style == "pixel_art_cel" and clean_mode in ("photo_fusion", "cutout_outline")
    )
    in_place_face_box: tuple[float, float, float, float] | None = None
    if clean_mode in ("photo_fusion", "pixel_art_cel") and not remove_bg:
        if focus_face and face_box is not None and len(face_box) == 4:
            sh, sw = rgba_arr.shape[:2]
            x0 = max(0, int(face_box[0] * sw))
            y0 = max(0, int(face_box[1] * sh))
            x1 = min(sw, int(face_box[2] * sw))
            y1 = min(sh, int(face_box[3] * sh))
            if x1 - x0 >= 12 and y1 - y0 >= 12:
                rgba_arr = rgba_arr[y0:y1, x0:x1]
        elif focus_face and use_face_landmarks:
            try:
                sh, sw = rgba_arr.shape[:2]
                faces = detect_all_faces(rgba_arr[:, :, :3])
                if faces and getattr(faces[0], "bbox_reliable", True):
                    fx, fy, fw, fh = faces[0].bbox
                    mx, my = fw * 0.35, fh * 0.40
                    x0 = max(0, int(fx - mx))
                    y0 = max(0, int(fy - my))
                    x1 = min(sw, int(fx + fw + mx))
                    y1 = min(sh, int(fy + fh + my))
                    if x1 - x0 >= 12 and y1 - y0 >= 12:
                        rgba_arr = rgba_arr[y0:y1, x0:x1]
            except Exception:
                pass
        elif not focus_face and face_box is not None and len(face_box) == 4:
            in_place_face_box = face_box

    if is_pixel_cel and clean_mode != "grid_extract":
        idx_sub, mask = convert_pixel_art_cel(
            img=Image.fromarray(rgba_arr, "RGBA"),
            target_w=tw,
            target_h=th,
            max_colors=cap,
            sub_pal=sub_pal,
            sub_pal_lab=sub_pal_lab,
            sub_de_mat=sub_de_mat,
            suppress_green_cast=suppress_green_cast,
            remove_bg=remove_bg or (clean_mode == "cutout_outline"),
            add_outline=add_outline,
            use_face_landmarks=use_face_landmarks,
            in_place_face_box=in_place_face_box,
        )
    elif clean_mode == "grid_extract":
        grid_rgb, mask = _extract_grid_reference_cells(rgba_arr, tw, th)
        if remove_bg:
            # 去除最外圈近似纯白背景格（泛洪）
            visited = np.zeros((th, tw), dtype=bool)
            q: deque[tuple[int, int]] = deque()
            for r in range(th):
                for c in (0, tw - 1):
                    if mask[r, c] and not visited[r, c]:
                        visited[r, c] = True
                        q.append((r, c))
            for c in range(tw):
                for r in (0, th - 1):
                    if mask[r, c] and not visited[r, c]:
                        visited[r, c] = True
                        q.append((r, c))
            while q:
                r, c = q.popleft()
                if np.min(grid_rgb[r, c]) >= 238:
                    mask[r, c] = False
                    for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                        nr, nc = r + dr, c + dc
                        if 0 <= nr < th and 0 <= nc < tw and mask[nr, nc] and not visited[nr, nc]:
                            visited[nr, nc] = True
                            q.append((nr, nc))
        # 直接 CIEDE2000 映射并限色
        fg_rgb = grid_rgb[mask].astype(np.float64) / 255.0
        idx_sub = np.zeros((th, tw), dtype=np.int32)
        if len(fg_rgb) > 0:
            fg_lab = skcolor.rgb2lab(fg_rgb.reshape(1, -1, 3)).reshape(-1, 3)
            dists = delta_e2000_matrix(fg_lab, sub_pal_lab)
            idx_sub[mask] = np.argmin(dists, axis=1).astype(np.int32)
        idx_sub = keep_exact_color_count_reduce(
            idx_sub,
            mask,
            sub_pal,
            sub_pal_lab,
            target_colors=cap,
            protected_codes={"H1", "H16", "H5"},
            pal_de_mat=sub_de_mat,
        )
    elif clean_mode == "cutout_outline":
        rgba_cut = _auto_remove_backdrop_rgba(rgba_arr)
        rgba_crop = _crop_to_foreground(rgba_cut, pad_ratio=0.02)
        margin = 1 if add_outline else 0
        rgba_canvas = _fit_rgba_to_canvas(rgba_crop, tw, th, margin=margin)
        grid_rgb, mask = _sample_tiles_exact(rgba_canvas, tw, th)
        mask = _cleanup_isolated_fg(mask, min_component=6)
        idx_sub, protected = pindou_studio_photo_quantize(
            grid_rgb,
            mask,
            sub_pal,
            sub_pal_lab,
            sub_de_mat,
            max_colors=cap,
            has_outer_alpha=True,
            seed=seed,
        )
        idx_sub = keep_exact_color_count_reduce(
            idx_sub,
            mask,
            sub_pal,
            sub_pal_lab,
            target_colors=cap,
            protected_codes=protected | {"H1", "H5"},
            pal_de_mat=sub_de_mat,
        )
    else:
        # photo_fusion
        if remove_bg:
            rgba_cut = _auto_remove_backdrop_rgba(rgba_arr)
            rgba_crop = _crop_to_foreground(rgba_cut, pad_ratio=0.02)
            margin = 1 if add_outline else 0
            rgba_canvas = _fit_rgba_to_canvas(rgba_crop, tw, th, margin=margin)
            has_alpha = True
        else:
            # 满格贴合，保留主体完整构图（按目标画布比例居中裁切到高分辨率，再做边缘感知采样）
            fit_pil = ImageOps.fit(
                Image.fromarray(rgba_arr, "RGBA"),
                (tw * 8, th * 8),
                method=Image.Resampling.LANCZOS,
                centering=(0.5, 0.5),
            )
            rgba_canvas = np.array(fit_pil)
            has_alpha = False
        grid_rgb, mask = _sample_tiles_exact(rgba_canvas, tw, th)
        # 人脸关键点 / ROI 引导的忠实五官精修 + 优先级保护（含低格数瞳仁/虹膜/眼白/高光/眉/唇与闭眼守卫）
        face_priority = None
        if (use_face_landmarks or in_place_face_box is not None) and not remove_bg:
            try:
                canvas_rgb = rgba_canvas[:, :, :3]
                faces = detect_all_faces(canvas_rgb) if use_face_landmarks else []
                if faces or in_place_face_box is not None:
                    grid_rgb, face_priority = _refine_face_features_grid(
                        canvas_rgb,
                        grid_rgb,
                        mask,
                        faces,
                        scale_x=8.0,
                        scale_y=8.0,
                        roi_box=in_place_face_box,
                    )
                    if faces or face_priority.any():
                        face_detected = True
            except Exception:
                face_priority = None
        # Gentle photo grain smoothing while leaving sharp edges & facial features intact
        if mask.any():
            from .pixel_cel import _oklab_bilateral_passes, compute_local_oklab_contrast, oklab_planes_to_rgb, rgb_to_oklab_planes

            pl, pa, pb = rgb_to_oklab_planes(grid_rgb)
            lc = compute_local_oklab_contrast(pl, pa, pb, win_size=3)
            prot_bilat = (lc >= 0.10) | ((face_priority >= 0.45) if face_priority is not None else False)
            sm_l, sm_a, sm_b = _oklab_bilateral_passes(pl, pa, pb, mask, passes=1, radius=1, sigma_r=0.025, protect_mask=prot_bilat)
            grid_rgb = oklab_planes_to_rgb(sm_l, sm_a, sm_b)
        if not mask.any():
            mask[:, :] = True
        idx_sub, protected = pindou_studio_photo_quantize(
            grid_rgb,
            mask,
            sub_pal,
            sub_pal_lab,
            sub_de_mat,
            max_colors=cap,
            has_outer_alpha=has_alpha,
            seed=seed,
            priority_map=face_priority,
        )
        idx_sub = keep_exact_color_count_reduce(
            idx_sub,
            mask,
            sub_pal,
            sub_pal_lab,
            target_colors=cap,
            protected_codes=protected | {"H1"},
            pal_de_mat=sub_de_mat,
            priority_map=face_priority,
        )

    # 将 sub_pal 索引映射回全量 221 基准索引，方便统一描边与导出
    sub_to_full = np.array([full_code_to_idx[e["code"]] for e in sub_pal], dtype=np.int32)
    full_idx_grid = sub_to_full[idx_sub]

    is_pixel_cel = clean_mode == "pixel_art_cel" or (
        style == "pixel_art_cel" and clean_mode in ("photo_fusion", "cutout_outline")
    )
    if smooth_eyes and clean_mode != "grid_extract" and not is_pixel_cel and not face_detected:
        full_idx_grid = _smooth_round_eyes_and_aa(
            full_idx_grid,
            mask,
            full_pal,
            full_pal_lab,
            full_code_to_idx,
            sub_to_full.tolist(),
        )

    if add_outline and bool((~mask).any()):
        out_code_norm = normalize_mard_code(outline_code) or "H5"
        outline_full_idx = full_code_to_idx.get(out_code_norm, full_code_to_idx["H5"])
        full_idx_grid, mask = _apply_one_bead_outline(full_idx_grid, mask, outline_full_idx)

    grid: list[list[str | None]] = []
    used_codes: set[str] = set()
    bead_count = 0
    for r in range(th):
        row_list: list[str | None] = []
        for c in range(tw):
            if mask[r, c]:
                code = full_pal[int(full_idx_grid[r, c])]["code"]
                row_list.append(code)
                used_codes.add(code)
                bead_count += 1
            else:
                row_list.append(None)
        grid.append(row_list)

    return {
        "width": tw,
        "height": th,
        "grid": grid,
        "mode": clean_mode,
        "bead_count": bead_count,
        "color_count": len(used_codes),
    }
