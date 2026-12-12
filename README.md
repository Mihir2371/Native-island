# Native Island

A lightweight Android Dynamic Island project built with Kotlin, native Android Views, and custom Canvas drawing.

## Current stage — floating island foundation

- Accessibility overlay using Android's `TYPE_ACCESSIBILITY_OVERLAY`
- Dynamic Island pill and iPhone 13-style notch with straight vertical side edges
- Customizable width and height
- Customizable horizontal and vertical position
- Settings persist using SharedPreferences and update the overlay live
- No Jetpack Compose or AndroidX UI dependencies
- Minimum Android version: Android 10 (API 29)
- GitHub Actions debug APK build

## Enable the overlay

1. Install the APK and open Native Island.
2. Choose the shape, size, and position.
3. Tap **Enable / manage accessibility service**.
4. Enable **Native Island overlay** in Android Accessibility settings.

The accessibility service is only used to host the overlay. It does not retrieve window content, inspect accessibility events, or perform gestures. Android requires the user to enable the service manually.

## Build an APK

Every push to `main`, pull request targeting `main`, or manual workflow dispatch runs the Android build.

To download the APK:

1. Open the repository's **Actions** tab.
2. Open the latest **Android CI** run.
3. Download the `native-island-debug-apk` artifact.
