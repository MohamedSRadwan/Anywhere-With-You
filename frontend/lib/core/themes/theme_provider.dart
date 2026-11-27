import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'theme_provider.g.dart';

@riverpod
class ThemeModeNotifier extends _$ThemeModeNotifier {
  @override
  ThemeMode build() => ThemeMode.system;

  void setThemeMode(ThemeMode mode) {
    state = mode;
  }
}

@riverpod
class LocaleNotifier extends _$LocaleNotifier {
  LocaleNotifier([this._initialLocale]);

  final Locale? _initialLocale;

  @override
  Locale? build() => _initialLocale;

  void setLocale(Locale? locale) {
    state = locale;
  }
}
