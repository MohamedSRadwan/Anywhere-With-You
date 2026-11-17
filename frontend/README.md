# Anywhere with you

## setup
- create the local environment file:
```
cp env.example env.dev
```
- fill in `BACKEND_API` and the Google OAuth client IDs in `env.dev`.

## running
- install dependencies:
```
flutter pub get
```
- generate localizations
```
flutter gen-l10n
```
- run on Android:
```
flutter run
```
- run on chrome (must use port `45569`):
```
flutter run -d chrome --web-port 45569
```
> The web Google OAuth client is configured in Google Cloud Console with
> `http://localhost:45569` as an authorized origin, so Google sign-in only works
> on that port while running locally. If you use another port, add it to the
> OAuth client's authorized origins first.

> On the Android emulator, `localhost` points to the emulator itself. Use
> `BACKEND_API=http://10.0.2.2:8080` in `env.dev` to reach the backend running
> on your machine.

## Architecture
- riverpod + mvvm
