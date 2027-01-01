# Implementation roadmap

## Stage 1 — Foundation
- Cross-platform Flutter workspace.
- Optional FastAPI service shell.
- Shared conventions, documentation, and CI checks.
- No camera capture or media upload in this stage.

## Stage 2 — Local live vision
- Android and iOS camera adapters.
- Permission and lifecycle handling.
- Frame throttling and device capability detection.
- Local scene/object inference prototype.

## Stage 3 — Perception engines
- OCR, object categories, plants/animals/vehicles.
- Face landmarks and expression descriptors with conservative interpretation.
- Pose, hand landmarks, tracking, and video analysis.

## Stage 4 — Spatial and memory
- Depth estimation and multi-view reconstruction.
- Consent-based visual memory and image comparison.

## Stage 5 — Creative and geospatial
- Image generation/editing and image-to-video integrations.
- 3D character/environment generation.
- Satellite imagery analysis and geospatial comparisons.

## Stage 6 — Integration and release
- Cross-platform compatibility matrix.
- Performance, privacy, security, and resilience testing.
- Release packaging only after platform-specific builds pass.
