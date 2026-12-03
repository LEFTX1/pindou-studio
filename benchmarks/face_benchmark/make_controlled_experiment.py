# -*- coding: utf-8 -*-
"""
脸部五官算法 · 控制变量对比实验 → 自包含 HTML。

控制变量设计：
  自变量 1（算法开关，3 档）：
    A 无算法      = convert_image(use_face_landmarks=False)            —— 旧「暗斑猜眼」启发式
    B 关键点精修  = convert_image(use_face_landmarks=True)             —— 人脸关键点引导五官精修
    C 关键点+聚焦 = convert_image(use_face_landmarks=True, focus_face=True) —— 精修 + 自动裁脸放大
  自变量 2（格子数，4 档）：36×48 / 52×52 / 72×72 / 96×96

控制住其余变量：同一张原图、max_colors=32、style=photo_refined 全程固定。

因变量：
  视觉矩阵（每张测试图：格子数 × 算法 的拼豆图）
  量化指标（眼保持率 / 白高光 / 眉保持率 / 唇保持率，用检测关键点自标注）
"""

from __future__ import annotations

import base64
import io
import os
import sys

import numpy as np
from PIL import Image

_HERE = os.path.dirname(os.path.abspath(__file__))
_PROJ = os.path.abspath(os.path.join(_HERE, "..", ".."))
sys.path.insert(0, os.path.join(_PROJ, "web-studio"))

from skimage import data as skdata  # noqa: E402
from pindou_core.face_landmarks import detect_all_faces  # noqa: E402
from pindou_core.palette import get_palette_maps  # noqa: E402
from pindou_core.pipeline import convert_image  # noqa: E402

_FULL_PAL, _CODE_TO_ENTRY, _CODE_TO_IDX, _PAL_LAB, _ = get_palette_maps()
_CODE_LUM = {e["code"]: 0.299 * e["rgb"][0] + 0.587 * e["rgb"][1] + 0.114 * e["rgb"][2] for e in _FULL_PAL}

OUT_DIR = os.path.join(_HERE, "out", "controlled")


def _render_grid(grid, cell_px=6):
    h, w = len(grid), len(grid[0])
    img = np.zeros((h * cell_px, w * cell_px, 3), dtype=np.uint8)
    for r in range(h):
        for c in range(w):
            code = grid[r][c]
            rgb = _CODE_TO_ENTRY[code]["rgb"] if code else (232, 232, 232)
            img[r * cell_px:(r + 1) * cell_px, c * cell_px:(c + 1) * cell_px] = rgb
    return img


def _is_dark(code):
    return code is not None and _CODE_LUM.get(code, 255.0) < 85.0


def _is_white(code):
    if code is None:
        return False
    e = _CODE_TO_ENTRY.get(code)
    return e is not None and min(e["rgb"]) >= 220


def _is_reddish(code):
    if code is None:
        return False
    e = _CODE_TO_ENTRY.get(code)
    if e is None:
        return False
    r, g, b = e["rgb"]
    lum = 0.299 * r + 0.587 * g + 0.114 * b
    return r > g + 18 and r > b + 18 and 50.0 < lum < 210.0


def _fit_to_grid(pt_xy, sw, sh, tw, th, scale=8):
    cw, ch = tw * scale, th * scale
    s = min(cw / max(1.0, sw), ch / max(1.0, sh))
    ox, oy = (cw - sw * s) / 2.0, (ch - sh * s) / 2.0
    return (pt_xy[1] * s + oy) / scale, (pt_xy[0] * s + ox) / scale


def _near(grid, r, c, pred, radius=1):
    for dr in range(-radius, radius + 1):
        for dc in range(-radius, radius + 1):
            if 0 <= r + dr < len(grid) and 0 <= c + dc < len(grid[0]):
                if pred(grid[r + dr][c + dc]):
                    return True
    return False


def _evaluate(grid, faces, sw, sh, tw, th):
    """用检测到的关键点自标注，算眼/高光/眉/唇保持率（同构图才可比）。"""
    if not faces:
        return None
    f = faces[0]
    le_r, le_c = _fit_to_grid((f.le[0], f.le[1]), sw, sh, tw, th)
    re_r, re_c = _fit_to_grid((f.re[0], f.re[1]), sw, sh, tw, th)
    eye_sep = abs(le_c - re_c)

    eye_pres = 0.0
    for r, c in ((int(round(le_r)), int(round(le_c))), (int(round(re_r)), int(round(re_c)))):
        if _near(grid, r, c, _is_dark):
            eye_pres += 1
    eye_pres /= 2.0

    catch = None
    if eye_sep >= 3.0:
        catch = 0.0
        for r, c in ((int(round(le_r)), int(round(le_c))), (int(round(re_r)), int(round(re_c)))):
            if _near(grid, r - 1, c - 1, _is_white):
                catch += 1
        catch /= 2.0

    brow_pres = 0.0
    for bx, by in ((f.brow_le[0], f.brow_le[1]), (f.brow_re[0], f.brow_re[1])):
        br, bc = _fit_to_grid((bx, by), sw, sh, tw, th)
        if _near(grid, int(round(br)), int(round(bc)), _is_dark):
            brow_pres += 1
    brow_pres /= 2.0

    mx = (f.lmouth[0] + f.rmouth[0]) / 2.0
    my = (f.lmouth[1] + f.rmouth[1]) / 2.0
    mr, mc = _fit_to_grid((mx, my), sw, sh, tw, th)
    mouth_pres = 1.0 if _near(grid, int(round(mr)), int(round(mc)), _is_reddish) else 0.0

    return {"eye": eye_pres, "catch": catch, "brow": brow_pres, "mouth": mouth_pres}


