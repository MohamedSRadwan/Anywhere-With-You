import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:intl/intl.dart' as intl;

import 'app_localizations_ar.dart';
import 'app_localizations_en.dart';

// ignore_for_file: type=lint

/// Callers can lookup localized strings with an instance of AppLocalizations
/// returned by `AppLocalizations.of(context)`.
///
/// Applications need to include `AppLocalizations.delegate()` in their app's
/// `localizationDelegates` list, and the locales they support in the app's
/// `supportedLocales` list. For example:
///
/// ```dart
/// import 'localization/app_localizations.dart';
///
/// return MaterialApp(
///   localizationsDelegates: AppLocalizations.localizationsDelegates,
///   supportedLocales: AppLocalizations.supportedLocales,
///   home: MyApplicationHome(),
/// );
/// ```
///
/// ## Update pubspec.yaml
///
/// Please make sure to update your pubspec.yaml to include the following
/// packages:
///
/// ```yaml
/// dependencies:
///   # Internationalization support.
///   flutter_localizations:
///     sdk: flutter
///   intl: any # Use the pinned version from flutter_localizations
///
///   # Rest of dependencies
/// ```
///
/// ## iOS Applications
///
/// iOS applications define key application metadata, including supported
/// locales, in an Info.plist file that is built into the application bundle.
/// To configure the locales supported by your app, you’ll need to edit this
/// file.
///
/// First, open your project’s ios/Runner.xcworkspace Xcode workspace file.
/// Then, in the Project Navigator, open the Info.plist file under the Runner
/// project’s Runner folder.
///
/// Next, select the Information Property List item, select Add Item from the
/// Editor menu, then select Localizations from the pop-up menu.
///
/// Select and expand the newly-created Localizations item then, for each
/// locale your application supports, add a new item and select the locale
/// you wish to add from the pop-up menu in the Value field. This list should
/// be consistent with the languages listed in the AppLocalizations.supportedLocales
/// property.
abstract class AppLocalizations {
  AppLocalizations(String locale)
    : localeName = intl.Intl.canonicalizedLocale(locale.toString());

  final String localeName;

  static AppLocalizations? of(BuildContext context) {
    return Localizations.of<AppLocalizations>(context, AppLocalizations);
  }

  static const LocalizationsDelegate<AppLocalizations> delegate =
      _AppLocalizationsDelegate();

  /// A list of this localizations delegate along with the default localizations
  /// delegates.
  ///
  /// Returns a list of localizations delegates containing this delegate along with
  /// GlobalMaterialLocalizations.delegate, GlobalCupertinoLocalizations.delegate,
  /// and GlobalWidgetsLocalizations.delegate.
  ///
  /// Additional delegates can be added by appending to this list in
  /// MaterialApp. This list does not have to be used at all if a custom list
  /// of delegates is preferred or required.
  static const List<LocalizationsDelegate<dynamic>> localizationsDelegates =
      <LocalizationsDelegate<dynamic>>[
        delegate,
        GlobalMaterialLocalizations.delegate,
        GlobalCupertinoLocalizations.delegate,
        GlobalWidgetsLocalizations.delegate,
      ];

  /// A list of this localizations delegate's supported locales.
  static const List<Locale> supportedLocales = <Locale>[
    Locale('ar'),
    Locale('en'),
  ];

  /// No description provided for @appTitle.
  ///
  /// In en, this message translates to:
  /// **'Anywhere With You'**
  String get appTitle;

  /// No description provided for @brandName.
  ///
  /// In en, this message translates to:
  /// **'Anywhere With You'**
  String get brandName;

  /// No description provided for @welcomeBack.
  ///
  /// In en, this message translates to:
  /// **'Welcome back'**
  String get welcomeBack;

  /// No description provided for @createYourAccount.
  ///
  /// In en, this message translates to:
  /// **'Create an account'**
  String get createYourAccount;

  /// No description provided for @signInSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Sign in to continue your journey'**
  String get signInSubtitle;

  /// No description provided for @signUpSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Sign up to start navigating Alexandria'**
  String get signUpSubtitle;

  /// No description provided for @email.
  ///
  /// In en, this message translates to:
  /// **'Email'**
  String get email;

  /// No description provided for @emailHint.
  ///
  /// In en, this message translates to:
  /// **'name@email.com'**
  String get emailHint;

  /// No description provided for @createNewAccount.
  ///
  /// In en, this message translates to:
  /// **'Create a new account'**
  String get createNewAccount;

  /// No description provided for @dontHaveAccount.
  ///
  /// In en, this message translates to:
  /// **'Don\'t have an account?'**
  String get dontHaveAccount;

  /// No description provided for @alreadyHaveAccount.
  ///
  /// In en, this message translates to:
  /// **'Already have an account?'**
  String get alreadyHaveAccount;

  /// No description provided for @onboardingTitle.
  ///
  /// In en, this message translates to:
  /// **'Welcome to Anywhere With You'**
  String get onboardingTitle;

  /// No description provided for @onboardingPartOne.
  ///
  /// In en, this message translates to:
  /// **'Discover easier ways to move around your city.'**
  String get onboardingPartOne;

  /// No description provided for @onboardingPartTwo.
  ///
  /// In en, this message translates to:
  /// **'Find useful routes shared by your community.'**
  String get onboardingPartTwo;

  /// No description provided for @onboardingPartThree.
  ///
  /// In en, this message translates to:
  /// **'Plan your journey with confidence.'**
  String get onboardingPartThree;

  /// No description provided for @skip.
  ///
  /// In en, this message translates to:
  /// **'Skip'**
  String get skip;

  /// No description provided for @whereTo.
  ///
  /// In en, this message translates to:
  /// **'Where to?'**
  String get whereTo;

  /// No description provided for @microbus.
  ///
  /// In en, this message translates to:
  /// **'Microbus'**
  String get microbus;

  /// No description provided for @microbusGesture.
  ///
  /// In en, this message translates to:
  /// **'Stand by the road and raise your hand'**
  String get microbusGesture;

  /// No description provided for @minivan.
  ///
  /// In en, this message translates to:
  /// **'Minivan'**
  String get minivan;

  /// No description provided for @minivanGesture.
  ///
  /// In en, this message translates to:
  /// **'Wave with one finger'**
  String get minivanGesture;

  /// No description provided for @bus.
  ///
  /// In en, this message translates to:
  /// **'Bus'**
  String get bus;

  /// No description provided for @busGesture.
  ///
  /// In en, this message translates to:
  /// **'Signal the driver from afar'**
  String get busGesture;

  /// No description provided for @egpCurrency.
  ///
  /// In en, this message translates to:
  /// **'EGP'**
  String get egpCurrency;

  /// No description provided for @routesAddedBadge.
  ///
  /// In en, this message translates to:
  /// **'120+ routes added by users'**
  String get routesAddedBadge;

  /// No description provided for @onboardingSlide1Title.
  ///
  /// In en, this message translates to:
  /// **'Know your way anywhere'**
  String get onboardingSlide1Title;

  /// No description provided for @onboardingSlide1Tag.
  ///
  /// In en, this message translates to:
  /// **'Find any trip'**
  String get onboardingSlide1Tag;

  /// No description provided for @onboardingSlide1Body.
  ///
  /// In en, this message translates to:
  /// **'Tell us where you\'re going, and we\'ll tell you what to take — microbus, minivan, or bus.'**
  String get onboardingSlide1Body;

  /// No description provided for @onboardingSlide2Title.
  ///
  /// In en, this message translates to:
  /// **'Know the fare & how to flag it'**
  String get onboardingSlide2Title;

  /// No description provided for @onboardingSlide2Tag.
  ///
  /// In en, this message translates to:
  /// **'Fares & hand signals'**
  String get onboardingSlide2Tag;

  /// No description provided for @onboardingSlide2Body.
  ///
  /// In en, this message translates to:
  /// **'The fare for every ride, plus hand-gesture photos drivers understand.'**
  String get onboardingSlide2Body;

  /// No description provided for @onboardingSlide3Title.
  ///
  /// In en, this message translates to:
  /// **'Help us build the map'**
  String get onboardingSlide3Title;

  /// No description provided for @onboardingSlide3Tag.
  ///
  /// In en, this message translates to:
  /// **'Community-powered routes'**
  String get onboardingSlide3Tag;

  /// No description provided for @onboardingSlide3Body.
  ///
  /// In en, this message translates to:
  /// **'Routes are added by people like you. Share a route you know and help others.'**
  String get onboardingSlide3Body;

