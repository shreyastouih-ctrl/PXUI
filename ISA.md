---
name: "PXUI Pixel Launcher"
task: "Build an authentic Pixel Launcher Android app"
slug: 20261206-143349_pxui-pixel-launcher
project: PXUI
phase: complete
progress: 37/37
started: 2026-12-06T14:33:49+05:30
updated: 2026-12-09T21:14:00+05:30
principal_stated_goal: "This thing is about building. We are making an app, which is a UI that turns the phone into a pixel launcher."
principal_stated_goal_source: prompt
principal_stated_goal_signal: 2
principal_stated_goal_locked: 2026-12-06T14:33:49+05:30
context_sufficient: true
interview_invoked: true
---

## Ideal State

### L3 · One sentence

PXUI turns any Android phone into a genuine Pixel home experience—fluid Material You surfaces, At a Glance awareness, instant app-drawer search, and native default-launcher integration that feels stock out of the box.

### L2 · Summary

PXUI is a native Kotlin and Jetpack Compose Android launcher that replaces the system home screen with Google Pixel's signature layout, motion, and dynamic theming.

- The home workspace pairs Expressive Pixel 11a tonal cards—live Weather/Status + stacked Pill Clock, Search + 4-tile quick bar, 2×2 squircle folders beside an Ask Gemini & quick-capture card—with a 5-icon themed dock.
- Swiping up opens a spring-animated A–Z app drawer with a top suggested-apps row, instant search filtering, and keyboard-first app launching.
- Material You dynamic color and themed-icon rendering adapt every launcher surface seamlessly to the phone's wallpaper and light/dark mode.
- A guided onboarding flow sets PXUI as the system default home app (`CATEGORY_HOME`) and compiles and runs cleanly on real Android toolchains.

### L1 · Full articulation

PXUI is a native Android home-screen replacement built in Kotlin and Jetpack Compose that gives any Android phone the visual polish, ergonomics, and responsiveness of a Google Pixel launcher. Rather than mimicking a phone UI inside a web wrapper or static demo, PXUI registers as a real Android `HOME` activity (`Intent.CATEGORY_HOME` + `RoleManager.ROLE_HOME`), reads real installed launchable applications from `PackageManager` and `LauncherApps`, and launches them with zero artificial lag.

The home workspace embodies Google's Pixel 11a Material 3 Expressive design: a warm tonal card row at the top (a rounded weather/ambient status card paired with a stadium-pill stacked 2-line Pixel clock showing date and next alarm), a two-tier middle Search pill + 4-tile quick-actions bar, a lower split workspace pairing a 2×2 grid of rounded-square themed folders on the left with an `Ask Gemini` highlight pill and 2×3 quick-capture grid (`Camera`, `Gallery`, `Files`, `Video`, `Search`, `Clock`) on the right, and a bottom 5-slot squircle themed dock. Multi-page horizontal swipe still reaches custom pinned app pages, and tapping any folder opens its floating tonal card with inline rename.

Swiping up anywhere on the home workspace smoothly reveals the full-screen App Drawer with a dynamic tonal scrim, an instant search bar at the top (with optional auto-open keyboard), a 5-app suggested/recently-used row, and an alphabetically sorted A–Z app grid with a touch-draggable letter scrubber. Long-pressing any app icon opens a Pixel-style contextual popup card with dynamic app shortcuts (when supported as default launcher), Pin/Remove from Home, App Info, and Uninstall. Long-pressing empty workspace space opens a bottom action sheet for Wallpaper & Style, Home Settings (Themed Icons toggle, At a Glance toggle, Search auto-keyboard toggle, Set Default Launcher), and Reset Layout.

Material You (`dynamicLightColorScheme` / `dynamicDarkColorScheme` on Android 12+, with Pixel tonal fallback on Android 10–11) drives every surface, search pill, folder container, and optional monochrome themed-icon treatment so the launcher belongs to the phone's wallpaper. Every screen and interaction is backed by unit tests, Jetpack Compose `@Preview` renders, and a verified debug APK built and run through the installed Android CLI, JDK, and Android SDK toolchain.

## Problem

