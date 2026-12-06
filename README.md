# PXUI — Pixel Launcher for Android

PXUI is a native **Kotlin + Jetpack Compose** Android home-screen replacement (`CATEGORY_HOME`) that turns any Android 10+ phone into an authentic Google Pixel Launcher experience.

## Download & Install

1. Open the **[Releases](https://github.com/shreyastouih-ctrl/PXUI/releases)** page on GitHub (sign into GitHub on your phone browser if the repository is private).
2. Download **`PXUI-v1.0.apk`** from the latest release assets.
3. Open the downloaded `.apk` file on your Android phone and allow **Install unknown apps** when prompted.
4. Launch **PXUI Launcher**, then tap **Set** on the **Turn on Pixel Home** banner (or go to **Settings → Apps → Default apps → Home app → PXUI Launcher**).

> **Requirements:** Android 10 (`API 29`) or higher. Material You dynamic wallpaper colors apply automatically on Android 12+ (`API 31+`), and native adaptive monochrome themed icons apply on Android 13+ (`API 33+`) with tonal fallbacks on earlier versions.

## Features

- **At a Glance Header:** Live formatted date (`Sun, Dec 6`) with charging/battery or next-alarm status and quick tap access to Calendar and Clock.
- **Pixel Home Workspace & Folders:** Multi-page 4×5 app grid over your live system wallpaper (`windowShowWallpaper = true`), 2×2 folder previews, tonal floating folder popup with inline rename, and long-press workspace options.
- **5-Slot Dock & Search Pill:** Persistent favorites dock paired with the rounded Material You bottom search pill, voice search, and visual/web search triggers.
- **Swipe-Up App Drawer:** Spring-animated drawer with a 5-app Suggested row, instant case-insensitive search (Enter/IME Search launches the top match), and an alphabetical A–Z grid with a touch-draggable right-edge letter scrubber.
- **Long-Press App Actions:** Contextual popup with Pin/Remove from Home, Dock pinning, Folder grouping, App Info, Uninstall, and dynamic `LauncherApps` shortcuts when set as the active Home app.
- **Material You & Themed Icons:** Dynamic wallpaper-derived color scheme, adaptive status bar contrast, and an interactive **Themed icons** toggle in **Home settings**.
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
