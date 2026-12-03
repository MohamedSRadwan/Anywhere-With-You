import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';

/// Aggregated metrics and flagged accounts for the Admin Panel dashboard.
class AdminDashboardStats {
  const AdminDashboardStats({
    required this.totalUsers,
    required this.activeUsers,
    required this.deactivatedUsers,
    required this.moderatorsCount,
    this.adminsCount = 0,
    required this.pendingContributions,
    required this.abuseReports,
    required this.needsAttentionUsers,
  });

  final int totalUsers;
  final int activeUsers;
  final int deactivatedUsers;
  final int moderatorsCount;
  final int adminsCount;
  final int pendingContributions;
  final int abuseReports;
  final List<ManagedUser> needsAttentionUsers;

  int get activePercentage =>
      totalUsers == 0 ? 0 : ((activeUsers / totalUsers) * 100).round();
}
