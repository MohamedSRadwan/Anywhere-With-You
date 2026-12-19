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
          'path',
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
        path: $checkedConvert(
          'path',
          (v) => v == null ? const <GeoPoint>[] : _pathFromJson(v),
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
      'path': _pathToJson(instance.path),
    };

const _$RouteContributionStatusEnumMap = {
  RouteContributionStatus.underReview: 'UNDER_REVIEW',
  RouteContributionStatus.approved: 'APPROVED',
  RouteContributionStatus.rejected: 'REJECTED',
};
