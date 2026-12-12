# Native Island

A lightweight Android Dynamic Island project built with Kotlin, native Android Views, and custom Canvas drawing.

## Current functionality

- Accessibility overlay with Dynamic Island pill and iPhone 13-style notch
- Customizable island width, height, and position
- Optional notification previews in a temporary expanded island card
- Notification previews use Android's NotificationListenerService and require the user to grant Notification access
- No Jetpack Compose, root access, or Shizuku required
- Minimum Android version: Android 10 (API 29)

## Enable Native Island

1. Install the APK and open Native Island.
2. Enable **Native Island overlay** in Android Accessibility settings.
3. Enable **Native Island notifications** in Android Notification access settings.

Both permissions are separate. The accessibility service hosts the floating overlay; notification access reads posted notification title and text so the app can show a short preview. You can revoke either permission at any time in Android settings.

Notification previews appear for about 4.5 seconds. This first version is display-only; tapping notifications or replying from the island is not implemented yet.

## Build an APK

Every push to `main`, pull request targeting `main`, or manual workflow dispatch runs the Android build. Download the `native-island-debug-apk` artifact from the latest successful run in the Actions tab.