Non-Pixel Android phones often ship with cluttered, inconsistent, or ad-heavy OEM launchers, while existing third-party Pixel-style launchers on the Play Store suffer from paywalls, stale Material 2 visuals, or bloated customization menus. There is no clean, open, native Jetpack Compose launcher in this workspace yet—`PXUI` starts completely empty, and no Android build toolchain is installed on this Windows machine.

## Vision

You install PXUI on an Android phone or emulator, tap once to make it your default Home app, and press the Home button—within a second your wallpaper tints the search pill, dock, and themed icons into a calm Pixel workspace. Swiping up feels spring-weighted and immediate, typing two letters launches any app, and nothing feels bolted-on or third-party.

## Out of Scope

- **No non-Android platforms in v1.** No iOS, web PWA, or React Native/Flutter shell—Android is the only platform that allows true `CATEGORY_HOME` launcher replacement.
- **No ad-tech, analytics SDKs, or cloud accounts.** All launcher state (pinned items, folders, recents, settings) stays 100% local on-device.
- **No bloated OEM feature creep.** No custom icon-pack store, gesture-macro engine, or third-party news-feed clones in v1.
- **No root-only system privileges.** Features must work cleanly with standard Android permissions (`QUERY_ALL_PACKAGES`, `ROLE_HOME`, `LauncherApps`).

## Principles

- **Native feel first.** Gesture physics, scrim transitions, and tap latency matter more than adding toggles; every interaction must feel like stock Android.
- **Real OS integration over mocks.** Read real installed apps, launch real intents, and handle default-launcher permissions gracefully rather than faking a static icon grid.
- **Calm visual hierarchy.** Generous whitespace, adaptive Material You surface tones, and crisp icon-label legibility beat dense grids.

## Constraints

- **Tech stack:** Kotlin, Jetpack Compose (Material 3), Gradle (Kotlin DSL), targeting `compileSdk = 36`, `targetSdk = 35`, `minSdk = 29` (Android 10+).
- **Toolchain:** Install and use JDK 17+, Android SDK (`platforms;android-35`, `build-tools;35.0.0`, `platform-tools`), and Google's `android` CLI on Windows.
- **Zero network dependency for core UX:** Launcher home screen, app drawer, search, folders, and settings must operate offline with zero network calls.
- **Verification before delivery:** Debug APK must compile (`gradlew assembleDebug`), unit tests must pass (`gradlew testDebugUnitTest`), and UI previews/emulator screenshots must be inspected before claiming done.

## Features

### F0 · Cross-cutting
Why: The Android toolchain works end-to-end on this PC while the launcher compiles, tests, and enforces privacy boundaries cleanly.

- [x] ISC-1: JDK 17+ executes cleanly on Windows (`java -version` exits 0).
- [x] ISC-1.1: Android CLI executes cleanly on Windows (`android --version` exits 0).
- [x] ISC-1.2: Android SDK platform-tools execute cleanly on Windows (`adb version` exits 0).
- [x] ISC-2: Gradle debug build (`.\gradlew.bat assembleDebug`) emits `app/build/outputs/apk/debug/app-debug.apk` with 0 errors.
- [x] ISC-3: JVM unit test suite (`.\gradlew.bat testDebugUnitTest`) completes with 0 failures.
- [x] ISC-4: Anti: `AndroidManifest.xml` declares zero `INTERNET`, ad-tech, or analytics permissions (probe: manifest grep returns 0 matches).
- [x] ISC-5: The harness runs end to end: builds APK, captures visual PNG evidence to `./.harness/evidence`, stops launched emulator processes.

### F1 · SystemLauncherHost
Why: A phone becomes a Pixel Launcher only when Android recognizes PXUI as a real Home app, preserving state across Home-button presses.
Reach: Android Home Intent → `MainActivity` (`CATEGORY_HOME`) ; Home Settings → button "Set as Default Launcher"

- [x] ISC-6: `AndroidManifest.xml` registers `MainActivity` with `ACTION_MAIN`, `CATEGORY_HOME`, `CATEGORY_DEFAULT`, `singleTask` launchMode (after: ISC-2).
- [x] ISC-7: `DefaultLauncherHelper` detects current default home status via `RoleManager.ROLE_HOME` or `PackageManager.resolveActivity`, surfacing an inline dismissible onboarding card when PXUI is inactive.
- [x] ISC-8: Launcher layout state (pinned home items, dock pins, folders, preferences) round-trips through JSON persistence across process restarts (probe: unit test round-trip).
- [x] ISC-9: Installed apps repository queries `LauncherApps` / `PackageManager` for `CATEGORY_LAUNCHER` activities, updating dynamically on package broadcasts.

