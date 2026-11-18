import 'package:material_ui/material_ui.dart';
import 'package:frontend/core/themes/app_theme_colors.dart';
import '../../profilepage/widgets/profile_card.dart';
import 'settings_tile.dart';

class SettingsOptionsCard extends StatelessWidget {
  const SettingsOptionsCard({
    super.key,
    required this.isDarkMode,
    required this.notificationsEnabled,
    required this.version,
    required this.onDarkModeChanged,
    required this.onNotificationsChanged,
    this.onAboutTap,
  });

  final bool isDarkMode;
  final bool notificationsEnabled;
  final String version;
  final ValueChanged<bool> onDarkModeChanged;
  final ValueChanged<bool> onNotificationsChanged;
  final VoidCallback? onAboutTap;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final divider = Divider(height: 1, color: colors.inputBorder);

    return ClipRRect(
      borderRadius: BorderRadius.circular(16),
      child: ProfileCard(
        padding: EdgeInsets.zero,
        child: Column(
          children: [
            SettingsTile(
              icon: Icons.dark_mode_outlined,
              label: 'الوضع الداكن',
              trailing: Switch(value: isDarkMode, onChanged: onDarkModeChanged),
            ),
            divider,
            SettingsTile(
              icon: Icons.notifications_none,
              label: 'الإشعارات',
              trailing: Switch(
                value: notificationsEnabled,
                onChanged: onNotificationsChanged,
              ),
            ),
            divider,
            SettingsTile(
              icon: Icons.info_outline,
              label: 'عن التطبيق',
              onTap: onAboutTap,
              trailing: Directionality(
                textDirection: TextDirection.ltr,
                child: Text(
                  version,
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: colors.secondaryText,
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
