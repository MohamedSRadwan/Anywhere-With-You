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
          'gesture',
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
        gesture: $checkedConvert(
          'gesture',
          (v) => v == null ? null : Gesture.fromJson(v as Map<String, dynamic>),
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
      'gesture': ?instance.gesture?.toJson(),
    };

const _$RouteContributionStatusEnumMap = {
  RouteContributionStatus.underReview: 'UNDER_REVIEW',
  RouteContributionStatus.approved: 'APPROVED',
  RouteContributionStatus.rejected: 'REJECTED',
};

_Gesture _$GestureFromJson(Map<String, dynamic> json) =>
    $checkedCreate('_Gesture', json, ($checkedConvert) {
      $checkKeys(
        json,
        allowedKeys: const ['id', 'url', 'contentType', 'sizeBytes'],
      );
      final val = _Gesture(
        id: $checkedConvert('id', (v) => (v as num).toInt()),
        url: $checkedConvert('url', (v) => v as String?),
        contentType: $checkedConvert('contentType', (v) => v as String?),
        sizeBytes: $checkedConvert('sizeBytes', (v) => (v as num?)?.toInt()),
      );
      return val;
    });

Map<String, dynamic> _$GestureToJson(_Gesture instance) => <String, dynamic>{
  'id': instance.id,
  'url': ?instance.url,
  'contentType': ?instance.contentType,
  'sizeBytes': ?instance.sizeBytes,
};
