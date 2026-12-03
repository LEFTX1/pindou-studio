# -*- coding: utf-8 -*-
"""
Sprite backdrop purification & OKLab flat-zone consolidation:
Removes solid backdrops, dual-tone fake PNG checkerboards, enclosed holes,
smooth studio vignette gradients, 1px anti-aliased fringe halos, and 1-2px debris.
"""

from __future__ import annotations

from collections import Counter, deque
import numpy as np

from .pixel_cel import rgb_to_oklab_planes


def strip_ai_backdrop_and_halo(cell_rgb: np.ndarray, mask: np.ndarray) -> np.ndarray:
    """Purify sampled native sprite grid by stripping backdrop modes, vignette gradients, halos, and specks."""
    gh, gw = mask.shape
    out_mask = mask.copy()
    border_coords: list[tuple[int, int]] = []
    for rr in range(gh):
        for cc in (0, gw - 1):
            if out_mask[rr, cc]:
                border_coords.append((rr, cc))
    for cc in range(1, gw - 1):
        for rr in (0, gh - 1):
            if out_mask[rr, cc]:
                border_coords.append((rr, cc))
    if not border_coords:
        return out_mask

    def _cluster_mode_rgb(cols: np.ndarray) -> np.ndarray:
        """Pick actual border mode/medoid RGB (avoids 50/50 checkerboard average bug)."""
        q = cols.astype(np.int32) // 8
        keys = q[:, 0] * 1024 + q[:, 1] * 32 + q[:, 2]
        top_key = Counter(int(k) for k in keys).most_common(1)[0][0]
        return np.median(cols[keys == top_key], axis=0)

    border_cols = np.array([cell_rgb[r, c] for r, c in border_coords], dtype=np.float32)
    bg1 = _cluster_mode_rgb(border_cols)
    bg1_ch = float(bg1.max() - bg1.min())
    bg1_lum = float(0.299 * bg1[0] + 0.587 * bg1[1] + 0.114 * bg1[2])

    bg2: np.ndarray | None = None
    if bg1_ch <= 26.0 and bg1_lum >= 158.0:
        d1 = np.linalg.norm(border_cols - bg1, axis=1)
        ch_b = border_cols.max(axis=1) - border_cols.min(axis=1)
        lum_b = 0.299 * border_cols[:, 0] + 0.587 * border_cols[:, 1] + 0.114 * border_cols[:, 2]
        outliers = border_cols[(d1 >= 18.0) & (ch_b <= 26.0) & (lum_b >= 158.0)]
        if len(outliers) >= max(4, int(0.18 * len(border_cols))):
            cand2 = _cluster_mode_rgb(outliers)
            if float(np.linalg.norm(cand2 - bg1)) >= 18.0:
                bg2 = cand2

    base_tol = 34.0 if bg1_lum >= 195.0 else 23.0
    bg1_rb = float(bg1[0] - bg1[2])
    allow_vignette_grad = bg2 is None and bg1_ch <= 34.0 and 95.0 <= bg1_lum <= 198.0

    def matches_bg(col_u8: np.ndarray, tol: float | None = None) -> bool:
        eff_tol = base_tol if tol is None else tol
        cf = col_u8.astype(np.float32)
        d = float(np.linalg.norm(cf - bg1))
        if bg2 is not None:
            d = min(d, float(np.linalg.norm(cf - bg2)))
            return d <= min(eff_tol, 32.0)
        return d <= eff_tol

    def matches_vignette_cell(col_u8: np.ndarray) -> bool:
        if not allow_vignette_grad:
            return False
        cf = col_u8.astype(np.float32)
        ch = float(cf.max() - cf.min())
        if ch > 34.0:
            return False
        lum = float(0.299 * cf[0] + 0.587 * cf[1] + 0.114 * cf[2])
        if abs(lum - bg1_lum) > 40.0 or abs(float(cf[0] - cf[2]) - bg1_rb) > 18.0:
            return False
        return float(np.linalg.norm(cf - bg1)) <= 56.0

    visited = np.zeros((gh, gw), dtype=bool)
    q: deque[tuple[int, int]] = deque()
    for rr, cc in border_coords:
        if not visited[rr, cc] and (matches_bg(cell_rgb[rr, cc]) or matches_vignette_cell(cell_rgb[rr, cc])):
            visited[rr, cc] = True
            q.append((rr, cc))
    while q:
        rr, cc = q.popleft()
        cur_f = cell_rgb[rr, cc].astype(np.float32)
        out_mask[rr, cc] = False
        for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
            nr, nc = rr + dr, cc + dc
            if 0 <= nr < gh and 0 <= nc < gw and out_mask[nr, nc] and not visited[nr, nc]:
                nxt = cell_rgb[nr, nc]
                is_bg = matches_bg(nxt)
                if not is_bg and allow_vignette_grad and matches_vignette_cell(nxt):
                    if float(np.linalg.norm(nxt.astype(np.float32) - cur_f)) <= 10.5:
                        is_bg = True
                if is_bg:
                    visited[nr, nc] = True
                    q.append((nr, nc))

    # Strip enclosed checkerboard pockets safely (never removes solid interior white fur/glints)
    if bg2 is not None and out_mask.any():
        for rr in range(1, gh - 1):
            for cc in range(1, gw - 1):
                if out_mask[rr, cc] and matches_bg(cell_rgb[rr, cc], tol=20.0):
                    col_f = cell_rgb[rr, cc].astype(np.float32)
                    if float(col_f.max() - col_f.min()) <= 20.0:
                        adj_bg2 = any(
                            0 <= rr + dr < gh and 0 <= cc + dc < gw and out_mask[rr + dr, cc + dc]
                            and float(np.linalg.norm(cell_rgb[rr + dr, cc + dc].astype(np.float32) - col_f)) >= 16.0
                            and matches_bg(cell_rgb[rr + dr, cc + dc], tol=20.0)
                            for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1))
                        )
                        if adj_bg2:
                            hq: deque[tuple[int, int]] = deque([(rr, cc)])
                            h_vis = {(rr, cc)}
                            while hq:
                                hr, hc = hq.popleft()
                                out_mask[hr, hc] = False
                                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                                    nr, nc = hr + dr, hc + dc
                                    if 0 <= nr < gh and 0 <= nc < gw and (nr, nc) not in h_vis and out_mask[nr, nc]:
                                        if matches_bg(cell_rgb[nr, nc], tol=20.0):
                                            h_vis.add((nr, nc))
                                            hq.append((nr, nc))

    # Peel 1px anti-aliased light/neutral fringe halos hugging darker outline adjacent to removed background
    if bg1_ch <= 34.0 and bg1_lum >= 115.0 and out_mask.any():
        min_halo_lum = 178.0 if bg1_lum >= 165.0 else max(108.0, bg1_lum - 24.0)
        halo_strip: list[tuple[int, int]] = []
        for rr in range(gh):
            for cc in range(gw):
                if not out_mask[rr, cc]:
                    continue
                cf = cell_rgb[rr, cc].astype(np.float32)
                lum = float(0.299 * cf[0] + 0.587 * cf[1] + 0.114 * cf[2])
                ch = float(cf.max() - cf.min())
                if ch > 26.0 or lum < min_halo_lum or float(np.linalg.norm(cf - bg1)) > 88.0:
                    continue
                has_bg = False
                has_dark_edge = False
                same_bright_cnt = 0
                bg_nbrs: list[np.ndarray] = []
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = rr + dr, cc + dc
                    if nr < 0 or nr >= gh or nc < 0 or nc >= gw or not out_mask[nr, nc]:
                        has_bg = True
                        if 0 <= nr < gh and 0 <= nc < gw:
                            bg_nbrs.append(cell_rgb[nr, nc].astype(np.float32))
                    else:
                        nf = cell_rgb[nr, nc].astype(np.float32)
                        nlum = float(0.299 * nf[0] + 0.587 * nf[1] + 0.114 * nf[2])
                        nch = float(nf.max() - nf.min())
                        if nlum <= 120.0:
                            has_dark_edge = True
                        if nlum >= min_halo_lum and nch <= 26.0:
                            same_bright_cnt += 1
                if has_bg and has_dark_edge and same_bright_cnt <= 1:
                    if bg1_lum >= 165.0 or (bg_nbrs and float(np.linalg.norm(cf - np.mean(bg_nbrs, axis=0))) <= 32.0):
                        halo_strip.append((rr, cc))
        for rr, cc in halo_strip:
            out_mask[rr, cc] = False

    # Prune detached 1-2 cell floating specks outside the main silhouette (8-connected)
    if int(out_mask.sum()) >= 36:
        vis8 = np.zeros((gh, gw), dtype=bool)
        for rr in range(gh):
            for cc in range(gw):
                if not out_mask[rr, cc] or vis8[rr, cc]:
                    continue
                comp: list[tuple[int, int]] = []
                sq: deque[tuple[int, int]] = deque([(rr, cc)])
                vis8[rr, cc] = True
                while sq:
                    cr, cc2 = sq.popleft()
                    comp.append((cr, cc2))
                    for dr in (-1, 0, 1):
                        for dc in (-1, 0, 1):
                            if dr == 0 and dc == 0:
                                continue
                            nr, nc = cr + dr, cc2 + dc
                            if 0 <= nr < gh and 0 <= nc < gw and out_mask[nr, nc] and not vis8[nr, nc]:
                                vis8[nr, nc] = True
                                sq.append((nr, nc))
                if len(comp) <= 2:
                    for cr, cc2 in comp:
                        out_mask[cr, cc2] = False

    return out_mask


