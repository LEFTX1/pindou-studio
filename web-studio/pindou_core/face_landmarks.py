# -*- coding: utf-8 -*-
"""
多类别「脸」关键点检测（真人 / 真实动物 / 二次元人物 / 二次元动物）：
- 真人脸：OpenCV YuNet（5 点：双眼 / 鼻尖 / 双嘴角）+ 人体测量学估计（眉弓 / 下颌轮廓）；
- 真实动物脸：Haar 猫脸级联（bbox，五官按猫科比例估计）；
- 二次元脸：lbpcascade_animeface 级联（bbox，五官按动漫比例估计）；
- 二次元动物：猫脸级联 + 动漫级联兜底。

设计目标：
1. 为「照片 -> 拼豆图纸」采样提供真实五官坐标，替代原先依赖暗色斑块猜眼的启发式；
2. cv2 不可用时优雅降级（detect_* 返回空列表，调用方回退纯 numpy 路径）；
3. 单线程缓存检测器，按输入尺寸惰性创建，避免重复加载。

YuNet 来自 OpenCV Zoo（face_detection_yunet_2023mar.onnx，约 232KB）；
动漫脸级联来自 nagadomi/lbpcascade_animeface（约 246KB）。
"""

from __future__ import annotations

import os
from dataclasses import dataclass, field
from typing import Any

import numpy as np

_MODEL_PATH = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    "models",
    "face_detection_yunet_2023mar.onnx",
)
_ANIME_CASCADE_PATH = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    "models",
    "lbpcascade_animeface.xml",
)
_ANIME_YOLO_PATH = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    "models",
    "anime_face_yolo.onnx",
)
_ANIME_ANIMAL_YOLO_PATH = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    "models",
    "anime_animal_yolo.onnx",
)
_ANIME_YOLO_INPUT = 640

# 按 (w, h) 缓存检测器，避免每次重建
_detector_cache: dict[tuple[int, int], Any] = {}
_anime_cascade: Any = None
_cat_cascade: Any = None
_yolo_sessions: dict[str, Any] = {}

try:
    import cv2  # type: ignore

    _HAS_CV2 = os.path.exists(_MODEL_PATH)
except Exception:  # pragma: no cover - 环境缺失
    cv2 = None  # type: ignore
    _HAS_CV2 = False


@dataclass
class Face:
    """一张脸的归一化关键点（图像像素坐标）。"""

    bbox: tuple[float, float, float, float]  # x, y, w, h
    score: float
    re: tuple[float, float]  # 右眼（图像右侧）
    le: tuple[float, float]  # 左眼（图像左侧）
    nose: tuple[float, float]  # 鼻尖
    rmouth: tuple[float, float]  # 右嘴角
    lmouth: tuple[float, float]  # 左嘴角
    brow_re: tuple[float, float] = (0.0, 0.0)  # 估计右眉弓
    brow_le: tuple[float, float] = (0.0, 0.0)  # 估计左眉弓
    chin: tuple[float, float] = (0.0, 0.0)  # 估计下颌中点
    contour: list[tuple[float, float]] = field(default_factory=list)  # 估计脸部轮廓多边形
    category: str = "human"  # human / animal / anime
    bbox_reliable: bool = True  # False 表示 bbox 由 Haar/LBP 级联粗检（可能偏位），不宜用于 focus_face 裁切


def is_available() -> bool:
    return _HAS_CV2


def _estimate_derived(f: Face) -> None:
    """用人体测量学比例从 5 点估计眉弓、下颌与脸部轮廓（YuNet 不直接输出）。"""
    re_x, re_y = f.re
    le_x, le_y = f.le
    nx, ny = f.nose
    mx = (f.rmouth[0] + f.lmouth[0]) / 2.0
    my = (f.rmouth[1] + f.lmouth[1]) / 2.0

    eye_mid_y = (re_y + le_y) / 2.0
    # 眉弓：位于眼睛上方，垂直间距 ≈ 眼到鼻尖距离的 ~0.62（相对人脸更稳健）
    brow_dy = max(2.0, (ny - eye_mid_y) * 0.62)
    brow_re = (re_x + (nx - re_x) * 0.12, re_y - brow_dy)
    brow_le = (le_x + (nx - le_x) * 0.12, le_y - brow_dy)

    bx, by, bw, bh = f.bbox
    chin = ((bx + bw / 2.0 + mx) / 2.0, by + bh * 0.98)

    # 脸部轮廓：以 bbox 为界的椭圆 + 下颌收束
    cx, cy = bx + bw / 2.0, by + bh / 2.0
    rx, ry = bw / 2.0, bh / 2.0
    contour: list[tuple[float, float]] = []
    for k in range(24):
        ang = 2.0 * np.pi * k / 24.0
        pt_x = cx + rx * np.cos(ang)
        pt_y = cy + ry * np.sin(ang) * 0.96
        contour.append((float(pt_x), float(pt_y)))

    f.brow_re = brow_re
    f.brow_le = brow_le
    f.chin = chin
    f.contour = contour


