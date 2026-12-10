import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:anywhere_with_you/features/login/model/auth_state.dart';
import 'package:anywhere_with_you/features/login/presentation/login_view_model.dart';

class _ForbiddenApiClient extends ApiClient {
  _ForbiddenApiClient() : super(Dio(), storage: AuthStorage());

  @override
  Future<Response> post(String url, {dynamic data}) async {
    final options = RequestOptions(path: url);
    throw DioException(
      requestOptions: options,
      response: Response(
        requestOptions: options,
        statusCode: 403,
        data: {'error': 'Account deactivated', 'code': 'ACCOUNT_DEACTIVATED'},
      ),
      type: DioExceptionType.badResponse,
    );
  }
}

void main() {
  setUpAll(() {
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  test(
    'LoginViewModel sets AuthError.accountDeactivated on 403 response',
    () async {
      final repo = AuthRepository(
        apiClient: _ForbiddenApiClient(),
        storage: AuthStorage(),
      );
      final container = ProviderContainer(
        overrides: [authRepositoryProvider.overrideWithValue(repo)],
      );
      addTearDown(container.dispose);

      final ok = await container
          .read(loginViewModelProvider.notifier)
          .signIn(email: 'banned@awy.local', password: 'password123');

      expect(ok, isFalse);
      final state = container.read(loginViewModelProvider);
      expect(state.status, AuthStatus.failure);
      expect(state.error, AuthError.accountDeactivated);
    },
  );
}
