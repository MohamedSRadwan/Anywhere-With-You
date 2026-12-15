class Suggestion {
  const Suggestion({
    required this.id,
    required this.fieldName,
    required this.proposedValue,
    required this.status,
    this.suggesterId,
    this.routeId,
    this.baseRevisionId,
    this.createdAt,
  });

  final int id;
  final String? suggesterId;
  final int? routeId;
  final int? baseRevisionId;
  final String fieldName;
  final String proposedValue;
  final SuggestionStatus status;
  final DateTime? createdAt;

  factory Suggestion.fromJson(Map<String, dynamic> json) {
    final id = json['id'];
    if (id is! num) {
      throw const FormatException('Suggestion id must be a number.');
    }

    final status = json['status'];
    if (status is! String) {
      throw const FormatException('Suggestion status must be a string.');
    }

    return Suggestion(
      id: id.toInt(),
      suggesterId: json['suggesterId']?.toString(),
      routeId: _optionalInt(json['routeId']),
      baseRevisionId: _optionalInt(json['baseRevisionId']),
      fieldName: _requiredString(json['fieldName'], 'fieldName'),
      proposedValue: _requiredString(json['proposedValue'], 'proposedValue'),
      status: SuggestionStatus.fromApi(status),
      createdAt: _optionalDateTime(json['createdAt']),
    );
  }
}

enum SuggestionStatus {
  pending,
  approved,
  rejected,
  stale;

  static SuggestionStatus fromApi(String value) {
    return switch (value.toUpperCase()) {
      'PENDING' => SuggestionStatus.pending,
      'APPROVED' => SuggestionStatus.approved,
      'REJECTED' => SuggestionStatus.rejected,
      'STALE' => SuggestionStatus.stale,
      _ => throw FormatException('Unknown suggestion status: $value'),
    };
  }
}

class SuggestionPageData {
  const SuggestionPageData({
    required this.suggestions,
    required this.pageIndex,
    required this.totalPages,
    required this.totalElements,
  });

  final List<Suggestion> suggestions;
  final int pageIndex;
  final int totalPages;
  final int totalElements;

  factory SuggestionPageData.fromJson(
    Map<String, dynamic> json, {
    required int requestedPage,
    required int pageSize,
  }) {
    final content = json['content'];
    if (content is! List) {
      throw const FormatException('Suggestion page content must be a list.');
    }

    final suggestions = content.map((item) {
      if (item is! Map) {
        throw const FormatException('Suggestion item must be an object.');
      }
      return Suggestion.fromJson(Map<String, dynamic>.from(item));
    }).toList(growable: false);

    final rawPage = json['page'];
    final pageData = rawPage is Map
        ? Map<String, dynamic>.from(rawPage)
        : json;
    final totalElements =
        _optionalInt(pageData['totalElements']) ?? suggestions.length;
    final totalPages =
        _optionalInt(pageData['totalPages']) ??
        (totalElements == 0 ? 0 : (totalElements / pageSize).ceil());

    return SuggestionPageData(
      suggestions: suggestions,
      pageIndex: _optionalInt(pageData['number']) ?? requestedPage,
      totalPages: totalPages,
      totalElements: totalElements,
    );
  }
}

int? _optionalInt(Object? value) {
  return value is num ? value.toInt() : null;
}

DateTime? _optionalDateTime(Object? value) {
  if (value is! String) return null;
  return DateTime.tryParse(value);
}

String _requiredString(Object? value, String fieldName) {
  if (value is! String) {
    throw FormatException('Suggestion $fieldName must be a string.');
  }
  return value;
}