# PXUI — Pixel Launcher for Android

PXUI is a native **Kotlin + Jetpack Compose** Android home-screen replacement (`CATEGORY_HOME`) that turns any Android 10+ phone into an authentic Google Pixel Launcher experience.

## Download & Install

1. Open the **[Releases](https://github.com/shreyastouih-ctrl/PXUI/releases)** page on GitHub.
2. Download **`PXUI-v1.2.apk`** from the latest release assets.
3. Open the downloaded `.apk` file on your Android phone and allow **Install unknown apps** when prompted.
4. Launch **PXUI Launcher**, then tap **Set** on the **Turn on Pixel Home** banner (or go to **Settings → Apps → Default apps → Home app → PXUI Launcher**).

> **Requirements:** Android 10 (`API 29`) or higher. Material You dynamic wallpaper colors apply automatically on Android 12+ (`API 31+`), and native adaptive monochrome themed icons apply on Android 13+ (`API 33+`) with tonal fallbacks on earlier versions.

## Features

- **Custom Pixel-Inspired Adaptive Logo:** Custom geometric Pixel emblem adaptive icon (`ic_launcher_foreground`, `ic_launcher_background`, Android 13+ `ic_launcher_monochrome`) and matching in-app mark.
- **Customize Pixel Home Studio:** Live miniature preview studio accessible directly from the **Customize** tile or empty-space long press — change **Color Palette** (`Pixel 11a`, `Dynamic`, `Slate`, `Sage`, `Lavender`), **Icon Shape** (`Drop`, `Circle`, `Squircle`, `Pill`), **Card Style** (`Solid`, `Frosted`, `Glass`), widget visibility (`Weather & Clock`, `Search Bar`, `Ask Gemini`, `Dock`), **Weather Location Label**, **24-hour Clock**, and **App Drawer Columns** (`4x` / `5x`).
- **Pixel 11a Expressive Dashboard:** Warm Material 3 Expressive card layout pairing a live Weather/Status card with a stacked 2-line Pill Clock (`EEE, MMM d`, live clock, alarm/charging footer).
- **Search & Quick Actions Bar:** Rounded search pill with voice trigger paired with a 4-tile quick-actions bar (`Apps`, `Messages`, `Browser`, `Customize`).
- **Squircle Folders & Inline App Picker:** Left 2×2 customizable folders with tonal popup, inline rename, and an **Edit** mode checklist to add or remove any installed app directly, beside an `Ask Gemini` highlight pill and 2×3 quick-capture grid (`Camera`, `Gallery`, `File`, `Video`, `Search`, `Clock`).
- **5-Slot Dock & Swipe-Up App Drawer:** Multi-shape monochrome or colorful themed app icons in the bottom dock plus a spring-animated A–Z drawer with Suggested row, instant search, and draggable letter scrubber.
- **Long-Press App Actions:** Contextual popup with Pin/Remove from Home, Dock pinning, Folder grouping, App Info, Uninstall, and dynamic `LauncherApps` shortcuts when set as the active Home app.
- **Private & On-Device:** Zero `INTERNET` permission, zero analytics, and local JSON layout persistence.

## Build from Source

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build debug APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug
```

## License & Notes

Built with Kotlin, Jetpack Compose Material 3, and Gradle.
