# WinUI3ify

A 100% FOSS, root-powered Android launcher blending the **Windows Phone 8.1 Mobile** layout with first-party **WinUI 3 / Fluent 2** visual craft—built with Kotlin, Jetpack Compose, [Haze](https://github.com/chrisbanes/haze), [Microsoft Fluent System Icons](https://github.com/microsoft/fluentui-system-icons), [Selawik](https://github.com/microsoft/Selawik), and [libsu](https://github.com/topjohnwu/libsu).

## Features

- **True Backdrop Acrylic & Mica (Haze + Noise Grain)**:
  - Real-time GPU backdrop blur (`dev.chrisbanes.haze:haze` + `haze-materials`) with tinted overlay and a procedural 2% monochrome noise grain on all floating overlays (Quick Settings, Notification Center, Fluent Settings, Tile Edit context bar, A–Z Jump Grid, and bottom Command Bar), paired with subtle tinted Mica on base Live Tiles and icon cards.
  - **Transparency effects** toggle in Fluent Settings cleanly falls back to solid Fluent surface colors (`#202020` dark / `#F3F3F3` light).
- **WinUI 3 Directional Specular Elevation Borders & Strict Fluent Geometry**:
  - `1dp` vertical linear-gradient specular borders (`fluentElevationBorder`) across all Live Tiles, flyouts, cards, and buttons.
  - Nested corner-radius hierarchy: `8dp` on floating flyouts and command bar, `4dp` on inner controls, and a configurable **Live Tile corner radius** slider (`0dp`–`16dp`, default `6dp`).
  - Animated `3dp` Windows 11 active indicator pills on the bottom Command Bar.
- **Official Microsoft Fluent Icons + Regular ↔ Filled State Transitions**:
  - Powered 100% by `com.microsoft.design:fluent-system-icons` (zero Material icon dependencies), smoothly crossfading from Regular (outline) to Filled when active/enabled.
- **Authentic Typography & Tabular Numerals**:
  - Bundles Microsoft's open-source **Selawik** font family (`res/font`) with a **Custom Font (`.ttf`)** SAF file picker in Fluent Settings so you can load your own local Segoe UI Variable `.ttf`.
  - Tabular numerals (`tnum`) on the live clock, battery percentage, and CPU/RAM telemetry.
- **Windows Phone 8.1 Panorama + First-Party Motion, Stylus Reveal & Haptics**:
  - 2-page `HorizontalPager` between the 6-column Live Tile Start Screen (Small `1×1`, Medium `2×2`, Wide `4×2` with long-press edit mode) and alphabetical All Apps with the A–Z Jump Grid.
  - Fluent easing curves (`200ms` Fast-Out-Slow-In `14dp` slide-up entrances, `140ms` `CubicBezierEasing(1f, 0f, 1f, 1f)` dismissals), radial **Fluent Reveal** stylus hover halo (`ACTION_HOVER_MOVE`), and crisp Android `HapticFeedbackConstants` (`CLOCK_TICK` / `CONTEXT_CLICK`).
- **Root Quick Settings, Media Card & Notification Center (`libsu`)**:
  - Root-powered **Wi-Fi** (`svc wifi`), **Bluetooth** (`svc bluetooth`), and **Dark Mode** (`cmd uimode night`) toggles with graceful non-root fallback badge, plus a Fluent Media controls card, live Battery/CPU/RAM telemetry footer, and Notification Center flyout.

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
