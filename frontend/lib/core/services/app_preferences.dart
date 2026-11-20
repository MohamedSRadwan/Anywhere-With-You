import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:shared_preferences/shared_preferences.dart';

final appPreferencesProvider = Provider<AppPreferences>(
  (ref) => AppPreferences(),
);

class AppPreferences {
  static const _languageKey = 'language';
  static const _defaultLocale = Locale('ar');

  Future<Locale> getLocale() async {
    final preferences = await SharedPreferences.getInstance();
    final languageCode = preferences.getString(_languageKey);
    return switch (languageCode) {
      'ar' => const Locale('ar'),
      'en' => const Locale('en'),
      _ => _defaultLocale,
    };
  }

  Future<void> setLocale(Locale locale) async {
    final preferences = await SharedPreferences.getInstance();
    await preferences.setString(_languageKey, locale.languageCode);
  }
}
