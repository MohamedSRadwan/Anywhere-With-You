import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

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
    return Scaffold(
      body: navigationShell,

      bottomNavigationBar: NavigationBar(
        selectedIndex: navigationShell.currentIndex,
        onDestinationSelected: _onDestinationSelected,

        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home),
            label: 'Home',
          ),

          NavigationDestination(icon: Icon(Icons.search), label: 'Search'),

          NavigationDestination(
            icon: Icon(Icons.person_outline),
            selectedIcon: Icon(Icons.person),
            label: 'Profile',
          ),
        ],
      ),
    );
  }
}
