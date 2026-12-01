# -*- coding: utf-8 -*-
"""
Pixel-Art Floating-Point Pitch Auto-Aligner (`pixel_align`):
Automatically recovers the native grid dimensions (W x H), floating-point block pitch,
and phase-aligned crisp MARD 221 bead grid from ungridded pixel-art or AI-generated
bead-style images without resampling blur.
"""

from __future__ import annotations

from collections import Counter, deque
from typing import Any

import numpy as np
from PIL import Image
from skimage import color as skcolor

from .palette import (
    delta_e2000_matrix,
    filter_palette_subset,
    get_palette_maps,
    normalize_mard_code,
)
from .pixel_cel import rgb_to_oklab_planes
from .quantize_helpers import keep_exact_color_count_reduce


def _top_fft_pitches(profile: np.ndarray, min_p: float = 5.0, max_p: float = 64.0, top_k: int = 5) -> list[float]:
    """Extract top fundamental pixel-block pitch candidates via high-resolution 1D FFT."""
    n = len(profile)
    if n < 24:
        return []
    sig = profile.astype(np.float64) - float(profile.mean())
    n_fft = 8192
    mag = np.abs(np.fft.rfft(sig, n=n_fft))
    freqs = np.fft.rfftfreq(n_fft, d=1.0)
    mask = (freqs >= 1.0 / max_p) & (freqs <= 1.0 / min_p)
    if not np.any(mask):
        return []
    idxs = np.where(mask)[0]
    mags = mag[idxs]
    order = np.argsort(-mags)
    pitches: list[float] = []
    for oi in order:
        p = float(1.0 / freqs[idxs[oi]])
        if all(abs(p - prev) > 0.6 for prev in pitches):
            pitches.append(p)
            if len(pitches) >= top_k:
                break
    return pitches


def _score_axis_grid(grad_1d: np.ndarray, dim_len: int, count: int) -> tuple[float, float, float]:
    """
    Score how cleanly `count` evenly spaced cells align with pixel-block edges along 1 axis,
    sweeping sub-pitch phase so cropped AI images (phase != 0) align without over-merging.
    """
    if count < 8 or count > dim_len // 3:
        return 0.0, 0.0, 1e9
    pitch = dim_len / float(count)
    n_ph = max(4, min(16, int(round(pitch))))
    best_ratio = 0.0
    best_b = 0.0
    best_m = 1e9
    n_g = len(grad_1d)
    ks = np.arange(1, count)
    ms = np.arange(count)

    for phi in range(n_ph):
        ph = phi * (pitch / n_ph)
        b_idx = np.clip(np.round(ph + ks * pitch).astype(int) - 1, 0, n_g - 1)
        b_vals = np.maximum.reduce([
            grad_1d[np.clip(b_idx - 1, 0, n_g - 1)],
            grad_1d[b_idx],
            grad_1d[np.clip(b_idx + 1, 0, n_g - 1)],
        ])
        m_idx = np.clip(np.round(ph + (ms + 0.5) * pitch).astype(int), 0, n_g - 1)
        m_vals = grad_1d[m_idx]
        b_med = float(np.percentile(b_vals, 55))
        b_mean = float(b_vals.mean())
        m_mean = float(m_vals.mean())
        ratio = (b_mean + 0.5 * b_med) / max(0.35, m_mean)
        if ratio > best_ratio:
            best_ratio = ratio
            best_b = b_mean
            best_m = m_mean
    return best_ratio, best_b, best_m


def _best_axis_phase(grad_1d: np.ndarray, dim_len: int, count: int) -> float:
    """Recover optimal sub-pixel grid origin phase in [0, pitch)."""
    pitch = dim_len / float(count)
    n_ph = max(6, min(24, int(round(pitch * 1.5))))
    n_g = len(grad_1d)
    ks = np.arange(1, count)
    ms = np.arange(count)
    best_ph = 0.0
    best_r = -1.0
    for phi in range(n_ph):
        ph = phi * (pitch / n_ph)
        b_idx = np.clip(np.round(ph + ks * pitch).astype(int) - 1, 0, n_g - 1)
        b_vals = np.maximum.reduce([
            grad_1d[np.clip(b_idx - 1, 0, n_g - 1)],
            grad_1d[b_idx],
            grad_1d[np.clip(b_idx + 1, 0, n_g - 1)],
        ])
        m_idx = np.clip(np.round(ph + (ms + 0.5) * pitch).astype(int), 0, n_g - 1)
        r = (float(b_vals.mean()) + 0.5 * float(np.percentile(b_vals, 55))) / max(0.35, float(grad_1d[m_idx].mean()))
        if r > best_r:
            best_r = r
            best_ph = ph
    return best_ph


