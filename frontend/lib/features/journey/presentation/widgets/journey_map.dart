import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/services/journey_progress_calculator.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:latlong2/latlong.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

LatLng _latLng(GeoPoint point) => LatLng(point.latitude, point.longitude);

/// The map for one journey: every leg drawn in order, plus the rider when
/// following. It never asks whether the journey is direct.
class JourneyMap extends StatelessWidget {
  const JourneyMap({
    super.key,
    required this.controller,
    required this.journey,
    required this.progress,
    required this.fitPadding,
    required this.onUserGesture,
  });

  final MapController controller;
  final Journey journey;

  /// Null when not following.
  final JourneyProgress? progress;
  final EdgeInsets fitPadding;
  final VoidCallback onUserGesture;

  /// A camera that shows the whole journey. Also used when the user switches
  /// to another option.
  static CameraFit cameraFit(Journey journey, EdgeInsets padding) {
    final points = [
      for (final leg in journey.legs)
        for (final point in leg.path) _latLng(point),
    ];

    return CameraFit.bounds(
      bounds: LatLngBounds.fromPoints(points),
      padding: padding,
      maxZoom: 17,
    );
  }

  @override
  Widget build(BuildContext context) {
    final l10n = AppLocalizations.of(context)!;
    final scheme = Theme.of(context).colorScheme;

    return FlutterMap(
      mapController: controller,
      options: MapOptions(
        initialCameraFit: cameraFit(journey, fitPadding),
        onPositionChanged: (camera, hasGesture) {
          if (hasGesture) {
            onUserGesture();
          }
        },
      ),
      children: [
        TileLayer(
          urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
          userAgentPackageName: 'com.sweet_potato.anywhere_with_you',
        ),
        PolylineLayer(polylines: _polylines(scheme)),
        MarkerLayer(markers: _markers(scheme)),
        RichAttributionWidget(
          attributions: [
            TextSourceAttribution(
              l10n.osmContributors,
              onTap: () =>
                  launchUrl(Uri.parse('https://openstreetmap.org/copyright')),
            ),
          ],
        ),
      ],
    );
  }

  Color _legColor(JourneyLeg leg, ColorScheme scheme) => switch (leg) {
    WalkLeg() => scheme.outline,
    RideLeg ride => parseHexColor(ride.vehicle.color, scheme.primary),
  };

  List<Polyline> _polylines(ColorScheme scheme) {
    final current = progress?.legIndex;

    return [
      for (var i = 0; i < journey.legs.length; i++)
        _polyline(
          journey.legs[i],
          _legColor(journey.legs[i], scheme),
          finished: current != null && i < current,
        ),
    ];
  }

  Polyline _polyline(JourneyLeg leg, Color color, {required bool finished}) {
    final isWalk = leg is WalkLeg;

    return Polyline(
      points: [for (final point in leg.path) _latLng(point)],
      strokeWidth: isWalk ? 4 : 6,
      color: finished ? color.withValues(alpha: 0.35) : color,
      borderStrokeWidth: isWalk ? 0 : 1.5,
      borderColor: Colors.white,
      pattern: isWalk
          ? StrokePattern.dashed(segments: const [6, 8])
          : const StrokePattern.solid(),
    );
  }

  List<Marker> _markers(ColorScheme scheme) {
    final markers = <Marker>[];

    for (final leg in journey.legs) {
      if (leg is RideLeg) {
        final color = parseHexColor(leg.vehicle.color, scheme.primary);
        markers
          ..add(_dot(_latLng(leg.board), color, 16))
          ..add(_dot(_latLng(leg.alight), color, 16));
      }
    }

    markers
      ..add(_dot(_latLng(journey.legs.first.start), scheme.primary, 22))
      ..add(
        Marker(
          point: _latLng(journey.legs.last.end),
          width: 40,
          height: 40,
          alignment: Alignment.topCenter,
          child: Icon(Icons.location_on, size: 40, color: scheme.error),
        ),
      );

    final position = progress?.position;
    if (position != null) {
      markers.add(_dot(_latLng(position), Colors.blue, 22));
    }

    return markers;
  }

  Marker _dot(LatLng point, Color color, double size) {
    return Marker(
      point: point,
      width: size,
      height: size,
      child: Container(
        decoration: BoxDecoration(
          color: color,
          shape: BoxShape.circle,
          border: Border.all(color: Colors.white, width: 3),
          boxShadow: const [BoxShadow(color: Colors.black38, blurRadius: 4)],
        ),
      ),
    );
  }
}
