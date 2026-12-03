# -*- coding: utf-8 -*-
"""
合成人脸基准集生成器。

为「照片 -> 拼豆图纸」的脸部五官处理建立**可复现、带精确 ground-truth 关键点**的量化基准：
- 覆盖不同姿态（摇头角度）、光照（整体亮度 / 侧光阴影）、遮挡（墨镜 / 口罩 / 刘海）、
  分辨率（原生人脸尺寸 96..384）与人群差异（6 档 Fitzpatrick 肤色）；
- 每张脸的关键点（双眼 / 鼻尖 / 双嘴角 / 眉弓 / 下颌）在**渲染时由解析几何直接给出**，
  而非事后检测，因此可作为评估「五官是否被保住」的金标准。

渲染采用 4x 超采样 + 抗锯齿下采样，保证生成的人脸足够自然、能被通用人脸检测器识别。
"""

from __future__ import annotations

from dataclasses import dataclass, field

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

# 6 档 Fitzpatrick 肤色（RGB），覆盖浅->深人群差异
SKIN_TONES = [
    (255, 222, 190),
    (242, 200, 160),
    (224, 174, 128),
    (188, 130, 86),
    (140, 89, 56),
    (96, 64, 42),
]

_SS = 4  # 超采样倍数


@dataclass
class SynthFace:
    image: np.ndarray  # HxWx3 uint8
    native: int  # 原生分辨率（H == W）
    landmarks: dict[str, tuple[float, float]] = field(default_factory=dict)
    params: dict = field(default_factory=dict)


def _ellipse_mask(h: int, w: int, cx: float, cy: float, rx: float, ry: float) -> np.ndarray:
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    return (((xx - cx) / max(1.0, rx)) ** 2 + ((yy - cy) / max(1.0, ry)) ** 2) <= 1.0


def _paint(
    canvas: np.ndarray,
    mask: np.ndarray,
    rgb: tuple[float, float, float],
    alpha: float = 1.0,
) -> None:
    if mask.any():
        canvas[mask] = canvas[mask] * (1.0 - alpha) + np.array(rgb, dtype=np.float32) * alpha


def _rotate_point(x: float, y: float, cx: float, cy: float, deg: float) -> tuple[float, float]:
    a = np.deg2rad(deg)
    dx, dy = x - cx, y - cy
    return cx + dx * np.cos(a) - dy * np.sin(a), cy + dx * np.sin(a) + dy * np.cos(a)


