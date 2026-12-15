/// A route contribution submitted by a community member and awaiting review.
class RouteContribution {
  const RouteContribution({
    required this.id,
    required this.username,
    required this.type,
    required this.status,
    required this.createdAt,
    this.titleEn,
    this.titleAr,
    this.rejectionReason,
  });

  final String id;
  final String username;
  final String type;
  final RouteContributionStatus status;
  final DateTime createdAt;
  final String? titleEn;
  final String? titleAr;
  final String? rejectionReason;

  /// Picks the title for the active locale, falling back to the other language
  /// so the review card is never blank.
  String localizedTitle(String languageCode) {
    if (languageCode == 'ar' && (titleAr?.isNotEmpty ?? false)) {
      return titleAr!;
    }
    if (titleEn?.isNotEmpty ?? false) {
      return titleEn!;
    }
    return titleAr ?? '';
  }

  factory RouteContribution.fromJson(Map<String, dynamic> json) {
    final id = json['id']?.toString();
    final createdAt = json['createdAt'];
    if (id == null || createdAt is! String) {
      throw const FormatException('Invalid route contribution payload.');
    }

    final username = (json['username'] as String?)?.trim();
    return RouteContribution(
      id: id,
      username: username == null || username.isEmpty ? '—' : username,
      type: (json['type'] as String?) ?? 'ROUTE',
      status: RouteContributionStatus.fromApi(json['status'] as String?),
      createdAt: DateTime.parse(createdAt),
      titleEn: (json['titleEn'] as String?)?.trim(),
      titleAr: (json['titleAr'] as String?)?.trim(),
      rejectionReason: (json['rejectionReason'] as String?)?.trim(),
    );
  }
}

enum RouteContributionStatus {
  underReview,
  approved,
  rejected;

  static RouteContributionStatus fromApi(String? raw) {
    return switch (raw?.toUpperCase()) {
      'APPROVED' => RouteContributionStatus.approved,
      'REJECTED' => RouteContributionStatus.rejected,
      _ => RouteContributionStatus.underReview,
    };
  }
}

/// Supported frontend-only orderings for the contribution review queue.
enum RouteContributionSort { newest, oldest, type }

class RouteContributionPageData {
  const RouteContributionPageData({
    required this.contributions,
    required this.pageIndex,
    required this.totalPages,
    required this.totalElements,
  });

  final List<RouteContribution> contributions;
  final int pageIndex;
  final int totalPages;
  final int totalElements;

  factory RouteContributionPageData.fromJson(
    Map<String, dynamic> json, {
    required int requestedPage,
    required int pageSize,
  }) {
    final content = json['content'];
    if (content is! List) {
      throw const FormatException('Contribution page content must be a list.');
    }

    final contributions = content.map((item) {
      if (item is! Map) {
        throw const FormatException('Contribution item must be an object.');
      }
      return RouteContribution.fromJson(Map<String, dynamic>.from(item));
    }).toList(growable: false);

    final rawPage = json['page'];
    final pageData = rawPage is Map ? Map<String, dynamic>.from(rawPage) : json;
    final totalElements =
        (pageData['totalElements'] as num?)?.toInt() ?? contributions.length;
    final totalPages =
        (pageData['totalPages'] as num?)?.toInt() ??
        (totalElements == 0 ? 0 : (totalElements / pageSize).ceil());

    return RouteContributionPageData(
      contributions: contributions,
      pageIndex: (pageData['number'] as num?)?.toInt() ?? requestedPage,
      totalPages: totalPages,
      totalElements: totalElements,
    );
  }
}
