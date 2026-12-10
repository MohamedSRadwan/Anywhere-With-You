import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/dio_failure_mapper.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/features/admin/data/mappers/admin_json_mapper.dart';
import 'package:anywhere_with_you/features/admin/data/models/admin_dashboard_stats.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';

/// Production [AdminRepository] backed by Spring Boot `AdminController`.
class RemoteAdminRepository implements AdminRepository {
  RemoteAdminRepository(this._apiClient);

  final ApiClient _apiClient;
  final Map<String, ManagedUser> _userCache = {};
  AdminDashboardStats? _cachedStats;

  @override
  Future<AdminDashboardStats> getDashboardStats() async {
    try {
      final response = await _apiClient.get('/admin/statistics');
      final data = response.data;
      if (data is! Map<String, dynamic>) {
        throw const SerializationFailure();
      }
      final stats = adminStatsFromJson(data);
      _cachedStats = stats;
      return stats;
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }

  @override
  Future<PaginatedUsersResult> getUsers({
    String query = '',
    UserFilterTab filter = UserFilterTab.all,
    int page = 1,
    int pageSize = 5,
  }) async {
    final trimmed = query.trim();
    final queryParams = <String, dynamic>{
      'page': (page - 1).clamp(0, 100000),
      'size': pageSize,
      // Backend enforces @Size(min = 2, max = 100) on query.
      if (trimmed.length >= 2) 'query': trimmed,
      if (filter == UserFilterTab.active) 'status': 'ACTIVATED',
      if (filter == UserFilterTab.deactivated) 'status': 'DEACTIVATED',
      if (filter == UserFilterTab.moderators) 'role': 'MODERATOR',
      if (filter == UserFilterTab.admins) 'role': 'ADMIN',
    };

    try {
      final cachedStats = _cachedStats;
      late final Response response;
      late final AdminDashboardStats stats;
      if (cachedStats != null) {
        response = await _apiClient.get(
          '/admin/users',
          queryParameters: queryParams,
        );
        stats = cachedStats;
      } else {
        final results = await Future.wait<Object>([
          _apiClient.get('/admin/users', queryParameters: queryParams),
          getDashboardStats(),
        ]);
        response = results[0] as Response;
        stats = results[1] as AdminDashboardStats;
      }

      final data = response.data;
      if (data is! Map<String, dynamic>) {
        throw const SerializationFailure();
      }

      final rawContent = data['content'] as List<dynamic>? ?? const [];
      final users = rawContent
          .whereType<Map<String, dynamic>>()
          .map(managedUserFromJson)
          .toList();

      for (final user in users) {
        _userCache[user.id] = user;
      }

      final rawPage = data['page'] as Map<String, dynamic>?;
      final totalElements =
          (rawPage?['totalElements'] as num?)?.toInt() ?? users.length;
      final serverPage =
          ((rawPage?['number'] as num?)?.toInt() ?? (page - 1)) + 1;

      return PaginatedUsersResult(
        users: List.unmodifiable(users),
        page: serverPage,
        pageSize: pageSize,
        totalFiltered: totalElements,
        counts: UserFilterCounts(
          all: stats.totalUsers,
          active: stats.activeUsers,
          deactivated: stats.deactivatedUsers,
          moderators: stats.moderatorsCount,
          admins: stats.adminsCount,
        ),
      );
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }

  @override
  Future<ManagedUser> toggleUserActive(String userId) async {
    final current = _userCache[userId];
    if (current == null) {
      throw const NotFoundFailure();
    }

    final nextStatus = current.isActive
        ? ManagedUserStatus.deactivated
        : ManagedUserStatus.active;

    try {
      await _apiClient.patch(
        '/admin/users/$userId/status',
        data: {'status': managedUserStatusToApi(nextStatus)},
      );
      final updated = current.copyWith(status: nextStatus);
      _userCache[userId] = updated;
      _cachedStats = null;
      return updated;
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }

  @override
  Future<ManagedUser> setUserRole(String userId, ManagedUserRole role) async {
    final current = _userCache[userId];
    if (current == null) {
      throw const NotFoundFailure();
    }

    try {
      await _apiClient.patch(
        '/admin/users/$userId/role',
        data: {'role': managedUserRoleToApi(role)},
      );
      final updated = current.copyWith(role: role);
      _userCache[userId] = updated;
      _cachedStats = null;
      return updated;
    } on DioException catch (error, stackTrace) {
      throw mapDioExceptionToFailure(error, stackTrace);
    }
  }
}
