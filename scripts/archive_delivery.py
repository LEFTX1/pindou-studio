# -*- coding: utf-8 -*-
"""
将 `deliveries/data/deliveries.json` 同步为零跨域依赖的 `deliveries/data/deliveries.js`，
并支持命令行一键追加新的版本交付档案，确保后续每次任务交付均可永久回溯对比。
"""

from __future__ import annotations

import argparse
import json
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JSON_PATH = ROOT / "deliveries" / "data" / "deliveries.json"
JS_PATH = ROOT / "deliveries" / "data" / "deliveries.js"


def normalize_case_codes(records: list[dict]) -> list[dict]:
    """Ensure every matrix, comparison and showcase item has a persistent short code."""
    for rec in records:
        for idx, mat in enumerate(rec.get("matrices") or [], start=1):
            mat.setdefault("code", f"M{idx:02d}")
        for idx, comp in enumerate(rec.get("comparisons") or [], start=1):
            comp.setdefault("code", f"{idx:02d}")
        for idx, item in enumerate(rec.get("showcase") or [], start=1):
            item.setdefault("code", f"S{idx:02d}")
    return records


def sync_js(records: list[dict]) -> None:
    JS_PATH.parent.mkdir(parents=True, exist_ok=True)
    payload = "window.PINDOU_DELIVERIES = " + json.dumps(records, ensure_ascii=False, indent=2) + ";\n"
    JS_PATH.write_text(payload, encoding="utf-8")


def main() -> None:
    ap = argparse.ArgumentParser(description="管理与同步豆绘工坊交付对比档案")
    ap.add_argument("--sync-only", action="store_true", help="仅将 deliveries.json 同步生成 deliveries.js")
    ap.add_argument("--add-json", help="追加/更新一条交付记录 JSON 文件路径")
    args = ap.parse_args()

    records: list[dict] = []
    if JSON_PATH.is_file():
        records = json.loads(JSON_PATH.read_text(encoding="utf-8"))

    if args.add_json:
        new_item = json.loads(Path(args.add_json).read_text(encoding="utf-8"))
        new_item.setdefault("date", datetime.now().strftime("%Y-%m-%d %H:%M"))
        records = [r for r in records if r.get("id") != new_item.get("id")]
        records.insert(0, new_item)

    normalize_case_codes(records)
    if args.add_json or JSON_PATH.is_file():
        JSON_PATH.write_text(json.dumps(records, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    sync_js(records)
    print(f"已同步交付档案：{len(records)} 个版本 -> {JS_PATH}")


if __name__ == "__main__":
    main()
