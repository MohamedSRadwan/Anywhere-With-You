import 'package:anywhere_with_you/features/contribute/data/models/contribution_item.dart';
import 'package:anywhere_with_you/features/contribute/data/models/fare_change_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/problem_report_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/terminal_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/repositories/contribute_repository.dart';

/// In-memory repository seeded with realistic Alexandria contributions.
class MockContributeRepository implements ContributeRepository {
  MockContributeRepository({DateTime? now}) {
    final anchor = now ?? DateTime.now();
    _items.addAll([
      ContributionItem(
        id: 'seed-1',
        title: 'خط سموحة – المنشية',
        type: ContributionType.route,
        status: ContributionStatus.pending,
        createdAt: anchor.subtract(const Duration(days: 1)),
      ),
      ContributionItem(
        id: 'seed-2',
        title: 'تعديل أجرة طريق الحرية',
        type: ContributionType.fareChange,
        status: ContributionStatus.pending,
        createdAt: anchor.subtract(const Duration(days: 2)),
      ),
      ContributionItem(
        id: 'seed-3',
        title: 'صورة إشارة تونايه – الكورنيش',
        type: ContributionType.handGesture,
        status: ContributionStatus.approved,
        createdAt: anchor.subtract(const Duration(days: 5)),
      ),
      ContributionItem(
        id: 'seed-4',
        title: 'موقف سيدي جابر للمشاريع',
        type: ContributionType.terminal,
        status: ContributionStatus.approved,
        createdAt: anchor.subtract(const Duration(days: 6)),
      ),
      ContributionItem(
        id: 'seed-5',
        title: 'بلاغ: موقف محطة الرمل مقفول',
        type: ContributionType.problemReport,
        status: ContributionStatus.pending,
        createdAt: anchor.subtract(const Duration(days: 8)),
      ),
      ContributionItem(
        id: 'seed-6',
        title: 'خط المندرة – محطة مصر',
        type: ContributionType.route,
        status: ContributionStatus.approved,
        createdAt: anchor.subtract(const Duration(days: 10)),
      ),
      ContributionItem(
        id: 'seed-7',
        title: 'تعديل أجرة اتوبيس الكورنيش',
        type: ContributionType.fareChange,
        status: ContributionStatus.rejected,
        createdAt: anchor.subtract(const Duration(days: 12)),
      ),
      ContributionItem(
        id: 'seed-8',
        title: 'موقف العجمي للتكاتك',
        type: ContributionType.terminal,
        status: ContributionStatus.approved,
        createdAt: anchor.subtract(const Duration(days: 14)),
      ),
    ]);
  }

  final List<ContributionItem> _items = [];
  int _contributorsCount = 1240;
  int _nextId = 9;

  @override
  Future<PaginatedContributions> getMyContributions({
    required int page,
    int pageSize = 3,
  }) async {
    final safePage = page < 1 ? 1 : page;
    final start = (safePage - 1) * pageSize;
    if (start >= _items.length) {
      return PaginatedContributions(
        items: const [],
        page: safePage,
        pageSize: pageSize,
        totalItems: _items.length,
      );
    }
    final end = (start + pageSize).clamp(0, _items.length);
    return PaginatedContributions(
      items: List.unmodifiable(_items.sublist(start, end)),
      page: safePage,
      pageSize: pageSize,
      totalItems: _items.length,
    );
  }

  @override
  Future<int> getTotalContributorsCount() async => _contributorsCount;

  @override
  Future<ContributionItem> submitRouteSuggestion(
    RouteSuggestionDraft draft,
  ) async {
    return _prepend(
      title: draft.routeName.trim(),
      type: ContributionType.route,
    );
  }

  @override
  Future<ContributionItem> submitTerminalSuggestion(
    TerminalSuggestionDraft draft,
  ) async {
    return _prepend(
      title: draft.terminalName.trim(),
      type: ContributionType.terminal,
    );
  }

  @override
  Future<ContributionItem> submitFareChange(FareChangeDraft draft) async {
    return _prepend(
      title: draft.routeOrRoadName.trim(),
      type: ContributionType.fareChange,
    );
  }

  @override
  Future<ContributionItem> submitProblemReport(ProblemReportDraft draft) async {
    final summary = draft.details.trim();
    return _prepend(
      title: summary.length > 40 ? '${summary.substring(0, 40)}...' : summary,
      type: ContributionType.problemReport,
    );
  }

  ContributionItem _prepend({
    required String title,
    required ContributionType type,
  }) {
    final item = ContributionItem(
      id: 'local-${_nextId++}',
      title: title,
      type: type,
      status: ContributionStatus.pending,
      createdAt: DateTime.now(),
    );
    _items.insert(0, item);
    _contributorsCount += 1;
    return item;
  }
}
