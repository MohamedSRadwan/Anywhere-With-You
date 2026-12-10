import 'package:anywhere_with_you/features/contribute/data/contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/data/mock_contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

final contributionRepositoryProvider = Provider<ContributionRepository>((ref) {
  return MockContributionRepository();
});

final myContributionsProvider = FutureProvider<List<Contribution>>((ref) {
  return ref.watch(contributionRepositoryProvider).fetchMyContributions();
});
