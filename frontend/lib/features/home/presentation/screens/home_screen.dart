import 'dart:async';
import 'dart:math';

import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/errors/failure_messages.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_bounds.dart';
import 'package:anywhere_with_you/features/home/domain/errors/location_failure.dart';
import 'package:anywhere_with_you/features/home/presentation/location_failure_messages.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/location_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/roads_providers.dart';
import 'package:anywhere_with_you/features/home/presentation/states/map_viewport.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/current_location_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/locate_me_button.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/roads_layer.dart';
import 'package:anywhere_with_you/features/home/presentation/widgets/routes_layer.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:geolocator/geolocator.dart';
import 'package:latlong2/latlong.dart';
import 'package:url_launcher/url_launcher.dart';

class HomeScreen extends ConsumerStatefulWidget {
  const HomeScreen({super.key});

  @override
  ConsumerState<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends ConsumerState<HomeScreen> {
  static const _debounce = Duration(milliseconds: 300);
  static const _initialCenter = LatLng(31.206494942391885, 29.925076386251106);
  static const _initialZoom = 14.0;
  static const _locateZoom = 16.0;

  static const _alexandriaBoundary = [
    LatLng(31.3144959, 30.0873103),
    LatLng(31.590323, 30.0842845),
    LatLng(31.5276444, 29.975861),
    LatLng(31.5155923, 29.9571557),
    LatLng(31.477642, 29.9040678),
    LatLng(31.3709731, 29.7361065),
    LatLng(31.3172087, 29.6602547),
    LatLng(31.2350264, 29.4716069),
    LatLng(31.1275122, 29.5234367),
    LatLng(31.0000466, 29.5875558),
    LatLng(30.9907216, 29.5922432),
    LatLng(30.7528237, 29.6032434),
    LatLng(30.5972468, 29.6082489),
    LatLng(30.4668843, 29.6120411),
    LatLng(30.3596751, 29.6174181),
    LatLng(30.464864, 29.7254185),
    LatLng(30.5793526, 29.9906743),
    LatLng(30.6984679, 29.9352973),
    LatLng(30.7275098, 29.9618782),
    LatLng(30.8692606, 29.8688449),
    LatLng(30.895875, 29.914254),
    LatLng(31.1085236, 30.0155939),
    LatLng(31.1966713, 30.0931217),
    LatLng(31.2822838, 30.0876634),
    LatLng(31.3093235, 30.0873672),
    LatLng(31.3144959, 30.0873103),
  ];

  static final _alexandriaBounds = LatLngBounds.fromPoints(_alexandriaBoundary);

  final _controller = MapController();
  Timer? _debounceTimer;

  @override
  void dispose() {
    _debounceTimer?.cancel();
    _controller.dispose();

    super.dispose();
  }

  void _scheduleViewportUpdate(MapCamera camera) {
    _debounceTimer?.cancel();
    _debounceTimer = Timer(_debounce, () => _updateViewport(camera));
  }

  void _updateViewport(MapCamera camera) {
    if (!mounted) {
      return;
    }

    final visible = camera.visibleBounds;
    ref
        .read(mapViewportProvider.notifier)
        .update(
          MapViewport(
            bounds: GeoBounds(
              west: visible.west,
              south: visible.south,
              east: visible.east,
              north: visible.north,
            ),
            zoom: camera.zoom,
          ),
        );
  }

  Future<void> _locateMe() async {
    final notifier = ref.read(currentLocationProvider.notifier);
    final messenger = ScaffoldMessenger.of(context);

    final l10n = AppLocalizations.of(context)!;

    try {
      final point = await notifier.locate();
      if (!mounted) {
        return;
      }

      final target = LatLng(point.latitude, point.longitude);
      if (!_alexandriaBounds.contains(target)) {
        notifier.clear();

        messenger
          ..hideCurrentSnackBar()
          ..showSnackBar(SnackBar(content: Text(l10n.locationOutsideArea)));

        return;
      }

      _controller.move(target, max(_controller.camera.zoom, _locateZoom));
    } on Failure catch (failure) {
      if (!mounted) {
        return;
      }

      _showLocationFailure(failure, l10n);
    }
  }

  void _showLocationFailure(Failure failure, AppLocalizations l10n) {
    final message = switch (failure) {
      final LocationFailure location => locationFailureMessage(location, l10n),
      _ => failureMessage(failure, l10n),
    };

    final VoidCallback? openSettings = kIsWeb
        ? null
        : switch (failure) {
            LocationServicesDisabled() => Geolocator.openLocationSettings,
            LocationPermissionDeniedForever() => Geolocator.openAppSettings,
            _ => null,
          };

    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          content: Text(message),
          action: openSettings == null
              ? null
              : SnackBarAction(
                  label: l10n.openSettings,
                  onPressed: openSettings,
                ),
        ),
      );
  }

  @override
  Widget build(BuildContext context) {
    final padding = MediaQuery.paddingOf(context);
    final l10n = AppLocalizations.of(context)!;

    return Scaffold(
      body: Stack(
        children: [
          FlutterMap(
            mapController: _controller,
            options: MapOptions(
              initialCenter: _initialCenter,
              initialZoom: _initialZoom,
              cameraConstraint: CameraConstraint.containCenter(
                bounds: _alexandriaBounds,
              ),
              minZoom: 9,
              onMapReady: () => _updateViewport(_controller.camera),
              onPositionChanged: (camera, hasGesture) =>
                  _scheduleViewportUpdate(camera),
            ),
            children: [
              TileLayer(
                urlTemplate: 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                userAgentPackageName: 'com.sweet_potato.anywhere_with_you',
              ),
              const RoadsLayer(),
              const RoutesLayer(),
              const CurrentLocationLayer(),
              RichAttributionWidget(
                attributions: [
                  TextSourceAttribution(
                    l10n.osmContributors,
                    onTap: () => launchUrl(
                      Uri.parse('https://openstreetmap.org/copyright'),
                    ),
                  ),
                ],
              ),
              PolygonLayer(
                invertedFill: Colors.black.withValues(alpha: 0.5),
                polygons: [
                  Polygon(
                    points: _alexandriaBoundary,
                    color: Colors.transparent,
                    borderStrokeWidth: 0,
                  ),
                ],
              ),
            ],
          ),
          PositionedDirectional(
            end: 16,
            bottom: padding.bottom + 16,
            child: LocateMeButton(onPressed: _locateMe),
          ),
        ],
      ),
    );
  }
}
