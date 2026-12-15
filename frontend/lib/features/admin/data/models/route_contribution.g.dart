// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'route_contribution.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

_RouteContribution _$RouteContributionFromJson(Map<String, dynamic> json) =>
    $checkedCreate('_RouteContribution', json, ($checkedConvert) {
      $checkKeys(
        json,
        allowedKeys: const [
          'id',
          'username',
          'type',
          'status',
          'createdAt',
          'titleEn',
          'titleAr',
          'rejectionReason',
        ],
      );
      final val = _RouteContribution(
        id: $checkedConvert('id', (v) => _idFromJson(v)),
        username: $checkedConvert(
          'username',
          (v) => v == null ? '—' : _usernameFromJson(v),
        ),
        type: $checkedConvert('type', (v) => v as String? ?? 'ROUTE'),
        status: $checkedConvert(
          'status',
          (v) =>
              $enumDecodeNullable(
                _$RouteContributionStatusEnumMap,
                v,
                unknownValue: RouteContributionStatus.underReview,
              ) ??
              RouteContributionStatus.underReview,
        ),
        createdAt: $checkedConvert(
          'createdAt',
          (v) => DateTime.parse(v as String),
        ),
        titleEn: $checkedConvert('titleEn', (v) => _trimmedStringFromJson(v)),
        titleAr: $checkedConvert('titleAr', (v) => _trimmedStringFromJson(v)),
        rejectionReason: $checkedConvert(
          'rejectionReason',
          (v) => _trimmedStringFromJson(v),
        ),
      );
      return val;
    });

Map<String, dynamic> _$RouteContributionToJson(_RouteContribution instance) =>
    <String, dynamic>{
      'id': instance.id,
      'username': instance.username,
      'type': instance.type,
      'status': _$RouteContributionStatusEnumMap[instance.status]!,
      'createdAt': instance.createdAt.toIso8601String(),
      'titleEn': ?instance.titleEn,
      'titleAr': ?instance.titleAr,
      'rejectionReason': ?instance.rejectionReason,
    };

const _$RouteContributionStatusEnumMap = {
  RouteContributionStatus.underReview: 'UNDER_REVIEW',
  RouteContributionStatus.approved: 'APPROVED',
  RouteContributionStatus.rejected: 'REJECTED',
};

_RouteContributionPageData _$RouteContributionPageDataFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('_RouteContributionPageData', json, ($checkedConvert) {
  $checkKeys(
    json,
    allowedKeys: const ['content', 'pageIndex', 'totalPages', 'totalElements'],
  );
  final val = _RouteContributionPageData(
    contributions: $checkedConvert(
      'content',
      (v) => (v as List<dynamic>)
          .map((e) => RouteContribution.fromJson(e as Map<String, dynamic>))
          .toList(),
    ),
    pageIndex: $checkedConvert('pageIndex', (v) => (v as num).toInt()),
    totalPages: $checkedConvert('totalPages', (v) => (v as num).toInt()),
    totalElements: $checkedConvert('totalElements', (v) => (v as num).toInt()),
  );
  return val;
}, fieldKeyMap: const {'contributions': 'content'});

Map<String, dynamic> _$RouteContributionPageDataToJson(
  _RouteContributionPageData instance,
) => <String, dynamic>{
  'content': instance.contributions.map((e) => e.toJson()).toList(),
  'pageIndex': instance.pageIndex,
  'totalPages': instance.totalPages,
  'totalElements': instance.totalElements,
};
