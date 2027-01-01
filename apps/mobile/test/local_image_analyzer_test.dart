import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:aiscrafty_visual/engines/local_image_analyzer.dart';

void main() {
  const analyzer = LocalImageAnalyzer();

  test('measures a bright image locally', () {
    final image = img.Image(width: 4, height: 4);
    image.clear(img.ColorRgb8(255, 255, 255));
    final result = analyzer.analyze(img.encodePng(image));

    expect(result.width, 4);
    expect(result.height, 4);
    expect(result.averageBrightness, closeTo(255, 0.01));
    expect(result.brightnessLabel, 'Bright scene');
  });

  test('measures a dark image locally', () {
    final image = img.Image(width: 4, height: 4);
    image.clear(img.ColorRgb8(0, 0, 0));
    final result = analyzer.analyze(img.encodePng(image));

    expect(result.averageBrightness, closeTo(0, 0.01));
    expect(result.brightnessLabel, 'Dark scene');
  });

  test('rejects invalid image bytes', () {
    expect(() => analyzer.analyze(Uint8List.fromList([1, 2, 3])), throwsFormatException);
  });
}
