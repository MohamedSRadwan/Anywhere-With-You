import 'package:freezed_annotation/freezed_annotation.dart';

part 'route_contribution.freezed.dart';
part 'route_contribution.g.dart';

@freezed
abstract class RouteContribution with _$RouteContribution {
  const RouteContribution._();

  const factory RouteContribution({
    @JsonKey(fromJson: _idFromJson) required String id,
    @JsonKey(fromJson: _usernameFromJson, defaultValue: '—')
    required String username,
    @Default('ROUTE') String type,
    @JsonKey(
      unknownEnumValue: RouteContributionStatus.underReview,
      defaultValue: RouteContributionStatus.underReview,
    )
    required RouteContributionStatus status,
    @JsonKey(name: 'createdAt') required DateTime createdAt,
    @JsonKey(name: 'titleEn', fromJson: _trimmedStringFromJson) String? titleEn,
    @JsonKey(name: 'titleAr', fromJson: _trimmedStringFromJson) String? titleAr,
    @JsonKey(name: 'rejectionReason', fromJson: _trimmedStringFromJson)
    String? rejectionReason,
    Gesture? gesture,
  }) = _RouteContribution;

  factory RouteContribution.fromJson(Map<String, dynamic> json) =>
      _$RouteContributionFromJson(json);

  String localizedTitle(String languageCode) {
    if (languageCode == 'ar' && (titleAr?.isNotEmpty ?? false)) {
      return titleAr!;
    }
    if (titleEn?.isNotEmpty ?? false) {
      return titleEn!;
    }
    return titleAr ?? '';
  }
}

@freezed
abstract class Gesture with _$Gesture {
  const factory Gesture({
    required int id,
    String? url,
    @JsonKey(name: 'contentType') String? contentType,
    @JsonKey(name: 'sizeBytes') int? sizeBytes,
    }) = _Gesture;

    factory Gesture.fromJson(Map<String, dynamic> json) =>
      _$GestureFromJson(json);
}

enum RouteContributionStatus {
  @JsonValue('UNDER_REVIEW')
  underReview,
  @JsonValue('APPROVED')
  approved,
  @JsonValue('REJECTED')
  rejected,
}

enum RouteContributionSort { newest, oldest, type }

@freezed
abstract class RouteContributionPageData with _$RouteContributionPageData {
  const factory RouteContributionPageData({
    @JsonKey(name: 'content') required List<RouteContribution> contributions,
    @JsonKey(name: 'pageIndex') required int pageIndex,
    @JsonKey(name: 'totalPages') required int totalPages,
    @JsonKey(name: 'totalElements') required int totalElements,
  }) = _RouteContributionPageData;

  factory RouteContributionPageData.fromJson(Map<String, dynamic> json) {
    final rawPage = json['page'];
    final page = rawPage is Map ? Map<String, dynamic>.from(rawPage) : json;
    final contentLength = json['content'] is List
        ? (json['content'] as List).length
        : 1;
    final pageSize =
        _intFromJson(page['size']) ??
        _intFromJson(json['size']) ??
        contentLength;

    return RouteContributionPageData.fromResponse(
      json,
      requestedPage: _intFromJson(page['number']) ?? 0,
      pageSize: pageSize == 0 ? 1 : pageSize,
    );
  }

  static RouteContributionPageData fromResponse(
    Map<String, dynamic> json, {
    required int requestedPage,
    required int pageSize,
  }) {
    final rawPage = json['page'];
    final page = rawPage is Map ? Map<String, dynamic>.from(rawPage) : json;
    final totalElements =
        _intFromJson(page['totalElements']) ??
        (json['content'] is List ? (json['content'] as List).length : 0);
    final totalPages =
        _intFromJson(page['totalPages']) ??
        (totalElements == 0 ? 0 : (totalElements / pageSize).ceil());

    final content = json['content'];
    if (content is! List) {
      throw const FormatException('Expected a list in contributions page content.');
    }
    return RouteContributionPageData(
      contributions: content
          .map((item) => RouteContribution.fromJson(
                Map<String, dynamic>.from(item as Map),
              ))
          .toList(),
      pageIndex: _intFromJson(page['number']) ?? requestedPage,
      totalPages: totalPages,
      totalElements: totalElements,
    );
  }
}

String _usernameFromJson(Object? value) {
  if (value == null) {
    return '—';
  }
  if (value is! String) {
    throw const FormatException('Contribution username must be a string.');
  }
  final username = value.trim();
  return username.isEmpty ? '—' : username;
}

String? _trimmedStringFromJson(Object? value) {
  if (value == null) {
    return null;
  }
  if (value is! String) {
    throw const FormatException('Contribution text fields must be strings.');
  }
  return value.trim();
}

int? _intFromJson(Object? value) => value is num ? value.toInt() : null;

String _idFromJson(Object? value) {
  if (value is String && value.isNotEmpty) {
    return value;
  }
  if (value is num) {
    return value.toString();
  }
  throw const FormatException('Invalid route contribution id.');
}
