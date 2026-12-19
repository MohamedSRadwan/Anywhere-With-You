import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';
import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:image_picker/image_picker.dart';
import 'package:latlong2/latlong.dart';

final routeEditorRepositoryProvider = Provider<RouteEditorRepository>((ref) {
  return RouteEditorRepository(ref.read(authRepositoryProvider).apiClient);
});

class RouteEditorRepository {
  RouteEditorRepository(this._apiClient);

  final ApiClient _apiClient;
  XFile? _cachedGestureImage;
  int? _cachedGestureId;

  Future<RouteSnapPreview> snap(List<LatLng> points) async {
    final response = await _apiClient.post(
      '/api/snap',
      data: {
        'points': [
          for (final point in points)
            {'lat': point.latitude, 'lng': point.longitude},
        ],
      },
    );
    final data = response.data;
    if (data is! Map || data['coordinates'] is! List) {
      throw const FormatException('Expected snapped route coordinates.');
    }

    final coordinates = data['coordinates'] as List;
    if (coordinates.length < 2) {
      throw const FormatException('Snapped route needs at least two points.');
    }

    final snappedPoints = <LatLng>[];
    for (final coordinate in coordinates) {
      if (coordinate is! Map ||
          coordinate['lat'] is! num ||
          coordinate['lon'] is! num) {
        throw const FormatException('Invalid snapped route coordinate.');
      }
      snappedPoints.add(
        LatLng(
          (coordinate['lat'] as num).toDouble(),
          (coordinate['lon'] as num).toDouble(),
        ),
      );
    }

    return RouteSnapPreview(
      points: List.unmodifiable(snappedPoints),
      distanceMeters: (data['pathDistance'] as num?)?.toInt() ?? 0,
      durationMinutes: (data['durationMinutes'] as num?)?.toInt() ?? 0,
      fallback: data['fallback'] == true,
    );
  }

  Future<String> submit({
    required String? titleEn,
    required String? titleAr,
    required String? descriptionEn,
    required String? descriptionAr,
    required VehicleType vehicleType,
    required double fare,
    required int durationMinutes,
    required List<LatLng> path,
    XFile? gestureImage,
  }) async {
    final gestureId = await _gestureIdFor(gestureImage);
    final response = await _apiClient.post(
      '/users/contributions',
      data: {
        'titleEn': titleEn,
        'titleAr': titleAr,
        'descriptionEn': descriptionEn,
        'descriptionAr': descriptionAr,
        'vehicleType': vehicleType.api,
        'fare': fare,
        'durationMin': durationMinutes,
        'gestureId': gestureId,
        'path': [
          for (final point in path)
            {'lat': point.latitude, 'lng': point.longitude},
        ],
      },
    );
    final data = response.data;
    if (data is! Map || data['id'] is! String) {
      throw const FormatException('Expected a submitted contribution ID.');
    }
    return data['id'] as String;
  }

  Future<int?> _gestureIdFor(XFile? image) async {
    if (image == null) {
      _cachedGestureImage = null;
      _cachedGestureId = null;
      return null;
    }
    if (identical(image, _cachedGestureImage) && _cachedGestureId != null) {
      return _cachedGestureId;
    }

    _cachedGestureImage = null;
    _cachedGestureId = null;
    final gestureId = await _uploadGesture(image);
    _cachedGestureImage = image;
    _cachedGestureId = gestureId;
    return gestureId;
  }

  Future<int> _uploadGesture(XFile image) async {
    final response = await _apiClient.post(
      '/gestures',
      data: FormData.fromMap({
        'file': MultipartFile.fromBytes(
          await image.readAsBytes(),
          filename: image.name,
        ),
      }),
    );
    final data = response.data;
    if (data is! Map || data['id'] is! num) {
      throw const FormatException('Expected an uploaded gesture ID.');
    }
    return (data['id'] as num).toInt();
  }
}

class RouteSnapPreview {
  const RouteSnapPreview({
    required this.points,
    required this.distanceMeters,
    required this.durationMinutes,
    required this.fallback,
  });

  final List<LatLng> points;
  final int distanceMeters;
  final int durationMinutes;
  final bool fallback;
}
