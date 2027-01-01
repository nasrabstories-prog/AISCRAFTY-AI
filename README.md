# AISCRAFTY AI

A cross-platform visual intelligence platform for real-time camera understanding, object recognition, motion analysis, spatial intelligence, visual memory, creative generation, and geospatial analysis.

## Principles
- Cross-platform architecture from the beginning.
- Local camera processing; optional cloud workers for heavy tasks.
- Open-source models and libraries first.
- Explicit user control over saving, uploading, and deleting visual data.
- Independent engines integrated through shared contracts.

## Workspace
- `apps/mobile`: Flutter application shell.
- `backend/api`: optional FastAPI service shell.
- `packages`: planned reusable visual-engine packages.
- `docs`: architecture, privacy, and implementation records.
- `.github/workflows`: automated checks.

This is a foundation scaffold, not a feature-complete visual AI product. Camera integrations, inference models, cloud workers, 3D reconstruction, and generation engines will be added in later tested stages.

Historical implementation is preserved in `archive/aiscrafty-ai-original-2027-01-01`.

## Local checks
Flutter: `cd apps/mobile && flutter pub get && flutter analyze && flutter test`.
Backend: `cd backend/api && pip install -r requirements.txt && pytest`.

## Privacy
This scaffold does not capture, store, or upload media. Future cloud operations require explicit user action and documented retention/deletion behavior.

No project license has been selected yet. Third-party model weights and datasets require individual license review.
