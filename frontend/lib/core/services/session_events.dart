import 'package:flutter/foundation.dart';

/// Incremented whenever the stored session becomes invalid, e.g. after a
/// failed token refresh. The router listens to this to send the user back to
/// the login screen.
final ValueNotifier<int> sessionExpiredNotifier = ValueNotifier<int>(0);

void notifySessionExpired() {
  sessionExpiredNotifier.value += 1;
}
