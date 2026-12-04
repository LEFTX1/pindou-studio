# -*- coding: utf-8 -*-
"""
统一标准 core (`pindou_core`) 与 `豆绘工坊` FastAPI 后端自动化测试套件。
"""

from __future__ import annotations

import io
import json
from pathlib import Path
import sys
import unittest

from fastapi.testclient import TestClient
from PIL import Image

WEB_STUDIO_ROOT = Path(__file__).resolve().parent.parent
REPO_ROOT = WEB_STUDIO_ROOT.parent
if str(WEB_STUDIO_ROOT) not in sys.path:
    sys.path.insert(0, str(WEB_STUDIO_ROOT))

from app.server import GALLERY_ROOT, app  # noqa: E402
from pindou_core import (  # noqa: E402
    DOMESTIC_BRANDS,
    calc_physical_spec,
    compute_bom,
    convert_image,
    export_bom_csv_bytes,
    load_pindou_json,
    load_standard_palette,
    normalize_mard_code,
    render_baked_preview_jpg,
    render_brand_sheet_png,
    save_pindou_json,
    translate_code,
)


def _find_sample_image() -> Path:
    builtin_demo = REPO_ROOT / "android-app" / "app" / "src" / "main" / "assets" / "samples" / "demo_cat.jpg"
    if builtin_demo.is_file():
        return builtin_demo
    candidates = sorted((REPO_ROOT / "inputs").glob("*.*"))
    for p in candidates:
        if p.suffix.lower() in (".jpg", ".jpeg", ".png", ".webp"):
            return p
    raise FileNotFoundError("未找到可用于测试的样本图片")