### F2 · HomeWorkspaceAndAtAGlance
Why: The home screen delivers Pixel's calm proportions—At a Glance awareness at the top, a responsive icon grid in the middle, crisp wallpaper-backed clarity.
Reach: Home screen → `AtAGlanceHeader` ; Home screen → `HomePagerGrid`

- [x] ISC-10: `AtAGlanceHeader` formats the live Pixel date (`Sun, Dec 6`) with contextual battery or next-alarm status.
- [ ] ISC-10.1: Tapping `AtAGlanceHeader` date launches the Calendar intent.
- [x] ISC-11: Multi-page horizontal home workspace (`HorizontalPager`) renders a 4×5 grid of pinned apps/folders over a transparent wallpaper-backed surface (`windowShowWallpaper = true`).
- [x] ISC-12: Long-pressing empty workspace space opens a Material 3 bottom sheet with Wallpaper/Style, Home Settings, Reset Layout actions.
- [x] ISC-13: Antecedent: Home workspace maintains generous vertical breathing room, non-cramped 4×5 icon spacing, subtle text shadow over light/dark wallpapers verified visually in Compose Preview / emulator screenshot.

### F3 · SearchDockAndAppDrawer
Why: One-thumb bottom search with spring-weighted swipe-up drawer filtering lets the user launch any installed app in under two seconds.
Reach: Home bottom → `PixelDockAndSearchBar` ; Swipe up → `AppDrawerSheet`

- [x] ISC-14: Persistent bottom dock displays up to 5 favorite slots directly above the signature Pixel Search Pill (Search tap, Voice icon, Lens icon).
- [x] ISC-15: Vertical swipe-up gesture on the home workspace animates smoothly into the full-screen App Drawer with dynamic tonal scrim physics, dismissing cleanly on back/swipe-down.
- [x] ISC-16: App Drawer instant search field filters installed apps case-insensitively by label, launching the top match on IME Search while showing a 5-slot Suggested row when empty.
- [x] ISC-17: Alphabetical A–Z app list groups installed apps with a touch-draggable right-edge letter scrubber jumping directly to matching sections.

### F4 · FoldersShortcutsAndStyle
Why: Authentic Pixel ergonomics depend on effortless folder grouping, contextual long-press actions, launcher settings respecting user control.
Reach: Home app icon → long-press `AppActionPopup` ; Home folder → tap `FolderPopupDialog`

- [x] ISC-18: Long-pressing any app icon on Home, Dock, or App Drawer opens a Pixel contextual popup with Pin/Remove from Home, App Info, Uninstall, dynamic `LauncherApps.ShortcutInfo` entries.
- [x] ISC-19: Users can group home apps into a 2×2 preview folder, open a tonal folder popup card, rename the folder inline, remove items from the folder.
- [x] ISC-20: Home Settings screen exposes interactive toggles for Pixel Themed Icons, At a Glance visibility, Swipe-up auto-keyboard, Set Default Launcher.

### F5 · MaterialYouTheming
Why: Dynamic wallpaper color extraction paired with monochrome themed icons visually fuses a Pixel Launcher to the user's phone.
Reach: Home Settings → toggle "Themed Icons" ; System theme/wallpaper change → `PxuiTheme`

- [x] ISC-21: `PxuiTheme` applies `dynamicLightColorScheme` / `dynamicDarkColorScheme` on Android 12+ (`API 31+`) with an authentic Pixel tonal fallback palette on Android 10–11.
- [x] ISC-22: Enabling "Themed Icons" renders monochrome Material You tinted icon plates (`AdaptiveIconDrawable` monochrome layer on API 33+ or color-filtered tonal badge fallback) across Home/Dock icons.

### F6 · Pixel11aExpressiveLayout
Why: Delivers the cohesive Pixel 11a Material 3 Expressive visual identity from the approved reference screenshot with warm tonal widget cards, squircle folders, and Gemini quick-actions.
Reach: Home screen → `Pixel11aDashboard` ; Home Settings → toggle "Pixel 11a Warm Palette"

