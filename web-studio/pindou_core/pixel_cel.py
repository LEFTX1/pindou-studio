# -*- coding: utf-8 -*-
"""
Pure-offline Pixel-Art Cel Abstraction Engine (`pixel_art_cel` v2):
Transforms real camera photos into crisp, flat-shaded, contour-separated bead patterns:
1. Studio WB, white-pet neutrality & clean vibrancy lift + low-res Lanczos unsharp;
2. Multi-pass OKLab edge-stopping bilateral smoothing + O(N) Felzenszwalb region merging;
3. Object-only semantic contour synthesis (outlines cat-vs-box/sheet, NEVER internal fur shadows);
4. Region-dominant cell sampling with eye-pupil/catchlight & white-text stroke protection;
5. Hue-anchored CIEDE2000 reduction + strong post-quantize checkerboard/island cleanup.
"""

from __future__ import annotations

from collections import Counter
from typing import Any

import numpy as np
from PIL import Image, ImageOps
from scipy.ndimage import gaussian_filter, uniform_filter
from skimage import color as skcolor

from .palette import delta_e2000_matrix

_SRGB_LUT = ((np.arange(256, dtype=np.float64) / 255.0) ** 2.2)


def rgb_to_oklab_planes(rgb_u8: np.ndarray) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    """Convert uint8 RGB image (H, W, 3) into float64 OKLab planes (L, a, b)."""
    lr = _SRGB_LUT[rgb_u8[:, :, 0]]
    lg = _SRGB_LUT[rgb_u8[:, :, 1]]
    lb = _SRGB_LUT[rgb_u8[:, :, 2]]
    l_c = np.cbrt(np.maximum(0.0, 0.4122214708 * lr + 0.5363325363 * lg + 0.0514459929 * lb))
    m_c = np.cbrt(np.maximum(0.0, 0.2119034982 * lr + 0.6806995451 * lg + 0.1073969566 * lb))
    s_c = np.cbrt(np.maximum(0.0, 0.0883024619 * lr + 0.2817188376 * lg + 0.6299787005 * lb))
    ok_l = 0.2104542553 * l_c + 0.7936177850 * m_c - 0.0040720468 * s_c
    ok_a = 1.9779984951 * l_c - 2.4285922050 * m_c + 0.4505937099 * s_c
    ok_b = 0.0259040371 * l_c + 0.7827717662 * m_c - 0.8086757660 * s_c
    return ok_l, ok_a, ok_b


def oklab_planes_to_rgb(ok_l: np.ndarray, ok_a: np.ndarray, ok_b: np.ndarray) -> np.ndarray:
    """Convert float64 OKLab planes back to uint8 RGB image (H, W, 3)."""
    l_c = ok_l + 0.3963377774 * ok_a + 0.2158037573 * ok_b
    m_c = ok_l - 0.1055613458 * ok_a - 0.0638541728 * ok_b
    s_c = ok_l - 0.0894841775 * ok_a - 1.2914855480 * ok_b
    l3, m3, s3 = l_c * l_c * l_c, m_c * m_c * m_c, s_c * s_c * s_c
    lr = np.clip(+4.0767416621 * l3 - 3.3077115913 * m3 + 0.2309699292 * s3, 0.0, 1.0)
    lg = np.clip(-1.2684380046 * l3 + 2.6097574011 * m3 - 0.3413193965 * s3, 0.0, 1.0)
    lb = np.clip(-0.0041960863 * l3 - 0.7034186147 * m3 + 1.7076147010 * s3, 0.0, 1.0)
    inv_g = 1.0 / 2.2
    out = np.empty(ok_l.shape + (3,), dtype=np.uint8)
    out[:, :, 0] = np.clip(np.round((lr ** inv_g) * 255.0), 0, 255).astype(np.uint8)
    out[:, :, 1] = np.clip(np.round((lg ** inv_g) * 255.0), 0, 255).astype(np.uint8)
    out[:, :, 2] = np.clip(np.round((lb ** inv_g) * 255.0), 0, 255).astype(np.uint8)
    return out


