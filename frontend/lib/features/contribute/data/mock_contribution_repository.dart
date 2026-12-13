import 'package:anywhere_with_you/features/contribute/data/contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';

class MockContributionRepository implements ContributionRepository {
  @override
  Future<List<Contribution>> fetchMyContributions() async {
    final now = DateTime.now();

    return List.unmodifiable([
      _contribution(
        'approved-photo',
        'Minivan gesture photo – Corniche',
        now,
        5,
        ContributionStatus.approved,
        ContributionType.photo,
      ),
      _contribution(
        'approved-report',
        'Report: stop closed',
        now,
        7,
        ContributionStatus.approved,
        ContributionType.report,
      ),
      _contribution(
        'approved-route',
        'Stanley – Misr Station route',
        now,
        12,
        ContributionStatus.approved,
        ContributionType.route,
      ),
      _contribution(
        'approved-fare',
        'Fare change on Horreya Road',
        now,
        18,
        ContributionStatus.approved,
        ContributionType.fare,
      ),
      _contribution(
        'approved-terminal',
        'Suggest a terminal – Sidi Gaber',
        now,
        21,
        ContributionStatus.approved,
        ContributionType.terminal,
      ),
      _contribution(
        'review-route',
        'Smouha – Mansheya route',
        now,
        1,
        ContributionStatus.underReview,
        ContributionType.route,
      ),
      _contribution(
        'review-fare',
        'Fare change on Horreya Road',
        now,
        2,
        ContributionStatus.underReview,
        ContributionType.fare,
      ),
      _contribution(
        'rejected-fare',
        'Fare change on Abu Qir Road',
        now,
        15,
        ContributionStatus.rejected,
        ContributionType.fare,
      ),
    ]);
  }

  Contribution _contribution(
    String id,
    String title,
    DateTime now,
    int daysAgo,
    ContributionStatus status,
    ContributionType type,
  ) {
    return Contribution(
      id: id,
      title: title,
      createdAt: now.subtract(Duration(days: daysAgo)),
      status: status,
      type: type,
    );
  }
}
