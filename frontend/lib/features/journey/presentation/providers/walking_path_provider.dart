import 'package:anywhere_with_you/features/journey/data/datasources/walking_path_resolver.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:latlong2/latlong.dart';

typedef WalkingLegEndpoints = ({
  double fromLat,
  double fromLon,
  double toLat,
  double toLon,
});

final walkingPathResolverProvider = Provider<WalkingPathResolver>(
  (ref) => WalkingPathResolver(),
);

final walkingPathProvider =
    FutureProvider.family<List<LatLng>, WalkingLegEndpoints>((ref, endpoints) {
      return ref
          .read(walkingPathResolverProvider)
          .resolve(
            LatLng(endpoints.fromLat, endpoints.fromLon),
            LatLng(endpoints.toLat, endpoints.toLon),
          );
    });
