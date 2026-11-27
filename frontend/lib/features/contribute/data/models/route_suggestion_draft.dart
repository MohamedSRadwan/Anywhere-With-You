import 'package:latlong2/latlong.dart';

/// Transit vehicle category for a suggested route.
enum VehicleType {
  microbus,
  minivan,
  bus,
}

/// Payload submitted when suggesting a new transit route.
class RouteSuggestionDraft {
  const RouteSuggestionDraft({
    required this.vehicleType,
    required this.points,
    required this.distanceKm,
    required this.routeName,
    required this.mainRoad,
    required this.fareEgp,
    this.handGestureDescription,
    this.handGestureImagePath,
    this.notes,
  });

  final VehicleType vehicleType;
  final List<LatLng> points;
  final double distanceKm;
  final String routeName;
  final String mainRoad;
  final double fareEgp;
  final String? handGestureDescription;
  final String? handGestureImagePath;
  final String? notes;
}
