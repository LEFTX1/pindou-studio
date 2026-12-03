# -*- coding: utf-8 -*-
"""
纯量化与超采样核心算法（从历史实验脚本剥离硬编码路径后的干净核心库模块）：
- sample_photo_tiles: Alpha 隔离前景网格超采样 + 瞳孔/高光特征保留
- pindou_studio_photo_quantize: 显著性保护图 + 加权 Lab K-means++ + CIEDE2000 + ICM 精炼
- keep_exact_color_count_reduce: 保护型孤立豆清理 + 感知低损颜色归并
"""

from __future__ import annotations

from collections import Counter, deque
import numpy as np
from PIL import Image
from scipy.ndimage import gaussian_filter
from skimage import color as skcolor

from .palette import delta_e2000_matrix


def _weighted_median_channel(samples_rgb: np.ndarray, channel: int) -> int:
    return int(np.round(np.median(samples_rgb[:, channel])))


def _dominant_cluster_rgb(samples_rgb: np.ndarray) -> np.ndarray:
    """在 4-bit 量化桶中找占比最大的主色簇并返回各通道中位数。"""
    if samples_rgb.shape[0] == 1:
        return samples_rgb[0].astype(np.uint8)
    s_i32 = samples_rgb.astype(np.int32)
    keys = (s_i32[:, 0] >> 4) * 256 + (s_i32[:, 1] >> 4) * 16 + (s_i32[:, 2] >> 4)
    uniq, counts = np.unique(keys, return_counts=True)
    dom_key = uniq[int(np.argmax(counts))]
    cluster = samples_rgb[keys == dom_key]
    return np.array(
        [
            _weighted_median_channel(cluster, 0),
            _weighted_median_channel(cluster, 1),
            _weighted_median_channel(cluster, 2),
        ],
        dtype=np.uint8,
    )


def _representative_rgb(
    samples_rgb: np.ndarray,
    mode_kind: str = "bead",
    weights: np.ndarray | None = None,
) -> np.ndarray:
    """保住瞳孔轮廓、白色高光眼珠点及正红高彩特征，同时防止边角 15%~20% 采样膨胀成大红唇/熊猫眼。"""
    mode = _dominant_cluster_rgb(samples_rgb)
    lum = samples_rgb[:, 0] * 0.299 + samples_rgb[:, 1] * 0.587 + samples_rgb[:, 2] * 0.114
    mode_lum = float(mode[0] * 0.299 + mode[1] * 0.587 + mode[2] * 0.114)

    max_c = samples_rgb.max(axis=1).astype(np.float64)
    min_c = samples_rgb.min(axis=1).astype(np.float64)
    sat = np.where(max_c > 0, (max_c - min_c) / np.maximum(1.0, max_c), 0.0)
    mode_max = float(mode.max())
    mode_sat = (mode_max - float(mode.min())) / max(1.0, mode_max)

    if weights is not None and len(weights) == len(samples_rgb):
        w = weights.astype(np.float64)
        w_sum = max(1e-6, float(w.sum()))
    else:
        w = np.ones(len(samples_rgb), dtype=np.float64)
        w_sum = float(max(1, len(samples_rgb)))

    dark_mask = lum <= min(68.0, mode_lum - 30.0)
    if mode_lum > 78.0 and float(w[dark_mask].sum()) / w_sum >= 0.34:
        return _dominant_cluster_rgb(samples_rgb[dark_mask])

    bright_mask = (lum >= 228.0) & (sat <= 0.16)
    if mode_lum < 150.0 and float(w[bright_mask].sum()) / w_sum >= 0.22:
        return _dominant_cluster_rgb(samples_rgb[bright_mask])

    accent_mask = sat >= max(0.36, mode_sat + 0.18)
    accent_thr = 0.36 if mode_kind == "cartoon" else 0.40
    if float(w[accent_mask].sum()) / w_sum >= accent_thr:
        return _dominant_cluster_rgb(samples_rgb[accent_mask])

    return mode


