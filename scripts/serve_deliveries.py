# -*- coding: utf-8 -*-
"""
启动「豆绘工坊 · 每次交付前后效果回溯对比馆」本地静态 HTTP 服务，
支持 `/api/reviews` 本地互动评审意见自动持久化，自动寻找可用端口并输出标准 URL。
"""

from __future__ import annotations

import argparse
import functools
import http.server
import json
import os
from pathlib import Path
import socketserver
import tempfile

ROOT = Path(__file__).resolve().parent.parent
DELIVERIES_DIR = ROOT / "deliveries"
DEFAULT_REVIEWS_PATH = DELIVERIES_DIR / "data" / "user_reviews.json"
MAX_REVIEW_BODY_BYTES = 2 * 1024 * 1024


class QuietHandler(http.server.SimpleHTTPRequestHandler):
    extensions_map = {
        **http.server.SimpleHTTPRequestHandler.extensions_map,
        ".html": "text/html; charset=utf-8",
        ".css": "text/css; charset=utf-8",
        ".js": "application/javascript; charset=utf-8",
        ".json": "application/json; charset=utf-8",
        ".png": "image/png",
        ".jpg": "image/jpeg",
        ".pdf": "application/pdf",
        ".svg": "image/svg+xml; charset=utf-8",
        ".ico": "image/x-icon",
    }
    reviews_path: Path = DEFAULT_REVIEWS_PATH

    def end_headers(self) -> None:
        self.send_header("Cache-Control", "no-store")
        super().end_headers()

    def _send_json(self, status: int, payload: object) -> None:
        raw = json.dumps(payload, ensure_ascii=False, indent=2).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)

    def do_GET(self) -> None:
        clean_path = self.path.split("?", 1)[0]
        if clean_path == "/api/reviews":
            target = Path(self.reviews_path)
            data: dict[str, object] = {}
            if target.is_file():
                try:
                    loaded = json.loads(target.read_text(encoding="utf-8"))
                    if isinstance(loaded, dict):
                        data = loaded
                except Exception:
                    data = {}
            self._send_json(200, data)
            return
        super().do_GET()

    def do_POST(self) -> None:
        clean_path = self.path.split("?", 1)[0]
        if clean_path != "/api/reviews":
            self._send_json(404, {"ok": False, "error": "Not found"})
            return

        try:
            length = int(self.headers.get("Content-Length", "0"))
        except ValueError:
            self._send_json(400, {"ok": False, "error": "Invalid Content-Length"})
            return

        if length < 0 or length > MAX_REVIEW_BODY_BYTES:
            self._send_json(413, {"ok": False, "error": "Payload too large"})
            return

        body = self.rfile.read(length) if length > 0 else b"{}"
        try:
            parsed = json.loads(body.decode("utf-8"))
        except Exception:
            self._send_json(400, {"ok": False, "error": "Invalid JSON"})
            return

        if not isinstance(parsed, dict):
            self._send_json(400, {"ok": False, "error": "JSON root must be an object"})
            return

        target = Path(self.reviews_path)
        target.parent.mkdir(parents=True, exist_ok=True)
        tmp_fd, tmp_name = tempfile.mkstemp(prefix=".reviews_", suffix=".tmp", dir=str(target.parent))
        try:
            with os.fdopen(tmp_fd, "w", encoding="utf-8") as fh:
                json.dump(parsed, fh, ensure_ascii=False, indent=2)
                fh.write("\n")
            os.replace(tmp_name, target)
        except Exception:
            if os.path.exists(tmp_name):
                os.unlink(tmp_name)
            raise

        self._send_json(200, {"ok": True, "count": len(parsed)})


class ReusableTCPServer(socketserver.ThreadingMixIn, socketserver.TCPServer):
    allow_reuse_address = True
    daemon_threads = True


def main(argv: list[str] | None = None) -> None:
    ap = argparse.ArgumentParser(description="启动豆绘工坊交付对比档案本地 HTTP 服务")
    ap.add_argument("--port", type=int, default=18320, help="首选监听端口（默认 18320）")
    args = ap.parse_args(argv)

    if not DELIVERIES_DIR.is_dir():
        raise SystemExit(f"目录不存在: {DELIVERIES_DIR}")

    handler = functools.partial(QuietHandler, directory=str(DELIVERIES_DIR))
    server = None
    bound_port = 0
    candidate_ports = [args.port] + [p for p in range(18320, 18360) if p != args.port]
    for port in candidate_ports:
        try:
            server = ReusableTCPServer(("127.0.0.1", port), handler)
            bound_port = port
            break
        except OSError:
            continue

    if server is None:
        server = ReusableTCPServer(("127.0.0.1", 0), handler)
        bound_port = server.server_address[1]

    print(f"PINDOU_DELIVERY_URL=http://127.0.0.1:{bound_port}/", flush=True)
    print(f"SERVING_DIR={DELIVERIES_DIR}", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
