/// Category of a user-submitted map contribution.
enum ContributionType {
  route,
  fareChange,
  terminal,
  handGesture,
  problemReport,
}

/// Moderation state of a submitted contribution.
enum ContributionStatus {
  pending,
  approved,
  rejected,
}

/// A single contribution entry shown in the "My Contributions" list.
class ContributionItem {
  const ContributionItem({
    required this.id,
    required this.title,
    required this.type,
    required this.status,
    required this.createdAt,
  });

  final String id;
  final String title;
  final ContributionType type;
  final ContributionStatus status;
  final DateTime createdAt;
}

/// A paginated slice of [ContributionItem] records.
class PaginatedContributions {
  const PaginatedContributions({
    required this.items,
    required this.page,
    required this.pageSize,
    required this.totalItems,
  });

  final List<ContributionItem> items;
  final int page;
  final int pageSize;
  final int totalItems;

  int get totalPages =>
      totalItems == 0 ? 1 : ((totalItems - 1) ~/ pageSize) + 1;
}
