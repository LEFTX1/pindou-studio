# -*- coding: utf-8 -*-
"""
Pixel-Art Floating-Point Pitch Auto-Aligner (`pixel_align`):
Orchestrates native grid detection (via pixel_grid_detector), crisp glint-preserving
cell sampling with whole-image precomputed OKLab planes + flat-cell fast-path,
backdrop/halo purification (via sprite_purifier), catchlight-priority resampling,
and true-color MARD 221 brand quantization.
"""

from __future__ import annotations

from collections import Counter
from typing import Any

import numpy as np
from PIL import Image
from skimage import color as skcolor

from .palette import delta_e2000_matrix, filter_palette_subset, get_palette_maps, normalize_mard_code
from .pixel_cel import compute_local_oklab_contrast, pick_crisp_cell_color, rgb_to_oklab_planes
from .pixel_grid_detector import (
    best_axis_phase,
    compute_local_cut_bounds,
    detect_pixel_art_grid,
    score_axis_grid,
    top_fft_pitches,
)
from .quantize_helpers import keep_exact_color_count_reduce
from .sprite_purifier import consolidate_flat_ai_zones, strip_ai_backdrop_and_halo

# Backwards-compatible internal symbol aliases (for diagnostic utilities)
_top_fft_pitches = top_fft_pitches
_score_axis_grid = score_axis_grid
_best_axis_phase = best_axis_phase
_compute_local_cut_bounds = compute_local_cut_bounds
_strip_ai_backdrop_and_halo = strip_ai_backdrop_and_halo
_consolidate_flat_ai_zones = consolidate_flat_ai_zones


