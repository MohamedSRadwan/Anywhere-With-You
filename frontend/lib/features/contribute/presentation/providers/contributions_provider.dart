import 'package:anywhere_with_you/features/contribute/data/contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/data/remote_contribution_repository.dart';
import 'package:anywhere_with_you/features/contribute/models/contribution.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

final contributionRepositoryProvider = Provider<ContributionRepository>((ref) {
  // Reuse the ApiClient owned by AuthRepository so token refresh stays
  // single-flight across concurrent authenticated requests.
  return RemoteContributionRepository(
    ref.read(authRepositoryProvider).apiClient,
  );
});

final myContributionsProvider = FutureProvider<List<Contribution>>((ref) {
  return ref.watch(contributionRepositoryProvider).fetchMyContributions();
});
