import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/admin/data/models/managed_user.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/admin_repository.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/remote_admin_repository.dart';

class _FakeApiClient extends ApiClient {
  _FakeApiClient() : super(Dio(), storage: AuthStorage());

  Future<Response> Function(String url, Map<String, dynamic>? query)? onGet;
  Future<Response> Function(String url, dynamic data)? onPatch;

  @override
  Future<Response> get(String url, {Map<String, dynamic>? queryParameters}) {
    return onGet!(url, queryParameters);
  }

  @override
  Future<Response> patch(String url, {dynamic data}) {
    return onPatch!(url, data);
  }
}

void main() {
  setUpAll(() {
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  test('getDashboardStats parses UserStatisticsDTO', () async {
    final api = _FakeApiClient()
      ..onGet = (url, _) async {
        expect(url, '/admin/statistics');
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {
            'totalUsers': 12,
            'activeUsers': 10,
            'deactivatedUsers': 2,
            'adminUsers': 1,
            'moderatorUsers': 2,
            'normalUsers': 9,
          },
        );
      };

    final repo = RemoteAdminRepository(api);
    final stats = await repo.getDashboardStats();

    expect(stats.totalUsers, 12);
    expect(stats.activeUsers, 10);
    expect(stats.deactivatedUsers, 2);
    expect(stats.moderatorsCount, 2);
    expect(stats.adminsCount, 1);
    expect(stats.activePercentage, 83);
  });

  test(
    'getUsers sends 0-based page, omits 1-char query, and maps enums',
    () async {
      Map<String, dynamic>? capturedQuery;
      final api = _FakeApiClient()
        ..onGet = (url, query) async {
          if (url == '/admin/users') {
            capturedQuery = query;
            return Response(
              requestOptions: RequestOptions(path: url),
              statusCode: 200,
              data: {
                'content': [
                  {
                    'id': 'u-1',
                    'name': 'Mohamed Ahmed',
                    'email': 'mohamed@email.com',
                    'role': 'MODERATOR',
                    'status': 'ACTIVATED',
                  },
                ],
                'totalElements': 1,
                'number': 1,
              },
            );
          }
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 200,
            data: {
              'totalUsers': 12,
              'activeUsers': 10,
              'deactivatedUsers': 2,
              'adminUsers': 1,
              'moderatorUsers': 2,
              'normalUsers': 9,
            },
          );
        };

      final repo = RemoteAdminRepository(api);
      final result = await repo.getUsers(
        query: 'a',
        filter: UserFilterTab.moderators,
        page: 2,
        pageSize: 5,
      );

      expect(capturedQuery!['page'], 1);
      expect(capturedQuery!['size'], 5);
      expect(capturedQuery!.containsKey('query'), isFalse);
      expect(capturedQuery!['role'], 'MODERATOR');
      expect(result.page, 2);
      expect(result.users.single.isModerator, isTrue);
      expect(result.users.single.isActive, isTrue);
      expect(result.counts.admins, 1);

      await repo.getUsers(filter: UserFilterTab.admins);
      expect(capturedQuery!['role'], 'ADMIN');
    },
  );

  test('toggleUserActive and setUserRole send PATCH payloads', () async {
    String? patchedUrl;
    dynamic patchedBody;
    final api = _FakeApiClient()
      ..onGet = (url, _) async {
        if (url == '/admin/users') {
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 200,
            data: {
              'content': [
                {
                  'id': 'u-2',
                  'name': 'Sara Ali',
                  'email': 'sara@email.com',
                  'role': 'USER',
                  'status': 'ACTIVATED',
                },
              ],
              'totalElements': 1,
              'number': 0,
            },
          );
        }
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {
            'totalUsers': 1,
            'activeUsers': 1,
            'deactivatedUsers': 0,
            'adminUsers': 0,
            'moderatorUsers': 0,
            'normalUsers': 1,
          },
        );
      }
      ..onPatch = (url, data) async {
        patchedUrl = url;
        patchedBody = data;
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 204,
        );
      };

    final repo = RemoteAdminRepository(api);
    await repo.getUsers();

    final deactivated = await repo.toggleUserActive('u-2');
    expect(patchedUrl, '/admin/users/u-2/status');
    expect(patchedBody, {'status': 'DEACTIVATED'});
    expect(deactivated.isActive, isFalse);

    final promoted = await repo.setUserRole('u-2', ManagedUserRole.moderator);
    expect(patchedUrl, '/admin/users/u-2/role');
    expect(patchedBody, {'role': 'MODERATOR'});
    expect(promoted.isModerator, isTrue);
  });

  test('maps 403 DioException to ForbiddenFailure', () async {
    final api = _FakeApiClient()
      ..onGet = (url, _) async {
        throw DioException(
          requestOptions: RequestOptions(path: url),
          response: Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 403,
          ),
          type: DioExceptionType.badResponse,
        );
      };

    final repo = RemoteAdminRepository(api);
    expect(() => repo.getDashboardStats(), throwsA(isA<ForbiddenFailure>()));
  });

  test('getUsers reuses cached dashboard stats across searches and invalidates on mutation', () async {
    var statsCalls = 0;
    final api = _FakeApiClient()
      ..onGet = (url, _) async {
        if (url == '/admin/statistics') {
          statsCalls++;
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 200,
            data: {
              'totalUsers': 1,
              'activeUsers': 1,
              'deactivatedUsers': 0,
              'adminUsers': 0,
              'moderatorUsers': 0,
              'normalUsers': 1,
            },
          );
        }
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {
            'content': [
              {
                'id': 'u-2',
                'name': 'Sara Ali',
                'email': 'sara@email.com',
                'role': 'USER',
                'status': 'ACTIVATED',
              },
            ],
            'totalElements': 1,
            'number': 0,
          },
        );
      }
      ..onPatch = (url, data) async =>
          Response(requestOptions: RequestOptions(path: url), statusCode: 204);

    final repo = RemoteAdminRepository(api);
    await repo.getUsers();
    await repo.getUsers(query: 'sara');
    await repo.getUsers(page: 2);
    expect(statsCalls, 1);

    await repo.toggleUserActive('u-2');
    await repo.getUsers();
    expect(statsCalls, 2);
  });
}
