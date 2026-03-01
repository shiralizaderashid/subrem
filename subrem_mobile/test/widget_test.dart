import 'package:flutter_test/flutter_test.dart';
import 'package:subrem_mobile/main.dart';

void main() {
  testWidgets('App starts and shows SubRem title on splash', (WidgetTester tester) async {
    await tester.pumpWidget(const SubremApp());
    await tester.pumpAndSettle(const Duration(seconds: 3));
    expect(find.text('SubRem'), findsOneWidget);
  });
}
