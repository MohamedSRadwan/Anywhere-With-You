abstract class Failure implements Exception {
  const Failure();

  String get code;

  String get message;

  Object? get cause => null;

  StackTrace? get stackTrace => null;

  Map<String, Object?> get context => const {};

  @override
  String toString() {
    final buffer = StringBuffer('$code: $message');

    if (context.isNotEmpty) {
      buffer.write('\n  context: $context');
    }

    if (cause != null) {
      buffer.write('\n  caused by: $cause');
    }

    if (stackTrace != null) {
      buffer.write('\n$stackTrace');
    }

    return buffer.toString();
  }
}

abstract class NetworkFailure extends Failure {
  const NetworkFailure({required this.message, this.cause, this.stackTrace});

  @override
  final String message;

  @override
  final Object? cause;

  @override
  final StackTrace? stackTrace;
}

final class NoConnectionFailure extends NetworkFailure {
  const NoConnectionFailure({
    super.message = 'No internet connection available.',
    super.cause,
    super.stackTrace,
  });

  @override
  String get code => 'network.no_connection';

  @override
  Map<String, Object?> get context => const {};
}

final class TimeoutFailure extends NetworkFailure {
  const TimeoutFailure({
    this.timeoutStage,
    super.message = 'The request timed out. Please try again.',
    super.cause,
    super.stackTrace,
  });

  final String? timeoutStage;

  @override
  String get code => 'network.timeout';

  @override
  Map<String, Object?> get context => {
    if (timeoutStage != null) 'timeoutStage': timeoutStage,
  };
}

final class RequestCancelledFailure extends NetworkFailure {
  const RequestCancelledFailure({
    super.message = 'The request was cancelled.',
    super.cause,
    super.stackTrace,
  });

  @override
  String get code => 'network.request_cancelled';
}

final class ConnectionSecurityFailure extends NetworkFailure {
  const ConnectionSecurityFailure({
    super.message = 'Unable to establish a secure connection.',
    super.cause,
    super.stackTrace,
  });

  @override
  String get code => 'network.connection_security';
}

abstract class HttpFailure extends Failure {
  const HttpFailure({required this.message, this.cause, this.stackTrace});

  int get statusCode;

  @override
  final String message;

  @override
  final Object? cause;

  @override
  final StackTrace? stackTrace;

  @override
  Map<String, Object?> get context => {'statusCode': statusCode};
}

final class ServerFailure extends HttpFailure {
  const ServerFailure({
    required this.statusCode,
    super.message = 'A server error occurred.',
    super.cause,
    super.stackTrace,
  });

  @override
  final int statusCode;

  @override
  String get code => 'server';
}

final class UnauthorizedFailure extends HttpFailure {
  const UnauthorizedFailure({
    super.message = 'Your session has expired. Please sign in again.',
    super.cause,
    super.stackTrace,
  });

  @override
  int get statusCode => 401;

  @override
  String get code => 'unauthorized';
}

final class ForbiddenFailure extends HttpFailure {
  const ForbiddenFailure({
    super.message = 'You do not have permission to perform this action.',
    super.cause,
    super.stackTrace,
  });

  @override
  int get statusCode => 403;

  @override
  String get code => 'forbidden';
}

final class NotFoundFailure extends HttpFailure {
  const NotFoundFailure({
    super.message = 'The requested resource was not found.',
    super.cause,
    super.stackTrace,
  });

  @override
  int get statusCode => 404;

  @override
  String get code => 'not_found';
}

final class ValidationFailure extends HttpFailure {
  const ValidationFailure({
    super.message = 'Please check your input and try again.',
    super.cause,
    super.stackTrace,
  });

  @override
  int get statusCode => 422;

  @override
  String get code => 'validation';
}

final class RateLimitFailure extends HttpFailure {
  const RateLimitFailure({
    this.retryAfter,
    super.message = 'Too many requests. Please wait a moment and try again.',
    super.cause,
    super.stackTrace,
  });

  @override
  int get statusCode => 429;

  final Duration? retryAfter;

  @override
  String get code => 'rate_limit';

  @override
  Map<String, Object?> get context => {
    'statusCode': statusCode,
    if (retryAfter != null) 'retryAfterSeconds': retryAfter!.inSeconds,
  };
}

final class SerializationFailure extends Failure {
  const SerializationFailure({
    this.message = 'Unable to process the response from the server.',
    this.cause,
    this.stackTrace,
  });

  @override
  String get code => 'serialization';

  @override
  final String message;

  @override
  final Object? cause;

  @override
  final StackTrace? stackTrace;
}

final class UnexpectedFailure extends Failure {
  const UnexpectedFailure({
    this.message = 'Something went wrong. Please try again.',
    this.cause,
    this.stackTrace,
  });

  @override
  String get code => 'unexpected';

  @override
  final String message;

  @override
  final Object? cause;

  @override
  final StackTrace? stackTrace;
}
