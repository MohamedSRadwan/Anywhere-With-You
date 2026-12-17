import 'package:anywhere_with_you/features/home/data/repositories/remote_district_repository.dart';
import 'package:anywhere_with_you/features/home/domain/entities/district.dart';
import 'package:anywhere_with_you/features/home/domain/repositories/district_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

/// Provides the [DistrictRepository] backed by the authenticated [ApiClient].
final districtRepositoryProvider = Provider<DistrictRepository>(
  (ref) => RemoteDistrictRepository(ref.read(authRepositoryProvider).apiClient),
);

/// Caches the list of selectable districts fetched from `GET /districts`.
final districtsProvider = FutureProvider<List<District>>(
  (ref) => ref.read(districtRepositoryProvider).getDistricts(),
);
