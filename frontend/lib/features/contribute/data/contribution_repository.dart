import 'package:anywhere_with_you/features/contribute/models/contribution.dart';

abstract interface class ContributionRepository {
  Future<List<Contribution>> fetchMyContributions();
}
