#!/usr/bin/env python3
"""Fetch the CC0 rigged woman GLB for the Android build."""
import json
import pathlib
import urllib.request

API = "https://grab3d.com/api/v1/models/woman-base-character.json"
OUT = pathlib.Path("app/src/main/assets/aiscrafty_woman.glb")
META = pathlib.Path("app/src/main/assets/aiscrafty_woman_license.json")

request = urllib.request.Request(API, headers={"User-Agent": "AISCRAFTY-AI-build/1.0"})
with urllib.request.urlopen(request, timeout=60) as response:
    model = json.load(response)

if model.get("license") != "CC0-1.0":
    raise SystemExit("Refusing model: license is not CC0-1.0")
rigged = model.get("rigged")
if not rigged:
    raise SystemExit("No rigged variant is published for this model")
files = rigged.get("files", [])
candidate = next((f for f in files if f.get("format") == "glb"), None)
if not candidate or not candidate.get("url"):
    raise SystemExit("Rigged GLB download URL is missing")

OUT.parent.mkdir(parents=True, exist_ok=True)
download = urllib.request.Request(candidate["url"], headers={"User-Agent": "AISCRAFTY-AI-build/1.0"})
with urllib.request.urlopen(download, timeout=180) as response:
    data = response.read()
if len(data) < 1024 or data[:4] != b"glTF":
    raise SystemExit("Downloaded file is not a valid binary GLB")
OUT.write_bytes(data)
META.write_text(json.dumps({
    "name": model.get("name"),
    "source": model.get("page"),
    "license": model.get("license"),
    "animations": rigged.get("animations", []),
    "file": candidate.get("file"),
    "bytes": len(data)
}, ensure_ascii=False, indent=2), encoding="utf-8")
print(f"Downloaded validated CC0 rigged GLB: {len(data)} bytes")
