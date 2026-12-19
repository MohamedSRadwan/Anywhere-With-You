// lib/features/profilepage/presentation/user_profile_provider.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/services/auth_storage.dart';

import '../data/profile_repository.dart';

/// Server-side profile (username + email). Kept separate from
/// ProfileViewModel, which only holds the favorite places.
final userProfileProvider =
    AsyncNotifierProvider<UserProfileNotifier, UserProfile>(
      UserProfileNotifier.new,
    );

class UserProfileNotifier extends AsyncNotifier<UserProfile> {
  @override
  Future<UserProfile> build() async {
    // After logout (or a failed token refresh) the tokens are gone, so skip
    // the network call and report an expired session straight away.
    if (!await ref.read(authStorageProvider).hasAuthData()) {
      throw const ProfileUnauthorizedException();
    }
    return ref.read(profileRepositoryProvider).fetchProfile();
  }

  /// Throws on failure; the caller (the edit dialog) decides what to show,
  /// so a failed save doesn't replace the loaded profile with an error state.
  Future<void> updateUsername(String username) async {
    final updated = await ref
        .read(profileRepositoryProvider)
        .updateUsername(username);

    // Keep the locally stored copy in sync for anything reading it.
    await ref.read(authStorageProvider).updateUsername(updated.username);
    ref.invalidate(storedAuthDataProvider);

    state = AsyncData(updated);
  }
}