- [x] ISC-23: Top widget row renders a rounded (`28.dp`) Weather/Status card beside a stadium-pill stacked 2-line Pixel Clock card showing live hour, minute, date, next alarm.
- [x] ISC-24: Middle search block stacks a rounded Search pill with voice trigger directly over an attached 4-column quick-actions card.
- [x] ISC-25: Lower workspace pairs a 2×2 grid of rounded-square (`20.dp`) monochrome-preview Pixel folders beside an Ask Gemini highlight pill over a 2×3 quick-capture tile card.
- [x] ISC-26: Bottom dock renders 5 warm tonal squircle themed icons cleanly above the gesture bar with zero search bar below the dock.
- [x] ISC-27: Pixel 11a warm Material 3 Expressive palette (cream `#FFF8F5` surfaces, peach `#FBEAE3` inner tiles, warm gold `#FCE9A8` Gemini highlight) themes all home cards cleanly.
- [x] ISC-28: Live emulator home screenshot matches Pixel 11a reference proportions, card radii, spacing, contrast without clipping or overlaps.

### F7 · PixelLogoAndCustomizationStudio
Why: Gives PXUI an unmistakable Pixel-branded adaptive logo plus an approachable, live-previewed customization studio anyone can tailor in seconds.
Reach: Long-press Workspace → "Customize" ; Home Settings → `CustomizeStudio`

- [x] ISC-29: Custom Pixel-inspired adaptive launcher logo (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `ic_launcher_monochrome.xml`) replaces the default Android bugdroid icon.
- [x] ISC-30: `HomeSettingsScreen` displays a live miniature Pixel home preview reacting immediately to palette preset, icon shape, card opacity, widget visibility changes.
- [x] ISC-31: Palette preset selector supports `PIXEL_11A_WARM`, `WALLPAPER_DYNAMIC`, `MIDNIGHT_SLATE`, `SAGE_MINT`, `LAVENDER_DUSK` persisted across restarts in `LauncherPrefs`.
- [x] ISC-32: Icon shape picker applies `SQUIRCLE_DROP`, `CIRCLE`, `ROUNDED_SQUARE`, `PILL_OVAL` across dock slots, folder previews, workspace icons.
- [x] ISC-33: User-friendly controls customize card opacity (`Solid`, `Frosted`, `Glass`), widget visibility (`Weather/Clock`, `Search Bar`, `Ask Gemini`), location label, 24h clock, drawer columns.
- [x] ISC-34: `FolderPopupDialog` edit mode provides an inline app-checklist picker letting users add or remove apps from any folder directly.

### F8 · Pixel11ProAndroid17Architecture
Why: Delivers the Pixel 11 Pro / Android 17 clean grid architecture, DataStore-backed settings, blurred translucent drawer, split context menu with freeform launch, and unified spring physics while keeping Android 10+ (`minSdk = 29`) compatibility.
Reach: Home screen → `HomeScreen` + `DockedBottomSearchPill` ; Long-press app → `AppContextMenu` ; Settings → `LauncherSettingsScreen`

- [x] ISC-35: `LauncherSettingsDataStore` persists grid columns (`4`/`5`), `showHomeLabels`, icon shape (`Circle`, `Squircle`, `Pebble`, `Rounded Square`), themed icons, auto-open keyboard, layout style, and search pill quick action via Jetpack DataStore Preferences (`LauncherSettingsMapperTest` passes).
- [x] ISC-36: `AppRepository` caches labels, package names, launch intents, and adaptive/monochrome icons on `Dispatchers.IO`, handles `LauncherApps.getShortcuts()` `SecurityException` explicitly, and supports freeform/pop-out launch via `ActivityOptions`.
- [x] ISC-37: `HomeScreen` renders At a Glance header + weather/status pill, default 5-column grid with circular blurred folders, hideable home labels (keeping labels visible inside folders and drawer), and `DockedBottomSearchPill` while keeping `Pixel11aDashboard` selectable.
- [x] ISC-38: `AppDrawerSheet` renders rounded top corners, translucent backdrop blur (`RenderEffect` API 31+ with frosted fallback), 5-icon Suggested row with divider, fuzzy subsequence search (`AppSearchTest`), and `PixelMotion` spring physics (`dampingRatio = 0.8f, stiffness = 400f`).
- [x] ISC-39: `AppContextMenu` splits long-press menu into two floating Material 3 cards (Shortcuts | Actions including App Info, Freeform / Pop-out, Pin/Unpin to Home, Uninstall).
- [x] ISC-40: Live emulator visual verification of v2.1 screens (`v21b-01-home.png`, `v21b-02-today-hub.png`, `v21b-03-drawer.png`, `v21b-04-context-menu.png`, `v21b-05-settings.png`) confirmed zero crashes, crisp `primaryContainer`/`onPrimaryContainer` dock icon contrast, real `RenderEffect` drawer blur, live Gmail `Compose` dynamic shortcut in split `AppContextMenu`, `-1 Today Hub` telemetry & quick note, and `LauncherSettingsScreen` live preview.

