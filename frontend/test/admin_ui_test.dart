import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/themes/light_theme.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/mock_admin_repository.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/screens/admin_dashboard_screen.dart';
import 'package:anywhere_with_you/features/admin/presentation/widgets/user_detail_sheet.dart';
import 'package:anywhere_with_you/features/settingspage/widgets/settings_options_card.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

Widget _wrapWithApp(Widget child) {
  return MaterialApp(
    locale: const Locale('en'),
    supportedLocales: AppLocalizations.supportedLocales,
    localizationsDelegates: AppLocalizations.localizationsDelegates,
    theme: LightTheme.theme,
    home: Scaffold(body: child),
  );
}

void main() {
  testWidgets(
    'Admin dashboard shows suggestion review directly below Manage users',
    (tester) async {
      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            adminRepositoryProvider.overrideWithValue(MockAdminRepository()),
          ],
          child: _wrapWithApp(const AdminDashboardScreen()),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Manage users'), findsOneWidget);
      expect(find.text('Review contributions'), findsOneWidget);
      expect(find.byType(FilledButton), findsNWidgets(2));
    },
  );

  testWidgets(
    'SettingsOptionsCard hides Admin panel for non-staff and shows it for staff',
    (tester) async {
      await tester.pumpWidget(
        _wrapWithApp(
          SettingsOptionsCard(
            isDarkMode: false,
            notificationsEnabled: true,
            version: 'v1.0',
            onDarkModeChanged: (_) {},
            onNotificationsChanged: (_) {},
            showAdminPanel: false,
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Admin panel'), findsNothing);

      await tester.pumpWidget(
        _wrapWithApp(
          SettingsOptionsCard(
            isDarkMode: false,
            notificationsEnabled: true,
            version: 'v1.0',
            onDarkModeChanged: (_) {},
            onNotificationsChanged: (_) {},
            showAdminPanel: true,
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Admin panel'), findsOneWidget);
      expect(find.text('Staff'), findsOneWidget);
    },
  );

  testWidgets(
    'UserDetailSheet shows Promote button for ADMIN and info banner for MODERATOR',
    (tester) async {
      const targetUser = ManagedUser(
        id: 'u-2',
        name: 'Sara Ali',
        email: 'sara@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 12,
        reports: 0,
      );

      await tester.pumpWidget(
        ProviderScope(
          overrides: [isAdminProvider.overrideWithValue(true)],
          child: _wrapWithApp(const UserDetailSheet(user: targetUser)),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Promote to moderator'), findsOneWidget);
      expect(find.text('Only the admin can promote users'), findsNothing);

      await tester.pumpWidget(
        ProviderScope(
          overrides: [isAdminProvider.overrideWithValue(false)],
          child: _wrapWithApp(const UserDetailSheet(user: targetUser)),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Promote to moderator'), findsNothing);
      expect(find.text('Only the admin can promote users'), findsOneWidget);
    },
  );

  testWidgets(
    'UserDetailSheet hides status and role controls for own account',
    (tester) async {
      const modSelf = ManagedUser(
        id: 'u-1',
        name: 'Mohamed Ahmed',
        email: 'mohamed@email.com',
        role: ManagedUserRole.moderator,
        status: ManagedUserStatus.active,
        contributions: 40,
        reports: 0,
      );

      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            storedAuthDataProvider.overrideWith(
              (ref) async => const StoredAuthData(
                username: 'Mohamed Ahmed',
                email: 'mohamed@email.com',
                role: 'MODERATOR',
              ),
            ),
          ],
          child: _wrapWithApp(const UserDetailSheet(user: modSelf)),
        ),
      );
      await tester.pumpAndSettle();

      expect(
        find.text('You cannot modify your own role or account status'),
        findsOneWidget,
      );
      expect(find.text('Account active'), findsNothing);
      expect(find.text('Deactivate account'), findsNothing);
      expect(find.text('Remove moderator role'), findsNothing);
    },
  );

  testWidgets(
    'UserDetailSheet allows ADMIN to edit another ADMIN status but not MODERATOR',
    (tester) async {
      const otherAdmin = ManagedUser(
        id: 'u-99',
        name: 'Other Admin',
        email: 'other.admin@email.com',
        role: ManagedUserRole.admin,
        status: ManagedUserStatus.active,
        contributions: 10,
        reports: 0,
      );

      await tester.pumpWidget(
        ProviderScope(
          key: UniqueKey(),
          overrides: [
            isAdminProvider.overrideWithValue(true),
            storedAuthDataProvider.overrideWith(
              (ref) async => const StoredAuthData(
                username: 'Main Admin',
                email: 'main.admin@email.com',
                role: 'ADMIN',
              ),
            ),
          ],
          child: _wrapWithApp(const UserDetailSheet(user: otherAdmin)),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Account active'), findsOneWidget);
      expect(find.text('Deactivate account'), findsOneWidget);

      await tester.pumpWidget(
        ProviderScope(
          key: UniqueKey(),
          overrides: [
            isAdminProvider.overrideWithValue(false),
            storedAuthDataProvider.overrideWith(
              (ref) async => const StoredAuthData(
                username: 'Mod',
                email: 'mod@email.com',
                role: 'MODERATOR',
              ),
            ),
          ],
          child: _wrapWithApp(const UserDetailSheet(user: otherAdmin)),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Account active'), findsNothing);
      expect(find.text('Deactivate account'), findsNothing);
    },
  );
}
