import 'package:material_ui/material_ui.dart';
import 'widgets/language_card.dart';
import 'widgets/logout_button.dart';
import 'widgets/made_in_card.dart';
import 'widgets/settings_header.dart';
import 'package:go_router/go_router.dart';
import 'widgets/settings_options_card.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/core/themes/theme_provider.dart';

class SettingsPage extends ConsumerStatefulWidget {
  const SettingsPage({super.key});

  @override
  ConsumerState<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends ConsumerState<SettingsPage> {
  // TODO: load/save these from your settings storage or state management.
  bool _notificationsEnabled = true;

  void _onLanguageChanged(AppLanguage language) {
    final locale = switch (language) {
      AppLanguage.arabic => const Locale('ar'),
      AppLanguage.english => const Locale('en'),
    };

    ref.read(localeProvider.notifier).state = locale;
  }

  void _onDarkModeChanged(bool value) {
    ref.read(themeModeProvider.notifier).state = value
        ? ThemeMode.dark
        : ThemeMode.light;
  }

  void _onNotificationsChanged(bool value) {
    setState(() => _notificationsEnabled = value);
    // TODO: update notification preference
  }

  void _onLogout() {
    // TODO: sign out
  }

  @override
  Widget build(BuildContext context) {
    final themeMode = ref.watch(themeModeProvider);
    final locale = ref.watch(localeProvider);

    return Directionality(
      textDirection: TextDirection.rtl,
      child: Scaffold(
        body: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                SettingsHeader(
                  title: 'الإعدادات',
                  onBack: () => context.go('/profile'),
                ),
                const SizedBox(height: 16),
                LanguageCard(
                  selected: locale.languageCode == 'ar'
                      ? AppLanguage.arabic
                      : AppLanguage.english,
                  onChanged: _onLanguageChanged,
                ),
                const SizedBox(height: 16),
                SettingsOptionsCard(
                  isDarkMode: themeMode == ThemeMode.dark,
                  notificationsEnabled: _notificationsEnabled,
                  version: 'v1.0',
                  onDarkModeChanged: _onDarkModeChanged,
                  onNotificationsChanged: _onNotificationsChanged,
                ),
                const SizedBox(height: 16),
                const MadeInCard(
                  caption: 'صُنع في الإسكندرية بواسطة',
                  credit: 'فريق من CSED 28 · كلية الهندسة',
                ),
                const SizedBox(height: 16),
                LogoutButton(onPressed: _onLogout),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
