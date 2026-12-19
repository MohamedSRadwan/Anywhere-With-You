import 'dart:math' as math;

import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

const _earthRadiusMeters = 6371008.8;

double _radians(double degrees) => degrees * math.pi / 180;

/// Great-circle distance in meters (haversine).
double distanceMeters(GeoPoint a, GeoPoint b) {
  final latitudeA = _radians(a.latitude);
  final latitudeB = _radians(b.latitude);
  final sinHalfLatitude = math.sin((latitudeB - latitudeA) / 2);
  final sinHalfLongitude = math.sin(_radians(b.longitude - a.longitude) / 2);

  final h =
      sinHalfLatitude * sinHalfLatitude +
      math.cos(latitudeA) *
          math.cos(latitudeB) *
          sinHalfLongitude *
          sinHalfLongitude;

  return 2 * _earthRadiusMeters * math.asin(math.min(1.0, math.sqrt(h)));
}

double pathLengthMeters(List<GeoPoint> path) {
  var total = 0.0;
  for (var i = 0; i + 1 < path.length; i++) {
    total += distanceMeters(path[i], path[i + 1]);
  }
  return total;
}

/// Where a point lands on a path.
final class PathProjection {
  const PathProjection({
    required this.distanceFromPath,
    required this.alongPath,
  });

  /// Meters from the point to the nearest spot on the path.
  final double distanceFromPath;

  /// Meters from the start of the path to that nearest spot, along the path.
  final double alongPath;
}

/// Finds the spot on [path] nearest to [point]. Each segment is treated as flat,
/// which is accurate to well under a meter at city scale.
PathProjection projectOnPath(List<GeoPoint> path, GeoPoint point) {
  if (path.length < 2) {
    final distance = path.isEmpty
        ? double.infinity
        : distanceMeters(point, path.first);
    return PathProjection(distanceFromPath: distance, alongPath: 0);
  }

  var bestDistance = double.infinity;
  var bestAlong = 0.0;
  var walked = 0.0;

  for (var i = 0; i + 1 < path.length; i++) {
    final a = path[i];
    final b = path[i + 1];
    final segmentLength = distanceMeters(a, b);
    final fraction = _segmentFraction(a, b, point);

    final nearest = GeoPoint(
      latitude: a.latitude + (b.latitude - a.latitude) * fraction,
      longitude: a.longitude + (b.longitude - a.longitude) * fraction,
    );
    final distance = distanceMeters(point, nearest);

    if (distance < bestDistance) {
      bestDistance = distance;
      bestAlong = walked + segmentLength * fraction;
    }

    walked += segmentLength;
  }

  return PathProjection(distanceFromPath: bestDistance, alongPath: bestAlong);
}

/// How far along a to b the point p projects, from 0 (at a) to 1 (at b).
double _segmentFraction(GeoPoint a, GeoPoint b, GeoPoint p) {
  final cosLatitude = math.cos(_radians(a.latitude));
  final bx = (b.longitude - a.longitude) * cosLatitude;
  final by = b.latitude - a.latitude;
  final px = (p.longitude - a.longitude) * cosLatitude;
  final py = p.latitude - a.latitude;

  final lengthSquared = bx * bx + by * by;
  if (lengthSquared == 0) {
    return 0;
  }

  final fraction = (px * bx + py * by) / lengthSquared;
  return math.max(0.0, math.min(1.0, fraction));
}
