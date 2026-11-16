import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:curved_navigation_bar/curved_navigation_bar.dart';
import 'package:frontend/core/themes/app_theme_colors.dart';
import 'package:frontend/localization/app_localizations.dart';

class AppShell extends StatelessWidget {
  /// A Shell is something common that is displayed across many different pages
  /// Instead of defining it once and calling it multiple times, this shell calls-
  /// it for you in the pages you want to display it in
  /// We define the navigation bar as a shell as it is used across many different pages
  const AppShell({super.key, required this.navigationShell});

  // Our current shell class handles the display of the nav bar across diff pages
  // This object manages the "state", like which page is currently selected, and how to-
  // navigate to a different page
  final StatefulNavigationShell navigationShell;

  // What happens when we select a different page: Just navigate to it
  void _onDestinationSelected(int index) {
    navigationShell.goBranch(index);
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;
    final colors = Theme.of(context).colorScheme;
    final l10n = AppLocalizations.of(context)!;

    final currentIndex = navigationShell.currentIndex;

    return Scaffold(
      extendBody: true,

      body: navigationShell,

      bottomNavigationBar: CurvedNavigationBar(
        index: currentIndex,

        height: 60,

        color: appColors.inputFill,

        buttonBackgroundColor: theme.colorScheme.primary,

        backgroundColor: theme.scaffoldBackgroundColor,

        animationCurve: Curves.easeInOut,

        animationDuration: const Duration(milliseconds: 300),

        items: [
          Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                Icons.home,
                size: 24,
                color: currentIndex == 0
                    ? theme.colorScheme.onPrimary
                    : appColors.secondaryText,
              ),
              Text(
                l10n.home,
                style: TextStyle(
                  fontSize: 10,
                  color: currentIndex == 0
                      ? theme.colorScheme.onPrimary
                      : appColors.secondaryText,
                ),
              ),
            ],
          ),
          Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                Icons.add,
                size: 24,
                color: currentIndex == 1
                    ? theme.colorScheme.onPrimary
                    : appColors.secondaryText,
              ),
              Text(
                l10n.contribute,
                style: TextStyle(
                  fontSize: 10,
                  color: currentIndex == 1
                      ? theme.colorScheme.onPrimary
                      : appColors.secondaryText,
                ),
              ),
            ],
          ),
          Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                Icons.person,
                size: 24,
                color: currentIndex == 2
                    ? theme.colorScheme.onPrimary
                    : appColors.secondaryText,
              ),
              Text(
                l10n.profile,
                style: TextStyle(
                  fontSize: 10,
                  color: currentIndex == 2
                      ? theme.colorScheme.onPrimary
                      : appColors.secondaryText,
                ),
              ),
            ],
          ),
        ],

        onTap: _onDestinationSelected,
      ),
    );
  }
}
