import 'package:material_ui/material_ui.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/core/themes/light_theme.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/route_contribution_repository.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/route_contribution_provider.dart';
import 'package:anywhere_with_you/features/suggestion/data/models/suggestion.dart';
import 'package:anywhere_with_you/features/suggestion/data/repository/suggestion_repository.dart';
import 'package:anywhere_with_you/features/suggestion/presentation/suggestion_view_model.dart';
import 'package:anywhere_with_you/features/suggestion/suggestion_page.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

class _MemorySuggestionRepository implements SuggestionRepository {
  _MemorySuggestionRepository({
    List<Suggestion> initialSuggestions = const [_sampleSuggestion],
  }) : suggestions = List.of(initialSuggestions);

  final List<Suggestion> suggestions;
  final approvedIds = <int>[];
  final rejectedSuggestions = <(int, String)>[];

  @override
  Future<SuggestionPageData> getPendingSuggestions({
    required int page,
    required int pageSize,
  }) async {
    return SuggestionPageData(
      suggestions: List.unmodifiable(suggestions),
      pageIndex: page,
      totalPages: suggestions.isEmpty ? 0 : 1,
      totalElements: suggestions.length,
    );
  }

  @override
  Future<void> approveSuggestion(int suggestionId) async {
    approvedIds.add(suggestionId);
    suggestions.removeWhere((suggestion) => suggestion.id == suggestionId);
  }

  @override
  Future<void> rejectSuggestion(int suggestionId, String reason) async {
    rejectedSuggestions.add((suggestionId, reason));
    suggestions.removeWhere((suggestion) => suggestion.id == suggestionId);
  }
}

const _sampleSuggestion = Suggestion(
  id: 12,
  suggesterId: 'user-2',
  routeId: 7,
  baseRevisionId: 3,
  fieldName: 'fare',
  proposedValue: '15',
  status: SuggestionStatus.pending,
);

class _EmptyRouteContributionRepository
    implements RouteContributionRepository {
  const _EmptyRouteContributionRepository();

  @override
  Future<RouteContributionPageData> getPendingContributions({
    required int page,
    required int pageSize,
  }) async {
    return RouteContributionPageData(
      contributions: const [],
      pageIndex: page,
      totalPages: 0,
      totalElements: 0,
    );
  }

  @override
  Future<void> applyContribution(String contributionId) async {}

  @override
  Future<void> rejectContribution(String contributionId, String reason) async {}
}

Widget _wrapWithApp(_MemorySuggestionRepository repository) {
  return ProviderScope(
    overrides: [
      storedAuthDataProvider.overrideWith(
        (ref) async => const StoredAuthData(
          username: 'admin',
          email: 'admin@awy.local',
          role: 'ADMIN',
        ),
      ),
      suggestionRepositoryProvider.overrideWithValue(repository),
      routeContributionRepositoryProvider.overrideWithValue(
        const _EmptyRouteContributionRepository(),
      ),
    ],
    child: MaterialApp(
      locale: const Locale('en'),
      supportedLocales: AppLocalizations.supportedLocales,
      localizationsDelegates: AppLocalizations.localizationsDelegates,
      theme: LightTheme.theme,
      home: const SuggestionPage(),
    ),
  );
}

void main() {
  testWidgets('shows an empty state when no suggestions are pending', (
    tester,
  ) async {
    final repository = _MemorySuggestionRepository(
      initialSuggestions: const [],
    );
    await tester.pumpWidget(_wrapWithApp(repository));
    await tester.pumpAndSettle();

    expect(
      find.text('There are no contributions waiting for review.'),
      findsOneWidget,
    );
    expect(
      find.text('We could not find what you were looking for.'),
      findsNothing,
    );
  });

  testWidgets('approves a suggestion and reloads the review queue', (
    tester,
  ) async {
    final repository = _MemorySuggestionRepository();
    await tester.pumpWidget(_wrapWithApp(repository));
    await tester.pumpAndSettle();

    expect(find.text('Suggestion #12'), findsOneWidget);
    expect(find.text('user-2'), findsOneWidget);
    expect(find.text('15'), findsOneWidget);

    await tester.tap(find.widgetWithText(FilledButton, 'Approve'));
    await tester.pumpAndSettle();

    expect(repository.approvedIds, [12]);
    expect(
      find.text('There are no contributions waiting for review.'),
      findsOneWidget,
    );
  });

  testWidgets('rejects a suggestion only after a reason is entered', (
    tester,
  ) async {
    final repository = _MemorySuggestionRepository();
    await tester.pumpWidget(_wrapWithApp(repository));
    await tester.pumpAndSettle();

    await tester.tap(find.widgetWithText(OutlinedButton, 'Reject'));
    await tester.pumpAndSettle();

    final rejectAction = find.widgetWithText(FilledButton, 'Reject');
    expect(tester.widget<FilledButton>(rejectAction).onPressed, isNull);
    await tester.enterText(find.byType(TextField), 'Incorrect fare');
    await tester.pumpAndSettle();
    expect(tester.widget<FilledButton>(rejectAction).onPressed, isNotNull);

    await tester.tap(rejectAction);
    await tester.pumpAndSettle();

    expect(repository.rejectedSuggestions, [(12, 'Incorrect fare')]);
    expect(
      find.text('There are no contributions waiting for review.'),
      findsOneWidget,
    );
  });
}
