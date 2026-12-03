# -*- coding: utf-8 -*-
"""真实人脸验证：检测率 + 新旧算法并排对照图（用于定性复核与报告插图）。"""

from __future__ import annotations

import os
import sys

import numpy as np
from PIL import Image
from skimage import data as skdata

_HERE = os.path.dirname(os.path.abspath(__file__))
_PROJ = os.path.abspath(os.path.join(_HERE, "..", ".."))
sys.path.insert(0, os.path.join(_PROJ, "web-studio"))

from pindou_core.face_landmarks import detect_faces  # noqa: E402
from pindou_core.palette import get_palette_maps  # noqa: E402
from pindou_core.pipeline import convert_image  # noqa: E402
from run_benchmark import _fit_to_grid, _is_dark, _is_white, _is_reddish, _near  # noqa: E402

_FULL_PAL, _CODE_TO_ENTRY, _CODE_TO_IDX, _PAL_LAB, _ = get_palette_maps()


def _face_metrics(grid, face, tw, th, img_w, img_h):
    """用高分辨率 YuNet 自标注关键点作为 ground-truth，衡量拼豆图五官保持率。"""
    le_r, le_c = _fit_to_grid((face.le[0], face.le[1]), img_w, img_h, tw, th)
    re_r, re_c = _fit_to_grid((face.re[0], face.re[1]), img_w, img_h, tw, th)
    eye_sep = abs(le_c - re_c)

    eye = 0.0
    for (r, c) in ((int(round(le_r)), int(round(le_c))), (int(round(re_r)), int(round(re_c)))):
        eye += 1.0 if _near(grid, r, c, _is_dark) else 0.0
    eye /= 2.0

    catch = None
    if eye_sep >= 3.0:
        catch = 0.0
        for (r, c) in ((int(round(le_r)), int(round(le_c))), (int(round(re_r)), int(round(re_c)))):
            catch += 1.0 if _near(grid, r - 1, c - 1, _is_white) else 0.0
        catch /= 2.0

    brow = 0.0
    for k in ("brow_le", "brow_re"):
        br, bc = _fit_to_grid((getattr(face, k)[0], getattr(face, k)[1]), img_w, img_h, tw, th)
        brow += 1.0 if _near(grid, int(round(br)), int(round(bc)), _is_dark) else 0.0
    brow /= 2.0

    mx = (face.lmouth[0] + face.rmouth[0]) / 2.0
    my = (face.lmouth[1] + face.rmouth[1]) / 2.0
    mr, mc = _fit_to_grid((mx, my), img_w, img_h, tw, th)
    mouth = 1.0 if _near(grid, int(round(mr)), int(round(mc)), _is_reddish) else 0.0

    return {"eye": eye, "catchlight": catch, "brow": brow, "mouth": mouth}


def _render(grid, cell_px=6):
    h, w = len(grid), len(grid[0])
    img = np.zeros((h * cell_px, w * cell_px, 3), dtype=np.uint8)
    for r in range(h):
        for c in range(w):
            code = grid[r][c]
            img[r * cell_px:(r + 1) * cell_px, c * cell_px:(c + 1) * cell_px] = (
                _CODE_TO_ENTRY[code]["rgb"] if code else (232, 232, 232)
            )
    return img


def main():
    out_dir = os.path.join(_HERE, "out", "real")
    os.makedirs(out_dir, exist_ok=True)

    images = [("astronaut", Image.fromarray(skdata.astronaut(), "RGB"))]
    real_dir = os.path.join(_HERE, "real_faces")
    for f in sorted(os.listdir(real_dir)):
        if f.lower().endswith((".jpg", ".png", ".jpeg")):
            im = Image.open(os.path.join(real_dir, f)).convert("RGB")
            images.append((os.path.splitext(f)[0], im))

    report = []
    agg_base = {"eye": [], "catchlight": [], "brow": [], "mouth": []}
    agg_new = {"eye": [], "catchlight": [], "brow": [], "mouth": []}
    for name, img in images:
        rgb = np.array(img)
        faces = detect_faces(rgb)
        det = len(faces)
        report.append((name, img.size, det, round(faces[0].score, 3) if faces else None))

        # 归一化到 52x52 输出（保持比例 52x52 正方便对比）
        base = convert_image(img, mode="photo_fusion", target_w=52, target_h=52, max_colors=32, use_face_landmarks=False)
        new = convert_image(img, mode="photo_fusion", target_w=52, target_h=52, max_colors=32, use_face_landmarks=True)

        if faces:
            f = faces[0]
            mb = _face_metrics(base["grid"], f, 52, 52, img.size[0], img.size[1])
            mn = _face_metrics(new["grid"], f, 52, 52, img.size[0], img.size[1])
            for k in agg_base:
                if k != "catchlight" or mb[k] is not None:
                    agg_base[k].append(mb[k])
                    agg_new[k].append(mn[k])

        # 原图缩略 + 基线 + 新算法 三联
        thumb = img.resize((52 * 6, 52 * 6), Image.Resampling.LANCZOS)
        strip = np.hstack([
            np.array(thumb),
            255 * np.ones((52 * 6, 4, 3), dtype=np.uint8),
            _render(base["grid"], 6),
            255 * np.ones((52 * 6, 4, 3), dtype=np.uint8),
            _render(new["grid"], 6),
        ])
        Image.fromarray(strip, "RGB").save(os.path.join(out_dir, f"{name}_compare.png"))

    print("=" * 80)
    print("真实人脸验证（YuNet 自标注检测率）")
    print("=" * 80)
    print(f"{'样本':<22}{'尺寸':<12}{'检测人脸':<10}{'置信度'}")
    for name, size, det, score in report:
        print(f"{name:<22}{str(size):<12}{det:<10}{score if score else '-'}")
    print("=" * 80)
    print("真实人脸 52×52 五官保持率（旧·猜眼 vs 新·关键点）")
    print("=" * 80)
    for k, label in (("eye", "眼睛"), ("catchlight", "高光"), ("brow", "眉弓"), ("mouth", "唇")):
        b = agg_base[k]
        n = agg_new[k]
        if b:
            print(f"{label:<6} 旧 {np.mean(b)*100:5.1f}%  新 {np.mean(n)*100:5.1f}%   ({len(b)} 张)")
        else:
            print(f"{label:<6} 无有效样本")
    print("=" * 80)


if __name__ == "__main__":
    main()