  /// No description provided for @getStarted.
  ///
  /// In en, this message translates to:
  /// **'Get Started'**
  String get getStarted;

  /// No description provided for @next.
  ///
  /// In en, this message translates to:
  /// **'Next'**
  String get next;

  /// No description provided for @retry.
  ///
  /// In en, this message translates to:
  /// **'Retry'**
  String get retry;

  /// No description provided for @signIn.
  ///
  /// In en, this message translates to:
  /// **'Sign In'**
  String get signIn;

  /// No description provided for @signUp.
  ///
  /// In en, this message translates to:
  /// **'Sign Up'**
  String get signUp;

  /// No description provided for @username.
  ///
  /// In en, this message translates to:
  /// **'Username'**
  String get username;

  /// No description provided for @usernameHint.
  ///
  /// In en, this message translates to:
  /// **'Enter your username'**
  String get usernameHint;

  /// No description provided for @password.
  ///
  /// In en, this message translates to:
  /// **'Password'**
  String get password;

  /// No description provided for @passwordHint.
  ///
  /// In en, this message translates to:
  /// **'••••••••'**
  String get passwordHint;

  /// No description provided for @showPassword.
  ///
  /// In en, this message translates to:
  /// **'Show password'**
  String get showPassword;

  /// No description provided for @hidePassword.
  ///
  /// In en, this message translates to:
  /// **'Hide password'**
  String get hidePassword;

  /// No description provided for @forgotPassword.
  ///
  /// In en, this message translates to:
  /// **'Forgot password?'**
  String get forgotPassword;

  /// No description provided for @comingSoon.
  ///
  /// In en, this message translates to:
  /// **'Coming soon'**
  String get comingSoon;

  /// No description provided for @createAccount.
  ///
  /// In en, this message translates to:
  /// **'Create account'**
  String get createAccount;

  /// No description provided for @or.
  ///
  /// In en, this message translates to:
  /// **'or'**
  String get or;

  /// No description provided for @continueWithGoogle.
  ///
  /// In en, this message translates to:
  /// **'Continue with Google'**
  String get continueWithGoogle;

  /// No description provided for @legalNotice.
  ///
  /// In en, this message translates to:
  /// **'By continuing, you agree to our Terms of Service and Privacy Policy.'**
  String get legalNotice;

  /// No description provided for @brandTagline.
  ///
  /// In en, this message translates to:
  /// **'Your city, your way'**
  String get brandTagline;

  /// No description provided for @enterEmail.
  ///
  /// In en, this message translates to:
  /// **'Enter your email.'**
  String get enterEmail;

  /// No description provided for @invalidEmailFormat.
  ///
  /// In en, this message translates to:
  /// **'Enter a valid email address.'**
  String get invalidEmailFormat;

  /// No description provided for @enterUsername.
  ///
  /// In en, this message translates to:
  /// **'Enter a username.'**
  String get enterUsername;

  /// No description provided for @enterPassword.
  ///
  /// In en, this message translates to:
  /// **'Enter your password.'**
  String get enterPassword;

  /// No description provided for @passwordTooShort.
  ///
  /// In en, this message translates to:
  /// **'Password must be at least 8 characters.'**
  String get passwordTooShort;

  /// No description provided for @authRequestFailed.
  ///
  /// In en, this message translates to:
  /// **'Authentication failed. Please try again.'**
  String get authRequestFailed;

  /// No description provided for @emailAlreadyInUse.
  ///
  /// In en, this message translates to:
  /// **'An account with this email already exists.'**
  String get emailAlreadyInUse;

  /// No description provided for @signInRequestReceived.
  ///
  /// In en, this message translates to:
  /// **'Welcome back! Your sign in request was received.'**
  String get signInRequestReceived;

  /// No description provided for @signUpRequestReceived.
  ///
  /// In en, this message translates to:
  /// **'Your account request was received.'**
  String get signUpRequestReceived;

  /// No description provided for @home.
  ///
  /// In en, this message translates to:
  /// **'Home'**
  String get home;

  /// No description provided for @contribute.
  ///
  /// In en, this message translates to:
  /// **'Contribute'**
  String get contribute;

  /// No description provided for @profile.
  ///
  /// In en, this message translates to:
  /// **'Profile'**
  String get profile;

  /// No description provided for @settings.
  ///
  /// In en, this message translates to:
  /// **'Settings'**
  String get settings;

  /// No description provided for @language.
  ///
  /// In en, this message translates to:
  /// **'Language'**
  String get language;

  /// No description provided for @languageAltLabel.
  ///
  /// In en, this message translates to:
  /// **'اللغة'**
  String get languageAltLabel;

  /// No description provided for @arabicLanguageName.
  ///
  /// In en, this message translates to:
  /// **'العربية'**
  String get arabicLanguageName;

  /// No description provided for @englishLanguageName.
  ///
  /// In en, this message translates to:
  /// **'English'**
  String get englishLanguageName;

  /// No description provided for @darkMode.
  ///
  /// In en, this message translates to:
  /// **'Dark mode'**
  String get darkMode;

  /// No description provided for @notifications.
  ///
  /// In en, this message translates to:
  /// **'Notifications'**
  String get notifications;

  /// No description provided for @aboutApp.
  ///
  /// In en, this message translates to:
  /// **'About the app'**
  String get aboutApp;

  /// No description provided for @logout.
  ///
  /// In en, this message translates to:
  /// **'Log out'**
  String get logout;

  /// No description provided for @contributions.
  ///
  /// In en, this message translates to:
  /// **'My contributions'**
  String get contributions;

  /// No description provided for @profileTitle.
  ///
  /// In en, this message translates to:
  /// **'My profile'**
  String get profileTitle;

  /// No description provided for @favoritePlaces.
  ///
  /// In en, this message translates to:
  /// **'Favorite places'**
  String get favoritePlaces;

  /// No description provided for @addPlace.
  ///
  /// In en, this message translates to:
  /// **'Add place'**
  String get addPlace;

  /// No description provided for @favoritePlaceName.
  ///
  /// In en, this message translates to:
  /// **'Place name'**
  String get favoritePlaceName;

  /// No description provided for @favoritePlaceNameRequired.
  ///
  /// In en, this message translates to:
  /// **'Enter a place name.'**
  String get favoritePlaceNameRequired;

  /// No description provided for @favoritePlaceLocation.
  ///
  /// In en, this message translates to:
  /// **'Location'**
  String get favoritePlaceLocation;

  /// No description provided for @favoritePlaceLocationRequired.
  ///
  /// In en, this message translates to:
  /// **'Pick a location on the map.'**
  String get favoritePlaceLocationRequired;

  /// No description provided for @favoritePlaceNoLocationSelected.
  ///
  /// In en, this message translates to:
  /// **'No location selected yet'**
  String get favoritePlaceNoLocationSelected;

  /// No description provided for @favoritePlacePickOnMap.
  ///
  /// In en, this message translates to:
  /// **'Pick on map'**
  String get favoritePlacePickOnMap;

  /// No description provided for @favoritePlaceChangeLocation.
  ///
  /// In en, this message translates to:
  /// **'Change location'**
  String get favoritePlaceChangeLocation;

  /// No description provided for @favoritePlaceMapPickerTitle.
  ///
  /// In en, this message translates to:
  /// **'Pin the location'**
  String get favoritePlaceMapPickerTitle;

  /// No description provided for @favoritePlaceMapPickerHint.
  ///
  /// In en, this message translates to:
  /// **'Tap the map to place the pin.'**
  String get favoritePlaceMapPickerHint;

  /// No description provided for @favoritePlaceMapPickerConfirm.
  ///
  /// In en, this message translates to:
  /// **'Use this location'**
  String get favoritePlaceMapPickerConfirm;

  /// No description provided for @favoritePlaceSuggestedLocationTitle.
  ///
  /// In en, this message translates to:
  /// **'Suggested location'**
  String get favoritePlaceSuggestedLocationTitle;

  /// No description provided for @favoritePlaceSuggestedLocationMessage.
  ///
  /// In en, this message translates to:
  /// **'This pin is still at the suggested spot.'**
  String get favoritePlaceSuggestedLocationMessage;

  /// No description provided for @favoritePlacePickDifferentLocation.
  ///
  /// In en, this message translates to:
  /// **'Pick on map'**
  String get favoritePlacePickDifferentLocation;

  /// No description provided for @favoritePlaceUseSuggestedLocation.
  ///
  /// In en, this message translates to:
  /// **'Keep suggestion'**
  String get favoritePlaceUseSuggestedLocation;

