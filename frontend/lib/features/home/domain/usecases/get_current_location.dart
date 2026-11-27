import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/location_repository.dart';

class GetCurrentLocation {
  const GetCurrentLocation(this._repository);

  final LocationRepository _repository;

  Future<GeoPoint> call() => _repository.getCurrentLocation();
}
