#!/usr/bin/env python3
"""Fetch the CC0 rigged woman GLB for the Android build."""
import json
import pathlib
import urllib.request
import struct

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

# Read the GLB JSON chunk so CI can report the actual rig/morph/animation
# capabilities of the exact asset that is packaged into the APK.
if len(data) < 20:
    raise SystemExit("GLB is too short to contain a JSON chunk")
json_length, json_type = struct.unpack_from("<II", data, 12)
if json_type != 0x4E4F534A or 20 + json_length > len(data):
    raise SystemExit("GLB JSON chunk is missing or malformed")
gltf = json.loads(data[20:20 + json_length].decode("utf-8").rstrip(" \\t\\r\\n\\0"))
meshes = gltf.get("meshes", [])
morph_names = []
morph_target_count = 0
for mesh_index, mesh in enumerate(meshes):
    mesh_names = mesh.get("extras", {}).get("targetNames", [])
    for primitive in mesh.get("primitives", []):
        targets = primitive.get("targets", [])
        morph_target_count += len(targets)
        names = mesh_names if len(mesh_names) == len(targets) else [
            f"mesh_{mesh_index}_target_{i}" for i in range(len(targets))
        ]
        morph_names.extend(names)
animations = gltf.get("animations", [])
skins = gltf.get("skins", [])
nodes = gltf.get("nodes", [])
animation_channels = []
for animation_index, animation in enumerate(animations):
    channels = []
    for channel in animation.get("channels", []):
        target = channel.get("target", {})
        node_index = target.get("node")
        node_name = nodes[node_index].get("name", f"node_{node_index}") if isinstance(node_index, int) and node_index < len(nodes) else None
        channels.append({
            "node": node_name,
            "path": target.get("path")
        })
    animation_channels.append({
        "name": animation.get("name", f"animation_{animation_index}"),
        "channels": channels
    })
joint_names = []
for skin in skins:
    joint_names.append([
        nodes[index].get("name", f"node_{index}")
        for index in skin.get("joints", [])
        if isinstance(index, int) and 0 <= index < len(nodes)
    ])
META.write_text(json.dumps({
    "name": model.get("name"),
    "source": model.get("page"),
    "license": model.get("license"),
    "file": candidate.get("file"),
    "bytes": len(data),
    "mesh_count": len(meshes),
    "morph_target_count": morph_target_count,
    "morph_target_names": sorted(set(morph_names)),
    "animation_count": len(animations),
    "animation_names": [item.get("name", f"animation_{i}") for i, item in enumerate(animations)],
    "skin_count": len(skins),
    "skin_joint_counts": [len(item.get("joints", [])) for item in skins],
    "skin_joint_names": joint_names,
    "animation_channels": animation_channels
}, ensure_ascii=False, indent=2), encoding="utf-8")
print(f"Downloaded validated CC0 rigged GLB: {len(data)} bytes")
