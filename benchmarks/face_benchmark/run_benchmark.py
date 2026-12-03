# -*- coding: utf-8 -*-
"""
脸部五官处理算法量化基准：合成人脸（带精确 ground-truth 关键点）+ 多档格数新旧对照。

对比维度：
  baseline  : convert_image(use_face_landmarks=False)  —— 旧「暗斑猜眼 + 圆眼抗锯齿」启发式
  face_lm   : convert_image(use_face_landmarks=True)   —— 真实人脸关键点引导 + 五官优先级保护

量化指标（每张合成脸）：
  eye_pres    : 双眼位置出现「深色豆」的比例
  catchlight  : 高分辨率下眼内出现「白高光豆」的比例
  brow_pres   : 眉弓位置出现「深色豆」的比例
  mouth_pres  : 唇部位置出现「红润豆」的比例
  face_dE     : 脸部区域拼豆图 vs 原图的平均 CIEDE2000 色差（越低越好）
  ms_per_img  : 单张转换耗时（毫秒）
"""

from __future__ import annotations

import json
import os
import sys
import time

import numpy as np
from PIL import Image
from skimage import color as skcolor

_HERE = os.path.dirname(os.path.abspath(__file__))
_PROJ = os.path.abspath(os.path.join(_HERE, "..", ".."))
sys.path.insert(0, os.path.join(_PROJ, "web-studio"))

from synthetic_faces import build_benchmark_set  # noqa: E402
from pindou_core.palette import get_palette_maps  # noqa: E402
from pindou_core.pipeline import convert_image  # noqa: E402

_FULL_PAL, _CODE_TO_ENTRY, _CODE_TO_IDX, _PAL_LAB, _ = get_palette_maps()
_CODE_LUM = {}
for _e in _FULL_PAL:
    _r, _g, _b = _e["rgb"]
    _CODE_LUM[_e["code"]] = 0.299 * _r + 0.587 * _g + 0.114 * _b


def _fit_to_grid(pt_xy, sw, sh, tw, th, scale=8):
    """复刻 ImageOps.fit（cover + 居中裁切 + 缩放）把原图坐标映射到网格坐标 (row, col)。"""
    cw, ch = tw * scale, th * scale
    s = min(cw / max(1.0, sw), ch / max(1.0, sh))
    ox, oy = (cw - sw * s) / 2.0, (ch - sh * s) / 2.0
    return (pt_xy[1] * s + oy) / scale, (pt_xy[0] * s + ox) / scale


def _cell_code(grid, r, c):
    if 0 <= r < len(grid) and 0 <= c < len(grid[0]):
        return grid[r][c]
    return None


def _is_dark(code):
    return code is not None and _CODE_LUM.get(code, 255.0) < 85.0


def _is_white(code):
    if code is None:
        return False
    e = _CODE_TO_ENTRY.get(code)
    return e is not None and min(e["rgb"]) >= 220


def _is_reddish(code):
    if code is None:
        return False
    e = _CODE_TO_ENTRY.get(code)
    if e is None:
        return False
    r, g, b = e["rgb"]
    lum = 0.299 * r + 0.587 * g + 0.114 * b
    return r > g + 18 and r > b + 18 and 50.0 < lum < 210.0


def _near(grid, r, c, pred, radius=1):
    for dr in range(-radius, radius + 1):
        for dc in range(-radius, radius + 1):
            if pred(_cell_code(grid, r + dr, c + dc)):
                return True
    return False


def _render_grid(grid, cell_px=10):
    h, w = len(grid), len(grid[0])
    img = np.zeros((h * cell_px, w * cell_px, 3), dtype=np.uint8)
    for r in range(h):
        for c in range(w):
            code = grid[r][c]
            rgb = _CODE_TO_ENTRY[code]["rgb"] if code else (230, 230, 230)
            img[r * cell_px : (r + 1) * cell_px, c * cell_px : (c + 1) * cell_px] = rgb
    return img


