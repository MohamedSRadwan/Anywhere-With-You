import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';

/// Where the rider is and where they want to go, plus optional filters.
/// Used as the provider key, so it needs value equality.
final class JourneyQuery {
  const JourneyQuery({
    required this.origin,
    required this.destination,
    this.vehicleTypes = const {},
    this.maxFare,
  });

  final GeoPoint origin;
  final GeoPoint destination;

  /// Allowed vehicle codes (empty means no vehicle restriction).
  final Set<String> vehicleTypes;

  /// Maximum total fare in EGP (null means no fare limit).
  final double? maxFare;

  /// True when at least one filter constraint is active.
  bool get hasFilters => vehicleTypes.isNotEmpty || maxFare != null;

  /// Returns a copy with updated filter values; pass [clearMaxFare] to unset [maxFare].
  JourneyQuery withFilters({
    Set<String>? vehicleTypes,
    double? maxFare,
    bool clearMaxFare = false,
  }) => JourneyQuery(
    origin: origin,
    destination: destination,
    vehicleTypes: vehicleTypes ?? this.vehicleTypes,
    maxFare: clearMaxFare ? null : (maxFare ?? this.maxFare),
  );

  @override
  bool operator ==(Object other) {
    if (other is! JourneyQuery) return false;
    if (other.origin != origin ||
        other.destination != destination ||
        other.maxFare != maxFare ||
        other.vehicleTypes.length != vehicleTypes.length) {
      return false;
    }
    return other.vehicleTypes.containsAll(vehicleTypes);
  }

  @override
  int get hashCode {
    final sortedCodes = vehicleTypes.toList()..sort();
    return Object.hash(
      origin,
      destination,
      maxFare,
      Object.hashAll(sortedCodes),
    );
  }
}
