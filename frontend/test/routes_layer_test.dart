import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/route_geometry.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/route_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/routes_layer.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:latlong2/latlong.dart';

void main() {
  testWidgets('draws backend route points as a map polyline', (tester) async {
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          visibleRoutesProvider.overrideWithValue([
            const RouteGeometry(
              id: 7,
              points: [
                GeoPoint(latitude: 31.2, longitude: 29.9),
                GeoPoint(latitude: 31.3, longitude: 30.0),
              ],
            ),
          ]),
        ],
        child: MaterialApp(
          home: FlutterMap(
            options: const MapOptions(
              initialCenter: LatLng(31.2, 29.9),
              initialZoom: 14,
            ),
            children: const [RoutesLayer()],
          ),
        ),
      ),
    );

    final layer = tester.widget<PolylineLayer>(find.byType(PolylineLayer));
    expect(layer.polylines.single.points, [
      const LatLng(31.2, 29.9),
      const LatLng(31.3, 30.0),
    ]);
  });
}
