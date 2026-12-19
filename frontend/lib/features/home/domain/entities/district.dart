import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'district.freezed.dart';
part 'district.g.dart';

@freezed
abstract class District with _$District {
  const District._();

  const factory District({
    @JsonKey(fromJson: _districtIdFromJson) required int id,
    required String code,
    @JsonKey(name: 'nameEn') required String nameEn,
    @JsonKey(name: 'nameAr') required String nameAr,
    @JsonKey(fromJson: _districtPointFromJson, toJson: _districtPointToJson)
    required GeoPoint point,
  }) = _District;

  factory District.fromJson(Map<String, dynamic> json) =>
      _$DistrictFromJson(json);

  String localizedName(String languageCode) {
    if (languageCode == 'ar' && nameAr.trim().isNotEmpty) {
      return nameAr;
    }
    return nameEn;
  }
}

GeoPoint _districtPointFromJson(Object? value) {
  if (value is! Map || value['x'] is! num || value['y'] is! num) {
    throw const FormatException('Invalid district point.');
  }

  final longitude = (value['x'] as num).toDouble();
  final latitude = (value['y'] as num).toDouble();
  if (!longitude.isFinite ||
      longitude < -180 ||
      longitude > 180 ||
      !latitude.isFinite ||
      latitude < -90 ||
      latitude > 90) {
    throw const FormatException('Invalid district point coordinates.');
  }

  return GeoPoint(latitude: latitude, longitude: longitude);
}

Map<String, double> _districtPointToJson(GeoPoint point) => {
  'x': point.longitude,
  'y': point.latitude,
};

int _districtIdFromJson(Object? value) {
  if (value is num) {
    return value.toInt();
  }
  throw const FormatException('Invalid district JSON.');
}