def _auto_studio_wb_and_cel_tone(
    rgb_u8: np.ndarray,
    alpha_mask: np.ndarray | None,
    suppress_green_cast: bool,
    was_upscaled: bool,
) -> tuple[np.ndarray, bool]:
    """Studio highlight white-balance, clean unsharp on low-res, white-pet polish, and cel vibrancy."""
    f = rgb_u8.astype(np.float32)
    valid = alpha_mask if alpha_mask is not None else np.ones(rgb_u8.shape[:2], dtype=bool)
    lum = 0.299 * f[:, :, 0] + 0.587 * f[:, :, 1] + 0.114 * f[:, :, 2]
    chroma = f.max(axis=2) - f.min(axis=2)

    valid_lums = lum[valid]
    if valid_lums.size >= 32:
        p82 = float(np.percentile(valid_lums, 82))
        hi = valid & (lum >= p82) & (chroma <= 22.0)
        if int(hi.sum()) >= 24:
            wr = float(np.median(f[:, :, 0][hi]))
            wg = float(np.median(f[:, :, 1][hi]))
            wb = float(np.median(f[:, :, 2][hi]))
            w_mean = (wr + wg + wb) / 3.0
            if w_mean > 120.0:
                gr = 1.0 + (np.clip(w_mean / max(wr, 1.0), 0.90, 1.12) - 1.0) * 0.45
                gg = 1.0 + (np.clip(w_mean / max(wg, 1.0), 0.90, 1.12) - 1.0) * 0.45
                gb = 1.0 + (np.clip(w_mean / max(wb, 1.0), 0.90, 1.12) - 1.0) * 0.45
                f[:, :, 0] = np.clip(f[:, :, 0] * gr, 0.0, 255.0)
                f[:, :, 1] = np.clip(f[:, :, 1] * gg, 0.0, 255.0)
                f[:, :, 2] = np.clip(f[:, :, 2] * gb, 0.0, 255.0)

    if was_upscaled:
        blur = gaussian_filter(f, sigma=(1.1, 1.1, 0.0))
        detail = f - blur
        mask_d = np.abs(detail).max(axis=2) >= 7.0
        f = np.where(mask_d[:, :, None], np.clip(f + 0.50 * detail, 0.0, 255.0), f)

    lum2 = 0.299 * f[:, :, 0] + 0.587 * f[:, :, 1] + 0.114 * f[:, :, 2]
    mx = f.max(axis=2)
    mn = f.min(axis=2)
    ch2 = mx - mn
    vf = max(1, int(valid.sum()))
    white_frac = float(((valid) & (lum2 >= 198.0) & (ch2 <= 40.0)).sum()) / vf
    orange_frac = float(((valid) & ((f[:, :, 0] - f[:, :, 2]) >= 36.0) & (lum2 >= 105.0) & (ch2 >= 38.0)).sum()) / vf
    black_frac = float(((valid) & (lum2 <= 58.0)).sum()) / vf
    is_white_pet = suppress_green_cast and (white_frac >= 0.055) and (orange_frac <= 0.18) and (black_frac <= 0.18)

    if is_white_pet:
        # Lift clean neutral white fur firmly toward crisp bright white & clean silver-cream shadows
        pure_hi = valid & (lum2 >= 172.0) & (ch2 <= 38.0)
        target_w = np.where(lum2 >= 198.0, np.minimum(255.0, lum2 + 24.0), np.minimum(252.0, lum2 + 16.0))
        blend_w = np.where(lum2 >= 196.0, 0.78, 0.58)
        for c_i in range(3):
            f[:, :, c_i] = np.where(pure_hi, f[:, :, c_i] * (1.0 - blend_w) + target_w * blend_w, f[:, :, c_i])
        soft_sh = valid & (~pure_hi) & (lum2 >= 105.0) & (lum2 < 200.0) & (ch2 / np.maximum(mx, 1.0) <= 0.34)
        lift_l = np.minimum(236.0, lum2 + np.clip(24.0 * ((lum2 - 105.0) / 95.0), 4.0, 24.0))
        for c_i in range(3):
            off = 1.0 if c_i == 2 else 0.0
            f[:, :, c_i] = np.where(soft_sh, f[:, :, c_i] * 0.25 + (lift_l + off) * 0.75, f[:, :, c_i])
    else:
        # On multi-color portraits/illustrations, anchor only truly neutral snow-white highlights
        # without bleaching warm cream/ivory fabrics.
        bright_muzzle = valid & (lum2 >= 216.0) & (ch2 <= 16.0)
        target_m = np.minimum(255.0, lum2 + 18.0)
        for c_i in range(3):
            f[:, :, c_i] = np.where(bright_muzzle, f[:, :, c_i] * 0.40 + target_m * 0.60, f[:, :, c_i])
        if suppress_green_cast:
            neutral_hi = valid & (lum2 >= 210.0) & (ch2 <= 16.0) & (f[:, :, 1] > np.maximum(f[:, :, 0], f[:, :, 2]))
            f[:, :, 1] = np.where(neutral_hi, np.minimum(f[:, :, 1], np.maximum(f[:, :, 0], f[:, :, 2])), f[:, :, 1])

    # Subtle vibrant pop for already-saturated anime pigments without mutating muted sage/cream/skin
    u8_mid = np.clip(np.round(f), 0, 255).astype(np.uint8)
    ok_l, ok_a, ok_b = rgb_to_oklab_planes(u8_mid)
    ok_c = np.hypot(ok_a, ok_b)
    boost = np.where(ok_c >= 0.060, 1.0 + np.clip((ok_c - 0.060) * 1.8, 0.0, 0.14), 1.0)
    ok_a = ok_a * boost
    ok_b = ok_b * boost
    # Gently lift dark mid-tone structures (e.g. cat irises inside black mask fur) before MARD quantization
    local_c = compute_local_oklab_contrast(ok_l, ok_a, ok_b, win_size=7)
    dark_iris_like = valid & (ok_l >= 0.22) & (ok_l <= 0.46) & (local_c >= 0.075)
    ok_l = np.where(dark_iris_like, np.minimum(0.54, ok_l + 0.08), ok_l)
    ok_l = np.where(ok_l < 0.20, ok_l * 0.88, ok_l)
    return oklab_planes_to_rgb(ok_l, ok_a, ok_b), is_white_pet


