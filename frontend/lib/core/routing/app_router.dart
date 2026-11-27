import 'package:anywhere_with_you/features/home/presentation/screens/home_screen.dart';
import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:anywhere_with_you/core/routing/app_shell.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/features/profilepage/profile_page.dart';
import 'package:anywhere_with_you/features/login/view/login_page.dart';
import 'package:anywhere_with_you/features/login/view/signup_page.dart';
import 'package:anywhere_with_you/features/settingspage/settings_page.dart';

final GoRouter appRouter = GoRouter(
  initialLocation: '/startup',
  routes: [
    GoRoute(path: '/startup', builder: (context, state) => const StartupGate()),
    GoRoute(path: '/login', builder: (context, state) => const LoginPage()),
    GoRoute(path: '/signup', builder: (context, state) => const SignupPage()),
    GoRoute(
      path: '/settings',
      builder: (context, state) => const SettingsPage(),
    ),
    StatefulShellRoute.indexedStack(
      builder: (context, state, navigationShell) {
        return AppShell(navigationShell: navigationShell);
      },

      branches: [
        // Home branch
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/home',
              builder: (context, state) => const HomeScreen(),
            ),
          ],
        ),

        // Contribute branch
        // I feel that we don't need a contribute page, and it can be moved to profile
        // Maybe a better page would be favourite locations
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/contribute',
              builder: (context, state) =>
                  const _PlaceholderPage(title: 'Contribute'),
            ),
          ],
        ),

        // Profile branch
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/profile',
              builder: (context, state) => const ProfilePage(),
            ),
          ],
        ),
      ],
    ),
  ],
);

// Temporary pages until the actual screens are ready.
class _PlaceholderPage extends StatelessWidget {
  const _PlaceholderPage({required this.title});

  final String title;

  @override
  Widget build(BuildContext context) {
    return Scaffold(body: Center(child: Text(title)));
  }
}

class AppRouterHost extends StatelessWidget {
  const AppRouterHost({super.key});

  @override
  Widget build(BuildContext context) {
    return Router(
      routerDelegate: appRouter.routerDelegate,
      routeInformationParser: appRouter.routeInformationParser,
      routeInformationProvider: appRouter.routeInformationProvider,
      backButtonDispatcher: appRouter.backButtonDispatcher,
    );
  }
}