def evaluate_face(res, face, tw, th):
    grid = res["grid"]
    lm = face.landmarks
    sw = sh = face.native

    le_r, le_c = _fit_to_grid(lm["le"], sw, sh, tw, th)
    re_r, re_c = _fit_to_grid(lm["re"], sw, sh, tw, th)
    eye_sep_cells = abs(le_c - re_c)

    eye_pres = 0
    for (r, c) in ((int(round(le_r)), int(round(le_c))), (int(round(re_r)), int(round(re_c)))):
        if _near(grid, r, c, _is_dark):
            eye_pres += 1
    eye_pres /= 2.0

    # 高光只在眼睛 >= 3 格时才有意义
    catch = None
    if eye_sep_cells >= 3.0:
        catch = 0
        for (r, c) in ((int(round(le_r)), int(round(le_c))), (int(round(re_r)), int(round(re_c)))):
            if _near(grid, r - 1, c - 1, _is_white):
                catch += 1
        catch /= 2.0

    brow_pres = 0
    for k in ("brow_le", "brow_re"):
        br, bc = _fit_to_grid(lm[k], sw, sh, tw, th)
        if _near(grid, int(round(br)), int(round(bc)), _is_dark):
            brow_pres += 1
    brow_pres /= 2.0

    mx = (lm["lmouth"][0] + lm["rmouth"][0]) / 2.0
    my = (lm["lmouth"][1] + lm["rmouth"][1]) / 2.0
    mr, mc = _fit_to_grid((mx, my), sw, sh, tw, th)
    mouth_pres = 1.0 if _near(grid, int(round(mr)), int(round(mc)), _is_reddish) else 0.0

    # 脸部区域色差：拼豆图放大到原图尺寸后，取人脸椭圆区域平均 CIEDE2000
    render = _render_grid(grid, cell_px=1).astype(np.float64) / 255.0
    # 放大到原图尺寸
    up = np.array(Image.fromarray(_render_grid(grid, cell_px=1), "RGB").resize((sw, sh), Image.Resampling.NEAREST)).astype(np.float64) / 255.0
    orig = face.image.astype(np.float64) / 255.0
    # 人脸椭圆掩膜
    yy, xx = np.mgrid[0:sh, 0:sw].astype(np.float32)
    cx, cy = sw / 2.0, sh * 0.52
    fmask = (((xx - cx) / (sw * 0.30)) ** 2 + ((yy - cy) / (sh * 0.38)) ** 2) <= 1.0
    dE = float(np.mean(np.sqrt(np.sum((skcolor.rgb2lab(orig) - skcolor.rgb2lab(up)) ** 2, axis=2))[fmask]))

    return {
        "eye_pres": eye_pres,
        "catchlight": catch,
        "brow_pres": brow_pres,
        "mouth_pres": mouth_pres,
        "face_dE": dE,
    }


