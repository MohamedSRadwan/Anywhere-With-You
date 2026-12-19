# Anywhere With You

## Build dependencies

The Flutter client is in [`frontend/`](frontend/). Build it with:

- Flutter SDK with Dart 3.12.2 or newer, as required by
  [`frontend/pubspec.yaml`](frontend/pubspec.yaml)
- Android SDK and an emulator or device for Android builds
- Xcode on macOS only when building for iOS
- A backend instance and the runtime values copied from
  [`frontend/env.example`](frontend/env.example) into an untracked `frontend/env.dev`

Install the pinned package dependencies from the Flutter package manifest:

```bash
cd frontend
flutter pub get
flutter run
```

Platform SDKs and credentials are project dependencies; local IDE paths and
machine-specific settings are not required.
