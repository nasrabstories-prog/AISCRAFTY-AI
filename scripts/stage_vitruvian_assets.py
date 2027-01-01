#!/usr/bin/env python3
"""Stage the audited Vitruvian head/body GLBs as opt-in Android assets.

This does not replace the currently displayed avatar and does not claim that
the two assets are attached or visually aligned at runtime.
"""
import hashlib
import json
import pathlib
import shutil

source = pathlib.Path("build/vitruvian-candidate")
target = pathlib.Path("app/src/main/assets/vitruvian-prototype")
target.mkdir(parents=True, exist_ok=True)
manifest = {"prototype_only": True, "runtime_integration": "NOT_IMPLEMENTED", "files": {}}
for name in ("head", "body"):
    src = source / f"{name}.glb"
    if not src.is_file() or src.stat().st_size < 1024:
        raise SystemExit(f"Missing or invalid candidate asset: {src}")
    dst = target / f"vitruvian_{name}.glb"
    shutil.copyfile(src, dst)
    digest = hashlib.sha256(dst.read_bytes()).hexdigest()
    manifest["files"][dst.name] = {"bytes": dst.stat().st_size, "sha256": digest}
(target / "prototype-manifest.json").write_text(json.dumps(manifest, indent=2), encoding="utf-8")
print(json.dumps(manifest, indent=2))
