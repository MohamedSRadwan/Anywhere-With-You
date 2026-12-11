import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/route_providers.dart';
import 'package:latlong2/latlong.dart';

class RoutesLayer extends ConsumerWidget {
  const RoutesLayer({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final routes = ref.watch(visibleRoutesProvider);

    return PolylineLayer(
      polylines: [
        for (final route in routes)
          Polyline(
            points: route.points
                .map((point) => LatLng(point.latitude, point.longitude))
                .toList(),
            color: Theme.of(context).colorScheme.tertiary,
            strokeWidth: 5,
          ),
      ],
    );
  }
}