  /// No description provided for @favoritePlaceType.
  ///
  /// In en, this message translates to:
  /// **'Place type'**
  String get favoritePlaceType;

  /// No description provided for @favoritePlaceWork.
  ///
  /// In en, this message translates to:
  /// **'Work'**
  String get favoritePlaceWork;

  /// No description provided for @favoritePlaceOther.
  ///
  /// In en, this message translates to:
  /// **'Other'**
  String get favoritePlaceOther;

  /// No description provided for @editFavoritePlace.
  ///
  /// In en, this message translates to:
  /// **'Edit favorite place'**
  String get editFavoritePlace;

  /// No description provided for @favoritePlacesLoadFailed.
  ///
  /// In en, this message translates to:
  /// **'Couldn\'t load favorite places.'**
  String get favoritePlacesLoadFailed;

  /// No description provided for @favoritePlacesUpdateFailed.
  ///
  /// In en, this message translates to:
  /// **'Couldn\'t update favorite places. Please try again.'**
  String get favoritePlacesUpdateFailed;

  /// No description provided for @madeInAlexandria.
  ///
  /// In en, this message translates to:
  /// **'Made in Alexandria by'**
  String get madeInAlexandria;

  /// No description provided for @csedCredit.
  ///
  /// In en, this message translates to:
  /// **'SWEet potato'**
  String get csedCredit;

  /// No description provided for @editProfile.
  ///
  /// In en, this message translates to:
  /// **'Edit profile'**
  String get editProfile;

  /// No description provided for @save.
  ///
  /// In en, this message translates to:
  /// **'Save'**
  String get save;

  /// No description provided for @cancel.
  ///
  /// In en, this message translates to:
  /// **'Cancel'**
  String get cancel;

  /// No description provided for @profileLoadFailed.
  ///
  /// In en, this message translates to:
  /// **'Couldn\'t load your profile.'**
  String get profileLoadFailed;

  /// No description provided for @profileUpdateFailed.
  ///
  /// In en, this message translates to:
  /// **'Couldn\'t update your profile. Please try again.'**
  String get profileUpdateFailed;

  /// No description provided for @noConnectionFailure.
  ///
  /// In en, this message translates to:
  /// **'No internet connection available.'**
  String get noConnectionFailure;

  /// No description provided for @timeoutFailure.
  ///
  /// In en, this message translates to:
  /// **'The request timed out. Please try again.'**
  String get timeoutFailure;

  /// No description provided for @requestCancelledFailure.
  ///
  /// In en, this message translates to:
  /// **'The request was cancelled.'**
  String get requestCancelledFailure;

  /// No description provided for @connectionSecurityFailure.
  ///
  /// In en, this message translates to:
  /// **'Unable to establish a secure connection.'**
  String get connectionSecurityFailure;

  /// No description provided for @unauthorizedFailure.
  ///
  /// In en, this message translates to:
  /// **'Your session has expired. Please sign in again.'**
  String get unauthorizedFailure;

  /// No description provided for @forbiddenFailure.
  ///
  /// In en, this message translates to:
  /// **'You do not have permission to perform this action.'**
  String get forbiddenFailure;

  /// No description provided for @notFoundFailure.
  ///
  /// In en, this message translates to:
  /// **'We could not find what you were looking for.'**
  String get notFoundFailure;

  /// No description provided for @validationFailure.
  ///
  /// In en, this message translates to:
  /// **'Please check your input and try again.'**
  String get validationFailure;

  /// No description provided for @rateLimitFailure.
  ///
  /// In en, this message translates to:
  /// **'Too many requests. Please wait a moment and try again.'**
  String get rateLimitFailure;

  /// No description provided for @serverFailure.
  ///
  /// In en, this message translates to:
  /// **'Something went wrong on our side. Please try again later.'**
  String get serverFailure;

  /// No description provided for @serializationFailure.
  ///
  /// In en, this message translates to:
  /// **'Unable to process the response from the server.'**
  String get serializationFailure;

  /// No description provided for @unexpectedFailure.
  ///
  /// In en, this message translates to:
  /// **'Something went wrong. Please try again.'**
  String get unexpectedFailure;

  /// No description provided for @locateMe.
  ///
  /// In en, this message translates to:
  /// **'Locate me'**
  String get locateMe;

  /// No description provided for @locationServicesDisabled.
  ///
  /// In en, this message translates to:
  /// **'Location services are turned off. Turn them on to see where you are.'**
  String get locationServicesDisabled;

  /// No description provided for @locationPermissionDenied.
  ///
  /// In en, this message translates to:
  /// **'Location permission is needed to show where you are.'**
  String get locationPermissionDenied;

  /// No description provided for @locationPermissionDeniedForever.
  ///
  /// In en, this message translates to:
  /// **'Location permission is blocked. Enable it in your settings to see where you are.'**
  String get locationPermissionDeniedForever;

  /// No description provided for @locationTimeout.
  ///
  /// In en, this message translates to:
  /// **'Finding your location took too long. Please try again.'**
  String get locationTimeout;

  /// No description provided for @locationUnavailable.
  ///
  /// In en, this message translates to:
  /// **'Your location could not be found. Please try again.'**
  String get locationUnavailable;

  /// No description provided for @locationOutsideArea.
  ///
  /// In en, this message translates to:
  /// **'You are outside the area covered by the map.'**
  String get locationOutsideArea;

  /// No description provided for @openSettings.
  ///
  /// In en, this message translates to:
  /// **'Settings'**
  String get openSettings;

  /// No description provided for @osmContributors.
  ///
  /// In en, this message translates to:
  /// **'OpenStreetMap contributors'**
  String get osmContributors;

  /// No description provided for @contributeTitle.
  ///
  /// In en, this message translates to:
  /// **'Contribute to the map'**
  String get contributeTitle;

  /// No description provided for @contributeSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Every detail you add helps people reach their destination faster.'**
  String get contributeSubtitle;

  /// No description provided for @suggestRouteTitle.
  ///
  /// In en, this message translates to:
  /// **'Suggest a route'**
  String get suggestRouteTitle;

  /// No description provided for @suggestRouteTag.
  ///
  /// In en, this message translates to:
  /// **'Draw a line'**
  String get suggestRouteTag;

  /// No description provided for @suggestRouteDesc.
  ///
  /// In en, this message translates to:
  /// **'Draw a microbus, minivan, or bus route'**
  String get suggestRouteDesc;

  /// No description provided for @routeContributionTitle.
  ///
  /// In en, this message translates to:
  /// **'Suggest a route'**
  String get routeContributionTitle;

  /// No description provided for @routeSnapAction.
  ///
  /// In en, this message translates to:
  /// **'Snap route'**
  String get routeSnapAction;

  /// No description provided for @routeSnapAgainAction.
  ///
  /// In en, this message translates to:
  /// **'Re-snap route'**
  String get routeSnapAgainAction;

  /// No description provided for @routeSnapping.
  ///
  /// In en, this message translates to:
  /// **'Snapping route…'**
  String get routeSnapping;

  /// No description provided for @routeFallbackWarning.
  ///
  /// In en, this message translates to:
  /// **'Road snapping was unavailable. This is a straight-line fallback; edit the points or try again before submitting.'**
  String get routeFallbackWarning;

  /// No description provided for @routeGeometryInvalid.
  ///
  /// In en, this message translates to:
  /// **'The snapped route needs at least two coordinates. Edit the points and snap again.'**
  String get routeGeometryInvalid;

  /// No description provided for @routeDistanceLabel.
  ///
  /// In en, this message translates to:
  /// **'Distance'**
  String get routeDistanceLabel;

  /// No description provided for @routeDurationLabel.
  ///
  /// In en, this message translates to:
  /// **'Duration'**
  String get routeDurationLabel;

  /// No description provided for @routeMinutes.
  ///
  /// In en, this message translates to:
  /// **'min'**
  String get routeMinutes;

  /// No description provided for @routeVehicleTypeLabel.
  ///
  /// In en, this message translates to:
  /// **'Vehicle type'**
  String get routeVehicleTypeLabel;

  /// No description provided for @routeVehicleTypeHint.
  ///
  /// In en, this message translates to:
  /// **'Select a vehicle type'**
  String get routeVehicleTypeHint;

  /// No description provided for @vehicleTypesLoadFailed.
  ///
  /// In en, this message translates to:
  /// **'Vehicle types could not be loaded.'**
  String get vehicleTypesLoadFailed;