def _face_from_bbox(category: str, bbox: tuple[float, float, float, float], score: float, bbox_reliable: bool = True) -> Face:
    """从只有 bbox 的检测结果（动物/动漫）按类别比例估计五官关键点。"""
    x, y, w, h = bbox
    cx = x + w / 2.0

    if category == "animal":
        eye_y = y + h * 0.38
        le = (x + w * 0.32, eye_y)
        re = (x + w * 0.68, eye_y)
        nose = (cx, y + h * 0.52)
        lmouth = (cx - w * 0.14, y + h * 0.64)
        rmouth = (cx + w * 0.14, y + h * 0.64)
        brow_le = (x + w * 0.33, y + h * 0.30)
        brow_re = (x + w * 0.67, y + h * 0.30)
    elif category == "anime":
        eye_y = y + h * 0.42
        le = (x + w * 0.30, eye_y)
        re = (x + w * 0.70, eye_y)
        nose = (cx, y + h * 0.56)
        lmouth = (cx - w * 0.16, y + h * 0.70)
        rmouth = (cx + w * 0.16, y + h * 0.70)
        brow_le = (x + w * 0.30, y + h * 0.33)
        brow_re = (x + w * 0.70, y + h * 0.33)
    else:  # human fallback
        eye_y = y + h * 0.46
        le = (x + w * 0.35, eye_y)
        re = (x + w * 0.65, eye_y)
        nose = (cx, y + h * 0.55)
        lmouth = (cx - w * 0.16, y + h * 0.68)
        rmouth = (cx + w * 0.16, y + h * 0.68)
        brow_le = (x + w * 0.35, y + h * 0.39)
        brow_re = (x + w * 0.65, y + h * 0.39)

    f = Face(
        bbox=bbox,
        score=score,
        re=re,
        le=le,
        nose=nose,
        rmouth=rmouth,
        lmouth=lmouth,
        brow_re=brow_re,
        brow_le=brow_le,
        chin=(cx, y + h * 0.97),
        category=category,
        bbox_reliable=bbox_reliable,
    )
    _estimate_derived(f)
    return f


def _to_gray(rgb: np.ndarray) -> np.ndarray:
    if rgb.ndim == 3 and rgb.shape[2] >= 3:
        return cv2.cvtColor(np.ascontiguousarray(rgb[:, :, :3]), cv2.COLOR_RGB2GRAY)
    return np.ascontiguousarray(rgb)


def _detect_cascade(rgb: np.ndarray, kind: str, min_neighbors: int, min_size_ratio: float) -> list[Face]:
    """用 Haar/LBP 级联检测脸，返回 Face 列表（bbox + 估计五官）。"""
    global _anime_cascade, _cat_cascade
    if not _HAS_CV2 or not hasattr(cv2, "CascadeClassifier"):
        return []
    h, w = rgb.shape[:2]
    gray = _to_gray(rgb)
    if kind == "cat":
        if _cat_cascade is None:
            casc_dir = getattr(getattr(cv2, "data", None), "haarcascades", None)
            if not casc_dir:
                return []
            xml_path = os.path.join(casc_dir, "haarcascade_frontalcatface.xml")
            if not os.path.exists(xml_path):
                return []
            _cat_cascade = cv2.CascadeClassifier(xml_path)
        cascade = _cat_cascade
        category = "animal"
        ms = max(24, int(round(min_size_ratio * min(w, h))))
        try:
            boxes = cascade.detectMultiScale(gray, scaleFactor=1.05, minNeighbors=min_neighbors, minSize=(ms, ms))
        except Exception:
            return []
    else:  # anime
        if not os.path.exists(_ANIME_CASCADE_PATH):
            return []
        if _anime_cascade is None:
            _anime_cascade = cv2.CascadeClassifier(_ANIME_CASCADE_PATH)
        cascade = _anime_cascade
        category = "anime"
        ms = max(24, int(round(min_size_ratio * min(w, h))))
        try:
            boxes = cascade.detectMultiScale(gray, scaleFactor=1.1, minNeighbors=min_neighbors, minSize=(ms, ms))
        except Exception:
            return []
    if boxes is None or len(boxes) == 0:
        return []
    out: list[Face] = []
    for (bx, by, bw, bh) in boxes:
        out.append(_face_from_bbox(category, (float(bx), float(by), float(bw), float(bh)), 0.55, bbox_reliable=False))
    out.sort(key=lambda f: -f.bbox[2] * f.bbox[3])
    return out


