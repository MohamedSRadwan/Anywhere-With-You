import 'dart:typed_data';

import 'package:anywhere_with_you/core/api/api_client.dart';
import 'package:anywhere_with_you/features/journey/presentation/journey_format.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

/// The bytes of a gesture picture, downloaded through [ApiClient] so the request
/// carries the user's access token. Each picture is downloaded once and kept for
/// the rest of the session (they are small and the same few are shown repeatedly).
///
/// A failed download is not retried automatically: the picture is an extra, and the
/// step list works without it.

// TODO: replace with the real route once the backend gesture endpoint exists.
String gestureAssetPath(int assetId) =>
    throw UnimplementedError('Gesture asset endpoint is not available yet');

final gestureImageProvider = FutureProvider.family<Uint8List, int>(
  (ref, assetId) =>
      ref.watch(apiClientProvider).getBytes(gestureAssetPath(assetId)),
  retry: (retryCount, error) => null,
);