def sample_photo_tiles(
    rgba: np.ndarray,
    longest_edge: int,
    force_square: int | None = None,
    mode: str = "edge_aware",
    force_size: tuple[int, int] | None = None,
) -> tuple[np.ndarray, np.ndarray]:
    """对高分辨率照片进行 alpha 隔离的前景网格超采样，并在特征边缘保留高对比轮廓与高光。"""
    src_h, src_w, _ = rgba.shape
    if force_size is not None:
        out_w, out_h = max(1, int(force_size[0])), max(1, int(force_size[1]))
    elif force_square is not None:
        out_w, out_h = force_square, force_square
    elif src_w >= src_h:
        out_w = longest_edge
        out_h = max(1, int(round(longest_edge * src_h / src_w)))
    else:
        out_h = longest_edge
        out_w = max(1, int(round(longest_edge * src_w / src_h)))

    avg_grid = np.zeros((out_h, out_w, 3), dtype=np.uint8)
    rep_grid = np.zeros((out_h, out_w, 3), dtype=np.uint8)
    mask = np.zeros((out_h, out_w), dtype=bool)

    rgb_all = rgba[:, :, :3]
    a_all = rgba[:, :, 3]

    rope_mask_grid = np.zeros((out_h, out_w), dtype=bool)
    rope_rgb_grid = np.zeros((out_h, out_w, 3), dtype=np.uint8)
    catch_cand_grid = np.zeros((out_h, out_w), dtype=bool)
    catch_rgb_grid = np.zeros((out_h, out_w, 3), dtype=np.uint8)
    dark_pupil_grid = np.zeros((out_h, out_w), dtype=bool)

    for oy in range(out_h):
        y0 = int(round(oy * src_h / out_h))
        y1 = max(y0 + 1, int(round((oy + 1) * src_h / out_h)))
        for ox in range(out_w):
            x0 = int(round(ox * src_w / out_w))
            x1 = max(x0 + 1, int(round((ox + 1) * src_w / out_w)))
            p_a = a_all[y0:y1, x0:x1]
            fg = p_a >= 128
            if float(fg.mean()) < 0.45:
                continue
            fg_px = rgb_all[y0:y1, x0:x1][fg]
            fg_f = fg_px.astype(np.float64)

            bh_t, bw_t = y1 - y0, x1 - x0
            wy = 1.0 - 0.55 * np.abs((np.arange(bh_t, dtype=np.float64) + 0.5) / max(1.0, bh_t) - 0.5) * 2.0
            wx = 1.0 - 0.55 * np.abs((np.arange(bw_t, dtype=np.float64) + 0.5) / max(1.0, bw_t) - 0.5) * 2.0
            tile_wt = (wy[:, None] * wx[None, :])[fg]
            tile_wt /= max(1e-6, float(tile_wt.sum()))

            rope_px = (fg_px[:, 0] > 200) & (fg_px[:, 1] > 175) & (fg_px[:, 2] < 85)
            if float(rope_px.mean()) >= 0.24:
                rope_mask_grid[oy, ox] = True
                rope_rgb_grid[oy, ox] = np.clip(np.round(np.median(fg_px[rope_px], axis=0)), 0, 255).astype(np.uint8)

            lum_px = fg_f[:, 0] * 0.299 + fg_f[:, 1] * 0.587 + fg_f[:, 2] * 0.114
            if float(lum_px.min()) < 55.0 and float(tile_wt[lum_px <= 58.0].sum()) >= 0.25:
                dark_pupil_grid[oy, ox] = True
            catch_px = np.min(fg_px, axis=1) >= 245
            if int(catch_px.sum()) >= 1 and float(catch_px.mean()) >= 0.12:
                catch_cand_grid[oy, ox] = True
                catch_rgb_grid[oy, ox] = np.clip(np.round(fg_px[catch_px].mean(axis=0)), 0, 255).astype(np.uint8)

            lin = np.where(
                fg_f / 255.0 <= 0.04045,
                (fg_f / 255.0) / 12.92,
                ((fg_f / 255.0 + 0.055) / 1.055) ** 2.4,
            )
            lin = np.sum(lin * tile_wt[:, None], axis=0)
            srgb = np.where(lin <= 0.0031308, 12.92 * lin, 1.055 * (np.maximum(lin, 0.0) ** (1.0 / 2.4)) - 0.055)
            avg_grid[oy, ox] = np.clip(np.round(srgb * 255.0), 0, 255).astype(np.uint8)
            rep_grid[oy, ox] = _representative_rgb(
                fg_px, mode_kind="bead" if mode != "edge_aware" else "cartoon", weights=tile_wt
            )
            mask[oy, ox] = True

    feature_override = np.zeros((out_h, out_w), dtype=bool)
    for oy in range(out_h):
        for ox in range(out_w):
            if not mask[oy, ox]:
                continue
            if rope_mask_grid[oy, ox]:
                rep_grid[oy, ox] = rope_rgb_grid[oy, ox]
                avg_grid[oy, ox] = rope_rgb_grid[oy, ox]
                feature_override[oy, ox] = True
            elif catch_cand_grid[oy, ox]:
                y_a, y_b = max(0, oy - 1), min(out_h, oy + 2)
                x_a, x_b = max(0, ox - 1), min(out_w, ox + 2)
                if bool(dark_pupil_grid[y_a:y_b, x_a:x_b].any()):
                    rep_grid[oy, ox] = catch_rgb_grid[oy, ox]
                    avg_grid[oy, ox] = catch_rgb_grid[oy, ox]
                    feature_override[oy, ox] = True

    if mode == "bead":
        return rep_grid, mask

    avg_lab = skcolor.rgb2lab(avg_grid.astype(np.float64) / 255.0)
    out_rgb = avg_grid.copy()
    for y in range(out_h):
        for x in range(out_w):
            if not mask[y, x] or feature_override[y, x]:
                continue
            strong_edge = False
            for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                ny, nx = y + dy, x + dx
                if 0 <= ny < out_h and 0 <= nx < out_w and mask[ny, nx]:
                    if np.linalg.norm(avg_lab[y, x] - avg_lab[ny, nx]) >= 17.5:
                        strong_edge = True
                        break
            if strong_edge:
                out_rgb[y, x] = rep_grid[y, x]
    return out_rgb, mask


