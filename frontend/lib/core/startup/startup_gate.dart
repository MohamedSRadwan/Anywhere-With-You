import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/services/onboarding_storage.dart';
import 'package:anywhere_with_you/core/splash-screen/on_boarding_screen.dart';
import 'package:anywhere_with_you/features/login/view/login_page.dart';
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
  if (await ref.read(authStorageProvider).hasAuthData()) {
    return StartupDestination.home;
  }
  return StartupDestination.login;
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
    return const Scaffold(body: Center(child: CircularProgressIndicator()));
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
        child: FilledButton(onPressed: onRetry, child: Text(retryLabel)),
      ),
    );
  }
}
