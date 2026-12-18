import 'package:flutter_test/flutter_test.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

void main() {
  test('deserializes contribution payloads and normalizes display fields', () {
    final contribution = RouteContribution.fromJson({
      'id': 42,
      'username': '  Alex  ',
      'titleEn': '  Downtown route  ',
      'titleAr': ' وسط البلد ',
      'type': 'ROUTE',
      'status': 'UNDER_REVIEW',
      'createdAt': '2026-12-15T10:00:00Z',
      'path': [
        {'lat': 31.2, 'lon': 29.9},
        {'lat': 31.25, 'lng': 29.95},
      ],
    });

    expect(contribution.id, '42');
    expect(contribution.username, 'Alex');
    expect(contribution.titleEn, 'Downtown route');
    expect(contribution.titleAr, 'وسط البلد');
    expect(contribution.status, RouteContributionStatus.underReview);
    expect(contribution.localizedTitle('ar'), 'وسط البلد');
    expect(contribution.path, const [
      GeoPoint(latitude: 31.2, longitude: 29.9),
      GeoPoint(latitude: 31.25, longitude: 29.95),
    ]);
  });

  test('parses the optional reviewer gesture payload', () {
    final contribution = RouteContribution.fromJson({
      'id': 42,
      'username': 'Alex',
      'status': 'UNDER_REVIEW',
      'createdAt': '2026-12-15T10:00:00Z',
      'gesture': {
        'id': 87,
        'url': 'https://example.test/gesture.png',
        'contentType': 'image/png',
        'sizeBytes': 2048,
      },
    });

    expect(contribution.gesture?.id, 87);
    expect(contribution.gesture?.url, 'https://example.test/gesture.png');
    expect(contribution.gesture?.contentType, 'image/png');
    expect(contribution.gesture?.sizeBytes, 2048);
  });

  test(
    'defaults missing optional API values while rejecting malformed ids',
    () {
      final contribution = RouteContribution.fromJson({
        'id': '7',
        'createdAt': '2026-12-15T10:00:00Z',
      });

      expect(contribution.username, '—');
      expect(contribution.type, 'ROUTE');
      expect(contribution.status, RouteContributionStatus.underReview);
      expect(contribution.path, isEmpty);

      expect(
        () => RouteContribution.fromJson({
          'id': null,
          'createdAt': '2026-12-15T10:00:00Z',
        }),
        throwsA(isA<CheckedFromJsonException>()),
      );

      expect(
        () => RouteContribution.fromJson({
          'id': '7',
          'createdAt': '2026-12-15T10:00:00Z',
          'path': [
            {'lat': 'invalid', 'lon': 29.9},
          ],
        }),
        throwsA(isA<CheckedFromJsonException>()),
      );
    },
  );

  test('deserializes Spring page metadata from its nested page object', () {
    final page = RouteContributionPageData.fromJson({
      'content': [
        {
          'id': '7',
          'username': 'Alex',
          'status': 'UNDER_REVIEW',
          'createdAt': '2026-12-15T10:00:00Z',
        },
      ],
      'page': {'number': 2, 'totalPages': 5, 'totalElements': 41},
    });

    expect(page.contributions, hasLength(1));
    expect(page.pageIndex, 2);
    expect(page.totalPages, 5);
    expect(page.totalElements, 41);
  });
}