def _iou(a: tuple[float, float, float, float], b: tuple[float, float, float, float]) -> float:
    ax, ay, aw, ah = a
    bx, by, bw, bh = b
    ix = max(0.0, min(ax + aw, bx + bw) - max(ax, bx))
    iy = max(0.0, min(ay + ah, by + bh) - max(ay, by))
    inter = ix * iy
    union = aw * ah + bw * bh - inter
    return inter / union if union > 0 else 0.0


def detect_animal_faces(rgb: np.ndarray) -> list[Face]:
    """检测真实/二次元动物脸：优先自训动漫动物 YOLO（输入 320），失败回退猫脸级联。"""
    h, w = rgb.shape[:2]
    img_area = float(h * w)
    faces = _detect_yolo(rgb, _ANIME_ANIMAL_YOLO_PATH, "animal", min_score=0.45, inp_size=320)
    # 过滤 bbox 过大的误检：真实动物脸面积不应超过整图 55%，否则多半是整张图被误判为单张脸
    # （例：拼豆/马赛克风格的人物全身图会被动漫动物 YOLO 误判为 animal，bbox 覆盖全图）。
    faces = [f for f in faces if f.bbox[2] * f.bbox[3] <= 0.55 * img_area]
    if faces:
        return faces
    return _detect_cascade(rgb, "cat", min_neighbors=3, min_size_ratio=0.10)


def detect_anime_faces(rgb: np.ndarray) -> list[Face]:
    """检测二次元人物脸：优先 YOLO ONNX（deepghs/anime_face_detection），失败回退动漫级联。"""
    faces = _detect_yolo(rgb, _ANIME_YOLO_PATH, "anime", min_score=0.50, inp_size=_ANIME_YOLO_INPUT)
    if faces:
        return faces
    return _detect_cascade(rgb, "anime", min_neighbors=5, min_size_ratio=0.08)


def _detect_yolo(rgb: np.ndarray, model_path: str, category: str, min_score: float, inp_size: int) -> list[Face]:
    """通用 YOLOv8 ONNX 脸检测（deepghs anime_face / 自训 anime_animal）。"""
    if not _HAS_CV2 or not os.path.exists(model_path):
        return []
    try:
        import onnxruntime as ort
    except Exception:
        return []

    h, w = rgb.shape[:2]
    if w < 32 or h < 32:
        return []

    # letterbox 到 inp_size×inp_size（保持纵横比 + 灰度填充）
    r = inp_size / float(max(h, w))
    new_w, new_h = int(round(w * r)), int(round(h * r))
    dw, dh = (inp_size - new_w) // 2, (inp_size - new_h) // 2
    resized = cv2.resize(rgb, (new_w, new_h), interpolation=cv2.INTER_LINEAR)
    canvas = np.full((inp_size, inp_size, 3), 114, dtype=np.uint8)
    canvas[dh : dh + new_h, dw : dw + new_w] = resized
    blob = np.ascontiguousarray(canvas[:, :, ::-1].transpose(2, 0, 1)[None]).astype(np.float32) / 255.0

    try:
        sess = _yolo_sessions.get(model_path)
        if sess is None:
            sess = ort.InferenceSession(model_path, providers=["CPUExecutionProvider"])
            _yolo_sessions[model_path] = sess
        out = sess.run(None, {sess.get_inputs()[0].name: blob})[0]
    except Exception:
        return []

    pred = out[0]  # (4+nc, anchors): cx, cy, w, h, [class scores...]
    if pred.shape[0] < 5:
        return []
    cx, cy, bw, bh = pred[0], pred[1], pred[2], pred[3]
    # 分数取所有类别通道的最大值（单类时即第 5 行）
    scores = pred[4:].max(axis=0) if pred.shape[0] > 5 else pred[4]
    keep = np.where(scores >= min_score)[0]
    if keep.size == 0:
        return []

    x1 = (cx - bw / 2.0 - dw) / r
    y1 = (cy - bh / 2.0 - dh) / r
    x2 = (cx + bw / 2.0 - dw) / r
    y2 = (cy + bh / 2.0 - dh) / r
    boxes = np.stack([x1, y1, x2, y2], axis=1)[keep]
    sc = scores[keep]

    idx = _nms_xyxy(boxes, sc, 0.45)
    out_faces: list[Face] = []
    for i in idx:
        bx1, by1, bx2, by2 = boxes[i]
        bx1, by1 = max(0.0, bx1), max(0.0, by1)
        bx2, by2 = min(float(w), bx2), min(float(h), by2)
        if bx2 - bx1 < 8 or by2 - by1 < 8:
            continue
        out_faces.append(
            _face_from_bbox(category, (float(bx1), float(by1), float(bx2 - bx1), float(by2 - by1)), float(sc[i]))
        )
    out_faces.sort(key=lambda f: -f.score)
    return out_faces


