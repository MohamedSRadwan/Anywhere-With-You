import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';

final class RouteGeometryModel {
  const RouteGeometryModel({required this.id, required this.points});

  final int id;
  final List<GeoPoint> points;

  static List<RouteGeometryModel> listFromGeoJson(
    Map<String, dynamic> geoJson,
  ) {
    if (geoJson['type'] != 'FeatureCollection' ||
        geoJson['features'] is! List) {
      throw const FormatException('Object must be a GeoJSON FeatureCollection');
    }

    return [
      for (final feature in geoJson['features'] as List) _fromFeature(feature),
    ];
  }

  static RouteGeometryModel _fromFeature(Object? feature) {
    if (feature is! Map<String, dynamic> || feature['type'] != 'Feature') {
      throw const FormatException('Route must be a GeoJSON Feature');
    }

    final id = feature['id'];
    final geometry = feature['geometry'];
    if (id is! num ||
        geometry is! Map<String, dynamic> ||
        geometry['type'] != 'LineString' ||
        geometry['coordinates'] is! List) {
      throw const FormatException('Route must have an id and LineString');
    }

    final coordinates = geometry['coordinates'] as List;
    if (coordinates.length < 2) {
      throw const FormatException('Route LineString needs at least two points');
    }

    return RouteGeometryModel(
      id: id.toInt(),
      points: [for (final coordinate in coordinates) _toGeoPoint(coordinate)],
    );
  }

  static GeoPoint _toGeoPoint(Object? coordinate) {
    if (coordinate is! List ||
        coordinate.length < 2 ||
        coordinate[0] is! num ||
        coordinate[1] is! num) {
      throw const FormatException('A coordinate must be [longitude, latitude]');
    }

    return GeoPoint(
      latitude: (coordinate[1] as num).toDouble(),
      longitude: (coordinate[0] as num).toDouble(),
    );
  }

  RouteGeometry toEntity() => RouteGeometry(id: id, points: points);
}
