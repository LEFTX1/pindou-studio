# -*- coding: utf-8 -*-
"""
启动「豆绘工坊 · 每次交付前后效果回溯对比馆」本地静态 HTTP 服务，
自动寻找可用端口并输出标准 URL，避免硬编码端口冲突。
"""

from __future__ import annotations

import functools
import http.server
import socketserver
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DELIVERIES_DIR = ROOT / "deliveries"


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
        ".svg": "image/svg+xml",
    }

    def end_headers(self) -> None:
        self.send_header("Cache-Control", "no-store")
        super().end_headers()


class ReusableTCPServer(socketserver.ThreadingMixIn, socketserver.TCPServer):
    allow_reuse_address = True
    daemon_threads = True


def main() -> None:
    if not DELIVERIES_DIR.is_dir():
        raise SystemExit(f"目录不存在: {DELIVERIES_DIR}")

    handler = functools.partial(QuietHandler, directory=str(DELIVERIES_DIR))
    server = None
    bound_port = 0
    for port in range(18320, 18360):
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
