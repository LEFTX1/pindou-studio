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

        r_pindou = self.client.post("/api/export/pindou", json={"grid": small_grid, "name": "测试导出"})
        self.assertEqual(r_pindou.status_code, 200)
        p_json = json.loads(r_pindou.content.decode("utf-8"))
        self.assertEqual(p_json["schemaVersion"], 4)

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

        buf.seek(0)
        r_ai_prompt = self.client.post(
            "/api/ai-redraw",
            files={"file": ("pixel.png", buf, "image/png")},
            data={
                "target_w": "80",
                "target_h": "60",
                "max_colors": "20",
                "style_preset": "chibi_cute",
                "chibi_level": "0.8",
                "contour_mode": "black_1px",
                "bg_strategy": "pure_white",
                "preserve_notes": "白猫圆眼",
            },
        )
        self.assertEqual(r_ai_prompt.status_code, 200)
        ai_data = r_ai_prompt.json()
        self.assertEqual(ai_data["status"], "prompt_only")
        self.assertIn("80x60", ai_data["prompt"])
        self.assertIn("2-head Chibi", ai_data["prompt"])
        self.assertIn("#FFFFFF", ai_data["prompt"])
        self.assertIn("白猫圆眼", ai_data["prompt"])

        r_prompt_api = self.client.post(
            "/api/ai-prompt",
            data={
                "target_w": "64",
                "target_h": "64",
                "max_colors": "18",
                "style_preset": "faithful_pixel",
                "chibi_level": "0.1",
            },
        )
        self.assertEqual(r_prompt_api.status_code, 200)
        self.assertIn("64x64", r_prompt_api.json()["prompt"])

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


if __name__ == "__main__":
    unittest.main(verbosity=2)