  /// No description provided for @routeTitleEnglish.
  ///
  /// In en, this message translates to:
  /// **'Route title (English)'**
  String get routeTitleEnglish;

  /// No description provided for @routeTitleArabic.
  ///
  /// In en, this message translates to:
  /// **'Route title (Arabic)'**
  String get routeTitleArabic;

  /// No description provided for @routeTitleRequired.
  ///
  /// In en, this message translates to:
  /// **'Enter a route title in English or Arabic.'**
  String get routeTitleRequired;

  /// No description provided for @routeDescriptionEnglish.
  ///
  /// In en, this message translates to:
  /// **'Description (English, optional)'**
  String get routeDescriptionEnglish;

  /// No description provided for @routeDescriptionArabic.
  ///
  /// In en, this message translates to:
  /// **'Description (Arabic, optional)'**
  String get routeDescriptionArabic;

  /// No description provided for @routeFareLabel.
  ///
  /// In en, this message translates to:
  /// **'Fare (EGP)'**
  String get routeFareLabel;

  /// No description provided for @routeSubmitAction.
  ///
  /// In en, this message translates to:
  /// **'Submit route'**
  String get routeSubmitAction;

  /// No description provided for @routeSubmitting.
  ///
  /// In en, this message translates to:
  /// **'Submitting route…'**
  String get routeSubmitting;

  /// No description provided for @routeGestureTooLarge.
  ///
  /// In en, this message translates to:
  /// **'This image is too large. Choose an image no larger than 5 MB.'**
  String get routeGestureTooLarge;

  /// No description provided for @routeGestureUnsupported.
  ///
  /// In en, this message translates to:
  /// **'This image format is not supported. Choose a different image.'**
  String get routeGestureUnsupported;

  /// No description provided for @routeSubmittedTitle.
  ///
  /// In en, this message translates to:
  /// **'Route submitted'**
  String get routeSubmittedTitle;

  /// No description provided for @routeSubmittedMessage.
  ///
  /// In en, this message translates to:
  /// **'Route #{routeId} was submitted for review.'**
  String routeSubmittedMessage(String routeId);

  /// No description provided for @routeRemoveControlPoint.
  ///
  /// In en, this message translates to:
  /// **'Remove control point {index}'**
  String routeRemoveControlPoint(int index);

  /// No description provided for @reportProblemTitle.
  ///
  /// In en, this message translates to:
  /// **'Report a problem'**
  String get reportProblemTitle;

  /// No description provided for @reportProblemTag.
  ///
  /// In en, this message translates to:
  /// **'Flag an issue'**
  String get reportProblemTag;

  /// No description provided for @reportProblemDesc.
  ///
  /// In en, this message translates to:
  /// **'Wrong route, wrong fare, or closed stop'**
  String get reportProblemDesc;

  /// No description provided for @suggestFareTitle.
  ///
  /// In en, this message translates to:
  /// **'Suggest a fare change'**
  String get suggestFareTitle;

  /// No description provided for @suggestFareTag.
  ///
  /// In en, this message translates to:
  /// **'Update fare'**
  String get suggestFareTag;

  /// No description provided for @suggestFareDesc.
  ///
  /// In en, this message translates to:
  /// **'Did the fare change? Let us know'**
  String get suggestFareDesc;

  /// No description provided for @suggestTerminalTitle.
  ///
  /// In en, this message translates to:
  /// **'Suggest a terminal'**
  String get suggestTerminalTitle;

  /// No description provided for @suggestTerminalTag.
  ///
  /// In en, this message translates to:
  /// **'Add a station'**
  String get suggestTerminalTag;

  /// No description provided for @suggestTerminalDesc.
  ///
  /// In en, this message translates to:
  /// **'Microbus, minivan, or tuk-tuk terminal'**
  String get suggestTerminalDesc;

  /// No description provided for @communityThanksBanner.
  ///
  /// In en, this message translates to:
  /// **'Thanks to {count} contributors who helped build the map'**
  String communityThanksBanner(String count);

  /// No description provided for @myContributionsTitle.
  ///
  /// In en, this message translates to:
  /// **'My Contributions'**
  String get myContributionsTitle;

  /// No description provided for @contributionsCount.
  ///
  /// In en, this message translates to:
  /// **'{count} contributions'**
  String contributionsCount(int count);

  /// No description provided for @pageOfTotal.
  ///
  /// In en, this message translates to:
  /// **'Page {current} / {total}'**
  String pageOfTotal(int current, int total);

  /// No description provided for @statusUnderReview.
  ///
  /// In en, this message translates to:
  /// **'Under review'**
  String get statusUnderReview;

  /// No description provided for @statusApproved.
  ///
  /// In en, this message translates to:
  /// **'Approved'**
  String get statusApproved;

  /// No description provided for @statusRejected.
  ///
  /// In en, this message translates to:
  /// **'Rejected'**
  String get statusRejected;

  /// No description provided for @showContributionGuide.
  ///
  /// In en, this message translates to:
  /// **'Contribution guide'**
  String get showContributionGuide;

  /// No description provided for @addContributionButton.
  ///
  /// In en, this message translates to:
  /// **'Add contribution'**
  String get addContributionButton;

  /// No description provided for @closeContributionGuide.
  ///
  /// In en, this message translates to:
  /// **'Close contribution guide'**
  String get closeContributionGuide;

  /// No description provided for @previousPage.
  ///
  /// In en, this message translates to:
  /// **'Previous page'**
  String get previousPage;

  /// No description provided for @nextPage.
  ///
  /// In en, this message translates to:
  /// **'Next page'**
  String get nextPage;

  /// No description provided for @noContributionsForStatus.
  ///
  /// In en, this message translates to:
  /// **'No contributions yet'**
  String get noContributionsForStatus;

  /// No description provided for @daysAgo.
  ///
  /// In en, this message translates to:
  /// **'{count} days ago'**
  String daysAgo(int count);

  /// No description provided for @daysAgoShort.
  ///
  /// In en, this message translates to:
  /// **'{count}d ago'**
  String daysAgoShort(int count);

  /// No description provided for @justNow.
  ///
  /// In en, this message translates to:
  /// **'Just now'**
  String get justNow;

  /// No description provided for @suggestNewRouteTitle.
  ///
  /// In en, this message translates to:
  /// **'Suggest a new route'**
  String get suggestNewRouteTitle;

  /// No description provided for @tabDrawRoute.
  ///
  /// In en, this message translates to:
  /// **'Draw route'**
  String get tabDrawRoute;

  /// No description provided for @tabSuggestTerminal.
  ///
  /// In en, this message translates to:
  /// **'Suggest terminal'**
  String get tabSuggestTerminal;

  /// No description provided for @stepVehicleType.
  ///
  /// In en, this message translates to:
  /// **'1. Vehicle Type'**
  String get stepVehicleType;

  /// No description provided for @vehicleMicrobus.
  ///
  /// In en, this message translates to:
  /// **'Microbus'**
  String get vehicleMicrobus;

  /// No description provided for @vehicleMinivan.
  ///
  /// In en, this message translates to:
  /// **'Minivan'**
  String get vehicleMinivan;

  /// No description provided for @vehicleBus.
  ///
  /// In en, this message translates to:
  /// **'Bus'**
  String get vehicleBus;

  /// No description provided for @vehicleTrain.
  ///
  /// In en, this message translates to:
  /// **'Train / Metro'**
  String get vehicleTrain;

  /// No description provided for @stepDrawRouteOnMap.
  ///
  /// In en, this message translates to:
  /// **'2. Draw the route on the map'**
  String get stepDrawRouteOnMap;

  /// No description provided for @tapMapToAddPoint.
  ///
  /// In en, this message translates to:
  /// **'Tap the map to add a point'**
  String get tapMapToAddPoint;

  /// No description provided for @mapPointsLabel.
  ///
  /// In en, this message translates to:
  /// **'Points'**
  String get mapPointsLabel;

  /// No description provided for @mapApproxDistanceLabel.
  ///
  /// In en, this message translates to:
  /// **'Approx. distance'**
  String get mapApproxDistanceLabel;

  /// No description provided for @unitKm.
  ///
  /// In en, this message translates to:
  /// **'km'**
  String get unitKm;

  /// No description provided for @actionUndo.
  ///
  /// In en, this message translates to:
  /// **'Undo'**
  String get actionUndo;

  /// No description provided for @actionReverse.
  ///
  /// In en, this message translates to:
  /// **'Reverse'**
  String get actionReverse;

