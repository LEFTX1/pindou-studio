# -*- coding: utf-8 -*-
"""Repository-level automated tests for scripts, delivery schema, and static invariants."""

from __future__ import annotations

import functools
import json
from pathlib import Path
import tempfile
import threading
import unittest
import urllib.error
import urllib.request

import archive_delivery
import publish_update_manifest
import serve_deliveries
import verify_repo

REPO_ROOT = Path(__file__).resolve().parent.parent


class TestRepoScriptsAndInvariants(unittest.TestCase):
    def test_verify_repo_gate_passes(self) -> None:
        errors = verify_repo.run_all_checks()
        self.assertEqual(errors, [], f"Repo invariant failures: {errors}")

    def test_normalize_case_codes_assigns_unique_defaults(self) -> None:
        records = [
            {
                "id": "v9.9.9",
                "matrices": [{"title": "Matrix A"}],
                "comparisons": [{"title": "Case A"}, {"code": "02", "title": "Case B"}],
                "showcase": [{"title": "Shot A"}],
            }
        ]
        normalized = archive_delivery.normalize_case_codes(records)
        self.assertEqual([m["code"] for m in normalized[0]["matrices"]], ["M01"])
        self.assertEqual([c["code"] for c in normalized[0]["comparisons"]], ["01", "02"])
        self.assertEqual([s["code"] for s in normalized[0]["showcase"]], ["S01"])

    def test_publish_manifest_compute_sha256_and_history_merge(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            tmp_dir = Path(tmp)
            apk = tmp_dir / "sample.apk"
            apk.write_bytes(b"pindou-studio-test-apk-payload")
            out_manifest = tmp_dir / "version.json"
            out_manifest.write_text(
                json.dumps(
                    {
                        "versionCode": 12,
                        "versionName": "1.3.1",
                        "changelog": "prev notes",
                        "releaseHistory": [{"versionCode": 12, "versionName": "1.3.1", "notes": "prev notes"}],
                    }
                ),
                encoding="utf-8",
            )
            digest = publish_update_manifest.compute_sha256(apk)
            self.assertEqual(len(digest), 64)
            rc = publish_update_manifest.main(
                [
                    "--apk",
                    str(apk),
                    "--version-code",
                    "13",
                    "--version-name",
                    "1.3.2",
                    "--changelog",
                    "new notes",
                    "--github-url",
                    "https://github.com/LEFTX1/pindou-studio/releases/download/v1.3.2/pindou-studio-v1.3.2-release.apk",
                    "--out",
                    str(out_manifest),
                ]
            )
            self.assertEqual(rc, 0)
            written = json.loads(out_manifest.read_text(encoding="utf-8"))
            self.assertEqual(written["versionCode"], 13)
            self.assertEqual(written["sha256"], digest)
            self.assertEqual([h["versionCode"] for h in written["releaseHistory"]], [13, 12])


    def test_overseas_ssot_palette_parity(self) -> None:
        web_ovs = verify_repo.ROOT / "web-studio" / "pindou_core" / "data" / "overseas_palettes.json"
        android_ovs = verify_repo.ROOT / "android-app" / "app" / "src" / "main" / "assets" / "overseas_palettes.json"
        self.assertTrue(web_ovs.is_file())
        self.assertTrue(android_ovs.is_file())
        self.assertEqual(web_ovs.read_bytes(), android_ovs.read_bytes())

        data = json.loads(web_ovs.read_text(encoding="utf-8"))
        for bk in ("PERLER", "HAMA", "ARTKAL_C", "ARTKAL_S"):
            self.assertIn(bk, data)
            self.assertGreater(len(data[bk]["colors"]), 85)

    def test_serve_deliveries_reviews_api_roundtrip(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            tmp_dir = Path(tmp)
            reviews_file = tmp_dir / "user_reviews.json"

            class TestHandler(serve_deliveries.QuietHandler):
                reviews_path = reviews_file

            handler = functools.partial(TestHandler, directory=str(tmp_dir))
            server = serve_deliveries.ReusableTCPServer(("127.0.0.1", 0), handler)
            port = server.server_address[1]
            thread = threading.Thread(target=server.serve_forever, daemon=True)
            thread.start()
            try:
                base = f"http://127.0.0.1:{port}/api/reviews"
                with urllib.request.urlopen(base) as resp:
                    self.assertEqual(resp.status, 200)
                    self.assertEqual(json.loads(resp.read().decode("utf-8")), {})

                payload = {
                    "v2.4.3::comp::01": {
                        "versionId": "v2.4.3",
                        "kind": "comparison",
                        "code": "#01",
                        "label": "赫本 45×60",
                        "verdict": "after",
                        "tags": ["五官更清晰"],
                        "reason": "双眼清晰",
                    }
                }
                req = urllib.request.Request(
                    base,
                    data=json.dumps(payload, ensure_ascii=False).encode("utf-8"),
                    headers={"Content-Type": "application/json"},
                    method="POST",
                )
                with urllib.request.urlopen(req) as resp:
                    self.assertEqual(resp.status, 200)
                    res_data = json.loads(resp.read().decode("utf-8"))
                    self.assertTrue(res_data["ok"])
                    self.assertEqual(res_data["count"], 1)

                with urllib.request.urlopen(base) as resp:
                    self.assertEqual(json.loads(resp.read().decode("utf-8")), payload)

                bad_req = urllib.request.Request(
                    base,
                    data=b"{not-valid-json",
                    headers={"Content-Type": "application/json"},
                    method="POST",
                )
                with self.assertRaises(urllib.error.HTTPError) as ctx:
                    urllib.request.urlopen(bad_req)
                self.assertEqual(ctx.exception.code, 400)
            finally:
                server.shutdown()
                server.server_close()
                thread.join(timeout=2.0)


if __name__ == "__main__":
    unittest.main(verbosity=2)
