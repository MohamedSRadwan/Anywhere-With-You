import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:http/http.dart' as http;

/// Handles Google Sign-In and sends ID token to backend
class GoogleAuthService {
  // Pass a custom URL or client in tests; production uses BACKEND_API.
  GoogleAuthService({String? baseUrl, http.Client? client})
    : _baseUrl = (baseUrl ?? dotenv.env['BACKEND_API'] ?? '').trim(),
      _client = client ?? http.Client();

  final GoogleSignIn _googleSignIn = GoogleSignIn.instance;
  final String _baseUrl;
  final http.Client _client;

  /// Signs in with Google, exchanges the ID token for the app JWT, and
  /// returns whether the backend accepted the authentication.
  Future<bool> signInAndAuthenticate() async {
    // The URL is required before contacting either Google or the backend.
    if (_baseUrl.isEmpty) {
      throw StateError('BACKEND_API must be configured before Google sign-in.');
    }

    try {
      // GoogleSignIn.instance must already be initialized by the application.
      if (!_googleSignIn.supportsAuthenticate()) return false;

      // authenticate() opens the platform's interactive Google account flow.
      final GoogleSignInAccount account = await _googleSignIn.authenticate();
      final GoogleSignInAuthentication auth = account.authentication;

      final String? idToken = auth.idToken;

      // The backend needs the ID token to verify the Google identity.
      if (idToken == null) return false;

      return await exchangeIdToken(idToken) != null;
    } on GoogleSignInException catch (error) {
      debugPrint('Google sign-in error: $error');
      return false;
    }
  }

  Future<String?> exchangeIdToken(String idToken) async {
    if (_baseUrl.isEmpty) {
      throw StateError('BACKEND_API must be configured before Google sign-in.');
    }

    final response = await _client.post(
      Uri.parse('$_baseUrl/auth/google'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'idToken': idToken}),
    );

    if (response.statusCode < 200 || response.statusCode >= 300) {
      debugPrint(
        'Google auth backend error (${response.statusCode}): ${response.body}',
      );
      return null;
    }

    final decoded = jsonDecode(response.body);
    if (decoded is Map<String, dynamic> &&
        decoded['token'] is String &&
        (decoded['token'] as String).isNotEmpty) {
      return decoded['token'] as String;
    }

    debugPrint('Google auth backend returned no application token.');
    return null;
  }

  /// Signs out from the active Google account.
  Future<void> signOut() async {
    await _googleSignIn.signOut();
  }

  /// Releases the HTTP client when this service is no longer needed.
  void dispose() {
    _client.close();
  }
}
