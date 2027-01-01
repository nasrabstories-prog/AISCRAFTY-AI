# AISCRAFTY AI

A cross-platform visual intelligence platform for real-time camera understanding, object recognition, motion analysis, spatial intelligence, visual memory, creative generation, and geospatial analysis.

## Principles
- Cross-platform architecture from the beginning.
- Local camera processing; optional cloud workers for heavy tasks.
- Open-source models and libraries first, with documented platform-native fallbacks where needed.
- Explicit user control over saving, uploading, and deleting visual data.
- Independent engines integrated through shared contracts.

## Workspace
- `apps/mobile`: Flutter application shell and camera experience.
- `backend/api`: optional FastAPI service shell.
- `packages`: planned reusable visual-engine packages.
- `docs`: architecture, privacy, and implementation records.
- `.github/workflows`: automated checks.

## Implemented
- Camera preview and user-triggered image capture.
- Local brightness and image-dimension analysis.
- First mobile object-detection integration using the on-device ML Kit base model. The user must capture an image; detected labels and confidence values are then displayed locally.
- Captured images are not automatically uploaded or retained by this feature.

## Current limitations
The object detector currently targets Android and iOS only; web and desktop need separate inference adapters. Its base model recognizes a limited set of object categories and is not full scene understanding or continuous real-time tracking. The Flutter bridge is community-maintained and the native ML Kit inference engine is Google-provided, so this is a pragmatic mobile baseline rather than the project's final open-source model choice. See [engine contracts](docs/architecture/engine-contracts.md).

This is an evolving foundation, not a feature-complete visual AI product. Motion analysis, spatial understanding, visual memory, cloud workers, 3D reconstruction, and generation will be added in later tested stages.

Historical implementation is preserved in `archive/aiscrafty-ai-original-2027-01-01`.

## Local checks
Flutter: `cd apps/mobile && flutter pub get && flutter analyze && flutter test`.
Backend: `cd backend/api && pip install -r requirements.txt && pytest`.

## Privacy
This scaffold does not upload media automatically. Future cloud operations require explicit user action and documented retention/deletion behavior.

No project license has been selected yet. Third-party model weights and datasets require individual license review.
