import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'data/profile_repository.dart';
import 'presentation/profile_view_model.dart';
import 'presentation/profile_state.dart';
import 'presentation/user_profile_provider.dart';
import 'widgets/edit_username_dialog.dart';
import 'widgets/favorite_places_section.dart';
import 'widgets/profile_header.dart';
import 'widgets/profile_menu_card.dart';
import 'widgets/user_info_card.dart';

import 'package:go_router/go_router.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:google_sign_in/google_sign_in.dart';

import 'dart:developer' as developer;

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
    // context.go('/contribute');
  }

  Future<void> _onEditTap(UserProfile profile) async {
    final result = await EditUsernameDialog.show(context, profile.username);
    if (!mounted) return;
    if (result == EditUsernameResult.sessionExpired) {
      await _onLogoutTap();
    }
  }

  Future<void> _onLogoutTap() async {
    if (_isLoggingOut) return;
    setState(() => _isLoggingOut = true);

    try {
      await ref.read(authRepositoryProvider).logout();
      try {
        await GoogleSignIn.instance.signOut();
      } on GoogleSignInException catch (error) {
        developer.log('Google sign-out failed', name: 'auth', error: error);
      }
    } finally {
      ref.invalidate(startupDestinationProvider);
      ref.invalidate(storedAuthDataProvider);
      // Drop the cached profile so the next account never sees this one's.
      ref.invalidate(userProfileProvider);
      ref.invalidate(profileViewModelProvider);
      if (mounted) {
        context.go('/login');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final textDirection = Localizations.localeOf(context).languageCode == 'ar'
        ? TextDirection.rtl
        : TextDirection.ltr;

    // A final 401 means the session is dead (refresh already failed and
    // cleared the stored auth data) or the account was deleted.
    ref.listen<AsyncValue<UserProfile>>(userProfileProvider, (previous, next) {
      if (next.hasError && next.error is ProfileUnauthorizedException) {
        _onLogoutTap();
      }
    });
    ref.listen<AsyncValue<ProfileState>>(profileViewModelProvider, (
      previous,
      next,
    ) {
      if (next.hasError && next.error is ProfileUnauthorizedException) {
        _onLogoutTap();
      }
    });

    final profile = ref.watch(userProfileProvider);
    // Locally stored copy: shown while loading and as a fallback on error.
    final stored = ref
        .watch(storedAuthDataProvider)
        .when<StoredAuthData?>(
          data: (data) => data,
          loading: () => null,
          error: (error, stackTrace) => null,
        );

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
                profile.when(
                  loading: () => stored == null
                      ? const Center(child: CircularProgressIndicator())
                      : UserInfoCard(
                          name: stored.username,
                          email: stored.email,
                        ),
                  error: (error, stackTrace) => _ProfileLoadError(
                    stored: stored,
                    message: l10n.profileLoadFailed,
                    retryLabel: l10n.retry,
                    onRetry: () => ref.invalidate(userProfileProvider),
                  ),
                  data: (data) => UserInfoCard(
                    name: data.username,
                    email: data.email,
                    editTooltip: l10n.editProfile,
                    onEdit: () => _onEditTap(data),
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

class _ProfileLoadError extends StatelessWidget {
  const _ProfileLoadError({
    required this.stored,
    required this.message,
    required this.retryLabel,
    required this.onRetry,
  });

  final StoredAuthData? stored;
  final String message;
  final String retryLabel;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        UserInfoCard(name: stored?.username ?? '', email: stored?.email ?? ''),
        const SizedBox(height: 8),
        Row(
          children: [
            Expanded(
              child: Text(
                message,
                style: theme.textTheme.bodySmall?.copyWith(
                  color: theme.colorScheme.error,
                ),
              ),
            ),
            TextButton(onPressed: onRetry, child: Text(retryLabel)),
          ],
        ),
      ],
    );
  }
}
