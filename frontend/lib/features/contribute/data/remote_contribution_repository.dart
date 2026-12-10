import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/contribute/data/contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';

class RemoteContributionRepository implements ContributionRepository {
  RemoteContributionRepository(this._apiClient);

  final ApiClient _apiClient;

  static const _path = '/users/contributions';

  @override
  Future<List<Contribution>> fetchMyContributions() async {
    final response = await _apiClient.get(_path);
    final data = response.data;
    // Guard against unexpected response shapes (e.g. a proxy error page or object)
    // so the UI transitions cleanly to its error/retry state.
    if (data is! List) {
      throw const FormatException('Expected a list of contributions.');
    }

    return data
        .map(
          (item) =>
              Contribution.fromJson(Map<String, dynamic>.from(item as Map)),
        )
        .toList(growable: false);
  }
}
