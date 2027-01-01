import 'dart:typed_data';

import 'package:image/image.dart' as img;

/// Lightweight, on-device pixel analysis. This is not object recognition.
class LocalImageAnalyzer {
  const LocalImageAnalyzer();

  ImageAnalysis analyze(Uint8List encodedImage) {
    final decoded = img.decodeImage(encodedImage);
    if (decoded == null) {
      throw const FormatException('Unsupported or invalid image data.');
    }

    var totalLuminance = 0.0;
    var sampledPixels = 0;
    final step = (decoded.width * decoded.height ~/ 10000).clamp(1, 1000000);

    var index = 0;
    for (var y = 0; y < decoded.height; y++) {
      for (var x = 0; x < decoded.width; x++) {
        if (index++ % step != 0) continue;
        final pixel = decoded.getPixel(x, y);
        totalLuminance +=
            0.2126 * pixel.r + 0.7152 * pixel.g + 0.0722 * pixel.b;
        sampledPixels++;
      }
    }

    final brightness = totalLuminance / sampledPixels;
    return ImageAnalysis(
      width: decoded.width,
      height: decoded.height,
      averageBrightness: brightness,
      brightnessLabel: brightness < 85
          ? 'Dark scene'
          : brightness < 170
              ? 'Moderately lit scene'
              : 'Bright scene',
      sampledPixels: sampledPixels,
    );
  }
}

class ImageAnalysis {
  const ImageAnalysis({
    required this.width,
    required this.height,
    required this.averageBrightness,
    required this.brightnessLabel,
    required this.sampledPixels,
  });

  final int width;
  final int height;
  final double averageBrightness;
  final String brightnessLabel;
  final int sampledPixels;
}
