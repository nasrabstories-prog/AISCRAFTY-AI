# Visual engine contracts

Stage 2 defines stable contracts. Stage 4 adds the first native on-device inference integration.

## Shared engine capabilities

- Live camera
- Scene understanding
- Object recognition
- Motion analysis
- Spatial understanding
- Visual memory
- Creative generation
- Geospatial analysis

## Lifecycle

Each engine exposes a stable descriptor, a lifecycle state, and initialize/analyze/dispose operations. Flutter and Python contracts are intentionally parallel while allowing platform-specific implementations.

## Data boundary

A frame is passed to an engine as an in-memory value. The contracts do not persist frames, upload them, or write them to logs. Any future persistence or cloud processing must be a separate explicit opt-in flow with deletion and retention rules.

## Integration order

1. Implement local camera adapters per platform.
2. Add lightweight on-device object and scene inference.
3. Add motion and spatial processing.
4. Add opt-in visual memory.
5. Add cloud-backed heavy processing and creative tools only behind explicit user consent.

## Stage 4: local object detection

The Android/iOS app now calls the ML Kit base object detector on a user-captured image. The model runs on-device; the app displays detected object labels, confidence values, and bounding-box dimensions alongside the existing local brightness metrics. No frame is uploaded or retained by this feature.

The Flutter bridge is community-maintained and is not an official Google Flutter SDK. ML Kit's native inference is provided by Google; this first integration is a pragmatic mobile baseline rather than an open-source model. Keep the engine behind its own adapter so it can later be replaced by an open model/runtime (for example, a compatible TensorFlow Lite model) and add equivalent platform-specific implementations for desktop/web.

The ML Kit base model supports a limited set of object categories; it is not general-purpose scene understanding and does not identify every object. The first release is single-image inference after explicit capture, not continuous real-time tracking.

## Platform constraints

The ML Kit Flutter plugin supports Android and iOS, not web or desktop. The current Android APK workflow validates Android compilation. iOS requires a separate Xcode build and runtime test before that platform can be marked supported for this engine.
