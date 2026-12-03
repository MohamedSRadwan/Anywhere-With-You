import 'package:anywhere_with_you/features/admin/data/models/admin_dashboard_stats.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';

/// In-memory repository seeded with 12 realistic community users.
class MockAdminRepository implements AdminRepository {
  MockAdminRepository() {
    _users.addAll(const [
      ManagedUser(
        id: 'u-1',
        name: 'Mohamed Ahmed',
        email: 'mohamed.ahmed@email.com',
        role: ManagedUserRole.moderator,
        status: ManagedUserStatus.active,
        contributions: 48,
        reports: 0,
      ),
      ManagedUser(
        id: 'u-2',
        name: 'Sara Ali',
        email: 'sara.ali@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 12,
        reports: 0,
      ),
      ManagedUser(
        id: 'u-3',
        name: 'Ahmed Hassan',
        email: 'ahmed.hassan@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.deactivated,
        contributions: 31,
        reports: 9,
      ),
      ManagedUser(
        id: 'u-4',
        name: 'Mona Khaled',
        email: 'mona.khaled@email.com',
        role: ManagedUserRole.moderator,
        status: ManagedUserStatus.active,
        contributions: 64,
        reports: 1,
      ),
      ManagedUser(
        id: 'u-5',
        name: 'Youssef Ibrahim',
        email: 'youssef.i@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 5,
        reports: 0,
      ),
      ManagedUser(
        id: 'u-6',
        name: 'Nour Mahmoud',
        email: 'nour.mahmoud@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 22,
        reports: 2,
      ),
      ManagedUser(
        id: 'u-7',
        name: 'Omar Saeed',
        email: 'omar.saeed@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 14,
        reports: 0,
      ),
      ManagedUser(
        id: 'u-8',
        name: 'Tarek Samir',
        email: 'tarek.samir@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 9,
        reports: 7,
      ),
      ManagedUser(
        id: 'u-9',
        name: 'Karim Adel',
        email: 'karim.adel@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 11,
        reports: 4,
      ),
      ManagedUser(
        id: 'u-10',
        name: 'Hana Mostafa',
        email: 'hana.mostafa@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 19,
        reports: 0,
      ),
      ManagedUser(
        id: 'u-11',
        name: 'Ziad Tarek',
        email: 'ziad.tarek@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.deactivated,
        contributions: 3,
        reports: 6,
      ),
      ManagedUser(
        id: 'u-12',
        name: 'Salma Nabil',
        email: 'salma.nabil@email.com',
        role: ManagedUserRole.user,
        status: ManagedUserStatus.active,
        contributions: 27,
        reports: 0,
      ),
    ]);
  }

  final List<ManagedUser> _users = [];
  static const int _pendingContributions = 23;
  static const int _abuseReports = 29;

  @override
  Future<AdminDashboardStats> getDashboardStats() async {
    final activeUsers = _users.where((u) => u.isActive).length;
    final deactivatedUsers = _users.length - activeUsers;
    final moderatorsCount = _users.where((u) => u.isModerator).length;
    final adminsCount = _users.where((u) => u.isAdmin).length;
    final needsAttention =
        _users.where((u) => u.isActive && u.reports >= 3).toList()
          ..sort((a, b) => b.reports.compareTo(a.reports));

    return AdminDashboardStats(
      totalUsers: _users.length,
      activeUsers: activeUsers,
      deactivatedUsers: deactivatedUsers,
      moderatorsCount: moderatorsCount,
      adminsCount: adminsCount,
      pendingContributions: _pendingContributions,
      abuseReports: _abuseReports,
      needsAttentionUsers: List.unmodifiable(needsAttention),
    );
  }

  @override
  Future<PaginatedUsersResult> getUsers({
    String query = '',
    UserFilterTab filter = UserFilterTab.all,
    int page = 1,
    int pageSize = 5,
  }) async {
    final normalized = query.trim().toLowerCase();
    final searched = normalized.isEmpty
        ? _users
        : _users.where((u) {
            return u.name.toLowerCase().contains(normalized) ||
                u.email.toLowerCase().contains(normalized);
          }).toList();

    final counts = UserFilterCounts(
      all: searched.length,
      active: searched.where((u) => u.isActive).length,
      deactivated: searched.where((u) => !u.isActive).length,
      moderators: searched.where((u) => u.isModerator).length,
      admins: searched.where((u) => u.isAdmin).length,
    );

    final filtered = switch (filter) {
      UserFilterTab.all => searched,
      UserFilterTab.active => searched.where((u) => u.isActive).toList(),
      UserFilterTab.deactivated =>
        searched.where((u) => !u.isActive).toList(),
      UserFilterTab.moderators =>
        searched.where((u) => u.isModerator).toList(),
      UserFilterTab.admins => searched.where((u) => u.isAdmin).toList(),
    };

    final totalPages =
        filtered.isEmpty ? 1 : ((filtered.length - 1) ~/ pageSize) + 1;
    final safePage = page.clamp(1, totalPages);
    final start = (safePage - 1) * pageSize;
    final end = (start + pageSize).clamp(0, filtered.length);

    return PaginatedUsersResult(
      users: start >= filtered.length
          ? const []
          : List.unmodifiable(filtered.sublist(start, end)),
      page: safePage,
      pageSize: pageSize,
      totalFiltered: filtered.length,
      counts: counts,
    );
  }

  @override
  Future<ManagedUser> toggleUserActive(String userId) async {
    final index = _users.indexWhere((u) => u.id == userId);
    if (index == -1) {
      throw StateError('User $userId not found');
    }
    final current = _users[index];
    final updated = current.copyWith(
      status: current.isActive
          ? ManagedUserStatus.deactivated
          : ManagedUserStatus.active,
    );
    _users[index] = updated;
    return updated;
  }

  @override
  Future<ManagedUser> setUserRole(String userId, ManagedUserRole role) async {
    final index = _users.indexWhere((u) => u.id == userId);
    if (index == -1) {
      throw StateError('User $userId not found');
    }
    final updated = _users[index].copyWith(role: role);
    _users[index] = updated;
    return updated;
  }
}
