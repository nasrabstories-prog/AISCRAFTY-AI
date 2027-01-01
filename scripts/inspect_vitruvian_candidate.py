#!/usr/bin/env python3
"""Download and structurally audit the CC0 Vitruvian head/body candidate.

Evaluation only: separate GLBs are not installed into the Android app until
shared-rig, morph, animation, Filament and device compatibility are proven.
"""
import hashlib, json, pathlib, struct, urllib.request

ROOT = pathlib.Path("build/vitruvian-candidate")
BASE = "https://raw.githubusercontent.com/ibrews/VitruvianGodot/main/"
FILES = {"head": "godot_project/vitruvian_head.glb",
         "body": "godot_project/vitruvian_body.glb"}

def download(path):
    req = urllib.request.Request(BASE + path, headers={"User-Agent": "AISCRAFTY-AI-CI"})
    with urllib.request.urlopen(req, timeout=90) as response:
        return response.read()

def inspect_glb(path):
    data = path.read_bytes()
    if len(data) < 20:
        raise ValueError(f"{path.name}: file too small")
    magic, version, declared = struct.unpack_from("<4sII", data, 0)
    if magic != b"glTF" or version != 2 or declared != len(data):
        raise ValueError(f"{path.name}: invalid GLB 2 header/length")
    size, kind = struct.unpack_from("<II", data, 12)
    if kind != 0x4E4F534A or 20 + size > len(data):
        raise ValueError(f"{path.name}: invalid JSON chunk")
    doc = json.loads(data[20:20+size].decode("utf-8").rstrip(" \t\r\n\0"))
    morph_names, morph_meshes = [], 0
    meshes = doc.get("meshes", [])
    for mesh in meshes:
        primitives = mesh.get("primitives", [])
        count = max((len(p.get("targets", [])) for p in primitives), default=0)
        if count:
            morph_meshes += 1
            names = mesh.get("extras", {}).get("targetNames", [])
            morph_names.extend(names or [f"{mesh.get('name','mesh')}:target_{i}" for i in range(count)])
    animations = [a.get("name") or f"animation_{i}" for i, a in enumerate(doc.get("animations", []))]
    return {
        "file": path.name, "bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "mesh_count": len(meshes), "skin_count": len(doc.get("skins", [])),
        "skin_joint_counts": [len(s.get("joints", [])) for s in doc.get("skins", [])],
        "animation_count": len(animations), "animation_names": animations,
        "morph_mesh_count": morph_meshes,
        "morph_target_names": sorted(set(morph_names)),
        "morph_target_name_count": len(set(morph_names))
    }

def main():
    ROOT.mkdir(parents=True, exist_ok=True)
    assets = {}
    for key, remote in FILES.items():
        local = ROOT / (key + ".glb")
        local.write_bytes(download(remote))
        assets[key] = inspect_glb(local)
    notice = download("NOTICE.md").decode("utf-8", errors="replace")
    checks = {
        "head_contains_morph_targets": assets["head"]["morph_target_name_count"] > 0,
        "body_contains_animation_clips": assets["body"]["animation_count"] > 0,
        "upstream_notice_declares_character_assets_cc0": "CC0" in notice and "character assets" in notice.lower()
    }
    result = {
        "candidate": "ibrews/VitruvianGodot",
        "source": "https://github.com/ibrews/VitruvianGodot",
        "evaluation_only": True, "assets": assets, "checks": checks,
        "integration_status": "NOT_INTEGRATED",
        "reason": "Separate head/body GLBs; shared skeleton, alignment, Filament import and Android performance remain to be verified."
    }
    (ROOT / "candidate-report.json").write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(json.dumps(result, indent=2))
    if not all(checks.values()):
        raise SystemExit("Candidate audit failed one or more required checks")

if __name__ == "__main__":
    main()
