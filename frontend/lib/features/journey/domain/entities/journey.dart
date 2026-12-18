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

/// A known place near a boarding or alighting point, such as a mosque or a school.
/// Names come in both languages and either may be missing (never both).
final class Landmark {
  const Landmark({
    required this.nameEn,
    required this.nameAr,
    required this.distanceMeters,
    this.category,
  });

  final String? nameEn;
  final String? nameAr;

  /// The kind of place, as the backend names it (for example `MOSQUE`), or null.
  final String? category;

  /// How far the place is from the point it labels.
  final double distanceMeters;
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
    this.gestureAssetId,
    this.boardLandmark,
    this.alightLandmark,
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

  /// The picture of the hand signal for this vehicle, or null when there is none.
  final int? gestureAssetId;

  /// A named place near where to board / get off, or null when none is close.
  final Landmark? boardLandmark;
  final Landmark? alightLandmark;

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
