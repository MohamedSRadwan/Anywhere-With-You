import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/features/contribute/data/models/contribution_item.dart';
import 'package:anywhere_with_you/features/contribute/data/models/fare_change_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/problem_report_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/repositories/contribute_repository.dart';
import 'package:anywhere_with_you/features/contribute/data/repositories/mock_contribute_repository.dart';

final contributeRepositoryProvider = Provider<ContributeRepository>(
  (ref) => MockContributeRepository(),
);

final totalContributorsProvider = FutureProvider<int>((ref) {
  return ref.read(contributeRepositoryProvider).getTotalContributorsCount();
});

final myContributionsProvider =
    AsyncNotifierProvider<MyContributionsNotifier, PaginatedContributions>(
      MyContributionsNotifier.new,
    );

class MyContributionsNotifier extends AsyncNotifier<PaginatedContributions> {
  static const int defaultPageSize = 3;

  int _currentPage = 1;

  @override
  Future<PaginatedContributions> build() {
    return ref
        .read(contributeRepositoryProvider)
        .getMyContributions(page: _currentPage, pageSize: defaultPageSize);
  }

  Future<void> goToPage(int page) async {
    final currentTotalPages = state.value?.totalPages ?? 1;
    final target = page.clamp(1, currentTotalPages);
    if (target == _currentPage && state.hasValue) return;
    _currentPage = target;
    state = const AsyncLoading();
    state = await AsyncValue.guard(
      () => ref
          .read(contributeRepositoryProvider)
          .getMyContributions(page: _currentPage, pageSize: defaultPageSize),
    );
  }

  Future<void> nextPage() async {
    final current = state.value;
    if (current == null || current.page >= current.totalPages) return;
    await goToPage(current.page + 1);
  }

  Future<void> previousPage() async {
    final current = state.value;
    if (current == null || current.page <= 1) return;
    await goToPage(current.page - 1);
  }

  Future<void> refreshFirstPage() async {
    _currentPage = 1;
    state = const AsyncLoading();
    state = await AsyncValue.guard(
      () => ref
          .read(contributeRepositoryProvider)
          .getMyContributions(page: 1, pageSize: defaultPageSize),
    );
    ref.invalidate(totalContributorsProvider);
  }

  Future<void> submitFareChange(FareChangeDraft draft) async {
    await ref.read(contributeRepositoryProvider).submitFareChange(draft);
    await refreshFirstPage();
  }

  Future<void> submitProblemReport(ProblemReportDraft draft) async {
    await ref.read(contributeRepositoryProvider).submitProblemReport(draft);
    await refreshFirstPage();
  }
}
