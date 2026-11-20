import 'package:flutter/material.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/features/home/presentation/providers/roads_providers.dart';
import 'package:latlong2/latlong.dart';

class RoadsLayer extends ConsumerWidget {
  const RoadsLayer({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final roads = ref.watch(
      visibleRoadsProvider.select((state) => state.roads),
    );

    final colorScheme = Theme.of(context).colorScheme;

    return PolylineLayer(
      polylines: [
        for (final road in roads)
          Polyline(
            points: road.points
                .map((point) => LatLng(point.latitude, point.longitude))
                .toList(),
            color: colorScheme.primary,
            strokeWidth: 2,
          ),
      ],
    );
  }
}
