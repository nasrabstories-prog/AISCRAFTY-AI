# Filament 1.56.0 attachment API verification

## Verified Android Java API surface

The exact Filament tag used by this app is `v1.56.0`. The following APIs
were checked against that tag's Android Java sources:

- `Engine.getTransformManager()` provides the transform manager.
- `TransformManager.getInstance(entity)` resolves an entity's transform
  component instance.
- `TransformManager.setParent(childInstance, parentInstance)` reparents a
  transform entity. The child must not be an ancestor of the new parent.
- `TransformManager.getWorldTransform(instance, float[16])` can inspect the
  resulting world transform after parenting.
- `FilamentAsset.getFirstEntityByName(name)` and
  `getEntitiesByName(name)` can locate imported glTF nodes by name.
- `FilamentAsset.getMorphTargetNames(entity)` exposes morph target names for
  renderable entities.
- `Animator.applyAnimation(index, time)` updates animated node transforms;
  `Animator.updateBoneMatrices()` updates skinned renderables.
- `RenderableManager.setMorphWeights(instance, weights, offset)` is the
  morph-weight API used by the app's existing face-expression path.

Primary source files in the exact upstream tag:
- `android/filament-android/src/main/java/com/google/android/filament/TransformManager.java`
- `android/gltfio-android/src/main/java/com/google/android/filament/gltfio/FilamentAsset.java`
- `android/gltfio-android/src/main/java/com/google/android/filament/gltfio/Animator.java`

## What this establishes

Filament 1.56.0 exposes a supported transform-parenting API and the required
asset-node and morph-target lookup APIs. This removes the earlier uncertainty
about whether a Java `setParent` call exists.

## What it does not establish

API availability is not proof that the two candidate GLBs align correctly.
The head is unskinned and has no common joints with the body. Parenting the
head mesh node to the body's `mixamorig:Head` joint is a testable approach,
not an integration result. In particular, the prototype must establish:

1. Correct parent entity and transform hierarchy after both assets load.
2. Correct local offset, orientation and scale; no neck gap or overlap.
3. Head follows body head animation without double-transforming.
4. Facial morph targets remain accessible and deform the expected regions.
5. Body skin animation and face morphs can run in the same frame.
6. No crash, resource leak, excessive memory use or unacceptable frame-time
   regression on the target Android device.

## Next controlled prototype

Keep the current bundled avatar unchanged. Load the candidate body and head as
separate `FilamentAsset` instances in an isolated prototype path. Locate the
body Head joint and candidate head mesh node by their verified names, inspect
their world transforms, then parent the head node to the joint. Apply one
body animation and one facial morph at a time before combining them. Record
diagnostics and retain a feature gate / fallback to the current avatar.

Do not mark the candidate integrated or request user installation until an APK
contains a visible prototype change and CI has passed. Device validation is
still required for visual fit and performance.
