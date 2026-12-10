import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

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
    this.showAdminPanel = false,
    this.onAdminPanelTap,
  });

  final bool isDarkMode;
  final bool notificationsEnabled;
  final String version;
  final ValueChanged<bool> onDarkModeChanged;
  final ValueChanged<bool> onNotificationsChanged;
  final VoidCallback? onAboutTap;
  final bool showAdminPanel;
  final VoidCallback? onAdminPanelTap;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final divider = Divider(height: 1, color: colors.inputBorder);

    return ClipRRect(
      borderRadius: BorderRadius.circular(16),
      child: ProfileCard(
        padding: EdgeInsets.zero,
        child: Column(
          children: [
            if (showAdminPanel) ...[
              SettingsTile(
                icon: Icons.verified_user_outlined,
                label: l10n.adminPanelTitle,
                onTap: onAdminPanelTap,
                trailing: Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    color: colors.warningContainer,
                    borderRadius: BorderRadius.circular(999),
                  ),
                  child: Text(
                    l10n.staffBadge,
                    style: TextStyle(
                      fontSize: 12,
                      fontWeight: FontWeight.w600,
                      color: colors.accent,
                    ),
                  ),
                ),
              ),
              divider,
            ],
            SettingsTile(
              icon: Icons.dark_mode_outlined,
              label: l10n.darkMode,
              trailing: Switch(value: isDarkMode, onChanged: onDarkModeChanged),
            ),
            divider,
            SettingsTile(
              icon: Icons.notifications_none,
              label: l10n.notifications,
              trailing: Switch(
                value: notificationsEnabled,
                onChanged: onNotificationsChanged,
              ),
            ),
            divider,
            SettingsTile(
              icon: Icons.info_outline,
              label: l10n.aboutApp,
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
