/// Reason category for a map problem report.
enum ProblemReason {
  wrongRoute,
  wrongFare,
  closedTerminal,
  other,
}

/// Payload submitted when reporting a map or transit problem.
class ProblemReportDraft {
  const ProblemReportDraft({
    required this.reason,
    required this.details,
  });

  final ProblemReason reason;
  final String details;
}
