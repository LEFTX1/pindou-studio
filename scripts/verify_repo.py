# -*- coding: utf-8 -*-
"""
Repository architecture, asset parity, and code-hygiene quality gate for pindou-studio.

Run locally or in CI before pushing:
    python scripts/verify_repo.py
"""

from __future__ import annotations

import ast
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parent.parent

FORBIDDEN_TRACKED_SUFFIXES = (".apk", ".aab", ".jks", ".keystore")
FORBIDDEN_TRACKED_EXACT = {
    "android-app/keystore.properties",
    "android-app/local.properties",
}
EXECUTABLE_TRACKED_FILES = frozenset({"android-app/gradlew"})
DELEGATE_OR_OPERATOR_IMPORTS = frozenset({"getValue", "setValue"})


def _check_git_hygiene(errors: list[str]) -> None:
    if not (ROOT / ".git").exists():
        return
    staged = subprocess.check_output(
        ["git", "-C", str(ROOT), "ls-files", "--stage"],
        text=True,
        encoding="utf-8",
    ).splitlines()
    tracked = [line.split("\t", 1)[1] for line in staged if "\t" in line]
    for line in staged:
        meta, _, path = line.partition("\t")
        if path in EXECUTABLE_TRACKED_FILES and not meta.startswith("100755"):
            errors.append(f"[git] {path} must be tracked as executable (100755), found {meta.split()[0]}")
    for rel in tracked:
        norm = rel.replace("\\", "/").strip()
        low = norm.lower()
        if low.endswith(FORBIDDEN_TRACKED_SUFFIXES) or norm in FORBIDDEN_TRACKED_EXACT:
            errors.append(f"[git] Forbidden secret/binary file tracked: {norm}")
        if "__pycache__/" in norm or low.endswith((".pyc", ".pyo")):
            errors.append(f"[git] Python bytecode cache tracked: {norm}")


def _check_palette_parity(errors: list[str]) -> None:
    android_pal = ROOT / "android-app" / "app" / "src" / "main" / "assets" / "domestic_standard_palette.json"
    web_pal = ROOT / "web-studio" / "pindou_core" / "data" / "domestic_standard_palette.json"
    for p in (android_pal, web_pal):
        if not p.is_file():
            errors.append(f"[palette] Missing palette JSON: {p.relative_to(ROOT)}")
            return

    h_android = hashlib.sha256(android_pal.read_bytes()).hexdigest()
    h_web = hashlib.sha256(web_pal.read_bytes()).hexdigest()
    if h_android != h_web:
        errors.append(f"[palette] Palette SSOT drift: android({h_android[:12]}) != web-studio({h_web[:12]})")

    entries = json.loads(android_pal.read_text(encoding="utf-8"))
    if not isinstance(entries, list) or len(entries) != 221:
        errors.append(f"[palette] Expected 221 entries in palette JSON, got {len(entries) if isinstance(entries, list) else type(entries)}")
        return
    codes = [e.get("code") for e in entries]
    if len(set(codes)) != 221:
        errors.append("[palette] Duplicate MARD codes found in domestic_standard_palette.json")


