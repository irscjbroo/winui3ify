# WinUI3ify

A 100% FOSS, root-powered Android launcher blending the iconic **Windows Phone 8.1 Mobile** layout with modern **WinUI 3 / Fluent 2** frosted Acrylic/Mica glass, iconography, and stylus-aware design, powered by Kotlin, Jetpack Compose, and [libsu](https://github.com/topjohnwu/libsu).

## Features

- **Windows Phone 8.1 Layout × WinUI 3 Glass**:
  - **2-Page Horizontal Panorama**: Swipe smoothly between the **Start Screen Live Tile Mosaic** and the **Alphabetical All Apps** list (or tap Start / All Apps / Search in the floating WinUI 3 Command Bar).
  - **6-Column Frosted Live Tile Grid**: Supports **Small (`1×1`)**, **Medium (`2×2`)**, and **Wide (`4×2`)** Acrylic/Mica tiles over your live Android wallpaper using Android `RenderEffect` blur and crisp `1px` translucent hairline strokes.
  - **Built-in Hero Live Tiles**: Wide Clock + Live Battery/CPU Telemetry tile and Medium Root/Quick Status tile at the top of Start.
  - **WP 8.1 Tile Edit Mode**: Long-press any pinned tile to cycle its size (`Small → Medium → Wide`), reorder it, or unpin it.
  - **Alphabetical All Apps + A–Z Jump Grid**: Classic WP 8.1 frosted glass letter headers (`#`, `A`–`Z`) that open an interactive 4-column A–Z Jump Grid overlay, paired with a WinUI 3 search bar and one-tap Pin to Start.
  - **Stylus Hover Support**: Responds to `MotionEvent.TOOL_TYPE_STYLUS` / `ACTION_HOVER_MOVE` (and Compose stylus/pointer hover) with subtle Fluent hover fills, illuminated borders, and radial Reveal glow across tiles, app rows, jump grid tiles, command bar icons, and Quick Settings controls.
- **Root Quick Settings Flyout (`libsu`)**:
  - Requests and maintains a root shell cleanly, failing gracefully with a status badge and Retry action when root is unavailable.
  - Root-powered **Wi-Fi** (`svc wifi`), **Bluetooth** (`svc bluetooth`), and **Dark Mode** (`cmd uimode night`) toggles, plus a live **Battery & CPU** info row.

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
