# Vitruvian candidate evaluation

## Current decision
The upstream VitruvianGodot project declares its character assets CC0 in
`NOTICE.md` and its tool/shader code MIT. The head and body are distributed
as separate GLB files. AISCRAFTY currently uses Filament/gltfio on Android.

## Evaluation sequence
1. Download the upstream head and body GLBs in CI without changing the shipped app asset.
2. Parse GLB 2 JSON chunks and record mesh, skin, animation and morph-target metadata.
3. Confirm the head has usable facial morph targets and the body has locomotion clips.
4. Next, inspect node/skin joint mappings and coordinate alignment; test whether the
   head can be attached to the body's skeleton without losing facial morph targets.
5. Only after a combined asset is produced and validated, test Filament import and
   Android memory/performance. Keep the existing avatar as fallback until device tests pass.

## Safety gate
A green Android build is not proof of a merged character. The evaluation workflow
must report `NOT_INTEGRATED` until all rig, face, animation, renderer and device
checks have evidence. No candidate asset is copied over `aiscrafty_woman.glb`
during this phase.
