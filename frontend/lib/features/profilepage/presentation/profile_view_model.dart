import 'package:anywhere_with_you/features/profilepage/data/profile_repository.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../models/favorite_place.dart';
import 'profile_state.dart';

final profileViewModelProvider =
    AsyncNotifierProvider<ProfileViewModel, ProfileState>(ProfileViewModel.new);

class ProfileViewModel extends AsyncNotifier<ProfileState> {
  static const int pageSize = 5;

  @override
  Future<ProfileState> build() => _fetchPage(0);

  Future<ProfileState> _fetchPage(int page) async {
    final result = await ref
        .read(profileRepositoryProvider)
        .fetchFavoritePlaces(page: page, size: pageSize);
    return ProfileState(
      favoritePlaces: result.content,
      page: result.number,
      totalPages: result.totalPages,
    );
  }

  Future<void> goToPage(int page) async {
    final current = state.asData?.value;
    if (current == null ||
        current.isMutating ||
        page < 0 ||
        page >= current.totalPages ||
        page == current.page) {
      return;
    }

    state = await AsyncValue.guard(() => _fetchPage(page));
  }

  Future<void> previousPage() async {
    final current = state.asData?.value;
    if (current != null) await goToPage(current.page - 1);
  }

  Future<void> nextPage() async {
    final current = state.asData?.value;
    if (current != null) await goToPage(current.page + 1);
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
      state = AsyncData(await _fetchPage(current.page));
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
      final refreshed = await _fetchPage(current.page);
      state = AsyncData(
        refreshed.favoritePlaces.isEmpty && current.page > 0
            ? await _fetchPage(current.page - 1)
            : refreshed,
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
