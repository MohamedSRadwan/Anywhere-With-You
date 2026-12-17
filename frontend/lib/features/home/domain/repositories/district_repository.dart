import 'package:anywhere_with_you/features/home/domain/entities/district.dart';

/// Contract for fetching selectable districts used in journey planning.
abstract interface class DistrictRepository {
  Future<List<District>> getDistricts();
}
