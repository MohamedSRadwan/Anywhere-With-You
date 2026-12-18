import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';

/// Parses the body of GET /journeys. Any unexpected shape throws a
/// [FormatException], which the repository turns into a SerializationFailure.
List<Journey> parseJourneys(Object? json) {
  if (json is! List) {
    throw const FormatException('Response must be an array of journeys');
  }

  return [for (final item in json) _journey(item)];
}

/// Parses the body of GET /vehicle-types.
List<Vehicle> parseVehicles(Object? json) {
  if (json is! List) {
    throw const FormatException('Response must be an array of vehicle types');
  }

  return [for (final item in json) _vehicle(item)];
}

Vehicle _vehicle(Object? json) {
  final vehicle = _object(json, 'vehicle');
  return Vehicle(
    code: _string(vehicle, 'code'),
    nameEn: _optionalString(vehicle, 'nameEn'),
    nameAr: _optionalString(vehicle, 'nameAr'),
    color: _optionalString(vehicle, 'color'),
  );
}

Journey _journey(Object? json) {
  final map = _object(json, 'journey');

  final legs = map['legs'];
  if (legs is! List) {
    throw const FormatException('Journey is missing a "legs" array');
  }

  return Journey(
    legs: [for (final leg in legs) _leg(leg)],
    totalMinutes: _number(map, 'totalMinutes'),
    totalFare: _optionalNumber(map, 'totalFare'),
  );
}

JourneyLeg _leg(Object? json) {
  final map = _object(json, 'leg');

  return switch (map['type']) {
    'WALK' => WalkLeg(
      from: _point(map['from']),
      to: _point(map['to']),
      minutes: _number(map, 'minutes'),
    ),
    'RIDE' => _ride(map),
    final type => throw FormatException('Unknown leg type: $type'),
  };
}

RideLeg _ride(Map<String, dynamic> map) {
  final vehicle = _object(map['vehicle'], 'vehicle');
  final geometry = map['geometry'];

  return RideLeg(
    revisionId: _number(map, 'revisionId').toInt(),
    titleEn: _optionalString(map, 'titleEn'),
    titleAr: _optionalString(map, 'titleAr'),
    vehicle: Vehicle(
      code: _string(vehicle, 'code'),
      nameEn: _optionalString(vehicle, 'nameEn'),
      nameAr: _optionalString(vehicle, 'nameAr'),
      color: _optionalString(vehicle, 'color'),
    ),
    board: _point(map['board']),
    alight: _point(map['alight']),
    waitMinutes: _number(map, 'waitMinutes'),
    minutes: _number(map, 'minutes'),
    fare: _optionalNumber(map, 'fare'),
    geometry: geometry == null ? const [] : _points(geometry),
    gestureImageUrl:
        _optionalString(map, 'gestureImageUrl') ??
        _optionalString(map, 'imageUrl'),
    // Absent from older backends, so all three are optional.
    gestureAssetId: _optionalNumber(map, 'gestureAssetId')?.toInt(),
    boardLandmark: _optionalLandmark(map, 'boardLandmark'),
    alightLandmark: _optionalLandmark(map, 'alightLandmark'),
  );
}

Landmark? _optionalLandmark(Map<String, dynamic> map, String key) {
  final value = map[key];
  if (value == null) {
    return null;
  }

  final landmark = _object(value, key);
  return Landmark(
    nameEn: _optionalString(landmark, 'nameEn'),
    nameAr: _optionalString(landmark, 'nameAr'),
    category: _optionalString(landmark, 'category'),
    distanceMeters: _number(landmark, 'distanceMeters'),
  );
}

List<GeoPoint> _points(Object geometry) {
  if (geometry is! List) {
    throw const FormatException('"geometry" must be an array');
  }

  return [for (final point in geometry) _point(point)];
}

/// The backend sends points as {"lat": ..., "lon": ...}.
GeoPoint _point(Object? json) {
  final map = _object(json, 'point');

  return GeoPoint(
    latitude: _number(map, 'lat'),
    longitude: _number(map, 'lon'),
  );
}

Map<String, dynamic> _object(Object? json, String what) {
  if (json is! Map<String, dynamic>) {
    throw FormatException('Expected "$what" to be an object');
  }
  return json;
}

double _number(Map<String, dynamic> map, String key) {
  final value = map[key];
  if (value is! num) {
    throw FormatException('Expected "$key" to be a number');
  }
  return value.toDouble();
}

double? _optionalNumber(Map<String, dynamic> map, String key) {
  final value = map[key];
  if (value == null) {
    return null;
  }
  if (value is! num) {
    throw FormatException('Expected "$key" to be a number');
  }
  return value.toDouble();
}

String _string(Map<String, dynamic> map, String key) {
  final value = map[key];
  if (value is! String) {
    throw FormatException('Expected "$key" to be a string');
  }
  return value;
}

String? _optionalString(Map<String, dynamic> map, String key) {
  final value = map[key];
  if (value == null) {
    return null;
  }
  if (value is! String) {
    throw FormatException('Expected "$key" to be a string');
  }
  return value;
}
