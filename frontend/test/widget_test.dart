import 'dart:async';

import 'package:material_ui/material_ui.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:anywhere_with_you/app.dart';
import 'package:anywhere_with_you/core/routing/app_router.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/core/themes/dark_theme.dart';
import 'package:anywhere_with_you/core/widgets/app_logo.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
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
    expect(find.text('Enter your password.'), findsOneWidget);
  });

  testWidgets('StartupGate displays only circular logo and app tagline while loading', (
    tester,
  ) async {
    final completer = Completer<StartupDestination>();

    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          startupDestinationProvider.overrideWith((ref) => completer.future),
        ],
        child: MaterialApp(
          theme: DarkTheme.theme,
          localizationsDelegates: AppLocalizations.localizationsDelegates,
          supportedLocales: AppLocalizations.supportedLocales,
          home: const StartupGate(),
        ),
      ),
    );
    await tester.pump();

    final logo = tester.widget<AppLogo>(find.byType(AppLogo));
    expect(logo.variant, AppLogoVariant.circular);
    expect(
      find.text('Find microbus, minivan, and bus routes across your city.'),
      findsOneWidget,
    );
    expect(find.byType(LinearProgressIndicator), findsNothing);
    expect(find.text('Anywhere With You'), findsNothing);
    expect(find.text('Made in Alexandria'), findsNothing);
  });
}
