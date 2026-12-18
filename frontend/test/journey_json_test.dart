import 'package:anywhere_with_you/features/journey/data/models/journey_json.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('parses ride vehicleType enum without presentation fields', () {
    final journeys = parseJourneys([
      {
        'legs': [
          {
            'type': 'RIDE',
            'revisionId': 7,
            'titleEn': 'Route',
            'titleAr': null,
            'vehicleType': 'BUS',
            'board': {'lat': 31.2, 'lon': 29.9},
            'alight': {'lat': 31.3, 'lon': 30.0},
            'waitMinutes': 5,
            'minutes': 10,
            'fare': 4,
            'geometry': [],
            'gesture': {
              'id': 12,
              'url': 'https://example.test/gesture.jpg',
              'contentType': 'image/jpeg',
              'sizeBytes': 1234,
            },
          },
        ],
        'totalMinutes': 15,
        'totalFare': 4,
      },
    ]);

    final ride = journeys.single.legs.single as RideLeg;
    expect(ride.vehicleType, VehicleType.bus);
    expect(ride.vehicleType.api, 'BUS');
    expect(ride.gesture?.url, 'https://example.test/gesture.jpg');
  });

  test('rejects unknown vehicle type values', () {
    expect(
      () => parseJourneys([
        {
          'legs': [
            {
              'type': 'RIDE',
              'revisionId': 7,
              'vehicleType': 'TRAM',
              'board': {'lat': 31.2, 'lon': 29.9},
              'alight': {'lat': 31.3, 'lon': 30.0},
              'waitMinutes': 5,
              'minutes': 10,
            },
          ],
          'totalMinutes': 15,
        },
      ]),
      throwsFormatException,
    );
  });
}
