import 'dart:async';

import 'package:material_ui/material_ui.dart';
import 'package:flutter_map/flutter_map.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:frontend/features/home/domain/entities/geo_bounds.dart';
import 'package:frontend/features/home/presentation/providers/roads_providers.dart';
import 'package:frontend/features/home/presentation/states/map_viewport.dart';
import 'package:frontend/features/home/presentation/widgets/roads_layer.dart';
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

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: FlutterMap(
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
          RichAttributionWidget(
            attributions: [
              TextSourceAttribution(
                'OpenStreetMap contributors',
                onTap: () =>
                    launchUrl(Uri.parse('https://openstreetmap.org/copyright')),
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
    );
  }
}
