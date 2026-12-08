import '../models/suggestion.dart';

abstract interface class SuggestionRepository {
  Future<SuggestionPageData> getPendingSuggestions({
    required int page,
    required int pageSize,
  });

  Future<void> approveSuggestion(int suggestionId);

  Future<void> rejectSuggestion(int suggestionId, String reason);
}