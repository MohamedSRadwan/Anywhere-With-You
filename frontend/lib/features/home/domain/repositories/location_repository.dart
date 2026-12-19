import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

abstract interface class LocationRepository {
  Future<GeoPoint> getCurrentLocation();
}
