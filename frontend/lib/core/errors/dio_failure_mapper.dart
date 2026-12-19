import 'dart:io';

import 'package:dio/dio.dart';
import 'package:anywhere_with_you/core/errors/failure.dart';

Failure mapDioExceptionToFailure(
  DioException exception, [
  StackTrace? stackTrace,
]) {
  stackTrace ??= exception.stackTrace;

  switch (exception.type) {
    case DioExceptionType.connectionTimeout:
    case DioExceptionType.sendTimeout:
    case DioExceptionType.receiveTimeout:
    case DioExceptionType.transformTimeout:
      return TimeoutFailure(cause: exception, stackTrace: stackTrace);
    case DioExceptionType.cancel:
      return RequestCancelledFailure(cause: exception, stackTrace: stackTrace);
    case DioExceptionType.badCertificate:
      return ConnectionSecurityFailure(
        cause: exception,
        stackTrace: stackTrace,
      );
    case DioExceptionType.connectionError:
      if (exception.error is HandshakeException ||
          exception.error is TlsException) {
        return ConnectionSecurityFailure(
          cause: exception,
          stackTrace: stackTrace,
        );
      }
      return NoConnectionFailure(cause: exception, stackTrace: stackTrace);
    case DioExceptionType.badResponse:
      return _mapHttpResponse(exception, stackTrace);
    case DioExceptionType.unknown:
      if (exception.error is SocketException) {
        return NoConnectionFailure(cause: exception, stackTrace: stackTrace);
      }
      if (exception.error is FormatException || exception.error is TypeError) {
        return SerializationFailure(cause: exception, stackTrace: stackTrace);
      }
      return UnexpectedFailure(cause: exception, stackTrace: stackTrace);
  }
}

Failure _mapHttpResponse(DioException exception, StackTrace stackTrace) {
  final response = exception.response;
  final statusCode = response?.statusCode ?? 0;

  switch (statusCode) {
    case 400:
    case 422:
      return ValidationFailure(cause: exception, stackTrace: stackTrace);

    case 401:
      return UnauthorizedFailure(cause: exception, stackTrace: stackTrace);

    case 403:
      return ForbiddenFailure(cause: exception, stackTrace: stackTrace);
    case 404:
      return NotFoundFailure(cause: exception, stackTrace: stackTrace);

    case 429:
      final retrySeconds = int.tryParse(
        response?.headers.value('retry-after') ?? '',
      );
      return RateLimitFailure(
        retryAfter: retrySeconds != null
            ? Duration(seconds: retrySeconds)
            : null,
        cause: exception,
        stackTrace: stackTrace,
      );
    default:
      return ServerFailure(
        statusCode: statusCode,
        cause: exception,
        stackTrace: stackTrace,
      );
  }
}
