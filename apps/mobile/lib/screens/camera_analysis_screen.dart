import 'package:camera/camera.dart';
import 'package:material_ui/material_ui.dart';

import '../engines/local_image_analyzer.dart';
import '../engines/local_object_detection_engine.dart';

class CameraAnalysisScreen extends StatefulWidget {
  const CameraAnalysisScreen({super.key});

  @override
  State<CameraAnalysisScreen> createState() => _CameraAnalysisScreenState();
}

class _CameraAnalysisScreenState extends State<CameraAnalysisScreen> {
  final _analyzer = const LocalImageAnalyzer();
  late final Future<void> _cameraReady;
  CameraController? _controller;
  LocalObjectDetectionEngine? _objectEngine;
  ImageAnalysis? _analysis;
  List<DetectedObjectSummary> _objects = const [];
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
      _objectEngine ??= LocalObjectDetectionEngine();
      final objects = await _objectEngine!.analyzeFile(picture.path);
      if (!mounted) return;
      setState(() {
        _analysis = result;
        _objects = objects;
      });
    } catch (error) {
      if (!mounted) return;
      setState(() => _error = 'Unable to complete local visual analysis: $error');
    } finally {
      if (mounted) setState(() => _capturing = false);
    }
  }

  @override
  void dispose() {
    _controller?.dispose();
    _objectEngine?.close();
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
                  const SizedBox(height: 12),
                  Card(
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          const Text('Detected objects (on device)',
                              style: TextStyle(fontWeight: FontWeight.bold)),
                          const SizedBox(height: 8),
                          Text('Objects found: ${_objects.length}'),
                          if (_objects.isEmpty)
                            const Text('No objects were confidently detected in this image.')
                          else
                            ..._objects.asMap().entries.map((entry) {
                              final object = entry.value;
                              final confidence = object.labels.isEmpty
                                  ? null
                                  : object.labels.first.confidence;
                              return Padding(
                                padding: const EdgeInsets.only(top: 8),
                                child: Text(
                                  '${entry.key + 1}. ${object.displayName}'
                                  '${confidence == null ? '' : ' — ${(confidence * 100).toStringAsFixed(0)}% confidence'}'
                                  '\nRegion: ${object.width.toStringAsFixed(0)} × ${object.height.toStringAsFixed(0)} px',
                                ),
                              );
                            }),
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
