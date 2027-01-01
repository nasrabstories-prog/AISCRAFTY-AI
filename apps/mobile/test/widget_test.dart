import 'package:flutter_test/flutter_test.dart';
import 'package:aiscrafty_visual/main.dart';

void main() {
  testWidgets('shows the AISCRAFTY visual foundation', (tester) async {
    await tester.pumpWidget(const AiscraftyApp());
    expect(find.text('AISCRAFTY AI'), findsOneWidget);
    expect(find.text('Visual Intelligence'), findsOneWidget);
    expect(find.text('Foundation scaffold · 0.1.0'), findsOneWidget);
  });
}
