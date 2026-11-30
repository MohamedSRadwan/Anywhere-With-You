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

  Future<List<FavoritePlace>> fetchFavoritePlaces() async {
    try {
      final response = await _apiClient.get('/users/favorites');
      final data = response.data;
      if (data is! List) throw const ProfileRequestException();
      try {
        return data.map((item) {
          if (item is! Map) {
            throw const FormatException('Invalid favorite-place item');
          }
          return FavoritePlace.fromJson(Map<String, dynamic>.from(item));
        }).toList();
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
