import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/app_preferences.dart';
import 'package:anywhere_with_you/core/themes/theme_provider.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  test('defaults to null (system) when no language is stored', () async {
    SharedPreferences.setMockInitialValues({});

    expect(await AppPreferences().getLocale(), isNull);
  });

  test('persists the selected language', () async {
    SharedPreferences.setMockInitialValues({});
    final preferences = AppPreferences();

    await preferences.setLocale(const Locale('en'));

    expect(await preferences.getLocale(), const Locale('en'));
  });

  test('themeModeProvider defaults to system mode', () {
    final container = ProviderContainer();
    addTearDown(container.dispose);

    expect(container.read(themeModeProvider), ThemeMode.system);
  });

  test('localeProvider defaults to null (system) and supports switching', () {
    final container = ProviderContainer(
      overrides: [
        localeProvider.overrideWith(() => LocaleNotifier(null)),
      ],
    );
    addTearDown(container.dispose);

    expect(container.read(localeProvider), isNull);
    container.read(localeProvider.notifier).setLocale(const Locale('ar'));
    expect(container.read(localeProvider), const Locale('ar'));
  });
}