def _b64(png_bytes):
    return "data:image/png;base64," + base64.b64encode(png_bytes).decode("ascii")


def _png_b64(rgb_img):
    buf = io.BytesIO()
    Image.fromarray(rgb_img).save(buf, format="PNG")
    return _b64(buf.getvalue())


def build():
    os.makedirs(OUT_DIR, exist_ok=True)

    # ---- 测试图（真实人脸 + 二次元）----
    astronaut = np.asarray(skdata.astronaut())
    obama = np.asarray(Image.open(os.path.join(_HERE, "real_faces", "05_obama.jpg")).convert("RGB"))
    import glob
    anime_girl = np.asarray(Image.open([f for f in glob.glob(os.path.join(_HERE, "anime_samples", "*.png")) if "gir" in f][0]).convert("RGB"))
    anime_cat = np.asarray(Image.open([f for f in glob.glob(os.path.join(_HERE, "anime_samples", "*.png")) if "chibi" in f][0]).convert("RGB"))

    test_cases = [
        ("真人 · astronaut", astronaut),
        ("真人 · Obama", obama),
        ("二次元人物", anime_girl),
        ("二次元动物", anime_cat),
    ]

    grid_sizes = [(36, 48), (52, 52), (72, 72), (96, 96)]
    variants = [
        ("无算法", dict(use_face_landmarks=False, focus_face=False)),
        ("关键点精修", dict(use_face_landmarks=True, focus_face=False)),
        ("关键点+聚焦", dict(use_face_landmarks=True, focus_face=True)),
    ]

    # ---- 遍历生成 ----
    # matrix[name][tw_th][variant] = (b64_png, metrics)
    matrix = {}
    metrics_rows = []  # 用于指标表：同构图（无算法 vs 关键点精修）

    for name, arr in test_cases:
        img = Image.fromarray(arr, "RGB")
        sw, sh = arr.shape[0], arr.shape[1]
        faces_full = detect_all_faces(arr)  # 整张图检测关键点（用于指标自标注）
        matrix[name] = {}
        for (tw, th) in grid_sizes:
            key = f"{tw}×{th}"
            matrix[name][key] = {}
            for vname, kw in variants:
                res = convert_image(img, mode="photo_fusion", target_w=tw, target_h=th,
                                    max_colors=32, **kw)
                grid = res["grid"]
                rgb = _render_grid(grid, cell_px=6)
                matrix[name][key][vname] = _png_b64(rgb)
            # 指标：同构图（无算法 vs 关键点精修），用整张图检测的关键点
            base = convert_image(img, mode="photo_fusion", target_w=tw, target_h=th,
                                 max_colors=32, use_face_landmarks=False)["grid"]
            lm = convert_image(img, mode="photo_fusion", target_w=tw, target_h=th,
                               max_colors=32, use_face_landmarks=True)["grid"]
            m_base = _evaluate(base, faces_full, sw, sh, tw, th)
            m_lm = _evaluate(lm, faces_full, sw, sh, tw, th)
            metrics_rows.append((name, key, m_base, m_lm))

    # ---- 生成 HTML ----
    html = _render_html(test_cases, grid_sizes, variants, matrix, metrics_rows)
    html_path = os.path.join(OUT_DIR, "controlled_experiment.html")
    with open(html_path, "w", encoding="utf-8") as f:
        f.write(html)
    print("HTML written:", html_path, f"({os.path.getsize(html_path)//1024} KB)")
    return html_path


def _pct(v):
    return "-" if v is None else f"{v * 100:.0f}%"


