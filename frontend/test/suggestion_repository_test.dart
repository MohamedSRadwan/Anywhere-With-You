import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/suggestion/data/repository/remote_suggestion_repository.dart';

class _FakeApiClient extends ApiClient {
  _FakeApiClient() : super(Dio(), storage: AuthStorage());

  Future<Response> Function(String url, Map<String, dynamic>? query)?
  onGet;
  Future<Response> Function(String url, dynamic data)? onPost;

  @override
  Future<Response> get(String url, {Map<String, dynamic>? queryParameters}) {
    return onGet!(url, queryParameters);
  }

  @override
  Future<Response> post(String url, {dynamic data}) {
    return onPost!(url, data);
  }
}

void main() {
  setUpAll(() {
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  test('loads and parses a paginated pending suggestion response', () async {
    Map<String, dynamic>? capturedQuery;
    final api = _FakeApiClient()
      ..onGet = (url, query) async {
        expect(url, '/suggestions/all');
        capturedQuery = query;
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {
            'content': [
              {
                'id': 42,
                'suggesterId': '5b9cbb28-e112-46f2-8591-ceb2bbdba95c',
                'routeId': 7,
                'baseRevisionId': 3,
                'fieldName': 'name',
                'proposedValue': '"New route"',
                'status': 'PENDING',
              },
            ],
            'page': {
              'number': 1,
              'totalPages': 3,
              'totalElements': 21,
            },
          },
        );
      };

    final result = await RemoteSuggestionRepository(api)
        .getPendingSuggestions(page: 1, pageSize: 10);

    expect(capturedQuery, {'page': 1, 'size': 10});
    expect(result.pageIndex, 1);
    expect(result.totalPages, 3);
    expect(result.totalElements, 21);
    expect(result.suggestions.single.id, 42);
    expect(
      result.suggestions.single.suggesterId,
      '5b9cbb28-e112-46f2-8591-ceb2bbdba95c',
    );
    expect(result.suggestions.single.routeId, 7);
    expect(result.suggestions.single.status.name, 'pending');
  });

  test('posts approval and JSON-encoded rejection reason to backend routes', () async {
    final calls = <(String, dynamic)>[];
    final api = _FakeApiClient()
      ..onPost = (url, data) async {
        calls.add((url, data));
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
        );
      };
    final repository = RemoteSuggestionRepository(api);

    await repository.approveSuggestion(42);
    await repository.rejectSuggestion(43, 'Needs better evidence');

    expect(calls, [
      ('/suggestions/42/approve', null),
      ('/suggestions/43/reject', '"Needs better evidence"'),
    ]);
  });

  test('reports an invalid response shape as a serialization failure', () async {
    final api = _FakeApiClient()
      ..onGet = (url, _) async => Response(
        requestOptions: RequestOptions(path: url),
        statusCode: 200,
        data: {'items': []},
      );

    expect(
      () => RemoteSuggestionRepository(api)
          .getPendingSuggestions(page: 0, pageSize: 10),
      throwsA(isA<SerializationFailure>()),
    );
  });
}
