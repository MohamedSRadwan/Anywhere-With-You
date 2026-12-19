import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

import 'profile_card.dart';
import 'profile_menu_tile.dart';

class ProfileMenuCard extends StatelessWidget {
  const ProfileMenuCard({
    super.key,
    required this.onContributionsTap,
    required this.onSettingsTap,
    required this.onLogoutTap,
  });

  final VoidCallback onContributionsTap;
  final VoidCallback onSettingsTap;
  final VoidCallback onLogoutTap;

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final colors = Theme.of(context).extension<AppThemeColors>()!;
    final divider = Divider(height: 1, color: colors.inputBorder);

    return ClipRRect(
      borderRadius: BorderRadius.circular(16),
      child: ProfileCard(
        padding: EdgeInsets.zero,
        child: Column(
          children: [
            ProfileMenuTile(
              icon: Icons.checklist_rtl,
              label: l10n.contributions,
              onTap: onContributionsTap,
            ),
            divider,
            ProfileMenuTile(
              icon: Icons.settings_outlined,
              label: l10n.settings,
              onTap: onSettingsTap,
            ),
            divider,
            ProfileMenuTile(
              icon: Icons.logout,
              label: l10n.logout,
              onTap: onLogoutTap,
              isDestructive: true,
            ),
          ],
        ),
      ),
    );
  }
}