def _render_html(test_cases, grid_sizes, variants, matrix, metrics_rows):
    # 指标汇总表
    metric_table_rows = []
    for name, key, m_base, m_lm in metrics_rows:
        if m_base is None or m_lm is None:
            continue
        def cells(m):
            return (
                f"<td>{_pct(m['eye'])}</td><td>{_pct(m['catch'])}</td>"
                f"<td>{_pct(m['brow'])}</td><td>{_pct(m['mouth'])}</td>"
            )
        metric_table_rows.append(
            f"<tr><td class='lbl'>{name}</td><td class='mono'>{key}</td>{cells(m_base)}{cells(m_lm)}</tr>"
        )

    # 视觉矩阵
    sections = []
    for name, _arr in test_cases:
        rows_html = []
        for (tw, th) in grid_sizes:
            key = f"{tw}×{th}"
            tds = [f"<th class='mono'>{key}</th>"]
            for vname, _kw in variants:
                src = matrix[name][key][vname]
                tds.append(f"<td class='cell'><img src='{src}' alt='{name} {key} {vname}'></td>")
            rows_html.append("<tr>" + "".join(tds) + "</tr>")
        header = "<tr><th></th>" + "".join(f"<th>{v[0]}</th>" for v in variants) + "</tr>"
        sections.append(
            f"<section><h3>{name}</h3>"
            f"<table class='matrix'>{header}{''.join(rows_html)}</table></section>"
        )

    return f"""<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>脸部五官算法 · 控制变量对比实验</title>
<style>
  :root {{ --bg:#faf8f4; --card:#ffffff; --ink:#2b2a27; --muted:#6b6862; --line:#e7e2d8; --accent:#c2410c; --good:#0f6e56; }}
  * {{ box-sizing:border-box; }}
  body {{ margin:0; background:var(--bg); color:var(--ink); font-family:-apple-system,'Segoe UI','PingFang SC','Microsoft YaHei',sans-serif; line-height:1.6; padding:28px 20px 60px; }}
  .wrap {{ max-width:1180px; margin:0 auto; }}
  h1 {{ font-size:24px; font-weight:600; margin:0 0 6px; }}
  .sub {{ color:var(--muted); font-size:14px; margin:0 0 20px; }}
  .card {{ background:var(--card); border:1px solid var(--line); border-radius:12px; padding:20px; margin:18px 0; }}
  h2 {{ font-size:18px; font-weight:600; margin:0 0 12px; }}
  h3 {{ font-size:15px; font-weight:600; margin:22px 0 10px; }}
  table {{ border-collapse:collapse; width:100%; }}
  th, td {{ border:1px solid var(--line); padding:6px 10px; font-size:13px; text-align:center; }}
  th {{ background:#f3efe7; font-weight:600; }}
  .lbl {{ text-align:left; }}
  .mono {{ font-family:ui-monospace,SFMono-Regular,Menlo,monospace; font-size:12px; }}
  table.matrix img {{ width:100%; max-width:180px; height:auto; display:block; border-radius:6px; }}
  table.matrix td.cell {{ padding:4px; }}
  table.matrix th {{ font-size:12px; }}
  .vars {{ display:flex; gap:10px; flex-wrap:wrap; margin-top:6px; }}
  .pill {{ background:#f3efe7; border:1px solid var(--line); border-radius:20px; padding:4px 12px; font-size:12px; color:var(--muted); }}
  .good {{ color:var(--good); font-weight:600; }}
  .legend {{ font-size:12px; color:var(--muted); margin-top:8px; }}
</style>
</head>
<body>
<div class="wrap">
  <h1>脸部五官算法 · 控制变量对比实验</h1>
  <p class="sub">固定原图与配色上限（max_colors=32），仅改变「算法开关」与「格子数」两个自变量，观察五官还原差异。</p>

  <div class="card">
    <h2>实验设计（控制变量）</h2>
    <div class="vars">
      <span class="pill">自变量 A · 算法：无算法 / 关键点精修 / 关键点+聚焦</span>
      <span class="pill">自变量 B · 格子数：36×48 / 52×52 / 72×72 / 96×96</span>
      <span class="pill">控制：原图、max_colors=32、style 全程固定</span>
    </div>
    <p class="legend">「无算法」= 旧暗斑猜眼启发式；「关键点精修」= 人脸关键点引导五官锁色；「关键点+聚焦」= 精修 + 自动裁脸放大。格子数越大，每颗豆对应的原图像素越少、细节越足；格子数越小，五官越容易糊，是检验算法「保五官」能力的关键档位。</p>
  </div>

  <div class="card">
    <h2>量化指标（眼保持 / 白高光 / 眉保持 / 唇保持，检测关键点自标注）</h2>
    <table>
      <thead>
        <tr><th rowspan="2">测试图</th><th rowspan="2">格子</th>
            <th colspan="4">无算法（旧启发式）</th><th colspan="4">关键点精修（新算法）</th></tr>
        <tr><th>眼</th><th>高光</th><th>眉</th><th>唇</th><th>眼</th><th>高光</th><th>眉</th><th>唇</th></tr>
      </thead>
      <tbody>{''.join(metric_table_rows)}</tbody>
    </table>
    <p class="legend">同构图（不裁脸）下对比，眼/眉/唇为「对应位置出现目标色豆」的比例，高光仅在眼睛 ≥3 格时统计（"-" 表示该档物理上放不下双色）。</p>
  </div>

  <h2>视觉对比矩阵（行 = 格子数，列 = 算法）</h2>
  {''.join(sections)}

  <p class="legend">每张拼豆图左到右 = 无算法 → 关键点精修 → 关键点+聚焦。重点看低格数（36/52）下眼睛是否有黑瞳+白高光、唇是否红润、肤色是否还原；「关键点+聚焦」列因裁脸构图不同，五官整体更大。</p>
</div>
</body>
</html>"""


if __name__ == "__main__":
    build()
