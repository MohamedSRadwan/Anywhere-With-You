import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';
import 'package:anywhere_with_you/features/admin/data/models/route_contribution.dart';
import 'package:anywhere_with_you/features/admin/data/repositories/route_contribution_repository.dart';
import 'package:anywhere_with_you/features/admin/presentation/providers/route_contribution_provider.dart';

class _MemoryRouteContributionRepository
    implements RouteContributionRepository {
  _MemoryRouteContributionRepository(this.contributions);

  final List<RouteContribution> contributions;
  final List<String> appliedIds = [];
  final List<(String, String)> rejectedContributions = [];

  @override
  Future<RouteContributionPageData> getPendingContributions({
    required int page,
    required int pageSize,
  }) async {
    final start = page * pageSize;
    final safeStart = start < contributions.length ? start : contributions.length;
    final end = (start + pageSize).clamp(0, contributions.length);
    return RouteContributionPageData(
      contributions: contributions.sublist(safeStart, end),
      pageIndex: page,
      totalPages: contributions.isEmpty
          ? 0
          : (contributions.length / pageSize).ceil(),
      totalElements: contributions.length,
    );
  }

  @override
  Future<void> applyContribution(String contributionId) async {
    appliedIds.add(contributionId);
    contributions.removeWhere((item) => item.id == contributionId);
  }

  @override
  Future<void> rejectContribution(String contributionId, String reason) async {
    rejectedContributions.add((contributionId, reason));
    contributions.removeWhere((item) => item.id == contributionId);
  }
}

RouteContribution _contribution(
  String id, {
  String type = 'ROUTE',
  required DateTime createdAt,
  String username = 'Mona Khaled',
}) {
  return RouteContribution(
    id: id,
    username: username,
    type: type,
    status: RouteContributionStatus.underReview,
    createdAt: createdAt,
    titleEn: 'Route $id',
  );
}

void main() {
  test('loads pending route contributions newest first', () async {
    final repository = _MemoryRouteContributionRepository([
      _contribution('1', createdAt: DateTime(2026, 12, 1)),
      _contribution('2', createdAt: DateTime(2026, 12, 3)),
    ]);
    final container = ProviderContainer(
      overrides: [
        storedAuthDataProvider.overrideWith(
          (ref) async => const StoredAuthData(
            username: 'admin',
            email: 'admin@awy.local',
            role: 'ADMIN',
          ),
        ),
        routeContributionRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);

    final state = await container.read(routeContributionReviewProvider.future);

    expect(state.contributions.map((item) => item.id), ['2', '1']);
    expect(state.totalElements, 2);
    expect(state.sort, RouteContributionSort.newest);
  });

  test('sorts by oldest, newest and type on the client', () async {
    final repository = _MemoryRouteContributionRepository([
      _contribution('route', type: 'ROUTE', createdAt: DateTime(2026, 12, 2)),
      _contribution('photo', type: 'PHOTO', createdAt: DateTime(2026, 12, 1)),
    ]);
    final container = ProviderContainer(
      overrides: [
        storedAuthDataProvider.overrideWith(
          (ref) async => const StoredAuthData(
            username: 'admin',
            email: 'admin@awy.local',
            role: 'ADMIN',
          ),
        ),
        routeContributionRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);
    await container.read(routeContributionReviewProvider.future);
    final notifier = container.read(routeContributionReviewProvider.notifier);

    await notifier.setSort(RouteContributionSort.oldest);
    expect(
      container.read(routeContributionReviewProvider).requireValue.contributions
          .map((item) => item.id),
      ['photo', 'route'],
    );

    await notifier.setSort(RouteContributionSort.type);
    expect(
      container.read(routeContributionReviewProvider).requireValue.contributions
          .map((item) => item.id),
      ['photo', 'route'],
    );
  });

  test('applies a contribution then refreshes the queue', () async {
    final repository = _MemoryRouteContributionRepository([
      _contribution('1', createdAt: DateTime(2026, 12, 1)),
      _contribution('2', createdAt: DateTime(2026, 12, 2)),
    ]);
    final container = ProviderContainer(
      overrides: [
        storedAuthDataProvider.overrideWith(
          (ref) async => const StoredAuthData(
            username: 'admin',
            email: 'admin@awy.local',
            role: 'ADMIN',
          ),
        ),
        routeContributionRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);
    await container.read(routeContributionReviewProvider.future);

    await container
        .read(routeContributionReviewProvider.notifier)
        .applyContribution('1');

    final state = container.read(routeContributionReviewProvider).requireValue;
    expect(repository.appliedIds, ['1']);
    expect(state.contributions.map((item) => item.id), ['2']);
    expect(state.processingIds, isEmpty);
  });

  test('rejects a contribution with a reason then refreshes the queue', () async {
    final repository = _MemoryRouteContributionRepository([
      _contribution('1', createdAt: DateTime(2026, 12, 1)),
    ]);
    final container = ProviderContainer(
      overrides: [
        storedAuthDataProvider.overrideWith(
          (ref) async => const StoredAuthData(
            username: 'admin',
            email: 'admin@awy.local',
            role: 'ADMIN',
          ),
        ),
        routeContributionRepositoryProvider.overrideWithValue(repository),
      ],
    );
    addTearDown(container.dispose);
    await container.read(routeContributionReviewProvider.future);

    await container
        .read(routeContributionReviewProvider.notifier)
        .rejectContribution('1', 'Path is inaccurate');

    final state = container.read(routeContributionReviewProvider).requireValue;
    expect(repository.rejectedContributions, [('1', 'Path is inaccurate')]);
    expect(state.contributions, isEmpty);
  });
}
