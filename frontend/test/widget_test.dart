import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:anywhere_with_you/app.dart';
import 'package:anywhere_with_you/core/routing/app_router.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  setUpAll(() {
    // main() is not executed in widget tests, so initialize the environment
    // before any widget reads dotenv.env (e.g. GoogleAuthService).
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  setUp(() {
    SharedPreferences.setMockInitialValues({'onboarding_completed': true});
    FlutterSecureStorage.setMockInitialValues({});
    appRouter.go('/startup');
  });

  testWidgets('shows sign in form and opens sign up page', (tester) async {
    await tester.pumpWidget(
      const ProviderScope(child: MyApp(locale: Locale('en'))),
    );
    await tester.pumpAndSettle();

    expect(find.text('Welcome back'), findsOneWidget);
    expect(find.text('Sign In'), findsOneWidget);
    expect(find.text('Email'), findsOneWidget);

    final createAccount = find.text('Sign Up');
    await tester.ensureVisible(createAccount);
    await tester.tap(createAccount);
    await tester.pumpAndSettle();

    expect(find.text('Create an account'), findsOneWidget);
    expect(find.text('Username'), findsOneWidget);
    expect(find.text('Email'), findsOneWidget);
    expect(find.text('Sign Up'), findsOneWidget);
  });

  testWidgets('validates required credentials', (tester) async {
    await tester.pumpWidget(
      const ProviderScope(child: MyApp(locale: Locale('en'))),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.text('Sign In'));
    await tester.pumpAndSettle();

    expect(find.text('Enter your email.'), findsOneWidget);
    expect(
      find.text('Password must be at least 6 characters.'),
      findsOneWidget,
    );
  });

  testWidgets('contribute route opens the placeholder page', (tester) async {
    appRouter.go('/contribute');
    await tester.pumpWidget(
      const ProviderScope(child: MyApp(locale: Locale('en'))),
    );
    await tester.pumpAndSettle();

    expect(find.text('Contribute to the map'), findsOneWidget);
    expect(
      find.text(
        'Every detail you add helps people reach their destination faster.',
      ),
      findsOneWidget,
    );
  });
}
