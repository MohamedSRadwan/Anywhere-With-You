import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';

import '../data/models/suggestion.dart';
import '../data/repository/remote_suggestion_repository.dart';
import '../data/repository/suggestion_repository.dart';

final suggestionRepositoryProvider = Provider<SuggestionRepository>(
  (ref) => RemoteSuggestionRepository(
    ref.read(authRepositoryProvider).apiClient,
  ),
);

final suggestionViewModelProvider =
    AsyncNotifierProvider<SuggestionViewModel, SuggestionReviewState>(
      SuggestionViewModel.new,
    );

class SuggestionReviewState {
  const SuggestionReviewState({
    required this.suggestions,
    required this.pageIndex,
    required this.totalPages,
    required this.totalElements,
    this.processingIds = const {},
  });

  final List<Suggestion> suggestions;
  final int pageIndex;
  final int totalPages;
  final int totalElements;
  final Set<int> processingIds;

  SuggestionReviewState copyWith({
    List<Suggestion>? suggestions,
    int? pageIndex,
    int? totalPages,
    int? totalElements,
    Set<int>? processingIds,
  }) {
    return SuggestionReviewState(
      suggestions: suggestions ?? this.suggestions,
      pageIndex: pageIndex ?? this.pageIndex,
      totalPages: totalPages ?? this.totalPages,
      totalElements: totalElements ?? this.totalElements,
      processingIds: processingIds ?? this.processingIds,
    );
  }
}

class SuggestionViewModel extends AsyncNotifier<SuggestionReviewState> {
  static const int pageSize = 10;

  int _pageIndex = 0;

  @override
  Future<SuggestionReviewState> build() => _loadPage(0);

  Future<SuggestionReviewState> _loadPage(int pageIndex) async {
    final repository = ref.read(suggestionRepositoryProvider);
    var result = await repository.getPendingSuggestions(
      page: pageIndex,
      pageSize: pageSize,
    );
    if (result.totalPages == 0 && pageIndex != 0) {
      result = await repository.getPendingSuggestions(page: 0, pageSize: pageSize);
    } else if (result.totalPages > 0 && pageIndex >= result.totalPages) {
      result = await repository.getPendingSuggestions(
        page: result.totalPages - 1,
        pageSize: pageSize,
      );
    }
    _pageIndex = result.totalPages == 0 ? 0 : result.pageIndex;
    return SuggestionReviewState(
      suggestions: result.suggestions,
      pageIndex: result.pageIndex,
      totalPages: result.totalPages,
      totalElements: result.totalElements,
    );
  }

  Future<void> refresh() async {
    final pageIndex = state.value?.pageIndex ?? _pageIndex;
    state = await AsyncValue.guard(() => _loadPage(pageIndex));
  }

  Future<void> goToPage(int pageIndex) async {
    final current = state.value;
    if (current == null ||
        pageIndex < 0 ||
        pageIndex >= current.totalPages ||
        pageIndex == current.pageIndex) {
      return;
    }
    state = const AsyncLoading();
    state = await AsyncValue.guard(() => _loadPage(pageIndex));
  }

  Future<void> nextPage() async {
    final current = state.value;
    if (current != null) {
      await goToPage(current.pageIndex + 1);
    }
  }

  Future<void> previousPage() async {
    final current = state.value;
    if (current != null) {
      await goToPage(current.pageIndex - 1);
    }
  }

  Future<void> approveSuggestion(int suggestionId) {
    return _review(
      suggestionId,
      () => ref.read(suggestionRepositoryProvider)
          .approveSuggestion(suggestionId),
    );
  }

  Future<void> rejectSuggestion(int suggestionId, String reason) {
    return _review(
      suggestionId,
      () => ref.read(suggestionRepositoryProvider)
          .rejectSuggestion(suggestionId, reason),
    );
  }

  Future<void> _review(int suggestionId, Future<void> Function() action) async {
    final current = state.value;
    if (current == null || current.processingIds.contains(suggestionId)) {
      return;
    }
    state = AsyncData(
      current.copyWith(
        processingIds: {...current.processingIds, suggestionId},
      ),
    );

    try {
      await action();
      state = AsyncData(await _loadPage(current.pageIndex));
    } catch (error, stackTrace) {
      final latest = state.value;
      if (latest != null) {
        state = AsyncData(
          latest.copyWith(
            processingIds: latest.processingIds
                .where((id) => id != suggestionId)
                .toSet(),
          ),
        );
      }
      Error.throwWithStackTrace(error, stackTrace);
    }
  }
}