def _nms_xyxy(boxes: np.ndarray, scores: np.ndarray, iou_thr: float) -> list[int]:
    order = np.argsort(-scores)
    keep: list[int] = []
    while order.size > 0:
        i = int(order[0])
        keep.append(i)
        if order.size == 1:
            break
        rest = order[1:]
        xx1 = np.maximum(boxes[i, 0], boxes[rest, 0])
        yy1 = np.maximum(boxes[i, 1], boxes[rest, 1])
        xx2 = np.minimum(boxes[i, 2], boxes[rest, 2])
        yy2 = np.minimum(boxes[i, 3], boxes[rest, 3])
        inter = np.clip(xx2 - xx1, 0, None) * np.clip(yy2 - yy1, 0, None)
        area_i = (boxes[i, 2] - boxes[i, 0]) * (boxes[i, 3] - boxes[i, 1])
        area_o = (boxes[rest, 2] - boxes[rest, 0]) * (boxes[rest, 3] - boxes[rest, 1])
        iou = inter / (area_i + area_o - inter + 1e-6)
        order = rest[iou <= iou_thr]
    return keep


_CATEGORY_PRIORITY = {"human": 0, "anime": 1, "animal": 2}


def detect_all_faces(rgb: np.ndarray, max_faces: int = 6) -> list[Face]:
    """多类别脸检测：YuNet(真人) + 动漫人物 YOLO + 自训动漫动物 YOLO/猫脸级联。

    去重时按类别优先级（human > anime > animal）保留，避免动物检测器把动漫人物脸误判为动物。
    """
    results: list[Face] = []
    results.extend(detect_faces(rgb))
    results.extend(detect_anime_faces(rgb))
    results.extend(detect_animal_faces(rgb))

    # 类别优先级 + 置信度排序：重叠时保留更「具体」的类别（真人 > 动漫人 > 动物）
    results.sort(key=lambda f: (_CATEGORY_PRIORITY.get(f.category, 3), -f.score))
    deduped: list[Face] = []
    for f in results:
        if any(_iou(f.bbox, g.bbox) > 0.55 for g in deduped):
            continue
        deduped.append(f)
        if len(deduped) >= max_faces:
            break
    return deduped


def _get_detector(w: int, h: int):
    key = (w, h)
    det = _detector_cache.get(key)
    if det is None:
        det = cv2.FaceDetectorYN.create(
            _MODEL_PATH, "", (int(w), int(h)), score_threshold=0.6, nms_threshold=0.3, top_k=5000
        )
        det.setInputSize((int(w), int(h)))
        _detector_cache[key] = det
    return det


def detect_faces(rgb: np.ndarray, min_score: float = 0.6, max_faces: int = 6) -> list[Face]:
    """
    检测 RGB 图像中的人脸，返回按置信度降序排列的 Face 列表。
    cv2 缺失或模型缺失时返回空列表。
    """
    if not _HAS_CV2 or rgb is None or rgb.size == 0:
        return []

    h, w = rgb.shape[:2]
    if w < 24 or h < 24:
        return []

    # YuNet 需要 BGR 连续内存
    if rgb.ndim == 3 and rgb.shape[2] >= 3:
        bgr = np.ascontiguousarray(rgb[:, :, ::-1])  # RGB -> BGR
    else:
        gray = np.ascontiguousarray(rgb)
        bgr = cv2.cvtColor(gray, cv2.COLOR_GRAY2BGR)

    try:
        det = _get_detector(w, h)
        ok, faces = det.detect(bgr)
    except Exception:
        return []

    if not ok or faces is None:
        return []

    out: list[Face] = []
    for row in faces:
        score = float(row[14])
        if score < min_score:
            continue
        x, y, bw, bh = float(row[0]), float(row[1]), float(row[2]), float(row[3])
        lm = row[4:14].reshape(5, 2)
        # YuNet 顺序为「右眼/左眼/鼻尖/右嘴角/左嘴角」(以被摄者为参照)。
        # 统一按图像 x 坐标排序：le=图像左侧眼，re=图像右侧眼，避免左右语义歧义。
        e0, e1 = (float(lm[0][0]), float(lm[0][1])), (float(lm[1][0]), float(lm[1][1]))
        if e0[0] <= e1[0]:
            le, re = e0, e1
        else:
            le, re = e1, e0
        m0, m1 = (float(lm[3][0]), float(lm[3][1])), (float(lm[4][0]), float(lm[4][1]))
        if m0[0] <= m1[0]:
            lmouth, rmouth = m0, m1
        else:
            lmouth, rmouth = m1, m0
        f = Face(
            bbox=(x, y, bw, bh),
            score=score,
            re=re,
            le=le,
            nose=(float(lm[2][0]), float(lm[2][1])),
            rmouth=rmouth,
            lmouth=lmouth,
        )
        _estimate_derived(f)
        out.append(f)
        if len(out) >= max_faces:
            break

    out.sort(key=lambda f: -f.score)
    return out


