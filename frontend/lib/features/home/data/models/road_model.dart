import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/road.dart';
import 'package:freezed_annotation/freezed_annotation.dart';

part 'road_model.freezed.dart';

@freezed
class const RoadModel({
  required final int id,
  required final String? nameEn,
  required final String? nameAr,
  required final List<GeoPoint> points,
  required final RoadType type,
}) with _$RoadModel {
  static List<RoadModel> listFromGeoJson(Map<String, dynamic> geoJson) {
    if (geoJson['type'] != 'FeatureCollection') {
      throw const FormatException('Object must be a FeatureCollection');
    }

    final features = geoJson['features'];
    if (features is! List) {
      throw const FormatException('Missing "features" array property');
    }

    final models = [for (final feature in features) _fromFeature(feature)];

    return models;
  }

  static RoadModel _fromFeature(Object? feature) {
    if (feature is! Map<String, dynamic>) {
      throw const FormatException('Feature must be an object');
    }

    if (feature['type'] != 'Feature') {
      throw const FormatException('Object must be a Feature');
    }

    final id = feature['id'];
    if (id is! num) {
      throw const FormatException('Feature is missing a "id" number property');
    }

    final geometry = feature['geometry'];
    if (geometry is! Map<String, dynamic>) {
      throw const FormatException('Missing "geometry" object property');
    }

    if (geometry['type'] != 'LineString') {
      throw const FormatException('Geometry must be a LineString');
    }

    final coordinates = geometry['coordinates'];
    if (coordinates is! List) {
      throw const FormatException(
        'Geometry is missing "coordinates" array property',
      );
    }

    final properties = feature['properties'];
    if (properties is! Map<String, dynamic>) {
      throw const FormatException('Missing "properties" object property');
    }

    final nameEn = properties['nameEn'];
    if (nameEn is! String?) {
      throw const FormatException('English name must be a string');
    }

    final nameAr = properties['nameAr'];
    if (nameAr is! String?) {
      throw const FormatException('Arabic name must be a string');
    }

    final type = properties['type'];
    if (type is! String?) {
      throw const FormatException('Type must be a string');
    }

    return RoadModel(
      id: id.toInt(),
      nameEn: nameEn,
      nameAr: nameAr,
      type: _toRoadType(type),
      points: [for (final coordinate in coordinates) _toGeoPoint(coordinate)],
    );
  }

  static RoadType _toRoadType(String? type) {
    if (type == null) {
      return RoadType.unclassified;
    }

    return RoadType.values.firstWhere(
      (type_) => type_.name == type.toLowerCase(),
      orElse: () => RoadType.other,
    );
  }

  static GeoPoint _toGeoPoint(Object? coordinate) {
    if (coordinate is! List || coordinate.length < 2) {
      throw const FormatException('A coordinate must be [longitude, latitude]');
    }

    final longitude = coordinate[0];
    final latitude = coordinate[1];
    if (longitude is! num || latitude is! num) {
      throw const FormatException('Coordinates must be numbers');
    }

    return GeoPoint(
      latitude: latitude.toDouble(),
      longitude: longitude.toDouble(),
    );
  }

  Road toEntity() =>
      Road(id: id, nameEn: nameEn, nameAr: nameAr, type: type, points: points);
}
