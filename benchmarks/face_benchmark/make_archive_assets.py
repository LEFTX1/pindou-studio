# -*- coding: utf-8 -*-
"""生成交付档案用图：真实人脸指标柱状图 + 三联对照拼接总览。"""

from __future__ import annotations

import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
import numpy as np  # noqa: E402
from PIL import Image  # noqa: E402

_HERE = os.path.dirname(os.path.abspath(__file__))
_PROJ = os.path.abspath(os.path.join(_HERE, "..", ".."))
_ASSET = os.path.join(_PROJ, "deliveries", "assets", "v2.4.1-face-landmarks")


def make_chart(out_png: str) -> None:
    labels = ["Eye", "Catchlight", "Brow", "Lip"]
    old = [71.4, 0.0, 64.3, 57.1]
    new = [85.7, 40.0, 71.4, 57.1]
    x = np.arange(len(labels))
    w = 0.38
    fig, ax = plt.subplots(figsize=(8, 4.6), dpi=110)
    ax.bar(x - w / 2, old, w, label="Baseline (blob-guess)", color="#c9a06b")
    ax.bar(x + w / 2, new, w, label="New (landmark-guided)", color="#2e7d6b")
    for i, (a, b) in enumerate(zip(old, new)):
        ax.text(i - w / 2, a + 1.5, f"{a:.0f}%", ha="center", fontsize=10)
        ax.text(i + w / 2, b + 1.5, f"{b:.0f}%", ha="center", fontsize=10, fontweight="bold")
    ax.set_xticks(x)
    ax.set_xticklabels(labels, fontsize=12)
    ax.set_ylim(0, 100)
    ax.set_ylabel("Feature preservation (%)", fontsize=11)
    ax.set_title("Real-face 52x52 feature preservation: baseline vs landmark-guided (7 public-domain portraits)", fontsize=11)
    ax.legend(fontsize=10)
    ax.spines[["top", "right"]].set_visible(False)
    fig.tight_layout()
    fig.savefig(out_png, bbox_inches="tight")
    plt.close(fig)


def make_showcase(out_png: str) -> None:
    real_dir = os.path.join(_HERE, "out", "real")
    strips = []
    for name in ("05_obama_compare", "astronaut_compare", "04_mossell_compare"):
        p = os.path.join(real_dir, f"{name}.png")
        if os.path.exists(p):
            im = np.array(Image.open(p).convert("RGB"))
            strips.append(im)
    if not strips:
        return
    h = max(s.shape[0] for s in strips)
    resized = []
    for s in strips:
        nh = h
        nw = int(round(s.shape[1] * nh / s.shape[0]))
        resized.append(np.array(Image.fromarray(s).resize((nw, nh), Image.Resampling.LANCZOS)))
    wmax = max(s.shape[1] for s in resized)
    canvas = np.ones((h * len(resized), wmax, 3), dtype=np.uint8) * 255
    for i, s in enumerate(resized):
        canvas[i * h:(i + 1) * h, : s.shape[1]] = s
    Image.fromarray(canvas, "RGB").save(out_png)


if __name__ == "__main__":
    os.makedirs(_ASSET, exist_ok=True)
    make_chart(os.path.join(_ASSET, "face_metric_chart.png"))
    make_showcase(os.path.join(_ASSET, "face_showcase.png"))
    print("assets written to", _ASSET)