def detect_pixel_art_grid(rgb: np.ndarray) -> dict[str, Any]:
    """
    Detect whether an image is ungridded square-block pixel art and find its exact (gw, gh).
    Handles fractional floating-point pitches (e.g., 10.24px -> 100x100, 15.004px -> 80x60)
    and rejects sub-harmonic over-splitting (e.g., 160x160 when true blocks are 32x32).
    """
    h, w, _ = rgb.shape
    f = rgb.astype(np.float32)
    dx = np.abs(np.diff(f, axis=1)).sum(axis=2).mean(axis=0)
    dy = np.abs(np.diff(f, axis=0)).sum(axis=2).mean(axis=1)

    cands_x = _top_fft_pitches(dx, min_p=max(4.0, w / 160.0), max_p=min(64.0, w / 12.0))
    cands_y = _top_fft_pitches(dy, min_p=max(4.0, h / 160.0), max_p=min(64.0, h / 12.0))

    # Expand with harmonic multiples/divisors to reject over-split sub-harmonics (e.g. 6.4 -> 32.0)
    def expand_counts(p_list: list[float], dim: int) -> list[int]:
        counts: set[int] = set()
        for p in p_list:
            for mult in (1.0, 2.0, 3.0, 4.0, 5.0, 0.5):
                p_eff = p * mult
                if 4.0 <= p_eff <= dim / 12.0:
                    c_est = int(round(dim / p_eff))
                    for dc in (-1, 0, 1):
                        if 12 <= c_est + dc <= min(160, dim // 3):
                            counts.add(c_est + dc)
        if not counts:
            counts.update(c for c in (32, 48, 52, 64, 80, 96, 100) if c <= dim // 3)
        return sorted(counts)

    xs_counts = expand_counts(cands_x, w)
    ys_counts = expand_counts(cands_y, h)

    # Evaluate square-block aspect consistency across (gw, gh)
    scored_x = [(gw, *_score_axis_grid(dx, w, gw)) for gw in xs_counts]
    scored_y = [(gh, *_score_axis_grid(dy, h, gh)) for gh in ys_counts]
    scored_x.sort(key=lambda t: -t[1])
    scored_y.sort(key=lambda t: -t[1])

    best_pair: tuple[int, int, float, float] | None = None
    # Collect valid (gw, gh) pairs and measure interior plateau flatness to reject over-merged multiples
    cand_pairs: list[tuple[int, int, float, float]] = []
    for gw, rx, bx, mx in scored_x[:12]:
        px = w / float(gw)
        for gh, ry, by, my in scored_y[:12]:
            py = h / float(gh)
            aspect_err = abs(px - py) / max(px, py)
            if aspect_err > 0.14:
                continue
            intra_stds_c: list[float] = []
            step_r = max(1, gh // 14)
            step_c = max(1, gw // 14)
            for r in range(0, gh, step_r):
                y0 = int(round(r * py + py * 0.25))
                y1 = max(y0 + 1, int(round((r + 1) * py - py * 0.25)))
                for c in range(0, gw, step_c):
                    x0 = int(round(c * px + px * 0.25))
                    x1 = max(x0 + 1, int(round((c + 1) * px - px * 0.25)))
                    patch = rgb[y0:y1, x0:x1]
                    if patch.size >= 12:
                        intra_stds_c.append(float(patch.std(axis=(0, 1)).mean()))
            intra_std_c = float(np.median(intra_stds_c)) if intra_stds_c else 99.0
            raw_edge = (rx + ry) * (1.0 - 1.5 * aspect_err)
            # Penalize coarse harmonic multiples whose cells span multiple blocks (high intra_std_c)
            # and gently reward higher resolution among equally flat plateaus.
            res_bonus = 1.0 + 0.18 * np.log2(max(16, gw * gh) / 1024.0)
            joint_score = (raw_edge / (1.0 + 0.45 * max(0.0, intra_std_c - 1.2))) * res_bonus
            cand_pairs.append((gw, gh, raw_edge, intra_std_c, joint_score))

    if cand_pairs:
        cand_pairs.sort(key=lambda t: -t[4])
        gw, gh, edge_score, med_intra_std, _ = cand_pairs[0]
    else:
        gw = scored_x[0][0] if scored_x else min(80, max(16, w // 12))
        gh = max(12, int(round(gw * h / max(1, w))))
        edge_score = float(scored_x[0][1] if scored_x else 0.0)
        med_intra_std = 99.0

    pitch_x = w / float(gw)
    pitch_y = h / float(gh)
    phase_x = _best_axis_phase(dx, w, gw)
    phase_y = _best_axis_phase(dy, h, gh)
    is_pixel_art = bool(edge_score >= 4.2 and med_intra_std <= 9.5)

    return {
        "gw": int(gw),
        "gh": int(gh),
        "pitch_x": round(pitch_x, 3),
        "pitch_y": round(pitch_y, 3),
        "phase_x": round(phase_x, 2),
        "phase_y": round(phase_y, 2),
        "edge_score": round(edge_score, 3),
        "median_intra_std": round(med_intra_std, 3),
        "is_pixel_art": is_pixel_art,
    }


def _sample_aligned_cells(
    rgb: np.ndarray,
    alpha: np.ndarray,
    gw: int,
    gh: int,
    phase_x: float = 0.0,
    phase_y: float = 0.0,
    keep_glints: bool = True,
) -> tuple[np.ndarray, np.ndarray]:
    """Sample phase-aligned central interior of each pixel cell with glint/stroke protection."""
    h, w, _ = rgb.shape
    px = w / float(gw)
    py = h / float(gh)
    off_x = phase_x - px if phase_x > px * 0.5 else phase_x
    off_y = phase_y - py if phase_y > py * 0.5 else phase_y
    cell_rgb = np.zeros((gh, gw, 3), dtype=np.uint8)
    mask = np.zeros((gh, gw), dtype=bool)
    for r in range(gh):
        y0 = max(0, int(round(off_y + r * py)))
        y1 = min(h, max(y0 + 1, int(round(off_y + (r + 1) * py))))
        ym0 = y0 + max(0, (y1 - y0) // 5)
        ym1 = max(ym0 + 1, y1 - max(0, (y1 - y0) // 5))
        for c in range(gw):
            x0 = max(0, int(round(off_x + c * px)))
            x1 = min(w, max(x0 + 1, int(round(off_x + (c + 1) * px))))
            xm0 = x0 + max(0, (x1 - x0) // 5)
            xm1 = max(xm0 + 1, x1 - max(0, (x1 - x0) // 5))
            a_patch = alpha[ym0:ym1, xm0:xm1]
            fg = a_patch >= 128
            if float(fg.mean()) < 0.45:
                continue
            patch = rgb[ym0:ym1, xm0:xm1][fg].reshape(-1, 3)
            med = np.median(patch, axis=0).round().astype(np.uint8)
            if keep_glints and len(patch) >= 4:
                bright = patch.min(axis=1) >= 225
                dark = patch.max(axis=1) <= 45
                if float(bright.mean()) >= 0.22 and float(med.mean()) < 180.0:
                    med = np.median(patch[bright], axis=0).round().astype(np.uint8)
                elif float(dark.mean()) >= 0.30 and float(med.mean()) > 130.0:
                    med = np.median(patch[dark], axis=0).round().astype(np.uint8)
            cell_rgb[r, c] = med
            mask[r, c] = True
    return cell_rgb, mask


def align_pixel_art_to_grid(
    img: Image.Image,
    target_w: int | None = None,
    target_h: int | None = None,
    max_colors: int = 22,
    suppress_green_cast: bool = True,
    remove_bg: bool = False,
    add_outline: bool = False,
    outline_code: str = "H5",
    denoise_level: int = 1,
    brand: str | None = None,
) -> dict[str, Any]:
    """
    Auto-detect pixel-art pitch (unless target_w/target_h are explicitly overridden) and
    quantize directly onto MARD 221 with hue-anchor protection, backdrop stripping, and denoise dials.
    """
    rgba = np.array(img.convert("RGBA"))
    rgb = rgba[:, :, :3]
    alpha = rgba[:, :, 3]
    det = detect_pixel_art_grid(rgb)

    use_auto = not (target_w and target_w > 0 and target_h and target_h > 0)
    gw = int(target_w) if target_w and target_w > 0 else det["gw"]
    gh = int(target_h) if target_h and target_h > 0 else det["gh"]
    gw = max(12, min(160, gw))
    gh = max(12, min(160, gh))
    cap = max(4, min(48, int(max_colors)))

    ph_x = float(det.get("phase_x", 0.0)) if use_auto else 0.0
    ph_y = float(det.get("phase_y", 0.0)) if use_auto else 0.0
    cell_rgb, mask = _sample_aligned_cells(rgb, alpha, gw, gh, phase_x=ph_x, phase_y=ph_y, keep_glints=True)
    if remove_bg and mask.any():
        visited = np.zeros((gh, gw), dtype=bool)
        q: deque[tuple[int, int]] = deque()
        corners = [cell_rgb[0, 0], cell_rgb[0, gw - 1], cell_rgb[gh - 1, 0], cell_rgb[gh - 1, gw - 1]]
        bg_ref = np.median(np.array(corners, dtype=np.float32), axis=0)
        for rr in range(gh):
            for cc in (0, gw - 1):
                if mask[rr, cc]:
                    q.append((rr, cc))
                    visited[rr, cc] = True
        for cc in range(gw):
            for rr in (0, gh - 1):
                if mask[rr, cc] and not visited[rr, cc]:
                    q.append((rr, cc))
                    visited[rr, cc] = True
        while q:
            rr, cc = q.popleft()
            diff = np.linalg.norm(cell_rgb[rr, cc].astype(np.float32) - bg_ref)
            if diff <= 34.0:
                mask[rr, cc] = False
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = rr + dr, cc + dc
                    if 0 <= nr < gh and 0 <= nc < gw and mask[nr, nc] and not visited[nr, nc]:
                        visited[nr, nc] = True
                        q.append((nr, nc))

    full_pal, _, full_code_to_idx, _, _ = get_palette_maps()
    sub_pal_raw, sub_lab, sub_de = filter_palette_subset(suppress_green_cast=suppress_green_cast, brand=brand)
    sub_pal = [{**e, "rgb": np.array(e["rgb"], dtype=np.int16)} for e in sub_pal_raw]

    idx_sub = np.zeros((gh, gw), dtype=np.int32)
    if mask.any():
        fg_rgb = cell_rgb[mask]
        fg_lab = skcolor.rgb2lab((fg_rgb.astype(np.float64) / 255.0).reshape(1, -1, 3)).reshape(-1, 3)
        de = delta_e2000_matrix(fg_lab, sub_lab)

        pal_ok_l, pal_ok_a, pal_ok_b = rgb_to_oklab_planes(
            np.array([e["rgb"] for e in sub_pal_raw], dtype=np.uint8).reshape(1, -1, 3)
        )
        pal_ok_l, pal_ok_a, pal_ok_b = pal_ok_l.reshape(-1), pal_ok_a.reshape(-1), pal_ok_b.reshape(-1)
        pal_ok_c = np.hypot(pal_ok_a, pal_ok_b)

        fg_ok_l, fg_ok_a, fg_ok_b = rgb_to_oklab_planes(fg_rgb.reshape(1, -1, 3))
        fg_ok_l, fg_ok_a, fg_ok_b = fg_ok_l.reshape(-1), fg_ok_a.reshape(-1), fg_ok_b.reshape(-1)
        fg_ok_c = np.hypot(fg_ok_a, fg_ok_b)

        pen = np.zeros_like(de)
        hi_mask = (fg_ok_l >= 0.80) & (fg_ok_c <= 0.055)
        if hi_mask.any():
            warm_ex = np.maximum(0.0, pal_ok_b[None, :] - fg_ok_b[hi_mask, None])
            pen[hi_mask] += warm_ex * 36.0 + pal_ok_c[None, :] * 16.0
        non_green = fg_ok_a >= -0.014
        olive_pal = (pal_ok_a < -0.004) & (pal_ok_b > 0.015) & (pal_ok_l < 0.78)
        if non_green.any() and olive_pal.any():
            pen[np.ix_(non_green, olive_pal)] += 8.5

        idx_sub[mask] = np.argmin(de + pen, axis=1).astype(np.int32)

        # Protect pure black/white and top hue-separated minority accents (green leaf, pink ear, yellow handle)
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
            if len(chosen_hues) >= 3:
                break
            hue = float(np.arctan2(pal_ok_b[p_idx], pal_ok_a[p_idx]))
            if all(min(abs(hue - h0), 2 * np.pi - abs(hue - h0)) >= 0.65 for h0 in chosen_hues):
                chosen_hues.append(hue)
                protected.add(sub_pal[p_idx]["code"])

        idx_sub = keep_exact_color_count_reduce(
            idx_sub, mask, sub_pal, sub_lab, target_colors=cap, protected_codes=protected, pal_de_mat=sub_de
        )
        if denoise_level >= 1:
            from .pixel_cel import _post_quantize_cleanup

            lum_cells = (0.299 * cell_rgb[:, :, 0] + 0.587 * cell_rgb[:, :, 1] + 0.114 * cell_rgb[:, :, 2])
            prot_cells = mask & (lum_cells <= 42.0)
            if denoise_level == 1:
                idx_sub = _post_quantize_cleanup(
                    idx_sub, mask, prot_cells, protected, sub_pal, sub_de, icm_passes=0, max_island=2, max_de=11.5
                )
            else:
                idx_sub = _post_quantize_cleanup(
                    idx_sub, mask, prot_cells, protected, sub_pal, sub_de, icm_passes=1, max_island=4, max_de=13.5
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
