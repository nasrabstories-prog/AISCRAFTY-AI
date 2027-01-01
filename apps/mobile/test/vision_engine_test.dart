import 'package:flutter_test/flutter_test.dart';
import 'package:aiscrafty_visual/engines/vision_engine.dart';

void main() {
  test('engine descriptor exposes stable capability metadata', () {
    const descriptor = VisionEngineDescriptor(
      id: 'object-intelligence',
      name: 'Object Intelligence',
      capabilities: {VisionCapability.objectRecognition},
    );

    expect(descriptor.id, 'object-intelligence');
    expect(descriptor.capabilities, contains(VisionCapability.objectRecognition));
  });

  test('vision frame records dimensions and timestamp without persistence', () {
    final timestamp = DateTime.utc(2027, 1, 1);
    final frame = VisionFrame(
      bytes: const [1, 2, 3],
      width: 2,
      height: 3,
      timestamp: timestamp,
    );

    expect(frame.width, 2);
    expect(frame.height, 3);
    expect(frame.timestamp, timestamp);
    expect(frame.mimeType, 'image/jpeg');
  });
}
