import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/journey/data/models/journey_json.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';

abstract interface class JourneyRemoteDataSource {
  Future<List<Journey>> fetchJourneys(JourneyQuery query);
}

final class JourneyRemoteDataSourceImpl implements JourneyRemoteDataSource {
  const JourneyRemoteDataSourceImpl(this._apiClient);

  final ApiClient _apiClient;

  @override
  Future<List<Journey>> fetchJourneys(JourneyQuery query) async {
    final response = await _apiClient.get(
      '/journeys',
      queryParameters: {
        'originLat': query.origin.latitude,
        'originLon': query.origin.longitude,
        'destLat': query.destination.latitude,
        'destLon': query.destination.longitude,
      },
    );

    return parseJourneys(response.data);
  }
}
