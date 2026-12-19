import 'package:material_ui/material_ui.dart';

import 'dart:developer' as developer;

import 'widgets/language_card.dart';
import 'widgets/logout_button.dart';
import 'widgets/made_in_card.dart';
import 'widgets/settings_header.dart';

import 'package:go_router/go_router.dart';

import 'widgets/settings_options_card.dart';

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/themes/theme_provider.dart';
import 'package:anywhere_with_you/core/widgets/app_logo.dart';
import 'package:anywhere_with_you/core/services/app_preferences.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/manage_users_provider.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/profilepage/presentation/user_profile_provider.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:google_sign_in/google_sign_in.dart';

class SettingsPage extends ConsumerStatefulWidget {
  const SettingsPage({super.key});

  @override
  ConsumerState<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends ConsumerState<SettingsPage> {
  // TODO: load/save these from your settings storage or state management.
  bool _notificationsEnabled = true;
  bool _isLoggingOut = false;
  bool _isChangingLanguage = false;

  Future<void> _onLanguageChanged(AppLanguage language) async {
    if (_isChangingLanguage) return;
    final locale = switch (language) {
      AppLanguage.arabic => const Locale('ar'),
      AppLanguage.english => const Locale('en'),
    };
    final currentLocale =
        ref.read(localeProvider) ?? Localizations.localeOf(context);
    if (currentLocale.languageCode == locale.languageCode) return;

    setState(() => _isChangingLanguage = true);
    final rootNavigator = Navigator.of(context, rootNavigator: true);

    showGeneralDialog<void>(
      context: context,
      barrierDismissible: false,
      barrierLabel: '',
      transitionDuration: const Duration(milliseconds: 180),
      pageBuilder: (dialogContext, _, _) => const _LanguageLoadingScreen(),
    );

    try {
      await ref.read(appPreferencesProvider).setLocale(locale);
      if (!mounted) return;
      ref.read(localeProvider.notifier).setLocale(locale);
      await Future<void>.delayed(const Duration(seconds: 1));
    } finally {
      if (rootNavigator.canPop()) {
        rootNavigator.pop();
      }
      if (mounted) {
        setState(() => _isChangingLanguage = false);
      }
    }
  }

  void _onDarkModeChanged(bool value) {
    ref
        .read(themeModeProvider.notifier)
        .setThemeMode(value ? ThemeMode.dark : ThemeMode.light);
  }

  void _onNotificationsChanged(bool value) {
    setState(() => _notificationsEnabled = value);
    // TODO: update notification preference
  }

  Future<void> _onLogout() async {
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
      ref.invalidate(userProfileProvider);
      ref.invalidate(adminDashboardProvider);
      ref.invalidate(manageUsersProvider);
      if (mounted) {
        context.go('/login');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final themeMode = ref.watch(themeModeProvider);
    final isStaff = ref.watch(isStaffProvider);
    final locale = ref.watch(localeProvider) ?? Localizations.localeOf(context);
    final isDarkMode =
        themeMode == ThemeMode.dark ||
        (themeMode == ThemeMode.system &&
            MediaQuery.platformBrightnessOf(context) == Brightness.dark);

    return Directionality(
      textDirection: locale.languageCode == 'ar'
          ? TextDirection.rtl
          : TextDirection.ltr,
      child: Scaffold(
        body: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 32),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                SettingsHeader(
                  title: l10n.settings,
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
                  isDarkMode: isDarkMode,
                  notificationsEnabled: _notificationsEnabled,
                  version: 'v1.0',
                  onDarkModeChanged: _onDarkModeChanged,
                  onNotificationsChanged: _onNotificationsChanged,
                  showAdminPanel: isStaff,
                  onAdminPanelTap: () => context.push('/admin'),
                ),
                const SizedBox(height: 16),
                MadeInCard(
                  caption: l10n.madeInAlexandria,
                  credit: l10n.csedCredit,
                ),
                const SizedBox(height: 16),
                LogoutButton(onPressed: () => _onLogout()),
                const SizedBox(height: 28),
                Center(
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      const Opacity(
                        opacity: 0.85,
                        child: AppLogo(
                          variant: AppLogoVariant.horizontal,
                          height: 32,
                        ),
                      ),
                      const SizedBox(height: 6),
                      Text(
                        'v1.0',
                        style: Theme.of(context).textTheme.bodySmall?.copyWith(
                          color: Theme.of(context)
                              .extension<AppThemeColors>()
                              ?.secondaryText,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _LanguageLoadingScreen extends StatelessWidget {
  const _LanguageLoadingScreen();

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final backgroundColor = theme.brightness == Brightness.dark
        ? theme.scaffoldBackgroundColor
        : Colors.white;

    return PopScope(
      canPop: false,
      child: Scaffold(
        backgroundColor: backgroundColor,
        body: SafeArea(
          child: Center(
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 32),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  const AppLogo(
                    variant: AppLogoVariant.horizontal,
                    width: 220,
                  ),
                  const SizedBox(height: 28),
                  CircularProgressIndicator(
                    strokeWidth: 3,
                    color: theme.colorScheme.primary,
                  ),
                  const SizedBox(height: 20),
                  Text(
                    l10n.changingLanguage,
                    textAlign: TextAlign.center,
                    style: theme.textTheme.bodyLarge?.copyWith(
                      color: colors.primaryText,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
