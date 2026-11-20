import '../models/favorite_place.dart';

class ProfileState {
  const ProfileState({
    this.favoritePlaces = const [
      FavoritePlace(
        id: '1',
        title: 'البيت',
        subtitle: 'سموحة، الإسكندرية',
        type: FavoritePlaceType.home,
      ),
      FavoritePlace(
        id: '2',
        title: 'الشغل',
        subtitle: 'محطة الرمل، الإسكندرية',
        type: FavoritePlaceType.work,
      ),
      FavoritePlace(
        id: '3',
        title: 'الكلية',
        subtitle: 'الشاطبي، الإسكندرية',
        type: FavoritePlaceType.other,
      ),
    ],
  });

  final List<FavoritePlace> favoritePlaces;

  ProfileState copyWith({List<FavoritePlace>? favoritePlaces}) {
    return ProfileState(favoritePlaces: favoritePlaces ?? this.favoritePlaces);
  }
}
