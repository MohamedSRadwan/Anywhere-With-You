import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

/// The vehicle a ride uses. Names come in both languages and may be missing.
final class Vehicle {
  const Vehicle({
    required this.code,
    required this.nameEn,
    required this.nameAr,
    required this.color,
  });

  final String code;
  final String? nameEn;
  final String? nameAr;

  /// Hex color such as `#F4B400`, or null.
  final String? color;
}

/// One step of a journey. The app follows legs in order and never needs to know
/// whether the journey was direct or had transfers.
sealed class JourneyLeg {
  const JourneyLeg({required this.minutes});

  /// Walking time for a [WalkLeg]; time on board for a [RideLeg].
  final double minutes;

  /// The points to draw and to follow for this leg, in travel order.
  List<GeoPoint> get path;

  GeoPoint get start => path.first;

  GeoPoint get end => path.last;
}

final class WalkLeg extends JourneyLeg {
  const WalkLeg({required this.from, required this.to, required super.minutes});

  final GeoPoint from;
  final GeoPoint to;

  @override
  List<GeoPoint> get path => [from, to];
}

final class RideLeg extends JourneyLeg {
  const RideLeg({
    required this.revisionId,
    required this.titleEn,
    required this.titleAr,
    required this.vehicle,
    required this.board,
    required this.alight,
    required this.waitMinutes,
    required super.minutes,
    required this.fare,
    required this.geometry,
    this.gestureImageUrl,
  });

  final int revisionId;
  final String? titleEn;
  final String? titleAr;
  final Vehicle vehicle;
  final GeoPoint board;
  final GeoPoint alight;
  final double waitMinutes;

  /// Null when the route has no known fare.
  final double? fare;

  /// The part of the route between boarding and alighting. May be empty.
  final List<GeoPoint> geometry;

  /// Optional URL of the hand-gesture / stop-sign image from the backend.
  final String? gestureImageUrl;

  @override
  List<GeoPoint> get path => geometry.length >= 2 ? geometry : [board, alight];
}

final class Journey {
  const Journey({
    required this.legs,
    required this.totalMinutes,
    required this.totalFare,
  });

  final List<JourneyLeg> legs;
  final double totalMinutes;

  /// Null when any ride has an unknown fare.
  final double? totalFare;
}