  /// No description provided for @actionClear.
  ///
  /// In en, this message translates to:
  /// **'Clear'**
  String get actionClear;

  /// No description provided for @stepRouteDetails.
  ///
  /// In en, this message translates to:
  /// **'3. Route Details'**
  String get stepRouteDetails;

  /// No description provided for @routeNameLabel.
  ///
  /// In en, this message translates to:
  /// **'Route name'**
  String get routeNameLabel;

  /// No description provided for @routeNameHint.
  ///
  /// In en, this message translates to:
  /// **'e.g., Smouha – Mansheya'**
  String get routeNameHint;

  /// No description provided for @mainRoadLabel.
  ///
  /// In en, this message translates to:
  /// **'Main road'**
  String get mainRoadLabel;

  /// No description provided for @mainRoadHint.
  ///
  /// In en, this message translates to:
  /// **'e.g., El Horreya Rd'**
  String get mainRoadHint;

  /// No description provided for @fareEgpLabel.
  ///
  /// In en, this message translates to:
  /// **'Fare (EGP)'**
  String get fareEgpLabel;

  /// No description provided for @howToFlagLabel.
  ///
  /// In en, this message translates to:
  /// **'How do you flag this {vehicle}? (Optional)'**
  String howToFlagLabel(String vehicle);

  /// No description provided for @howToFlagHint.
  ///
  /// In en, this message translates to:
  /// **'Describe in text or with an emoji'**
  String get howToFlagHint;

  /// No description provided for @uploadHandGesturePhoto.
  ///
  /// In en, this message translates to:
  /// **'Upload hand-gesture photo'**
  String get uploadHandGesturePhoto;

  /// No description provided for @notesPeakHoursLabel.
  ///
  /// In en, this message translates to:
  /// **'Notes / Peak hours (Optional)'**
  String get notesPeakHoursLabel;

  /// No description provided for @notesPeakHoursHint.
  ///
  /// In en, this message translates to:
  /// **'e.g., Available 24 hours'**
  String get notesPeakHoursHint;

  /// No description provided for @saveRouteButton.
  ///
  /// In en, this message translates to:
  /// **'Save Route'**
  String get saveRouteButton;

  /// No description provided for @suggestTerminalHeader.
  ///
  /// In en, this message translates to:
  /// **'Suggest a terminal'**
  String get suggestTerminalHeader;

  /// No description provided for @stepTerminalType.
  ///
  /// In en, this message translates to:
  /// **'1. Terminal Type'**
  String get stepTerminalType;

  /// No description provided for @terminalMicrobusStop.
  ///
  /// In en, this message translates to:
  /// **'Microbus stop'**
  String get terminalMicrobusStop;

  /// No description provided for @terminalMinivanStop.
  ///
  /// In en, this message translates to:
  /// **'Minivan stop'**
  String get terminalMinivanStop;

  /// No description provided for @terminalTuktukStop.
  ///
  /// In en, this message translates to:
  /// **'Tuk-tuk stop'**
  String get terminalTuktukStop;

  /// No description provided for @stepPinTerminalOnMap.
  ///
  /// In en, this message translates to:
  /// **'2. Pin the terminal on the map'**
  String get stepPinTerminalOnMap;

  /// No description provided for @tapMapToPlaceTerminal.
  ///
  /// In en, this message translates to:
  /// **'Tap the map to place the terminal'**
  String get tapMapToPlaceTerminal;

  /// No description provided for @locationLabel.
  ///
  /// In en, this message translates to:
  /// **'Location'**
  String get locationLabel;

  /// No description provided for @locationNotSelected.
  ///
  /// In en, this message translates to:
  /// **'Not selected yet'**
  String get locationNotSelected;

  /// No description provided for @stepTerminalDetails.
  ///
  /// In en, this message translates to:
  /// **'3. Terminal Details'**
  String get stepTerminalDetails;

  /// No description provided for @terminalNameLabel.
  ///
  /// In en, this message translates to:
  /// **'Terminal name'**
  String get terminalNameLabel;

  /// No description provided for @terminalNameHint.
  ///
  /// In en, this message translates to:
  /// **'e.g., Mansheya Terminal / Sidi Gaber'**
  String get terminalNameHint;

  /// No description provided for @terminalNotesRoutesLabel.
  ///
  /// In en, this message translates to:
  /// **'Notes / Routes (Optional)'**
  String get terminalNotesRoutesLabel;

  /// No description provided for @terminalNotesRoutesHint.
  ///
  /// In en, this message translates to:
  /// **'e.g., Routes to Agami and Mandara depart here'**
  String get terminalNotesRoutesHint;

  /// No description provided for @saveTerminalButton.
  ///
  /// In en, this message translates to:
  /// **'Save Terminal'**
  String get saveTerminalButton;

  /// No description provided for @chooseReasonLabel.
  ///
  /// In en, this message translates to:
  /// **'Choose reason'**
  String get chooseReasonLabel;

  /// No description provided for @reasonWrongRoute.
  ///
  /// In en, this message translates to:
  /// **'Wrong route'**
  String get reasonWrongRoute;

  /// No description provided for @reasonWrongFare.
  ///
  /// In en, this message translates to:
  /// **'Wrong fare'**
  String get reasonWrongFare;

  /// No description provided for @reasonClosedTerminal.
  ///
  /// In en, this message translates to:
  /// **'Closed terminal'**
  String get reasonClosedTerminal;

  /// No description provided for @reasonOther.
  ///
  /// In en, this message translates to:
  /// **'Other'**
  String get reasonOther;

  /// No description provided for @noteLabel.
  ///
  /// In en, this message translates to:
  /// **'Note'**
  String get noteLabel;

  /// No description provided for @problemDetailsHint.
  ///
  /// In en, this message translates to:
  /// **'Write problem details...'**
  String get problemDetailsHint;

  /// No description provided for @submitReportButton.
  ///
  /// In en, this message translates to:
  /// **'Submit Report'**
  String get submitReportButton;

  /// No description provided for @routeOrRoadLabel.
  ///
  /// In en, this message translates to:
  /// **'Route or road name'**
  String get routeOrRoadLabel;

  /// No description provided for @routeOrRoadHint.
  ///
  /// In en, this message translates to:
  /// **'e.g., El Horreya Rd – Smouha'**
  String get routeOrRoadHint;

  /// No description provided for @newFareEgpLabel.
  ///
  /// In en, this message translates to:
  /// **'New fare (EGP)'**
  String get newFareEgpLabel;

  /// No description provided for @optionalNoteLabel.
  ///
  /// In en, this message translates to:
  /// **'Note (Optional)'**
  String get optionalNoteLabel;

  /// No description provided for @optionalNoteHint.
  ///
  /// In en, this message translates to:
  /// **'Add any extra details...'**
  String get optionalNoteHint;

  /// No description provided for @submitFareChangeButton.
  ///
  /// In en, this message translates to:
  /// **'Submit Fare Change'**
  String get submitFareChangeButton;

  /// No description provided for @thankYouTitle.
  ///
  /// In en, this message translates to:
  /// **'Thank you!'**
  String get thankYouTitle;

  /// No description provided for @thankYouTag.
  ///
  /// In en, this message translates to:
  /// **'Thanks! Our team will review it.'**
  String get thankYouTag;

  /// No description provided for @thankYouDesc.
  ///
  /// In en, this message translates to:
  /// **'Our team will review your contribution soon, and it will appear on the map after approval.'**
  String get thankYouDesc;

  /// No description provided for @addAnotherContributionButton.
  ///
  /// In en, this message translates to:
  /// **'Add another contribution'**
  String get addAnotherContributionButton;

  /// No description provided for @backToHomeButton.
  ///
  /// In en, this message translates to:
  /// **'Back to Home'**
  String get backToHomeButton;

  /// No description provided for @validationMinRoutePoints.
  ///
  /// In en, this message translates to:
  /// **'Draw at least 2 points on the map'**
  String get validationMinRoutePoints;

  /// No description provided for @validationPinTerminalRequired.
  ///
  /// In en, this message translates to:
  /// **'Pin the terminal location on the map first'**
  String get validationPinTerminalRequired;

  /// No description provided for @validationRequiredField.
  ///
  /// In en, this message translates to:
  /// **'This field is required'**
  String get validationRequiredField;

  /// No description provided for @validationValidFare.
  ///
  /// In en, this message translates to:
  /// **'Enter a valid fare greater than 0'**
  String get validationValidFare;