class TestPindouCoreAndApp(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.client = TestClient(app)
        cls.sample_image = _find_sample_image()

    def test_palette_221_five_brands_complete(self) -> None:
        pal = load_standard_palette()
        self.assertEqual(len(pal), 221)
        for entry in pal:
            self.assertEqual(entry["code"], normalize_mard_code(entry["code"]))
            for brand in DOMESTIC_BRANDS:
                val = entry["brands"].get(brand, "")
                self.assertTrue(bool(val), f"{entry['code']} 缺少品牌 {brand} 映射")
        self.assertEqual(translate_code("A01", "COCO"), "E02")
        self.assertEqual(translate_code("H1", "漫漫"), "F1")
        self.assertEqual(translate_code("H5", "COCO"), "B06")

    def test_physical_spec_domestic_boards(self) -> None:
        spec52 = calc_physical_spec(52, 52, bead_mm=2.6, board_size=52)
        self.assertEqual(spec52["width_cm"], 13.5)
        self.assertEqual(spec52["height_cm"], 13.5)
        self.assertEqual(spec52["total_boards"], 1)
        self.assertTrue(spec52["fits_single_52"])

        spec72 = calc_physical_spec(72, 72, bead_mm=2.6, board_size=52)
        self.assertEqual(spec72["width_cm"], 18.7)
        self.assertEqual(spec72["boards_x"], 2)
        self.assertEqual(spec72["total_boards"], 4)

    def test_all_delivered_pindou_json_roundtrip(self) -> None:
        files = sorted(GALLERY_ROOT.rglob("*.pindou.json"))
        self.assertGreaterEqual(len(files), 4)
        for p in files:
            doc = load_pindou_json(p)
            self.assertGreater(doc["width"], 10)
            self.assertGreater(doc["height"], 10)
            bom = compute_bom(doc["grid"], brand="COCO")
            self.assertGreater(bom["total_beads"], 100)
            encoded = save_pindou_json(doc["grid"], name=doc["name"])
            re_doc = load_pindou_json(encoded)
            self.assertEqual(re_doc["grid"], doc["grid"])

    def test_pipeline_all_three_modes(self) -> None:
        img = Image.open(self.sample_image)
        for mode, outline in (("photo_fusion", False), ("cutout_outline", True), ("grid_extract", False)):
            res = convert_image(
                img,
                mode=mode,
                target_w=32,
                target_h=32,
                max_colors=12,
                suppress_green_cast=True,
                remove_bg=(mode == "cutout_outline"),
                add_outline=outline,
            )
            self.assertEqual(res["width"], 32)
            self.assertEqual(res["height"], 32)
            self.assertGreater(res["bead_count"], 50)
            limit = 13 if outline else 12
            self.assertLessEqual(res["color_count"], limit)

    def test_exports_render_cleanly(self) -> None:
        sample_grid = [
            ["H1", "H5", "A9", None],
            ["H5", "G10", "H1", "H5"],
            [None, "F10", "H16", None],
        ]
        png_bytes = render_brand_sheet_png(sample_grid, title="单元测试图纸", brand="漫漫", bead_mm=2.6)
        im_png = Image.open(io.BytesIO(png_bytes))
        self.assertEqual(im_png.format, "PNG")

        jpg_bytes = render_baked_preview_jpg(sample_grid, cell_px=14)
        im_jpg = Image.open(io.BytesIO(jpg_bytes))
        self.assertEqual(im_jpg.format, "JPEG")

        csv_text = export_bom_csv_bytes(sample_grid, brand="盼盼").decode("utf-8-sig")
        self.assertIn("当前品牌(盼盼)色号", csv_text)
        self.assertIn("MARD,COCO,漫漫,盼盼,咪小窝", csv_text)

    def test_fastapi_endpoints_end_to_end(self) -> None:
        r_home = self.client.get("/")
        self.assertEqual(r_home.status_code, 200)
        self.assertIn("豆绘工坊", r_home.text)

        r_std = self.client.get("/api/standards")
        self.assertEqual(r_std.status_code, 200)
        std = r_std.json()
        self.assertEqual(len(std["palette"]), 221)
        self.assertEqual(std["domestic_brands"], list(DOMESTIC_BRANDS))
        self.assertGreaterEqual(len(std["overseas_brands"]), 4)
        self.assertEqual(std["brands"], list(DOMESTIC_BRANDS) + list(std["overseas_brands"]))

        r_gal = self.client.get("/api/gallery")
        self.assertEqual(r_gal.status_code, 200)
        items = r_gal.json()["items"]
        self.assertGreaterEqual(len(items), 4)

        first_id = items[0]["id"]
        r_item = self.client.get(f"/api/gallery/{first_id}")
        self.assertEqual(r_item.status_code, 200)
        item_data = r_item.json()
        grid = item_data["grid"]

        with self.sample_image.open("rb") as fh:
            r_conv = self.client.post(
                "/api/convert",
                files={"file": (self.sample_image.name, fh, "image/jpeg")},
                data={"mode": "photo_fusion", "width": "29", "height": "29", "max_colors": "12", "brand": "COCO"},
            )
        self.assertEqual(r_conv.status_code, 200)
        conv = r_conv.json()
        self.assertEqual(conv["width"], 29)
        self.assertEqual(conv["bom"]["brand"], "COCO")

        small_grid = [row[:16] for row in grid[:16]]
        r_sheet = self.client.post("/api/export/sheet", json={"grid": small_grid, "title": "测试猫", "brand": "COCO"})
        self.assertEqual(r_sheet.status_code, 200)
        self.assertEqual(r_sheet.headers["content-type"], "image/png")

        r_baked = self.client.post("/api/export/baked", json={"grid": small_grid, "title": "测试猫"})
        self.assertEqual(r_baked.status_code, 200)
        self.assertEqual(r_baked.headers["content-type"], "image/jpeg")

        r_csv = self.client.post("/api/export/csv", json={"grid": small_grid, "title": "测试猫", "brand": "咪小窝"})
        self.assertEqual(r_csv.status_code, 200)
        self.assertIn("当前品牌(咪小窝)色号", r_csv.content.decode("utf-8-sig"))

        r_pindou = self.client.post(
            "/api/export/pindou",
            json={
                "grid": small_grid,
                "name": "测试导出",
                "edit_roi": [2, 2, 10, 10],
                "edit_norm_box": [0.125, 0.125, 0.625, 0.625],
            },
        )
        self.assertEqual(r_pindou.status_code, 200)
        p_json = json.loads(r_pindou.content.decode("utf-8"))
        self.assertEqual(p_json["schemaVersion"], 4)
        self.assertEqual(p_json["projects"][0]["settings"]["editRoi"], [2, 2, 10, 10])
        self.assertEqual(p_json["projects"][0]["settings"]["editNormBox"], [0.125, 0.125, 0.625, 0.625])

        import os
        import tempfile
        from pindou_mcp import SessionManager

        with tempfile.TemporaryDirectory() as tmp_mcp:
            prev_dir = os.environ.get("PINDOU_MCP_DATA_DIR")
            os.environ["PINDOU_MCP_DATA_DIR"] = tmp_mcp
            try:
                r_handoff = self.client.post(
                    "/api/mcp/handoff",
                    json={
                        "grid": small_grid,
                        "name": "局部精修交接测试",
                        "edit_roi": [2, 2, 10, 10],
                        "edit_norm_box": [0.125, 0.125, 0.625, 0.625],
                        "lock_edits": True,
                    },
                )
            finally:
                if prev_dir is None:
                    os.environ.pop("PINDOU_MCP_DATA_DIR", None)
                else:
                    os.environ["PINDOU_MCP_DATA_DIR"] = prev_dir
            self.assertEqual(r_handoff.status_code, 200)
            ho = r_handoff.json()
            self.assertTrue(ho["edit_roi_locked"])
            self.assertEqual(ho["edit_roi"], [2, 2, 10, 10])
            mgr = SessionManager(tmp_mcp)
            with self.assertRaisesRegex(ValueError, "Edit blocked"):
                mgr.paint_cells(ho["session_id"], [{"r": 0, "c": 0, "code": "H7"}])

    def test_pixel_cel_mode_and_pixel_align_workflow(self) -> None:
        img = Image.open(self.sample_image)
        res_cel = convert_image(
            img,
            mode="pixel_art_cel",
            target_w=36,
            target_h=36,
            max_colors=16,
            suppress_green_cast=True,
        )
        self.assertEqual(res_cel["width"], 36)
        self.assertEqual(res_cel["height"], 36)
        self.assertLessEqual(res_cel["color_count"], 16)
        self.assertGreater(res_cel["bead_count"], 500)

        # Build synthetic 30x24 pixel-art scaled to fractional pitch (10.24px -> 307x246)
        import numpy as np

        rng = np.random.default_rng(7)
        palette_cols = np.array([[255, 255, 255], [20, 20, 20], [235, 130, 80], [65, 115, 205]], dtype=np.uint8)
        base_idx = rng.integers(0, len(palette_cols), size=(24, 30))
        base_rgb = palette_cols[base_idx]
        px_img = Image.fromarray(base_rgb, "RGB").resize((307, 246), Image.Resampling.NEAREST)
        buf = io.BytesIO()
        px_img.save(buf, format="PNG")
        buf.seek(0)

        r_det = self.client.post("/api/detect-pixel-grid", files={"file": ("pixel.png", buf, "image/png")})
        self.assertEqual(r_det.status_code, 200)
        det = r_det.json()
        self.assertTrue(det["is_pixel_art"])
        self.assertEqual(det["gw"], 30)
        self.assertEqual(det["gh"], 24)

        buf.seek(0)
        r_align = self.client.post(
            "/api/convert",
            files={"file": ("pixel.png", buf, "image/png")},
            data={"mode": "pixel_art_align", "auto_detect_grid": "true", "max_colors": "12"},
        )
        self.assertEqual(r_align.status_code, 200)
        aligned = r_align.json()
        self.assertEqual(aligned["width"], 30)
        self.assertEqual(aligned["height"], 24)
        self.assertLessEqual(aligned["bom"]["color_count"], 12)

        import pindou_core
        self.assertFalse(hasattr(pindou_core, "call_ai_redraw"))
        self.assertEqual(
            self.client.post("/api/ai-redraw", files={"file": ("pixel.png", io.BytesIO(buf.getvalue()), "image/png")}).status_code,
            404,
        )

        r_prompt_api = self.client.post(
            "/api/ai-prompt",
            data={
                "target_w": "54",
                "target_h": "72",
                "max_colors": "18",
                "style_preset": "faithful_pixel",
                "chibi_level": "0.0",
            },
        )
        self.assertEqual(r_prompt_api.status_code, 200)
        prompt_payload = r_prompt_api.json()
        self.assertIn("54x72", prompt_payload["prompt"])
        self.assertIn("54×72", prompt_payload["prompt_zh"])
        self.assertNotIn("1:1", prompt_payload["prompt"])
        self.assertNotIn("1:1", prompt_payload["prompt_zh"])
        self.assertIn("Conditional Feature Lock", prompt_payload["prompt"])
        self.assertIn("ZERO invented faces or eyes", prompt_payload["prompt"])
        self.assertIn("peachy-warm skin undertones", prompt_payload["prompt"])
        self.assertIn("NEVER bleach healthy skin into chalky pale white", prompt_payload["prompt"])
        self.assertNotIn("keep cool fair skin pale", prompt_payload["prompt"])
        self.assertIn("原图高保真拼豆像素画转绘", prompt_payload["prompt_zh"])
        self.assertIn("红润自然的暖蜜桃肉感", prompt_payload["prompt_zh"])
        self.assertIn("竖图保持竖版", prompt_payload["prompt_zh"])
        self.assertIn("不添加任何多余五官", prompt_payload["prompt_zh"])
        for risky in ("1:1", "强行", "娃娃", "剥离", "圆孔", "白皙"):
            self.assertNotIn(risky, prompt_payload["prompt_zh"])
        self.assertIn("NO film haze", prompt_payload["prompt"])
        self.assertTrue(prompt_payload["sdxl_prompt"].startswith("pixel art,"))
        self.assertNotIn("pupil", prompt_payload["sdxl_prompt"])
        self.assertLessEqual(len(prompt_payload["sdxl_prompt"].split()), 64)
        self.assertIn("asymmetric deformed eyes", prompt_payload["negative_prompt"])
        self.assertIn("chalky pale bleached skin", prompt_payload["negative_prompt"])
        self.assertNotIn("sharp 90-degree edges", prompt_payload["prompt"])
        self.assertIn("Organic Curve Rule", prompt_payload["prompt"])
        self.assertIn("boxy square jaw", prompt_payload["negative_prompt"])
        self.assertIn("washed out gray blacks", prompt_payload["negative_prompt"])

        r_prompt_chibi = self.client.post(
            "/api/ai-prompt",
            data={
                "target_w": "80",
                "target_h": "60",
                "max_colors": "20",
                "style_preset": "chibi_cute",
                "chibi_level": "0.8",
                "eye_preset": "sparkling_anime",
                "contour_mode": "black_1px",
                "bg_strategy": "pure_white",
                "preserve_notes": "白猫圆眼",
                "prompt_lang": "zh",
            },
        )
        self.assertEqual(r_prompt_chibi.status_code, 200)
        chibi_payload = r_prompt_chibi.json()
        self.assertIn("80×60", chibi_payload["prompt"])
        self.assertIn("80x60", chibi_payload["prompt_en"])
        self.assertIn("原图原始画面长宽比", chibi_payload["prompt"])
        self.assertIn("width:height aspect ratio", chibi_payload["prompt_en"])
        self.assertIn("2-head Chibi", chibi_payload["prompt_en"])
        self.assertIn("#FFFFFF", chibi_payload["prompt_en"])
        self.assertIn("#1E1E1E", chibi_payload["prompt_en"])
        self.assertIn("白猫圆眼", chibi_payload["prompt"])
        self.assertIn("二头身 Q 版", chibi_payload["prompt"])
        self.assertNotIn("1:1", chibi_payload["prompt"])
        self.assertNotIn("1:1", chibi_payload["prompt_en"])

        # Verify drawn dark grid lines (as seen in ChatGPT bead-chart outputs) are stripped cleanly
        gw_g, gh_g, cell_px = 32, 32, 16
        grid_arr = np.full((gh_g * cell_px, gw_g * cell_px, 3), [224, 152, 118], dtype=np.uint8)
        for idx in range(gw_g + 1):
            px_pos = min(gw_g * cell_px - 1, idx * cell_px)
            grid_arr[:, max(0, px_pos - 1) : min(gw_g * cell_px, px_pos + 1)] = [20, 20, 20]
            grid_arr[max(0, px_pos - 1) : min(gh_g * cell_px, px_pos + 1), :] = [20, 20, 20]
        gridded_buf = io.BytesIO()
        Image.fromarray(grid_arr, "RGB").save(gridded_buf, format="PNG")
        gridded_buf.seek(0)
        r_strip = self.client.post(
            "/api/realign-pixel-art",
            files={"file": ("gridded.png", gridded_buf, "image/png")},
            data={"use_native_grid": "true", "max_colors": "8"},
        )
        self.assertEqual(r_strip.status_code, 200)
        stripped = r_strip.json()
        self.assertEqual(stripped["width"], 32)
        self.assertEqual(stripped["height"], 32)
        flat_cells = [c for row in stripped["grid"] for c in row if c]
        dark_codes = {c for c in flat_cells if c in {"H7", "H6", "H23"}}
        self.assertEqual(len(dark_codes), 0)

        # Verify localhost staged upload API works cleanly without needing interactive browser picker
        gridded_buf.seek(0)
        r_push = self.client.post(
            "/api/staged-uploads",
            files={"file": ("gridded_chart.png", gridded_buf, "image/png")},
            data={"role": "ai", "slot": "test_grid_slot"},
        )
        self.assertEqual(r_push.status_code, 200)
        pushed = r_push.json()
        self.assertEqual(pushed["id"], "test_grid_slot")
        self.assertEqual(pushed["width"], 512)
        self.assertEqual(pushed["height"], 512)
        self.assertEqual(self.client.get(pushed["url"]).status_code, 200)
        latest = self.client.get("/api/staged-uploads/latest").json()
        self.assertEqual(latest["ai"]["id"], "test_grid_slot")
        bad_slot = self.client.post(
            "/api/staged-uploads",
            files={"file": ("bad.png", io.BytesIO(gridded_buf.getvalue()), "image/png")},
            data={"slot": "../etc/passwd"},
        )
        self.assertEqual(bad_slot.status_code, 400)

        # Verify proportional stepping + custom non-preset Stage-2 sweet-spot resampling (e.g. 42x56 portrait & 44x44)
        gridded_buf.seek(0)
        r_step_realign = self.client.post(
            "/api/realign-pixel-art",
            files={"file": ("gridded.png", gridded_buf, "image/png")},
            data={"use_native_grid": "false", "target_w": "44", "target_h": "44", "max_colors": "8"},
        )
        self.assertEqual(r_step_realign.status_code, 200)
        step_pat = r_step_realign.json()
        self.assertEqual(step_pat["width"], 44)
        self.assertEqual(step_pat["height"], 44)

        img_portrait = io.BytesIO()
        Image.new("RGB", (300, 400), (220, 145, 110)).save(img_portrait, format="PNG")
        img_portrait.seek(0)
        r_step_conv = self.client.post(
            "/api/convert",
            files={"file": ("portrait.png", img_portrait, "image/png")},
            data={"mode": "pixel_art_cel", "width": "42", "height": "56", "max_colors": "8"},
        )
        self.assertEqual(r_step_conv.status_code, 200)
        conv_pat = r_step_conv.json()
        self.assertEqual(conv_pat["width"], 42)
        self.assertEqual(conv_pat["height"], 56)

        buf.seek(0)
        r_realign = self.client.post(
            "/api/realign-pixel-art",
            files={"file": ("pixel.png", buf, "image/png")},
            data={
                "use_native_grid": "false",
                "target_w": "42",
                "target_h": "34",
                "max_colors": "12",
                "denoise_level": "2",
                "remove_bg": "true",
                "add_outline": "true",
            },
        )
        self.assertEqual(r_realign.status_code, 200)
        realigned = r_realign.json()
        self.assertEqual(realigned["width"], 42)
        self.assertEqual(realigned["height"], 34)
        self.assertLessEqual(realigned["bom"]["color_count"], 12)


    def test_overseas_palettes_bom_dedup_and_i18n_exports(self) -> None:
        from pindou_core import (
            ALL_BRANDS,
            OVERSEAS_BRANDS,
            export_1to1_pdf_bytes,
            filter_palette_subset,
            load_overseas_palettes,
            lookup_color_brands,
            translate_code,
        )

        ovs = load_overseas_palettes()
        self.assertEqual(len(ovs["PERLER"]["colors"]), 103)
        self.assertEqual(len(ovs["HAMA"]["colors"]), 92)
        self.assertEqual(len(ovs["ARTKAL_C"]["colors"]), 174)
        self.assertEqual(len(ovs["ARTKAL_S"]["colors"]), 199)

        self.assertEqual(translate_code("H1", "PERLER"), "19001")
        self.assertEqual(translate_code("H1", "HAMA"), "H01")
        self.assertEqual(translate_code("H1", "ARTKAL_C"), "C01")
        self.assertEqual(translate_code("H1", "ARTKAL_S"), "S01")
        self.assertEqual(translate_code("H7", "PERLER"), "19018")
        self.assertEqual(translate_code("H7", "HAMA"), "H18")
        self.assertEqual(((lookup_color_brands("80-19001") or {}).get("brands") or {}).get("PERLER"), "19001")

        # Verify colliding shades (H1 + H2 both -> Perler 19001) merge cleanly in BOM without duplicates
        grid = [["H1", "H2", "H7"], ["H1", "F15", None]]
        bom_perler = compute_bom(grid, brand="PERLER", bead_mm=5.0)
        codes = [it["display_code"] for it in bom_perler["items"]]
        self.assertEqual(len(codes), len(set(codes)))
        self.assertEqual(bom_perler["total_beads"], 5)
        self.assertIn("width_in", bom_perler["physical"])
        self.assertIn("height_in", bom_perler["physical"])
        self.assertGreater(bom_perler["physical"]["width_in"], 0.0)

        for bk in OVERSEAS_BRANDS:
            sub_pal, _, _ = filter_palette_subset(suppress_green_cast=True, brand=bk)
            self.assertEqual(len({e["brands"][bk] for e in sub_pal}), len(sub_pal))

        # English PNG + CSV (9 brands) + A4 & Letter 1:1 PDF
        png_en = render_brand_sheet_png(grid, title="Overseas Cat", brand="PERLER", bead_mm=5.0, lang="en")
        self.assertEqual(Image.open(io.BytesIO(png_en)).format, "PNG")

        csv_en = export_bom_csv_bytes(grid, brand="PERLER", lang="en").decode("utf-8-sig")
        self.assertIn("English Name", csv_en)
        for b in ("Perler", "Hama", "Artkal-C", "Artkal-S"):
            self.assertIn(b, csv_en)

        pdf_letter = export_1to1_pdf_bytes(grid, title="US Letter Mat", brand="PERLER", bead_mm=5.0, paper_format="LETTER", lang="en")
        self.assertTrue(pdf_letter.startswith(b"%PDF-"))
        self.assertEqual(len(ALL_BRANDS), 9)

        r_pdf = self.client.post(
            "/api/export/pdf",
            json={"grid": grid, "title": "API Letter Test", "brand": "PERLER", "bead_mm": 5.0, "paper_format": "LETTER", "lang": "en"},
        )
        self.assertEqual(r_pdf.status_code, 200)
        self.assertEqual(r_pdf.headers["content-type"], "application/pdf")
        self.assertTrue(r_pdf.content.startswith(b"%PDF-"))

    def test_detailed_48x48_sprite_preserves_native_grid_and_thin_accents(self) -> None:
        import numpy as np
        from pindou_core import align_pixel_art_to_grid, convert_image, detect_pixel_art_grid

        # 48x48 sprite with 1px dark contour, flat tunic, 1px golden belt + red gem, and white catchlight
        spr = np.full((48, 48, 3), 255, dtype=np.uint8)
        spr[8:40, 14:34] = (72, 138, 224)  # flat blue body
        spr[8:40, 14] = (24, 24, 28)       # 1px left dark outline
        spr[8:40, 33] = (24, 24, 28)       # 1px right dark outline
        spr[8, 14:34] = (24, 24, 28)       # 1px top dark outline
        spr[39, 14:34] = (24, 24, 28)      # 1px bottom dark outline
        spr[14:19, 18:22] = (28, 28, 32)   # dark eye socket
        spr[15, 19] = (255, 255, 255)      # 1px eye catchlight inside dark eye
        spr[26, 15:33] = (232, 188, 52)    # 1px horizontal gold belt
        spr[26, 23:25] = (224, 48, 58)     # 2x1 ruby belt gem
        spr[12:36, 15] = (46, 98, 178)     # 1px shading stripe

        # Non-integer fractional upscale (NEAREST 11x -> BILINEAR 500x500, pitch=10.417px) + crisp NEAREST both recover 48x48
        pil_near = Image.fromarray(spr, "RGB").resize((528, 528), Image.Resampling.NEAREST)
        pil_frac = pil_near.resize((500, 500), Image.Resampling.BILINEAR)
        for pil_var in (pil_near, pil_frac):
            native_res = align_pixel_art_to_grid(pil_var, target_w=None, target_h=None, max_colors=36, denoise_level=0)
            self.assertEqual(native_res["width"], 48)
            self.assertEqual(native_res["height"], 48)
            # Belt / dark outline / gem / blue / catchlight must not be wiped into coarse 12x12 blocks
            self.assertIn(native_res["grid"][8][20], ("H7", "H16"))
            self.assertEqual(native_res["grid"][15][19], "H1")
            self.assertNotEqual(native_res["grid"][26][20], native_res["grid"][24][20])
            self.assertNotEqual(native_res["grid"][26][23], native_res["grid"][26][20])

        # Non-integer 48 -> 34 downscale with denoise=0 keeps contour crisp and retains thin gem/belt without halo bleed
        down34 = align_pixel_art_to_grid(pil_frac, target_w=34, target_h=34, max_colors=36, denoise_level=0)
        self.assertEqual(down34["width"], 34)
        self.assertEqual(down34["height"], 34)
        down34_colors = {code for row in down34["grid"] for code in row if code}
        self.assertLessEqual(len(down34_colors), 12)
        # Exterior border must stay pure background without catchlight overwriting dark outline
        flat_outer = [down34["grid"][r][c] for r in range(34) for c in range(34) if r < 4 or r > 30]
        self.assertTrue(all(code == "H1" for code in flat_outer))

        # High-color photo mode (default cap raised to 64) supports >32 colors without artificial truncation
        rainbow = np.zeros((64, 64, 3), dtype=np.uint8)
        for idx in range(40):
            r, c = (idx // 8) * 12, (idx % 8) * 8
            rainbow[r:r + 12, c:c + 8] = ((idx * 37) % 240, (idx * 73) % 240, (idx * 131) % 240)
        photo_res = convert_image(Image.fromarray(rainbow, "RGB"), mode="photo_fusion", target_w=32, target_h=32, max_colors=44)
        photo_colors = {code for row in photo_res["grid"] for code in row if code}
        self.assertGreater(len(photo_colors), 24)

        # Fake PNG checkerboard + 1px AA grey halo + drifted cells must strip clean without halo bleed
        ai_chk = np.zeros((320, 320, 3), dtype=np.uint8)
        for r in range(32):
            for c in range(32):
                bg_val = 255 if ((r // 2 + c // 2) % 2 == 0) else 212
                col = (bg_val, bg_val, bg_val)
                if 7 <= r <= 24 and 7 <= c <= 24:
                    col = (24, 24, 28) if (r in (7, 24) or c in (7, 24)) else (238, 152, 74)
                elif 6 <= r <= 25 and 6 <= c <= 25 and (r in (6, 25) or c in (6, 25)):
                    col = (196, 196, 198)  # 1px AA light grey fringe collar
                ai_chk[r * 10:(r + 1) * 10, c * 10:(c + 1) * 10] = col
        ai_chk[120:140, 110:130] = (20, 20, 22)
        ai_chk[120:130, 110:120] = (255, 255, 255)  # 1-block eye catchlight
        chk_res = align_pixel_art_to_grid(Image.fromarray(ai_chk, "RGB"), target_w=24, target_h=24, max_colors=12, remove_bg=True)
        self.assertEqual(chk_res["width"], 24)
        self.assertIsNone(chk_res["grid"][0][0])
        self.assertIsNone(chk_res["grid"][1][2])  # alternate checker square also stripped
        self.assertGreater(chk_res["bead_count"], 120)
        self.assertLessEqual(chk_res["color_count"], 6)

        # Exact 50/50 split (64x64 with 4x4 checks -> 126 vs 126 border counts) must still strip checkerboard!
        ai_chk50 = np.zeros((384, 384, 3), dtype=np.uint8)
        for r in range(64):
            for c in range(64):
                bg_v = 255 if ((r // 4 + c // 4) % 2 == 0) else 212
                col = (24, 24, 28) if (r in (16, 47) and 16 <= c <= 47) or (c in (16, 47) and 16 <= r <= 47) else ((238, 152, 74) if 17 <= r <= 46 and 17 <= c <= 46 else (bg_v, bg_v, bg_v))
                ai_chk50[r * 6:(r + 1) * 6, c * 6:(c + 1) * 6] = col
        chk50_res = align_pixel_art_to_grid(Image.fromarray(ai_chk50, "RGB"), target_w=32, target_h=32, max_colors=12, remove_bg=True)
        self.assertIsNone(chk50_res["grid"][0][0])
        self.assertIsNone(chk50_res["grid"][0][3])
        self.assertLess(chk50_res["bead_count"], 500)

        # Progressive pitch drift + half-row offset + detached 1px debris must recover square native grid (no off-aspect squash)
        # 60x40 logical sprite where top half rows are 22px and bottom half rows drift to 21px -> 1260x860 canvas
        col_widths = [21] * 60
        row_heights = [22] * 20 + [21] * 20
        drift_img = np.full((sum(row_heights), sum(col_widths), 3), 255, dtype=np.uint8)
        y_cur = 0
        for r, rh in enumerate(row_heights):
            x_cur = 0
            for c, cw in enumerate(col_widths):
                dist2 = ((c - 30) / 22.0) ** 2 + ((r - 20) / 14.0) ** 2
                if dist2 <= 1.0:
                    if dist2 >= 0.84:
                        col = (24, 24, 28)
                    elif c >= 34 and r <= 24:
                        col = (228, 134, 62)
                    else:
                        col = (248, 248, 248)
                    drift_img[y_cur:y_cur + rh, x_cur:x_cur + cw] = col
                elif r == 38 and c == 55:
                    drift_img[y_cur:y_cur + rh, x_cur:x_cur + cw] = (60, 56, 54)  # detached 1px halo debris
                x_cur += cw
            y_cur += rh
        drift_det = detect_pixel_art_grid(drift_img)
        self.assertEqual(drift_det["gw"], 60)
        self.assertEqual(drift_det["gh"], 40)
        drift_res = align_pixel_art_to_grid(Image.fromarray(drift_img, "RGB"), target_w=None, target_h=None, remove_bg=True, add_outline=True)
        self.assertEqual(drift_res["width"], 60)
        self.assertEqual(drift_res["height"], 40)
        self.assertIsNone(drift_res["grid"][38][55])
        self.assertIsNone(drift_res["grid"][39][55])

        # Deep neutral black (#1E1E1E) must stay jet black (H7/H16, not H6 grey) & subtle off-white stays crisp white (H1/H2, not A1 cream)
        tc_img = np.full((240, 240, 3), 255, dtype=np.uint8)
        for r in range(24):
            for c in range(24):
                if 4 <= r <= 19 and 4 <= c <= 19:
                    if r in (4, 19) or c in (4, 19) or r < 10:
                        col = (28, 28, 30)  # deep digital black contour & fur
                    elif r < 15:
                        col = (138, 66, 24)  # deep chestnut brown
                    else:
                        col = (249, 246, 236)  # crisp warm-lit white fur
                    tc_img[r * 10:(r + 1) * 10, c * 10:(c + 1) * 10] = col
        tc_res = align_pixel_art_to_grid(Image.fromarray(tc_img, "RGB"), target_w=24, target_h=24, remove_bg=True)
        self.assertIn(tc_res["grid"][6][8], ("H7", "H16"))
        self.assertIn(tc_res["grid"][17][8], ("H1", "H2", "H19"))
        self.assertNotEqual(tc_res["grid"][12][8], "A4")

        # Smooth vignette studio backdrop (TL 164 -> BR 128) must strip both bright & dark sides without nibble
        vig_img = np.zeros((384, 384, 3), dtype=np.uint8)
        for r in range(48):
            for c in range(48):
                bg_r = int(round(164 - 0.38 * r - 0.38 * c))
                bg_g = int(round(161 - 0.36 * r - 0.36 * c))
                bg_b = int(round(133 - 0.26 * r - 0.26 * c))
                if (r - 24) ** 2 + (c - 24) ** 2 <= 14 ** 2:
                    dist2 = ((r - 24) ** 2 + (c - 24) ** 2)
                    col = (24, 24, 28) if dist2 >= 11 ** 2 else ((220, 140, 64) if c < 24 else (250, 250, 250))
                else:
                    col = (bg_r, bg_g, bg_b)
                vig_img[r * 8:(r + 1) * 8, c * 8:(c + 1) * 8] = col
        vig_res = align_pixel_art_to_grid(Image.fromarray(vig_img, "RGB"), target_w=48, target_h=48, remove_bg=True, add_outline=False)
        self.assertIsNone(vig_res["grid"][0][0])
        self.assertIsNone(vig_res["grid"][47][47])
        self.assertIsNone(vig_res["grid"][24][46])
        self.assertIsNotNone(vig_res["grid"][24][24])

        # Non-uniform horizontal column drift around 64x64 (checkerboard + multi-band fox face) must recover square 64x64
        col_w64 = [16 if (i % 4 < 2) else (15 if i < 32 else 17) for i in range(64)]
        drift64 = np.zeros((64 * 16, sum(col_w64), 3), dtype=np.uint8)
        for r in range(64):
            xc = 0
            for c, cw in enumerate(col_w64):
                if 12 <= r < 52 and 12 <= c < 52:
                    if r in (12, 51) or c in (12, 51):
                        col = (28, 28, 30)
                    elif r in (26, 27) and c in (22, 23, 40, 41):
                        col = (255, 255, 255) if (r == 26 and c in (22, 40)) else (20, 20, 22)
                    elif r < 34:
                        col = (228, 138, 60) if (r + c) % 7 else (246, 178, 86)
                    else:
                        col = (248, 248, 248)
                else:
                    v = 248 if ((r // 4 + c // 4) % 2 == 0) else 208
                    col = (v, v, v)
                drift64[r * 16:(r + 1) * 16, xc:xc + cw] = col
                xc += cw
        det64 = detect_pixel_art_grid(drift64)
        self.assertEqual((det64["gw"], det64["gh"]), (64, 64))

    def test_nonsquare_photo_and_cel_fidelity(self) -> None:
        import numpy as np
        from pindou_core import convert_image, load_standard_palette

        by_code = {e["code"]: e for e in load_standard_palette()}

        # 3:4 non-square portrait (360x480 -> 45x60) must keep small dark pupils and crimson lips instead of box-blurring into tan
        portrait = np.full((480, 360, 3), (48, 44, 38), dtype=np.uint8)
        portrait[60:320, 72:288] = (232, 186, 154)  # warm face/neck skin
        portrait[144:162, 128:152] = (22, 18, 16)   # left pupil/lash (~2-3 bead cells)
        portrait[144:162, 208:232] = (22, 18, 16)   # right pupil/lash
        portrait[224:238, 152:208] = (188, 36, 44)  # crimson lips

        res_photo = convert_image(
            Image.fromarray(portrait, "RGB"),
            mode="photo_fusion",
            target_w=45,
            target_h=60,
            max_colors=24,
            suppress_green_cast=True,
            smooth_eyes=True,
        )
        self.assertEqual((res_photo["width"], res_photo["height"]), (45, 60))
        eye_cell_rgb = by_code[res_photo["grid"][19][17]]
        self.assertLess(max(eye_cell_rgb["r"], eye_cell_rgb["g"], eye_cell_rgb["b"]), 95)
        lip_cell_rgb = by_code[res_photo["grid"][28][22]]
        self.assertGreater(lip_cell_rgb["r"] - lip_cell_rgb["g"], 55)

        # Muted sage + warm ivory + dark crimson in pixel_art_cel must not blowout sage into neon green or wash out ivory
        cel_img = np.full((320, 320, 3), (118, 154, 114), dtype=np.uint8)  # muted sage arch
        cel_img[120:280, 80:240] = (240, 232, 212)                         # warm ivory dress
        cel_img[180:200, 130:190] = (175, 42, 48)                          # deep crimson bow
        res_cel = convert_image(
            Image.fromarray(cel_img, "RGB"),
            mode="pixel_art_cel",
            target_w=32,
            target_h=32,
            max_colors=20,
            suppress_green_cast=True,
        )
        sage_rgb = by_code[res_cel["grid"][2][2]]
        self.assertLess(sage_rgb["g"] - sage_rgb["r"], 60)
        bow_rgb = by_code[res_cel["grid"][19][16]]
        self.assertGreater(bow_rgb["r"] - bow_rgb["b"], 60)

    def test_face_landmarks_and_face_aware_refinement(self) -> None:
        """人脸关键点检测 + 关键点引导五官精修（眼/眉/唇/高光）单测。"""
        import numpy as np
        from skimage import data as skdata

        from pindou_core import convert_image, load_standard_palette
        from pindou_core.face_landmarks import build_face_priority_map, detect_faces, is_available

        astronaut = skdata.astronaut()
        faces = detect_faces(astronaut)
        if is_available():
            self.assertGreaterEqual(len(faces), 1, "YuNet 应能检出 astronaut 人脸")
            f = faces[0]
            for attr in ("re", "le", "nose", "rmouth", "lmouth", "brow_re", "brow_le", "chin"):
                self.assertIsNotNone(getattr(f, attr))
            pmap = build_face_priority_map(*astronaut.shape[:2], faces)
            self.assertEqual(pmap.shape, astronaut.shape[:2])
            self.assertGreater(float(pmap.max()), 0.9)

        by_code = {e["code"]: e for e in load_standard_palette()}
        res = convert_image(
            Image.fromarray(astronaut, "RGB"),
            mode="photo_fusion",
            target_w=52,
            target_h=52,
            max_colors=32,
            use_face_landmarks=True,
        )
        self.assertEqual((res["width"], res["height"]), (52, 52))
        # 关键点引导后，眼睛附近应存在深色瞳仁与白色高光（避免五官被平均抹掉）
        grid = res["grid"]
        def lum(r, c):
            e = by_code.get(grid[r][c])
            return 0.299 * e["r"] + 0.587 * e["g"] + 0.114 * e["b"] if e else 255.0
        dark_n = sum(1 for r in range(52) for c in range(52) if lum(r, c) < 60)
        white_n = sum(1 for r in range(52) for c in range(52) if min(by_code[grid[r][c]]["r"], by_code[grid[r][c]]["g"], by_code[grid[r][c]]["b"]) >= 225)
        self.assertGreater(dark_n, 0, "应存在深色瞳仁")
        self.assertGreater(white_n, 0, "应存在白色高光/眼白")

    def test_multicategory_face_detection(self) -> None:
        """多类别脸检测：真人(YuNet) + 真实动物(猫脸级联) + 聚焦脸部裁切。"""
        import numpy as np
        from skimage import data as skdata

        from pindou_core import convert_image
        from pindou_core.face_landmarks import detect_all_faces, detect_animal_faces, detect_faces, is_available

        if not is_available():
            self.skipTest("cv2/YuNet 不可用")

        # 真人脸
        astronaut = skdata.astronaut()
        faces = detect_all_faces(astronaut)
        self.assertTrue(any(f.category == "human" for f in faces), "应检出真人脸")

        # 真实动物脸（猫）
        cat = skdata.chelsea()
        cat_faces = detect_animal_faces(cat)
        if cat_faces:
            self.assertEqual(cat_faces[0].category, "animal")
            # 聚焦猫脸裁切应能正常出图（动物走「深色鼻头」而非「红唇」精修）
            res = convert_image(
                Image.fromarray(cat, "RGB"),
                mode="photo_fusion",
                target_w=52,
                target_h=52,
                max_colors=32,
                focus_face=True,
            )
            self.assertEqual((res["width"], res["height"]), (52, 52))

        # 动漫级联应可加载（召回率对任意图偏低是已知限制，此处只保证不崩溃）
        from pindou_core.face_landmarks import detect_anime_faces
        _ = detect_anime_faces(astronaut)

    def test_anime_animal_detector(self) -> None:
        """自训的动漫动物脸检测器：合成动漫动物检出为 animal，真人脸不误报为 animal。"""
        import sys as _sys

        import numpy as np
        from skimage import data as skdata

        from pindou_core.face_landmarks import detect_all_faces, is_available

        if not is_available():
            self.skipTest("cv2 不可用")

        bench = str(REPO_ROOT / "benchmarks" / "face_benchmark")
        if bench not in _sys.path:
            _sys.path.insert(0, bench)
        try:
            from synthetic_anime_animals import generate_animal
        except Exception:
            self.skipTest("合成生成器不可用")

        cat = generate_animal(256, "cat", seed=0, rotation_deg=0)
        animal_faces = detect_all_faces(cat.image)
        self.assertTrue(any(f.category == "animal" for f in animal_faces), "合成动漫猫应被检出为 animal")

        # 真人脸（astronaut）不应被自训动物检测器误报为 animal
        astronaut_faces = detect_all_faces(skdata.astronaut())
        self.assertTrue(any(f.category == "human" for f in astronaut_faces), "真人脸应被检出为 human")
        self.assertFalse(any(f.category == "animal" for f in astronaut_faces), "真人脸不应误报为 animal")

    def test_v243_eye_reconstruction_guards_and_priority_budget(self) -> None:
        """v2.4.3 五官保真与回归护栏：OpenCV 5 降级 / 大脸去发边搜眼 / 闭眼守卫 / face_box 语义 / 调色盘优先级预算 / pixel_art_cel 人脸保真。"""
        from unittest.mock import patch

        import numpy as np

        from pindou_core import convert_image, get_palette_maps
        from pindou_core.face_landmarks import Face, _detect_cascade
        from pindou_core.pipeline import _locate_eyes_by_bbox, _refine_face_features_grid
        from pindou_core.quantize_helpers import keep_exact_color_count_reduce

        # 1. OpenCV 5.0 缺失 CascadeClassifier 时安全降级返回 []
        dummy_rgb = np.full((64, 64, 3), 200, dtype=np.uint8)
        with patch("pindou_core.face_landmarks.cv2", object()):
            self.assertEqual(_detect_cascade(dummy_rgb, "cat", 3, 0.1), [])
            self.assertEqual(_detect_cascade(dummy_rgb, "anime", 5, 0.08), [])

        # 2. _locate_eyes_by_bbox：大脸(bw=260)带浓黑外发边，必须定位到内区对称双眼而非外缘黑发
        big_face = np.full((360, 360, 3), (225, 185, 155), dtype=np.uint8)
        big_face[40:300, 50:72] = (18, 16, 18)     # 左侧外发边（应在 14% 内缩外被剔除）
        big_face[40:300, 288:310] = (18, 16, 18)   # 右侧外发边
        big_face[146:172, 118:146] = (24, 20, 22)  # 左眼真瞳孔
        big_face[146:172, 214:242] = (24, 20, 22)  # 右眼真瞳孔
        eyes = _locate_eyes_by_bbox(big_face, (50.0, 40.0, 260.0, 260.0))
        self.assertIsNotNone(eyes)
        (lx, ly), (rx, ry) = eyes
        self.assertTrue(115 <= lx <= 150 and 210 <= rx <= 245, f"不应误锁外缘黑发: {(lx, ly)}, {(rx, ry)}")
        self.assertTrue(142 <= ly <= 176 and 142 <= ry <= 176)

        # 3. 闭眼守卫：低对比睡眠睡眼绝不强行点黑瞳或纯白高光
        sleeping = np.full((256, 256, 3), (218, 178, 148), dtype=np.uint8)
        sleeping[116:120, 88:112] = (176, 142, 118)  # 浅棕微闭合眼缝，无深黑瞳与高光
        sleeping[116:120, 144:168] = (176, 142, 118)
        sleep_grid = np.full((32, 32, 3), (218, 178, 148), dtype=np.uint8)
        sleep_mask = np.ones((32, 32), dtype=bool)
        sleep_face = Face(
            bbox=(48.0, 40.0, 160.0, 176.0),
            score=0.9,
            le=(100.0, 118.0),
            re=(156.0, 118.0),
            nose=(128.0, 152.0),
            lmouth=(108.0, 178.0),
            rmouth=(148.0, 178.0),
            brow_le=(100.0, 96.0),
            brow_re=(156.0, 96.0),
        )
        refined_sleep, _ = _refine_face_features_grid(sleeping, sleep_grid, sleep_mask, [sleep_face], scale_x=8.0, scale_y=8.0)
        self.assertGreater(int(refined_sleep.min()), 140, "闭眼不应注入纯黑瞳孔")
        self.assertLess(int(refined_sleep.max()), 230, "闭眼不应注入纯白假高光")

        # 4. face_box + focus_face 语义：focus_face=True 裁切放大人脸；focus_face=False 保留全图并整图内精修眼部
        full_scene = np.full((320, 320, 3), (62, 140, 210), dtype=np.uint8)  # 鲜明蓝背景占主图
        full_scene[175:285, 175:285] = (232, 188, 158)                      # 右下角脸框
        full_scene[214:224, 200:210] = (16, 16, 20)                         # 左眼
        full_scene[214:224, 248:258] = (16, 16, 20)                         # 右眼
        res_crop = convert_image(
            Image.fromarray(full_scene, "RGB"),
            mode="photo_fusion",
            target_w=40,
            target_h=40,
            max_colors=16,
            focus_face=True,
            face_box=(0.50, 0.50, 0.94, 0.94),
        )
        res_inplace = convert_image(
            Image.fromarray(full_scene, "RGB"),
            mode="photo_fusion",
            target_w=40,
            target_h=40,
            max_colors=16,
            focus_face=False,
            face_box=(0.50, 0.50, 0.94, 0.94),
        )
        # 裁切版中心左上(8,8)已是肤色且几乎无大面积蓝底；整图内精修版左上角(2,2)保留蓝底
        self.assertEqual(res_inplace["grid"][2][2], res_inplace["grid"][8][8])
        self.assertNotEqual(res_crop["grid"][8][8], res_inplace["grid"][2][2])

        # 5. keep_exact_color_count_reduce 优先级保护：tiny 3-bead 蓝虹膜色在限色时优先于大面积次背景保留
        full_pal, code_to_entry, full_code_to_idx, full_pal_lab, full_de = get_palette_maps()
        c_bg = full_code_to_idx["H1"]
        c_sub1 = full_code_to_idx["A1"]
        c_sub2 = full_code_to_idx["A2"]  # 与 A1 接近但有 10 格
        c_iris = full_code_to_idx.get("D10", full_code_to_idx["D7"])  # 仅 3 格的高优先级虹膜色
        idx_t = np.full((12, 12), c_bg, dtype=np.int32)
        idx_t[0:2, 0:6] = c_sub1
        idx_t[2:4, 0:5] = c_sub2
        idx_t[8, 5:8] = c_iris
        mask_t = np.ones((12, 12), dtype=bool)
        prio_t = np.zeros((12, 12), dtype=np.float32)
        prio_t[8, 5:8] = 0.96
        reduced = keep_exact_color_count_reduce(
            idx_t, mask_t, full_pal, full_pal_lab, target_colors=3, protected_codes={"H1"}, pal_de_mat=full_de, priority_map=prio_t
        )
        self.assertIn(int(c_iris), set(reduced.flatten().tolist()), "高优先级五官虹膜色不应在限色时被普通近似色吞掉")

        # 6. pixel_art_cel 45x60 人像保留深色眼与红唇
        portrait = np.full((480, 360, 3), (60, 82, 64), dtype=np.uint8)
        portrait[65:315, 76:284] = (232, 186, 154)
        portrait[144:162, 124:148] = (20, 18, 18)
        portrait[144:162, 212:236] = (20, 18, 18)
        portrait[226:240, 154:206] = (192, 34, 42)
        res_cel = convert_image(
            Image.fromarray(portrait, "RGB"),
            mode="pixel_art_cel",
            target_w=45,
            target_h=60,
            max_colors=20,
            use_face_landmarks=True,
        )
        eye_e = code_to_entry[res_cel["grid"][19][16]]
        lip_e = code_to_entry[res_cel["grid"][29][22]]
        self.assertLess(max(eye_e["r"], eye_e["g"], eye_e["b"]), 95)
        self.assertGreater(lip_e["r"] - lip_e["g"], 50)


if __name__ == "__main__":
    unittest.main(verbosity=2)
