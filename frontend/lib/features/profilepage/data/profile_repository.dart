// lib/features/profilepage/data/profile_repository.dart
import 'package:anywhere_with_you/features/profilepage/models/favorite_place.dart';
import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/login/model/auth_repository.dart';

final profileRepositoryProvider = Provider<ProfileRepository>((ref) {
  // Reuse the ApiClient owned by AuthRepository so token refresh stays
  // single-flight (a second client would have its own _refreshFuture and two
  // parallel refreshes could invalidate each other's refresh token).
  return ProfileRepository(ref.read(authRepositoryProvider).apiClient);
});

class UserProfile {
  const UserProfile({required this.username, required this.email});

  final String username;
  final String email;
}

/// The request still got a 401 after ApiClient tried to refresh the token
/// (expired session or the account no longer exists).
class ProfileUnauthorizedException implements Exception {
  const ProfileUnauthorizedException();
}

/// Any other failure: network error, 4xx/5xx, unexpected response shape.
class ProfileRequestException implements Exception {
  const ProfileRequestException();
}

class FavoritePlacesPage {
  const FavoritePlacesPage({
    required this.content,
    required this.number,
    required this.totalPages,
  });

  final List<FavoritePlace> content;
  final int number;
  final int totalPages;
}

class ProfileRepository {
  ProfileRepository(this._apiClient);

  final ApiClient _apiClient;

  static const _path = '/users/profile';

  Future<UserProfile> fetchProfile() async {
    try {
      final response = await _apiClient.get(_path);
      return _parse(response);
    } on DioException catch (error) {
      throw _toFailure(error);
    }
  }

  Future<UserProfile> updateUsername(String username) async {
    try {
      final response = await _apiClient.patch(
        _path,
        data: {'username': username},
      );
      return _parse(response);
    } on DioException catch (error) {
      throw _toFailure(error);
    }
  }

  Future<void> addPlaceToFavorites(FavoritePlace fp) async {
    try {
      await _apiClient.post('/users/favorites', data: fp.toRequestJson());
    } on DioException catch (error) {
      throw _toFailure(error);
    }
  }

  Future<void> removePlaceFromFavorites(String placeId) async {
    try {
      await _apiClient.delete(
        '/users/favorites/${Uri.encodeComponent(placeId)}',
      );
    } on DioException catch (error) {
      throw _toFailure(error);
    }
  }

  Future<FavoritePlacesPage> fetchFavoritePlaces({
    int page = 0,
    int size = 10,
  }) async {
    if (page < 0) throw ArgumentError.value(page, 'page');
    if (size < 1) throw ArgumentError.value(size, 'size');

    try {
      final response = await _apiClient.get(
        '/users/favorites',
        queryParameters: {'page': page, 'size': size},
      );
      final data = response.data;
      if (data is! Map || data['content'] is! List || data['page'] is! Map) {
        throw const ProfileRequestException();
      }

      final pageData = data['page'] as Map;
      final number = pageData['number'];
      final totalPages = pageData['totalPages'];
      if (number is! num ||
          totalPages is! num ||
          number < 0 ||
          totalPages < 0) {
        throw const ProfileRequestException();
      }

      try {
        final content = (data['content'] as List).map((item) {
          if (item is! Map) {
            throw const FormatException('Invalid favorite-place item');
          }
          return FavoritePlace.fromJson(Map<String, dynamic>.from(item));
        }).toList();
        return FavoritePlacesPage(
          content: List.unmodifiable(content),
          number: number.toInt(),
          totalPages: totalPages.toInt(),
        );
      } on FormatException {
        throw const ProfileRequestException();
      }
    } on DioException catch (error) {
      throw _toFailure(error);
    }
  }

  Future<void> updateFavoritePlace(FavoritePlace fp) async {
    try {
      await _apiClient.patch(
        '/users/favorites',
        data: {'id': fp.id, ...fp.toRequestJson()},
      );
    } on DioException catch (error) {
      throw _toFailure(error);
    }
  }

  UserProfile _parse(Response response) {
    final data = response.data;
    if (data is! Map) throw const ProfileRequestException();
    final username = data['name'] ?? data['username'];
    final email = data['email'];
    if (username is! String || email is! String) {
      throw const ProfileRequestException();
    }
    return UserProfile(username: username, email: email);
  }

  Exception _toFailure(DioException error) {
    return error.response?.statusCode == 401
        ? const ProfileUnauthorizedException()
        : const ProfileRequestException();
  }
}
