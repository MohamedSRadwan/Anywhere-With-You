import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/home/domain/entities/journey_endpoint.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';

/// Map marker layer rendering the chosen origin (A), destination (B), and any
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
    final markers = <Marker>[
      if (origin != null)
        _buildMarker(
          key: const Key('origin-map-marker'),
          point: LatLng(origin!.point.latitude, origin!.point.longitude),
          label: 'A',
          color: Colors.green.shade700,
        ),
      if (destination != null)
        _buildMarker(
          key: const Key('destination-map-marker'),
          point: LatLng(
            destination!.point.latitude,
            destination!.point.longitude,
          ),
          label: 'B',
          color: Colors.red.shade700,
        ),
      if (pendingPoint != null)
        Marker(
          key: const Key('pending-map-marker'),
          point: LatLng(pendingPoint!.latitude, pendingPoint!.longitude),
          width: 44,
          height: 44,
          alignment: Alignment.topCenter,
          child: Icon(
            Icons.location_on,
            size: 42,
            color: theme.colorScheme.primary,
          ),
        ),
    ];

    if (markers.isEmpty) {
      return const SizedBox.shrink();
    }

    return MarkerLayer(markers: markers);
  }

  Marker _buildMarker({
    required Key key,
    required LatLng point,
    required String label,
    required Color color,
  }) {
    return Marker(
      key: key,
      point: point,
      width: 36,
      height: 36,
      child: Container(
        decoration: BoxDecoration(
          color: color,
          shape: BoxShape.circle,
          border: Border.all(color: Colors.white, width: 2.5),
          boxShadow: const [
            BoxShadow(
              color: Colors.black26,
              blurRadius: 4,
              offset: Offset(0, 2),
            ),
          ],
        ),
        alignment: Alignment.center,
        child: Text(
          label,
          style: const TextStyle(
            color: Colors.white,
            fontWeight: FontWeight.bold,
            fontSize: 14,
          ),
        ),
      ),
    );
  }
}
