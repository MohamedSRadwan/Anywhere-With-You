import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

/// Where the rider is and where they want to go. Used as the provider key, so it
/// needs value equality.
final class JourneyQuery {
  const JourneyQuery({required this.origin, required this.destination});

  final GeoPoint origin;
  final GeoPoint destination;

  @override
  bool operator ==(Object other) =>
      other is JourneyQuery &&
      other.origin == origin &&
      other.destination == destination;

  @override
  int get hashCode => Object.hash(origin, destination);
}
