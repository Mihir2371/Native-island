# Native Island

A lightweight Android Dynamic Island project built with Kotlin, native Android Views, and custom Canvas drawing.

## Project status

**Stage 1 — project foundation**

- Android application skeleton
- Kotlin + native Android View system
- Custom Canvas rendering for the starter screen
- No Jetpack Compose or Compose dependencies
- No AndroidX UI dependencies
- Minimum Android version: Android 10 (API 29)
- GitHub Actions debug APK build
- No island behavior has been implemented yet

## Build an APK

Every push to `main`, pull request targeting `main`, or manual workflow dispatch runs the Android build.

To download the APK:

1. Open the repository's **Actions** tab.
2. Open the latest **Android CI** run.
3. Download the `native-island-debug-apk` artifact.

The artifact contains `app-debug.apk`.

## Development approach

Features will be added in small, verifiable stages. The planned overlay approach uses Android's Accessibility Service overlay APIs and does not require root or Shizuku.
