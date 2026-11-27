import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/app_preferences.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  test('defaults to Arabic when no language is stored', () async {
    SharedPreferences.setMockInitialValues({});

    expect(await AppPreferences().getLocale(), const Locale('ar'));
  });

  test('persists the selected language', () async {
    SharedPreferences.setMockInitialValues({});
    final preferences = AppPreferences();

    await preferences.setLocale(const Locale('en'));

    expect(await preferences.getLocale(), const Locale('en'));
  });
}
