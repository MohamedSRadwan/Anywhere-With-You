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
    required double latitude,
    required double longitude,
  }) = _District;

  factory District.fromJson(Map<String, dynamic> json) =>
      _$DistrictFromJson(json);

  GeoPoint get point => GeoPoint(latitude: latitude, longitude: longitude);

  String localizedName(String languageCode) {
    if (languageCode == 'ar' && nameAr.trim().isNotEmpty) {
      return nameAr;
    }
    return nameEn;
  }
}

int _districtIdFromJson(Object? value) {
  if (value is num) {
    return value.toInt();
  }
  throw const FormatException('Invalid district JSON.');
}
