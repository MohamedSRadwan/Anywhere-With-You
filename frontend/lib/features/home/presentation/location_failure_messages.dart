import 'package:anywhere_with_you/features/home/domain/errors/location_failure.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';

String locationFailureMessage(LocationFailure failure, AppLocalizations l10n) {
  return switch (failure) {
    LocationServicesDisabled() => l10n.locationServicesDisabled,
    LocationPermissionDenied() => l10n.locationPermissionDenied,
    LocationPermissionDeniedForever() => l10n.locationPermissionDeniedForever,
    LocationTimeout() => l10n.locationTimeout,
    LocationUnavailable() => l10n.locationUnavailable,
  };
}
