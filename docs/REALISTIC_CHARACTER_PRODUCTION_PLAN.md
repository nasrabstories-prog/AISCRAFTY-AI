# AISCRAFTY AI — Realistic Human Character Production Plan

## Verified baseline
- The Android app now loads and renders the existing rigged female GLB on the user's device.
- The current asset is Grab3D's Woman Base Mesh, released under CC0-1.0.
- The publisher describes the full-quality model as 305,702 triangles with 4K PBR textures; its rigged variant includes Walk and Run clips.
- The publisher describes this as a base mesh intended for further sculpting and clothing work, not a finished bespoke digital human.
- The app uses Filament 1.56.0 and gltfio.
- The current implementation now reports actual animation clip names and facial morph-target names detected in the loaded GLB. Do not claim expressions, blinking, gaze tracking, lip sync, hair dynamics, or cloth simulation until they exist in the asset and are verified on-device.

## Target
Build one coherent, realistic female digital human with detailed face, eyes, teeth, skin, hair, clothing, hands, feet, and physically based materials. Body movement and facial performance must be authored and integrated together, not bolted on as unrelated demos.

## Parallel workstreams

### A. Character mesh and appearance
1. Preserve the current model as a working baseline while establishing proportions and visual identity.
2. Refine facial anatomy, ears, eyelids, lips, hands, feet, and body transitions.
3. Build clean deformation topology and UVs.
4. Create 4K PBR maps: base color, normal, roughness, ambient occlusion, and appropriate skin detail.
5. Create game-ready hair with authored secondary-motion bones.
6. Build complete clothing and footwear with independent meshes, thickness, folds, seams, and skinning.
7. Export GLB and validate scale, normals, textures, skeleton, and Android memory budget.

### B. Body rig and motion
1. Validate humanoid skeleton and skin weights, including shoulders, elbows, wrists, fingers, hips, knees, ankles, and toes.
2. Add neutral idle, breathing, walk, run, turn, stop, start, sit, stand, wave, reach, and gesture clips.
3. Retarget clips to the final skeleton and correct foot sliding, foot planting, joint limits, and root motion.
4. Add smooth transitions and layered upper-body gestures so facial performance can run at the same time as locomotion.

### C. Face rig and performance
1. Create facial controls / morph targets for blinks, eye closure, gaze, brows, cheeks, smile, frown, jaw, lips, and phonemes.
2. Add irregular autonomous blinking, gaze targets, subtle eye saccades, and expression blending.
3. Add speech visemes and lip-sync only when a speech/audio source is connected.
4. Keep expression weights independent from body animation so expressions can run concurrently with walking or gestures.

### D. Secondary motion and Android runtime
1. Add subtle breathing through chest/shoulder rig controls.
2. Add hair and cloth secondary motion with bounded, mobile-friendly simulation or authored bone animation.
3. Use Filament animation channels and morph weights supported by the final GLB.
4. Implement text commands as a layered state controller: movement + gesture + expression, with conflict handling and transitions.
5. Improve camera framing, studio lighting, shadows, and environment reflections.
6. Profile on target Android devices; add LODs, texture mipmaps, and adaptive quality to avoid overheating or memory pressure.

## Current implementation milestone
- The next Android build exposes the asset's actual animation and facial morph-target inventory in the on-screen diagnostic.
- The app no longer blindly plays animation clip zero on startup; it only starts a clip named idle/stand/breath when one exists.
- This is an asset-capability audit gate before choosing or building the final face rig and motion set.

## Acceptance criteria
- Full body remains framed during idle and locomotion.
- Face visibly blinks, tracks gaze, and blends multiple expressions.
- Lip shapes visibly follow speech audio when enabled.
- Walk/run transitions show planted feet and no obvious sliding.
- Hair and clothing respond naturally without unstable physics.
- All features are verified on a real Android device, not inferred from a successful CI build.
