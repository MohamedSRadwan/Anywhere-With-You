import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/features/journey/domain/entities/journey_query.dart';
import 'package:anywhere_with_you/features/journey/domain/repositories/journey_repository.dart';

final class GetJourneys {
  const GetJourneys(this._repository);

  final JourneyRepository _repository;

  Future<List<Journey>> call(JourneyQuery query) =>
      _repository.getJourneys(query);
}
