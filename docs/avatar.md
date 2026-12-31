# Avatar specification

A realistic adult female digital human, full body, dark hair, modern black/navy technical clothing and restrained blue accents.

## Required asset features
- glTF 2.0 GLB with PBR base-color, metallic-roughness and normal textures
- humanoid skeleton with body and hair joints
- facial blend shapes for blinking, expressions and visemes
- animation clips for idle breathing, listening, thinking, speaking, success and error
- optional secondary-motion setup for hair and cloth

## Runtime behavior
Touch rotation and pinch zoom are supported by the current preview surface. Production character animation, eye tracking, dynamic breathing, facial expressions, hair/cloth simulation and lip synchronization require the final rigged asset and runtime integration.

## Quality budgets (targets, not measured)
Low: 25k triangles, 1024 textures, 30 FPS. Balanced: 50k triangles, 2048 textures, 30 FPS. High: 80k triangles, 2048 textures, 60 FPS on capable devices. Hair should use mobile-friendly cards and avoid expensive transparency.

## Delivery gates
Asset license verified; GLB validator passes; skeleton, facial blend shapes and animation clips tested; portrait framing verified; real-device FPS, thermal and memory tests; Arabic/English and accessibility tests.
