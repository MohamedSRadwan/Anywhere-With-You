import 'package:anywhere_with_you/features/admin/data/models/admin_dashboard_stats.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';

ManagedUser managedUserFromJson(Map<String, dynamic> json) {
  return ManagedUser(
    id: json['id'] as String,
    name: json['name'] as String,
    email: json['email'] as String,
    role: managedUserRoleFromApi(json['role'] as String?),
    status: managedUserStatusFromApi(json['status'] as String?),
    contributions: (json['contributions'] as num?)?.toInt() ?? 0,
    reports: (json['reports'] as num?)?.toInt() ?? 0,
  );
}

ManagedUserRole managedUserRoleFromApi(String? raw) {
  return switch (raw?.toUpperCase()) {
    'ADMIN' => ManagedUserRole.admin,
    'MODERATOR' => ManagedUserRole.moderator,
    _ => ManagedUserRole.user,
  };
}

String managedUserRoleToApi(ManagedUserRole role) {
  return switch (role) {
    ManagedUserRole.admin => 'ADMIN',
    ManagedUserRole.moderator => 'MODERATOR',
    ManagedUserRole.user => 'USER',
  };
}

ManagedUserStatus managedUserStatusFromApi(String? raw) {
  return switch (raw?.toUpperCase()) {
    'DEACTIVATED' => ManagedUserStatus.deactivated,
    _ => ManagedUserStatus.active,
  };
}

String managedUserStatusToApi(ManagedUserStatus status) {
  return switch (status) {
    ManagedUserStatus.active => 'ACTIVATED',
    ManagedUserStatus.deactivated => 'DEACTIVATED',
  };
}

AdminDashboardStats adminStatsFromJson(Map<String, dynamic> json) {
  final rawNeedsAttention = json['needsAttentionUsers'] as List<dynamic>?;
  final needsAttention = rawNeedsAttention == null
      ? const <ManagedUser>[]
      : rawNeedsAttention
            .whereType<Map<String, dynamic>>()
            .map(managedUserFromJson)
            .toList();

  return AdminDashboardStats(
    totalUsers: (json['totalUsers'] as num).toInt(),
    activeUsers: (json['activeUsers'] as num).toInt(),
    deactivatedUsers: (json['deactivatedUsers'] as num).toInt(),
    moderatorsCount: (json['moderatorUsers'] as num).toInt(),
    adminsCount: (json['adminUsers'] as num?)?.toInt() ?? 0,
    pendingContributions: (json['pendingContributions'] as num?)?.toInt() ?? 0,
    abuseReports: (json['abuseReports'] as num?)?.toInt() ?? 0,
    needsAttentionUsers: List.unmodifiable(needsAttention),
  );
}
