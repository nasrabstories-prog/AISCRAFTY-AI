#!/usr/bin/env python3
"""Structural compatibility audit for the separate Vitruvian head/body GLBs.

This remains evaluation-only. A passing structural report is not proof of
visual alignment or Filament compatibility; those require a runtime prototype.
"""
import hashlib
import json
import pathlib
import struct
import urllib.request

ROOT = pathlib.Path("build/vitruvian-candidate")
BASE = "https://raw.githubusercontent.com/ibrews/VitruvianGodot/main/"
FILES = {
    "head": "godot_project/vitruvian_head.glb",
    "body": "godot_project/vitruvian_body.glb",
}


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
    doc = json.loads(data[20:20 + size].decode("utf-8").rstrip(" \\t\\r\\n\\0"))

    meshes = doc.get("meshes", [])
    morph_names = []
    morph_meshes = 0
    for mesh in meshes:
        count = max((len(p.get("targets", [])) for p in mesh.get("primitives", [])), default=0)
        if count:
            morph_meshes += 1
            names = mesh.get("extras", {}).get("targetNames", [])
            morph_names.extend(names or [f"{mesh.get('name', 'mesh')}:target_{i}" for i in range(count)])

    nodes = doc.get("nodes", [])
    node_rows = []
    for i, node in enumerate(nodes):
        row = {
            "index": i,
            "name": node.get("name", f"node_{i}"),
            "mesh": node.get("mesh"),
            "skin": node.get("skin"),
            "children": node.get("children", []),
            "translation": node.get("translation", [0, 0, 0]),
            "rotation": node.get("rotation", [0, 0, 0, 1]),
            "scale": node.get("scale", [1, 1, 1]),
        }
        node_rows.append(row)

    skins = []
    for skin in doc.get("skins", []):
        joints = skin.get("joints", [])
        skins.append({
            "name": skin.get("name"),
            "skeleton_root_node": skin.get("skeleton"),
            "joint_count": len(joints),
            "joint_nodes": [
                {"index": j, "name": nodes[j].get("name", f"node_{j}")}
                for j in joints if j < len(nodes)
            ],
            "inverse_bind_matrices_accessor": skin.get("inverseBindMatrices"),
        })

    animations = []
    for ai, anim in enumerate(doc.get("animations", [])):
        channels = []
        samplers = anim.get("samplers", [])
        for channel in anim.get("channels", []):
            target = channel.get("target", {})
            ni = target.get("node")
            channels.append({
                "node_index": ni,
                "node_name": nodes[ni].get("name", f"node_{ni}") if ni is not None and ni < len(nodes) else None,
                "path": target.get("path"),
                "sampler": channel.get("sampler"),
            })
        animations.append({
            "name": anim.get("name") or f"animation_{ai}",
            "channel_count": len(channels),
            "channels": channels,
        })

    parents = {}
    for parent, node in enumerate(nodes):
        for child in node.get("children", []):
            parents.setdefault(child, []).append(parent)

    return {
        "file": path.name,
        "bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "mesh_count": len(meshes),
        "mesh_names": [m.get("name", f"mesh_{i}") for i, m in enumerate(meshes)],
        "skin_count": len(skins),
        "skins": skins,
        "animation_count": len(animations),
        "animations": animations,
        "morph_mesh_count": morph_meshes,
        "morph_target_names": sorted(set(morph_names)),
        "morph_target_name_count": len(set(morph_names)),
        "nodes": node_rows,
        "node_parent_indices": {str(k): v for k, v in parents.items()},
        "scene_roots": doc.get("scenes", [{}])[doc.get("scene", 0)].get("nodes", [])
            if doc.get("scenes") else [],
        "accessor_count": len(doc.get("accessors", [])),
    }


def main():
    ROOT.mkdir(parents=True, exist_ok=True)
    assets = {}
    for key, remote in FILES.items():
        local = ROOT / (key + ".glb")
        local.write_bytes(download(remote))
        assets[key] = inspect_glb(local)

    notice = download("NOTICE.md").decode("utf-8", errors="replace")
    head_joint_names = {j["name"] for s in assets["head"]["skins"] for j in s["joint_nodes"]}
    body_joint_names = {j["name"] for s in assets["body"]["skins"] for j in s["joint_nodes"]}
    common_joint_names = sorted(head_joint_names & body_joint_names)
    body_head_joint = next(
        (j for skin in assets["body"]["skins"] for j in skin["joint_nodes"]
         if j["name"].lower().endswith(":head")),
        None,
    )
    head_morph_meshes = [
        node for node in assets["head"]["nodes"]
        if node["mesh"] is not None
        and any(
            mesh.get("name") == node["name"]
            and max((len(p.get("targets", [])) for p in mesh.get("primitives", [])), default=0) > 0
            for mesh in []
        )
    ]
    head_animation_channels = []
    for clip in assets["body"]["animations"]:
        if any(c["node_name"] == (body_head_joint or {}).get("name")
               and c["path"] == "rotation" for c in clip["channels"]):
            head_animation_channels.append(clip["name"])

    checks = {
        "head_contains_morph_targets": assets["head"]["morph_target_name_count"] > 0,
        "body_contains_animation_clips": assets["body"]["animation_count"] > 0,
        "body_has_head_joint": body_head_joint is not None,
        "body_animations_drive_head_rotation": len(head_animation_channels) > 0,
        "upstream_notice_declares_character_assets_cc0":
            "CC0" in notice and "character assets" in notice.lower(),
    }
    result = {
        "candidate": "ibrews/VitruvianGodot",
        "source": "https://github.com/ibrews/VitruvianGodot",
        "evaluation_only": True,
        "assets": assets,
        "cross_asset_comparison": {
            "head_skin_count": assets["head"]["skin_count"],
            "body_skin_count": assets["body"]["skin_count"],
            "head_joint_names": sorted(head_joint_names),
            "body_joint_names": sorted(body_joint_names),
            "common_joint_names": common_joint_names,
            "common_joint_name_count": len(common_joint_names),
            "head_mesh_nodes": [n for n in assets["head"]["nodes"] if n["mesh"] is not None],
            "body_mesh_nodes": [n for n in assets["body"]["nodes"] if n["mesh"] is not None],
            "body_head_joint": body_head_joint,
            "body_animation_clips_with_head_rotation": head_animation_channels,
            "attachment_assessment": (
                "POTENTIALLY_ATTACHABLE_BY_TRANSFORM_PARENTING"
                if body_head_joint and assets["head"]["morph_target_name_count"] > 0
                else "NOT_ESTABLISHED"
            ),
            "attachment_limitations": [
                "Head GLB has no skin and shares no joint names with the body.",
                "Rigid parenting to the body's Head joint may transfer head motion, but must be proven in Filament.",
                "Visual alignment, scale, neck seam, eye orientation and morph deformation must be tested in a runtime prototype.",
            ],
        },
        "checks": checks,
        "integration_status": "NOT_INTEGRATED",
        "reason": (
            "The head and body are separate GLBs. Node transforms, common rig binding, "
            "visual alignment, Filament import and Android performance still require "
            "a controlled runtime prototype."
        ),
    }
    (ROOT / "candidate-report.json").write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(json.dumps(result, indent=2))
    if not all(checks.values()):
        raise SystemExit("Candidate audit failed one or more required checks")


if __name__ == "__main__":
    main()
