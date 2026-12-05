import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/admin_dashboard_provider.dart';

class ManageUsersState {
  const ManageUsersState({
    required this.query,
    required this.filter,
    required this.page,
    required this.totalPages,
    required this.totalFiltered,
    required this.users,
    required this.counts,
  });

  final String query;
  final UserFilterTab filter;
  final int page;
  final int totalPages;
  final int totalFiltered;
  final List<ManagedUser> users;
  final UserFilterCounts counts;

  ManageUsersState copyWith({
    String? query,
    UserFilterTab? filter,
    int? page,
    int? totalPages,
    int? totalFiltered,
    List<ManagedUser>? users,
    UserFilterCounts? counts,
  }) {
    return ManageUsersState(
      query: query ?? this.query,
      filter: filter ?? this.filter,
      page: page ?? this.page,
      totalPages: totalPages ?? this.totalPages,
      totalFiltered: totalFiltered ?? this.totalFiltered,
      users: users ?? this.users,
      counts: counts ?? this.counts,
    );
  }
}

final manageUsersProvider =
    AsyncNotifierProvider<ManageUsersNotifier, ManageUsersState>(
      ManageUsersNotifier.new,
    );

class ManageUsersNotifier extends AsyncNotifier<ManageUsersState> {
  static const int pageSize = 5;

  String _query = '';
  UserFilterTab _filter = UserFilterTab.all;
  int _page = 1;

  @override
  Future<ManageUsersState> build() => _fetch();

  Future<ManageUsersState> _fetch() async {
    final result = await ref
        .read(adminRepositoryProvider)
        .getUsers(
          query: _query,
          filter: _filter,
          page: _page,
          pageSize: pageSize,
        );
    _page = result.page;
    return ManageUsersState(
      query: _query,
      filter: _filter,
      page: result.page,
      totalPages: result.totalPages,
      totalFiltered: result.totalFiltered,
      users: result.users,
      counts: result.counts,
    );
  }

  Future<void> setSearchQuery(String query) async {
    _query = query;
    _page = 1;
    state = await AsyncValue.guard(_fetch);
  }

  Future<void> setFilter(UserFilterTab filter) async {
    if (_filter == filter) return;
    _filter = filter;
    _page = 1;
    state = await AsyncValue.guard(_fetch);
  }

  Future<void> goToPage(int page) async {
    _page = page;
    state = await AsyncValue.guard(_fetch);
  }

  Future<void> nextPage() async {
    final current = state.value;
    if (current == null || current.page >= current.totalPages) return;
    await goToPage(current.page + 1);
  }

  Future<void> previousPage() async {
    final current = state.value;
    if (current == null || current.page <= 1) return;
    await goToPage(current.page - 1);
  }

  bool _isBlockedTarget(String userId) {
    final currentEmail = ref
        .read(storedAuthDataProvider)
        .value
        ?.email
        .trim()
        .toLowerCase();
    final target = state.value?.users.where((u) => u.id == userId).firstOrNull;
    if (target == null) return false;
    if (currentEmail != null &&
        target.email.trim().toLowerCase() == currentEmail) {
      return true;
    }
    return !ref.read(isAdminProvider) && target.isAdmin;
  }

  Future<ManagedUser?> toggleUserActive(String userId) async {
    if (_isBlockedTarget(userId)) {
      return null;
    }
    final updated = await ref
        .read(adminRepositoryProvider)
        .toggleUserActive(userId);
    await ref.read(adminDashboardProvider.notifier).refresh();
    state = AsyncData(await _fetch());
    return updated;
  }

  Future<ManagedUser?> setUserRole(String userId, ManagedUserRole role) async {
    if (!ref.read(isAdminProvider) || _isBlockedTarget(userId)) {
      return null;
    }
    final updated = await ref
        .read(adminRepositoryProvider)
        .setUserRole(userId, role);
    await ref.read(adminDashboardProvider.notifier).refresh();
    state = AsyncData(await _fetch());
    return updated;
  }
}