def generate_face(
    native: int = 256,
    skin_idx: int = 2,
    pose_deg: float = 0.0,
    lighting: str = "neutral",
    occlusion: str = "none",
    hair: bool = True,
    seed: int = 0,
) -> SynthFace:
    """
    生成一张合成人脸。

    native    : 原生分辨率（正方形）
    skin_idx  : 0..5 肤色档
    pose_deg  : 摇头角度（绕头部中心旋转，用于姿态变化）
    lighting  : neutral / bright / dark / side（侧光阴影）
    occlusion : none / sunglasses（遮双眼）/ mask（遮嘴）/ fringe（遮单眼刘海）
    """
    rng = np.random.default_rng(seed)
    N = native * _SS
    canvas = np.zeros((N, N, 3), dtype=np.float32)

    skin = np.array(SKIN_TONES[skin_idx % len(SKIN_TONES)], dtype=np.float32)
    cx = cy = N * 0.5
    rx, ry = N * 0.30, N * 0.38

    # ---- 背景（中性灰，模拟证件照） ----
    bg = np.array([205.0, 208.0, 212.0], dtype=np.float32)
    canvas[:] = bg

    # ---- 颈部与肩 ----
    _paint(canvas, _ellipse_mask(N, N, cx, cy + N * 0.34, rx * 0.52, ry * 0.34), skin * 0.94)
    _paint(canvas, _ellipse_mask(N, N, cx, cy + N * 0.42, rx * 0.72, ry * 0.30), skin * 0.88)

    # ---- 脸部轮廓 ----
    face_mask = _ellipse_mask(N, N, cx, cy, rx, ry)
    _paint(canvas, face_mask, skin)

    # ---- 耳朵 ----
    ear_rgb = skin * 0.98
    _paint(canvas, _ellipse_mask(N, N, cx - rx * 0.98, cy + N * 0.02, rx * 0.16, ry * 0.22), ear_rgb)
    _paint(canvas, _ellipse_mask(N, N, cx + rx * 0.98, cy + N * 0.02, rx * 0.16, ry * 0.22), ear_rgb)

    # ---- 头发（顶部发冠） ----
    if hair:
        hair_rgb = np.array([58.0, 42.0, 34.0], dtype=np.float32)
        for ang in range(-70, 71, 6):
            hx = cx + rx * 0.88 * np.cos(np.deg2rad(ang))
            hy = cy - ry * 0.90 * np.sin(np.deg2rad(ang))
            _paint(canvas, _ellipse_mask(N, N, hx, hy, rx * 0.30, ry * 0.24), hair_rgb)
        _paint(canvas, _ellipse_mask(N, N, cx, cy - ry * 0.86, rx * 0.94, ry * 0.34), hair_rgb)

    # ---- 五官关键点（解析几何，随 pose 一起旋转） ----
    eye_y = cy - N * 0.06
    le_x, re_x = cx - N * 0.13, cx + N * 0.13
    eye_rx, eye_ry = N * 0.052, N * 0.030
    pup_rx, pup_ry = N * 0.022, N * 0.030

    brow_y = eye_y - N * 0.055
    nose_y = cy + N * 0.055
    mouth_y = cy + N * 0.155
    mw = N * 0.075

    lm_raw = {
        "le": (le_x, eye_y),
        "re": (re_x, eye_y),
        "nose": (cx, nose_y),
        "lmouth": (cx - mw, mouth_y),
        "rmouth": (cx + mw, mouth_y),
        "brow_le": (le_x, brow_y),
        "brow_re": (re_x, brow_y),
        "chin": (cx, cy + ry * 0.96),
    }

    # ---- 眼睛：眼白 + 瞳孔 + 高光 ----
    white = np.array([250.0, 250.0, 250.0], dtype=np.float32)
    dark = np.array([18.0, 16.0, 16.0], dtype=np.float32)
    iris_rgb = np.array([70.0, 46.0, 30.0], dtype=np.float32) if skin_idx <= 1 else dark
    for ex, ey in ((le_x, eye_y), (re_x, eye_y)):
        _paint(canvas, _ellipse_mask(N, N, ex, ey, eye_rx, eye_ry), white)
        _paint(canvas, _ellipse_mask(N, N, ex, ey, pup_rx, pup_ry), iris_rgb)
        _paint(canvas, _ellipse_mask(N, N, ex, ey, pup_rx * 0.45, pup_ry * 0.45), dark)
        # 高光点（左上角）
        _paint(canvas, _ellipse_mask(N, N, ex - pup_rx * 0.34, ey - pup_ry * 0.36, pup_rx * 0.20, pup_ry * 0.20), white)

    # ---- 眉弓 ----
    brow_rgb = dark * 1.15
    for bx, by in ((le_x, brow_y), (re_x, brow_y)):
        _paint(canvas, _ellipse_mask(N, N, bx, by, eye_rx * 1.05, eye_ry * 0.45), brow_rgb)

    # ---- 鼻梁 / 鼻尖 ----
    nose_rgb = skin * 0.88
    _paint(canvas, _ellipse_mask(N, N, cx, nose_y - N * 0.012, N * 0.014, N * 0.05), nose_rgb)
    _paint(canvas, _ellipse_mask(N, N, cx, nose_y, N * 0.024, N * 0.016), skin * 0.92)

    # ---- 嘴 / 唇 ----
    lip_rgb = np.array([176.0, 66.0, 62.0], dtype=np.float32)
    _paint(canvas, _ellipse_mask(N, N, cx, mouth_y, mw, N * 0.020), lip_rgb)
    _paint(canvas, _ellipse_mask(N, N, cx, mouth_y + N * 0.006, mw * 0.6, N * 0.008), lip_rgb * 0.75)

    # ---- 光照 ----
    if lighting == "neutral":
        light = np.ones((N, N), dtype=np.float32)
    elif lighting == "bright":
        light = np.full((N, N), 1.18, dtype=np.float32)
    elif lighting == "dark":
        light = np.full((N, N), 0.62, dtype=np.float32)
    else:  # side: 左上侧光，右下阴影
        yy, xx = np.mgrid[0:N, 0:N].astype(np.float32)
        light = 0.72 + 0.55 * ((xx + yy) / (2.0 * N))
        light = np.clip(light, 0.55, 1.25)
    canvas = np.clip(canvas * light[:, :, None], 0, 255)

    # ---- 姿态旋转 ----
    if abs(pose_deg) > 0.01:
        pil = Image.fromarray(np.clip(canvas, 0, 255).astype(np.uint8), "RGB").rotate(
            pose_deg, resample=Image.Resampling.BICUBIC, center=(cx, cy), fillcolor=tuple(int(v) for v in bg)
        )
        canvas = np.array(pil, dtype=np.float32)

    # ---- 遮挡 ----
    if occlusion == "sunglasses":
        glass_rgb = np.array([30.0, 30.0, 34.0], dtype=np.float32)
        _paint(canvas, _ellipse_mask(N, N, cx, eye_y, N * 0.20, N * 0.050), glass_rgb)
    elif occlusion == "mask":
        mask_rgb = np.array([210.0, 214.0, 220.0], dtype=np.float32)
        _paint(canvas, _ellipse_mask(N, N, cx, mouth_y + N * 0.01, N * 0.14, N * 0.085), mask_rgb)
    elif occlusion == "fringe":
        _paint(canvas, _ellipse_mask(N, N, le_x - N * 0.015, brow_y - N * 0.02, N * 0.075, N * 0.05), np.array([58.0, 42.0, 34.0], dtype=np.float32))

    # ---- 下采样到原生分辨率（抗锯齿） ----
    img_native = np.array(
        Image.fromarray(np.clip(canvas, 0, 255).astype(np.uint8), "RGB").resize((native, native), Image.Resampling.LANCZOS)
    )

    # ---- 关键点映射到原生分辨率（含旋转 + 缩放） ----
    landmarks: dict[str, tuple[float, float]] = {}
    for k, (px, py) in lm_raw.items():
        rx_, ry_ = _rotate_point(px, py, cx, cy, pose_deg)
        landmarks[k] = (rx_ / _SS, ry_ / _SS)

    return SynthFace(
        image=img_native,
        native=native,
        landmarks=landmarks,
        params={
            "native": native,
            "skin_idx": skin_idx,
            "pose_deg": pose_deg,
            "lighting": lighting,
            "occlusion": occlusion,
            "hair": hair,
        },
    )


def build_benchmark_set() -> list[SynthFace]:
    """构造覆盖姿态 / 光照 / 遮挡 / 分辨率 / 肤色差异的足量样本集。"""
    cases: list[SynthFace] = []
    seed = 0
    for native in (96, 160, 256, 384):
        for skin_idx in (0, 2, 4):
            for lighting in ("neutral", "dark", "side"):
                cases.append(generate_face(native, skin_idx, 0, lighting, "none", True, seed))
                seed += 1
    for pose in (-12, 12, -20):
        cases.append(generate_face(256, 2, pose, "neutral", "none", True, seed))
        seed += 1
    for occ in ("sunglasses", "mask", "fringe"):
        cases.append(generate_face(256, 3, 0, "neutral", occ, True, seed))
        seed += 1
    return cases


if __name__ == "__main__":
    faces = build_benchmark_set()
    print("benchmark set size:", len(faces))
    # 输出一张样例供人工查看
    Image.fromarray(faces[0].image, "RGB").save("sample_synth_face.png")
    print("landmarks:", faces[0].landmarks)