def _refill_palette_to_exact_count(
    idx_grid: np.ndarray,
    grid_rgb: np.ndarray,
    mask: np.ndarray,
    pal: list,
    pal_lab: np.ndarray,
    target_colors: int,
    protect_map: np.ndarray | None = None,
) -> np.ndarray:
    fg_pos = np.argwhere(mask)
    if len(fg_pos) < target_colors:
        return idx_grid

    out = idx_grid.copy()
    cur_indices = np.array([int(out[r, c]) for r, c in fg_pos], dtype=np.int32)
    counts = Counter(cur_indices.tolist())
    if len(counts) >= target_colors:
        return out

    lab_fg = skcolor.rgb2lab(grid_rgb[mask].astype(np.float64) / 255.0)
    de_all = delta_e2000_matrix(lab_fg, pal_lab)
    n_fg = len(fg_pos)
    de_cur = de_all[np.arange(n_fg), cur_indices].copy()
    weight = (1.0 + 0.8 * protect_map[mask]) if protect_map is not None else np.ones(n_fg, dtype=np.float64)

    used = set(counts.keys())
    while len(used) < target_colors:
        gain_mat = np.maximum(0.0, de_cur[:, None] - de_all) * weight[:, None]
        gain_per_cand = np.sum(gain_mat, axis=0)
        for u in used:
            gain_per_cand[u] = -1.0

        best_cand = int(np.argmax(gain_per_cand))
        if gain_per_cand[best_cand] > 1e-6:
            improved = []
            for j in np.argsort(-gain_mat[:, best_cand]):
                if gain_mat[j, best_cand] <= 1e-6:
                    break
                old_c = int(cur_indices[j])
                if counts[old_c] > 1:
                    counts[old_c] -= 1
                    cur_indices[j] = best_cand
                    de_cur[j] = de_all[j, best_cand]
                    improved.append(j)
            if improved:
                counts[best_cand] = len(improved)
                used.add(best_cand)
                continue

        eligible = np.array([counts[int(c)] > 1 for c in cur_indices], dtype=bool)
        if not eligible.any():
            break
        err_order = np.argsort(-(de_cur * weight))
        picked = False
        for si in err_order:
            if not eligible[si]:
                continue
            for cand_p in np.argsort(de_all[si]):
                cand_i = int(cand_p)
                if cand_i not in used:
                    old_c = int(cur_indices[si])
                    counts[old_c] -= 1
                    cur_indices[si] = cand_i
                    de_cur[si] = de_all[si, cand_i]
                    counts[cand_i] = 1
                    used.add(cand_i)
                    picked = True
                    break
            if picked:
                break
        if not picked:
            break

    for j, (r, c) in enumerate(fg_pos):
        out[r, c] = int(cur_indices[j])
    return out


def _auto_detect_feature_anchors(
    grid_rgb: np.ndarray,
    mask: np.ndarray,
    pal: list,
    pal_lab: np.ndarray,
) -> set[str]:
    fg_rgb = grid_rgb[mask].astype(np.float64)
    fg_lab = skcolor.rgb2lab(fg_rgb / 255.0)
    lum = fg_rgb[:, 0] * 0.299 + fg_rgb[:, 1] * 0.587 + fg_rgb[:, 2] * 0.114
    chroma = fg_rgb.max(axis=1) - fg_rgb.min(axis=1)

    protected = set()
    dark_idx = int(np.argmin(lum))
    if lum[dark_idx] < 65.0:
        de_dark = delta_e2000_matrix(fg_lab[dark_idx : dark_idx + 1], pal_lab)[0]
        protected.add(pal[int(np.argmin(de_dark))]["code"])

    white_cands = np.where((lum >= 225.0) & (chroma <= 26.0))[0]
    if len(white_cands) > 0:
        w_best = white_cands[int(np.argmax(lum[white_cands]))]
        de_w = delta_e2000_matrix(fg_lab[w_best : w_best + 1], pal_lab)[0]
        protected.add(pal[int(np.argmin(de_w))]["code"])

    hi_sat = np.where(chroma >= 46.0)[0]
    if len(hi_sat) >= 1:
        top_s = hi_sat[np.argsort(-chroma[hi_sat])[: min(16, len(hi_sat))]]
        labs_s = fg_lab[top_s]
        de_s = delta_e2000_matrix(labs_s, pal_lab)
        best_p = [int(np.argmin(row)) for row in de_s]
        for p_idx, _ in Counter(best_p).most_common(6):
            protected.add(pal[p_idx]["code"])

    return protected


