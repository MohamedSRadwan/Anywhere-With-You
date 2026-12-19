import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/themes/light_theme.dart';
import 'package:anywhere_with_you/features/contribute/data/contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/data/remote_contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';
import 'package:anywhere_with_you/features/contribute/presentation/contribute_screen.dart';
import 'package:anywhere_with_you/features/contribute/presentation/providers/contributions_provider.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';
import 'package:dio/dio.dart';
import 'package:material_ui/material_ui.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

class _FakeApiClient extends ApiClient {
  _FakeApiClient() : super(Dio(), storage: AuthStorage());

  Future<Response> Function(String url, Map<String, dynamic>? queryParameters)?
  onGet;

  @override
  Future<Response> get(String url, {Map<String, dynamic>? queryParameters}) {
    return onGet!(url, queryParameters);
  }
}

class _FakeContributionRepository implements ContributionRepository {
  _FakeContributionRepository(this.items);

  final List<Contribution> items;

  @override
  Future<List<Contribution>> fetchMyContributions() async => items;
}

void main() {
  setUpAll(() {
    dotenv.loadFromString(envString: 'BACKEND_API=http://localhost:8080');
  });

  group('RemoteContributionRepository', () {
    test('fetches and parses contributions including rejectionReason', () async {
      final api = _FakeApiClient()
        ..onGet = (url, queryParameters) async {
          expect(url, '/users/contributions');
          expect(queryParameters, {'page': 0, 'size': 50});
          return Response(
            requestOptions: RequestOptions(path: url),
            statusCode: 200,
            data: {
              'content': [
                {
                  'id': '10',
                  'titleEn': 'Stanley - Misr Station',
                  'titleAr': 'ستانلي - محطة مصر',
                  'type': 'ROUTE',
                  'status': 'APPROVED',
                  'rejectionReason': null,
                  'createdAt': '2026-12-01T10:00:00Z',
                },
                {
                  'id': '11',
                  'titleEn': 'Smouha - Mansheya',
                  'titleAr': 'سموحة - المنشية',
                  'type': 'ROUTE',
                  'status': 'REJECTED',
                  'rejectionReason': 'Path does not follow road network',
                  'createdAt': '2026-12-02T10:00:00Z',
                },
              ],
              'number': 0,
              'totalPages': 1,
              'last': true,
            },
          );
        };

      final items = await RemoteContributionRepository(api)
          .fetchMyContributions();

      expect(items, hasLength(2));
      expect(items[0].id, '10');
      expect(items[0].status, ContributionStatus.approved);
      expect(items[0].type, ContributionType.route);
      expect(items[0].rejectionReason, isNull);
      expect(items[0].localizedTitle('en'), 'Stanley - Misr Station');
      expect(items[0].localizedTitle('ar'), 'ستانلي - محطة مصر');

      expect(items[1].id, '11');
      expect(items[1].status, ContributionStatus.rejected);
      expect(items[1].rejectionReason, 'Path does not follow road network');
    });
  });

  group('ContributeScreen', () {
    testWidgets('shows contributions by status and displays rejection reason', (
      tester,
    ) async {
      final now = DateTime.now();
      final repo = _FakeContributionRepository([
        Contribution(
          id: '1',
          title: 'Stanley - Misr Station',
          createdAt: now.subtract(const Duration(days: 3)),
          status: ContributionStatus.approved,
          type: ContributionType.route,
        ),
        Contribution(
          id: '2',
          title: 'Smouha - Mansheya',
          createdAt: now.subtract(const Duration(days: 1)),
          status: ContributionStatus.underReview,
          type: ContributionType.route,
        ),
        Contribution(
          id: '3',
          title: 'Abu Qir - Raml',
          createdAt: now.subtract(const Duration(days: 2)),
          status: ContributionStatus.rejected,
          type: ContributionType.route,
          rejectionReason: 'Duplicate of existing route',
        ),
      ]);

      await tester.pumpWidget(
        ProviderScope(
          overrides: [
            storedAuthDataProvider.overrideWith(
              (ref) async => const StoredAuthData(
                username: 'demo_user',
                email: 'demo@awy.local',
                role: 'USER',
              ),
            ),
            contributionRepositoryProvider.overrideWithValue(repo),
          ],
          child: MaterialApp(
            theme: LightTheme.theme,
            localizationsDelegates: AppLocalizations.localizationsDelegates,
            supportedLocales: AppLocalizations.supportedLocales,
            home: const ContributeScreen(),
          ),
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Stanley - Misr Station'), findsOneWidget);
      expect(find.text('Smouha - Mansheya'), findsOneWidget);
      expect(find.text('Abu Qir - Raml'), findsOneWidget);
      expect(
        find.text('Reason: Duplicate of existing route'),
        findsOneWidget,
      );
    });
  });
}
