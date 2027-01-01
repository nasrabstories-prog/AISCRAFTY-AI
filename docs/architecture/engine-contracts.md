# Visual engine contracts

Stage 2 defines stable contracts only; it does not claim that inference models or camera capture are implemented.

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

No model weights, paid API, or cloud account is required by this stage.
