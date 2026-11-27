import 'package:anywhere_with_you/core/errors/failure.dart';
import 'package:anywhere_with_you/localization/app_localizations.dart';


String failureMessage(Failure failure, AppLocalizations l10n) =>
    switch (failure) {
      NoConnectionFailure() => l10n.noConnectionFailure,
      TimeoutFailure() => l10n.timeoutFailure,
      RequestCancelledFailure() => l10n.requestCancelledFailure,
      ConnectionSecurityFailure() => l10n.connectionSecurityFailure,
      UnauthorizedFailure() => l10n.unauthorizedFailure,
      ForbiddenFailure() => l10n.forbiddenFailure,
      NotFoundFailure() => l10n.notFoundFailure,
      ValidationFailure() => l10n.validationFailure,
      RateLimitFailure() => l10n.rateLimitFailure,
      ServerFailure() => l10n.serverFailure,
      SerializationFailure() => l10n.serializationFailure,
      _ => l10n.unexpectedFailure,
    };
