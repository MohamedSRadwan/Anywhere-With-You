enum ContributionStatus { approved, underReview, rejected }

enum ContributionType { photo, report, route, fare, terminal }

class Contribution {
  const Contribution({
    required this.id,
    required this.title,
    required this.createdAt,
    required this.status,
    required this.type,
  });

  final String id;
  final String title;
  final DateTime createdAt;
  final ContributionStatus status;
  final ContributionType type;
}
