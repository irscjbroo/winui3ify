# WinUI3ify

A 100% FOSS, root-powered WinUI 3 / Windows 11 Android launcher built with Kotlin, Jetpack Compose, and [libsu](https://github.com/topjohnwu/libsu).

## Features (v1)

- **Android Home Launcher**: Registers `MainActivity` with `CATEGORY_HOME` / `CATEGORY_DEFAULT`, enumerates installed launchable apps, listens for package installs/updates, and persists pinned apps.
- **WinUI 3 / Fluent UI Shell**:
  - Bottom frosted Acrylic/Mica taskbar using Android `RenderEffect` blur and a crisp `1px` translucent hairline stroke, featuring a Start button, pinned apps, live clock, and Quick Settings tray trigger.
  - Start Menu flyout with Pinned tiles, searchable alphabetical All Apps list, and one-tap pin/unpin.
  - **Stylus Hover Support**: Responds to `MotionEvent.TOOL_TYPE_STYLUS` / `ACTION_HOVER_MOVE` (and Compose stylus/pointer hover) with subtle Fluent hover fill, illuminated border, and radial Reveal glow on taskbar icons, Start tiles, and Quick Settings controls.
- **Root Quick Settings Flyout (`libsu`)**:
  - Requests and maintains a root shell cleanly, failing gracefully with a status badge and Retry action when root is unavailable.
  - Windows 11-style Quick Settings toggles powered by root shell commands:
    - **Wi-Fi** (`svc wifi enable` / `disable`)
    - **Bluetooth** (`svc bluetooth enable` / `disable`)
    - **Dark Mode** (`cmd uimode night yes` / `no`)
  - Live **Battery & CPU** info row (charging state, temperature, CPU utilization/frequency).

## Requirements

- **100% FOSS**: Zero Google Play Services (`com.google.android.gms.*`) or Firebase dependencies.
- **Android 14+** (`minSdk = 34`, `targetSdk = 35`), compiled with **JDK 17**.
- Root manager (Magisk, KernelSU, or APatch) optional for launching apps, required for Quick Settings shell toggles.

## Building Locally

```bash
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Auto-Builds & Obtainium

Every push to `main` builds `app-debug.apk` in GitHub Actions and updates the rolling `latest-debug` pre-release so it can be downloaded directly on a phone or tracked in [Obtainium](https://github.com/ImranR98/Obtainium) (enable **Include prereleases**).
