import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'widgets/favorite_places_section.dart';
import 'widgets/profile_header.dart';
import 'widgets/profile_menu_card.dart';
import 'widgets/user_info_card.dart';
import 'package:go_router/go_router.dart';
import 'package:frontend/localization/app_localizations.dart';
import 'package:frontend/core/services/startup_storage.dart';
import 'package:frontend/core/startup/startup_gate.dart';
import 'package:frontend/features/login/model/auth_repository.dart';
import 'package:google_sign_in/google_sign_in.dart';

class ProfilePage extends ConsumerStatefulWidget {
  const ProfilePage({super.key});

  @override
  ConsumerState<ProfilePage> createState() => _ProfilePageState();
}

class _ProfilePageState extends ConsumerState<ProfilePage> {
  bool _isLoggingOut = false;

  void _onSettingsTap(BuildContext context) {
    context.go('/settings');
  }

  void _onContributionsTap() {
    // TODO: navigate to contributions
  }

  Future<void> _onLogoutTap() async {
    if (_isLoggingOut) return;
    setState(() => _isLoggingOut = true);

    try {
      await ref.read(authRepositoryProvider).logout();
      try {
        await GoogleSignIn.instance.signOut();
        debugPrint('[Auth][Logout] Google account signed out');
      } on GoogleSignInException catch (error) {
        debugPrint('[Auth][Logout] Google sign-out failed: $error');
      }
    } finally {
      ref.invalidate(startupDestinationProvider);
      ref.invalidate(storedAuthDataProvider);
      if (mounted) {
        context.go('/login');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final storedAuthData = ref.watch(storedAuthDataProvider);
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
                storedAuthData.when(
                  loading: () =>
                      const Center(child: CircularProgressIndicator()),
                  error: (error, stackTrace) =>
                      const UserInfoCard(name: '', email: ''),
                  data: (authData) => UserInfoCard(
                    name: authData?.username ?? '',
                    email: authData?.email ?? '',
                  ),
                ),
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
