import 'package:material_ui/material_ui.dart';
import 'package:frontend/core/themes/app_theme_colors.dart';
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
              label: 'مساهماتي',
              onTap: onContributionsTap,
            ),
            divider,
            ProfileMenuTile(
              icon: Icons.settings_outlined,
              label: 'الإعدادات',
              onTap: onSettingsTap,
            ),
            divider,
            ProfileMenuTile(
              icon: Icons.logout,
              label: 'تسجيل الخروج',
              onTap: onLogoutTap,
              isDestructive: true,
            ),
          ],
        ),
      ),
    );
  }
}
