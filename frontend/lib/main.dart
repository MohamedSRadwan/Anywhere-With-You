import 'package:material_ui/material_ui.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:anywhere_with_you/app.dart';
import 'package:anywhere_with_you/core/services/app_preferences.dart';
import 'package:anywhere_with_you/core/themes/theme_provider.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:flutter_web_plugins/url_strategy.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  usePathUrlStrategy();
  // Do not swallow failures here: if the env file is missing from the bundle,
  // later reads of dotenv.env would crash with a confusing
  // "DotEnv has not been initialized" error.
  await dotenv.load(fileName: 'env.dev');

  final webClientId = _requireEnv('GOOGLE_CLIENT_ID_WEB');
  final androidClientId = _requireEnv('GOOGLE_CLIENT_ID_ANDROID');

  await GoogleSignIn.instance.initialize(
    clientId: kIsWeb ? webClientId : androidClientId,
    // On Android the ID token is issued for the web client, so it can be
    // verified by the backend.
    serverClientId: kIsWeb ? null : webClientId,
  );
  final locale = await AppPreferences().getLocale();
  runApp(
    ProviderScope(
      overrides: [localeProvider.overrideWith(() => LocaleNotifier(locale))],
      child: const MyApp(),
    ),
  );
}

String _requireEnv(String key) {
  final value = dotenv.env[key]?.trim();
  if (value == null || value.isEmpty) {
    throw StateError('$key is missing from env.dev');
  }
  return value;
}
