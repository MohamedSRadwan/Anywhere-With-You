import 'package:anywhere_with_you/features/profilepage/data/profile_repository.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../models/favorite_place.dart';
import 'profile_state.dart';

final profileViewModelProvider =
    AsyncNotifierProvider<ProfileViewModel, ProfileState>(ProfileViewModel.new);

class ProfileViewModel extends AsyncNotifier<ProfileState> {
  @override
  Future<ProfileState> build() async {
    final favoritePlaces = await ref
        .read(profileRepositoryProvider)
        .fetchFavoritePlaces();
    return ProfileState(favoritePlaces: favoritePlaces);
  }

  Future<void> editPlace(FavoritePlace place) async {
    final current = _beginMutation();
    if (current == null) return;
    try {
      await ref.read(profileRepositoryProvider).updateFavoritePlace(place);
      state = AsyncData(
        current.copyWith(
          favoritePlaces: [
            for (final favoritePlace in current.favoritePlaces)
              if (favoritePlace.id == place.id) place else favoritePlace,
          ],
        ),
      );
    } catch (error, stackTrace) {
      _restoreAfterFailure(current, error, stackTrace);
      rethrow;
    }
  }

  Future<void> addPlace(FavoritePlace place) async {
    final current = _beginMutation();
    if (current == null) return;
    try {
      final repository = ref.read(profileRepositoryProvider);
      await repository.addPlaceToFavorites(place);
      final favoritePlaces = await repository.fetchFavoritePlaces();
      state = AsyncData(ProfileState(favoritePlaces: favoritePlaces));
    } catch (error, stackTrace) {
      _restoreAfterFailure(current, error, stackTrace);
      rethrow;
    }
  }

  Future<void> deletePlace(FavoritePlace place) async {
    final current = _beginMutation();
    if (current == null) return;
    try {
      await ref
          .read(profileRepositoryProvider)
          .removePlaceFromFavorites(place.id);
      state = AsyncData(
        ProfileState(
          favoritePlaces: [
            for (final favoritePlace in current.favoritePlaces)
              if (favoritePlace.id != place.id) favoritePlace,
          ],
        ),
      );
    } catch (error, stackTrace) {
      _restoreAfterFailure(current, error, stackTrace);
      rethrow;
    }
  }

  ProfileState? _beginMutation() {
    final current = state.asData?.value;
    if (current == null || current.isMutating) return null;
    state = AsyncData(current.copyWith(isMutating: true));
    return current;
  }

  void _restoreAfterFailure(
    ProfileState current,
    Object error,
    StackTrace stackTrace,
  ) {
    state = error is ProfileUnauthorizedException
        ? AsyncError(error, stackTrace)
        : AsyncData(current);
  }
}