def _oklab_bilateral_passes(
    ok_l: np.ndarray,
    ok_a: np.ndarray,
    ok_b: np.ndarray,
    valid: np.ndarray,
    passes: int = 3,
    radius: int = 2,
    sigma_r: float = 0.056,
    protect_mask: np.ndarray | None = None,
) -> tuple[np.ndarray, np.ndarray, np.ndarray]:
    """Multi-pass vectorized OKLab edge-stopping bilateral filter."""
    l_cur, a_cur, b_cur = ok_l.copy(), ok_a.copy(), ok_b.copy()
    inv_2sr2 = -0.5 / (sigma_r * sigma_r)
    inv_2ss2 = -0.5 / (max(1.0, radius * 0.9) ** 2)
    h, w = l_cur.shape
    offsets = [
        (dy, dx, float(np.exp((dy * dy + dx * dx) * inv_2ss2)))
        for dy in range(-radius, radius + 1)
        for dx in range(-radius, radius + 1)
    ]

    p_l = np.pad(l_cur, radius, mode="edge")
    p_a = np.pad(a_cur, radius, mode="edge")
    p_b = np.pad(b_cur, radius, mode="edge")
    p_v = np.pad(valid, radius, mode="constant", constant_values=False)

    for _ in range(passes):
        p_l[radius:radius + h, radius:radius + w] = l_cur
        p_a[radius:radius + h, radius:radius + w] = a_cur
        p_b[radius:radius + h, radius:radius + w] = b_cur
        w_sum = np.zeros((h, w), dtype=np.float64)
        l_sum = np.zeros((h, w), dtype=np.float64)
        a_sum = np.zeros((h, w), dtype=np.float64)
        b_sum = np.zeros((h, w), dtype=np.float64)

        for dy, dx, sw in offsets:
            sl_y = slice(radius + dy, radius + dy + h)
            sl_x = slice(radius + dx, radius + dx + w)
            nl, na, nb, nv = p_l[sl_y, sl_x], p_a[sl_y, sl_x], p_b[sl_y, sl_x], p_v[sl_y, sl_x]
            dl, da, db = nl - l_cur, na - a_cur, nb - b_cur
            wt = np.where(nv, sw * np.exp((dl * dl * 1.15 + da * da + db * db) * inv_2sr2), 0.0)
            w_sum += wt
            l_sum += wt * nl
            a_sum += wt * na
            b_sum += wt * nb

        safe_w = np.maximum(w_sum, 1e-8)
        l_new = np.where(valid, l_sum / safe_w, l_cur)
        a_new = np.where(valid, a_sum / safe_w, a_cur)
        b_new = np.where(valid, b_sum / safe_w, b_cur)
        if protect_mask is not None:
            l_cur = np.where(protect_mask, l_cur, l_new)
            a_cur = np.where(protect_mask, a_cur, a_new)
            b_cur = np.where(protect_mask, b_cur, b_new)
        else:
            l_cur, a_cur, b_cur = l_new, a_new, b_new
    return l_cur, a_cur, b_cur


def _merge_cel_regions(
    ok_l: np.ndarray,
    ok_a: np.ndarray,
    ok_b: np.ndarray,
    valid: np.ndarray,
    protect_mask: np.ndarray,
    k_scale: float = 0.11,
    min_region_px: int = 8,
) -> tuple[np.ndarray, np.ndarray, np.ndarray, np.ndarray, np.ndarray]:
    """Graph region merging in OKLab collapsing camera noise while keeping noses/ears/stripes distinct."""
    h, w = ok_l.shape
    n = h * w
    l_flat = ok_l.reshape(-1)
    a_flat = ok_a.reshape(-1)
    b_flat = ok_b.reshape(-1)
    v_flat = valid.reshape(-1)
    p_flat = protect_mask.reshape(-1)

    parent = np.arange(n, dtype=np.int32)
    size = np.ones(n, dtype=np.int32)
    internal = np.zeros(n, dtype=np.float64)

    def find(x: int) -> int:
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = int(parent[x])
        return x

    r_idx = np.arange(n, dtype=np.int32).reshape(h, w)
    u_all = np.concatenate([r_idx[:, :-1].reshape(-1), r_idx[:-1, :].reshape(-1)])
    v_all = np.concatenate([r_idx[:, 1:].reshape(-1), r_idx[1:, :].reshape(-1)])
    edge_ok = v_flat[u_all] & v_flat[v_all] & (~p_flat[u_all]) & (~p_flat[v_all])
    u_e, v_e = u_all[edge_ok], v_all[edge_ok]

    dl = l_flat[u_e] - l_flat[v_e]
    da = a_flat[u_e] - a_flat[v_e]
    db = b_flat[u_e] - b_flat[v_e]
    # Weight chroma difference strongly (2.4x) so pink noses/ears and tabby stripes never bleed into white/tan fur
    weights = np.sqrt(1.25 * dl * dl + 2.40 * (da * da + db * db))

    keep_e = weights <= 0.14
    u_e, v_e, weights = u_e[keep_e], v_e[keep_e], weights[keep_e]
    order = np.argsort(weights, kind="mergesort")
    u_ord, v_ord, w_ord = u_e[order], v_e[order], weights[order]

    for idx_e in range(len(w_ord)):
        ru = find(int(u_ord[idx_e]))
        rv = find(int(v_ord[idx_e]))
        if ru == rv:
            continue
        wt = float(w_ord[idx_e])
        if wt <= min(internal[ru] + k_scale / size[ru], internal[rv] + k_scale / size[rv]):
            if size[ru] < size[rv]:
                ru, rv = rv, ru
            parent[rv] = ru
            size[ru] += size[rv]
            internal[ru] = max(internal[ru], internal[rv], wt)

    if min_region_px > 1:
        for idx_e in range(len(w_ord)):
            ru = find(int(u_ord[idx_e]))
            rv = find(int(v_ord[idx_e]))
            if ru != rv and (size[ru] < min_region_px or size[rv] < min_region_px) and float(w_ord[idx_e]) <= 0.060:
                if size[ru] < size[rv]:
                    ru, rv = rv, ru
                parent[rv] = ru
                size[ru] += size[rv]

    roots = np.array([find(i) for i in range(n)], dtype=np.int32)
    cnt = np.maximum(np.bincount(roots, minlength=n), 1)
    mean_l = np.bincount(roots, weights=l_flat, minlength=n) / cnt
    mean_a = np.bincount(roots, weights=a_flat, minlength=n) / cnt
    mean_b = np.bincount(roots, weights=b_flat, minlength=n) / cnt

    flat_l = np.where(v_flat & (~p_flat), mean_l[roots], l_flat).reshape(h, w)
    flat_a = np.where(v_flat & (~p_flat), mean_a[roots], a_flat).reshape(h, w)
    flat_b = np.where(v_flat & (~p_flat), mean_b[roots], b_flat).reshape(h, w)
    return roots.reshape(h, w), cnt[roots].reshape(h, w), flat_l, flat_a, flat_b


