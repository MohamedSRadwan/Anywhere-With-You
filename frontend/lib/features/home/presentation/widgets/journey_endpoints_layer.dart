import 'package:anywhere_with_you/core/themes/app_theme_colors.dart';
import 'package:anywhere_with_you/core/widgets/app_svg_icon.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';

/// Map marker layer rendering the chosen origin, destination, and any
/// pending tapped map pin before the rider runs a journey search (SCRUM-85).
class JourneyEndpointsLayer extends StatelessWidget {
  const JourneyEndpointsLayer({
    super.key,
    required this.origin,
    required this.destination,
    this.pendingPoint,
  });

  final JourneyEndpoint? origin;
  final JourneyEndpoint? destination;
  final GeoPoint? pendingPoint;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final appColors = theme.extension<AppThemeColors>()!;
    final markers = <Marker>[
      if (origin != null)
        Marker(
          key: const Key('origin-map-marker'),
          point: LatLng(origin!.point.latitude, origin!.point.longitude),
          width: 28,
          height: 28,
          child: Container(
            decoration: BoxDecoration(
              color: theme.colorScheme.surface,
              shape: BoxShape.circle,
              border: Border.all(color: Colors.white, width: 2),
              boxShadow: const [
                BoxShadow(
                  color: Colors.black26,
                  blurRadius: 6,
                  offset: Offset(0, 2),
                ),
              ],
            ),
            alignment: Alignment.center,
            child: AppSvgIcon(
              'assets/icons/origin_dot.svg',
              size: 18,
              color: appColors.secondary,
            ),
          ),
        ),
      if (destination != null)
        Marker(
          key: const Key('destination-map-marker'),
          point: LatLng(
            destination!.point.latitude,
            destination!.point.longitude,
          ),
          width: 34,
          height: 34,
          alignment: Alignment.topCenter,
          child: DecoratedBox(
            decoration: const BoxDecoration(
              boxShadow: [
                BoxShadow(
                  color: Colors.black26,
                  blurRadius: 6,
                  offset: Offset(0, 2),
                ),
              ],
            ),
            child: AppSvgIcon(
              'assets/icons/destination_pin.svg',
              size: 30,
              color: appColors.accent,
            ),
          ),
        ),
      if (pendingPoint != null)
        Marker(
          key: const Key('pending-map-marker'),
          point: LatLng(pendingPoint!.latitude, pendingPoint!.longitude),
          width: 36,
          height: 36,
          alignment: Alignment.topCenter,
          child: AppSvgIcon(
            'assets/icons/map_pin.svg',
            size: 32,
            color: theme.colorScheme.primary,
          ),
        ),
    ];

    if (markers.isEmpty) {
      return const SizedBox.shrink();
    }

    return MarkerLayer(markers: markers);
  }
}
