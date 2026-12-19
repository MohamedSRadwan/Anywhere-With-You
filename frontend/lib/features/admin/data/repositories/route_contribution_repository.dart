import '../models/route_contribution.dart';

/// Admin/moderator review operations for pending route contributions.
abstract interface class RouteContributionRepository {
  Future<RouteContributionPageData> getPendingContributions({
    required int page,
    required int pageSize,
  });

  Future<void> applyContribution(String contributionId);

  Future<void> rejectContribution(String contributionId, String reason);
}
