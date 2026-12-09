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
 * User-configurable Pixel Launcher preferences persisted locally.
 */
@Serializable
data class LauncherPrefs(
    val themedIcons: Boolean = true,
    val showAtAGlance: Boolean = true,
    val autoOpenKeyboardInDrawer: Boolean = false,
    val onboardingDismissed: Boolean = false,
    val useWarmExpressivePalette: Boolean = true,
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
        const val GRID_COLS = 4
        const val DOCK_SLOTS = 5
        const val MAX_RECENTS = 5
    }
}