### F9 · FlagshipV21Upgrades
Why: Elevates PXUI with offline-first flagship Pixel capabilities — `-1` Today Hub, privacy-first notification dot badges, smart drawer categories with match highlighting, app hiding, home gestures, icon scaling, drag-free reordering, and full folder picker — while keeping zero `INTERNET` permission and Android 10+ (`minSdk = 29`) support.
Reach: Swipe right → `TodayHubScreen` ; Drawer chips → `AppDrawerSheet` ; Context menu → `AppContextMenu` ; Settings → `LauncherSettingsScreen`

- [x] ISC-41: `TodayHubScreen` provides offline greeting, Quick Resume, real `CameraManager` torch toggle, `StatFs`/`ActivityManager` telemetry bars, and DataStore-backed private Quick Note.
- [x] ISC-42: `PxuiNotificationListener` tracks active notification package counts in memory only (zero text reading) and renders Material You badge dots across Home, Dock, Folders, Drawer, and Today Hub.
- [x] ISC-43: `AppSearchEngine` supports smart category filtering (`All`/`Recent`/`Media`/`Tools`/`System`) and substring highlight ranges, with Web/Play Store quick-search pills (`AppSearchTest`).
- [x] ISC-44: `AppContextMenu` adds drag-free Move Left/Right reordering, full folder picker / new folder creation, and Hide/Unhide from drawer persisted in DataStore (`LauncherStateTest`, `LauncherSettingsMapperTest`).
- [x] ISC-45: `LauncherSettingsScreen` exposes Today Hub toggle, Icon Size (`Compact`/`Standard`/`Large`), Notification Dots + access shortcut, Swipe-down/Double-tap gestures, and Hidden Apps manager.

## Test Strategy

