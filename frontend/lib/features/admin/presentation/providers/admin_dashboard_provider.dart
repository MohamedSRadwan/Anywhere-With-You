import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/admin/data/models/admin_dashboard_stats.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/remote_admin_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';

/// Authenticated user role used for gating Admin Panel capabilities.
enum AppUserRole { user, moderator, admin }

final currentUserRoleProvider = Provider<AppUserRole>((ref) {
  final stored = ref.watch(storedAuthDataProvider).value;
  final raw = stored?.role.trim().toUpperCase().replaceFirst('ROLE_', '');
  return switch (raw) {
    'ADMIN' => AppUserRole.admin,
    'MODERATOR' => AppUserRole.moderator,
    _ => AppUserRole.user,
  };
});

final isStaffProvider = Provider<bool>((ref) {
  final role = ref.watch(currentUserRoleProvider);
  return role == AppUserRole.admin || role == AppUserRole.moderator;
});

final isAdminProvider = Provider<bool>((ref) {
  return ref.watch(currentUserRoleProvider) == AppUserRole.admin;
});

final adminRepositoryProvider = Provider<AdminRepository>(
  (ref) => RemoteAdminRepository(ref.read(authRepositoryProvider).apiClient),
);

final adminDashboardProvider =
    AsyncNotifierProvider<AdminDashboardNotifier, AdminDashboardStats>(
      AdminDashboardNotifier.new,
    );

class AdminDashboardNotifier extends AsyncNotifier<AdminDashboardStats> {
  @override
  Future<AdminDashboardStats> build() {
    return ref.read(adminRepositoryProvider).getDashboardStats();
  }

  Future<void> refresh() async {
    state = await AsyncValue.guard(
      () => ref.read(adminRepositoryProvider).getDashboardStats(),
    );
  }
}
