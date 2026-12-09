import 'dart:math' as math;

import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/services/geo_math.dart';

/// Where the rider is along a journey.
final class JourneyProgress {
  const JourneyProgress({
    required this.legIndex,
    required this.position,
    required this.remainingInLegMeters,
    required this.remainingMinutes,
    required this.isOffRoute,
    required this.hasArrived,
  });

  /// The leg the rider is on now. Equals the number of legs once arrived.
  final int legIndex;
  final GeoPoint position;
  final double remainingInLegMeters;

  /// Rough time left for the whole journey.
  final double remainingMinutes;

  /// Only ever true on a ride, since walking paths are drawn as straight lines.
  final bool isOffRoute;
  final bool hasArrived;
}

/// Turns a position into progress along a journey. Pure Dart, no Flutter.
///
/// A leg is finished when the rider gets within [arrivalRadiusMeters] of its end.
/// Progress only moves forward: pass the previous leg index to keep it that way.
final class JourneyProgressCalculator {
  const JourneyProgressCalculator({
    this.arrivalRadiusMeters = 40,
    this.offRouteMeters = 150,
    this.boardingZoneMeters = 80,
  });

  final double arrivalRadiusMeters;
  final double offRouteMeters;

  /// While the rider is this close to the start of a ride, they still have to wait.
  final double boardingZoneMeters;

  JourneyProgress calculate(
    Journey journey,
    GeoPoint position, {
    int? previousLegIndex,
  }) {
    final legs = journey.legs;
    var index = previousLegIndex ?? _nearestLeg(legs, position);

    while (index < legs.length &&
        distanceMeters(position, legs[index].end) <= arrivalRadiusMeters) {
      index++;
    }

    if (index >= legs.length) {
      return JourneyProgress(
        legIndex: legs.length,
        position: position,
        remainingInLegMeters: 0,
        remainingMinutes: 0,
        isOffRoute: false,
        hasArrived: true,
      );
    }

    var remainingInLeg = 0.0;
    var remainingMinutes = 0.0;
    var isOffRoute = false;

    final leg = legs[index];
    switch (leg) {
      case WalkLeg walk:
        final total = distanceMeters(walk.start, walk.end);
        remainingInLeg = distanceMeters(position, walk.end);
        final fraction = total <= 0
            ? 0.0
            : math.min(1.0, remainingInLeg / total);
        remainingMinutes += walk.minutes * fraction;
      case RideLeg ride:
        final projection = projectOnPath(ride.path, position);
        final total = pathLengthMeters(ride.path);
        remainingInLeg = math.max(0.0, total - projection.alongPath);
        final fraction = total <= 0
            ? 0.0
            : math.min(1.0, remainingInLeg / total);
        remainingMinutes += ride.minutes * fraction;
        if (projection.alongPath < boardingZoneMeters) {
          remainingMinutes += ride.waitMinutes;
        }
        isOffRoute = projection.distanceFromPath > offRouteMeters;
    }

    for (var i = index + 1; i < legs.length; i++) {
      final later = legs[i];
      remainingMinutes += later.minutes;
      if (later is RideLeg) {
        remainingMinutes += later.waitMinutes;
      }
    }

    return JourneyProgress(
      legIndex: index,
      position: position,
      remainingInLegMeters: remainingInLeg,
      remainingMinutes: remainingMinutes,
      isOffRoute: isOffRoute,
      hasArrived: false,
    );
  }

  /// For the first fix: the leg whose path is closest, earliest wins a tie. This
  /// lets someone start following while already on the bus.
  int _nearestLeg(List<JourneyLeg> legs, GeoPoint position) {
    var best = 0;
    var bestDistance = double.infinity;

    for (var i = 0; i < legs.length; i++) {
      final distance = projectOnPath(legs[i].path, position).distanceFromPath;
      if (distance < bestDistance) {
        bestDistance = distance;
        best = i;
      }
    }

    return best;
  }
}