def consolidate_flat_ai_zones(
    cell_rgb: np.ndarray,
    mask: np.ndarray,
    edge_protect: np.ndarray,
) -> np.ndarray:
    """
    Merge mild within-region AI shading/JPEG jitter (<=0.025 step / <=0.036 span in OKLab)
    across non-protected interior cells so flat pixel fills quantize as unified solid bead planes.
    """
    out = cell_rgb.copy()
    gh, gw = mask.shape
    eligible = mask & (~edge_protect)
    if int(eligible.sum()) < 4:
        return out

    ok_l, ok_a, ok_b = rgb_to_oklab_planes(out)
    visited = np.zeros((gh, gw), dtype=bool)
    for sr in range(gh):
        for sc in range(gw):
            if not eligible[sr, sc] or visited[sr, sc]:
                continue
            seed_l, seed_a, seed_b = float(ok_l[sr, sc]), float(ok_a[sr, sc]), float(ok_b[sr, sc])
            visited[sr, sc] = True
            q: deque[tuple[int, int]] = deque([(sr, sc)])
            comp: list[tuple[int, int]] = []
            while q:
                rr, cc = q.popleft()
                comp.append((rr, cc))
                cl, ca, cb = float(ok_l[rr, cc]), float(ok_a[rr, cc]), float(ok_b[rr, cc])
                for dr, dc in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    nr, nc = rr + dr, cc + dc
                    if 0 <= nr < gh and 0 <= nc < gw and eligible[nr, nc] and not visited[nr, nc]:
                        nl, na, nb = float(ok_l[nr, nc]), float(ok_a[nr, nc]), float(ok_b[nr, nc])
                        step_d = ((nl - cl) ** 2 + (na - ca) ** 2 + (nb - cb) ** 2) ** 0.5
                        seed_d = ((nl - seed_l) ** 2 + (na - seed_a) ** 2 + (nb - seed_b) ** 2) ** 0.5
                        if step_d <= 0.025 and seed_d <= 0.036:
                            visited[nr, nc] = True
                            q.append((nr, nc))
            if len(comp) >= 2:
                cols = np.array([out[rr, cc] for rr, cc in comp], dtype=np.uint8)
                med = np.median(cols, axis=0).astype(np.uint8)
                for rr, cc in comp:
                    out[rr, cc] = med
    return out
