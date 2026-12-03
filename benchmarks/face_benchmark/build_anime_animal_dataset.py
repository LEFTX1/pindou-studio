# -*- coding: utf-8 -*-
"""生成二次元动物脸训练/验证数据集（YOLO 格式）。"""

from __future__ import annotations

import os
import random

import numpy as np
from PIL import Image

from synthetic_anime_animals import SPECIES, generate_animal

_HERE = os.path.dirname(os.path.abspath(__file__))
_DATASET = os.path.join(_HERE, "dataset_anime_animal")


def build(n_train: int = 500, n_val: int = 100, native: int = 320, seed: int = 42) -> str:
    rng = random.Random(seed)
    splits = [("train", n_train), ("val", n_val)]

    for split, count in splits:
        for sub in ("images", "labels"):
            os.makedirs(os.path.join(_DATASET, sub, split), exist_ok=True)

    idx = 0
    for split, count in splits:
        for _ in range(count):
            species = rng.choice(SPECIES)
            fur = rng.randint(0, 14)
            eye = rng.randint(0, 7)
            bg = rng.randint(0, 5)
            rot = rng.uniform(-16, 16)
            s = generate_animal(native, species, seed=seed + idx, rotation_deg=rot, fur_idx=fur, eye_idx=eye, bg_idx=bg)
            name = f"{split}_{idx:05d}"
            Image.fromarray(s.image, "RGB").save(os.path.join(_DATASET, "images", split, name + ".jpg"), quality=92)
            with open(os.path.join(_DATASET, "labels", split, name + ".txt"), "w", encoding="utf-8") as f:
                cx, cy, w, h = s.bbox
                f.write(f"0 {cx:.6f} {cy:.6f} {w:.6f} {h:.6f}\n")
            idx += 1

    yaml_path = os.path.join(_DATASET, "data.yaml")
    with open(yaml_path, "w", encoding="utf-8") as f:
        f.write(f"path: {_DATASET}\n")
        f.write("train: images/train\n")
        f.write("val: images/val\n")
        f.write("names:\n  0: anime_animal\n")
    return yaml_path


if __name__ == "__main__":
    y = build()
    print("dataset built:", y)
    n_tr = len(os.listdir(os.path.join(_DATASET, "images", "train")))
    n_va = len(os.listdir(os.path.join(_DATASET, "images", "val")))
    print(f"train={n_tr} val={n_va}")
