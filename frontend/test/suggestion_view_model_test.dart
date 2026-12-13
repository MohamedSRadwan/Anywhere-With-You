import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/features/suggestion/data/models/suggestion.dart';
import 'package:anywhere_with_you/features/suggestion/data/repository/suggestion_repository.dart';
import 'package:anywhere_with_you/features/suggestion/presentation/suggestion_view_model.dart';

class _MemorySuggestionRepository implements SuggestionRepository {
  _MemorySuggestionRepository(this.suggestions);

  final List<Suggestion> suggestions;
  final List<int> approvedIds = [];
  final List<(int, String)> rejectedSuggestions = [];
  bool failApproval = false;

  @override
  Future<SuggestionPageData> getPendingSuggestions({
    required int page,
    required int pageSize,
  }) async {
    final totalPages = (suggestions.length / pageSize).ceil();
    final start = page * pageSize;
    final safeStart = start < suggestions.length ? start : suggestions.length;
    final candidateEnd = start + pageSize;
    final end = candidateEnd < suggestions.length
        ? candidateEnd
        : suggestions.length;
    return SuggestionPageData(
      suggestions: suggestions.sublist(safeStart, end),
      pageIndex: page,
      totalPages: totalPages,
      totalElements: suggestions.length,
    );
  }

  @override
  Future<void> approveSuggestion(int suggestionId) async {
    if (failApproval) {
      throw StateError('approval failed');
    }
    approvedIds.add(suggestionId);
    suggestions.removeWhere((suggestion) => suggestion.id == suggestionId);
  }

  @override
  Future<void> rejectSuggestion(int suggestionId, String reason) async {
    rejectedSuggestions.add((suggestionId, reason));
    suggestions.removeWhere((suggestion) => suggestion.id == suggestionId);
  }
}

Suggestion _suggestion(int id) {
  return Suggestion(
    id: id,
    fieldName: 'name',
    proposedValue: '"Suggestion $id"',
    status: SuggestionStatus.pending,
  );
}

void main() {
  test('loads pending suggestions and navigates between pages', () async {
    final repository = _MemorySuggestionRepository(
      List.generate(11, (index) => _suggestion(index + 1)),
    );
    final container = ProviderContainer(
      overrides: [suggestionRepositoryProvider.overrideWithValue(repository)],
    );
    addTearDown(container.dispose);

    final firstPage = await container.read(suggestionViewModelProvider.future);
    expect(firstPage.suggestions, hasLength(10));
    expect(firstPage.pageIndex, 0);
    expect(firstPage.totalPages, 2);

    await container.read(suggestionViewModelProvider.notifier).nextPage();
    final secondPage = container.read(suggestionViewModelProvider).requireValue;
    expect(secondPage.suggestions.single.id, 11);
    expect(secondPage.pageIndex, 1);

    await container.read(suggestionViewModelProvider.notifier).previousPage();
    expect(
      container.read(suggestionViewModelProvider).requireValue.pageIndex,
      0,
    );
  });

  test('approves suggestion then refreshes the pending list', () async {
    final repository = _MemorySuggestionRepository([
      _suggestion(1),
      _suggestion(2),
    ]);
    final container = ProviderContainer(
      overrides: [suggestionRepositoryProvider.overrideWithValue(repository)],
    );
    addTearDown(container.dispose);
    await container.read(suggestionViewModelProvider.future);

    await container
        .read(suggestionViewModelProvider.notifier)
        .approveSuggestion(1);

    final state = container.read(suggestionViewModelProvider).requireValue;
    expect(repository.approvedIds, [1]);
    expect(state.suggestions.map((suggestion) => suggestion.id), [2]);
    expect(state.processingIds, isEmpty);
  });

  test('rejects suggestion with reason then refreshes the pending list', () async {
    final repository = _MemorySuggestionRepository([_suggestion(1)]);
    final container = ProviderContainer(
      overrides: [suggestionRepositoryProvider.overrideWithValue(repository)],
    );
    addTearDown(container.dispose);
    await container.read(suggestionViewModelProvider.future);

    await container
        .read(suggestionViewModelProvider.notifier)
        .rejectSuggestion(1, 'Insufficient evidence');

    final state = container.read(suggestionViewModelProvider).requireValue;
    expect(repository.rejectedSuggestions, [(1, 'Insufficient evidence')]);
    expect(state.suggestions, isEmpty);
    expect(state.processingIds, isEmpty);
  });

  test('clears processing state and rethrows when an approval fails', () async {
    final repository = _MemorySuggestionRepository([_suggestion(1)])
      ..failApproval = true;
    final container = ProviderContainer(
      overrides: [suggestionRepositoryProvider.overrideWithValue(repository)],
    );
    addTearDown(container.dispose);
    await container.read(suggestionViewModelProvider.future);

    await expectLater(
      container
          .read(suggestionViewModelProvider.notifier)
          .approveSuggestion(1),
      throwsA(isA<StateError>()),
    );

    final state = container.read(suggestionViewModelProvider).requireValue;
    expect(state.suggestions, hasLength(1));
    expect(state.processingIds, isEmpty);
  });
}
