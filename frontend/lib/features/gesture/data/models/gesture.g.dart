// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'gesture.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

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
