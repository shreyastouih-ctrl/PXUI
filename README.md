# PXUI — Pixel Launcher for Android

PXUI is a native **Kotlin + Jetpack Compose** Android home-screen replacement (`CATEGORY_HOME`) that turns any Android 10+ phone into an authentic Google Pixel Launcher experience.

## Download & Install

1. Open the **[Releases](https://github.com/shreyastouih-ctrl/PXUI/releases)** page on GitHub.
2. Download **`PXUI-v1.1.apk`** from the latest release assets.
3. Open the downloaded `.apk` file on your Android phone and allow **Install unknown apps** when prompted.
4. Launch **PXUI Launcher**, then tap **Set** on the **Turn on Pixel Home** banner (or go to **Settings → Apps → Default apps → Home app → PXUI Launcher**).

> **Requirements:** Android 10 (`API 29`) or higher. Material You dynamic wallpaper colors apply automatically on Android 12+ (`API 31+`), and native adaptive monochrome themed icons apply on Android 13+ (`API 33+`) with tonal fallbacks on earlier versions.

## Features

- **Pixel 11a Expressive Dashboard:** Warm Material 3 Expressive card layout pairing a live Weather/Status card with a stacked 2-line Pill Clock (`EEE, MMM d`, live clock, alarm/charging footer).
- **Search & Quick Actions Bar:** Rounded search pill with voice trigger paired with a 4-tile quick-actions bar (`Apps`, `Messages`, `Browser`, `Settings`).
- **Squircle Folders & Ask Gemini Card:** Left 2×2 rounded-square monochrome folders with tonal popup & inline rename beside a gold `Ask Gemini` highlight pill and 2×3 quick-capture grid (`Camera`, `Gallery`, `File`, `Video`, `Search`, `Clock`).
- **5-Slot Squircle Dock:** Monochrome themed app icons inside warm squircle-drop plates above the gesture bar, plus a multi-page workspace (`HorizontalPager`) for additional pinned apps.
- **Swipe-Up App Drawer:** Spring-animated drawer with a 5-app Suggested row, instant case-insensitive search (Enter/IME Search launches the top match), and an alphabetical A–Z grid with a touch-draggable right-edge letter scrubber.
- **Long-Press App Actions:** Contextual popup with Pin/Remove from Home, Dock pinning, Folder grouping, App Info, Uninstall, and dynamic `LauncherApps` shortcuts when set as the active Home app.
- **Material You & Warm Expressive Toggle:** Switch seamlessly between the warm cream/peach Pixel 11a palette and wallpaper-derived Material You dynamic colors in **Home settings**.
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
