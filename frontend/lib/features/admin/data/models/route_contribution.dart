import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:freezed_annotation/freezed_annotation.dart';
import 'package:anywhere_with_you/features/gesture/data/models/gesture.dart';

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
    @JsonKey(name: 'path', fromJson: _pathFromJson, toJson: _pathToJson)
    @Default(<GeoPoint>[])
    List<GeoPoint> path,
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
    final rawContent = json['content'];
    if (rawContent is! List) {
      throw const FormatException('Contribution page content must be a list.');
    }
    final contributions = [
      for (final item in rawContent)
        if (item is Map)
          RouteContribution.fromJson(Map<String, dynamic>.from(item))
        else
          throw const FormatException('Contribution item must be an object.'),
    ];
    final totalElements =
        _intFromJson(page['totalElements']) ?? contributions.length;
    final totalPages =
        _intFromJson(page['totalPages']) ??
        (totalElements == 0 ? 0 : (totalElements / pageSize).ceil());

    return RouteContributionPageData(
      contributions: List.unmodifiable(contributions),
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

List<GeoPoint> _pathFromJson(Object? value) {
  if (value == null) {
    return const [];
  }
  if (value is! List) {
    throw const FormatException('Contribution path must be a list.');
  }
  final points = <GeoPoint>[];
  for (final item in value) {
    if (item is! Map) {
      throw const FormatException('Contribution path point must be an object.');
    }
    final lat = item['lat'];
    final lon = item['lon'] ?? item['lng'];
    if (lat is! num || lon is! num) {
      throw const FormatException(
        'Contribution path point must have numeric lat and lon.',
      );
    }
    points.add(GeoPoint(latitude: lat.toDouble(), longitude: lon.toDouble()));
  }
  return List.unmodifiable(points);
}

List<Map<String, double>> _pathToJson(List<GeoPoint> points) {
  return [
    for (final point in points)
      {'lat': point.latitude, 'lon': point.longitude},
  ];
}