def _detect_drawn_grid_lines(
    lum_map: np.ndarray,
    x_cuts: np.ndarray,
    y_cuts: np.ndarray,
) -> bool:
    """Detect crisp inter-cell drawn grid lines (e.g. bead-chart lines) along grid cut borders."""
    h, w = lum_map.shape
    if len(x_cuts) < 10 or len(y_cuts) < 10:
        return False
    cut_xs = np.clip(x_cuts[1:-1], 1, w - 2)
    cut_ys = np.clip(y_cuts[1:-1], 1, h - 2)
    mid_xs = np.clip((x_cuts[:-1] + x_cuts[1:]) // 2, 0, w - 1)
    mid_ys = np.clip((y_cuts[:-1] + y_cuts[1:]) // 2, 0, h - 1)
    cut_x_lum = np.minimum(lum_map[:, cut_xs], np.minimum(lum_map[:, cut_xs - 1], lum_map[:, cut_xs + 1]))
    mid_x_lum = lum_map[:, mid_xs]
    dark_diff_x = float((mid_x_lum.mean(axis=0)[:-1] - cut_x_lum.mean(axis=0) >= 12.0).mean())
    cut_y_lum = np.minimum(lum_map[cut_ys, :], np.minimum(lum_map[cut_ys - 1, :], lum_map[cut_ys + 1, :]))
    mid_y_lum = lum_map[mid_ys, :]
    dark_diff_y = float((mid_y_lum.mean(axis=1)[:-1] - cut_y_lum.mean(axis=1) >= 12.0).mean())
    return dark_diff_x >= 0.45 or dark_diff_y >= 0.45


def _sample_aligned_cells(
    rgb: np.ndarray,
    alpha: np.ndarray,
    gw: int,
    gh: int,
    phase_x: float = 0.0,
    phase_y: float = 0.0,
    keep_glints: bool = True,
    use_auto: bool = True,
    grad_dx: np.ndarray | None = None,
    grad_dy: np.ndarray | None = None,
    x_cuts_override: list[int] | np.ndarray | None = None,
    y_cuts_override: list[int] | np.ndarray | None = None,
) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    """
    Sample phase- and locally-gradient-aligned pixel cells with whole-image precomputed OKLab planes,
    O(1) flat-cell fast-path, drawn grid-line interior stripping, and catchlight rescue.
    """
    h, w, _ = rgb.shape
    f = rgb.astype(np.float32)
    if grad_dx is None:
        grad_dx = np.abs(np.diff(f, axis=1)).sum(axis=2).mean(axis=0)
    if grad_dy is None:
        grad_dy = np.abs(np.diff(f, axis=0)).sum(axis=2).mean(axis=1)

    x_cuts = np.array(x_cuts_override, dtype=np.int32) if x_cuts_override is not None and len(x_cuts_override) == gw + 1 else compute_local_cut_bounds(grad_dx, w, gw, phase_x)
    y_cuts = np.array(y_cuts_override, dtype=np.int32) if y_cuts_override is not None and len(y_cuts_override) == gh + 1 else compute_local_cut_bounds(grad_dy, h, gh, phase_y)

    lum_map = 0.299 * f[:, :, 0] + 0.587 * f[:, :, 1] + 0.114 * f[:, :, 2]
    has_drawn_grid = use_auto and (w / float(max(1, gw)) >= 7.0) and (h / float(max(1, gh)) >= 7.0) and _detect_drawn_grid_lines(lum_map, x_cuts, y_cuts)
    grad = np.abs(np.diff(lum_map, axis=0, prepend=lum_map[:1, :])) + np.abs(np.diff(lum_map, axis=1, prepend=lum_map[:, :1]))
    flat_wt = np.exp(-0.16 * grad)

    # Single whole-image OKLab transform avoids 20,000+ micro-patch OKLab invocations
    img_ok_l, img_ok_a, img_ok_b = rgb_to_oklab_planes(rgb)

    cell_rgb = np.zeros((gh, gw, 3), dtype=np.uint8)
    mask = np.zeros((gh, gw), dtype=bool)
    edge_protect = np.zeros((gh, gw), dtype=bool)
    trim_ratio = 0.22 if has_drawn_grid else 0.10

    for r in range(gh):
        ry0, ry1 = int(y_cuts[r]), max(int(y_cuts[r]) + 1, int(y_cuts[r + 1]))
        pad_y = max(1, min((ry1 - ry0) // 3, int(round((ry1 - ry0) * trim_ratio)))) if (ry1 - ry0) >= 7 else 0
        y0, y1 = ry0 + pad_y, max(ry0 + pad_y + 1, ry1 - pad_y)
        ym0 = y0 + max(0, (y1 - y0) // 5)
        ym1 = max(ym0 + 1, y1 - max(0, (y1 - y0) // 5))
        sy0_n, sy1_n = max(0, y0 - (y1 - y0)), min(h, y1 + (y1 - y0))
        for c in range(gw):
            rx0, rx1 = int(x_cuts[c]), max(int(x_cuts[c]) + 1, int(x_cuts[c + 1]))
            pad_x = max(1, min((rx1 - rx0) // 3, int(round((rx1 - rx0) * trim_ratio)))) if (rx1 - rx0) >= 7 else 0
            x0, x1 = rx0 + pad_x, max(rx0 + pad_x + 1, rx1 - pad_x)
            a_box = alpha[y0:y1, x0:x1]
            fg_box = a_box >= 128
            if float(fg_box.mean()) < 0.42:
                continue

            sub_rgb_2d = rgb[y0:y1, x0:x1]
            all_fg = bool(fg_box.all())
            patch = sub_rgb_2d.reshape(-1, 3) if all_fg else sub_rgb_2d[fg_box]

            # Homogeneous flat-cell fast-path (skips clustering & OKLab scans on uniform fills)
            p_span = int((patch.max(axis=0).astype(np.int16) - patch.min(axis=0).astype(np.int16)).max())
            if p_span <= 6:
                cell_rgb[r, c] = patch[0] if p_span == 0 else np.median(patch, axis=0).astype(np.uint8)
                mask[r, c] = True
                continue

            xm0 = x0 + max(0, (x1 - x0) // 5)
            xm1 = max(xm0 + 1, x1 - max(0, (x1 - x0) // 5))
            sub_wt_2d = flat_wt[y0:y1, x0:x1].copy()
            if use_auto:
                sub_wt_2d[ym0 - y0:ym1 - y0, xm0 - x0:xm1 - x0] *= 2.5
            wt_p = sub_wt_2d.reshape(-1) if all_fg else sub_wt_2d[fg_box]

            sx0_n, sx1_n = max(0, x0 - (x1 - x0)), min(w, x1 + (x1 - x0))
            nbr_view = rgb[sy0_n:sy1_n, sx0_n:sx1_n]
            nbr_flat = nbr_view.reshape(-1, 3)
            n_step = max(1, len(nbr_flat) // 256)
            nbr_sub = nbr_flat[::n_step]
            nbr_l = img_ok_l[sy0_n:sy1_n, sx0_n:sx1_n].reshape(-1)[::n_step]
            nbr_a = img_ok_a[sy0_n:sy1_n, sx0_n:sx1_n].reshape(-1)[::n_step]
            nbr_b = img_ok_b[sy0_n:sy1_n, sx0_n:sx1_n].reshape(-1)[::n_step]

            if keep_glints and len(patch) >= 4:
                med_col = np.median(patch, axis=0)
                nbr_med = np.median(nbr_sub, axis=0)
                nbr_lum = float(nbr_med[0]) * 0.299 + float(nbr_med[1]) * 0.587 + float(nbr_med[2]) * 0.114
                bright = patch.min(axis=1) >= 220
                dark = patch.max(axis=1) <= 52
                b_frac = float(bright.mean())
                if 0.16 <= b_frac <= 0.42 and float(med_col.mean()) < 155.0 and nbr_lum < 175.0:
                    col_b, _ = pick_crisp_cell_color(patch[bright], allow_minority_rescue=False)
                    cell_rgb[r, c] = col_b
                    mask[r, c] = True
                    edge_protect[r, c] = True
                    continue
                if not has_drawn_grid and float(dark.mean()) >= 0.28 and float(med_col.mean()) > 135.0 and nbr_lum > 125.0:
                    col_d, _ = pick_crisp_cell_color(patch[dark], allow_minority_rescue=False)
                    cell_rgb[r, c] = col_d
                    mask[r, c] = True
                    edge_protect[r, c] = True
                    continue

            p_l = img_ok_l[y0:y1, x0:x1].reshape(-1) if all_fg else img_ok_l[y0:y1, x0:x1][fg_box]
            p_a = img_ok_a[y0:y1, x0:x1].reshape(-1) if all_fg else img_ok_a[y0:y1, x0:x1][fg_box]
            p_b = img_ok_b[y0:y1, x0:x1].reshape(-1) if all_fg else img_ok_b[y0:y1, x0:x1][fg_box]

            rescued, is_feat = pick_crisp_cell_color(
                patch,
                weights=wt_p,
                min_outlier_frac=0.14 if not use_auto else 0.20,
                allow_minority_rescue=keep_glints and not has_drawn_grid,
                nbr_patch_rgb=nbr_sub,
                patch_oklab=(p_l, p_a, p_b),
                nbr_oklab=(nbr_l, nbr_a, nbr_b),
            )
            cell_rgb[r, c] = rescued
            mask[r, c] = True
            edge_protect[r, c] = is_feat
    return cell_rgb, mask, edge_protect


def _resample_purified_sprite_to_target(
    src_rgb: np.ndarray,
    src_mask: np.ndarray,
    src_prot: np.ndarray,
    tw: int,
    th: int,
) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    """
    Contour- & catchlight-aware area-overlap resampling from purified native sprite (sh x sw)
    into target bead size (th x tw), keeping vivid accents & eye catchlights intact without dark bloat.
    """
    sh, sw = src_mask.shape
    out_rgb = np.zeros((th, tw, 3), dtype=np.uint8)
    out_mask = np.zeros((th, tw), dtype=bool)
    out_prot = np.zeros((th, tw), dtype=bool)
    scale_x = sw / float(tw)
    scale_y = sh / float(th)
    down_scale = max(scale_x, scale_y)

    # Upscaling or ~1:1: dominant overlap mapping preserves crisp sprite lines/eyebrows/lips with zero zigzag
    if scale_x <= 1.05 and scale_y <= 1.05:
        for tr in range(th):
            fy0, fy1 = tr * scale_y, (tr + 1) * scale_y
            sr0, sr1 = max(0, int(np.floor(fy0))), min(sh, int(np.ceil(fy1)))
            for tc in range(tw):
                fx0, fx1 = tc * scale_x, (tc + 1) * scale_x
                sc0, sc1 = max(0, int(np.floor(fx0))), min(sw, int(np.ceil(fx1)))
                best_w = -1.0
                fg_w = 0.0
                tot_w = 0.0
                best_src = None
                for sr in range(sr0, sr1):
                    oy = min(fy1, sr + 1.0) - max(fy0, float(sr))
                    if oy <= 1e-6:
                        continue
                    for sc in range(sc0, sc1):
                        ox = min(fx1, sc + 1.0) - max(fx0, float(sc))
                        if ox <= 1e-6:
                            continue
                        w_ov = oy * ox
                        tot_w += w_ov
                        if not src_mask[sr, sc]:
                            continue
                        fg_w += w_ov
                        if w_ov > best_w:
                            best_w = w_ov
                            best_src = (sr, sc)
                if best_src is not None and tot_w > 0.0 and fg_w / tot_w >= 0.45:
                    out_rgb[tr, tc] = src_rgb[best_src]
                    out_mask[tr, tc] = True
                    out_prot[tr, tc] = bool(src_prot[best_src])
        return out_rgb, out_mask, out_prot

    src_f = src_rgb.astype(np.float32)
    src_lum = 0.299 * src_f[:, :, 0] + 0.587 * src_f[:, :, 1] + 0.114 * src_f[:, :, 2]

    for tr in range(th):
        fy0, fy1 = tr * scale_y, (tr + 1) * scale_y
        fy_mid = 0.5 * (fy0 + fy1)
        fy_half = max(0.5, 0.5 * (fy1 - fy0))
        sr0, sr1 = max(0, int(np.floor(fy0))), min(sh, int(np.ceil(fy1)))
        for tc in range(tw):
            fx0, fx1 = tc * scale_x, (tc + 1) * scale_x
            fx_mid = 0.5 * (fx0 + fx1)
            fx_half = max(0.5, 0.5 * (fx1 - fx0))
            sc0, sc1 = max(0, int(np.floor(fx0))), min(sw, int(np.ceil(fx1)))

            fg_cols: list[np.ndarray] = []
            fg_wts: list[float] = []
            dark_cols: list[np.ndarray] = []
            dark_wts: list[float] = []
            glint_cols: list[np.ndarray] = []
            glint_wts: list[float] = []
            tot_area = fg_area = dark_area = glint_area = fg_w_sum = 0.0

            for sr in range(sr0, sr1):
                oy = min(fy1, sr + 1.0) - max(fy0, float(sr))
                if oy <= 1e-6:
                    continue
                cy_off = abs((sr + 0.5) - fy_mid) / fy_half
                wy_ctr = 1.0 + 0.9 * max(0.0, 1.0 - cy_off)
                for sc in range(sc0, sc1):
                    ox = min(fx1, sc + 1.0) - max(fx0, float(sc))
                    if ox <= 1e-6:
                        continue
                    w_ov = oy * ox
                    cx_off = abs((sc + 0.5) - fx_mid) / fx_half
                    w_ctr = w_ov * wy_ctr * (1.0 + 0.9 * max(0.0, 1.0 - cx_off))
                    tot_area += w_ov
                    if not src_mask[sr, sc]:
                        continue
                    fg_area += w_ov
                    fg_w_sum += w_ctr
                    col = src_rgb[sr, sc]
                    lum = float(src_lum[sr, sc])
                    fg_cols.append(col)
                    fg_wts.append(w_ctr)
                    if lum <= 50.0:
                        dark_area += w_ov
                        dark_cols.append(col)
                        dark_wts.append(w_ctr)
                    col_ch = int(col.max()) - int(col.min())
                    if src_prot[sr, sc] and int(col.min()) >= 224 and col_ch <= 24:
                        glint_area += w_ov
                        glint_cols.append(col)
                        glint_wts.append(w_ctr)

            if tot_area <= 0.0 or not fg_cols:
                continue
            fg_frac = fg_area / tot_area
            dark_frac = dark_area / tot_area
            if fg_frac < 0.38 and dark_frac < 0.25:
                continue

            patch = np.array(fg_cols, dtype=np.uint8)
            wts = np.array(fg_wts, dtype=np.float32)
            nsr0, nsr1 = max(0, sr0 - 1), min(sh, sr1 + 1)
            nsc0, nsc1 = max(0, sc0 - 1), min(sw, sc1 + 1)
            nbr_fg = src_mask[nsr0:nsr1, nsc0:nsc1]
            nbr_patch = src_rgb[nsr0:nsr1, nsc0:nsc1][nbr_fg]
            nbr_lum = float(src_lum[nsr0:nsr1, nsc0:nsc1][nbr_fg].mean()) if len(nbr_patch) else 255.0

            if glint_cols and glint_area / max(1e-6, fg_area) >= 0.16 and dark_area / max(1e-6, fg_area) >= 0.28 and nbr_lum < 155.0:
                best_col, _ = pick_crisp_cell_color(np.array(glint_cols, dtype=np.uint8), weights=np.array(glint_wts, dtype=np.float32), allow_minority_rescue=False)
                out_rgb[tr, tc] = best_col
                out_mask[tr, tc] = True
                out_prot[tr, tc] = True
                continue

            chrom_acc_cols: list[np.ndarray] = []
            chrom_acc_wts: list[float] = []
            chrom_area = 0.0
            for col_c, w_c in zip(fg_cols, fg_wts):
                cmax = int(col_c.max())
                cmin = int(col_c.min())
                span_c = cmax - cmin
                sat_c = span_c / float(max(1, cmax))
                lum_c = 0.299 * float(col_c[0]) + 0.587 * float(col_c[1]) + 0.114 * float(col_c[2])
                if span_c >= 64 and sat_c >= 0.44 and lum_c > 64.0:
                    chrom_acc_cols.append(col_c)
                    chrom_acc_wts.append(w_c)
                    chrom_area += w_c
            if chrom_acc_cols and chrom_area >= max(dark_area, 0.42 * fg_w_sum) and chrom_area / max(1e-6, fg_w_sum) < 0.78:
                best_ch, _ = pick_crisp_cell_color(np.array(chrom_acc_cols, dtype=np.uint8), weights=np.array(chrom_acc_wts, dtype=np.float32), allow_minority_rescue=False)
                med_fg = np.median(patch, axis=0)
                if float(np.linalg.norm(best_ch.astype(np.float32) - med_fg)) >= 48.0:
                    out_rgb[tr, tc] = best_ch
                    out_mask[tr, tc] = True
                    out_prot[tr, tc] = True
                    continue

            dark_w_ratio = float(sum(dark_wts)) / max(1e-6, fg_w_sum)
            dark_thresh = 0.36 if down_scale <= 1.35 else (0.38 if nbr_lum >= 168.0 else 0.44)
            if dark_cols and dark_w_ratio >= dark_thresh:
                best_col, _ = pick_crisp_cell_color(np.array(dark_cols, dtype=np.uint8), weights=np.array(dark_wts, dtype=np.float32), allow_minority_rescue=False)
                out_rgb[tr, tc] = best_col
                out_mask[tr, tc] = True
                out_prot[tr, tc] = True
                continue

            prot_acc_cols: list[np.ndarray] = []
            prot_acc_wts: list[float] = []
            prot_area = 0.0
            for sr in range(sr0, sr1):
                oy = min(fy1, sr + 1.0) - max(fy0, float(sr))
                if oy <= 1e-6:
                    continue
                for sc in range(sc0, sc1):
                    ox = min(fx1, sc + 1.0) - max(fx0, float(sc))
                    if ox <= 1e-6 or not src_mask[sr, sc] or not src_prot[sr, sc]:
                        continue
                    w_ov = oy * ox
                    prot_area += w_ov
                    prot_acc_cols.append(src_rgb[sr, sc])
                    prot_acc_wts.append(w_ov)
            if down_scale <= 1.65 and prot_acc_cols and 0.32 <= prot_area / max(1e-6, fg_area) < 0.55:
                best_p, _ = pick_crisp_cell_color(np.array(prot_acc_cols, dtype=np.uint8), weights=np.array(prot_acc_wts, dtype=np.float32), allow_minority_rescue=False)
                med_fg = np.median(patch, axis=0)
                if float(np.linalg.norm(best_p.astype(np.float32) - med_fg)) >= 52.0:
                    out_rgb[tr, tc] = best_p
                    out_mask[tr, tc] = True
                    out_prot[tr, tc] = True
                    continue

            best_col, is_feat = pick_crisp_cell_color(
                patch,
                weights=wts,
                min_outlier_frac=0.28,
                allow_minority_rescue=(down_scale <= 1.35),
                nbr_patch_rgb=nbr_patch if len(nbr_patch) else None,
            )
            out_rgb[tr, tc] = best_col
            out_mask[tr, tc] = True
            out_prot[tr, tc] = is_feat
    return out_rgb, out_mask, out_prot


def align_pixel_art_to_grid(
    img: Image.Image,
    target_w: int | None = None,
    target_h: int | None = None,
    max_colors: int = 36,
    suppress_green_cast: bool = True,
    remove_bg: bool = False,
    add_outline: bool = False,
    outline_code: str = "H5",
    denoise_level: int = 0,
    brand: str | None = None,
) -> dict[str, Any]:
    """
    Two-stage AI/pixel-art to bead purifier:
    Stage 1 recovers native grid via DP cut boundaries, strips fake checkerboards/vignettes/halos,
    and consolidates flat color drift;
    Stage 2 resamples cleanly to target dimensions and maps onto MARD 221 beads with true-color guards.
    """
    rgba = np.array(img.convert("RGBA"))
    rgb = rgba[:, :, :3]
    alpha = rgba[:, :, 3]
    h, w, _ = rgb.shape
    f_rgb = rgb.astype(np.float32)
    grad_dx = np.abs(np.diff(f_rgb, axis=1)).sum(axis=2).mean(axis=0)
    grad_dy = np.abs(np.diff(f_rgb, axis=0)).sum(axis=2).mean(axis=1)
    det = detect_pixel_art_grid(rgb)

    use_auto = not (target_w and target_w > 0 and target_h and target_h > 0)
    gw = max(12, min(240, int(target_w) if target_w and target_w > 0 else det["gw"]))
    gh = max(12, min(240, int(target_h) if target_h and target_h > 0 else det["gh"]))
    cap = max(4, min(64, int(max_colors)))

    nat_gw, nat_gh = int(det["gw"]), int(det["gh"])
    recoverable_native = (
        (not use_auto)
        and (det["edge_score"] >= 3.2 and det["median_intra_std"] <= 14.0)
        and (14 <= nat_gw <= 240 and 14 <= nat_gh <= 240)
        and (w / float(nat_gw) >= 2.5 and h / float(nat_gh) >= 2.5)
    )

    if use_auto or recoverable_native:
        ph_x = float(det.get("phase_x", 0.0))
        ph_y = float(det.get("phase_y", 0.0))
        nat_rgb, nat_mask, nat_prot = _sample_aligned_cells(
            rgb,
            alpha,
            nat_gw,
            nat_gh,
            phase_x=ph_x,
            phase_y=ph_y,
            keep_glints=True,
            use_auto=True,
            grad_dx=grad_dx,
            grad_dy=grad_dy,
            x_cuts_override=det.get("x_cuts"),
            y_cuts_override=det.get("y_cuts"),
        )
        if remove_bg and nat_mask.any():
            nat_mask = strip_ai_backdrop_and_halo(nat_rgb, nat_mask)
        nl, na, nb = rgb_to_oklab_planes(nat_rgb)
        nat_prot = nat_prot | (nat_mask & (compute_local_oklab_contrast(nl, na, nb, win_size=3) >= 0.18))
        nat_rgb = consolidate_flat_ai_zones(nat_rgb, nat_mask, nat_prot)

        if (nat_gw, nat_gh) != (gw, gh):
            cell_rgb, mask, edge_protect = _resample_purified_sprite_to_target(nat_rgb, nat_mask, nat_prot, gw, gh)
        else:
            cell_rgb, mask, edge_protect = nat_rgb, nat_mask, nat_prot
    else:
        cell_rgb, mask, edge_protect = _sample_aligned_cells(
            rgb, alpha, gw, gh, phase_x=0.0, phase_y=0.0, keep_glints=True, use_auto=False, grad_dx=grad_dx, grad_dy=grad_dy
        )
        if remove_bg and mask.any():
            mask = strip_ai_backdrop_and_halo(cell_rgb, mask)
        cell_rgb = consolidate_flat_ai_zones(cell_rgb, mask, edge_protect)

    full_pal, _, full_code_to_idx, _, _ = get_palette_maps()
    sub_pal_raw, sub_lab, sub_de = filter_palette_subset(suppress_green_cast=suppress_green_cast, brand=brand)
    sub_pal = [{**e, "rgb": np.array(e["rgb"], dtype=np.int16)} for e in sub_pal_raw]

    idx_sub = np.zeros((gh, gw), dtype=np.int32)
    if mask.any():
        from .pixel_cel import oklab_palette_penalties

        fg_rgb = cell_rgb[mask]
        fg_lab = skcolor.rgb2lab((fg_rgb.astype(np.float64) / 255.0).reshape(1, -1, 3)).reshape(-1, 3)
        de = delta_e2000_matrix(fg_lab, sub_lab)
        pen, (_, pal_ok_a, pal_ok_b, pal_ok_c) = oklab_palette_penalties(fg_rgb, sub_pal_raw, hi_l=0.84)

        idx_sub[mask] = np.argmin(de + pen, axis=1).astype(np.int32)

        protected: set[str] = {"H1", "H7"}
        counts = Counter(int(x) for x in idx_sub[mask])
        chrom_scored = [
            (p_idx, float(pal_ok_c[p_idx] * np.log2(cnt + 2.0)))
            for p_idx, cnt in counts.items()
            if pal_ok_c[p_idx] >= 0.04
        ]
        chrom_scored.sort(key=lambda x: -x[1])
        chosen_hues: list[float] = []
        for p_idx, _ in chrom_scored:
            if len(chosen_hues) >= 6:
                break
            hue = float(np.arctan2(pal_ok_b[p_idx], pal_ok_a[p_idx]))
            if all(min(abs(hue - h0), 2 * np.pi - abs(hue - h0)) >= 0.48 for h0 in chosen_hues):
                chosen_hues.append(hue)
                protected.add(sub_pal[p_idx]["code"])

        idx_sub = keep_exact_color_count_reduce(
            idx_sub, mask, sub_pal, sub_lab, target_colors=cap, protected_codes=protected, pal_de_mat=sub_de
        )
        if denoise_level >= 1:
            from .pixel_cel import _post_quantize_cleanup

            lum_cells = 0.299 * cell_rgb[:, :, 0] + 0.587 * cell_rgb[:, :, 1] + 0.114 * cell_rgb[:, :, 2]
            g_l, g_a, g_b = rgb_to_oklab_planes(cell_rgb)
            c_contrast = compute_local_oklab_contrast(g_l, g_a, g_b, win_size=3)
            prot_cells = mask & (edge_protect | (lum_cells <= 52.0) | (c_contrast >= 0.14))
            if denoise_level == 1:
                idx_sub = _post_quantize_cleanup(
                    idx_sub, mask, prot_cells, protected, sub_pal, sub_de, icm_passes=0, max_island=1, max_de=5.5
                )
            else:
                idx_sub = _post_quantize_cleanup(
                    idx_sub, mask, prot_cells, protected, sub_pal, sub_de, icm_passes=1, max_island=2, max_de=8.0
                )

    sub_to_full = np.array([full_code_to_idx[e["code"]] for e in sub_pal], dtype=np.int32)
    full_idx_grid = sub_to_full[idx_sub]

    if add_outline and bool((~mask).any()):
        from .pipeline import _apply_one_bead_outline

        out_code_norm = normalize_mard_code(outline_code) or "H5"
        outline_full_idx = full_code_to_idx.get(out_code_norm, full_code_to_idx["H5"])
        full_idx_grid, mask = _apply_one_bead_outline(full_idx_grid, mask, outline_full_idx)

    grid: list[list[str | None]] = []
    used_codes: set[str] = set()
    bead_count = 0
    for r in range(gh):
        row_list: list[str | None] = []
        for c in range(gw):
            if mask[r, c]:
                code = full_pal[int(full_idx_grid[r, c])]["code"]
                row_list.append(code)
                used_codes.add(code)
                bead_count += 1
            else:
                row_list.append(None)
        grid.append(row_list)

    return {
        "width": gw,
        "height": gh,
        "grid": grid,
        "mode": "pixel_art_align",
        "bead_count": bead_count,
        "color_count": len(used_codes),
        "detection": det,
    }
