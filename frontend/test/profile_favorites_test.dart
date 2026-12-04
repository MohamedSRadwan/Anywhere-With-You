import 'package:anywhere_with_you/features/profilepage/data/profile_repository.dart';
import 'package:anywhere_with_you/features/profilepage/models/favorite_place.dart';
import 'package:anywhere_with_you/features/profilepage/presentation/profile_view_model.dart';
import 'package:anywhere_with_you/features/home/domain/entities/geo_point.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('converts favorite-place types to and from the API enum casing', () {
    expect(FavoritePlaceType.home.apiValue, 'HOME');
    expect(FavoritePlaceType.fromApiValue('HOME'), FavoritePlaceType.home);
  });

  test(
    'maps favorite-place fields and coordinates to the backend DTO shape',
    () {
      const place = FavoritePlace(
        id: 'home-id',
        name: 'Home',
        location: GeoPoint(latitude: 31.2, longitude: 29.9),
        type: FavoritePlaceType.home,
      );

      expect(place.toRequestJson(), {
        'name': 'Home',
        'location': {'x': 29.9, 'y': 31.2},
        'type': 'HOME',
      });

      final decoded = FavoritePlace.fromJson({
        'id': 'home-id',
        'name': 'Home',
        'location': {'x': 29.9, 'y': 31.2},
        'type': 'HOME',
      });
      expect(decoded.id, 'home-id');
      expect(decoded.name, 'Home');
      expect(decoded.location.latitude, 31.2);
      expect(decoded.location.longitude, 29.9);
      expect(decoded.type, FavoritePlaceType.home);
    },
  );

  test('rejects invalid favorite-place response coordinates', () {
    expect(
      () => FavoritePlace.fromJson({
        'id': 'home-id',
        'name': 'Home',
        'location': {'x': 200, 'y': 31.2},
        'type': 'HOME',
      }),
      throwsFormatException,
    );
  });

  test(
    'loads favorites and persists add and delete through the repository',
    () async {
      const home = FavoritePlace(
        id: 'home-id',
        name: 'Home',
        location: GeoPoint(latitude: 31.2, longitude: 29.9),
        type: FavoritePlaceType.home,
      );
      const work = FavoritePlace(
        id: 'work-id',
        name: 'Work',
        location: GeoPoint(latitude: 31.2, longitude: 29.9),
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
        name: 'Office',
        location: GeoPoint(latitude: 31.2, longitude: 29.9),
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

  test('loads next and previous favorite-place pages', () async {
    final favoritePlaces = List.generate(
      6,
      (index) => FavoritePlace(
        id: 'place-$index',
        name: 'Place $index',
        location: const GeoPoint(latitude: 31.2, longitude: 29.9),
        type: FavoritePlaceType.other,
      ),
    );
    final repository = _FakeProfileRepository(favoritePlaces);
    final container = ProviderContainer(
      overrides: [profileRepositoryProvider.overrideWithValue(repository)],
    );
    addTearDown(container.dispose);

    final viewModel = container.read(profileViewModelProvider.notifier);
    final firstPage = await container.read(profileViewModelProvider.future);
    expect(firstPage.favoritePlaces, favoritePlaces.take(5));
    expect(firstPage.totalPages, 2);

    await viewModel.nextPage();
    final secondPage = container.read(profileViewModelProvider).requireValue;
    expect(secondPage.page, 1);
    expect(secondPage.favoritePlaces, [favoritePlaces.last]);

    await viewModel.previousPage();
    expect(container.read(profileViewModelProvider).requireValue.page, 0);
  });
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
  Future<FavoritePlacesPage> fetchFavoritePlaces({
    int page = 0,
    int size = 10,
  }) async {
    final start = page * size;
    final end = (start + size).clamp(0, favoritePlaces.length).toInt();
    final totalPages = (favoritePlaces.length / size).ceil();
    return FavoritePlacesPage(
      content: favoritePlaces.sublist(start.clamp(0, end).toInt(), end),
      number: page,
      totalPages: totalPages,
    );
  }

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