def pindou_studio_photo_quantize(
    grid_rgb: np.ndarray,
    mask: np.ndarray,
    pal: list,
    pal_lab: np.ndarray,
    pal_de_mat: np.ndarray,
    max_colors: int = 20,
    has_outer_alpha: bool = True,
    seed: int = 20261116,
    priority_map: np.ndarray | None = None,
) -> tuple[np.ndarray, set[str]]:
    """5-step photo quantization: protection map + weighted Lab K-means++ + CIEDE2000 + ICM + despeckle."""
    h, w, _ = grid_rgb.shape
    lab_img = skcolor.rgb2lab(grid_rgb.astype(np.float64) / 255.0)
    fg_labs = lab_img[mask]
    n_fg = fg_labs.shape[0]
    protected_codes = _auto_detect_feature_anchors(grid_rgb, mask, pal, pal_lab)

    edge_map = np.zeros((h, w), dtype=np.float64)
    for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        rr = np.clip(np.arange(h) + dr, 0, h - 1)[:, None]
        cc = np.clip(np.arange(w) + dc, 0, w - 1)[None, :]
        nbr_mask = mask[rr, cc] & mask
        diff = np.where(nbr_mask, np.linalg.norm(lab_img - lab_img[rr, cc], axis=2), 0.0)
        edge_map = np.maximum(edge_map, diff)
    pos_vals = edge_map[mask & (edge_map > 0)]
    pivot = max(1e-6, float(np.percentile(pos_vals, 95)) if pos_vals.size > 0 else 1.0)
    edge_strength = np.where(mask, np.clip(edge_map / pivot, 0.0, 1.0), 0.0)

    bg_lab = np.array([100.0, 0.0, 0.0]) if has_outer_alpha else np.median(fg_labs, axis=0)
    ys, xs = np.mgrid[0:h, 0:w]
    center_prior = np.clip(
        1.0 - 0.65 * (np.abs(xs / max(1, w - 1) - 0.5) + np.abs(ys / max(1, h - 1) - 0.5)),
        0.0,
        1.0,
    )
    bg_dist_fg = np.minimum(1.0, delta_e2000_matrix(fg_labs, bg_lab[None, :])[:, 0] / 38.0)
    bg_dist = np.zeros((h, w), dtype=np.float64)
    bg_dist[mask] = bg_dist_fg
    raw_sal = np.where(mask, (0.52 * bg_dist + 0.48 * edge_strength) * center_prior, 0.0)
    saliency = raw_sal / max(1e-6, float(raw_sal.max()))
    protection = np.clip(0.5 * edge_strength + 0.5 * saliency, 0.0, 1.0)

    # 人脸五官优先级注入：仅在眼睛/眉/唇核心格适度提权并保留最多 2 个核心五官色，避免高格数偏移整图肤色/背景
    pm_clipped = None
    if priority_map is not None and priority_map.shape == (h, w):
        pm_clipped = np.clip(priority_map.astype(np.float64), 0.0, 1.0)
        protection = np.maximum(protection, pm_clipped)

    lum_fg = grid_rgb[:, :, 0] * 0.299 + grid_rgb[:, :, 1] * 0.587 + grid_rgb[:, :, 2] * 0.114
    extreme_face = mask & ((lum_fg <= 48.0) | (lum_fg >= 242.0))
    protection[extreme_face] = np.maximum(protection[extreme_face], 0.72)

    weights = 1.0 + 1.8 * edge_strength[mask] + 0.9 * saliency[mask]
    if pm_clipped is not None:
        pm_fg_vals = pm_clipped[mask]
        weights = weights + np.where(pm_fg_vals >= 0.80, 2.0 * pm_fg_vals, 0.0)

    pal_euc = np.linalg.norm(fg_labs[:, None, :] - pal_lab[None, :, :], axis=2)
    nearest_pal_fg = np.argmin(pal_euc, axis=1)
    pal_counts = np.bincount(nearest_pal_fg, minlength=len(pal))
    if pm_clipped is not None:
        pm_fg_vals = pm_clipped[mask]
        hi_face_fg = np.where(pm_fg_vals >= 0.85)[0]
        if len(hi_face_fg) > 0:
            face_scores: dict[int, float] = {}
            for fi in hi_face_fg:
                p_idx = int(nearest_pal_fg[fi])
                face_scores[p_idx] = face_scores.get(p_idx, 0.0) + float(pm_fg_vals[fi])
            face_cap = min(2, max(1, max_colors // 12))
            for p_idx, _ in sorted(face_scores.items(), key=lambda kv: -kv[1])[:face_cap]:
                protected_codes.add(pal[p_idx]["code"])

    lock_cands = []
    for p_idx, entry in enumerate(pal):
        ratio = pal_counts[p_idx] / max(1, n_fg)
        rp, gp, bp = map(int, entry["rgb"])
        is_neutral = (max(rp, gp, bp) <= 28 or min(rp, gp, bp) >= 235) and ratio >= 0.001
        is_accent = (max(rp, gp, bp) - min(rp, gp, bp) >= 135) and ratio >= 0.004
        is_prot = entry["code"] in protected_codes
        if is_prot or is_neutral or is_accent:
            lock_cands.append(((100000 if is_prot else 0) + pal_counts[p_idx], p_idx))
    lock_cands.sort(reverse=True)
    locked_indices = [idx for _, idx in lock_cands[:max_colors]]

    rng = np.random.default_rng(seed)
    centers = [fg_labs[int(rng.integers(0, n_fg))].copy()]
    while len(centers) < max_colors:
        c_arr = np.asarray(centers)
        d2 = np.min(np.sum((fg_labs[:, None, :] - c_arr[None, :, :]) ** 2, axis=2), axis=1)
        wd2 = d2 * weights
        tot = float(wd2.sum())
        picked = int(rng.integers(0, n_fg)) if tot <= 0 else int(rng.choice(n_fg, p=wd2 / tot))
        centers.append(fg_labs[picked].copy())
    centers = np.asarray(centers, dtype=np.float64)
    for _ in range(18):
        assign = np.argmin(np.sum((fg_labs[:, None, :] - centers[None, :, :]) ** 2, axis=2), axis=1)
        for ci in range(max_colors):
            sel = assign == ci
            if sel.any():
                w_sel = weights[sel][:, None]
                centers[ci] = np.sum(fg_labs[sel] * w_sel, axis=0) / float(w_sel.sum())

    de_c2p = delta_e2000_matrix(centers, pal_lab)
    mapped_pairs = sorted(
        [(float(de_c2p[ci, np.argmin(de_c2p[ci])]), int(np.argmin(de_c2p[ci]))) for ci in range(max_colors)],
        key=lambda x: x[0],
    )
    active_pal_indices = list(locked_indices)
    used_set = set(active_pal_indices)
    for _, p_idx in mapped_pairs:
        if p_idx not in used_set:
            active_pal_indices.append(p_idx)
            used_set.add(p_idx)
        if len(active_pal_indices) >= max_colors:
            break
    while len(active_pal_indices) < max_colors:
        sub_labs = pal_lab[active_pal_indices]
        cur_err = np.min(np.linalg.norm(fg_labs[:, None, :] - sub_labs[None, :, :], axis=2), axis=1) * weights
        added = False
        for s_i in np.argsort(-cur_err):
            cand_p = int(np.argmin(delta_e2000_matrix(fg_labs[s_i : s_i + 1], pal_lab)[0]))
            if cand_p not in used_set:
                active_pal_indices.append(cand_p)
                used_set.add(cand_p)
                added = True
                break
        if not added:
            break

    from .pixel_cel import oklab_palette_penalties

    active_pal_indices = active_pal_indices[:max_colors]
    active_labs = pal_lab[active_pal_indices]
    active_sub_pal = [pal[i] for i in active_pal_indices]
    pen_fg, _ = oklab_palette_penalties(grid_rgb[mask], active_sub_pal, hi_l=0.84)
    de_grid_fg = delta_e2000_matrix(fg_labs, active_labs) + pen_fg
    de_act_pair = pal_de_mat[np.ix_(active_pal_indices, active_pal_indices)]

    fg_pos = np.argwhere(mask)
    local_idx = np.full((h, w), -1, dtype=np.int32)
    fg_lookup = np.full((h, w), -1, dtype=np.int32)
    init_best = np.argmin(de_grid_fg, axis=1)
    for fi, (r, c) in enumerate(fg_pos):
        local_idx[r, c] = int(init_best[fi])
        fg_lookup[r, c] = fi

    spatial_weight = 0.030
    for _ in range(2):
        changed = 0
        next_idx = local_idx.copy()
        for r, c in fg_pos:
            fi = fg_lookup[r, c]
            nbrs = [
                int(local_idx[r + dr, c + dc])
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1))
                if 0 <= r + dr < h and 0 <= c + dc < w and local_idx[r + dr, c + dc] >= 0
            ]
            if not nbrs:
                continue
            cands = set(nbrs) | {int(local_idx[r, c]), int(init_best[fi])}
            f_scale = 1.0 + 0.4 * float(protection[r, c])
            best_c, best_cost = int(local_idx[r, c]), 1e18
            for ci in cands:
                fid = float(de_grid_fg[fi, ci]) * f_scale
                smo = sum(float(de_act_pair[ci, n]) for n in nbrs if n != ci) / len(nbrs)
                tot_c = fid + spatial_weight * smo
                if tot_c < best_cost:
                    best_cost, best_c = tot_c, ci
            if best_c != local_idx[r, c]:
                next_idx[r, c] = best_c
                changed += 1
        local_idx = next_idx
        if changed == 0:
            break

    counts_local = Counter(int(local_idx[r, c]) for r, c in fg_pos)
    cleaned = local_idx.copy()
    for r, c in fg_pos:
        cur = int(local_idx[r, c])
        if counts_local[cur] <= 1 or protection[r, c] > 0.55:
            continue
        nbrs = [
            int(local_idx[r + dr, c + dc])
            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1))
            if 0 <= r + dr < h and 0 <= c + dc < w and local_idx[r + dr, c + dc] >= 0
        ]
        if len(nbrs) >= 2 and all(n != cur for n in nbrs):
            dom_c, dom_n = Counter(nbrs).most_common(1)[0]
            if dom_n >= (len(nbrs) + 1) // 2 and float(de_grid_fg[fg_lookup[r, c], dom_c]) < 8.0:
                cleaned[r, c] = dom_c
                counts_local[cur] -= 1
                counts_local[dom_c] += 1
    local_idx = cleaned

    visited = np.zeros((h, w), dtype=bool)
    cleaned2 = local_idx.copy()
    for r, c in fg_pos:
        if visited[r, c]:
            continue
        col = int(local_idx[r, c])
        comp = []
        q = deque([(r, c)])
        visited[r, c] = True
        while q:
            cr, cc = q.popleft()
            comp.append((cr, cc))
            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                nr, nc = cr + dr, cc + dc
                if 0 <= nr < h and 0 <= nc < w and not visited[nr, nc] and local_idx[nr, nc] == col:
                    visited[nr, nc] = True
                    q.append((nr, nc))
        if len(comp) > 4 or counts_local[col] <= len(comp):
            continue
        if any(protection[cr, cc] > 0.55 for cr, cc in comp):
            continue
        bnd = Counter()
        bnd_tot = 0
        for cr, cc in comp:
            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                nr, nc = cr + dr, cc + dc
                if 0 <= nr < h and 0 <= nc < w and local_idx[nr, nc] >= 0 and local_idx[nr, nc] != col:
                    bnd[int(local_idx[nr, nc])] += 1
                    bnd_tot += 1
        if bnd_tot > 0:
            dom_c, dom_n = bnd.most_common(1)[0]
            if dom_n >= (bnd_tot + 1) // 2 and all(float(de_grid_fg[fg_lookup[cr, cc], dom_c]) < 6.0 for cr, cc in comp):
                for cr, cc in comp:
                    cleaned2[cr, cc] = dom_c
                counts_local[col] -= len(comp)
                counts_local[dom_c] += len(comp)
    local_idx = cleaned2

    global_grid = np.zeros((h, w), dtype=np.int32)
    for r, c in fg_pos:
        global_grid[r, c] = active_pal_indices[int(local_idx[r, c])]
    global_grid = _refill_palette_to_exact_count(
        global_grid, grid_rgb, mask, pal, pal_lab, max_colors, protect_map=protection
    )
    return global_grid, protected_codes


