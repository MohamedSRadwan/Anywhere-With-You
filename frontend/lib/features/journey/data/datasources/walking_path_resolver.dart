import 'package:dio/dio.dart';
import 'package:latlong2/latlong.dart';

/// Resolves straight-line walking segments into road-snapped pedestrian paths
/// via OSRM's `routed-foot` service, with in-memory caching and silent fallback.
class WalkingPathResolver {
  WalkingPathResolver({Dio? dio})
    : _dio =
          dio ??
          Dio(
            BaseOptions(
              connectTimeout: const Duration(seconds: 3),
              receiveTimeout: const Duration(seconds: 3),
            ),
          );

  static const double _minSnapDistanceMeters = 40;
  static const _distance = Distance();

  final Dio _dio;
  final Map<String, List<LatLng>> _cache = {};

  Future<List<LatLng>> resolve(LatLng from, LatLng to) async {
    if (_distance.as(LengthUnit.Meter, from, to) < _minSnapDistanceMeters) {
      return [from, to];
    }

    final key = _cacheKey(from, to);
    final cached = _cache[key];
    if (cached != null) {
      return cached;
    }

    final url =
        'https://routing.openstreetmap.de/routed-foot/route/v1/foot/'
        '${from.longitude},${from.latitude};${to.longitude},${to.latitude}'
        '?overview=full&geometries=geojson';

    try {
      final response = await _dio.get<dynamic>(
        url,
        options: Options(
          sendTimeout: const Duration(seconds: 3),
          receiveTimeout: const Duration(seconds: 3),
        ),
      );
      final parsed = _extractCoordinates(response.data);
      if (parsed.length >= 2) {
        final result = List<LatLng>.unmodifiable(parsed);
        _cache[key] = result;
        return result;
      }
    } catch (_) {
      // Silent fallback to the straight-line segment.
    }

    return [from, to];
  }

  String _cacheKey(LatLng from, LatLng to) =>
      '${from.latitude.toStringAsFixed(5)},${from.longitude.toStringAsFixed(5)}|'
      '${to.latitude.toStringAsFixed(5)},${to.longitude.toStringAsFixed(5)}';

  List<LatLng> _extractCoordinates(dynamic data) {
    if (data is! Map) return const [];
    final routes = data['routes'];
    if (routes is! List || routes.isEmpty) return const [];
    final firstRoute = routes.first;
    if (firstRoute is! Map) return const [];
    final geometry = firstRoute['geometry'];
    if (geometry is! Map) return const [];
    final coords = geometry['coordinates'];
    if (coords is! List) return const [];

    final points = <LatLng>[];
    for (final item in coords) {
      if (item is List && item.length >= 2) {
        final lon = item[0];
        final lat = item[1];
        if (lon is num && lat is num) {
          points.add(LatLng(lat.toDouble(), lon.toDouble()));
        }
      }
    }
    return points;
  }
}
