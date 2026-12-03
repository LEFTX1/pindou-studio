# -*- coding: utf-8 -*-
"""
合成「二次元/卡通动物脸」生成器 —— 用于自训动漫动物脸检测器。

为什么用合成数据：
- 二次元动物脸没有公开的带框标注数据集；
- 程序化合成可免费、无限、**100% 精确标注**（bbox 由几何直接给出）；
- 通过「大眼 + 平涂色块 + 多样物种/配色/背景/姿态」逼近动漫动物脸的分布。

覆盖物种：猫 / 狗 / 兔 / 熊；随机化：毛色、瞳色、耳形、头部大小、位置、旋转、背景。
输出：RGB 图 + 归一化 YOLO 框 (class, cx, cy, w, h)。
"""

from __future__ import annotations

from dataclasses import dataclass, field

import numpy as np
from PIL import Image, ImageDraw

_SS = 4  # 超采样倍数

SPECIES = ("cat", "dog", "rabbit", "bear")

FUR_COLORS = [
    (240, 180, 150), (250, 210, 170), (200, 150, 120), (150, 120, 100),
    (230, 200, 160), (180, 140, 120), (210, 170, 150), (120, 100, 90),
    (250, 220, 190), (170, 130, 110), (200, 180, 160), (140, 110, 95),
    (240, 210, 190), (160, 120, 105), (190, 150, 130),
]

EYE_COLORS = [
    (70, 140, 200), (60, 170, 120), (180, 120, 60), (130, 90, 200),
    (60, 150, 180), (200, 150, 60), (80, 170, 90), (170, 100, 160),
]

BG_COLORS = [
    (255, 255, 255), (250, 250, 250), (245, 248, 252), (250, 246, 240),
    (252, 250, 246), (248, 250, 250),
]


@dataclass
class AnimeAnimalSample:
    image: np.ndarray  # HxWx3 uint8
    bbox: tuple[float, float, float, float]  # 归一化 YOLO 框 (cx, cy, w, h)
    species: str
    params: dict = field(default_factory=dict)


def _ellipse_mask(h: int, w: int, cx: float, cy: float, rx: float, ry: float) -> np.ndarray:
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    return (((xx - cx) / max(1.0, rx)) ** 2 + ((yy - cy) / max(1.0, ry)) ** 2) <= 1.0


def _paint(canvas: np.ndarray, mask: np.ndarray, rgb, alpha: float = 1.0) -> None:
    if mask.any():
        canvas[mask] = canvas[mask] * (1.0 - alpha) + np.array(rgb, dtype=np.float32) * alpha


def _rotate_pt(x: float, y: float, cx: float, cy: float, deg: float):
    a = np.deg2rad(deg)
    dx, dy = x - cx, y - cy
    return cx + dx * np.cos(a) - dy * np.sin(a), cy + dx * np.sin(a) + dy * np.cos(a)


