import 'dart:async';

import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/errors/location_failure.dart';
import 'package:anywhere_with_you/features/journey/domain/repositories/location_tracker.dart';
import 'package:geolocator/geolocator.dart';

/// Streams the device position while a journey is being followed.
///
/// The permission checks mirror LocationRepositoryImpl, so the same
/// LocationFailure types come out. They could be shared later.
final class LocationTrackerImpl implements LocationTracker {
  const LocationTrackerImpl();

  static const _settings = LocationSettings(
    accuracy: LocationAccuracy.high,
    distanceFilter: 5,
  );

  @override
  Stream<GeoPoint> watch() async* {
    await _ensureAccess();

    yield* Geolocator.getPositionStream(locationSettings: _settings).map(
      (position) =>
          GeoPoint(latitude: position.latitude, longitude: position.longitude),
    );
  }

  Future<void> _ensureAccess() async {
    if (!await Geolocator.isLocationServiceEnabled()) {
      throw const LocationServicesDisabled();
    }

    var permission = await Geolocator.checkPermission();
    if (permission == LocationPermission.denied) {
      permission = await Geolocator.requestPermission();
    }

    switch (permission) {
      case LocationPermission.denied:
        throw const LocationPermissionDenied();
      case LocationPermission.deniedForever:
        throw const LocationPermissionDeniedForever();
      case LocationPermission.whileInUse:
      case LocationPermission.always:
      case LocationPermission.unableToDetermine:
        break;
    }
  }
}

/// Maps anything a position stream can throw to a LocationFailure.
LocationFailure toLocationFailure(Object error, StackTrace stackTrace) {
  return switch (error) {
    final LocationFailure failure => failure,
    TimeoutException() => const LocationTimeout(),
    LocationServiceDisabledException() => const LocationServicesDisabled(),
    PermissionDeniedException() => const LocationPermissionDenied(),
    _ => LocationUnavailable(cause: error, stackTrace: stackTrace),
  };
}
