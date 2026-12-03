# -*- coding: utf-8 -*-
"""用合成二次元动物脸数据集微调 yolov8n（RTX 5070）。"""

from __future__ import annotations

import os
import sys

from ultralytics import YOLO

_HERE = os.path.dirname(os.path.abspath(__file__))
_DATA = os.path.join(_HERE, "dataset_anime_animal", "data.yaml")
_OUT = os.path.join(_HERE, "runs")


def main(epochs: int = 60, imgsz: int = 320, batch: int = 32):
    model = YOLO("yolov8n.pt")  # 首次会自动下载 COCO 预训练权重
    model.train(
        data=_DATA,
        epochs=epochs,
        imgsz=imgsz,
        batch=batch,
        device=0,
        workers=4,
        project=_OUT,
        name="anime_animal_v1",
        exist_ok=True,
        verbose=True,
        seed=42,
    )
    print("best:", os.path.join(_OUT, "anime_animal_v1", "weights", "best.pt"))


if __name__ == "__main__":
    main()