def keep_exact_color_count_reduce(
    idx_grid: np.ndarray,
    mask: np.ndarray,
    pal: list,
    pal_lab: np.ndarray,
    target_colors: int,
    protected_codes: set[str],
    pal_de_mat: np.ndarray | None = None,
    priority_map: np.ndarray | None = None,
) -> np.ndarray:
    """轻微孤点清洗（不抹掉独色亮点与高优先级五官）后按感知代价精确归并到 target_colors 种。"""
    if pal_de_mat is None:
        pal_de_mat = delta_e2000_matrix(pal_lab, pal_lab)
    h, w = idx_grid.shape
    out = idx_grid.copy()
    has_prio = priority_map is not None and priority_map.shape == (h, w)
    pm_mask = (
        np.where(priority_map[mask] >= 0.80, np.clip(priority_map[mask].astype(np.float64), 0.0, 1.0), 0.0)
        if has_prio
        else None
    )

    counts = Counter(int(x) for x in out[mask])
    for r in range(h):
        for c in range(w):
            if not mask[r, c]:
                continue
            if has_prio and float(priority_map[r, c]) >= 0.50:
                continue
            col = int(out[r, c])
            if counts[col] <= 2 or pal[col]["code"] in protected_codes:
                continue
            c_rgb = np.asarray(pal[col]["rgb"], dtype=int)
            if int(c_rgb.max() - c_rgb.min()) > 65:
                continue
            nbrs = []
            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                nr, nc = r + dr, c + dc
                if 0 <= nr < h and 0 <= nc < w and mask[nr, nc]:
                    nbrs.append(int(out[nr, nc]))
            if nbrs and all(n != col for n in nbrs):
                dom_n, dom_cnt = Counter(nbrs).most_common(1)[0]
                if dom_cnt >= 3 and int(c_rgb.max() - c_rgb.min()) <= 28 and float(pal_de_mat[col, dom_n]) < 6.0:
                    out[r, c] = dom_n
                    counts[col] -= 1
                    counts[dom_n] += 1

    while True:
        counts = Counter(int(x) for x in out[mask])
        if len(counts) <= target_colors:
            break
        p_sum = (
            np.bincount(out[mask], weights=pm_mask, minlength=len(pal))
            if pm_mask is not None
            else None
        )
        present = list(counts.keys())
        best_pair = None
        best_cost = 1e18
        for src in present:
            if pal[src]["code"] in protected_codes:
                continue
            eff_w = counts[src] + (6.0 * float(p_sum[src]) if p_sum is not None else 0.0)
            for dst in present:
                if dst == src:
                    continue
                de = float(pal_de_mat[src, dst])
                cost = eff_w * (de ** 1.4)
                if cost < best_cost:
                    best_cost = cost
                    best_pair = (src, dst)
        if best_pair is None:
            for src in present:
                eff_w = counts[src] + (6.0 * float(p_sum[src]) if p_sum is not None else 0.0)
                for dst in present:
                    if dst == src:
                        continue
                    de = float(pal_de_mat[src, dst])
                    cost = eff_w * (de ** 1.4)
                    if cost < best_cost:
                        best_cost = cost
                        best_pair = (src, dst)
        if best_pair is None:
            break
        src, dst = best_pair
        out[(out == src) & mask] = dst

    return out


