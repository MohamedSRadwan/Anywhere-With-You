import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/contribute/data/contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';

class RemoteContributionRepository implements ContributionRepository {
  RemoteContributionRepository(this._apiClient);

  final ApiClient _apiClient;

  static const _path = '/users/contributions';
  static const _pageSize = 50;

  @override
  Future<List<Contribution>> fetchMyContributions() async {
    final results = <Contribution>[];
    var page = 0;

    // The backend returns a Spring Data Page<ContributionDTO>. Walk pages until
    // the last page so the screen can group all of the user's contributions by
    // status (Approved / Under Review / Rejected).
    while (true) {
      final response = await _apiClient.get(
        _path,
        queryParameters: {'page': page, 'size': _pageSize},
      );
      final data = response.data;
      if (data is! Map<String, dynamic>) {
        throw const FormatException('Expected a paginated contributions response.');
      }

      final content = data['content'];
      if (content is! List) {
        throw const FormatException('Expected a list in contributions page content.');
      }

      results.addAll(
        content.map(
          (item) =>
              Contribution.fromJson(Map<String, dynamic>.from(item as Map)),
        ),
      );

      final isLast = data['last'] as bool?;
      final totalPages = data['totalPages'] as int?;
      if (isLast == true ||
          content.isEmpty ||
          (totalPages != null && page + 1 >= totalPages)) {
        break;
      }
      page++;
    }

    return List.unmodifiable(results);
  }
}
