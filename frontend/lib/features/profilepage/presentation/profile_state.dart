import '../models/favorite_place.dart';

class ProfileState {
  const ProfileState({
    this.favoritePlaces = const [],
    this.page = 0,
    this.totalPages = 0,
    this.isMutating = false,
  });

  final List<FavoritePlace> favoritePlaces;
  final int page;
  final int totalPages;
  final bool isMutating;

  ProfileState copyWith({
    List<FavoritePlace>? favoritePlaces,
    int? page,
    int? totalPages,
    bool? isMutating,
  }) {
    return ProfileState(
      favoritePlaces: favoritePlaces ?? this.favoritePlaces,
      page: page ?? this.page,
      totalPages: totalPages ?? this.totalPages,
      isMutating: isMutating ?? this.isMutating,
    );
  }
}