def render_baked_flat_melt_preview(
    idx_grid: np.ndarray,
    mask: np.ndarray,
    pal: list,
    out_path,
    cell_px: int = 18,
    seed: int = 42,
) -> None:
    """Vectorized physical melted-bead preview renderer (Squircle fusion + parchment sheen)."""
    rng = np.random.default_rng(seed)
    h, w = idx_grid.shape
    pad = max(44, int(round(min(h, w) * cell_px * 0.14)))
    gh_px = h * cell_px
    gw_px = w * cell_px
    cw = gw_px + 2 * pad
    ch = gh_px + 2 * pad

    yy, xx = np.mgrid[0:ch, 0:cw].astype(np.float32)
    vign = 1.0 - 0.085 * (((xx - cw * 0.5) / (cw * 0.5)) ** 2 + ((yy - ch * 0.5) / (ch * 0.5)) ** 2)
    grain = gaussian_filter(rng.normal(0.0, 2.0, (ch, cw)).astype(np.float32), sigma=0.75)
    bg_base = np.stack([232.0 * vign + grain, 225.0 * vign + grain * 0.96, 216.0 * vign + grain * 0.92], axis=2)

    piece_mask = np.zeros((ch, cw), dtype=bool)
    color_img = np.zeros((ch, cw, 3), dtype=np.float32)
    height_map = np.zeros((ch, cw), dtype=np.float32)
    seam_shadow = np.zeros((ch, cw), dtype=np.float32)
    pinhole_map = np.zeros((ch, cw), dtype=np.float32)

    if mask.any():
        has_top = np.zeros((h, w), dtype=bool)
        has_bot = np.zeros((h, w), dtype=bool)
        has_left = np.zeros((h, w), dtype=bool)
        has_right = np.zeros((h, w), dtype=bool)
        has_top[1:, :] = mask[:-1, :]
        has_bot[:-1, :] = mask[1:, :]
        has_left[:, 1:] = mask[:, :-1]
        has_right[:, :-1] = mask[:, 1:]
        adj_count = has_top.astype(np.int8) + has_bot.astype(np.int8) + has_left.astype(np.int8) + has_right.astype(np.int8)

        diff_top = np.full((h, w), 0.14, dtype=np.float32)
        diff_bot = np.full((h, w), 0.14, dtype=np.float32)
        diff_left = np.full((h, w), 0.14, dtype=np.float32)
        diff_right = np.full((h, w), 0.14, dtype=np.float32)
        diff_top[1:, :] = np.where(mask[:-1, :] & (idx_grid[:-1, :] != idx_grid[1:, :]), 1.0, 0.14)
        diff_bot[:-1, :] = np.where(mask[1:, :] & (idx_grid[1:, :] != idx_grid[:-1, :]), 1.0, 0.14)
        diff_left[:, 1:] = np.where(mask[:, :-1] & (idx_grid[:, :-1] != idx_grid[:, 1:]), 1.0, 0.14)
        diff_right[:, :-1] = np.where(mask[:, 1:] & (idx_grid[:, 1:] != idx_grid[:, :-1]), 1.0, 0.14)

        dx_j = rng.uniform(-0.36, 0.36, (h, w)).astype(np.float32)
        dy_j = rng.uniform(-0.36, 0.36, (h, w)).astype(np.float32)
        hole_choices = np.array([0.0] * 10 + [0.13, 0.17], dtype=np.float32)
        hole_r = rng.choice(hole_choices, size=(h, w))

        pal_rgb = np.array([e["rgb"] for e in pal], dtype=np.float32)
        cell_cols = np.clip(pal_rgb[idx_grid] + rng.uniform(-1.5, 1.5, (h, w, 3)).astype(np.float32), 0.0, 255.0)

        half = cell_px * 0.5
        def up(arr: np.ndarray) -> np.ndarray:
            return np.repeat(np.repeat(arr, cell_px, axis=0), cell_px, axis=1)

        m_up = up(mask)
        adj_up = up(adj_count)
        r_idx = np.repeat(np.arange(h, dtype=np.float32), cell_px)[:, None]
        c_idx = np.repeat(np.arange(w, dtype=np.float32), cell_px)[None, :]
        ly_sub = (np.arange(gh_px, dtype=np.float32) % cell_px)[:, None]
        lx_sub = (np.arange(gw_px, dtype=np.float32) % cell_px)[None, :]

        ny = (ly_sub - (half + up(dy_j))) / half
        nx = (lx_sub - (half + up(dx_j))) / half
        nx_w = nx + 0.045 * np.sin(ny * 3.2 + c_idx * 1.3)
        ny_w = ny + 0.045 * np.cos(nx_w * 3.2 + r_idx * 1.7)

        abs_nx = np.abs(nx_w)
        abs_ny = np.abs(ny_w)
        box_d = np.maximum(abs_nx, abs_ny)
        squircle_d = np.cbrt(abs_nx * abs_nx * abs_nx + abs_ny * abs_ny * abs_ny)

        dist_sq = np.where(adj_up == 4, 0.85 * box_d + 0.15 * squircle_d, np.where(adj_up >= 2, 0.45 * box_d + 0.55 * squircle_d, squircle_d))
        inside = m_up & np.where(adj_up == 4, box_d <= 1.08, np.where(adj_up >= 2, dist_sq <= 1.03, dist_sq <= 0.99))

        seam_dir = np.where(
            abs_ny >= abs_nx,
            np.where(ny_w < 0, up(diff_top), up(diff_bot)),
            np.where(nx_w < 0, up(diff_left), up(diff_right)),
        )
        d2 = dist_sq * dist_sq
        dome = np.clip(1.0 - 0.095 * (d2 * dist_sq * np.sqrt(dist_sq)) * (0.4 + 0.6 * seam_dir), 0.50, 1.0)
        groove = np.clip((dist_sq - 0.87) / 0.19, 0.0, 1.0) * seam_dir

        hr_up = up(hole_r)
        pin_raw = np.where(hr_up > 0.0, np.clip(1.0 - np.hypot(nx_w, ny_w) / np.maximum(hr_up, 1e-4), 0.0, 1.0), 0.0)
        pin = pin_raw * np.sqrt(pin_raw)

        p_sl = (slice(pad, pad + gh_px), slice(pad, pad + gw_px))
        piece_mask[p_sl] = inside
        color_img[p_sl] = np.where(inside[:, :, None], up(cell_cols), 0.0)
        height_map[p_sl] = np.where(inside, dome, 0.0)
        seam_shadow[p_sl] = np.where(inside, groove, 0.0)
        pinhole_map[p_sl] = np.where(inside, pin, 0.0)

    piece_f = piece_mask.astype(np.float32)
    alpha = np.clip((gaussian_filter(piece_f, sigma=0.65) - 0.15) / 0.68, 0.0, 1.0)

    melted_color = np.zeros_like(color_img)
    w_denom = gaussian_filter(piece_f, sigma=0.60) + 1e-6
    for ch_i in range(3):
        melted_color[:, :, ch_i] = gaussian_filter(color_img[:, :, ch_i] * piece_f, sigma=0.60) / w_denom
    color_img = np.where(piece_mask[:, :, None], 0.56 * color_img + 0.44 * melted_color, color_img)

    gy, gx = np.gradient(gaussian_filter(height_map, sigma=0.95))
    nz = 0.28
    norm = np.sqrt(gx * gx + gy * gy + nz * nz) + 1e-6
    diffuse = (-(gx * -0.45 + gy * -0.58) + nz * 0.68) / norm
    diffuse = 0.95 + 0.11 * np.clip(diffuse, -0.5, 1.0)
    iron_tex = gaussian_filter(rng.normal(0.0, 1.2, (ch, cw)).astype(np.float32), sigma=1.2)
    sheen_band = np.clip(1.0 - np.abs(((xx - cw * 0.35) / cw) + ((yy - ch * 0.32) / ch)) * 2.4, 0.0, 1.0) * 6.5
    spec = np.clip((diffuse - 1.005) * 4.5, 0.0, 1.0) * 10.0 + sheen_band

    shaded = color_img * diffuse[:, :, None] + spec[:, :, None] + iron_tex[:, :, None]
    shaded = np.clip(shaded * (1.0 - 0.045 * seam_shadow[:, :, None]) * (1.0 - 0.12 * pinhole_map[:, :, None]), 0.0, 255.0)

    shadow_alpha = gaussian_filter(piece_f, sigma=cell_px * 0.30)
    off_y, off_x = max(3, cell_px // 4), max(2, cell_px // 5)
    shifted = np.zeros_like(shadow_alpha)
    shifted[off_y:, off_x:] = shadow_alpha[:-off_y, :-off_x]
    ao_shadow = np.clip(shifted * 0.34 + shadow_alpha * 0.18, 0.0, 0.52) * (1.0 - alpha)
    bg_lit = bg_base * (1.0 - ao_shadow[:, :, None])

    comp = shaded * alpha[:, :, None] + bg_lit * (1.0 - alpha[:, :, None])
    out_u8 = np.clip(np.round(comp), 0, 255).astype(np.uint8)
    Image.fromarray(out_u8, "RGB").save(out_path, format="JPEG", quality=95)

