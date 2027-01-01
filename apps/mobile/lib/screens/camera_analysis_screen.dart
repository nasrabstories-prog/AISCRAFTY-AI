import 'package:camera/camera.dart';
import 'package:material_ui/material_ui.dart';

import '../engines/local_image_analyzer.dart';

class CameraAnalysisScreen extends StatefulWidget {
  const CameraAnalysisScreen({super.key});

  @override
  State<CameraAnalysisScreen> createState() => _CameraAnalysisScreenState();
}

class _CameraAnalysisScreenState extends State<CameraAnalysisScreen> {
  final _analyzer = const LocalImageAnalyzer();
  late final Future<void> _cameraReady;
  CameraController? _controller;
  ImageAnalysis? _analysis;
  String? _error;
  bool _capturing = false;

  @override
  void initState() {
    super.initState();
    _cameraReady = _initializeCamera();
  }

  Future<void> _initializeCamera() async {
    final cameras = await availableCameras();
    if (cameras.isEmpty) {
      throw CameraException('NoCamera', 'No camera is available on this device.');
    }
    final controller = CameraController(
      cameras.first,
      ResolutionPreset.medium,
      enableAudio: false,
    );
    _controller = controller;
    await controller.initialize();
  }

  Future<void> _captureAndAnalyze() async {
    final controller = _controller;
    if (controller == null || !controller.value.isInitialized || _capturing) {
      return;
    }
    setState(() {
      _capturing = true;
      _error = null;
    });
    try {
      final picture = await controller.takePicture();
      final bytes = await picture.readAsBytes();
      final result = _analyzer.analyze(bytes);
      if (!mounted) return;
      setState(() => _analysis = result);
    } catch (error) {
      if (!mounted) return;
      setState(() => _error = 'Unable to analyze image: $error');
    } finally {
      if (mounted) setState(() => _capturing = false);
    }
  }

  @override
  void dispose() {
    _controller?.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('Local camera analysis')),
        body: FutureBuilder<void>(
          future: _cameraReady,
          builder: (context, snapshot) {
            if (snapshot.connectionState != ConnectionState.done) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError || _controller == null) {
              return Center(
                child: Padding(
                  padding: const EdgeInsets.all(24),
                  child: Text(
                    'Camera unavailable. Check camera permission and device support. '
                    '${snapshot.error ?? ''}',
                    textAlign: TextAlign.center,
                  ),
                ),
              );
            }
            return ListView(
              padding: const EdgeInsets.all(16),
              children: [
                AspectRatio(
                  aspectRatio: _controller!.value.aspectRatio,
                  child: ClipRRect(
                    borderRadius: BorderRadius.circular(16),
                    child: CameraPreview(_controller!),
                  ),
                ),
                const SizedBox(height: 16),
                FilledButton.icon(
                  onPressed: _capturing ? null : _captureAndAnalyze,
                  icon: const Icon(Icons.document_scanner_outlined),
                  label: Text(_capturing ? 'Analyzing…' : 'Capture and analyze locally'),
                ),
                if (_analysis case final analysis?) ...[
                  const SizedBox(height: 16),
                  Card(
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          const Text('On-device image analysis',
                              style: TextStyle(fontWeight: FontWeight.bold)),
                          const SizedBox(height: 8),
                          Text('Scene brightness: ${analysis.brightnessLabel}'),
                          Text('Average luminance: ${analysis.averageBrightness.toStringAsFixed(1)} / 255'),
                          Text('Image size: ${analysis.width} × ${analysis.height}'),
                          Text('Pixels sampled: ${analysis.sampledPixels}'),
                        ],
                      ),
                    ),
                  ),
                ],
                if (_error != null) ...[
                  const SizedBox(height: 12),
                  Text(_error!, style: TextStyle(color: Theme.of(context).colorScheme.error)),
                ],
                const SizedBox(height: 8),
                const Text(
                  'The captured image is analyzed on this device. It is not uploaded or saved by this feature.',
                  textAlign: TextAlign.center,
                ),
              ],
            );
          },
        ),
      );
}
