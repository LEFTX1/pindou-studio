# -*- coding: utf-8 -*-
"""Tests for pindou_mcp lossless pattern sessions, 1:1 PNG/JSON roundtrip, AI inspection, editing tools & FastMCP stdio."""

from __future__ import annotations

import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from PIL import Image

WEB_STUDIO_ROOT = Path(__file__).resolve().parent.parent
REPO_ROOT = WEB_STUDIO_ROOT.parent
if str(WEB_STUDIO_ROOT) not in sys.path:
    sys.path.insert(0, str(WEB_STUDIO_ROOT))

from pindou_mcp import SessionManager, load_lossless_png  # noqa: E402
from pindou_mcp.server import build_server  # noqa: E402


class TestPindouMcp(unittest.TestCase):
    def test_lossless_json_and_1to1_png_roundtrip(self) -> None:
        ref_img = REPO_ROOT / "deliveries" / "assets" / "v2.4.3-face-eye-fidelity" / "ref_hepburn.jpg"
        with tempfile.TemporaryDirectory() as tmp:
            mgr = SessionManager(tmp)
            info = mgr.create_pattern_from_image(ref_img, target_w=36, max_colors=24, name="hepburn_test")
            self.assertEqual(info["width"], 36)
            self.assertEqual(info["height"], 48)
            self.assertTrue(Path(info["pindou_json_path"]).is_file())
            self.assertTrue(Path(info["lossless_png_path"]).is_file())
            self.assertGreaterEqual(len(info["faces"]), 1)

            # Reopen via .pindou.json and 1:1 lossless PNG -> grids must match 100%
            re_json = mgr.open_pattern_file(info["pindou_json_path"], name="re_json")
            re_png = mgr.open_pattern_file(info["lossless_png_path"], name="re_png")
            base_rows = mgr.inspect_region(info["session_id"], 0, 0, info["height"], info["width"])["grid_rows"]
            json_rows = mgr.inspect_region(re_json["session_id"], 0, 0, info["height"], info["width"])["grid_rows"]
            png_rows = mgr.inspect_region(re_png["session_id"], 0, 0, info["height"], info["width"])["grid_rows"]
            self.assertEqual(base_rows, json_rows)
            self.assertEqual(base_rows, png_rows)

            # Verify PNG raw pixel dimensions match exact grid width x height (1px = 1 bead)
            with Image.open(info["lossless_png_path"]) as im_1to1:
                self.assertEqual(im_1to1.size, (36, 48))

            # Fallback nearest-palette PNG decode when pindou_grid_json chunk is stripped
            stripped = Path(tmp) / "stripped.png"
            with Image.open(info["lossless_png_path"]) as im_orig:
                im_orig.save(stripped, format="PNG")
            decoded = load_lossless_png(stripped)
            self.assertFalse(decoded["exact_metadata"])
            self.assertEqual(decoded["grid"], [row["codes"] for row in base_rows])

    def test_surgical_tools_undo_redo_and_inspect(self) -> None:
        ref_img = REPO_ROOT / "deliveries" / "assets" / "v2.4.3-face-eye-fidelity" / "ref_hepburn.jpg"
        with tempfile.TemporaryDirectory() as tmp:
            mgr = SessionManager(tmp)
            canvas = mgr.create_blank_canvas(12, 10, bg_code="H1", name="canvas")
            sid = canvas["session_id"]

            # draw line, rect, flood_fill, replace_color, copy_region flip_x
            line_res = mgr.draw_shape(sid, "line", "H7", 1, 1, 1, 4)
            self.assertEqual(line_res["changed_count"], 4)
            mgr.paint_cells(sid, [{"r": 2, "c": 2, "code": "F15"}, {"r": 2, "c": 3, "code": "F15"}])
            mgr.copy_region(sid, [1, 1, 3, 5], dst_r=5, dst_c=6, flip_x=True)
            rep_res = mgr.replace_color(sid, "F15", "F8", roi=[4, 5, 9, 11])
            self.assertGreaterEqual(rep_res["changed_count"], 2)

            rows_edited = mgr.inspect_region(sid, 0, 0, 10, 12)["grid_rows"]
            self.assertEqual(rows_edited[2]["codes"][2], "F15")
            self.assertEqual(rows_edited[6]["codes"][7], "F8")

            # Undo 2 steps -> restore pre-replace & pre-copy state
            u = mgr.undo(sid, steps=2)
            self.assertEqual(u["history_cursor"], 2)
            rows_u = mgr.inspect_region(sid, 0, 0, 10, 12)["grid_rows"]
            self.assertEqual(rows_u[6]["codes"][7], "H1")

            r = mgr.redo(sid, steps=1)
            self.assertEqual(r["history_cursor"], 3)
            self.assertEqual(mgr.inspect_region(sid, 0, 0, 10, 12)["grid_rows"][6]["codes"][7], "F15")

            # Test inspect_region + search_palette with real photo session
            photo = mgr.create_pattern_from_image(ref_img, target_w=45, max_colors=32, name="hep45")
            psid = photo["session_id"]
            roi = photo["faces"][0]["roi"]
            insp = mgr.inspect_region(psid, roi[0], roi[1], roi[2], roi[3])
            insp_img_p = Path(insp["image_path"])
            self.assertTrue(insp_img_p.is_file())
            with Image.open(insp_img_p) as im_insp:
                self.assertGreater(im_insp.size[0], 600)
                self.assertGreater(im_insp.size[1], 150)
            self.assertEqual(len(insp["source_mard_rows"]), roi[2] - roi[0])
            self.assertEqual(len(insp["cell_luminance"]), roi[2] - roi[0])
            self.assertGreater(len(insp["used_in_roi"]), 1)
            self.assertGreater(len(insp["source_nearest_mard"]), 1)

            darker = mgr.search_palette(reference_code="E11", variant="darker", limit=5)
            self.assertEqual(len(darker), 5)
            kw = mgr.search_palette(query="正红", limit=5)
            self.assertGreaterEqual(len(kw), 1)

            exp = mgr.export_pattern(
                psid,
                formats=["pindou_json", "lossless_png", "baked_jpg", "sheet_png", "pdf", "bom_csv"],
            )
            for k in ("pindou_json", "lossless_png", "baked_jpg", "sheet_png", "pdf", "bom_csv"):
                self.assertTrue(Path(exp["exported"][k]).is_file())
                self.assertGreater(Path(exp["exported"][k]).stat().st_size, 40)

    def test_fastmcp_tools_registered_and_stdio_handshake(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            server = build_server(tmp)
            tool_names = set(server._tool_manager._tools.keys())
            expected = {
                "create_pattern_from_image",
                "open_pattern_file",
                "set_edit_roi",
                "create_blank_canvas",
                "list_sessions",
                "get_session_info",
                "detect_face_regions",
                "inspect_region",
                "search_palette",
                "paint_cells",
                "draw_shape",
                "replace_color",
                "copy_region",
                "undo_pattern",
                "redo_pattern",
                "export_pattern",
            }
            self.assertTrue(expected.issubset(tool_names), f"Missing tools: {expected - tool_names}")

            init_msg = json.dumps(
                {
                    "jsonrpc": "2.0",
                    "id": 1,
                    "method": "initialize",
                    "params": {
                        "protocolVersion": "2024-11-05",
                        "capabilities": {},
                        "clientInfo": {"name": "test-client", "version": "1.0"},
                    },
                }
            )
            notify_msg = json.dumps({"jsonrpc": "2.0", "method": "notifications/initialized"})
            list_msg = json.dumps({"jsonrpc": "2.0", "id": 2, "method": "tools/list"})

            proc = subprocess.run(
                [sys.executable, str(WEB_STUDIO_ROOT / "pindou_mcp" / "server.py"), "--data-dir", tmp],
                input=f"{init_msg}\n{notify_msg}\n{list_msg}\n",
                text=True,
                capture_output=True,
                encoding="utf-8",
                timeout=20,
                check=False,
            )
            self.assertEqual(proc.returncode, 0, msg=f"stderr: {proc.stderr}")
            lines = [json.loads(line) for line in proc.stdout.splitlines() if line.strip().startswith("{")]
            tools_resp = next((x for x in lines if x.get("id") == 2), None)
            self.assertIsNotNone(tools_resp, msg=f"stdout: {proc.stdout} stderr: {proc.stderr}")
            listed_names = {t["name"] for t in tools_resp["result"]["tools"]}
            self.assertEqual(listed_names, expected)

    def test_edit_roi_hard_lock_and_handoff(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            mgr = SessionManager(tmp)
            canvas = mgr.create_blank_canvas(12, 10, bg_code="H1", name="roi_lock_canvas")
            sid = canvas["session_id"]
            self.assertTrue(canvas["needs_user_edit_roi"])
            self.assertFalse(canvas["edit_roi_locked"])

            locked = mgr.set_edit_roi(sid, roi=[2, 2, 6, 8], lock_edits=True)
            self.assertTrue(locked["edit_roi_locked"])
            self.assertFalse(locked["needs_user_edit_roi"])
            self.assertEqual(locked["edit_roi"], [2, 2, 6, 8])

            # Default inspect_region uses locked edit_roi
            insp_def = mgr.inspect_region(sid)
            self.assertEqual(insp_def["roi"], [2, 2, 6, 8])

            # Inside ROI succeeds; outside ROI is rejected atomically
            ok = mgr.paint_cells(sid, [{"r": 3, "c": 4, "code": "F15"}])
            self.assertEqual(ok["changed_count"], 1)
            with self.assertRaisesRegex(ValueError, "Edit blocked"):
                mgr.paint_cells(sid, [{"r": 3, "c": 5, "code": "F15"}, {"r": 0, "c": 0, "code": "H7"}])
            # Verify neither cell changed on atomic rejection
            full_grid = mgr.inspect_region(sid, 0, 0, 10, 12)["grid_rows"]
            self.assertEqual(full_grid[3]["codes"][5], "H1")
            self.assertEqual(full_grid[0]["codes"][0], "H1")

            # flood_fill inside ROI stays strictly contained inside [2, 2, 6, 8]
            fill_res = mgr.draw_shape(sid, "flood_fill", "B5", 2, 2)
            self.assertGreater(fill_res["changed_count"], 0)
            after_fill = mgr.inspect_region(sid, 0, 0, 10, 12)["grid_rows"]
            self.assertEqual(after_fill[1]["codes"][2], "H1")
            self.assertEqual(after_fill[6]["codes"][2], "H1")

            # Out-of-bounds rect & replace_color & copy_region are blocked
            with self.assertRaisesRegex(ValueError, "Edit blocked"):
                mgr.draw_shape(sid, "rect", "H7", 1, 2, 4, 5)
            with self.assertRaisesRegex(ValueError, "Edit blocked"):
                mgr.replace_color(sid, "H1", "H7", roi=[0, 0, 10, 12])
            with self.assertRaisesRegex(ValueError, "Edit blocked"):
                mgr.copy_region(sid, [2, 2, 4, 4], dst_r=8, dst_c=8)

            # Global replace_color(roi=None) restricts itself safely inside edit_roi
            mgr.replace_color(sid, "B5", "E11", roi=None)
            after_rep = mgr.inspect_region(sid, 0, 0, 10, 12)["grid_rows"]
            self.assertEqual(after_rep[2]["codes"][2], "E11")
            self.assertEqual(after_rep[0]["codes"][0], "H1")

            # Reopen exported .pindou.json preserves edit_roi & auto-locks edits
            exp = mgr.export_pattern(sid, formats=["pindou_json"])
            reopened = mgr.open_pattern_file(exp["exported"]["pindou_json"], name="reopened_roi")
            self.assertEqual(reopened["edit_roi"], [2, 2, 6, 8])
            self.assertTrue(reopened["edit_roi_locked"])
            with self.assertRaisesRegex(ValueError, "Edit blocked"):
                mgr.paint_cells(reopened["session_id"], [{"r": 9, "c": 9, "code": "H7"}])

            # Handoff via create_from_existing_grid locks box cleanly
            grid_raw = [row["codes"] for row in after_rep]
            handoff = mgr.create_from_existing_grid(
                grid=grid_raw,
                name="handoff_test",
                edit_norm_box=[0.25, 0.2, 0.75, 0.7],
                lock_edits=True,
            )
            self.assertTrue(handoff["edit_roi_locked"])
            self.assertIsNotNone(handoff["edit_roi"])


if __name__ == "__main__":
    unittest.main(verbosity=2)
