import 'package:anywhere_with_you/features/journey/data/models/journey_json.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/gesture/data/models/gesture.dart';
import 'package:flutter_test/flutter_test.dart';

Map<String, dynamic> _ride(Map<String, dynamic> extra) => {
  'type': 'RIDE',
  'revisionId': 10,
  'titleEn': 'Raml - Victoria',
  'titleAr': null,
  'vehicleType': 'MICROBUS',
  'board': {'lat': 31.2, 'lon': 29.9},
  'alight': {'lat': 31.22, 'lon': 29.95},
  'waitMinutes': 5.0,
  'minutes': 20.0,
  'fare': 7.5,
  'geometry': [
    {'lat': 31.2, 'lon': 29.9},
    {'lat': 31.22, 'lon': 29.95},
  ],
  ...extra,
};

RideLeg _parseRide(Map<String, dynamic> ride) {
  final journeys = parseJourneys([
    {
      'legs': [ride],
      'totalMinutes': 25.0,
      'totalFare': 7.5,
    },
  ]);
  return journeys.single.legs.single as RideLeg;
}

void main() {
  test('reads the gesture DTO and both landmarks', () {
    final ride = _parseRide(
      _ride({
        'gesture': {
          'id': 42,
          'url': 'https://example.test/gesture.jpg',
          'contentType': 'image/jpeg',
          'sizeBytes': 100,
        },
        'boardLandmark': {
          'nameEn': 'Corniche',
          'nameAr': 'الكورنيش',
          'distanceMeters': 4.5,
        },
        'alightLandmark': {
          'nameEn': null,
          'nameAr': 'شارع',
          'distanceMeters': 9.0,
        },
      }),
    );

    expect(ride.gesture, isA<Gesture>());
    expect(ride.gesture!.id, 42);
    expect(ride.gesture!.url, 'https://example.test/gesture.jpg');
    expect(ride.boardLandmark!.nameEn, 'Corniche');
    expect(ride.boardLandmark!.nameAr, 'الكورنيش');
    expect(ride.boardLandmark!.distanceMeters, 4.5);
    expect(ride.alightLandmark!.nameEn, isNull);
    expect(ride.alightLandmark!.nameAr, 'شارع');
  });

  test('nulls mean there is none', () {
    final ride = _parseRide(
      _ride({
        'gesture': null,
        'boardLandmark': null,
        'alightLandmark': null,
      }),
    );

    expect(ride.gesture, isNull);
    expect(ride.boardLandmark, isNull);
    expect(ride.alightLandmark, isNull);
  });

  test('an older backend that sends none of the fields still parses', () {
    final ride = _parseRide(_ride({}));

    expect(ride.gesture, isNull);
    expect(ride.boardLandmark, isNull);
    expect(ride.alightLandmark, isNull);
    expect(ride.fare, 7.5);
  });

  test('a landmark without a distance is a format error', () {
    expect(
      () => _parseRide(
        _ride({
          'boardLandmark': {'nameEn': 'Corniche', 'nameAr': null},
        }),
      ),
      throwsFormatException,
    );
  });
}