def _gaussian_blob(
    h: int, w: int, cx: float, cy: float, rx: float, ry: float, peak: float = 1.0
) -> np.ndarray:
    """生成归一化高斯权重团（用于把关键点扩散成平滑优先级区域）。"""
    yy = np.arange(h, dtype=np.float32)[:, None]
    xx = np.arange(w, dtype=np.float32)[None, :]
    g = np.exp(-(((xx - cx) / max(1.0, rx)) ** 2 + ((yy - cy) / max(1.0, ry)) ** 2))
    return g * peak


def build_face_priority_map(
    h: int, w: int, faces: list[Face], eye_r: float = 0.35, brow_r: float = 0.32, lip_r: float = 0.45
) -> np.ndarray:
    """
    依据关键点生成「五官优先级图」（0..1，值越大越要保留）：
    眼睛(含白色高光) > 眉弓 > 唇 > 鼻 > 脸部轮廓/面部内区。
    采样阶段可用它保护五官不被均值平均抹掉。
    半径参数按「眼距」归一化，天然自适应任意分辨率。
    """
    pmap = np.zeros((h, w), dtype=np.float32)
    if not faces:
        return pmap

    for f in faces:
        eye_dist = max(3.0, abs(f.re[0] - f.le[0]))
        bw, bh = max(1.0, f.bbox[2]), max(1.0, f.bbox[3])
        is_animal = f.category == "animal"

        # 面部内区：低权重，主要用于后续色彩预算分配
        cx, cy = f.bbox[0] + bw / 2.0, f.bbox[1] + bh / 2.0
        pmap = np.maximum(
            pmap,
            _gaussian_blob(h, w, cx, cy, bw * 0.55, bh * 0.55, peak=0.22),
        )

        # 鼻尖：动物为深色鼻头(高权重)，人/动漫为中权重
        nose_peak = 0.78 if is_animal else 0.45
        pmap = np.maximum(pmap, _gaussian_blob(h, w, f.nose[0], f.nose[1], eye_dist * 0.34, eye_dist * 0.30, peak=nose_peak))

        # 眉弓：高权重（深色、易被平均抹掉）
        pmap = np.maximum(pmap, _gaussian_blob(h, w, f.brow_re[0], f.brow_re[1], eye_dist * brow_r, eye_dist * 0.18, peak=0.82))
        pmap = np.maximum(pmap, _gaussian_blob(h, w, f.brow_le[0], f.brow_le[1], eye_dist * brow_r, eye_dist * 0.18, peak=0.82))

        # 唇：仅人/动漫（动物无红唇，跳过，避免把口鼻涂红）
        if not is_animal:
            mx = (f.rmouth[0] + f.lmouth[0]) / 2.0
            my = (f.rmouth[1] + f.lmouth[1]) / 2.0
            mw = max(3.0, abs(f.rmouth[0] - f.lmouth[0]))
            pmap = np.maximum(pmap, _gaussian_blob(h, w, mx, my, mw * lip_r, eye_dist * 0.26, peak=0.78))

        # 眼睛：最高权重；额外为白色高光预留更小更强的小团
        for ex, ey in (f.re, f.le):
            pmap = np.maximum(pmap, _gaussian_blob(h, w, ex, ey, eye_dist * eye_r, eye_dist * 0.24, peak=0.95))

    return np.clip(pmap, 0.0, 1.0)


__all__ = [
    "Face",
    "detect_faces",
    "detect_animal_faces",
    "detect_anime_faces",
    "detect_all_faces",
    "build_face_priority_map",
    "is_available",
]
