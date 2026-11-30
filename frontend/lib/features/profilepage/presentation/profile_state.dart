import '../models/favorite_place.dart';

class ProfileState {
  const ProfileState({this.favoritePlaces = const [], this.isMutating = false});

  final List<FavoritePlace> favoritePlaces;
  final bool isMutating;

  ProfileState copyWith({
    List<FavoritePlace>? favoritePlaces,
    bool? isMutating,
  }) {
    return ProfileState(
      favoritePlaces: favoritePlaces ?? this.favoritePlaces,
      isMutating: isMutating ?? this.isMutating,
    );
  }
}
