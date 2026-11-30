import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/mock_admin_repository.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/manage_users_provider.dart';

void main() {
  group('Role providers', () {
    test('USER is neither staff nor admin', () async {
      final container = ProviderContainer(
        overrides: [
          storedAuthDataProvider.overrideWith(
            (ref) async => const StoredAuthData(
              username: 'Ali',
              email: 'ali@email.com',
              role: 'USER',
            ),
          ),
        ],
      );
      addTearDown(container.dispose);

      await container.read(storedAuthDataProvider.future);
      expect(container.read(isStaffProvider), isFalse);
      expect(container.read(isAdminProvider), isFalse);
    });

    test('MODERATOR is staff but not admin', () async {
      final container = ProviderContainer(
        overrides: [
          storedAuthDataProvider.overrideWith(
            (ref) async => const StoredAuthData(
              username: 'Mona',
              email: 'mona@email.com',
              role: 'MODERATOR',
            ),
          ),
        ],
      );
      addTearDown(container.dispose);

      await container.read(storedAuthDataProvider.future);
      expect(container.read(isStaffProvider), isTrue);
      expect(container.read(isAdminProvider), isFalse);
    });

    test('ADMIN is both staff and admin', () async {
      final container = ProviderContainer(
        overrides: [
          storedAuthDataProvider.overrideWith(
            (ref) async => const StoredAuthData(
              username: 'Admin',
              email: 'admin@email.com',
              role: 'ADMIN',
            ),
          ),
        ],
      );
      addTearDown(container.dispose);

      await container.read(storedAuthDataProvider.future);
      expect(container.read(isStaffProvider), isTrue);
      expect(container.read(isAdminProvider), isTrue);
    });
  });

  group('ManageUsersNotifier', () {
    test('paginates, searches, filters, and toggles active status', () async {
      final container = ProviderContainer(
        overrides: [
          adminRepositoryProvider.overrideWithValue(MockAdminRepository()),
          isAdminProvider.overrideWithValue(true),
        ],
      );
      addTearDown(container.dispose);

      final initial = await container.read(manageUsersProvider.future);
      expect(initial.counts.all, 12);
      expect(initial.counts.active, 10);
      expect(initial.counts.deactivated, 2);
      expect(initial.counts.moderators, 2);
      expect(initial.page, 1);
      expect(initial.totalPages, 3);
      expect(initial.users.length, 5);

      await container.read(manageUsersProvider.notifier).nextPage();
      final page2 = container.read(manageUsersProvider).value!;
      expect(page2.page, 2);
      expect(page2.users.length, 5);

      await container
          .read(manageUsersProvider.notifier)
          .setFilter(UserFilterTab.deactivated);
      final deactivated = container.read(manageUsersProvider).value!;
      expect(deactivated.page, 1);
      expect(deactivated.users.length, 2);

      await container
          .read(manageUsersProvider.notifier)
          .setFilter(UserFilterTab.all);
      await container
          .read(manageUsersProvider.notifier)
          .setSearchQuery('ahmed.hassan');
      final searched = container.read(manageUsersProvider).value!;
      expect(searched.users.length, 1);
      expect(searched.users.first.name, 'Ahmed Hassan');

      // Activate Ahmed Hassan and confirm dashboard counts update.
      final updated = await container
          .read(manageUsersProvider.notifier)
          .toggleUserActive('u-3');
      expect(updated.isActive, isTrue);

      final stats = await container.read(adminDashboardProvider.future);
      expect(stats.activeUsers, 11);
      expect(stats.deactivatedUsers, 1);
    });

    test('enforces that only ADMIN can promote users', () async {
      final modContainer = ProviderContainer(
        overrides: [
          adminRepositoryProvider.overrideWithValue(MockAdminRepository()),
          isAdminProvider.overrideWithValue(false),
        ],
      );
      addTearDown(modContainer.dispose);

      await modContainer.read(manageUsersProvider.future);
      final modResult = await modContainer
          .read(manageUsersProvider.notifier)
          .setUserRole('u-2', ManagedUserRole.moderator);
      expect(modResult, isNull);

      final adminContainer = ProviderContainer(
        overrides: [
          adminRepositoryProvider.overrideWithValue(MockAdminRepository()),
          isAdminProvider.overrideWithValue(true),
        ],
      );
      addTearDown(adminContainer.dispose);

      await adminContainer.read(manageUsersProvider.future);
      final adminResult = await adminContainer
          .read(manageUsersProvider.notifier)
          .setUserRole('u-2', ManagedUserRole.moderator);
      expect(adminResult, isNotNull);
      expect(adminResult!.role, ManagedUserRole.moderator);

      final stats = await adminContainer.read(adminDashboardProvider.future);
      expect(stats.moderatorsCount, 3);
    });
  });
}
