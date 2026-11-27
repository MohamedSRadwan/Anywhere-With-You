import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';

/// Payload submitted when suggesting a fare update.
class FareChangeDraft {
  const FareChangeDraft({
    required this.routeOrRoadName,
    required this.vehicleType,
    required this.newFareEgp,
    this.note,
  });

  final String routeOrRoadName;
  final VehicleType vehicleType;
  final double newFareEgp;
  final String? note;
}
