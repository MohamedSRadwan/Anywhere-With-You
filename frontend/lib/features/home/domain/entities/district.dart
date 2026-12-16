import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

/// A selectable city district returned by `GET /districts` (SCRUM-84).
class District {
  const District({
    required this.id,
    required this.code,
    required this.nameEn,
    required this.nameAr,
    required this.latitude,
    required this.longitude,
  });

  final int id;
  final String code;
  final String nameEn;
  final String nameAr;
  final double latitude;
  final double longitude;

  GeoPoint get point => GeoPoint(latitude: latitude, longitude: longitude);

  String localizedName(String languageCode) {
    if (languageCode == 'ar' && nameAr.trim().isNotEmpty) {
      return nameAr;
    }
    return nameEn;
  }

  factory District.fromJson(Map<String, dynamic> json) {
    final id = json['id'];
    final code = json['code'];
    final nameEn = json['nameEn'];
    final nameAr = json['nameAr'];
    final lat = json['latitude'];
    final lon = json['longitude'];

    if (id is! num ||
        code is! String ||
        nameEn is! String ||
        nameAr is! String ||
        lat is! num ||
        lon is! num) {
      throw const FormatException('Invalid district JSON.');
    }

    return District(
      id: id.toInt(),
      code: code,
      nameEn: nameEn,
      nameAr: nameAr,
      latitude: lat.toDouble(),
      longitude: lon.toDouble(),
    );
  }
}
