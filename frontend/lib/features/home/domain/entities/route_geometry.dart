import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

final class RouteGeometry {
  const RouteGeometry({required this.id, required this.points});

  final int id;
  final List<GeoPoint> points;
}