def _post_quantize_cleanup(
    idx_grid: np.ndarray,
    mask: np.ndarray,
    protected_cells: np.ndarray,
    protected_codes: set[str],
    sub_pal: list[dict[str, Any]],
    sub_de_mat: np.ndarray,
    icm_passes: int = 1,
    max_island: int = 2,
    max_de: float = 6.2,
) -> np.ndarray:
    """Suppress only near-duplicate background speckling without erasing real eyes/strokes/accents."""
    h, w = idx_grid.shape
    out = idx_grid.copy()

    # Pass 1: Gentle neighbor-majority ICM smoothing on non-protected uniform areas
    for _ in range(max(0, icm_passes)):
        prev = out.copy()
        for r in range(h):
            for c in range(w):
                if not mask[r, c] or protected_cells[r, c]:
                    continue
                cur = int(prev[r, c])
                if sub_pal[cur]["code"] in protected_codes:
                    continue
                nbrs: list[int] = []
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = r + dr, c + dc
                    if 0 <= nr < h and 0 <= nc < w and mask[nr, nc]:
                        nbrs.append(int(prev[nr, nc]))
                if not nbrs:
                    continue
                dom, dom_cnt = Counter(nbrs).most_common(1)[0]
                if dom != cur and dom_cnt >= 3 and float(sub_de_mat[cur, dom]) <= 7.0:
                    out[r, c] = dom

    # Pass 2: Consolidate small non-protected islands (<= 4 cells) into dominant touching neighbor
    visited = np.zeros((h, w), dtype=bool)
    for r in range(h):
        for c in range(w):
            if not mask[r, c] or visited[r, c] or protected_cells[r, c]:
                continue
            col = int(out[r, c])
            if sub_pal[col]["code"] in protected_codes:
                continue
            comp: list[tuple[int, int]] = []
            stack = [(r, c)]
            visited[r, c] = True
            touches_prot = False
            while stack:
                cr, cc = stack.pop()
                comp.append((cr, cc))
                if protected_cells[cr, cc]:
                    touches_prot = True
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = cr + dr, cc + dc
                    if 0 <= nr < h and 0 <= nc < w and mask[nr, nc] and not visited[nr, nc] and int(out[nr, nc]) == col:
                        visited[nr, nc] = True
                        stack.append((nr, nc))
            if touches_prot or len(comp) > max_island:
                continue
            nbr_cnt: Counter[int] = Counter()
            for cr, cc in comp:
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = cr + dr, cc + dc
                    if 0 <= nr < h and 0 <= nc < w and mask[nr, nc] and int(out[nr, nc]) != col:
                        nbr_cnt[int(out[nr, nc])] += 1
            if not nbr_cnt:
                continue
            best_t, _ = min(nbr_cnt.items(), key=lambda kv: (float(sub_de_mat[col, kv[0]]), -kv[1]))
            if float(sub_de_mat[col, best_t]) <= max_de:
                for cr, cc in comp:
                    out[cr, cc] = best_t

    return out


def compute_local_oklab_contrast(
    ok_l: np.ndarray,
    ok_a: np.ndarray,
    ok_b: np.ndarray,
    win_size: int = 5,
) -> np.ndarray:
    """Per-pixel perceptual distance against local neighborhood mean (PixelOE detail map)."""
    ml = uniform_filter(ok_l, size=win_size, mode="nearest")
    ma = uniform_filter(ok_a, size=win_size, mode="nearest")
    mb = uniform_filter(ok_b, size=win_size, mode="nearest")
    dl = ok_l - ml
    da = ok_a - ma
    db = ok_b - mb
    return np.sqrt(1.25 * dl * dl + 2.20 * (da * da + db * db))


