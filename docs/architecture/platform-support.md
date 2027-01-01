# Platform support strategy

Flutter is the shared application layer. Native adapters are isolated behind platform interfaces so camera, permissions, and inference runtimes can differ without changing engine contracts.

| Platform | Planned application target | Runtime approach |
| --- | --- | --- |
| Android | Primary mobile target | CameraX/native bridge; LiteRT or ONNX where supported |
| iOS | Mobile target | AVFoundation/native bridge; Core ML or ONNX where supported |
| Web | Browser target | Browser camera APIs; Web-compatible inference runtime |
| Windows | Desktop target | Native camera bridge; ONNX Runtime where supported |
| macOS | Desktop target | AVFoundation bridge; Core ML or ONNX where supported |
| Linux | Later compatibility target | Add after camera and inference dependency validation |

A platform is not considered supported merely because a directory exists. Support requires a successful platform build, camera permission validation, and an inference smoke test on that platform. Linux remains deferred until dependencies are verified.

## Current stage boundary

The repository currently has a Flutter application package and shared contracts. Native platform runners, camera capture, model loading, and release artifacts are not yet part of this stage.
