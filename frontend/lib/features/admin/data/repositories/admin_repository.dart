import 'package:anywhere_with_you/features/admin/data/models/admin_dashboard_stats.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';

/// Filter tabs available on the Manage Users screen.
enum UserFilterTab {
  all,
  active,
  deactivated,
  moderators,
  admins,
}

/// Counts for each filter tab in Manage Users.
class UserFilterCounts {
  const UserFilterCounts({
    required this.all,
    required this.active,
    required this.deactivated,
    required this.moderators,
    this.admins = 0,
  });

  final int all;
  final int active;
  final int deactivated;
  final int moderators;
  final int admins;
}

/// Paginated response for Manage Users.
class PaginatedUsersResult {
  const PaginatedUsersResult({
    required this.users,
    required this.page,
    required this.pageSize,
    required this.totalFiltered,
    required this.counts,
  });

  final List<ManagedUser> users;
  final int page;
  final int pageSize;
  final int totalFiltered;
  final UserFilterCounts counts;

  int get totalPages =>
      totalFiltered == 0 ? 1 : ((totalFiltered - 1) ~/ pageSize) + 1;
}

/// Abstraction for admin dashboard metrics and user management mutations.
abstract class AdminRepository {
  Future<AdminDashboardStats> getDashboardStats();

  Future<PaginatedUsersResult> getUsers({
    String query = '',
    UserFilterTab filter = UserFilterTab.all,
    int page = 1,
    int pageSize = 5,
  });

  Future<ManagedUser> toggleUserActive(String userId);

  Future<ManagedUser> setUserRole(String userId, ManagedUserRole role);
}