def _check_deliveries_sync(errors: list[str]) -> None:
    deliv_dir = ROOT / "deliveries"
    json_path = deliv_dir / "data" / "deliveries.json"
    js_path = deliv_dir / "data" / "deliveries.js"
    index_path = deliv_dir / "index.html"

    for p in (json_path, js_path, index_path, deliv_dir / "styles.css", deliv_dir / "reviews.js", deliv_dir / "app.js"):
        if not p.is_file():
            errors.append(f"[deliveries] Missing required delivery hub file: {p.relative_to(ROOT)}")
            return

    index_lines = index_path.read_text(encoding="utf-8").splitlines()
    if len(index_lines) > 120:
        errors.append(f"[deliveries] index.html should stay separated & concise (got {len(index_lines)} lines > 120)")

    records = json.loads(json_path.read_text(encoding="utf-8"))
    expected_js = "window.PINDOU_DELIVERIES = " + json.dumps(records, ensure_ascii=False, indent=2) + ";\n"
    actual_js = js_path.read_text(encoding="utf-8")
    if actual_js != expected_js:
        errors.append("[deliveries] deliveries.js is out of sync with deliveries.json (run scripts/archive_delivery.py --sync-only)")

    for rec in records:
        ver = rec.get("id", "?")
        comp_codes: list[str] = []
        for c in rec.get("comparisons") or []:
            code = c.get("code")
            if not code:
                errors.append(f"[deliveries] Missing comparison code in {ver}: {c.get('title')}")
            else:
                comp_codes.append(code)
            for key in ("refImg", "beforeImg", "afterImg", "altAfterImg"):
                rel = c.get(key)
                if rel and not (deliv_dir / rel).is_file():
                    errors.append(f"[deliveries] Missing image {rel} referenced by {ver}-#{code}")
        if len(comp_codes) != len(set(comp_codes)):
            errors.append(f"[deliveries] Duplicate comparison codes in {ver}: {comp_codes}")

        mat_codes: list[str] = []
        for m in rec.get("matrices") or []:
            code = m.get("code")
            if not code:
                errors.append(f"[deliveries] Missing matrix code in {ver}: {m.get('title')}")
            else:
                mat_codes.append(code)
            for row in m.get("rows") or []:
                ref_rel = row.get("refImg")
                if ref_rel and not (deliv_dir / ref_rel).is_file():
                    errors.append(f"[deliveries] Missing matrix refImg {ref_rel} referenced by {ver}-#{code}")
                for cell in row.get("cells") or []:
                    for key in ("img", "beforeImg", "afterImg", "beforeCropImg", "afterCropImg"):
                        rel = cell.get(key)
                        if rel and not (deliv_dir / rel).is_file():
                            errors.append(f"[deliveries] Missing matrix image {rel} referenced by {ver}-#{code}")
        if len(mat_codes) != len(set(mat_codes)):
            errors.append(f"[deliveries] Duplicate matrix codes in {ver}: {mat_codes}")

        sh_codes: list[str] = []
        for s in rec.get("showcase") or []:
            code = s.get("code")
            if not code:
                errors.append(f"[deliveries] Missing showcase code in {ver}: {s.get('title')}")
            else:
                sh_codes.append(code)
            rel = s.get("img")
            if rel and not (deliv_dir / rel).is_file():
                errors.append(f"[deliveries] Missing showcase image {rel} referenced by {ver}-#{code}")
        if len(sh_codes) != len(set(sh_codes)):
            errors.append(f"[deliveries] Duplicate showcase codes in {ver}: {sh_codes}")


def _check_manifest_alignment(errors: list[str]) -> None:
    gradle_path = ROOT / "android-app" / "app" / "build.gradle.kts"
    manifest_path = ROOT / "update" / "version.json"
    if not gradle_path.is_file() or not manifest_path.is_file():
        errors.append("[manifest] Missing build.gradle.kts or update/version.json")
        return

    gradle_txt = gradle_path.read_text(encoding="utf-8")
    vc_m = re.search(r"versionCode\s*=\s*(\d+)", gradle_txt)
    vn_m = re.search(r'versionName\s*=\s*"([^"]+)"', gradle_txt)
    if not vc_m or not vn_m:
        errors.append("[manifest] Could not parse versionCode / versionName from app/build.gradle.kts")
        return

    gradle_vc = int(vc_m.group(1))
    gradle_vn = vn_m.group(1)
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if manifest.get("versionCode") != gradle_vc or manifest.get("versionName") != gradle_vn:
        errors.append(
            f"[manifest] Version drift: Gradle={gradle_vn}({gradle_vc}) vs "
            f"update/version.json={manifest.get('versionName')}({manifest.get('versionCode')})"
        )
    sha = str(manifest.get("sha256", ""))
    if not re.fullmatch(r"[0-9a-f]{64}", sha):
        errors.append(f"[manifest] Invalid sha256 in update/version.json: {sha!r}")
    mirrors = manifest.get("apkMirrors") or []
    if not mirrors or not any(f"v{gradle_vn}" in m for m in mirrors):
        errors.append(f"[manifest] apkMirrors missing v{gradle_vn} link")


def _check_python_quality(errors: list[str]) -> None:
    py_roots = [ROOT / "scripts", ROOT / "tests", ROOT / "web-studio"]
    py_files: list[Path] = []
    for base in py_roots:
        if base.is_dir():
            for p in sorted(base.rglob("*.py")):
                if "__pycache__" not in p.parts:
                    py_files.append(p)

    for p in py_files:
        rel = p.relative_to(ROOT).as_posix()
        src = p.read_text(encoding="utf-8")
        try:
            tree = ast.parse(src, filename=rel)
            compile(tree, rel, "exec")
        except SyntaxError as exc:
            errors.append(f"[python] SyntaxError in {rel}:{exc.lineno}: {exc.msg}")
            continue

        all_exports: set[str] = set()
        for stmt in tree.body:
            if isinstance(stmt, ast.Assign):
                for tgt in stmt.targets:
                    if isinstance(tgt, ast.Name) and tgt.id == "__all__" and isinstance(stmt.value, (ast.List, ast.Tuple)):
                        for elt in stmt.value.elts:
                            if isinstance(elt, ast.Constant) and isinstance(elt.value, str):
                                all_exports.add(elt.value)

        used_names = {n.id for n in ast.walk(tree) if isinstance(n, ast.Name)} | all_exports
        for node in ast.walk(tree):
            if isinstance(node, ast.Import):
                for alias in node.names:
                    sym = alias.asname or alias.name.split(".")[0]
                    if sym not in used_names:
                        errors.append(f"[python] Unused import {sym!r} in {rel}:{node.lineno}")
            elif isinstance(node, ast.ImportFrom):
                if node.module == "__future__":
                    continue
                for alias in node.names:
                    if alias.name == "*":
                        continue
                    sym = alias.asname or alias.name
                    if sym not in used_names:
                        errors.append(f"[python] Unused import {sym!r} in {rel}:{node.lineno}")


