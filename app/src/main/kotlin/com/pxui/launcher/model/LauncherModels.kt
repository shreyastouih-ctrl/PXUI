package com.pxui.launcher.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Uniquely identifies an installed launchable activity.
 */
@Serializable
data class AppKey(
    val packageName: String,
    val activityName: String,
) {
    val stableId: String get() = "$packageName/$activityName"
}

/**
 * Pure metadata for an installed application discovered via PackageManager/LauncherApps.
 */
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean = false,
) {
    val key: AppKey get() = AppKey(packageName = packageName, activityName = activityName)
}

/**
 * A shortcut provided by LauncherApps for contextual long-press menus.
 */
data class AppShortcutItem(
    val id: String,
    val packageName: String,
    val shortLabel: String,
    val longLabel: String?,
)

/**
 * Items that can sit inside a 4x5 cell on the home workspace grid.
 */
@Serializable
sealed interface HomeSlotItem {
    val id: String
    val page: Int
    val row: Int
    val col: Int

    @Serializable
    @SerialName("app")
    data class AppPin(
        override val id: String,
        val appKey: AppKey,
        override val page: Int,
        override val row: Int,
        override val col: Int,
    ) : HomeSlotItem

    @Serializable
    @SerialName("folder")
    data class FolderItem(
        override val id: String,
        val title: String,
        val appKeys: List<AppKey>,
        override val page: Int,
        override val row: Int,
        override val col: Int,
    ) : HomeSlotItem
}

/**
 * A favorite app pinned to one of the 5 bottom dock slots.
 */
@Serializable
data class DockPin(
    val slotIndex: Int,
    val appKey: AppKey,
)

/**
 * Built-in Material 3 Expressive visual palette presets.
 */
@Serializable
enum class LauncherPalettePreset(val displayName: String) {
    PIXEL_11A_WARM("Pixel 11a"),
    WALLPAPER_DYNAMIC("Dynamic"),
    MIDNIGHT_SLATE("Slate"),
    SAGE_MINT("Sage"),
    LAVENDER_DUSK("Lavender"),
}

/**
 * Primary home workspace layout styles.
 */
@Serializable
enum class HomeLayoutStyle(val displayName: String) {
    PIXEL_11_PRO_GRID("Pixel 11 Pro Grid"),
    EXPRESSIVE_DASHBOARD("Expressive Cards"),
    ;

    companion object {
        fun fromStored(value: String?): HomeLayoutStyle =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PIXEL_11_PRO_GRID
    }
}

/**
 * User-customizable quick-action slot anchored on the right edge of the bottom Search Pill.
 */
@Serializable
enum class SearchQuickAction(val displayName: String) {
    LENS("Lens"),
    CAMERA("Camera"),
    ASSISTANT("Assistant"),
    FILES("Files"),
    SETTINGS("Settings"),
    APPS("Apps"),
    ;

    companion object {
        fun fromStored(value: String?): SearchQuickAction =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: LENS
    }
}

/**
 * User-selectable adaptive icon shape masks for home, dock, folder, and drawer icons.
 */
@Serializable
enum class LauncherIconShape(val displayName: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    PEBBLE("Pebble"),
    ROUNDED_SQUARE("Rounded Square"),
    ;

    companion object {
        fun fromStored(value: String?): LauncherIconShape = when (value?.uppercase()) {
            "CIRCLE" -> CIRCLE
            "SQUIRCLE", "SQUIRCLE_DROP" -> SQUIRCLE
            "PEBBLE", "PILL_OVAL" -> PEBBLE
            "ROUNDED_SQUARE" -> ROUNDED_SQUARE
            else -> CIRCLE
        }
    }
}

/**
 * Action invoked when swiping down on empty home screen space.
 */
@Serializable
enum class HomeSwipeDownAction(val displayName: String) {
    NOTIFICATION_SHADE("Notifications"),
    DRAWER_SEARCH("App Search"),
    OFF("Off"),
    ;

    companion object {
        fun fromStored(value: String?): HomeSwipeDownAction =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NOTIFICATION_SHADE
    }
}

/**
 * Action invoked when double-tapping empty home screen space.
 */
@Serializable
enum class HomeDoubleTapAction(val displayName: String) {
    QUICK_SEARCH("Search"),
    APP_DRAWER("App Drawer"),
    CAMERA("Camera"),
    FLASHLIGHT("Flashlight"),
    OFF("Off"),
    ;

    companion object {
        fun fromStored(value: String?): HomeDoubleTapAction =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: QUICK_SEARCH
    }
}

/**
 * Adaptive icon size scale for Home, Dock, and App Drawer.
 */
@Serializable
enum class LauncherIconSize(val displayName: String, val homeDp: Int, val drawerDp: Int) {
    COMPACT("Compact", homeDp = 46, drawerDp = 44),
    STANDARD("Standard", homeDp = 52, drawerDp = 48),
    LARGE("Large", homeDp = 58, drawerDp = 54),
    ;

    companion object {
        fun fromStored(value: String?): LauncherIconSize =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: STANDARD
    }
}

/**
 * Smart filter categories displayed in the App Drawer above the A-Z grid.
 */
enum class DrawerCategory(val displayName: String) {
    ALL("All"),
    RECENT("Recent"),
    MEDIA("Media"),
    TOOLS("Tools"),
    SYSTEM("System"),
}

/**
 * User-configurable Pixel Launcher preferences persisted via Jetpack DataStore Preferences.
 */
@Serializable
data class LauncherPrefs(
    val gridColumns: Int = 5,
    val showHomeLabels: Boolean = true,
    val themedIcons: Boolean = true,
    val showAtAGlance: Boolean = true,
    val showQuickBar: Boolean = true,
    val showGeminiCard: Boolean = true,
    val showDock: Boolean = true,
    val autoOpenKeyboardInDrawer: Boolean = false,
    val onboardingDismissed: Boolean = false,
    val useWarmExpressivePalette: Boolean = false,
    val palettePreset: LauncherPalettePreset = LauncherPalettePreset.WALLPAPER_DYNAMIC,
    val iconShape: LauncherIconShape = LauncherIconShape.CIRCLE,
    val iconSize: LauncherIconSize = LauncherIconSize.STANDARD,
    val cardOpacity: Float = 0.88f,
    val locationLabel: String = "Current Location",
    val clock24Hour: Boolean = false,
    val drawerColumns: Int = 5,
    val homeLayoutStyle: HomeLayoutStyle = HomeLayoutStyle.PIXEL_11_PRO_GRID,
    val searchQuickAction: SearchQuickAction = SearchQuickAction.LENS,
    val showTodayHub: Boolean = true,
    val enableNotificationDots: Boolean = true,
    val swipeDownAction: HomeSwipeDownAction = HomeSwipeDownAction.NOTIFICATION_SHADE,
    val doubleTapAction: HomeDoubleTapAction = HomeDoubleTapAction.QUICK_SEARCH,
    val hiddenPackages: Set<String> = emptySet(),
    val quickNote: String = "",
)

/**
 * Complete persistent launcher state across workspace, dock, recents, and preferences.
 */
@Serializable
data class LauncherLayoutState(
    val homeItems: List<HomeSlotItem> = emptyList(),
    val dockPins: List<DockPin> = emptyList(),
    val recentPackages: List<String> = emptyList(),
    val prefs: LauncherPrefs = LauncherPrefs(),
    val seeded: Boolean = false,
) {
    companion object {
        const val GRID_ROWS = 5
        const val GRID_COLS = 5
        const val DOCK_SLOTS = 5
        const val MAX_RECENTS = 5
    }
}
