# WinUI3ify

A 100% FOSS, root-powered WinUI 3 / Fluent 2 launcher & system-injection suite blending the **Windows Phone 8.1 Mobile** layout with **Windows 11 / Surface Duo 12L** visual craft, built with Kotlin, Jetpack Compose, [Haze](https://github.com/chrisbanes/haze), [Microsoft Fluent System Icons](https://github.com/microsoft/fluentui-system-icons), [Selawik](https://github.com/microsoft/Selawik), [libsu](https://github.com/topjohnwu/libsu), and **Modern Xposed API 102** (`io.github.libxposed`).

## Target Environment

- **Device**: Motorola Moto G Stylus 2025 (`arm64-v8a`, 4K page-aligned)
- **OS**: Android 14–16 QPR2 (`minSdk = 34`, `targetSdk = 35`, `compileSdk = 37` for `libxposed:102.0.0`, compiled with **JDK 17**)
- **Root & Xposed**: KernelSU + LSPosed 2.2.3 (`libxposed` API 102)
- **100% FOSS**: Zero Google Play Services (`com.google.android.gms.*`) or Firebase dependencies

## Architecture (4 Connected Layers)

1. **WinUI 3 × WP 8.1 Launcher**:
   - 2-page `HorizontalPager` (6-column frosted Live Tile Start Screen + frameless alphabetical All Apps with A–Z Jump Grid and Windows 11 6dp search bar).
   - Cool dark-slate & frosted Light Mode themes, Haze real-time backdrop blur + 2% monochrome noise grain, directional `1dp` specular borders, bundled Selawik fonts + Custom `.ttf` font loader, tabular numerals, Stylus Reveal hover halo, and crisp Android haptics.
2. **Global WinUI 3 System Overlays (`WinUiOverlayService`)**:
   - Renders the Surface Duo 12L × WinUI 3 Quick Settings flyout (cyan active toggles, chunky Brightness & Volume pill sliders, Media strip, `#141820` telemetry footer) and a 2.5s auto-hiding compact Volume flyout over **any app** via `TYPE_APPLICATION_OVERLAY` with native Android 14+ behind-window blur (`FLAG_BLUR_BEHIND`, radius 48).
   - Includes **Test Global QS**, **Test Volume**, an optional invisible top-right corner swipe trigger strip, and automatic `libsu` `SYSTEM_ALERT_WINDOW` grant (`appops set com.winui3ify.launcher SYSTEM_ALERT_WINDOW allow`).
3. **Modern Xposed API 102 Module (`com.android.systemui` Only)**:
   - Packaged with `META-INF/xposed/{module.prop, java_init.list, scope.list}` (`minApiVersion=102`, `exceptionMode=protective`).
   - Direct-Boot-safe (`createDeviceProtectedStorageContext()` + `XposedServiceHelper` RemotePreferences) with a **Master Injection Kill Switch** defaulted to OFF.
   - Defensive Android 16 QPR2 SystemUI hooks using strictly the API 102 interceptor-chain model:
     - **Top-Right 45% Quick Settings Intercept** (left 55% stays stock Notifications)
     - **Volume Flyout Intercept** (`VolumeDialogImpl` with immediate fail-open fallback)
     - **Fluent Status Bar Clock** (`tnum` tabular numerals + subtle spacing)
   - In-app **System Injection Control Center** inside Fluent Settings with live Root/Overlay/Xposed status chips, individual toggles, Soft-Restart SystemUI confirmation, and a live **Hook Diagnostics Log** viewer.
4. **Companion Systemless KernelSU RRO Module (`WinUI3ify-FluentRRO.zip`)**:
   - Signed, 4K-aligned `WinUI3ifyFrameworkOverlay.apk` (`android`, 8dp dialog corners, cool slate surfaces, `#60CDFF` cyan fallback) and `WinUI3ifySystemUIOverlay.apk` (`com.android.systemui`, 8dp QS/notification corners, MIT-compatible Fluent status bar vectors).
   - Strictly systemless (`system/product/overlay/`, no `init.rc`, no `post-fs-data.sh` `/system` edits) so KernelSU Safe Mode always disables it cleanly.

## Building Locally

```bash
./gradlew assembleDebug
./scripts/build-rro-module.sh
```

Outputs:
- `app/build/outputs/apk/debug/app-debug.apk`
- `build/outputs/ksu/WinUI3ify-FluentRRO.zip`

## Auto-Builds & Obtainium

Every push to `main` builds both `app-debug.apk` and `WinUI3ify-FluentRRO.zip` in GitHub Actions, uploads both as workflow artifacts, and attaches both to the rolling `latest-debug` pre-release.