def _check_kotlin_cleanliness(errors: list[str]) -> None:
    kt_root = ROOT / "android-app" / "app" / "src" / "main" / "kotlin"
    if not kt_root.is_dir():
        return
    for kt in sorted(kt_root.rglob("*.kt")):
        rel = kt.relative_to(ROOT).as_posix()
        txt = kt.read_text(encoding="utf-8")
        lines = txt.splitlines()
        if len(lines) > 1350:
            errors.append(f"[kotlin] File exceeds 1350 lines ({len(lines)}L) — split modularly: {rel}")

        body = "\n".join(l for l in lines if not l.startswith("import ") and not l.startswith("package "))
        for i, l in enumerate(lines, 1):
            m = re.match(r"^import\s+[\w.]+\.(\w+)(?:\s+as\s+(\w+))?$", l.strip())
            if m:
                sym = m.group(2) or m.group(1)
                if sym in DELEGATE_OR_OPERATOR_IMPORTS:
                    continue
                if not re.search(rf"\b{re.escape(sym)}\b", body):
                    errors.append(f"[kotlin] Unused import {sym} in {rel}:{i}")

            pm = re.match(r"^\s*private\s+(?:fun|class|object|data\s+class|val|const\s+val)\s+(?:<[^>]+>\s*)?(\w+)", l)
            if pm:
                sym = pm.group(1)
                if len(re.findall(rf"\b{re.escape(sym)}\b", txt)) <= 1:
                    errors.append(f"[kotlin] Unused private symbol {sym} in {rel}:{i}")


def _check_overseas_palette_parity(errors: list[str]) -> None:
    android_ovs = ROOT / "android-app" / "app" / "src" / "main" / "assets" / "overseas_palettes.json"
    web_ovs = ROOT / "web-studio" / "pindou_core" / "data" / "overseas_palettes.json"
    for p in (android_ovs, web_ovs):
        if not p.is_file():
            errors.append(f"[palette] Missing overseas SSOT JSON: {p.relative_to(ROOT)}")
            return
    if hashlib.sha256(android_ovs.read_bytes()).hexdigest() != hashlib.sha256(web_ovs.read_bytes()).hexdigest():
        errors.append("[palette] overseas_palettes.json drift between Android assets and Web data")
        return
    try:
        ovs = json.loads(web_ovs.read_text(encoding="utf-8"))
        for bk, expected_min in (("PERLER", 95), ("HAMA", 85), ("ARTKAL_C", 160), ("ARTKAL_S", 180)):
            colors = (ovs.get(bk) or {}).get("colors") or []
            if len(colors) < expected_min:
                errors.append(f"[palette] Overseas chart {bk} has only {len(colors)} entries (expected >= {expected_min})")
        dom = json.loads((ROOT / "web-studio" / "pindou_core" / "data" / "domestic_standard_palette.json").read_text(encoding="utf-8"))
        for entry in dom:
            if not str(entry.get("name_en", "")).strip():
                errors.append(f"[palette] Missing name_en for {entry.get('code')}")
                break
            brands = entry.get("brands") or {}
            for bk in ("PERLER", "HAMA", "ARTKAL_C", "ARTKAL_S"):
                if not str(brands.get(bk, "")).strip():
                    errors.append(f"[palette] Missing {bk} brand mapping on {entry.get('code')}")
                    break
    except Exception as exc:
        errors.append(f"[palette] Failed parsing overseas/domestic SSOT: {exc}")


def run_all_checks() -> list[str]:
    errors: list[str] = []
    _check_git_hygiene(errors)
    _check_palette_parity(errors)
    _check_overseas_palette_parity(errors)
    _check_deliveries_sync(errors)
    _check_manifest_alignment(errors)
    _check_python_quality(errors)
    _check_kotlin_cleanliness(errors)
    return errors


def main() -> int:
    errors = run_all_checks()
    if errors:
        print(f"verify_repo.py FAILED ({len(errors)} issue(s)):", file=sys.stderr)
        for err in errors:
            print(f"  - {err}", file=sys.stderr)
        return 1
    print("verify_repo.py PASSED: git hygiene, 221-color palette SSOT, deliveries sync, manifest, Python & Kotlin checks all green.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
