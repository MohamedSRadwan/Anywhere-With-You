# Anywhere with you

## Build dependencies

- Flutter SDK with Dart 3.12.2 or newer (the minimum is declared in
  `pubspec.yaml`)
- Android SDK and an emulator or device for Android builds
- Xcode on macOS for iOS builds
- A reachable backend and Google OAuth client IDs for the platforms being built

## Setup

Create the untracked runtime environment file:

```
cp env.example env.dev
```

Fill in `BACKEND_API` and the Google OAuth client IDs in `env.dev`. Do not
commit this file. The values are runtime configuration, while Flutter, Dart,
the platform SDKs, and the packages in `pubspec.yaml` are build dependencies.

## Running

Install the package dependencies:

```
flutter pub get
```

Generate localizations:

```
flutter gen-l10n
```

Run on Android:

```
flutter run
```

Run on Chrome:

```
flutter run -d chrome --web-port 45569
```

For web Google sign-in, the selected development origin must be registered on
the OAuth client. For an Android emulator, configure `BACKEND_API` with an
address reachable from the emulator rather than assuming that `localhost`
refers to the development machine.

## Architecture
- riverpod + mvvm
