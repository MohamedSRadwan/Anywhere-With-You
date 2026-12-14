import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/features/home/data/models/route_geometry_model.dart';

void main() {
  test('parses GeoJSON coordinates as longitude, latitude pairs', () {
    final routes = RouteGeometryModel.listFromGeoJson({
      'type': 'FeatureCollection',
      'features': [
        {
          'type': 'Feature',
          'id': 42,
          'geometry': {
            'type': 'LineString',
            'coordinates': [
              [29.9, 31.2],
              [30.0, 31.3],
            ],
          },
        },
      ],
    });

    expect(routes.single.id, 42);
    expect(routes.single.points.first.latitude, 31.2);
    expect(routes.single.points.first.longitude, 29.9);
  });

  test('rejects a route without drawable LineString points', () {
    expect(
      () => RouteGeometryModel.listFromGeoJson({
        'type': 'FeatureCollection',
        'features': [
          {
            'type': 'Feature',
            'id': 42,
            'geometry': {'type': 'LineString', 'coordinates': []},
          },
        ],
      }),
      throwsFormatException,
    );
  });
}
