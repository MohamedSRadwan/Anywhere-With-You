// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'district.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

_District _$DistrictFromJson(Map<String, dynamic> json) =>
    $checkedCreate('_District', json, ($checkedConvert) {
      $checkKeys(
        json,
        allowedKeys: const [
          'id',
          'code',
          'nameEn',
          'nameAr',
          'latitude',
          'longitude',
        ],
      );
      final val = _District(
        id: $checkedConvert('id', (v) => _districtIdFromJson(v)),
        code: $checkedConvert('code', (v) => v as String),
        nameEn: $checkedConvert('nameEn', (v) => v as String),
        nameAr: $checkedConvert('nameAr', (v) => v as String),
        latitude: $checkedConvert('latitude', (v) => (v as num).toDouble()),
        longitude: $checkedConvert('longitude', (v) => (v as num).toDouble()),
      );
      return val;
    });

Map<String, dynamic> _$DistrictToJson(_District instance) => <String, dynamic>{
  'id': instance.id,
  'code': instance.code,
  'nameEn': instance.nameEn,
  'nameAr': instance.nameAr,
  'latitude': instance.latitude,
  'longitude': instance.longitude,
};
