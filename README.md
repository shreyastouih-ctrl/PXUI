# PXUI — Pixel Launcher for Android

PXUI is a native **Kotlin + Jetpack Compose** Android home-screen replacement (`CATEGORY_HOME`) that turns any Android 10+ phone into an authentic Google Pixel Launcher experience.

## Download & Install

1. Open the **[Releases](https://github.com/shreyastouih-ctrl/PXUI/releases)** page on GitHub.
2. Download **`PXUI-v2.0.apk`** from the latest release assets.
3. Open the downloaded `.apk` file on your Android phone and allow **Install unknown apps** when prompted.
4. Launch **PXUI Launcher**, then tap **Set** on the **Turn on Pixel Home** banner (or go to **Settings → Apps → Default apps → Home app → PXUI Launcher**).

> **Requirements:** Android 10 (`API 29`) or higher. Material You dynamic wallpaper colors apply automatically on Android 12+ (`API 31+`), and native adaptive monochrome themed icons apply on Android 13+ (`API 33+`) with tonal fallbacks on earlier versions.

## Features

- **Pixel 11 Pro / Android 17 Home Grid (`HomeScreen.kt`):** Minimal At a Glance header with weather/status pill, default 5-column (or 4-column) app grid with circular blurred folders, **hide home screen labels** option (labels stay visible inside folders and the app drawer), and a docked bottom Search Pill (search, voice, and customizable quick action: `Lens`, `Camera`, `Assistant`, `Files`, `Settings`, `Apps`).
- **Two Home Layout Styles:** Switch live between **Pixel 11 Pro Grid** (default) and **Expressive Cards** (`Pixel 11a` dashboard).
- **Custom Pixel-Inspired Adaptive Logo:** Custom geometric Pixel emblem adaptive icon (`ic_launcher_foreground`, `ic_launcher_background`, Android 13+ `ic_launcher_monochrome`) and matching in-app mark.
- **Launcher Settings (`LauncherSettingsScreen.kt`):** Backed by **Jetpack DataStore Preferences** with live preview — configure **Grid Columns** (`4` / `5`), **Show/Hide Home Labels**, **Icon Shape** (`Circle`, `Squircle`, `Pebble`, `Rounded Square`), **Themed Icons**, **Color Palette**, **Card Style**, **Search Pill Quick Action**, **Auto-open Drawer Keyboard**, **24-hour Clock**, and **Default Home App** chooser.
- **Translucent Blurred App Drawer (`AppDrawerSheet.kt`):** Spring physics (`dampingRatio = 0.8f, stiffness = 400f`), rounded top corners, Android 12+ `RenderEffect` backdrop blur (frosted fallback on Android 10–11), fixed 5-icon Suggested row with divider, fuzzy subsequence search, and draggable A–Z letter scrubber.
- **Split Long-Press Context Menu (`AppContextMenu.kt`):** Two floating Material 3 cards — **Shortcuts** (dynamic/static `LauncherApps` shortcuts with graceful `SecurityException` handling) and **Actions** (*App Info*, *Freeform / Pop-out*, *Pin/Unpin to Home*, Dock/Folder actions, and *Uninstall*).
- **Private & On-Device:** Zero `INTERNET` permission, zero analytics, DataStore settings persistence, and local JSON layout persistence.

## Build from Source

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build debug APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug
```

## License & Notes

Built with Kotlin, Jetpack Compose Material 3, and Gradle.
