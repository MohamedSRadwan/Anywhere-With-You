import 'package:anywhere_with_you/features/contribute/data/models/contribution_item.dart';
import 'package:anywhere_with_you/features/contribute/data/models/fare_change_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/problem_report_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/route_suggestion_draft.dart';
import 'package:anywhere_with_you/features/contribute/data/models/terminal_suggestion_draft.dart';

/// Abstraction for reading and submitting map contributions.
abstract class ContributeRepository {
  Future<PaginatedContributions> getMyContributions({
    required int page,
    int pageSize = 3,
  });

  Future<int> getTotalContributorsCount();

  Future<ContributionItem> submitRouteSuggestion(RouteSuggestionDraft draft);

  Future<ContributionItem> submitTerminalSuggestion(
    TerminalSuggestionDraft draft,
  );

  Future<ContributionItem> submitFareChange(FareChangeDraft draft);

  Future<ContributionItem> submitProblemReport(ProblemReportDraft draft);
}
