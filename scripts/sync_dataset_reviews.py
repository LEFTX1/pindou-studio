# -*- coding: utf-8 -*-
"""
将 `deliveries/data/user_reviews.json` 中人工逐样本终审结果（Gold / Rework / Drop + 原因标签）
同步写入 `datasets/human_face_refine/<sample_id>/meta.json` 并重编 `manifest.json`。
"""

from __future__ import annotations

import argparse
from collections import Counter
from datetime import datetime
import json
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_DATASET_DIR = ROOT / "datasets" / "human_face_refine"
DEFAULT_REVIEWS_PATH = ROOT / "deliveries" / "data" / "user_reviews.json"

_VALID_STATUSES = {"pending_review", "gold", "rework", "drop_source"}


def _pick_preferred_review(entries: list[dict[str, Any]]) -> dict[str, Any]:
    """同一 sampleId 若在矩阵和对比卡都有评价，优先取已定案状态且时间戳较新的一条。"""
    def _rank(item: dict[str, Any]) -> tuple[int, int, str]:
        has_ds = 1 if item.get("datasetStatus") in _VALID_STATUSES else 0
        has_verdict = 1 if item.get("verdict") else 0
        return (has_ds, has_verdict, str(item.get("updatedAt") or ""))

    return max(entries, key=_rank)


def sync_dataset_reviews(
    dataset_dir: Path | str = DEFAULT_DATASET_DIR,
    reviews_path: Path | str = DEFAULT_REVIEWS_PATH,
) -> dict[str, Any]:
    ds_root = Path(dataset_dir)
    rev_file = Path(reviews_path)

    reviews_by_sample: dict[str, list[dict[str, Any]]] = {}
    if rev_file.is_file():
        try:
            raw_reviews = json.loads(rev_file.read_text(encoding="utf-8"))
        except Exception:
            raw_reviews = {}
        if isinstance(raw_reviews, dict):
            for entry in raw_reviews.values():
                if not isinstance(entry, dict):
                    continue
                sid = str(entry.get("sampleId") or "").strip()
                if sid:
                    reviews_by_sample.setdefault(sid, []).append(entry)

    samples_summary: list[dict[str, Any]] = []
    status_counts: Counter[str] = Counter()
    bucket_counts: Counter[str] = Counter()
    source_counts: Counter[str] = Counter()
    axis_counts: dict[str, Counter[str]] = {
        "size": Counter(),
        "gaze": Counter(),
        "color": Counter(),
        "state": Counter(),
    }

    if ds_root.is_dir():
        for sdir in sorted(p for p in ds_root.iterdir() if p.is_dir()):
            meta_path = sdir / "meta.json"
            if not meta_path.is_file():
                continue
            meta = json.loads(meta_path.read_text(encoding="utf-8"))
            sample_id = str(meta.get("sample_id") or sdir.name)
            matched = reviews_by_sample.get(sample_id)
            if matched:
                chosen = _pick_preferred_review(matched)
                ds_status = str(chosen.get("datasetStatus") or "").strip()
                if ds_status in {"gold", "rework", "drop_source"}:
                    meta["dataset_status"] = ds_status
                elif chosen.get("verdict") == "after" and meta.get("dataset_status") == "pending_review":
                    meta["dataset_status"] = "pending_review"
                meta["review_verdict"] = str(chosen.get("verdict") or "")
                meta["review_tags"] = [str(t) for t in (chosen.get("tags") or [])]
                meta["review_reason"] = str(chosen.get("reason") or "")
                meta["reviewed_at"] = str(chosen.get("updatedAt") or "")
                meta_path.write_text(json.dumps(meta, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

            cur_status = str(meta.get("dataset_status") or "pending_review")
            cur_bucket = str(meta.get("scale_bucket") or "unknown")
            cur_source = str(meta.get("source_type") or "unknown")
            status_counts[cur_status] += 1
            bucket_counts[cur_bucket] += 1
            source_counts[cur_source] += 1

            axes = meta.get("eye_axes") or {}
            if isinstance(axes, dict):
                for ax_key, cnt in axis_counts.items():
                    val = str(axes.get(ax_key) or "").strip()
                    if val:
                        cnt[val] += 1

            samples_summary.append(
                {
                    "sample_id": sample_id,
                    "person_id": meta.get("person_id", ""),
                    "dataset_status": cur_status,
                    "source_type": cur_source,
                    "scale_bucket": cur_bucket,
                    "d_eye_cells": meta.get("d_eye_cells"),
                    "grid_size": [meta.get("width"), meta.get("height")],
                    "edit_roi": meta.get("edit_roi"),
                    "inside_diff": meta.get("inside_diff", 0),
                    "outside_diff": meta.get("outside_diff", 0),
                    "eye_axes": axes,
                    "eye_tags": meta.get("eye_tags", []),
                    "review_verdict": meta.get("review_verdict", ""),
                    "review_reason": meta.get("review_reason", ""),
                }
            )

    manifest = {
        "schema_version": 1,
        "updated_at": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "total_samples": len(samples_summary),
        "counts_by_status": dict(sorted(status_counts.items())),
        "counts_by_scale_bucket": dict(sorted(bucket_counts.items())),
        "counts_by_source_type": dict(sorted(source_counts.items())),
        "counts_by_eye_axis": {k: dict(sorted(v.items())) for k, v in axis_counts.items()},
        "samples": samples_summary,
    }
    ds_root.mkdir(parents=True, exist_ok=True)
    (ds_root / "manifest.json").write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return manifest


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description="同步人工评审至 human_face_refine 数据集并更新 manifest.json")
    ap.add_argument("--dataset-dir", default=str(DEFAULT_DATASET_DIR), help="数据集目录")
    ap.add_argument("--reviews", default=str(DEFAULT_REVIEWS_PATH), help="user_reviews.json 路径")
    args = ap.parse_args(argv)
    manifest = sync_dataset_reviews(Path(args.dataset_dir), Path(args.reviews))
    print(
        f"已同步数据集清单：{manifest['total_samples']} 个样本 | "
        f"状态={manifest['counts_by_status']} | 尺度={manifest['counts_by_scale_bucket']}"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
