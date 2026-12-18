import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:freezed_annotation/freezed_annotation.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/remote_route_contribution_repository.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/route_contribution_repository.dart';
import 'package:anywhere_with_you/features/home/presentation/providers/route_providers.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';

part 'route_contribution_provider.freezed.dart';

final routeContributionRepositoryProvider =
    Provider<RouteContributionRepository>(
      (ref) => RemoteRouteContributionRepository(
        ref.read(authRepositoryProvider).apiClient,
      ),
    );

@freezed
abstract class RouteContributionReviewState
    with _$RouteContributionReviewState {
  const factory RouteContributionReviewState({
    required List<RouteContribution> contributions,
    required int pageIndex,
    required int totalPages,
    required int totalElements,
    @Default(RouteContributionSort.newest) RouteContributionSort sort,
    @Default(<String>{}) Set<String> processingIds,
  }) = _RouteContributionReviewState;
}

final routeContributionReviewProvider =
    AsyncNotifierProvider<
      RouteContributionReviewNotifier,
      RouteContributionReviewState
    >(RouteContributionReviewNotifier.new);

class RouteContributionReviewNotifier
    extends AsyncNotifier<RouteContributionReviewState> {
  static const int pageSize = 10;

  RouteContributionSort _sort = RouteContributionSort.newest;
  int _pageIndex = 0;

  @override
  Future<RouteContributionReviewState> build() async {
    final auth = await ref.watch(storedAuthDataProvider.future);
    if (auth == null) {
      return const RouteContributionReviewState(
        contributions: [],
        pageIndex: 0,
        totalPages: 0,
        totalElements: 0,
      );
    }
    return _loadPage(0);
  }

  Future<RouteContributionReviewState> _loadPage(int pageIndex) async {
    final repository = ref.read(routeContributionRepositoryProvider);
    var result = await repository.getPendingContributions(
      page: pageIndex,
      pageSize: pageSize,
    );
    if (result.totalPages == 0 && pageIndex != 0) {
      result = await repository.getPendingContributions(
        page: 0,
        pageSize: pageSize,
      );
    } else if (result.totalPages > 0 && pageIndex >= result.totalPages) {
      result = await repository.getPendingContributions(
        page: result.totalPages - 1,
        pageSize: pageSize,
      );
    }
    _pageIndex = result.totalPages == 0 ? 0 : result.pageIndex;
    return RouteContributionReviewState(
      contributions: _sorted(result.contributions, _sort),
      pageIndex: result.pageIndex,
      totalPages: result.totalPages,
      totalElements: result.totalElements,
      sort: _sort,
    );
  }

  Future<void> refresh() async {
    final pageIndex = state.value?.pageIndex ?? _pageIndex;
    state = await AsyncValue.guard(() => _loadPage(pageIndex));
  }

  Future<void> setSort(RouteContributionSort sort) async {
    final current = state.value;
    if (current == null || current.sort == sort) {
      return;
    }
    _sort = sort;
    state = AsyncData(
      current.copyWith(
        sort: sort,
        contributions: _sorted(current.contributions, sort),
      ),
    );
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

  Future<void> applyContribution(String contributionId) async {
    await _review(
      contributionId,
      () => ref
          .read(routeContributionRepositoryProvider)
          .applyContribution(contributionId),
    );
    ref.invalidate(allRoutesProvider);
  }

  Future<void> rejectContribution(String contributionId, String reason) {
    return _review(
      contributionId,
      () => ref
          .read(routeContributionRepositoryProvider)
          .rejectContribution(contributionId, reason),
    );
  }

  Future<void> _review(
    String contributionId,
    Future<void> Function() action,
  ) async {
    final current = state.value;
    if (current == null || current.processingIds.contains(contributionId)) {
      return;
    }
    state = AsyncData(
      current.copyWith(
        processingIds: {...current.processingIds, contributionId},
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
                .where((id) => id != contributionId)
                .toSet(),
          ),
        );
      }
      Error.throwWithStackTrace(error, stackTrace);
    }
  }

  List<RouteContribution> _sorted(
    List<RouteContribution> contributions,
    RouteContributionSort sort,
  ) {
    final sorted = List<RouteContribution>.of(contributions);
    switch (sort) {
      case RouteContributionSort.newest:
        sorted.sort((a, b) => b.createdAt.compareTo(a.createdAt));
        break;
      case RouteContributionSort.oldest:
        sorted.sort((a, b) => a.createdAt.compareTo(b.createdAt));
        break;
      case RouteContributionSort.type:
        sorted.sort((a, b) {
          final byType = a.type.compareTo(b.type);
          return byType != 0 ? byType : b.createdAt.compareTo(a.createdAt);
        });
        break;
    }
    return List.unmodifiable(sorted);
  }
}
