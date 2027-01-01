import 'package:google_mlkit_commons/google_mlkit_commons.dart';
import 'package:google_mlkit_object_detection/google_mlkit_object_detection.dart';

/// On-device object detection using the ML Kit bundled base model.
/// Frames are processed in memory; this engine does not upload or persist them.
class LocalObjectDetectionEngine {
  LocalObjectDetectionEngine()
      : _detector = ObjectDetector(
          options: ObjectDetectorOptions(
            mode: DetectionMode.single,
            classifyObjects: true,
            multipleObjects: true,
          ),
        );

  final ObjectDetector _detector;
  bool _closed = false;

  Future<List<DetectedObjectSummary>> analyzeFile(String imagePath) async {
    if (_closed) {
      throw StateError('Object detection engine is closed.');
    }
    final input = InputImage.fromFilePath(imagePath);
    final detected = await _detector.processImage(input);
    return detected.map((object) {
      final labels = object.labels
          .map((label) => DetectedLabel(
                text: label.text,
                confidence: label.confidence,
              ))
          .toList(growable: false);
      return DetectedObjectSummary(
        labels: labels,
        left: object.boundingBox.left,
        top: object.boundingBox.top,
        width: object.boundingBox.width,
        height: object.boundingBox.height,
        trackingId: object.trackingId,
      );
    }).toList(growable: false);
  }

  Future<void> close() async {
    if (_closed) return;
    _closed = true;
    await _detector.close();
  }
}

class DetectedObjectSummary {
  const DetectedObjectSummary({
    required this.labels,
    required this.left,
    required this.top,
    required this.width,
    required this.height,
    this.trackingId,
  });

  final List<DetectedLabel> labels;
  final double left;
  final double top;
  final double width;
  final double height;
  final int? trackingId;

  String get displayName =>
      labels.isEmpty ? 'Unclassified object' : labels.first.text;
}

class DetectedLabel {
  const DetectedLabel({required this.text, required this.confidence});

  final String text;
  final double confidence;
}
