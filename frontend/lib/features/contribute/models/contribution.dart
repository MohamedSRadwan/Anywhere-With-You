enum ContributionStatus { approved, underReview, rejected }

enum ContributionType { photo, report, route, fare, terminal }

class Contribution {
  const Contribution({
    required this.id,
    required this.title,
    this.titleAr,
    required this.createdAt,
    required this.status,
    required this.type,
    this.rejectionReason,
  });

  final String id;
  final String title;
  final String? titleAr;
  final DateTime createdAt;
  final ContributionStatus status;
  final ContributionType type;

  /// Only present when [status] is [ContributionStatus.rejected].
  final String? rejectionReason;

  /// Picks the Arabic title when the app is in Arabic and one is available,
  /// falling back to the English title (or vice versa) so the card is never blank.
  String localizedTitle(String languageCode) {
    if (languageCode == 'ar' && titleAr != null && titleAr!.isNotEmpty) {
      return titleAr!;
    }
    if (title.isNotEmpty) {
      return title;
    }
    return titleAr ?? '';
  }

  factory Contribution.fromJson(Map<String, dynamic> json) {
    final titleEn = (json['titleEn'] as String?)?.trim();
    final titleAr = (json['titleAr'] as String?)?.trim();
    final fallbackTitle = (json['title'] as String?)?.trim();
    final rawReason = (json['rejectionReason'] as String?)?.trim();

    return Contribution(
      id: json['id']?.toString() ?? '',
      // Prefer titleEn, then a generic title field, then titleAr if only Arabic exists.
      title: (titleEn != null && titleEn.isNotEmpty)
          ? titleEn
          : (fallbackTitle != null && fallbackTitle.isNotEmpty)
          ? fallbackTitle
          : (titleAr ?? ''),
      titleAr: (titleAr != null && titleAr.isNotEmpty) ? titleAr : null,
      createdAt: DateTime.parse(json['createdAt'] as String),
      status: _parseStatus(json['status'] as String?),
      type: _parseType(json['type'] as String?),
      // Normalize blank strings to null so the UI doesn't render an empty reason box.
      rejectionReason: (rawReason != null && rawReason.isNotEmpty)
          ? rawReason
          : null,
    );
  }

  static ContributionStatus _parseStatus(String? raw) {
    // Fail loudly on unknown statuses rather than silently misclassifying an item.
    return switch (raw?.toUpperCase()) {
      'APPROVED' => ContributionStatus.approved,
      'UNDER_REVIEW' => ContributionStatus.underReview,
      'REJECTED' => ContributionStatus.rejected,
      _ => throw FormatException('Unsupported contribution status: $raw'),
    };
  }

  static ContributionType _parseType(String? raw) {
    // Default unknown types to route so adding a new backend type won't crash old clients.
    return switch (raw?.toUpperCase()) {
      'PHOTO' => ContributionType.photo,
      'REPORT' => ContributionType.report,
      'ROUTE' => ContributionType.route,
      'FARE' => ContributionType.fare,
      'TERMINAL' => ContributionType.terminal,
      _ => ContributionType.route,
    };
  }
}
