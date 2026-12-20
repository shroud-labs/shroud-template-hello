# Hello

A Compose Multiplatform app for Android and iOS, made with [Shroud](https://github.com/shroud-labs/Shroud).

## Build

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run on a simulator, or
  `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` to build the shared framework.

## Layout

- `composeApp/`: all shared UI and logic (`commonMain`), plus small Android and iOS entry points.
- `androidApp/`: the Android application.
- `iosApp/`: the Xcode project for iOS.
- `api/`: OpenAPI specs for backends.
- `shroud.yaml`: tells Shroud which composable to run in its live preview.

## CI

Pull requests must pass the `CI passed` check (Android + iOS build) before they can merge into `main`. Tester builds go to Firebase App Distribution and TestFlight once their secrets are set. See [`docs/CI.md`](docs/CI.md).
