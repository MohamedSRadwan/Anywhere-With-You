import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/home/domain/entities/road.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/roads_providers.dart';
import 'package:latlong2/latlong.dart';

class RoadsLayer extends ConsumerWidget {
  const RoadsLayer({super.key});

  static const strokeWidths = <RoadType, double>{
    RoadType.motorway: 5.5,
    RoadType.trunk: 5.0,
    RoadType.primary: 4.5,
    RoadType.secondary: 3.8,
    RoadType.tertiary: 3.2,
    RoadType.unclassified: 2.6,
    RoadType.residential: 2.4,
    RoadType.service: 1.8,
    RoadType.pedestrian: 1.4,
    RoadType.other: 1.2,
  };

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final roads = ref.watch(
      visibleRoadsProvider.select((state) => state.roads),
    );

    final sortedRoads = [...roads]
      ..sort(
        (first, second) =>
            second.type.importance.compareTo(first.type.importance),
      );

    final colorScheme = Theme.of(context).colorScheme;

    return PolylineLayer(
      polylines: [
        for (final road in sortedRoads)
          Polyline(
            points: road.points
                .map((point) => LatLng(point.latitude, point.longitude))
                .toList(),
            color: colorScheme.primary,
            strokeWidth: strokeWidths[road.type] ?? 1.2,
          ),
      ],
    );
  }
}
