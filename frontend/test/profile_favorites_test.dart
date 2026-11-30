import 'package:anywhere_with_you/features/profilepage/data/profile_repository.dart';
import 'package:anywhere_with_you/features/profilepage/models/favorite_place.dart';
import 'package:anywhere_with_you/features/profilepage/presentation/profile_view_model.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('converts favorite-place types to and from the API enum casing', () {
    expect(FavoritePlaceType.home.apiValue, 'HOME');
    expect(FavoritePlaceType.fromApiValue('HOME'), FavoritePlaceType.home);
  });

  test(
    'loads favorites and persists add and delete through the repository',
    () async {
      const home = FavoritePlace(
        id: 'home-id',
        title: 'Home',
        subtitle: 'Alexandria',
        type: FavoritePlaceType.home,
      );
      const work = FavoritePlace(
        id: 'work-id',
        title: 'Work',
        subtitle: 'Alexandria',
        type: FavoritePlaceType.work,
      );
      final repository = _FakeProfileRepository([home]);
      final container = ProviderContainer(
        overrides: [profileRepositoryProvider.overrideWithValue(repository)],
      );
      addTearDown(container.dispose);

      expect(
        (await container.read(profileViewModelProvider.future)).favoritePlaces,
        [home],
      );

      final viewModel = container.read(profileViewModelProvider.notifier);
      await viewModel.addPlace(work);
      expect(repository.addedPlaces, [work]);
      expect(
        container.read(profileViewModelProvider).requireValue.favoritePlaces,
        [home, work],
      );

      await viewModel.deletePlace(home);
      expect(repository.removedPlaceIds, ['home-id']);
      expect(
        container.read(profileViewModelProvider).requireValue.favoritePlaces,
        [work],
      );

      const updatedWork = FavoritePlace(
        id: 'work-id',
        title: 'Office',
        subtitle: 'Smouha',
        type: FavoritePlaceType.work,
      );
      await viewModel.editPlace(updatedWork);
      expect(repository.updatedPlaces, [updatedWork]);
      expect(
        container.read(profileViewModelProvider).requireValue.favoritePlaces,
        [updatedWork],
      );
    },
  );
}

class _FakeProfileRepository implements ProfileRepository {
  _FakeProfileRepository(this.favoritePlaces);

  final List<FavoritePlace> favoritePlaces;
  final addedPlaces = <FavoritePlace>[];
  final removedPlaceIds = <String>[];
  final updatedPlaces = <FavoritePlace>[];

  @override
  Future<void> addPlaceToFavorites(FavoritePlace place) async {
    addedPlaces.add(place);
    favoritePlaces.add(place);
  }

  @override
  Future<List<FavoritePlace>> fetchFavoritePlaces() async =>
      List.of(favoritePlaces);

  @override
  Future<UserProfile> fetchProfile() async =>
      const UserProfile(username: 'user', email: 'user@example.com');

  @override
  Future<void> removePlaceFromFavorites(String placeId) async {
    removedPlaceIds.add(placeId);
    favoritePlaces.removeWhere((place) => place.id == placeId);
  }

  @override
  Future<void> updateFavoritePlace(FavoritePlace place) async {
    updatedPlaces.add(place);
    final index = favoritePlaces.indexWhere(
      (favoritePlace) => favoritePlace.id == place.id,
    );
    favoritePlaces[index] = place;
  }

  @override
  Future<UserProfile> updateUsername(String username) async =>
      UserProfile(username: username, email: 'user@example.com');
}
