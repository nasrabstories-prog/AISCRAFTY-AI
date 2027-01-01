import 'package:material_ui/material_ui.dart';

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
            child: const Padding(
              padding: EdgeInsets.all(24),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(Icons.visibility_outlined, size: 64),
                  SizedBox(height: 20),
                  Text('Visual Intelligence',
                      style: TextStyle(fontSize: 24, fontWeight: FontWeight.w600)),
                  SizedBox(height: 12),
                  Text(
                    'The cross-platform foundation is ready for camera, scene understanding, and visual engine integrations.',
                    textAlign: TextAlign.center,
                  ),
                  SizedBox(height: 20),
                  Chip(label: Text('Foundation scaffold · 0.1.0')),
                ],
              ),
            ),
          ),
        ),
      );
}