def pick_crisp_cell_color(
    patch_rgb: np.ndarray,
    weights: np.ndarray | None = None,
    min_outlier_frac: float = 0.16,
    allow_minority_rescue: bool = True,
    nbr_patch_rgb: np.ndarray | None = None,
    patch_oklab: tuple[np.ndarray, np.ndarray, np.ndarray] | None = None,
    nbr_oklab: tuple[np.ndarray, np.ndarray, np.ndarray] | None = None,
) -> tuple[np.ndarray, bool]:
    """
    Pick a non-muddy representative RGB from a cell patch (medoid of majority cluster,
    rescuing ONLY genuinely thin/sparse PixelOE features whose occupancy in the 3x3 surround <= 0.27).
    Accepts optional precomputed OKLab tuples to eliminate repetitive per-cell transforms.
    """
    n = len(patch_rgb)
    if n == 1:
        return patch_rgb[0].astype(np.uint8), False

    wt = weights.astype(np.float64) if weights is not None else np.ones(n, dtype=np.float64)
    wt = np.maximum(wt, 0.05)
    if patch_oklab is not None:
        ok_l, ok_a, ok_b = patch_oklab
    else:
        ok_l, ok_a, ok_b = rgb_to_oklab_planes(patch_rgb.reshape(1, -1, 3))
        ok_l, ok_a, ok_b = ok_l.reshape(-1), ok_a.reshape(-1), ok_b.reshape(-1)
    vecs = np.stack([ok_l * 1.12, ok_a * 1.45, ok_b * 1.45], axis=1)

    buckets = (patch_rgb.astype(np.int32) >> 4)
    keys = (buckets[:, 0] << 8) | (buckets[:, 1] << 4) | buckets[:, 2]
    b_scores: dict[int, float] = {}
    for k, wv in zip(keys.tolist(), wt.tolist()):
        b_scores[k] = b_scores.get(k, 0.0) + wv
    mode_key = max(b_scores.items(), key=lambda kv: kv[1])[0]
    mode_mask = keys == mode_key
    m_vec = np.average(vecs[mode_mask], axis=0, weights=wt[mode_mask]) if np.any(mode_mask) else np.average(vecs, axis=0, weights=wt)

    dist_m = np.linalg.norm(vecs - m_vec[None, :], axis=1)
    c0_mask = dist_m <= 0.125
    if not np.any(c0_mask):
        c0_mask = np.zeros(n, dtype=bool)
        c0_mask[int(np.argmin(dist_m))] = True
    c0_vec = np.average(vecs[c0_mask], axis=0, weights=wt[c0_mask])
    dom_idx_local = int(np.argmin(np.linalg.norm(vecs[c0_mask] - c0_vec[None, :], axis=1)))
    dom_medoid = patch_rgb[c0_mask][dom_idx_local].astype(np.uint8)

    if not allow_minority_rescue:
        return dom_medoid, False

    tot_w = float(wt.sum())
    dist_c0 = np.linalg.norm(vecs - c0_vec[None, :], axis=1)
    lum = patch_rgb[:, 0] * 0.299 + patch_rgb[:, 1] * 0.587 + patch_rgb[:, 2] * 0.114
    ch = patch_rgb.max(axis=1).astype(np.int32) - patch_rgb.min(axis=1).astype(np.int32)
    dom_lum = float(dom_medoid[0]) * 0.299 + float(dom_medoid[1]) * 0.587 + float(dom_medoid[2]) * 0.114

    nbr_vecs = None
    c0_nbr_frac = 0.5
    if nbr_oklab is not None and len(nbr_oklab[0]) >= 4:
        nl, na, nb = nbr_oklab
        nbr_vecs = np.stack([nl * 1.12, na * 1.45, nb * 1.45], axis=1)
        c0_nbr_frac = float((np.linalg.norm(nbr_vecs - c0_vec[None, :], axis=1) <= 0.145).mean())
    elif nbr_patch_rgb is not None and len(nbr_patch_rgb) >= 4:
        # Subsample up to 256 neighbor pixels evenly for speed
        step = max(1, len(nbr_patch_rgb) // 256)
        n_pts = nbr_patch_rgb[::step].reshape(1, -1, 3)
        nl, na, nb = rgb_to_oklab_planes(n_pts)
        nbr_vecs = np.stack([nl.reshape(-1) * 1.12, na.reshape(-1) * 1.45, nb.reshape(-1) * 1.45], axis=1)
        c0_nbr_frac = float((np.linalg.norm(nbr_vecs - c0_vec[None, :], axis=1) <= 0.145).mean())

    out_mask = (dist_c0 >= 0.150) | ((lum <= 78.0) & ((dom_lum - lum) >= 36.0)) | (
        (lum >= 218.0) & (ch <= 34) & ((lum - dom_lum) >= 40.0)
    )
    if np.any(out_mask):
        out_vecs = vecs[out_mask]
        out_wt = wt[out_mask]
        out_pts = patch_rgb[out_mask]
        sharp_i = int(np.argmax(dist_c0[out_mask]))
        s_vec = out_vecs[sharp_i]
        coh = np.linalg.norm(out_vecs - s_vec[None, :], axis=1) <= 0.135
        coh_frac = float(out_wt[coh].sum()) / max(1e-6, tot_w)
        contrast = float(np.linalg.norm(s_vec - c0_vec))

        # True thin stroke/gem/eye detail MUST be sparser in 3x3 surround than the dominant body fill C0.
        # Avoid 1px->2px border doubling on downscale: dark contours require >=0.33 cell weight unless completely surrounded.
        sal_ok = True
        if nbr_vecs is not None:
            c1_nbr_frac = float((np.linalg.norm(nbr_vecs - s_vec[None, :], axis=1) <= 0.145).mean())
            sal_ok = (c1_nbr_frac <= 0.25) and (c1_nbr_frac + 0.05 < c0_nbr_frac)

        s_lum = float(out_pts[sharp_i][0]) * 0.299 + float(out_pts[sharp_i][1]) * 0.587 + float(out_pts[sharp_i][2]) * 0.114
        is_catchlight = (s_lum >= 218.0) and (dom_lum <= 90.0)
        eff_req = max(min_outlier_frac, 0.22 if is_catchlight else (0.33 if contrast >= 0.42 else 0.24))
        if sal_ok and coh_frac >= eff_req:
            target_v = np.average(out_vecs[coh], axis=0, weights=out_wt[coh])
            pick_i = int(np.argmin(np.linalg.norm(out_vecs[coh] - target_v[None, :], axis=1)))
            return out_pts[coh][pick_i].astype(np.uint8), True

    return dom_medoid, False


def oklab_palette_penalties(
    fg_rgb: np.ndarray,
    sub_pal: list[dict[str, Any]],
    hi_l: float = 0.84,
) -> tuple[np.ndarray, np.ndarray]:
    """Compute OKLab neutrality/white/black/anti-green-cast Delta-E penalty matrix + palette chroma."""
    pal_ok_l, pal_ok_a, pal_ok_b = rgb_to_oklab_planes(
        np.array([e["rgb"] for e in sub_pal], dtype=np.uint8).reshape(1, -1, 3)
    )
    pal_ok_l, pal_ok_a, pal_ok_b = pal_ok_l.reshape(-1), pal_ok_a.reshape(-1), pal_ok_b.reshape(-1)
    pal_ok_c = np.hypot(pal_ok_a, pal_ok_b)

    fg_ok_l, fg_ok_a, fg_ok_b = rgb_to_oklab_planes(fg_rgb.reshape(1, -1, 3))
    fg_ok_l, fg_ok_a, fg_ok_b = fg_ok_l.reshape(-1), fg_ok_a.reshape(-1), fg_ok_b.reshape(-1)
    fg_ok_c = np.hypot(fg_ok_a, fg_ok_b)

    pen = np.zeros((len(fg_ok_l), len(pal_ok_l)), dtype=np.float64)
    hi_mask = (fg_ok_l >= hi_l) & (fg_ok_c <= 0.048)
    if hi_mask.any():
        warm_ex = np.maximum(0.0, pal_ok_b[None, :] - fg_ok_b[hi_mask, None])
        pen[hi_mask] += warm_ex * 52.0 + pal_ok_c[None, :] * 22.0
    black_mask = (fg_ok_l <= 0.225) & (fg_ok_c <= 0.042)
    if black_mask.any():
        gray_ex = np.maximum(0.0, pal_ok_l[None, :] - 0.225)
        pen[black_mask] += np.where(pal_ok_l[None, :] > 0.23, 5.5 + gray_ex * 45.0, 0.0) + pal_ok_c[None, :] * 12.0
    non_green = (fg_ok_a >= -0.004) & (fg_ok_c <= 0.048)
    olive_pal = (pal_ok_a < -0.004) & (pal_ok_b > 0.015) & (pal_ok_l < 0.78)
    if non_green.any() and olive_pal.any():
        pen[np.ix_(non_green, olive_pal)] += 8.5
    return pen, (pal_ok_l, pal_ok_a, pal_ok_b, pal_ok_c)


def convert_pixel_art_cel(
    img: Image.Image,
    target_w: int,
    target_h: int,
    max_colors: int,
    sub_pal: list[dict[str, Any]],
    sub_pal_lab: np.ndarray,
    sub_de_mat: np.ndarray,
    suppress_green_cast: bool = True,
    remove_bg: bool = False,
    add_outline: bool = False,
    use_face_landmarks: bool = True,
    in_place_face_box: tuple[float, float, float, float] | None = None,
) -> tuple[np.ndarray, np.ndarray]:
    """Run pure-offline Pixel-Art Cel Engine v2 on an input PIL image."""
    from .face_landmarks import build_face_priority_map, detect_all_faces
    from .pipeline import (
        _auto_remove_backdrop_rgba,
        _cleanup_isolated_fg,
        _crop_to_foreground,
        _fit_rgba_to_canvas,
        _refine_face_features_grid,
    )
    from .quantize_helpers import keep_exact_color_count_reduce

    rgba_arr = np.array(img.convert("RGBA"))
    if remove_bg:
        rgba_cut = _auto_remove_backdrop_rgba(rgba_arr)
        rgba_crop = _crop_to_foreground(rgba_cut, pad_ratio=0.02)
        margin = 1 if add_outline else 0
        rgba_work = _fit_rgba_to_canvas(rgba_crop, target_w, target_h, margin=margin)
        has_alpha = True
    else:
        fit_w = max(target_w * 4, min(360, target_w * 5))
        fit_h = max(target_h * 4, min(360, target_h * 5))
        fit_pil = ImageOps.fit(
            Image.fromarray(rgba_arr, "RGBA"),
            (fit_w, fit_h),
            method=Image.Resampling.LANCZOS,
            centering=(0.5, 0.5),
        )
        rgba_work = np.array(fit_pil)
        has_alpha = False

    was_upscaled = min(img.size) < max(target_w, target_h) * 3
    valid_hi = rgba_work[:, :, 3] >= 128 if has_alpha else np.ones(rgba_work.shape[:2], dtype=bool)
    enh_rgb, is_white_pet = _auto_studio_wb_and_cel_tone(
        rgba_work[:, :, :3], valid_hi, suppress_green_cast, was_upscaled
    )

    lum_hi = 0.299 * enh_rgb[:, :, 0] + 0.587 * enh_rgb[:, :, 1] + 0.114 * enh_rgb[:, :, 2]
    chroma_hi = enh_rgb.max(axis=2).astype(np.float32) - enh_rgb.min(axis=2).astype(np.float32)
    grad_y = np.abs(np.diff(lum_hi, axis=0, prepend=lum_hi[:1, :]))
    grad_x = np.abs(np.diff(lum_hi, axis=1, prepend=lum_hi[:, :1]))
    edge_hi = grad_y + grad_x

    ok_l, ok_a, ok_b = rgb_to_oklab_planes(enh_rgb)
    local_contrast = compute_local_oklab_contrast(ok_l, ok_a, ok_b, win_size=5)
    protect_hi = (
        (local_contrast >= 0.092)
        | ((lum_hi <= 68.0) & (edge_hi >= 22.0))
        | ((lum_hi >= 220.0) & (chroma_hi <= 34.0) & (edge_hi >= 34.0))
    )
    pink_hi = ((ok_a >= 0.046) & (ok_l >= 0.30)) | ((np.hypot(ok_a, ok_b) >= 0.085) & (local_contrast >= 0.060))
    protect_merge = protect_hi | pink_hi

    cel_faces: list[Any] = []
    if use_face_landmarks and not remove_bg:
        try:
            cel_faces = detect_all_faces(rgba_work[:, :, :3])
            if cel_faces:
                face_hi_prio = build_face_priority_map(enh_rgb.shape[0], enh_rgb.shape[1], cel_faces)
                protect_merge = protect_merge | (face_hi_prio >= 0.45)
        except Exception:
            cel_faces = []
    sm_l, sm_a, sm_b = _oklab_bilateral_passes(
        ok_l, ok_a, ok_b, valid_hi, passes=2, radius=2, sigma_r=0.040, protect_mask=protect_merge
    )
    region_ids, region_sizes, flat_l, flat_a, flat_b = _merge_cel_regions(
        sm_l,
        sm_a,
        sm_b,
        valid_hi,
        protect_merge,
        k_scale=0.055,
        min_region_px=max(2, (enh_rgb.shape[0] * enh_rgb.shape[1]) // 9000),
    )
    flat_rgb = oklab_planes_to_rgb(flat_l, flat_a, flat_b)

    wh, ww = flat_rgb.shape[:2]
    grid_rgb = np.zeros((target_h, target_w, 3), dtype=np.uint8)
    mask = np.zeros((target_h, target_w), dtype=bool)
    cell_protect = np.zeros((target_h, target_w), dtype=bool)

    # Downweight blurry edge transitions AND outer tile fringes so delicate eyes/brows/lips never vanish or bloat
    px_flat_w = 1.0 / (1.0 + 0.035 * edge_hi)
    for r in range(target_h):
        y0, y1 = int(np.floor(r * wh / target_h)), max(int(np.floor(r * wh / target_h)) + 1, int(np.ceil((r + 1) * wh / target_h)))
        bh_c = y1 - y0
        wy_c = 1.0 - 0.55 * np.abs((np.arange(bh_c, dtype=np.float32) + 0.5) / max(1.0, bh_c) - 0.5) * 2.0
        for c in range(target_w):
            x0, x1 = int(np.floor(c * ww / target_w)), max(int(np.floor(c * ww / target_w)) + 1, int(np.ceil((c + 1) * ww / target_w)))
            v_p = valid_hi[y0:y1, x0:x1]
            if float(v_p.mean()) < 0.45:
                continue
            mask[r, c] = True

            bw_c = x1 - x0
            wx_c = 1.0 - 0.55 * np.abs((np.arange(bw_c, dtype=np.float32) + 0.5) / max(1.0, bw_c) - 0.5) * 2.0
            ctr_w = (wy_c[:, None] * wx_c[None, :])[v_p]

            sub_rgb = flat_rgb[y0:y1, x0:x1][v_p]
            sub_enh = enh_rgb[y0:y1, x0:x1][v_p]
            sub_lum = lum_hi[y0:y1, x0:x1][v_p]
            sub_ch = sub_enh.max(axis=1).astype(np.int32) - sub_enh.min(axis=1).astype(np.int32)
            sub_prot = protect_merge[y0:y1, x0:x1][v_p]
            sub_wt = px_flat_w[y0:y1, x0:x1][v_p] * ctr_w
            cw_sum = max(1e-6, float(ctr_w.sum()))
            dark_mask = sub_lum <= 52.0
            dark_w_frac = float(ctr_w[dark_mask].sum()) / cw_sum
            glint_mask = (np.min(sub_enh, axis=1) >= 228) & (sub_ch <= 24)
            bright_w_frac = float(ctr_w[glint_mask].sum()) / cw_sum

            # Only rescue pure specular eye catchlight inside predominantly dark eyes (never overwrite eye+skin with pale skin!)
            if dark_w_frac >= 0.34 and bright_w_frac >= 0.14 and float(sub_lum.mean()) <= 115.0:
                grid_rgb[r, c] = np.array([255, 255, 255], dtype=np.uint8)
                cell_protect[r, c] = True
            elif dark_w_frac >= 0.34 and float(sub_lum.mean()) - float(sub_lum[dark_mask].mean()) >= 42.0:
                grid_rgb[r, c] = np.median(sub_enh[dark_mask], axis=0).round().astype(np.uint8)
                cell_protect[r, c] = True
            elif bright_w_frac >= 0.24 and float(sub_lum.mean()) <= 185.0:
                grid_rgb[r, c] = np.median(sub_enh[glint_mask], axis=0).round().astype(np.uint8)
                cell_protect[r, c] = True
            else:
                rescued_col, was_rescued = pick_crisp_cell_color(
                    sub_enh,
                    weights=sub_wt,
                    min_outlier_frac=0.28,
                    allow_minority_rescue=True,
                    nbr_patch_rgb=enh_rgb[max(0, y0 - (y1 - y0)):min(wh, y1 + (y1 - y0)), max(0, x0 - (x1 - x0)):min(ww, x1 + (x1 - x0))].reshape(-1, 3),
                )
                if was_rescued:
                    grid_rgb[r, c] = rescued_col
                    cell_protect[r, c] = True
                elif float(ctr_w[sub_prot].sum()) / cw_sum >= 0.34:
                    prot_pts = sub_enh[sub_prot]
                    prot_med, _ = pick_crisp_cell_color(prot_pts, weights=ctr_w[sub_prot], allow_minority_rescue=False)
                    grid_rgb[r, c] = prot_med
                    cell_protect[r, c] = True
                else:
                    rids = region_ids[y0:y1, x0:x1][v_p]
                    rid_scores: dict[int, float] = {}
                    for rid_v, wt_v in zip(rids.tolist(), ctr_w.tolist()):
                        rid_scores[rid_v] = rid_scores.get(rid_v, 0.0) + wt_v
                    dom_rid = max(rid_scores.items(), key=lambda x: x[1])[0]
                    pick = (rids == dom_rid)
                    dom_med, _ = pick_crisp_cell_color(sub_rgb[pick], allow_minority_rescue=False)
                    grid_rgb[r, c] = dom_med

    # Protect cell-grid boundaries with strong OKLab step contrast so lines/eyes/text survive post-cleanup
    face_priority: np.ndarray | None = None
    if (cel_faces or in_place_face_box is not None) and not remove_bg:
        try:
            grid_rgb, face_priority = _refine_face_features_grid(
                rgba_work[:, :, :3],
                grid_rgb,
                mask,
                cel_faces,
                scale_x=ww / float(target_w),
                scale_y=wh / float(target_h),
                roi_box=in_place_face_box,
            )
            if face_priority is not None and face_priority.any():
                cell_protect |= mask & (face_priority >= 0.45)
        except Exception:
            face_priority = None

    if mask.any():
        g_l, g_a, g_b = rgb_to_oklab_planes(grid_rgb)
        c_contrast = compute_local_oklab_contrast(g_l, g_a, g_b, win_size=3)
        cell_protect |= (mask & (c_contrast >= 0.135))

    if remove_bg:
        mask = _cleanup_isolated_fg(mask, min_component=max(6, (target_w * target_h) // 120))

    idx_grid = np.zeros((target_h, target_w), dtype=np.int32)
    if not mask.any():
        return idx_grid, mask

    fg_rgb = grid_rgb[mask]
    fg_lab = skcolor.rgb2lab((fg_rgb.astype(np.float64) / 255.0).reshape(1, -1, 3)).reshape(-1, 3)
    de_mat = delta_e2000_matrix(fg_lab, sub_pal_lab)
    pen, (_, pal_ok_a, pal_ok_b, pal_ok_c) = oklab_palette_penalties(
        fg_rgb, sub_pal, hi_l=0.78 if is_white_pet else 0.84
    )

    idx_grid[mask] = np.argmin(de_mat + pen, axis=1).astype(np.int32)

    protected: set[str] = {"H1", "H7"}
    if face_priority is not None and face_priority.any():
        hi_fg = mask & (face_priority >= 0.85)
        if hi_fg.any():
            f_scores: dict[int, float] = {}
            for p_idx, pv in zip(idx_grid[hi_fg].tolist(), face_priority[hi_fg].tolist()):
                f_scores[p_idx] = f_scores.get(p_idx, 0.0) + float(pv)
            f_cap = min(2, max(1, max_colors // 12))
            for p_idx, _ in sorted(f_scores.items(), key=lambda kv: -kv[1])[:f_cap]:
                protected.add(sub_pal[p_idx]["code"])
    counts = Counter(int(x) for x in idx_grid[mask])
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

    idx_grid = keep_exact_color_count_reduce(
        idx_grid,
        mask,
        sub_pal,
        sub_pal_lab,
        target_colors=max_colors,
        protected_codes=protected,
        pal_de_mat=sub_de_mat,
        priority_map=face_priority,
    )
    idx_grid = _post_quantize_cleanup(idx_grid, mask, cell_protect, protected, sub_pal, sub_de_mat)
    return idx_grid, mask