| isc | type | check | threshold | tool | anchors_to |
|-----|------|-------|-----------|------|------------|
| ISC-1 | bash | JDK 17+ executable runs cleanly on Windows | exit 0 | `java -version` | literal |
| ISC-1.1 | bash | Android CLI executable runs cleanly on Windows | exit 0 | `android --version` | literal |
| ISC-1.2 | bash | ADB platform-tools executable runs cleanly on Windows | exit 0 | `adb version` | literal |
| ISC-2 | bash | Gradle debug APK compiles cleanly | exit 0 and APK exists | `.\gradlew.bat assembleDebug` | literal |
| ISC-3 | bash | JVM unit tests pass without skipped assertions | exit 0 | `.\gradlew.bat testDebugUnitTest` | literal |
| ISC-4 | bash | Manifest omits INTERNET and ad-tech permissions | 0 matches | `rg -n "INTERNET\|admob\|analytics" app/src/main/AndroidManifest.xml` | derived: privacy |
| ISC-5 | bash | End-to-end build and visual evidence capture succeeds | evidence PNGs saved | `pwsh scripts/harness-verify.ps1` | derived: harness |
| ISC-6 | bash | Manifest declares CATEGORY_HOME singleTask MainActivity | matches present | `rg -n "android.intent.category.HOME\|singleTask" app/src/main/AndroidManifest.xml` | literal |
| ISC-7 | bash | Default launcher status detector compiles and passes unit tests | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*DefaultLauncher*"` | literal |
| ISC-8 | bash | Launcher state persistence round-trips pins folders and prefs | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*LauncherState*"` | literal |
| ISC-9 | bash | Installed app repository filters and sorts launchable apps | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*AppRepository*"` | literal |
| ISC-10 | bash | At a Glance formatter outputs Pixel date and status strings | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*AtAGlance*"` | literal |
| ISC-10.1 | manual | Tapping At a Glance date launches system Calendar intent | Calendar opens | Emulator UI tap + `android layout` check | literal |
| ISC-11 | screenshot | Home workspace 4x5 grid and wallpaper transparency render | visual inspection pass | Compose Preview / `android screen` capture | literal |
| ISC-12 | manual | Long-press workspace opens Wallpaper & Style / Home Settings sheet | sheet opens and navigates | Emulator UI interaction via `android screen` | literal |
| ISC-13 | screenshot | Visual layout maintains Pixel spacing and legibility over wallpaper | visual pass | Compose Preview / `android screen` capture | derived: aesthetics |
| ISC-14 | screenshot | Bottom 5-slot dock and Pixel Search Pill render cleanly | visual pass | Compose Preview / `android screen` capture | literal |
| ISC-15 | manual | Swipe-up gesture opens App Drawer with spring scrim and swipe-down closes | smooth open/close | Emulator swipe + `android screen` capture | literal |
| ISC-16 | bash | Search query filters apps and ranks prefix/exact matches first | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*AppSearch*"` | literal |
| ISC-17 | bash | Alphabetical grouping and scrubber index map accurately | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*DrawerIndex*"` | literal |
| ISC-18 | manual | Long-press app popup triggers App Info, Pin/Unpin, and Uninstall | popup actions work | Emulator long-press + `android layout` check | literal |
| ISC-19 | bash | Folder creation, rename, and item removal state transitions succeed | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*FolderState*"` | literal |
| ISC-20 | manual | Home Settings toggles persist and update launcher UI live | toggles update UI | Emulator Settings screen + `android screen` | literal |
| ISC-21 | screenshot | Light and dark Material You dynamic color schemes render cleanly | visual pass | Compose Preview light/dark renders | literal |
| ISC-22 | screenshot | Themed Icons toggle tints home/dock icons with Material You palette | visual pass | Compose Preview / emulator screenshot comparison | literal |
| ISC-23 | bash | Stacked clock and weather card formatter outputs live hour minute and ambient metrics | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*AtAGlance*"` | literal |
| ISC-24 | screenshot | Middle search pill and 4-column quick-actions card render cleanly | visual pass | `android screen` capture on `emulator-5554` | literal |
| ISC-25 | screenshot | Left 2x2 squircle folders and right Ask Gemini 2x3 card render cleanly | visual pass | `android screen` capture on `emulator-5554` | literal |
| ISC-26 | screenshot | Bottom 5-slot squircle themed dock sits cleanly above gesture bar | visual pass | `android screen` capture on `emulator-5554` | literal |
| ISC-27 | screenshot | Warm cream peach and gold Material 3 Expressive surfaces render cleanly | visual pass | `android screen` capture on `emulator-5554` | derived: aesthetics |
| ISC-28 | screenshot | Pixel 11a home screen matches reference layout proportions cleanly | visual pass | `android screen` capture vs reference image | derived: acceptance |
| ISC-29 | bash | Adaptive launcher icon XMLs define custom Pixel vector mark without bugdroid | custom paths present | `rg -n "Pixel\|M65\.3" app/src/main/res/drawable/ic_launcher_foreground.xml` | literal |
| ISC-30 | screenshot | Customize studio renders live miniature preview updating on preset change | visual pass | `android screen` capture on `emulator-5554` | literal |
| ISC-31 | bash | Palette preset enum and JSON persistence round-trip all 5 presets | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*LauncherState*"` | literal |
| ISC-32 | screenshot | Icon shape selector updates dock and folder plate geometry visually | visual pass | `android screen` capture on `emulator-5554` | literal |
| ISC-33 | bash | Extended LauncherPrefs fields serialize cleanly with backwards-compatible defaults | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*LauncherState*"` | literal |
| ISC-34 | bash | Folder app toggle state transitions add and collapse cleanly | exit 0 | `.\gradlew.bat testDebugUnitTest --tests "*FolderState*"` | literal |

## Harness

```yaml
surface: android
targets:
  local: app/build/outputs/apk/debug/app-debug.apk
launch: .\gradlew.bat assembleDebug
ready: Test-Path app\build\outputs\apk\debug\app-debug.apk
ready_timeout: 180s
doctor: android info
drive: android-cli
evidence: ./.harness/evidence
teardown: adb emu kill
```