  /// No description provided for @validationMinProblemDetails.
  ///
  /// In en, this message translates to:
  /// **'Please enter at least 5 characters'**
  String get validationMinProblemDetails;

  /// No description provided for @photoAttached.
  ///
  /// In en, this message translates to:
  /// **'Photo attached'**
  String get photoAttached;

  /// No description provided for @removePhoto.
  ///
  /// In en, this message translates to:
  /// **'Remove photo'**
  String get removePhoto;

  /// No description provided for @adminPanelTitle.
  ///
  /// In en, this message translates to:
  /// **'Admin panel'**
  String get adminPanelTitle;

  /// No description provided for @staffBadge.
  ///
  /// In en, this message translates to:
  /// **'Staff'**
  String get staffBadge;

  /// No description provided for @communityOverviewSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Community overview'**
  String get communityOverviewSubtitle;

  /// No description provided for @totalUsersLabel.
  ///
  /// In en, this message translates to:
  /// **'Total users'**
  String get totalUsersLabel;

  /// No description provided for @activePercentageLabel.
  ///
  /// In en, this message translates to:
  /// **'{percent}% Active'**
  String activePercentageLabel(int percent);

  /// No description provided for @statusActive.
  ///
  /// In en, this message translates to:
  /// **'Active'**
  String get statusActive;

  /// No description provided for @statusDeactivated.
  ///
  /// In en, this message translates to:
  /// **'Deactivated'**
  String get statusDeactivated;

  /// No description provided for @roleModerators.
  ///
  /// In en, this message translates to:
  /// **'Moderators'**
  String get roleModerators;

  /// No description provided for @reviewQueueTitle.
  ///
  /// In en, this message translates to:
  /// **'Review queue'**
  String get reviewQueueTitle;

  /// No description provided for @contributionsPendingReview.
  ///
  /// In en, this message translates to:
  /// **'Contributions pending review'**
  String get contributionsPendingReview;

  /// No description provided for @abuseReportsLabel.
  ///
  /// In en, this message translates to:
  /// **'Abuse reports'**
  String get abuseReportsLabel;

  /// No description provided for @needsAttentionTitle.
  ///
  /// In en, this message translates to:
  /// **'Needs attention'**
  String get needsAttentionTitle;

  /// No description provided for @reportsCountLabel.
  ///
  /// In en, this message translates to:
  /// **'{count} reports'**
  String reportsCountLabel(int count);

  /// No description provided for @manageUsersButton.
  ///
  /// In en, this message translates to:
  /// **'Manage users'**
  String get manageUsersButton;

  /// No description provided for @suggestionReviewButton.
  ///
  /// In en, this message translates to:
  /// **'Review contributions'**
  String get suggestionReviewButton;

  /// No description provided for @suggestionReviewTitle.
  ///
  /// In en, this message translates to:
  /// **'Contribution review'**
  String get suggestionReviewTitle;

  /// No description provided for @suggestionReviewSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Review route contributions and suggestions from the community.'**
  String get suggestionReviewSubtitle;

  /// No description provided for @noPendingReviewItems.
  ///
  /// In en, this message translates to:
  /// **'There are no contributions waiting for review.'**
  String get noPendingReviewItems;

  /// No description provided for @noPendingSuggestions.
  ///
  /// In en, this message translates to:
  /// **'There are no suggestions waiting for review.'**
  String get noPendingSuggestions;

  /// No description provided for @suggestionPendingLabel.
  ///
  /// In en, this message translates to:
  /// **'Pending'**
  String get suggestionPendingLabel;

  /// No description provided for @suggestionIdLabel.
  ///
  /// In en, this message translates to:
  /// **'Suggestion'**
  String get suggestionIdLabel;

  /// No description provided for @suggestionSubmitterLabel.
  ///
  /// In en, this message translates to:
  /// **'Submitted by'**
  String get suggestionSubmitterLabel;

  /// No description provided for @suggestionRouteLabel.
  ///
  /// In en, this message translates to:
  /// **'Route'**
  String get suggestionRouteLabel;

  /// No description provided for @suggestionRevisionLabel.
  ///
  /// In en, this message translates to:
  /// **'Based on revision'**
  String get suggestionRevisionLabel;

  /// No description provided for @suggestionFieldLabel.
  ///
  /// In en, this message translates to:
  /// **'Suggested change'**
  String get suggestionFieldLabel;

  /// No description provided for @suggestionValueLabel.
  ///
  /// In en, this message translates to:
  /// **'Proposed value'**
  String get suggestionValueLabel;

  /// No description provided for @approveSuggestionButton.
  ///
  /// In en, this message translates to:
  /// **'Approve'**
  String get approveSuggestionButton;

  /// No description provided for @rejectSuggestionButton.
  ///
  /// In en, this message translates to:
  /// **'Reject'**
  String get rejectSuggestionButton;

  /// No description provided for @suggestionApprovedMessage.
  ///
  /// In en, this message translates to:
  /// **'Suggestion approved.'**
  String get suggestionApprovedMessage;

  /// No description provided for @suggestionRejectedMessage.
  ///
  /// In en, this message translates to:
  /// **'Suggestion rejected.'**
  String get suggestionRejectedMessage;

  /// No description provided for @rejectSuggestionDialogTitle.
  ///
  /// In en, this message translates to:
  /// **'Reject suggestion'**
  String get rejectSuggestionDialogTitle;

  /// No description provided for @rejectionReasonHint.
  ///
  /// In en, this message translates to:
  /// **'Reason for rejection'**
  String get rejectionReasonHint;

  /// No description provided for @rejectionReasonRequired.
  ///
  /// In en, this message translates to:
  /// **'Enter a reason to reject this suggestion.'**
  String get rejectionReasonRequired;

  /// No description provided for @routeContributionsSectionTitle.
  ///
  /// In en, this message translates to:
  /// **'Route contributions'**
  String get routeContributionsSectionTitle;

  /// No description provided for @noPendingRouteContributions.
  ///
  /// In en, this message translates to:
  /// **'There are no route contributions waiting for review.'**
  String get noPendingRouteContributions;

  /// No description provided for @routeContributionTag.
  ///
  /// In en, this message translates to:
  /// **'Route'**
  String get routeContributionTag;

  /// No description provided for @applyContributionButton.
  ///
  /// In en, this message translates to:
  /// **'Apply'**
  String get applyContributionButton;

  /// No description provided for @routeContributionAppliedMessage.
  ///
  /// In en, this message translates to:
  /// **'Contribution applied. The route is now live.'**
  String get routeContributionAppliedMessage;

  /// No description provided for @routeContributionRejectedMessage.
  ///
  /// In en, this message translates to:
  /// **'Contribution rejected.'**
  String get routeContributionRejectedMessage;

  /// No description provided for @rejectContributionDialogTitle.
  ///
  /// In en, this message translates to:
  /// **'Reject contribution'**
  String get rejectContributionDialogTitle;

  /// No description provided for @sortByLabel.
  ///
  /// In en, this message translates to:
  /// **'Sort by'**
  String get sortByLabel;

  /// No description provided for @sortNewest.
  ///
  /// In en, this message translates to:
  /// **'Newest first'**
  String get sortNewest;

  /// No description provided for @sortOldest.
  ///
  /// In en, this message translates to:
  /// **'Oldest first'**
  String get sortOldest;

  /// No description provided for @sortByType.
  ///
  /// In en, this message translates to:
  /// **'Type'**
  String get sortByType;

  /// No description provided for @untitledRoute.
  ///
  /// In en, this message translates to:
  /// **'Untitled route'**
  String get untitledRoute;

  /// No description provided for @searchByNameOrEmailHint.
  ///
  /// In en, this message translates to:
  /// **'Search by name or email'**
  String get searchByNameOrEmailHint;

  /// No description provided for @filterAll.
  ///
  /// In en, this message translates to:
  /// **'All'**
  String get filterAll;

  /// No description provided for @filterActive.
  ///
  /// In en, this message translates to:
  /// **'Active'**
  String get filterActive;

  /// No description provided for @filterDeactivated.
  ///
  /// In en, this message translates to:
  /// **'Deactivated'**
  String get filterDeactivated;

  /// No description provided for @filterModerators.
  ///
  /// In en, this message translates to:
  /// **'Moderators'**
  String get filterModerators;

  /// No description provided for @filterAdmins.
  ///
  /// In en, this message translates to:
  /// **'Admins'**
  String get filterAdmins;

  /// No description provided for @noUsersFound.
  ///
  /// In en, this message translates to:
  /// **'No users found'**
  String get noUsersFound;

