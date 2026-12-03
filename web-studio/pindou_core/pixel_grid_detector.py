# -*- coding: utf-8 -*-
"""
Spectral + DP local-drift pixel-art grid detector:
Uses 1D FFT harmonics paired with integral-image O(1) variance verification
and vectorized bounded DP cut placement to recover exact native (gw, gh) grids.
"""

from __future__ import annotations

from typing import Any
import numpy as np


def top_fft_pitches(
    profile: np.ndarray,
    min_p: float = 5.0,
    max_p: float = 64.0,
    top_k: int = 5,
) -> list[float]:
    """Extract strongest periodic block pitch candidates (in pixels) via 1D FFT spectrum."""
    n = len(profile)
    if n < 16:
        return []
    sig = profile.astype(np.float64) - float(profile.mean())
    win = np.hanning(n)
    spec = np.abs(np.fft.rfft(sig * win))
    freqs = np.fft.rfftfreq(n, d=1.0)
    valid = (freqs > 0) & (1.0 / np.maximum(freqs, 1e-9) >= min_p) & (1.0 / np.maximum(freqs, 1e-9) <= max_p)
    idxs = np.where(valid)[0]
    if len(idxs) == 0:
        return []
    idxs = idxs[np.argsort(-spec[idxs])]
    out: list[float] = []
    for idx in idxs:
        p = float(1.0 / freqs[idx])
        if all(abs(p - prev) >= 0.45 for prev in out):
            out.append(p)
            if len(out) >= top_k:
                break
    return out


def _metric_from_boundary_and_interior(
    grad_1d: np.ndarray,
    b_vals: np.ndarray,
    e_mask: np.ndarray,
    m_vals: np.ndarray,
    total_grad: float,
    peak_thr: float,
) -> tuple[float, float]:
    """Shared scoring core for both rigid-phase sweep and DP cut alignment."""
    n_g = len(grad_1d)
    cap_frac = float(grad_1d[e_mask].sum()) / total_grad
    cov_frac = float(e_mask.sum()) / float(max(1, n_g))
    norm_cap = max(0.0, (cap_frac - cov_frac) / max(0.15, 1.0 - cov_frac))

    b_mean = float(b_vals.mean())
    b_med = float(np.median(b_vals))
    b_p85 = float(np.percentile(b_vals, 85))
    m_mean = float(m_vals.mean())
    raw_ratio = (0.75 * b_mean + 0.45 * b_p85 + 0.50 * b_med) / max(0.35, m_mean)
    active_frac = float((b_vals >= peak_thr).mean())
    score = (norm_cap ** 3) * (0.28 + 0.72 * (active_frac ** 1.4)) * min(8.0, float(np.log1p(raw_ratio)))
    return score, raw_ratio


def score_axis_grid(grad_1d: np.ndarray, dim_len: int, count: int) -> tuple[float, float, float, float]:
    """
    Score how cleanly `count` evenly spaced cells capture 100% of step edges on cell borders
    while keeping cell interiors quiet (rejects coarse N/4 harmonics and over-split 2N cuts).
    Returns `(ranking_score, boundary_to_interior_ratio, b_mean, m_mean)`.
    """
    if count < 8 or count > dim_len // 3:
        return 0.0, 0.0, 0.0, 1e9
    pitch = dim_len / float(count)
    n_ph = max(6, min(20, int(round(pitch * 1.5))))
    best_score = 0.0
    best_ratio = 0.0
    best_b = 0.0
    best_m = 1e9
    n_g = len(grad_1d)
    ks = np.arange(1, count)
    ms = np.arange(count, dtype=np.float64)
    inner_offsets = (0.30, 0.50, 0.70) if pitch >= 5.5 else (0.50,)
    if pitch >= 13.5:
        tol: tuple[int, ...] = (-2, -1, 0, 1, 2)
    elif pitch >= 6.5:
        tol = (-1, 0, 1)
    else:
        tol = (0,)
    total_grad = max(1e-6, float(grad_1d.sum()))
    peak_thr = max(1.2, float(np.percentile(grad_1d, 92)) * 0.22)

    for phi in range(n_ph):
        ph = phi * (pitch / n_ph)
        b_idx = np.clip(np.round(ph + ks * pitch).astype(int) - 1, 0, n_g - 1)
        b_vals = np.maximum.reduce([grad_1d[np.clip(b_idx + d, 0, n_g - 1)] for d in tol])
        e_mask = np.zeros(n_g, dtype=bool)
        for d in tol:
            e_mask[np.clip(b_idx + d, 0, n_g - 1)] = True
        inner_list = [
            grad_1d[np.clip(np.round(ph + (ms + off) * pitch).astype(int), 0, n_g - 1)]
            for off in inner_offsets
        ]
        m_cell_max = np.maximum.reduce(inner_list)
        score, raw_ratio = _metric_from_boundary_and_interior(grad_1d, b_vals, e_mask, m_cell_max, total_grad, peak_thr)
        if score > best_score:
            best_score = score
            best_ratio = raw_ratio
            best_b = float(b_vals.mean())
            best_m = float(m_cell_max.mean())
    return best_score, best_ratio, best_b, best_m


