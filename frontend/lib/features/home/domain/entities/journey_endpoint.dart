import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

/// How the rider chose an origin or destination point (SCRUM-81/82/83).
enum EndpointSource { gps, mapTap, district }

/// A chosen origin or destination shown to the rider before searching (SCRUM-85).
class JourneyEndpoint {
  const JourneyEndpoint({
    required this.point,
    required this.label,
    required this.source,
  });

  final GeoPoint point;
  final String label;
  final EndpointSource source;
}
