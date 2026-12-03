# -*- coding: utf-8 -*-
"""在合成+公开图（含负样本）上微调动漫动物脸检测器。"""

from __future__ import annotations

import os

from ultralytics import YOLO

_HERE = os.path.dirname(os.path.abspath(__file__))


def main() -> None:
    model = YOLO(os.path.join(_HERE, "runs", "anime_animal_v1", "weights", "best.pt"))
    model.train(
        data=os.path.join(_HERE, "dataset_anime_animal_ft", "data.yaml"),
        epochs=40,
        imgsz=320,
        batch=32,
        device=0,
        workers=0,  # Windows 下避免多进程 dataloader 冻结
        project=os.path.join(_HERE, "runs"),
        name="anime_animal_v2",
        exist_ok=True,
        seed=42,
        verbose=True,
    )
    print("best:", os.path.join(_HERE, "runs", "anime_animal_v2", "weights", "best.pt"))


if __name__ == "__main__":
    main()
