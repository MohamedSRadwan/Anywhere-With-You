import 'package:frontend/features/home/data/repositories/location_repository_impl.dart';
import 'package:frontend/features/home/domain/entities/geo_point.dart';
import 'package:frontend/features/home/domain/repositories/location_repository.dart';
import 'package:frontend/features/home/domain/usecases/get_current_location.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'location_providers.g.dart';

@riverpod
LocationRepository locationRepository(Ref ref) =>
    const LocationRepositoryImpl();

@riverpod
GetCurrentLocation getCurrentLocation(Ref ref) =>
    GetCurrentLocation(ref.watch(locationRepositoryProvider));

@riverpod
class CurrentLocationNotifier extends _$CurrentLocationNotifier {
  @override
  Future<GeoPoint?> build() async => null;

  Future<GeoPoint> locate() async {
    state = const AsyncLoading();

    try {
      final point = await ref.read(getCurrentLocationProvider)();

      state = AsyncData(point);

      return point;
    } catch (e, s) {
      state = AsyncError(e, s);
      rethrow;
    }
  }

  void clear() => state = const AsyncData(null);
}