def generate_animal(
    native: int = 256,
    species: str = "cat",
    seed: int = 0,
    rotation_deg: float = 0.0,
    fur_idx: int = 0,
    eye_idx: int = 0,
    bg_idx: int = 0,
) -> AnimeAnimalSample:
    rng = np.random.default_rng(seed)
    N = native * _SS
    canvas = np.zeros((N, N, 3), dtype=np.float32)

    fur = np.array(FUR_COLORS[fur_idx % len(FUR_COLORS)], dtype=np.float32)
    fur_dark = fur * 0.82
    fur_light = np.clip(fur * 1.10 + 8, 0, 255)
    inner_ear = np.array([245, 175, 175], dtype=np.float32)
    eye = np.array(EYE_COLORS[eye_idx % len(EYE_COLORS)], dtype=np.float32)
    bg = np.array(BG_COLORS[bg_idx % len(BG_COLORS)], dtype=np.float32)
    canvas[:] = bg

    cx = N * (0.5 + float(rng.uniform(-0.05, 0.05)))
    cy = N * (0.52 + float(rng.uniform(-0.04, 0.04)))
    # 头部大小
    head_rx = N * float(rng.uniform(0.27, 0.34))
    head_ry = N * float(rng.uniform(0.26, 0.32))

    dark = np.array([20, 18, 20], dtype=np.float32)
    white = np.array([252, 252, 252], dtype=np.float32)
    pink_nose = np.array([235, 120, 130], dtype=np.float32)

    # ---- 记录脸部外框（含耳朵），用于精确标注 ----
    x0, y0, x1, y1 = cx - head_rx, cy - head_ry, cx + head_rx, cy + head_ry

    def _extend(ex0, ey0, ex1, ey1):
        nonlocal x0, y0, x1, y1
        x0, y0 = min(x0, ex0), min(y0, ey0)
        x1, y1 = max(x1, ex1), max(y1, ey1)

    # ---- 耳朵 ----
    ear_h = N * float(rng.uniform(0.20, 0.26))
    ear_w = N * float(rng.uniform(0.10, 0.13))
    if species == "cat":
        for sx in (-1, 1):
            ex = cx + sx * head_rx * 0.62
            ey = cy - head_ry * 0.55
            # 三角形耳朵
            tri = [
                (ex - ear_w, ey + ear_h * 0.6),
                (ex, ey - ear_h * 0.9),
                (ex + ear_w, ey + ear_h * 0.6),
            ]
            poly = np.array(tri, dtype=np.float32)
            mask = np.zeros((N, N), dtype=bool)
            ys, xs = np.mgrid[0:N, 0:N].astype(np.float32)
            # 点在三角形内（重心坐标简化：外接椭圆近似）
            mask |= _ellipse_mask(N, N, ex, ey, ear_w * 1.4, ear_h * 0.85)
            _paint(canvas, mask, fur)
            _paint(canvas, _ellipse_mask(N, N, ex, ey, ear_w * 0.55, ear_h * 0.45), inner_ear)
            _extend(ex - ear_w * 1.4, ey - ear_h * 0.95, ex + ear_w * 1.4, ey + ear_h * 0.85)
    elif species == "dog":
        for sx in (-1, 1):
            ex = cx + sx * head_rx * 0.80
            ey = cy - head_ry * 0.70
            _paint(canvas, _ellipse_mask(N, N, ex, ey, ear_w * 1.5, ear_h * 0.9), fur_dark)
            _extend(ex - ear_w * 1.5, ey - ear_h * 0.9, ex + ear_w * 1.5, ey + ear_h * 0.9)
    elif species == "rabbit":
        for sx in (-1, 1):
            ex = cx + sx * head_rx * 0.40
            ey = cy - head_ry * 0.80
            _paint(canvas, _ellipse_mask(N, N, ex, ey, ear_w * 0.85, ear_h * 1.4), fur)
            _paint(canvas, _ellipse_mask(N, N, ex, ey, ear_w * 0.40, ear_h * 0.8), inner_ear)
            _extend(ex - ear_w * 0.85, ey - ear_h * 1.4, ex + ear_w * 0.85, ey + ear_h * 1.4)
    elif species == "bear":
        for sx in (-1, 1):
            ex = cx + sx * head_rx * 0.55
            ey = cy - head_ry * 0.78
            _paint(canvas, _ellipse_mask(N, N, ex, ey, ear_w * 1.1, ear_w * 1.1), fur)
            _paint(canvas, _ellipse_mask(N, N, ex, ey, ear_w * 0.55, ear_w * 0.55), inner_ear)
            _extend(ex - ear_w * 1.1, ey - ear_w * 1.1, ex + ear_w * 1.1, ey + ear_w * 1.1)

    # ---- 头部 ----
    _paint(canvas, _ellipse_mask(N, N, cx, cy, head_rx, head_ry), fur)

    # ---- 大眼（动漫风） ----
    eye_sep = head_rx * 0.52
    eye_y = cy - head_ry * 0.05
    eye_rx = head_rx * float(rng.uniform(0.30, 0.38))
    eye_ry = head_ry * float(rng.uniform(0.34, 0.44))
    for sx in (-1, 1):
        ex = cx + sx * eye_sep
        ey = eye_y
        _paint(canvas, _ellipse_mask(N, N, ex, ey, eye_rx, eye_ry), white)          # 眼白
        _paint(canvas, _ellipse_mask(N, N, ex, ey, eye_rx * 0.72, eye_ry * 0.80), eye)  # 彩瞳
        _paint(canvas, _ellipse_mask(N, N, ex, ey, eye_rx * 0.40, eye_ry * 0.55), dark)  # 瞳仁
        _paint(canvas, _ellipse_mask(N, N, ex - eye_rx * 0.26, ey - eye_ry * 0.28, eye_rx * 0.16, eye_ry * 0.16), white)  # 高光
        _paint(canvas, _ellipse_mask(N, N, ex + eye_rx * 0.22, ey + eye_ry * 0.18, eye_rx * 0.10, eye_ry * 0.10), white)  # 次高光

    # ---- 鼻子 ----
    nose_y = cy + head_ry * 0.32
    if species == "cat":
        _paint(canvas, _ellipse_mask(N, N, cx, nose_y, head_rx * 0.10, head_ry * 0.08), pink_nose)
    elif species == "dog":
        _paint(canvas, _ellipse_mask(N, N, cx, nose_y, head_rx * 0.14, head_ry * 0.12), dark)
    elif species == "rabbit":
        _paint(canvas, _ellipse_mask(N, N, cx, nose_y, head_rx * 0.09, head_ry * 0.07), pink_nose)
    elif species == "bear":
        _paint(canvas, _ellipse_mask(N, N, cx, nose_y, head_rx * 0.12, head_ry * 0.10), dark)

    # ---- 嘴 ----
    mouth_y = nose_y + head_ry * 0.22
    if species in ("cat", "rabbit"):
        # "w" 型小嘴
        _paint(canvas, _ellipse_mask(N, N, cx - head_rx * 0.08, mouth_y, head_rx * 0.06, head_ry * 0.04), dark)
        _paint(canvas, _ellipse_mask(N, N, cx + head_rx * 0.08, mouth_y, head_rx * 0.06, head_ry * 0.04), dark)
    elif species in ("dog", "bear"):
        _paint(canvas, _ellipse_mask(N, N, cx, mouth_y, head_rx * 0.14, head_ry * 0.06), dark)

    # ---- 胡须（猫） ----
    if species == "cat":
        for sx in (-1, 1):
            for i, off in enumerate((0.06, 0.10, 0.14)):
                mx = cx + sx * head_rx * (0.45 + off)
                my = nose_y + head_ry * (0.02 + i * 0.06)
                _paint(canvas, _ellipse_mask(N, N, mx, my, head_rx * 0.16, head_ry * 0.008), np.array([240, 240, 240], dtype=np.float32))

    # ---- 腮红 ----
    if rng.random() < 0.6:
        blush = np.array([250, 150, 150], dtype=np.float32)
        _paint(canvas, _ellipse_mask(N, N, cx - head_rx * 0.62, cy + head_ry * 0.18, head_rx * 0.14, head_ry * 0.08), blush * 0.7)
        _paint(canvas, _ellipse_mask(N, N, cx + head_rx * 0.62, cy + head_ry * 0.18, head_rx * 0.14, head_ry * 0.08), blush * 0.7)

    # ---- 旋转 + 精确 bbox ----
    bbox_corners = [(x0, y0), (x1, y0), (x1, y1), (x0, y1)]
    if abs(rotation_deg) > 0.01:
        pil = Image.fromarray(np.clip(canvas, 0, 255).astype(np.uint8), "RGB").rotate(
            rotation_deg, resample=Image.Resampling.BICUBIC, center=(cx, cy), fillcolor=tuple(int(v) for v in bg)
        )
        canvas = np.array(pil, dtype=np.float32)
        bbox_corners = [_rotate_pt(px, py, cx, cy, rotation_deg) for px, py in bbox_corners]

    xs = [p[0] for p in bbox_corners]
    ys = [p[1] for p in bbox_corners]
    bx0, by0, bx1, by1 = min(xs), min(ys), max(xs), max(ys)

    # 下采样到 native
    img_native = np.array(
        Image.fromarray(np.clip(canvas, 0, 255).astype(np.uint8), "RGB").resize((native, native), Image.Resampling.LANCZOS)
    )
    # 归一化 YOLO 框 (cx, cy, w, h)
    bxc = ((bx0 + bx1) / 2.0) / N
    byc = ((by0 + by1) / 2.0) / N
    bw = max(0.0, (bx1 - bx0)) / N
    bh = max(0.0, (by1 - by0)) / N

    return AnimeAnimalSample(
        image=img_native,
        bbox=(float(bxc), float(byc), float(bw), float(bh)),
        species=species,
        params={"native": native, "species": species, "rotation": rotation_deg, "fur": fur_idx, "eye": eye_idx, "bg": bg_idx},
    )


if __name__ == "__main__":
    s = generate_animal(256, "cat", seed=0, rotation_deg=10)
    Image.fromarray(s.image, "RGB").save("sample_anime_cat.png")
    print("sample saved, bbox", [round(v, 3) for v in s.bbox])
