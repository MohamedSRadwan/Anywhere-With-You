import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';

abstract interface class JourneyRepository {
  Future<List<Journey>> getJourneys(JourneyQuery query);

  Future<List<Vehicle>> getVehicleTypes();
}
