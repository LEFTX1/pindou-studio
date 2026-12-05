# -*- coding: utf-8 -*-
"""
豆绘工坊（Pindou Studio）FastAPI 应用装配入口。
装配静态前端与按领域拆分的 API 路由（studio_router / ai_router）。
"""

from __future__ import annotations

from pathlib import Path

from fastapi import FastAPI
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles

from .routers.ai_router import router as ai_router
from .routers.studio_router import GALLERY_ROOT, router as studio_router

APP_DIR = Path(__file__).resolve().parent
STATIC_DIR = APP_DIR / "static"

app = FastAPI(title="豆绘工坊 · 国内标准拼豆 Studio", version="1.0.0")
app.mount("/static", StaticFiles(directory=str(STATIC_DIR)), name="static")
app.include_router(studio_router)
app.include_router(ai_router)


@app.get("/")
def serve_index() -> FileResponse:
    return FileResponse(STATIC_DIR / "index.html")


@app.get("/favicon.ico", include_in_schema=False)
def serve_favicon_ico() -> FileResponse:
    return FileResponse(STATIC_DIR / "favicon.ico", media_type="image/x-icon")


@app.get("/favicon.svg", include_in_schema=False)
def serve_favicon_svg() -> FileResponse:
    return FileResponse(STATIC_DIR / "favicon.svg", media_type="image/svg+xml")


__all__ = ["GALLERY_ROOT", "app"]
