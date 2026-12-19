import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/journey/data/models/journey_json.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/vehicle/domain/vehicle_type.dart';

abstract interface class JourneyRemoteDataSource {
  Future<List<Journey>> fetchJourneys(JourneyQuery query);

  Future<List<VehicleType>> fetchVehicleTypes();
}

final class JourneyRemoteDataSourceImpl implements JourneyRemoteDataSource {
  const JourneyRemoteDataSourceImpl(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<List<Journey>> fetchJourneys(JourneyQuery query) async {
    final params = <String, dynamic>{
      'originLat': query.origin.latitude,
      'originLon': query.origin.longitude,
      'destLat': query.destination.latitude,
      'destLon': query.destination.longitude,
    };
    if (query.vehicleTypes.isNotEmpty) {
      // Sent as a comma-separated list so Spring binds it directly to List<String>.
      params['vehicleTypes'] = query.vehicleTypes.join(',');
    }
    if (query.maxFare != null) {
      params['maxFare'] = query.maxFare;
    }

    final response = await _apiClient.get(
      '/journeys',
      queryParameters: params,
    );

    return parseJourneys(response.data);
  }

  @override
  Future<List<VehicleType>> fetchVehicleTypes() async {
    final response = await _apiClient.get('/vehicle-types');
    return parseVehicleTypes(response.data);
  }
}
