import 'package:material_ui/material_ui.dart';
import 'widgets/language_card.dart';
import 'widgets/logout_button.dart';
import 'widgets/made_in_card.dart';
import 'widgets/settings_header.dart';
import 'package:go_router/go_router.dart';
import 'widgets/settings_options_card.dart';

class SettingsPage extends StatefulWidget {
  const SettingsPage({super.key});

  @override
  State<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends State<SettingsPage> {
  // TODO: load/save these from your settings storage or state management.
  AppLanguage _language = AppLanguage.arabic;
  bool _isDarkMode = false;
  bool _notificationsEnabled = true;

  void _onLanguageChanged(AppLanguage language) {
    setState(() => _language = language);
    // TODO: update app locale
  }

  void _onDarkModeChanged(bool value) {
    setState(() => _isDarkMode = value);
    // TODO: switch ThemeMode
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
                  selected: _language,
                  onChanged: _onLanguageChanged,
                ),
                const SizedBox(height: 16),
                SettingsOptionsCard(
                  isDarkMode: _isDarkMode,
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
