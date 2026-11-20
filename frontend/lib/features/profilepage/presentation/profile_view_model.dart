import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../models/favorite_place.dart';
import 'profile_state.dart';

final profileViewModelProvider =
    NotifierProvider<ProfileViewModel, ProfileState>(ProfileViewModel.new);

class ProfileViewModel extends Notifier<ProfileState> {
  @override
  ProfileState build() => const ProfileState();

  void openAddPlace() {
    // TODO: Open the add-place flow and persist the result.
  }

  void openEditPlace(FavoritePlace place) {
    // TODO: Open the edit-place flow and persist the result.
  }

  void addPlace(FavoritePlace place) {
    state = state.copyWith(favoritePlaces: [...state.favoritePlaces, place]);
  }

  void editPlace(FavoritePlace place) {
    state = state.copyWith(
      favoritePlaces: [
        for (final favoritePlace in state.favoritePlaces)
          if (favoritePlace.id == place.id) place else favoritePlace,
      ],
    );
  }

  void deletePlace(FavoritePlace place) {
    state = state.copyWith(
      favoritePlaces: [
        for (final favoritePlace in state.favoritePlaces)
          if (favoritePlace.id != place.id) favoritePlace,
      ],
    );
  }
}
