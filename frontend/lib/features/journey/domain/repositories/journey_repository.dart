import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';

abstract interface class JourneyRepository {
  Future<List<Journey>> getJourneys(JourneyQuery query);

  Future<List<VehicleType>> getVehicleTypes();
}
