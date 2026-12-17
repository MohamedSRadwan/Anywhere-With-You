import 'dart:ui';

import 'package:anywhere_with_you/features/journey/domain/entities/journey.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

/// "5 min" or "1 h 5 min". Never shows 0 min, and never shows float noise such
/// as 19.999999999999996.
String formatMinutes(double minutes, AppLocalizations l10n) {
  final int total = minutes.isFinite
      ? minutes.round().clamp(1, 24 * 60).toInt()
      : 1;
  final hours = total ~/ 60;
  final rest = total % 60;

  if (hours == 0) {
    return l10n.durationMinutes(rest);
  }
  if (rest == 0) {
    return l10n.durationHours(hours);
  }
  return l10n.durationHoursMinutes(hours, rest);
}

/// Rounds to 10 m below a kilometer, then one decimal.
String formatDistance(double meters, AppLocalizations l10n) {
  if (meters < 1000) {
    final rounded = (meters / 10).round() * 10;
    return l10n.distanceMeters(rounded);
  }
  return l10n.distanceKilometers((meters / 1000).toStringAsFixed(1));
}

/// "7 EGP" for whole amounts, "7.50 EGP" otherwise.
String formatFare(double fare, AppLocalizations l10n) {
  final text = fare == fare.roundToDouble()
      ? fare.toStringAsFixed(0)
      : fare.toStringAsFixed(2);
  return l10n.fareAmount(text);
}

/// Picks the Arabic or English text for the current language, falling back to
/// whichever one exists.
String? localizedText(String? en, String? ar, Locale locale) {
  final preferred = locale.languageCode == 'ar' ? ar : en;
  final other = locale.languageCode == 'ar' ? en : ar;

  if (preferred != null && preferred.trim().isNotEmpty) {
    return preferred;
  }
  if (other != null && other.trim().isNotEmpty) {
    return other;
  }
  return null;
}

/// The landmark's name in the current language, or null when there is no landmark.
String? landmarkName(Landmark? landmark, Locale locale) =>
    landmark == null ? null : localizedText(landmark.nameEn, landmark.nameAr, locale);

/// Where the picture of a ride's hand signal can be loaded from.
///
/// Set `API_BASE_URL` with `--dart-define`. The `/assets/{id}` path is an
/// assumption about the backend's asset endpoint: change it here, in one place,
/// if the endpoint is different.
String gestureImageUrl(int assetId) =>
    '${const String.fromEnvironment('API_BASE_URL')}/assets/$assetId';

String vehicleName(Vehicle vehicle, Locale locale) =>
    localizedText(vehicle.nameEn, vehicle.nameAr, locale) ?? vehicle.code;

/// Parses `#RRGGBB` or `#AARRGGBB`. Returns [fallback] for anything else.
Color parseHexColor(String? hex, Color fallback) {
  if (hex == null) {
    return fallback;
  }

  final digits = hex.startsWith('#') ? hex.substring(1) : hex;
  final value = int.tryParse(digits, radix: 16);

  if (value == null) {
    return fallback;
  }
  if (digits.length == 6) {
    return Color(0xFF000000 | value);
  }
  if (digits.length == 8) {
    return Color(value);
  }
  return fallback;
}
