// import 'package:anywhere_with_you/features/contribute/presentation/screens/contribute_map_form_screen.dart';
// import 'package:anywhere_with_you/features/contribute/presentation/screens/contribute_screen.dart';
// import 'package:anywhere_with_you/features/contribute/presentation/screens/contribution_success_screen.dart';
// import 'package:anywhere_with_you/features/contribute/presentation/widgets/mode_segmented_switcher.dart';
import 'package:anywhere_with_you/features/home/presentation/screens/home_screen.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:go_router/go_router.dart';
import 'package:anywhere_with_you/core/routing/app_shell.dart';
import 'package:anywhere_with_you/core/startup/startup_gate.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/admin_dashboard_screen.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/manage_users_screen.dart';
import 'package:anywhere_with_you/features/suggestion/suggestion_page.dart';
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
      path: '/admin/suggestions',
      redirect: (context, state) {
        final isStaff = ProviderScope.containerOf(context)
            .read(isStaffProvider);
        return isStaff ? null : '/home';
      },
      builder: (context, state) => const SuggestionPage(),
    ),
    // GoRoute(
    //   path: '/contribute/map-form',
    //   builder: (context, state) {
    //     final mode = state.extra is ContributeMapMode
    //         ? state.extra! as ContributeMapMode
    //         : ContributeMapMode.route;
    //     return ContributeMapFormScreen(initialMode: mode);
    //   },
    // ),
    // GoRoute(
    //   path: '/contribute/success',
    //   builder: (context, state) => const ContributionSuccessScreen(),
    // ),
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
        // StatefulShellBranch(
        //   routes: [
        //     GoRoute(
        //       path: '/contribute',
        //       builder: (context, state) => const ContributeScreen(),
        //     ),
        //   ],
        // ),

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