  /// No description provided for @roleUser.
  ///
  /// In en, this message translates to:
  /// **'User'**
  String get roleUser;

  /// No description provided for @roleModerator.
  ///
  /// In en, this message translates to:
  /// **'Moderator'**
  String get roleModerator;

  /// No description provided for @roleAdmin.
  ///
  /// In en, this message translates to:
  /// **'Admin'**
  String get roleAdmin;

  /// No description provided for @contributionsLabel.
  ///
  /// In en, this message translates to:
  /// **'contributions'**
  String get contributionsLabel;

  /// No description provided for @reportsLabel.
  ///
  /// In en, this message translates to:
  /// **'reports'**
  String get reportsLabel;

  /// No description provided for @accountActiveLabel.
  ///
  /// In en, this message translates to:
  /// **'Account active'**
  String get accountActiveLabel;

  /// No description provided for @accountActiveSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Can log in and contribute'**
  String get accountActiveSubtitle;

  /// No description provided for @accountDeactivatedSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Blocked from logging in and contributing'**
  String get accountDeactivatedSubtitle;

  /// No description provided for @promoteToModeratorButton.
  ///
  /// In en, this message translates to:
  /// **'Promote to moderator'**
  String get promoteToModeratorButton;

  /// No description provided for @removeModeratorButton.
  ///
  /// In en, this message translates to:
  /// **'Remove moderator role'**
  String get removeModeratorButton;

  /// No description provided for @onlyAdminCanPromoteMessage.
  ///
  /// In en, this message translates to:
  /// **'Only the admin can promote users'**
  String get onlyAdminCanPromoteMessage;

  /// No description provided for @activateAccountButton.
  ///
  /// In en, this message translates to:
  /// **'Activate account'**
  String get activateAccountButton;

  /// No description provided for @deactivateAccountButton.
  ///
  /// In en, this message translates to:
  /// **'Deactivate account'**
  String get deactivateAccountButton;

  /// No description provided for @userPromotedSnackbar.
  ///
  /// In en, this message translates to:
  /// **'{name} promoted to moderator'**
  String userPromotedSnackbar(String name);

  /// No description provided for @userDemotedSnackbar.
  ///
  /// In en, this message translates to:
  /// **'{name} removed from moderators'**
  String userDemotedSnackbar(String name);

  /// No description provided for @accountActivatedSnackbar.
  ///
  /// In en, this message translates to:
  /// **'{name}\'s account activated'**
  String accountActivatedSnackbar(String name);

  /// No description provided for @accountDeactivatedSnackbar.
  ///
  /// In en, this message translates to:
  /// **'{name}\'s account deactivated'**
  String accountDeactivatedSnackbar(String name);

  /// No description provided for @cannotEditOwnAccountMessage.
  ///
  /// In en, this message translates to:
  /// **'You cannot modify your own role or account status'**
  String get cannotEditOwnAccountMessage;

  /// No description provided for @accountDeactivatedError.
  ///
  /// In en, this message translates to:
  /// **'Your account has been deactivated due to policy violations. Please contact support.'**
  String get accountDeactivatedError;

  /// No description provided for @rejectionReasonLabel.
  ///
  /// In en, this message translates to:
  /// **'Reason: {reason}'**
  String rejectionReasonLabel(String reason);

  /// No description provided for @durationMinutes.
  ///
  /// In en, this message translates to:
  /// **'{count} min'**
  String durationMinutes(int count);

  /// No description provided for @durationHours.
  ///
  /// In en, this message translates to:
  /// **'{hours} h'**
  String durationHours(int hours);

  /// No description provided for @durationHoursMinutes.
  ///
  /// In en, this message translates to:
  /// **'{hours} h {minutes} min'**
  String durationHoursMinutes(int hours, int minutes);

  /// No description provided for @distanceMeters.
  ///
  /// In en, this message translates to:
  /// **'{meters} m'**
  String distanceMeters(int meters);

  /// No description provided for @distanceKilometers.
  ///
  /// In en, this message translates to:
  /// **'{km} km'**
  String distanceKilometers(String km);

  /// No description provided for @fareAmount.
  ///
  /// In en, this message translates to:
  /// **'{amount} EGP'**
  String fareAmount(String amount);

  /// No description provided for @fareUnknown.
  ///
  /// In en, this message translates to:
  /// **'Fare unknown'**
  String get fareUnknown;

  /// No description provided for @journeyOption.
  ///
  /// In en, this message translates to:
  /// **'Option {number}'**
  String journeyOption(int number);

  /// No description provided for @journeyNoResults.
  ///
  /// In en, this message translates to:
  /// **'We couldn\'t find a way between these two places yet.'**
  String get journeyNoResults;

  /// No description provided for @journeyNoResultsHint.
  ///
  /// In en, this message translates to:
  /// **'Try different points, or help us by adding a route you know.'**
  String get journeyNoResultsHint;

  /// No description provided for @walkLegTitle.
  ///
  /// In en, this message translates to:
  /// **'Walk'**
  String get walkLegTitle;

  /// No description provided for @rideLegTitle.
  ///
  /// In en, this message translates to:
  /// **'Take the {vehicle}'**
  String rideLegTitle(String vehicle);

  /// No description provided for @waitAbout.
  ///
  /// In en, this message translates to:
  /// **'Wait about {time}'**
  String waitAbout(String time);

  /// No description provided for @rideFor.
  ///
  /// In en, this message translates to:
  /// **'Ride for {time}'**
  String rideFor(String time);

  /// No description provided for @journeyFollow.
  ///
  /// In en, this message translates to:
  /// **'Follow my journey'**
  String get journeyFollow;

  /// No description provided for @journeyStopFollowing.
  ///
  /// In en, this message translates to:
  /// **'Stop following'**
  String get journeyStopFollowing;

  /// No description provided for @journeyLocating.
  ///
  /// In en, this message translates to:
  /// **'Finding where you are…'**
  String get journeyLocating;

  /// No description provided for @journeyStepOf.
  ///
  /// In en, this message translates to:
  /// **'Step {current} of {total}'**
  String journeyStepOf(int current, int total);

  /// No description provided for @journeyRemaining.
  ///
  /// In en, this message translates to:
  /// **'{time} left'**
  String journeyRemaining(String time);

  /// No description provided for @journeyToEndOfStep.
  ///
  /// In en, this message translates to:
  /// **'{distance} to the end of this step'**
  String journeyToEndOfStep(String distance);

  /// No description provided for @journeyOffRoute.
  ///
  /// In en, this message translates to:
  /// **'You seem to be off the route.'**
  String get journeyOffRoute;

  /// No description provided for @journeyArrived.
  ///
  /// In en, this message translates to:
  /// **'You\'ve arrived!'**
  String get journeyArrived;

  /// No description provided for @journeyDone.
  ///
  /// In en, this message translates to:
  /// **'Done'**
  String get journeyDone;

  /// No description provided for @journeyNow.
  ///
  /// In en, this message translates to:
  /// **'Now'**
  String get journeyNow;

  /// No description provided for @tapMapToPlacePoint.
  ///
  /// In en, this message translates to:
  /// **'Tap on the map to place a point'**
  String get tapMapToPlacePoint;

  /// No description provided for @tapMapToSetOrigin.
  ///
  /// In en, this message translates to:
  /// **'Tap on the map to set your origin'**
  String get tapMapToSetOrigin;

  /// No description provided for @tapMapToSetDestination.
  ///
  /// In en, this message translates to:
  /// **'Tap on the map to set your destination'**
  String get tapMapToSetDestination;

  /// No description provided for @selectedPoint.
  ///
  /// In en, this message translates to:
  /// **'Selected point'**
  String get selectedPoint;

  /// No description provided for @fromHere.
  ///
  /// In en, this message translates to:
  /// **'From here'**
  String get fromHere;

  /// No description provided for @toHere.
  ///
  /// In en, this message translates to:
  /// **'To here'**
  String get toHere;

  /// No description provided for @chooseOrigin.
  ///
  /// In en, this message translates to:
  /// **'Choose origin'**
  String get chooseOrigin;

  /// No description provided for @chooseDestination.
  ///
  /// In en, this message translates to:
  /// **'Choose destination'**
  String get chooseDestination;

  /// No description provided for @swapEndpointsTooltip.
  ///
  /// In en, this message translates to:
  /// **'Swap origin and destination'**
  String get swapEndpointsTooltip;

  /// No description provided for @pickFromMapShort.
  ///
  /// In en, this message translates to:
  /// **'Map'**
  String get pickFromMapShort;

