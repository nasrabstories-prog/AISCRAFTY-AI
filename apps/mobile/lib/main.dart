import 'package:material_ui/material_ui.dart';

import 'screens/camera_analysis_screen.dart';

void main() => runApp(const AiscraftyApp());

class AiscraftyApp extends StatelessWidget {
  const AiscraftyApp({super.key});

  @override
  Widget build(BuildContext context) => MaterialApp(
        title: 'AISCRAFTY AI',
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
          colorScheme: ColorScheme.fromSeed(
            seedColor: const Color(0xFF63B8FF),
            brightness: Brightness.dark,
          ),
          useMaterial3: true,
        ),
        home: const VisualHomePage(),
      );
}

class VisualHomePage extends StatelessWidget {
  const VisualHomePage({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('AISCRAFTY AI')),
        body: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 560),
            child: Padding(
              padding: const EdgeInsets.all(24),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  const Icon(Icons.visibility_outlined, size: 64),
                  const SizedBox(height: 20),
                  const Text('Visual Intelligence',
                      style: TextStyle(fontSize: 24, fontWeight: FontWeight.w600)),
                  const SizedBox(height: 12),
                  const Text(
                    'Explore the camera and on-device visual analysis foundation.',
                    textAlign: TextAlign.center,
                  ),
                  const SizedBox(height: 20),
                  FilledButton.icon(
                    onPressed: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(
                        builder: (_) => const CameraAnalysisScreen(),
                      ),
                    ),
                    icon: const Icon(Icons.camera_alt_outlined),
                    label: const Text('Open camera analysis'),
                  ),
                  const SizedBox(height: 16),
                  const Chip(label: Text('Camera foundation · 0.1.1')),
                ],
              ),
            ),
          ),
        ),
      );
}
