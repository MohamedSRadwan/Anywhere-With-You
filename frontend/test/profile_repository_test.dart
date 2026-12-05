import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/profilepage/data/profile_repository.dart';

class _FakeProfileApiClient extends ApiClient {
  _FakeProfileApiClient() : super(Dio(), storage: AuthStorage());

  Future<Response> Function(String url)? onGet;
  Future<Response> Function(String url, dynamic data)? onPatch;
  Map<String, dynamic>? lastGetQueryParameters;

  @override
  Future<Response> get(String url, {Map<String, dynamic>? queryParameters}) {
    lastGetQueryParameters = queryParameters;
    return onGet!(url);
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

  test('fetchProfile parses ProfileDTO name and email', () async {
    final api = _FakeProfileApiClient()
      ..onGet = (url) async {
        expect(url, '/users/profile');
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {'name': 'admin', 'email': 'admin@awy.local'},
        );
      };

    final profile = await ProfileRepository(api).fetchProfile();

    expect(profile.username, 'admin');
    expect(profile.email, 'admin@awy.local');
  });

  test('fetchFavoritePlaces requests and parses the requested page', () async {
    final api = _FakeProfileApiClient()
      ..onGet = (url) async {
        expect(url, '/users/favorites');
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {
            'content': [
              {
                'id': 'home-id',
                'name': 'Home',
                'location': {'x': 29.9, 'y': 31.2},
                'type': 'HOME',
              },
            ],
            'page': {'number': 1, 'totalPages': 3, 'totalElements': 11},
          },
        );
      };

    final result = await ProfileRepository(api)
        .fetchFavoritePlaces(page: 1, size: 5);

    expect(api.lastGetQueryParameters, {'page': 1, 'size': 5});
    expect(result.number, 1);
    expect(result.totalPages, 3);
    expect(result.content.single.id, 'home-id');
  });

  test(
    'fetchProfile falls back to username field when name is absent',
    () async {
      final api = _FakeProfileApiClient()
        ..onGet = (url) async => Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {'username': 'legacy_user', 'email': 'legacy@awy.local'},
        );

      final profile = await ProfileRepository(api).fetchProfile();

      expect(profile.username, 'legacy_user');
      expect(profile.email, 'legacy@awy.local');
    },
  );

  test('updateUsername patches /users/profile with username payload', () async {
    dynamic sentData;
    final api = _FakeProfileApiClient()
      ..onPatch = (url, data) async {
        expect(url, '/users/profile');
        sentData = data;
        return Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 200,
          data: {'name': 'new_name', 'email': 'admin@awy.local'},
        );
      };

    final updated = await ProfileRepository(api).updateUsername('new_name');

    expect(sentData, {'username': 'new_name'});
    expect(updated.username, 'new_name');
  });

  test('maps 401 to ProfileUnauthorizedException and 500 to ProfileRequestException', () async {
    final api401 = _FakeProfileApiClient()
      ..onGet = (url) async => throw DioException(
        requestOptions: RequestOptions(path: url),
        response: Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 401,
        ),
        type: DioExceptionType.badResponse,
      );

    expect(
      () => ProfileRepository(api401).fetchProfile(),
      throwsA(isA<ProfileUnauthorizedException>()),
    );

    final api500 = _FakeProfileApiClient()
      ..onGet = (url) async => throw DioException(
        requestOptions: RequestOptions(path: url),
        response: Response(
          requestOptions: RequestOptions(path: url),
          statusCode: 500,
        ),
        type: DioExceptionType.badResponse,
      );

    expect(
      () => ProfileRepository(api500).fetchProfile(),
      throwsA(isA<ProfileRequestException>()),
    );
  });
}
