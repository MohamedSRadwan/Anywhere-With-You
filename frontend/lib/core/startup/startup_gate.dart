import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/services/onboarding_storage.dart';
import 'package:anywhere_with_you/core/splash-screen/on_boarding_screen.dart';
import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_logo.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:go_router/go_router.dart';

enum StartupDestination { onboarding, login, home }

final startupDestinationProvider = FutureProvider<StartupDestination>((
  ref,
) async {
  final onboardingStorage = ref.read(onboardingStorageProvider);
  if (!await onboardingStorage.hasCompletedOnboarding()) {
    return StartupDestination.onboarding;
  }
  final authStorage = ref.read(authStorageProvider);
  if (!await authStorage.hasAuthData()) {
    return StartupDestination.login;
  }
  if (!await authStorage.isAccessTokenExpired()) {
    return StartupDestination.home;
  }
  final refreshed = await ref.read(apiClientProvider).refreshAccessToken();
  return refreshed ? StartupDestination.home : StartupDestination.login;
});

class StartupGate extends ConsumerWidget {
  const StartupGate({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final destination = ref.watch(startupDestinationProvider);
    return destination.when(
      loading: () => const _StartupLoading(),
      error: (error, stackTrace) => _StartupError(
        onRetry: () => ref.invalidate(startupDestinationProvider),
        retryLabel: AppLocalizations.of(context)!.retry,
      ),
      data: (destination) {
        switch (destination) {
          case StartupDestination.onboarding:
            return OnBoardingScreen(onCompleted: () => context.go('/login'));
          case StartupDestination.login:
            WidgetsBinding.instance.addPostFrameCallback(
              (_) => context.go('/login'),
            );
            return const _StartupLoading();
          case StartupDestination.home:
            WidgetsBinding.instance.addPostFrameCallback(
              (_) => context.go('/home'),
            );
            return const _StartupLoading();
        }
      },
    );
  }
}

class _StartupLoading extends StatelessWidget {
  const _StartupLoading();

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colors = theme.extension<AppThemeColors>()!;
    final l10n = AppLocalizations.of(context)!;
    final backgroundColor = theme.brightness == Brightness.dark
        ? theme.scaffoldBackgroundColor
        : Colors.white;

    return Scaffold(
      backgroundColor: backgroundColor,
      body: SafeArea(
        child: Column(
          children: [
            const Spacer(),
            Center(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  const AppLogo(
                    variant: AppLogoVariant.horizontal,
                    width: 220,
                  ),
                  const SizedBox(height: 28),
                  ClipRRect(
                    borderRadius: BorderRadius.circular(999),
                    child: SizedBox(
                      width: 110,
                      height: 4,
                      child: LinearProgressIndicator(
                        backgroundColor: colors.surfaceVariant,
                        valueColor: AlwaysStoppedAnimation<Color>(
                          colors.accent,
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ),
            const Spacer(),
            Padding(
              padding: const EdgeInsets.only(bottom: 24, left: 24, right: 24),
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Container(
                    width: 40,
                    height: 40,
                    decoration: BoxDecoration(
                      color: theme.colorScheme.primary,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Icon(
                      Icons.groups_outlined,
                      size: 20,
                      color: colors.primaryIcon,
                    ),
                  ),
                  const SizedBox(width: 12),
                  Flexible(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Text(
                          l10n.madeInAlexandria,
                          textAlign: TextAlign.start,
                          style: theme.textTheme.bodySmall?.copyWith(
                            fontSize: 12,
                            color: colors.secondaryText,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          l10n.csedCredit,
                          textAlign: TextAlign.start,
                          style: theme.textTheme.bodyMedium?.copyWith(
                            fontSize: 14,
                            fontWeight: FontWeight.w700,
                            color: colors.primaryText,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _StartupError extends StatelessWidget {
  const _StartupError({required this.onRetry, required this.retryLabel});

  final VoidCallback onRetry;
  final String retryLabel;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24),
          child: FilledButton(onPressed: onRetry, child: Text(retryLabel)),
        ),
      ),
    );
  }
}
