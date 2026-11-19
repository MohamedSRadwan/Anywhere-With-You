import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'widgets/favorite_places_section.dart';
import 'widgets/profile_header.dart';
import 'widgets/profile_menu_card.dart';
import 'widgets/user_info_card.dart';
import 'package:go_router/go_router.dart';
import 'package:frontend/localization/app_localizations.dart';

class ProfilePage extends ConsumerWidget {
  const ProfilePage({super.key});

  void _onSettingsTap(BuildContext context) {
    context.go('/settings');
  }

  void _onContributionsTap() {
    // TODO: navigate to contributions
  }

  void _onLogoutTap() {
    // TODO: sign out
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    const name = 'محمد أحمد';
    const email = 'mohamed@email.com';
    final l10n = AppLocalizations.of(context)!;
    final textDirection = Localizations.localeOf(context).languageCode == 'ar'
        ? TextDirection.rtl
        : TextDirection.ltr;

    return Directionality(
      textDirection: textDirection,
      child: Scaffold(
        body: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 24),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                ProfileHeader(
                  title: l10n.profileTitle,
                  onSettingsTap: () => _onSettingsTap(context),
                ),
                const SizedBox(height: 16),
                const UserInfoCard(name: name, email: email),
                const SizedBox(height: 24),
                const FavoritePlacesSection(),
                const SizedBox(height: 16),
                ProfileMenuCard(
                  onContributionsTap: _onContributionsTap,
                  onSettingsTap: () => _onSettingsTap(context),
                  onLogoutTap: _onLogoutTap,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
