# Vitruvian candidate evaluation

## Current decision
The upstream VitruvianGodot project declares its character assets CC0 in
`NOTICE.md`. The head and body are separate GLB files and are not yet integrated
into AISCRAFTY AI. The Android app uses Filament/gltfio.

## Verified structural findings
- Head GLB: 7 meshes, 26 facial morph targets, no skin and no embedded animations.
- Body GLB: 3 meshes, one skin with 52 joints, and 6 animation clips.
- The body skeleton contains `mixamorig:Head`; body animation channels include
  head rotation.
- The head has no skin/joints, so it does not share a skinned rig with the body.
  A possible route is to parent the unskinned head mesh group to the body's Head
  joint while retaining morph weights. This is only a hypothesis until tested in
  Filament; a matching joint name alone does not establish correct alignment.

## Evaluation sequence
1. Download the upstream head and body GLBs in CI without changing the shipped app asset.
2. Parse GLB 2 data and record mesh, skin, animation, morph-target and node metadata.
3. Confirm the head has facial morph targets and the body has animation clips.
4. Identify the body's Head joint and confirm animation channels drive its rotation.
5. Build a controlled Android/Filament prototype that loads both assets, parents
   the head mesh group to the Head joint, applies morph weights, and checks the
   neck seam, scale, orientation, eye placement and facial deformations.
6. Measure rendering stability, memory and frame performance on the target phone.
7. Only after visual and device validation, consider replacing the current avatar.
   Keep the existing avatar as fallback until then.

## Safety gate
A green CI build proves the audit script and existing Android app compile; it does
not prove a merged character. The candidate must remain `NOT_INTEGRATED` until
rig attachment, facial morph playback, animation, Filament rendering and device
checks have evidence. No candidate asset is copied over `aiscrafty_woman.glb`
during this evaluation phase.
