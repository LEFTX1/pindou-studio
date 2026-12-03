# -*- coding: utf-8 -*-
"""从 Safebooru 下载公开的动漫动物脸图（非商用，仅用于本地训练）。"""

from __future__ import annotations

import json
import os
import time
import urllib.parse
import urllib.request

_HERE = os.path.dirname(os.path.abspath(__file__))
_OUT = os.path.join(_HERE, "real_anime_animals")

# 目标：动漫动物脸。标签组合（solo=单一主体，rating:safe 已默认）
TAG_GROUPS = [
    "cat_ears solo",
    "dog_ears solo",
    "rabbit_ears solo",
    "animal_ears solo",
    "bear_ears solo",
    "kemono solo",
    "cat solo animal",
]


def _fetch(url: str, tries: int = 3) -> bytes:
    for i in range(tries):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0 pindou-face-benchmark"})
            with urllib.request.urlopen(req, timeout=20) as r:
                return r.read()
        except Exception:
            time.sleep(0.6 * (i + 1))
    return b""


def download(total: int = 300, per_tag: int = 45) -> int:
    os.makedirs(_OUT, exist_ok=True)
    seen: set[str] = set()
    saved = 0
    for tags in TAG_GROUPS:
        page = 0
        got = 0
        while got < per_tag and page < 5 and saved < total:
            q = urllib.parse.urlencode({"page": "dapi", "s": "post", "q": "index", "tags": tags, "limit": 100, "json": 1, "pid": page})
            data = _fetch("https://safebooru.org/index.php?" + q)
            if not data:
                break
            try:
                posts = json.loads(data.decode("utf-8", "ignore"))
            except Exception:
                break
            if not posts:
                break
            for p in posts:
                if saved >= total:
                    break
                url = p.get("sample_url") or p.get("file_url")
                if not url or url in seen:
                    continue
                ext = os.path.splitext(urllib.parse.urlparse(url).path)[1] or ".jpg"
                if ext.lower() not in (".jpg", ".jpeg", ".png"):
                    continue
                seen.add(url)
                body = _fetch(url)
                if not body:
                    continue
                fn = os.path.join(_OUT, f"anime_{saved:04d}{ext}")
                with open(fn, "wb") as f:
                    f.write(body)
                saved += 1
                got += 1
            page += 1
            time.sleep(0.3)
    return saved


if __name__ == "__main__":
    n = download()
    print("downloaded:", n)
