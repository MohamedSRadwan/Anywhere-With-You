import 'package:anywhere_with_you/features/contribute/presentation/contribute_screen.dart';
import 'package:anywhere_with_you/features/contribute/presentation/route_contribution_editor_screen.dart';
import 'package:anywhere_with_you/features/home/presentation/screens/home_screen.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:anywhere_with_you/core/routing/app_shell.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/services/session_events.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/admin_dashboard_screen.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/manage_users_screen.dart';
import 'package:anywhere_with_you/features/suggestion/suggestion_page.dart';
import 'package:anywhere_with_you/features/profilepage/profile_page.dart';
import 'package:anywhere_with_you/features/login/view/login_page.dart';
import 'package:anywhere_with_you/features/login/view/signup_page.dart';
import 'package:anywhere_with_you/features/settingspage/settings_page.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_route.dart';

final GoRouter appRouter = GoRouter(
  initialLocation: '/startup',
  refreshListenable: sessionExpiredNotifier,
  redirect: _authRedirect,
  routes: [
    GoRoute(path: '/startup', builder: (context, state) => const StartupGate()),
    GoRoute(path: '/login', builder: (context, state) => const LoginPage()),
    GoRoute(path: '/signup', builder: (context, state) => const SignupPage()),
    GoRoute(
      path: '/settings',
      builder: (context, state) => const SettingsPage(),
    ),
    GoRoute(
      path: '/admin',
      redirect: (context, state) {
        final isStaff = ProviderScope.containerOf(context)
            .read(isStaffProvider);
        return isStaff ? null : '/home';
      },
      builder: (context, state) => const AdminDashboardScreen(),
    ),
    GoRoute(
      path: '/admin/users',
      redirect: (context, state) {
        final isStaff = ProviderScope.containerOf(context)
            .read(isStaffProvider);
        return isStaff ? null : '/home';
      },
      builder: (context, state) => const ManageUsersScreen(),
    ),
    GoRoute(
      path: '/contribute/route',
      builder: (context, state) => const RouteContributionEditorScreen(),
    ),
    GoRoute(
          path: journeyRoutePath, // '/journeys'
          builder: journeyRouteBuilder,
        ),
    GoRoute(
          path: '/admin/suggestions',
          redirect: (context, state) {
            final isStaff = ProviderScope.containerOf(context)
                .read(isStaffProvider);
            return isStaff ? null : '/home';
          },
          builder: (context, state) => const SuggestionPage(),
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
        StatefulShellBranch(
          routes: [
            GoRoute(
              path: '/contribute',
              builder: (context, state) => const ContributeScreen(),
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

Future<String?> _authRedirect(BuildContext context, GoRouterState state) async {
  final location = state.matchedLocation;
  final isPublicRoute =
      location == '/startup' ||
      location == '/login' ||
      location == '/signup';
  final storage = ProviderScope.containerOf(
    context,
    listen: false,
  ).read(authStorageProvider);
  final hasSession = await storage.hasAuthData();

  if (!hasSession && !isPublicRoute) return '/login';
  if (hasSession && (location == '/login' || location == '/signup')) {
    return '/home';
  }
  return null;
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