def best_axis_phase(grad_1d: np.ndarray, dim_len: int, count: int) -> float:
    """Recover optimal sub-pixel grid origin phase in [0, pitch)."""
    pitch = dim_len / float(count)
    n_ph = max(6, min(24, int(round(pitch * 1.5))))
    n_g = len(grad_1d)
    ks = np.arange(1, count)
    ms = np.arange(count, dtype=np.float64)
    inner_offsets = (0.32, 0.50, 0.68) if pitch >= 5.5 else (0.50,)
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
        m_max = np.maximum.reduce([
            grad_1d[np.clip(np.round(ph + (ms + off) * pitch).astype(int), 0, n_g - 1)]
            for off in inner_offsets
        ])
        r = float(b_vals.sum()) / max(1e-6, float(b_vals.sum()) + float(m_max.sum()))
        if r > best_r:
            best_r = r
            best_ph = ph
    return best_ph


def _score_dp_cuts_axis(
    grad_1d: np.ndarray,
    cuts: np.ndarray,
    dim_len: int,
    total_grad: float,
    peak_thr: float,
) -> float:
    """Score DP-aligned cut boundaries against actual edge transitions vs cell centers."""
    count = len(cuts) - 1
    if count < 8:
        return 0.0
    n_g = len(grad_1d)
    pitch = dim_len / float(count)
    tol: tuple[int, ...] = (-1, 0, 1) if pitch >= 6.5 else (0,)
    b_idx = np.clip(cuts[1:-1] - 1, 0, n_g - 1)
    b_vals = np.maximum.reduce([grad_1d[np.clip(b_idx + d, 0, n_g - 1)] for d in tol])
    e_mask = np.zeros(n_g, dtype=bool)
    for d in tol:
        e_mask[np.clip(b_idx + d, 0, n_g - 1)] = True
    mid_idx = np.clip(((cuts[:-1] + cuts[1:]) // 2), 0, n_g - 1)
    score, _ = _metric_from_boundary_and_interior(grad_1d, b_vals, e_mask, grad_1d[mid_idx], total_grad, peak_thr)
    return score


def compute_local_cut_bounds(
    grad_1d: np.ndarray,
    dim_len: int,
    count: int,
    phase: float,
) -> np.ndarray:
    """
    Compute monotonically increasing [0..dim_len] grid cut boundaries via bounded array-backed DP
    tracking progressive AI cell drift (+/-45% cumulative drift) while keeping cell span in [0.72*p .. 1.28*p].
    """
    pitch = dim_len / float(count)
    off = phase - pitch if phase > pitch * 0.5 else phase
    cuts = np.empty(count + 1, dtype=np.int32)
    cuts[0] = 0
    cuts[count] = dim_len

    n_g = len(grad_1d)
    if count <= 1 or pitch < 4.0 or n_g < count * 2:
        for c in range(1, count):
            nom = int(round(off + c * pitch))
            cuts[c] = max(cuts[c - 1] + 1, min(dim_len - (count - c), nom))
        return cuts

    grad_ref = max(2.0, float(np.percentile(grad_1d, 90)))
    min_step = max(2, int(np.floor(pitch * 0.72)))
    max_step = max(min_step + 1, int(np.ceil(pitch * 1.28)))
    win = max(4, int(round(pitch * 0.45)) + 3)

    nom1 = int(round(off + pitch))
    lo1 = max(1, nom1 - win)
    hi1 = min(dim_len - (count - 1), nom1 + win)
    if lo1 > hi1:
        lo1 = hi1 = max(1, min(dim_len - (count - 1), nom1))

    neg_inf = -1e15
    dp_prev = np.full(dim_len + 1, neg_inf, dtype=np.float64)
    xs1 = np.arange(lo1, hi1 + 1)
    k1 = np.clip(xs1 - 1, 0, n_g - 1)
    dp_prev[xs1] = grad_1d[k1] - 0.08 * grad_ref * (((xs1 - nom1) / float(max(2, win))) ** 2)
    prev_lo, prev_hi = lo1, hi1

    back = np.full((count, dim_len + 1), -1, dtype=np.int32)
    win_sq = float(max(2, win)) ** 2

    for c in range(2, count):
        nom = int(round(off + c * pitch))
        lo = max(c, max(prev_lo + min_step, nom - win))
        hi = min(dim_len - (count - c), min(prev_hi + max_step, nom + win))
        dp_cur = np.full(dim_len + 1, neg_inf, dtype=np.float64)
        if lo <= hi:
            xs = np.arange(lo, hi + 1)
            steps = np.arange(min_step, max_step + 1)
            prev_mat = xs[:, None] - steps[None, :]
            valid = (prev_mat >= prev_lo) & (prev_mat <= prev_hi)
            safe_prev = np.where(valid, prev_mat, prev_lo)
            step_pen = 0.04 * grad_ref * (((steps[None, :] - pitch) / pitch) ** 2)
            cand_vals = np.where(valid, dp_prev[safe_prev] - step_pen, neg_inf)
            best_step_idx = np.argmax(cand_vals, axis=1)
            row_idx = np.arange(len(xs))
            best_prev_val = cand_vals[row_idx, best_step_idx]
            ks = np.clip(xs - 1, 0, n_g - 1)
            anc_pen = 0.05 * grad_ref * (((xs - nom) / win_sq) * win_sq / win_sq)
            # Keep exact quadratic form ((x - nom) / max(2, win))**2
            anc_pen = 0.05 * grad_ref * (((xs - nom) / float(max(2, win))) ** 2)
            valid_row = best_prev_val > neg_inf * 0.5
            dp_cur[xs[valid_row]] = best_prev_val[valid_row] + grad_1d[ks[valid_row]] - anc_pen[valid_row]
            back[c, xs[valid_row]] = prev_mat[row_idx[valid_row], best_step_idx[valid_row]]
            prev_lo, prev_hi = int(lo), int(hi)
        else:
            fb = max(c, min(dim_len - (count - c), nom))
            dp_cur[fb] = 0.0
            back[c, fb] = prev_lo
            prev_lo = prev_hi = fb
        dp_prev = dp_cur

    end_xs = np.arange(prev_lo, prev_hi + 1)
    if len(end_xs) > 0:
        last_spans = dim_len - end_xs
        end_scores = dp_prev[end_xs] - 0.04 * grad_ref * (((last_spans - pitch) / pitch) ** 2)
        best_last = int(end_xs[int(np.argmax(end_scores))])
    else:
        best_last = dim_len - max(1, int(round(pitch)))

    cur = best_last
    for c in range(count - 1, 1, -1):
        cuts[c] = cur
        nxt = int(back[c, cur])
        cur = nxt if nxt > 0 else max(1, int(round(cur - pitch)))
    cuts[1] = cur
    return cuts


def _detect_drawn_grid_lines_axis(lum_prof: np.ndarray, dim_len: int) -> np.ndarray | None:
    """Detect explicit dark grid lines drawn on bead charts (pure NumPy) -> exact [0..dim_len] cut bounds."""
    if dim_len < 120:
        return None
    k = 11
    pad = k // 2
    padded = np.pad(lum_prof.astype(np.float64), pad, mode="edge")
    cs = np.concatenate(([0.0], np.cumsum(padded)))
    smooth = (cs[k:] - cs[:-k]) / float(k)
    dip = smooth - lum_prof

    pos = dip[dip > 0]
    if len(pos) < 12:
        return None
    thr = max(3.2, float(np.percentile(dip, 90)) * 0.45)

    peaks: list[int] = []
    min_dist = 9
    for idx in range(1, dim_len - 1):
        v = float(dip[idx])
        if v >= thr and v >= float(dip[idx - 1]) and v >= float(dip[idx + 1]):
            if not peaks or idx - peaks[-1] >= min_dist:
                peaks.append(idx)
            elif v > float(dip[peaks[-1]]):
                peaks[-1] = idx

    if len(peaks) < 12:
        return None
    diffs = np.diff(peaks)
    med_p = float(np.median(diffs))
    if med_p < 9.0 or med_p > 64.0:
        return None
    in_band = (diffs >= med_p * 0.72) & (diffs <= med_p * 1.32)
    if float(in_band.mean()) < 0.78:
        return None
    span = peaks[-1] - peaks[0]
    if span < dim_len * 0.72:
        return None

    cuts: list[int] = [0]
    if peaks[0] >= max(5, int(round(med_p * 0.28))):
        cuts.extend(peaks)
    else:
        cuts.extend(peaks[1:])
    if dim_len - cuts[-1] >= max(5, int(round(med_p * 0.28))):
        cuts.append(dim_len)
    else:
        cuts[-1] = dim_len
    if len(cuts) < 13 or len(cuts) > 241:
        return None
    return np.array(cuts, dtype=np.int32)


def detect_pixel_art_grid(rgb: np.ndarray) -> dict[str, Any]:
    """
    Detect whether an image is ungridded square-block pixel art and recover its exact (gw, gh).
    Uses O(1) 2D integral-image patch variance tables to keep candidate sweep sub-100ms.
    """
    h, w, _ = rgb.shape
    f = rgb.astype(np.float32)
    dx = np.abs(np.diff(f, axis=1)).sum(axis=2).mean(axis=0)
    dy = np.abs(np.diff(f, axis=0)).sum(axis=2).mean(axis=1)

    lum = 0.299 * f[:, :, 0] + 0.587 * f[:, :, 1] + 0.114 * f[:, :, 2]
    drawn_xc = _detect_drawn_grid_lines_axis(lum.mean(axis=0), w)
    drawn_yc = _detect_drawn_grid_lines_axis(lum.mean(axis=1), h)
    if drawn_xc is not None and drawn_yc is not None:
        dgw, dgh = len(drawn_xc) - 1, len(drawn_yc) - 1
        dpx, dpy = w / float(dgw), h / float(dgh)
        if abs(dpx - dpy) / max(dpx, dpy) <= 0.14:
            # Verify flat bead interiors inside detected grid cells
            x0s = np.clip(drawn_xc[:-1] + np.maximum(1, (drawn_xc[1:] - drawn_xc[:-1]) // 4), 0, w - 1)
            x1s = np.clip(drawn_xc[1:] - np.maximum(1, (drawn_xc[1:] - drawn_xc[:-1]) // 4), x0s + 1, w)
            y0s = np.clip(drawn_yc[:-1] + np.maximum(1, (drawn_yc[1:] - drawn_yc[:-1]) // 4), 0, h - 1)
            y1s = np.clip(drawn_yc[1:] - np.maximum(1, (drawn_yc[1:] - drawn_yc[:-1]) // 4), y0s + 1, h)
            stds = [
                float(f[int(y0s[r]):int(y1s[r]), int(x0s[c]):int(x1s[c])].std(axis=(0, 1)).mean())
                for r in range(0, dgh, max(1, dgh // 16))
                for c in range(0, dgw, max(1, dgw // 16))
            ]
            med_std = float(np.median(stds)) if stds else 99.0
            if med_std <= 11.0:
                return {
                    "gw": int(dgw),
                    "gh": int(dgh),
                    "pitch_x": round(dpx, 3),
                    "pitch_y": round(dpy, 3),
                    "phase_x": float(drawn_xc[1] if len(drawn_xc) > 2 else 0.0),
                    "phase_y": float(drawn_yc[1] if len(drawn_yc) > 2 else 0.0),
                    "edge_score": 16.0,
                    "median_intra_std": round(med_std, 3),
                    "is_pixel_art": True,
                    "x_cuts": drawn_xc.tolist(),
                    "y_cuts": drawn_yc.tolist(),
                }

    cands_x = top_fft_pitches(dx, min_p=max(4.0, w / 240.0), max_p=min(64.0, w / 12.0))
    cands_y = top_fft_pitches(dy, min_p=max(4.0, h / 240.0), max_p=min(64.0, h / 12.0))

    def expand_counts(p_list: list[float], dim: int) -> list[int]:
        counts: set[int] = set()
        for p in p_list:
            for mult in (1.0, 2.0, 3.0):
                c_est = int(round(dim / (p * mult)))
                if 12 <= c_est <= min(240, dim // 3):
                    for dc in (-2, -1, 0, 1, 2):
                        if 12 <= c_est + dc <= min(240, dim // 3):
                            counts.add(c_est + dc)
        if not counts:
            counts.update(c for c in (32, 48, 52, 64, 80, 96, 100) if c <= dim // 3)
        return sorted(counts)

    xs_counts = expand_counts(cands_x, w)
    ys_counts = expand_counts(cands_y, h)

    scored_x = [(gw, *score_axis_grid(dx, w, gw)) for gw in xs_counts]
    scored_y = [(gh, *score_axis_grid(dy, h, gh)) for gh in ys_counts]
    scored_x.sort(key=lambda t: -t[1])
    scored_y.sort(key=lambda t: -t[1])

    # Precompute 2D prefix sum & sum-of-squares once -> O(1) variance for any grid of patches
    rgb_d = rgb.astype(np.float64)
    p1 = np.zeros((h + 1, w + 1, 3), dtype=np.float64)
    p2 = np.zeros((h + 1, w + 1, 3), dtype=np.float64)
    p1[1:, 1:] = np.cumsum(np.cumsum(rgb_d, axis=0), axis=1)
    p2[1:, 1:] = np.cumsum(np.cumsum(rgb_d * rgb_d, axis=0), axis=1)

    total_dx = max(1e-6, float(dx.sum()))
    total_dy = max(1e-6, float(dy.sum()))
    peak_thr_x = max(1.2, float(np.percentile(dx, 92)) * 0.22)
    peak_thr_y = max(1.2, float(np.percentile(dy, 92)) * 0.22)

    x_cuts_cache: dict[int, np.ndarray] = {}
    y_cuts_cache: dict[int, np.ndarray] = {}
    dp_sx_cache: dict[int, float] = {}
    dp_sy_cache: dict[int, float] = {}
    phase_x_map: dict[int, float] = {}
    phase_y_map: dict[int, float] = {}
    y_box_cache: dict[int, tuple[np.ndarray, np.ndarray]] = {}
    x_box_cache: dict[int, tuple[np.ndarray, np.ndarray]] = {}

    cand_pairs: list[tuple[int, int, float, float, float]] = []
    for gw, sx, rx, _, _ in scored_x[:12]:
        px = w / float(gw)
        for gh, sy, ry, _, _ in scored_y[:12]:
            py = h / float(gh)
            aspect_err = abs(px - py) / max(px, py)
            if aspect_err > 0.13:
                continue
            if gw not in x_cuts_cache:
                ph_x_c = best_axis_phase(dx, w, gw)
                phase_x_map[gw] = ph_x_c
                xc_cur = compute_local_cut_bounds(dx, w, gw, ph_x_c)
                x_cuts_cache[gw] = xc_cur
                dp_sx_cache[gw] = _score_dp_cuts_axis(dx, xc_cur, w, total_dx, peak_thr_x)
                step_c = max(1, gw // 32)
                margin_x = 0.22 if px >= 10.0 else 0.14
                cols_s = np.arange(0, gw, step_c)
                cx0 = xc_cur[cols_s]
                cx1 = xc_cur[cols_s + 1]
                spans_x = np.maximum(1, cx1 - cx0)
                bx0 = np.clip(cx0 + np.round(spans_x * margin_x).astype(np.int32), 0, w - 1)
                bx1 = np.clip(np.maximum(bx0 + 1, cx1 - np.round(spans_x * margin_x).astype(np.int32)), bx0 + 1, w)
                x_box_cache[gw] = (bx0, bx1)

            if gh not in y_cuts_cache:
                ph_y_c = best_axis_phase(dy, h, gh)
                phase_y_map[gh] = ph_y_c
                yc_cur = compute_local_cut_bounds(dy, h, gh, ph_y_c)
                y_cuts_cache[gh] = yc_cur
                dp_sy_cache[gh] = _score_dp_cuts_axis(dy, yc_cur, h, total_dy, peak_thr_y)
                step_r = max(1, gh // 32)
                margin_y = 0.22 if py >= 10.0 else 0.14
                rows_s = np.arange(0, gh, step_r)
                ry0 = yc_cur[rows_s]
                ry1 = yc_cur[rows_s + 1]
                spans_y = np.maximum(1, ry1 - ry0)
                by0 = np.clip(ry0 + np.round(spans_y * margin_y).astype(np.int32), 0, h - 1)
                by1 = np.clip(np.maximum(by0 + 1, ry1 - np.round(spans_y * margin_y).astype(np.int32)), by0 + 1, h)
                y_box_cache[gh] = (by0, by1)

            bx0, bx1 = x_box_cache[gw]
            by0, by1 = y_box_cache[gh]
            areas = (by1 - by0)[:, None] * (bx1 - bx0)[None, :]
            valid = areas >= 2
            if valid.any():
                s1 = (
                    p1[by1[:, None], bx1[None, :]]
                    - p1[by0[:, None], bx1[None, :]]
                    - p1[by1[:, None], bx0[None, :]]
                    + p1[by0[:, None], bx0[None, :]]
                )
                s2 = (
                    p2[by1[:, None], bx1[None, :]]
                    - p2[by0[:, None], bx1[None, :]]
                    - p2[by1[:, None], bx0[None, :]]
                    + p2[by0[:, None], bx0[None, :]]
                )
                inv_a = 1.0 / np.maximum(1, areas)[:, :, None]
                mean_v = s1 * inv_a
                var_v = np.maximum(0.0, s2 * inv_a - mean_v * mean_v)
                arr_s = np.sqrt(var_v).mean(axis=2)[valid]
                med_intra_val = float(np.median(arr_s))
                intra_p92 = float(np.percentile(arr_s, 92))
                intra_p80 = float(np.percentile(arr_s, 80))
                intra_mix = 0.45 * intra_p92 + 0.30 * intra_p80 + 0.25 * float(arr_s.mean())
            else:
                med_intra_val = 99.0
                intra_mix = 99.0

            sx_eff = 0.40 * sx + 0.60 * dp_sx_cache[gw]
            sy_eff = 0.40 * sy + 0.60 * dp_sy_cache[gh]
            raw_edge = (rx + ry) * (1.0 - 1.5 * aspect_err)
            res_bonus = 1.0 + 0.08 * np.log2(max(16, gw * gh) / 1024.0)
            joint_score = ((sx_eff + sy_eff) * (1.0 - 2.8 * aspect_err) / (1.0 + 0.45 * max(0.0, intra_mix - 1.5))) * res_bonus
            cand_pairs.append((gw, gh, raw_edge, med_intra_val, joint_score))

    if cand_pairs:
        cand_pairs.sort(key=lambda t: -t[4])
        gw, gh, edge_score, med_intra_std, _ = cand_pairs[0]
    else:
        gw = scored_x[0][0] if scored_x else min(80, max(16, w // 12))
        gh = max(12, int(round(gw * h / max(1, w))))
        edge_score = float(scored_x[0][2] if scored_x else 0.0)
        med_intra_std = 99.0

    pitch_x = w / float(gw)
    pitch_y = h / float(gh)
    phase_x = phase_x_map.get(gw, best_axis_phase(dx, w, gw))
    phase_y = phase_y_map.get(gh, best_axis_phase(dy, h, gh))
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
