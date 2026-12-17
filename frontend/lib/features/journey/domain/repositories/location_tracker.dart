import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

/// A live stream of the device position. Errors are emitted as LocationFailure.
abstract interface class LocationTracker {
  Stream<GeoPoint> watch();
}