  /// No description provided for @useCurrentLocationGps.
  ///
  /// In en, this message translates to:
  /// **'Use current location (GPS)'**
  String get useCurrentLocationGps;

  /// No description provided for @currentLocationGps.
  ///
  /// In en, this message translates to:
  /// **'Current location (GPS)'**
  String get currentLocationGps;

  /// No description provided for @setAsOrigin.
  ///
  /// In en, this message translates to:
  /// **'Set as origin'**
  String get setAsOrigin;

  /// No description provided for @setAsDestination.
  ///
  /// In en, this message translates to:
  /// **'Set as destination'**
  String get setAsDestination;

  /// No description provided for @districtsSectionTitle.
  ///
  /// In en, this message translates to:
  /// **'Districts'**
  String get districtsSectionTitle;

  /// No description provided for @searchDistrictsHint.
  ///
  /// In en, this message translates to:
  /// **'Search districts...'**
  String get searchDistrictsHint;

  /// No description provided for @couldNotLoadDistricts.
  ///
  /// In en, this message translates to:
  /// **'Could not load districts.'**
  String get couldNotLoadDistricts;

  /// No description provided for @noMatchingDistricts.
  ///
  /// In en, this message translates to:
  /// **'No matching districts found.'**
  String get noMatchingDistricts;

  /// No description provided for @searchButton.
  ///
  /// In en, this message translates to:
  /// **'Search'**
  String get searchButton;

  /// No description provided for @bestOptionsTitle.
  ///
  /// In en, this message translates to:
  /// **'Best options'**
  String get bestOptionsTitle;

  /// No description provided for @filterResults.
  ///
  /// In en, this message translates to:
  /// **'Filter results'**
  String get filterResults;

  /// No description provided for @filterVehicleTypesTitle.
  ///
  /// In en, this message translates to:
  /// **'Vehicle types'**
  String get filterVehicleTypesTitle;

  /// No description provided for @filterVehicleTypesSubtitle.
  ///
  /// In en, this message translates to:
  /// **'Choose one or more. We\'ll only show journeys using these vehicles.'**
  String get filterVehicleTypesSubtitle;

  /// No description provided for @filterMaxFareLabel.
  ///
  /// In en, this message translates to:
  /// **'Maximum fare (EGP)'**
  String get filterMaxFareLabel;

  /// No description provided for @filterMaxFareHint.
  ///
  /// In en, this message translates to:
  /// **'No limit'**
  String get filterMaxFareHint;

  /// No description provided for @filterClearAll.
  ///
  /// In en, this message translates to:
  /// **'Clear filters'**
  String get filterClearAll;

  /// No description provided for @filterResultsCount.
  ///
  /// In en, this message translates to:
  /// **'Showing {shown} of {total} results'**
  String filterResultsCount(int shown, int total);

  /// No description provided for @filterNoMatchingJourneys.
  ///
  /// In en, this message translates to:
  /// **'No journeys match your filters'**
  String get filterNoMatchingJourneys;

  /// No description provided for @filterNoMatchingJourneysHint.
  ///
  /// In en, this message translates to:
  /// **'Try selecting different vehicle types or increasing the maximum fare.'**
  String get filterNoMatchingJourneysHint;

  /// No description provided for @sortFastest.
  ///
  /// In en, this message translates to:
  /// **'Fastest'**
  String get sortFastest;

  /// No description provided for @sortCheapest.
  ///
  /// In en, this message translates to:
  /// **'Cheapest'**
  String get sortCheapest;

  /// No description provided for @bestBadge.
  ///
  /// In en, this message translates to:
  /// **'Best'**
  String get bestBadge;

  /// No description provided for @directJourney.
  ///
  /// In en, this message translates to:
  /// **'Direct'**
  String get directJourney;

  /// No description provided for @transfersCount.
  ///
  /// In en, this message translates to:
  /// **'{count, plural, =1{1 transfer} other{{count} transfers}}'**
  String transfersCount(int count);

  /// No description provided for @journeyStepsTitle.
  ///
  /// In en, this message translates to:
  /// **'Journey steps'**
  String get journeyStepsTitle;

  /// No description provided for @startFromOrigin.
  ///
  /// In en, this message translates to:
  /// **'Start from your origin'**
  String get startFromOrigin;

  /// No description provided for @arrivedAtDestination.
  ///
  /// In en, this message translates to:
  /// **'Arrived at destination'**
  String get arrivedAtDestination;

  /// No description provided for @totalTimeAndFare.
  ///
  /// In en, this message translates to:
  /// **'Total time · Total fare'**
  String get totalTimeAndFare;

  /// No description provided for @arrivedSafelyTitle.
  ///
  /// In en, this message translates to:
  /// **'You\'ve arrived safely!'**
  String get arrivedSafelyTitle;

  /// No description provided for @howWasJourneyQuestion.
  ///
  /// In en, this message translates to:
  /// **'How was your journey?'**
  String get howWasJourneyQuestion;

  /// No description provided for @feedbackGreat.
  ///
  /// In en, this message translates to:
  /// **'It was great'**
  String get feedbackGreat;

  /// No description provided for @feedbackBad.
  ///
  /// In en, this message translates to:
  /// **'It was bad'**
  String get feedbackBad;

  /// No description provided for @reportDifferentRoute.
  ///
  /// In en, this message translates to:
  /// **'Route was different? Report it'**
  String get reportDifferentRoute;

  /// Where to board a ride: the name of a nearby landmark
  ///
  /// In en, this message translates to:
  /// **'Board near {place}'**
  String rideBoardAt(String place);

  /// Where to get off a ride: the name of a nearby landmark
  ///
  /// In en, this message translates to:
  /// **'Get off near {place}'**
  String rideAlightAt(String place);

  /// Accessibility label for the picture of the hand signal for a ride
  ///
  /// In en, this message translates to:
  /// **'Hand signal to stop this vehicle'**
  String get rideGestureLabel;

  /// No description provided for @viewRouteOnMapHint.
  ///
  /// In en, this message translates to:
  /// **'Tap card to view on map'**
  String get viewRouteOnMapHint;

  /// No description provided for @contributedRouteLegend.
  ///
  /// In en, this message translates to:
  /// **'Contributed route'**
  String get contributedRouteLegend;

  /// No description provided for @storedRoutesLegend.
  ///
  /// In en, this message translates to:
  /// **'Stored routes'**
  String get storedRoutesLegend;

  /// No description provided for @routeGeometryUnavailable.
  ///
  /// In en, this message translates to:
  /// **'Route path is not available for this contribution.'**
  String get routeGeometryUnavailable;

  /// No description provided for @storedRoutesLoadFailed.
  ///
  /// In en, this message translates to:
  /// **'Could not load stored routes.'**
  String get storedRoutesLoadFailed;

  /// No description provided for @appTagline.
  ///
  /// In en, this message translates to:
  /// **'Find microbus, minivan, and bus routes across your city.'**
  String get appTagline;

  /// No description provided for @changingLanguage.
  ///
  /// In en, this message translates to:
  /// **'Changing language...'**
  String get changingLanguage;

  /// No description provided for @alightAlarmTitle.
  ///
  /// In en, this message translates to:
  /// **'Prepare to get off'**
  String get alightAlarmTitle;

  /// No description provided for @alightAlarmBody.
  ///
  /// In en, this message translates to:
  /// **'You are approaching your stop on {route}.'**
  String alightAlarmBody(String route);
}

class _AppLocalizationsDelegate
    extends LocalizationsDelegate<AppLocalizations> {
  const _AppLocalizationsDelegate();

  @override
  Future<AppLocalizations> load(Locale locale) {
    return SynchronousFuture<AppLocalizations>(lookupAppLocalizations(locale));
  }

  @override
  bool isSupported(Locale locale) =>
      <String>['ar', 'en'].contains(locale.languageCode);

  @override
  bool shouldReload(_AppLocalizationsDelegate old) => false;
}

AppLocalizations lookupAppLocalizations(Locale locale) {
  // Lookup logic when only language code is specified.
  switch (locale.languageCode) {
    case 'ar':
      return AppLocalizationsAr();
    case 'en':
      return AppLocalizationsEn();
  }

  throw FlutterError(
    'AppLocalizations.delegate failed to load unsupported locale "$locale". This is likely '
    'an issue with the localizations generation tool. Please file an issue '
    'on GitHub with a reproducible sample app and the gen-l10n configuration '
    'that was used.',
  );
}
