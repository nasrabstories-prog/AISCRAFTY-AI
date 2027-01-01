/// Shared capability and lifecycle contracts for visual engines.
enum VisionCapability {
  liveCamera,
  sceneUnderstanding,
  objectRecognition,
  motionAnalysis,
  spatialUnderstanding,
  visualMemory,
  creativeGeneration,
  geospatialAnalysis,
}

enum VisionEngineState { unavailable, idle, initializing, ready, processing, failed }

class VisionEngineDescriptor {
  const VisionEngineDescriptor({
    required this.id,
    required this.name,
    required this.capabilities,
  });

  final String id;
  final String name;
  final Set<VisionCapability> capabilities;
}

class VisionFrame {
  const VisionFrame({
    required this.bytes,
    required this.width,
    required this.height,
    required this.timestamp,
    this.mimeType = 'image/jpeg',
  });

  /// Encoded frame bytes. Callers own the bytes and their disposal.
  final List<int> bytes;
  final int width;
  final int height;
  final DateTime timestamp;
  final String mimeType;
}

class VisionResult {
  const VisionResult({
    required this.engineId,
    required this.completedAt,
    this.labels = const <String>[],
    this.metadata = const <String, Object?>{},
  });

  final String engineId;
  final DateTime completedAt;
  final List<String> labels;
  final Map<String, Object?> metadata;
}

/// Platform implementations must not persist or upload frames implicitly.
abstract interface class VisionEngine {
  VisionEngineDescriptor get descriptor;
  VisionEngineState get state;

  Future<void> initialize();
  Future<VisionResult> analyze(VisionFrame frame);
  Future<void> dispose();
}
