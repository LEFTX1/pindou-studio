# -*- coding: utf-8 -*-
"""构建微调数据集：正样本(合成动物 + Safebooru 动物伪标注) + 负样本(动漫人物/真人/真猫)。"""

from __future__ import annotations

import os
import shutil

import numpy as np
from PIL import Image
from ultralytics import YOLO

_HERE = os.path.dirname(os.path.abspath(__file__))
_SYNTH = os.path.join(_HERE, "dataset_anime_animal")
_ANIMALS = os.path.join(_HERE, "real_anime_animals")
_HUMANS = os.path.join(_HERE, "real_anime_humans")
_REAL_HUMANS = os.path.join(_HERE, "real_faces")
_DST = os.path.join(_HERE, "dataset_anime_animal_ft")


def _pseudo_label(model: YOLO, img_path: str) -> list[tuple[float, float, float, float]]:
    """用合成模型对动漫动物图打伪标签（返回归一化 xyxy，过滤低置信度）。"""
    r = model.predict(img_path, imgsz=320, conf=0.40, verbose=False)[0]
    boxes = []
    if len(r.boxes):
        xyxy = r.boxes.xyxy.cpu().numpy()
        confs = r.boxes.conf.cpu().numpy()
        img = Image.open(img_path)
        w, h = img.size
        for b, c in zip(xyxy, confs):
            if c < 0.40:
                continue
            x0, y0, x1, y1 = b
            # 收缩 12% 补偿合成模型框偏大的倾向
            cx, cy = (x0 + x1) / 2.0, (y0 + y1) / 2.0
            bw, bh = (x1 - x0) * 0.88, (y1 - y0) * 0.88
            x0, y0 = max(0.0, cx - bw / 2.0), max(0.0, cy - bh / 2.0)
            x1, y1 = min(w, cx + bw / 2.0), min(h, cy + bh / 2.0)
            boxes.append((x0 / w, y0 / h, x1 / w, y1 / h))
    return boxes


def build(seed: int = 7) -> str:
    if os.path.isdir(_DST):
        shutil.rmtree(_DST)
    for split in ("train", "val"):
        for sub in ("images", "labels"):
            os.makedirs(os.path.join(_DST, sub, split), exist_ok=True)

    model = YOLO(os.path.join(_HERE, "runs", "anime_animal_v1", "weights", "best.pt"))

    idx = 0

    def _copy(img_path: str, label_path: str | None, split: str):
        nonlocal idx
        ext = os.path.splitext(img_path)[1] or ".jpg"
        name = f"{split}_{idx:05d}"
        Image.open(img_path).convert("RGB").save(os.path.join(_DST, "images", split, name + ".jpg"), quality=92)
        if label_path:
            shutil.copy(label_path, os.path.join(_DST, "labels", split, name + ".txt"))
        else:
            open(os.path.join(_DST, "labels", split, name + ".txt"), "w").close()
        idx += 1

    # 1) 合成动物（正样本，精确标签）——全部进 train
    synth_tr = os.path.join(_SYNTH, "images", "train")
    for f in sorted(os.listdir(synth_tr)):
        stem = os.path.splitext(f)[0]
        _copy(os.path.join(synth_tr, f), os.path.join(_SYNTH, "labels", "train", stem + ".txt"), "train")

    # 2) Safebooru 动漫动物（伪标注正样本）——80% train / 20% val
    animal_files = sorted(os.listdir(_ANIMALS))
    np.random.RandomState(seed).shuffle(animal_files)
    n_val = max(20, int(len(animal_files) * 0.2))
    for i, f in enumerate(animal_files):
        img_path = os.path.join(_ANIMALS, f)
        boxes = _pseudo_label(model, img_path)
        split = "val" if i < n_val else "train"
        name = f"{split}_{idx:05d}"
        Image.open(img_path).convert("RGB").save(os.path.join(_DST, "images", split, name + ".jpg"), quality=92)
        with open(os.path.join(_DST, "labels", split, name + ".txt"), "w", encoding="utf-8") as fp:
            for (x0, y0, x1, y1) in boxes:
                cx, cy, w, h = (x0 + x1) / 2.0, (y0 + y1) / 2.0, x1 - x0, y1 - y0
                fp.write(f"0 {cx:.6f} {cy:.6f} {w:.6f} {h:.6f}\n")
        idx += 1

    # 3) 负样本（动漫人物 + 真人 + 真猫，空标签）——全 train
    neg_dirs = [_HUMANS, _REAL_HUMANS]
    for d in neg_dirs:
        if not os.path.isdir(d):
            continue
        for f in sorted(os.listdir(d)):
            if f.lower().endswith((".jpg", ".jpeg", ".png")):
                _copy(os.path.join(d, f), None, "train")

    yaml_path = os.path.join(_DST, "data.yaml")
    with open(yaml_path, "w", encoding="utf-8") as f:
        f.write(f"path: {_DST}\n")
        f.write("train: images/train\n")
        f.write("val: images/val\n")
        f.write("names:\n  0: anime_animal\n")
    return yaml_path


if __name__ == "__main__":
    y = build()
    print("ft dataset:", y)
    for split in ("train", "val"):
        n_img = len(os.listdir(os.path.join(_DST, "images", split)))
        n_neg = sum(1 for f in os.listdir(os.path.join(_DST, "labels", split)) if os.path.getsize(os.path.join(_DST, "labels", split, f)) == 0)
        print(f"{split}: {n_img} imgs, {n_neg} negatives")