def run(grid_sizes=((36, 48), (52, 52), (72, 72), (96, 96)), out_dir=None):
    faces = build_benchmark_set()
    out_dir = out_dir or os.path.join(_HERE, "out")
    os.makedirs(out_dir, exist_ok=True)

    results = {"samples": len(faces), "grid_sizes": [], "rows": []}
    for (tw, th) in grid_sizes:
        agg = {"baseline": {k: [] for k in ("eye_pres", "catchlight", "brow_pres", "mouth_pres", "face_dE", "ms")},
               "face_lm": {k: [] for k in ("eye_pres", "catchlight", "brow_pres", "mouth_pres", "face_dE", "ms")}}
        for fi, face in enumerate(faces):
            img = Image.fromarray(face.image, "RGB")
            for variant in ("baseline", "face_lm"):
                use_lm = variant == "face_lm"
                t0 = time.perf_counter()
                res = convert_image(img, mode="photo_fusion", target_w=tw, target_h=th,
                                    max_colors=32, use_face_landmarks=use_lm)
                ms = (time.perf_counter() - t0) * 1000.0
                m = evaluate_face(res, face, tw, th)
                m["ms"] = ms
                for k, v in m.items():
                    if k != "catchlight" or v is not None:
                        agg[variant][k].append(v)
            # 保存首个人脸的新旧对照图（用于人工复核）
            if fi == 0:
                img_b = Image.fromarray(_render_grid(convert_image(img, mode="photo_fusion", target_w=tw, target_h=th, max_colors=32, use_face_landmarks=False)["grid"], cell_px=8), "RGB")
                img_n = Image.fromarray(_render_grid(convert_image(img, mode="photo_fusion", target_w=tw, target_h=th, max_colors=32, use_face_landmarks=True)["grid"], cell_px=8), "RGB")
                Image.fromarray(np.hstack([np.array(img_b), 255 * np.ones((img_b.height, 4, 3), dtype=np.uint8), np.array(img_n)]), "RGB").save(
                    os.path.join(out_dir, f"compare_{tw}x{th}.png"))

        row = {"tw": tw, "th": th}
        for variant in ("baseline", "face_lm"):
            for k in ("eye_pres", "brow_pres", "mouth_pres", "face_dE", "ms"):
                vals = agg[variant][k]
                row[f"{variant}_{k}"] = round(float(np.mean(vals)), 4) if vals else None
            catch_vals = [v for v in agg[variant]["catchlight"] if v is not None]
            row[f"{variant}_catchlight"] = round(float(np.mean(catch_vals)), 4) if catch_vals else None
        results["rows"].append(row)
        results["grid_sizes"].append([tw, th])

    with open(os.path.join(out_dir, "results.json"), "w", encoding="utf-8") as f:
        json.dump(results, f, ensure_ascii=False, indent=2)
    return results, out_dir


def _fmt_table(results):
    rows = results["rows"]
    keys = ["eye_pres", "catchlight", "brow_pres", "mouth_pres", "face_dE", "ms"]
    header = ["网格", "算法", "眼保持", "高光", "眉保持", "嘴保持", "脸ΔE", "ms/张"]
    lines = [header]
    for r in rows:
        for variant, tag in (("baseline", "旧·猜眼"), ("face_lm", "新·关键点")):
            lines.append([
                f"{r['tw']}×{r['th']}", tag,
                f"{r[f'{variant}_eye_pres']*100:.1f}%" if r[f'{variant}_eye_pres'] is not None else "-",
                f"{r[f'{variant}_catchlight']*100:.1f}%" if r[f'{variant}_catchlight'] is not None else "-",
                f"{r[f'{variant}_brow_pres']*100:.1f}%" if r[f'{variant}_brow_pres'] is not None else "-",
                f"{r[f'{variant}_mouth_pres']*100:.1f}%" if r[f'{variant}_mouth_pres'] is not None else "-",
                f"{r[f'{variant}_face_dE']:.2f}",
                f"{r[f'{variant}_ms']:.0f}",
            ])
    return lines


if __name__ == "__main__":
    results, out_dir = run()
    print("=" * 100)
    print(f"合成人脸基准集规模：{results['samples']} 张（覆盖姿态/光照/遮挡/分辨率/肤色差异）")
    print("=" * 100)
    header = ["网格", "算法", "眼保持", "高光", "眉保持", "嘴保持", "脸ΔE", "ms/张"]
    print(" | ".join(f"{h:>10}" for h in header))
    for r in results["rows"]:
        for variant, tag in (("baseline", "旧·猜眼"), ("face_lm", "新·关键点")):
            vals = [f"{r['tw']}×{r['th']}", tag]
            for k in ("eye_pres", "catchlight", "brow_pres", "mouth_pres"):
                v = r[f"{variant}_{k}"]
                vals.append(f"{v*100:.1f}%" if v is not None else "-")
            vals.append(f"{r[f'{variant}_face_dE']:.2f}")
            vals.append(f"{r[f'{variant}_ms']:.0f}")
            print(" | ".join(f"{x:>10}" for x in vals))
    print("=" * 100)
    print(f"结果已写入：{out_dir}")
