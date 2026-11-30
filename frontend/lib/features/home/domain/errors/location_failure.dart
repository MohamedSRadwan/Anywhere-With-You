import 'package:anywhere_with_you/core/errors/failure.dart';

sealed class LocationFailure extends Failure {
  const LocationFailure();
}

final class LocationServicesDisabled extends LocationFailure {
  const LocationServicesDisabled();

  @override
  String get code => 'location.services_disabled';

  @override
  String get message => 'The location service on the device is disabled.';
}

final class LocationPermissionDenied extends LocationFailure {
  const LocationPermissionDenied();

  @override
  String get code => 'location.permission_denied';

  @override
  String get message =>
      'Access to the location of the device is denied by the user.';
}

final class LocationPermissionDeniedForever extends LocationFailure {
  const LocationPermissionDeniedForever();

  @override
  String get code => 'location.permission_denied_forever';

  @override
  String get message =>
      'Access to the location of the device is permanently denied by the user, we can\'t request permission.';
}

final class LocationTimeout extends LocationFailure {
  const LocationTimeout();

  @override
  String get code => 'location.timeout';

  @override
  String get message => 'The location request exceeded its time limit.';
}

final class LocationUnavailable extends LocationFailure {
  const LocationUnavailable({this.cause, this.stackTrace});

  @override
  String get code => 'location.unavailable';

  @override
  String get message => 'The device could not provide a valid location.';

  @override
  final Object? cause;

  @override
  final StackTrace? stackTrace;
}