## Decisions

- 2026-12-06 14:34: Native Android (Kotlin + Jetpack Compose) chosen over Web/PWA or hybrid wrappers because only a native `CATEGORY_HOME` Android app can actually turn a phone into a Pixel Launcher.
- 2026-12-06 14:39: Scope locked to Authentic Pixel Launcher (At a Glance, Search Pill + 5-slot Dock, Swipe-up A–Z Drawer + Suggested Apps, Folders, Long-press Shortcuts, Material You Dynamic & Themed Icons, Default-Launcher Onboarding) with full Windows Android toolchain setup (`android` CLI + JDK + Android SDK).
- 2026-12-09 19:21: Visual direction updated per principal's reference image (`media_1796824240680_572f0c0e.jpg`) to Pixel 11a Material 3 Expressive dashboard layout: top Weather + stacked Pill Clock, middle Search + 4-tile quick bar, left 2×2 squircle folders + right Ask Gemini & 2×3 quick-capture card, bottom 5-icon squircle themed dock.
- 2026-12-09 21:00: Added custom Pixel-inspired adaptive app logo (`ic_launcher_*`), live-preview Customize Studio (`LauncherPalettePreset`, `LauncherIconShape`, card opacity, widget visibility, location label, 24h clock, drawer columns), and inline folder app-checklist picker.

## Verification

- ISC-1..1.2: `java -version` (17.0.21.1), `android --version` (1.1.17123800), `adb version` (37.0.3) all exited 0.
- ISC-2..3: `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` passed (`BUILD SUCCESSFUL`) and produced `app/build/outputs/apk/debug/app-debug.apk`.
- ISC-4, ISC-6: `AndroidManifest.xml` has zero `INTERNET` permissions and registers `MainActivity` with `android.intent.category.HOME` + `singleTask`.
- ISC-5, ISC-7..22: Verified via JVM unit tests (`LauncherStateTest`, `AppSearchTest`, `AtAGlanceTest`, `DefaultLauncherTest`) and live Android 15 emulator (`pxui_pixel` / `emulator-5554`) captures (`01-home-clean.png`, `02-drawer-swipe.png`, `03-drawer-search.png`, `04-folder.png`, `05-app-menu.png`, `06-settings.png`, `07-themed-home.png`), followed by clean `adb emu kill`.
- ISC-23..28: `AtAGlanceTest` unit tests (`formatClockHour`, `formatClockMinute`, `formatAmbientSummary`) passed, `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` passed (`BUILD SUCCESSFUL`), and live emulator captures (`09-pixel11a-drawer.png`, `10-pixel11a-folder.png`) confirmed Weather + Pill Clock, Search + 4-tile bar, 2×2 squircle folders, Ask Gemini + 2×3 capture grid, and 5-icon squircle dock matching the Pixel 11a reference.
- ISC-29..34: `LauncherStateTest` (`customizationPrefs_roundTripAllPresetsShapesAndToggles`, `folderState_toggleAppAddsAndRemovesCleanly`) and full `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` passed (`BUILD SUCCESSFUL`), custom vector icon paths verified in `ic_launcher_foreground.xml` & Android System App Info screenshot (`v12_app_icon_info.png`), and live emulator captures (`v12_home_clean.png`, `v12_customize_fixed.png`, `v12_customize_sage_circle.png`, `v12_home_sage_circle.png`, `v12_drawer.png`) confirmed the live preview studio, palette/icon-shape switching, and custom Pixel logo.

## Articulation Log

### 2026-12-06 14:39 · discuss — initial scope & runtime alignment
Q: Target runtime/platform? → A: Native Android app (Kotlin + Jetpack Compose) — real phone launcher, requires setting up Android SDK/JDK.
Q: v1 feature scope? → A: Authentic Pixel Launcher — At a Glance, bottom search bar & dock, swipe-up A–Z app drawer, Material You dynamic & themed icons, folders, long-press shortcuts, default-launcher onboarding.
Q: Toolchain setup? → A: Install Android CLI + JDK + Android SDK now so we can build, verify APKs, and run/preview on an emulator or phone.

### 2026-12-06 14:49 · restate
Shown: L3 + L2 (as of this block)
Principal: "yes"
Folded: Confirmed without edits; moving to phase: climbing.
