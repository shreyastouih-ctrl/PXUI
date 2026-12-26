package com.pxui.launcher.data

import android.content.Context
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.DockPin
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.LauncherPrefs
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/**
 * Pure JVM serializer and state-transition reducer for launcher layout, folders, dock, and prefs.
 */
object LauncherStateReducer {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
        encodeDefaults = true
    }

    fun encode(state: LauncherLayoutState): String = json.encodeToString(state)

    fun decode(raw: String): LauncherLayoutState =
        runCatching {
            val decoded = json.decodeFromString<LauncherLayoutState>(raw)
            reflowForColumns(decoded, decoded.prefs.gridColumns.coerceIn(4, 5))
        }.getOrDefault(LauncherLayoutState())

    /**
     * Ensures no pinned item or folder falls out-of-bounds when switching between 4 and 5 columns.
     */
    fun reflowForColumns(state: LauncherLayoutState, gridCols: Int): LauncherLayoutState {
        val cols = gridCols.coerceIn(4, 5)
        val outOfBounds = state.homeItems.any { it.col >= cols || it.col < 0 }
        if (!outOfBounds) return state

        val placed = mutableListOf<HomeSlotItem>()
        val validFirst = state.homeItems.filter { it.col in 0 until cols }
        placed.addAll(validFirst)
        val overflow = state.homeItems.filter { it.col >= cols || it.col < 0 }
        for (item in overflow) {
            val (page, row, col) = findNextFreeSlot(placed, gridCols = cols)
            placed.add(
                when (item) {
                    is HomeSlotItem.AppPin -> item.copy(page = page, row = row, col = col)
                    is HomeSlotItem.FolderItem -> item.copy(page = page, row = row, col = col)
                }
            )
        }
        return state.copy(homeItems = placed)
    }

    /**
     * Populates a realistic initial Pixel home workspace and 5-slot dock from installed apps.
     */
    fun seedDefaults(
        installedApps: List<InstalledApp>,
        existingPrefs: LauncherPrefs = LauncherPrefs(),
    ): LauncherLayoutState {
        val gridCols = existingPrefs.gridColumns.coerceIn(4, 5)
        if (installedApps.isEmpty()) {
            return LauncherLayoutState(prefs = existingPrefs, seeded = true)
        }

        val dockPriorityTokens = listOf(
            listOf("dialer", "phone", "contacts"),
            listOf("messaging", "messages", "sms"),
            listOf("chrome", "browser", "webview"),
            listOf("camera"),
            listOf("photos", "gallery", "vending", "play"),
        )

        val pickedDock = mutableListOf<InstalledApp>()
        val usedKeys = mutableSetOf<String>()

        for (tokens in dockPriorityTokens) {
            val match = installedApps.firstOrNull { app ->
                app.key.stableId !in usedKeys &&
                    tokens.any { token ->
                        app.packageName.contains(token, ignoreCase = true) ||
                            app.label.contains(token, ignoreCase = true)
                    }
            }
            if (match != null) {
                pickedDock.add(match)
                usedKeys.add(match.key.stableId)
            }
        }

        for (app in installedApps) {
            if (pickedDock.size >= LauncherLayoutState.DOCK_SLOTS) break
            if (app.key.stableId !in usedKeys) {
                pickedDock.add(app)
                usedKeys.add(app.key.stableId)
            }
        }

        val dockPins = pickedDock.mapIndexed { index, app ->
            DockPin(slotIndex = index, appKey = app.key)
        }

        val remainingApps = installedApps.filter { it.key.stableId !in usedKeys }
        val homeItems = mutableListOf<HomeSlotItem>()

        // Seed up to 4 Pixel 11a squircle folders for the left 2x2 workspace grid.
        val folderSpecs = listOf(
            "folder-google" to ("Google" to listOf("google", "gmail", "drive", "calendar", "maps")),
            "folder-media" to ("Media" to listOf("youtube", "music", "video", "photos", "files")),
            "folder-social" to ("Social" to listOf("contacts", "phone", "messaging", "chat", "meet")),
            "folder-tools" to ("Tools" to listOf("settings", "clock", "calc", "safety", "keep")),
        )
        val assignedToFolder = mutableSetOf<String>()
        val buckets = folderSpecs.map { (_, spec) ->
            val (title, tokens) = spec
            val firstPass = remainingApps.filter { app ->
                app.key.stableId !in assignedToFolder &&
                    tokens.any { t ->
                        app.packageName.contains(t, ignoreCase = true) ||
                            app.label.contains(t, ignoreCase = true)
                    }
            }.take(3)
            firstPass.forEach { assignedToFolder.add(it.key.stableId) }
            title to firstPass.toMutableList()
        }

        // Top up folders round-robin so every folder looks balanced even on light app counts.
        val leftovers = remainingApps.filter { it.key.stableId !in assignedToFolder }.toMutableList()
        var cursor = 0
        while (leftovers.isNotEmpty() && buckets.any { it.second.size < 4 }) {
            val target = buckets[cursor % buckets.size].second
            if (target.size < 4) {
                val next = leftovers.removeAt(0)
                assignedToFolder.add(next.key.stableId)
                target.add(next)
            }
            cursor++
        }

        val coords = listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1)
        buckets.forEachIndexed { idx, (title, appsList) ->
            if (appsList.size >= 2) {
                val (row, col) = coords[idx]
                homeItems.add(
                    HomeSlotItem.FolderItem(
                        id = folderSpecs[idx].first,
                        title = title,
                        appKeys = appsList.map { it.key },
                        page = 0,
                        row = row,
                        col = col,
                    )
                )
            }
        }

        // Seed extra apps onto page 0 bottom row (for Pixel 11 Pro grid) and remaining onto page 1.
        val unfoldered = remainingApps.filter { it.key.stableId !in assignedToFolder }
        val page0Extras = unfoldered.take(gridCols)
        page0Extras.forEachIndexed { colIdx, app ->
            homeItems.add(
                HomeSlotItem.AppPin(
                    id = "p0pin-${app.packageName}-${app.activityName}",
                    appKey = app.key,
                    page = 0,
                    row = LauncherLayoutState.GRID_ROWS - 1,
                    col = colIdx,
                )
            )
        }

        val page1Apps = unfoldered.drop(gridCols).take(15)
        var row = 0
        var col = 0
        for (app in page1Apps) {
            homeItems.add(
                HomeSlotItem.AppPin(
                    id = "pin-${app.packageName}-${app.activityName}",
                    appKey = app.key,
                    page = 1,
                    row = row,
                    col = col,
                )
            )
            col++
            if (col >= gridCols) {
                col = 0
                row++
            }
        }

        return LauncherLayoutState(
            homeItems = homeItems,
            dockPins = dockPins,
            recentPackages = pickedDock.map { it.packageName }.take(LauncherLayoutState.MAX_RECENTS),
            prefs = existingPrefs,
            seeded = true,
        )
    }

    fun pinAppToHome(state: LauncherLayoutState, appKey: AppKey): LauncherLayoutState {
        val alreadyOnHome = state.homeItems.any { item ->
            when (item) {
                is HomeSlotItem.AppPin -> item.appKey == appKey
                is HomeSlotItem.FolderItem -> appKey in item.appKeys
            }
        }
        if (alreadyOnHome) return state

        val slot = findNextFreeSlot(state.homeItems, gridCols = state.prefs.gridColumns)
        val newPin = HomeSlotItem.AppPin(
            id = "pin-${UUID.randomUUID()}",
            appKey = appKey,
            page = slot.first,
            row = slot.second,
            col = slot.third,
        )
        return state.copy(homeItems = state.homeItems + newPin)
    }

    fun removeHomeItem(state: LauncherLayoutState, itemId: String): LauncherLayoutState =
        state.copy(homeItems = state.homeItems.filterNot { it.id == itemId })

    fun pinToDock(state: LauncherLayoutState, appKey: AppKey): LauncherLayoutState {
        if (state.dockPins.any { it.appKey == appKey }) return state
        val occupiedSlots = state.dockPins.map { it.slotIndex }.toSet()
        val freeSlot = (0 until LauncherLayoutState.DOCK_SLOTS).firstOrNull { it !in occupiedSlots }
            ?: (LauncherLayoutState.DOCK_SLOTS - 1)
        val updated = state.dockPins.filterNot { it.slotIndex == freeSlot } +
            DockPin(slotIndex = freeSlot, appKey = appKey)
        return state.copy(dockPins = updated.sortedBy { it.slotIndex })
    }

    fun unpinFromDock(state: LauncherLayoutState, appKey: AppKey): LauncherLayoutState =
        state.copy(dockPins = state.dockPins.filterNot { it.appKey == appKey })

    /**
     * Groups two apps (or pins a second app onto an existing home app) into a 2x2 Pixel folder.
     */
    fun createFolderFromTarget(
        state: LauncherLayoutState,
        targetPinId: String,
        addedAppKey: AppKey,
        title: String = "Folder",
    ): LauncherLayoutState {
        val target = state.homeItems.firstOrNull { it.id == targetPinId } ?: return state
        return when (target) {
            is HomeSlotItem.AppPin -> {
                if (target.appKey == addedAppKey) return state
                val folder = HomeSlotItem.FolderItem(
                    id = "folder-${UUID.randomUUID()}",
                    title = title,
                    appKeys = listOf(target.appKey, addedAppKey),
                    page = target.page,
                    row = target.row,
                    col = target.col,
                )
                val updated = state.homeItems
                    .filterNot { item ->
                        item.id == targetPinId || (item is HomeSlotItem.AppPin && item.appKey == addedAppKey)
                    } + folder
                state.copy(homeItems = updated)
            }
            is HomeSlotItem.FolderItem -> addAppToFolder(state, target.id, addedAppKey)
        }
    }

    fun addAppToFolder(
        state: LauncherLayoutState,
        folderId: String,
        appKey: AppKey,
    ): LauncherLayoutState {
        val updated = state.homeItems.mapNotNull { item ->
            when {
                item.id == folderId && item is HomeSlotItem.FolderItem -> {
                    if (appKey in item.appKeys) item
                    else item.copy(appKeys = item.appKeys + appKey)
                }
                item is HomeSlotItem.AppPin && item.appKey == appKey -> null
                else -> item
            }
        }
        return state.copy(homeItems = updated)
    }

    fun renameFolder(
        state: LauncherLayoutState,
        folderId: String,
        newTitle: String,
    ): LauncherLayoutState {
        val sanitized = newTitle.trim().ifEmpty { "Folder" }
        val updated = state.homeItems.map { item ->
            if (item.id == folderId && item is HomeSlotItem.FolderItem) {
                item.copy(title = sanitized)
            } else {
                item
            }
        }
        return state.copy(homeItems = updated)
    }

    /**
     * Removes an app from a folder; collapses a 1-item folder back into a single AppPin.
     */
    fun removeAppFromFolder(
        state: LauncherLayoutState,
        folderId: String,
        appKey: AppKey,
    ): LauncherLayoutState {
        val updated = state.homeItems.flatMap { item ->
            if (item.id == folderId && item is HomeSlotItem.FolderItem) {
                val remaining = item.appKeys.filterNot { it == appKey }
                when {
                    remaining.isEmpty() -> emptyList()
                    remaining.size == 1 -> listOf(
                        HomeSlotItem.AppPin(
                            id = "pin-${remaining.first().packageName}-${remaining.first().activityName}",
                            appKey = remaining.first(),
                            page = item.page,
                            row = item.row,
                            col = item.col,
                        )
                    )
                    else -> listOf(item.copy(appKeys = remaining))
                }
            } else {
                listOf(item)
            }
        }
        return state.copy(homeItems = updated)
    }

    fun toggleAppInFolder(
        state: LauncherLayoutState,
        folderId: String,
        appKey: AppKey,
    ): LauncherLayoutState {
        val folder = state.homeItems
            .filterIsInstance<HomeSlotItem.FolderItem>()
            .firstOrNull { it.id == folderId }
            ?: return state

        return if (appKey in folder.appKeys) {
            removeAppFromFolder(state, folderId, appKey)
        } else {
            addAppToFolder(state, folderId, appKey)
        }
    }

    fun recordLaunch(state: LauncherLayoutState, packageName: String): LauncherLayoutState {
        val next = (listOf(packageName) + state.recentPackages.filterNot { it == packageName })
            .take(LauncherLayoutState.MAX_RECENTS)
        return state.copy(recentPackages = next)
    }

    /**
     * Shifts a pinned home item by [delta] columns/rows on its grid page, wrapping across pages cleanly.
     */
    fun nudgeHomeItem(state: LauncherLayoutState, itemId: String, delta: Int): LauncherLayoutState {
        val cols = state.prefs.gridColumns.coerceIn(4, 5)
        val target = state.homeItems.firstOrNull { it.id == itemId } ?: return state
        val linear = target.row * cols + target.col + delta
        val totalSlots = LauncherLayoutState.GRID_ROWS * cols
        val clamped = linear.coerceIn(0, totalSlots - 1)
        val nextRow = clamped / cols
        val nextCol = clamped % cols
        val updated = state.homeItems.map { item ->
            when {
                item.id == itemId -> updateSlotCoords(item, target.page, nextRow, nextCol)
                item.page == target.page && item.row == nextRow && item.col == nextCol ->
                    updateSlotCoords(item, target.page, target.row, target.col)
                else -> item
            }
        }
        return state.copy(homeItems = updated)
    }

    /**
     * Creates a brand-new named folder on the next free home slot containing [appKey].
     */
    fun createNewFolder(
        state: LauncherLayoutState,
        appKey: AppKey,
        title: String,
    ): LauncherLayoutState {
        val sanitized = title.trim().ifEmpty { "Folder" }
        val (page, row, col) = findNextFreeSlot(state.homeItems, state.prefs.gridColumns)
        val folder = HomeSlotItem.FolderItem(
            id = "folder-${UUID.randomUUID()}",
            title = sanitized,
            appKeys = listOf(appKey),
            page = page,
            row = row,
            col = col,
        )
        return state.copy(homeItems = state.homeItems + folder)
    }

    private fun updateSlotCoords(item: HomeSlotItem, page: Int, row: Int, col: Int): HomeSlotItem =
        when (item) {
            is HomeSlotItem.AppPin -> item.copy(page = page, row = row, col = col)
            is HomeSlotItem.FolderItem -> item.copy(page = page, row = row, col = col)
        }

    fun findNextFreeSlot(
        items: List<HomeSlotItem>,
        gridCols: Int = LauncherLayoutState.GRID_COLS,
    ): Triple<Int, Int, Int> {
        val cols = gridCols.coerceIn(4, 5)
        val occupied = items.map { Triple(it.page, it.row, it.col) }.toSet()
        val maxPage = (items.maxOfOrNull { it.page } ?: 0) + 1
        for (page in 0..maxPage) {
            val startRow = if (page == 0) 1 else 0
            for (row in startRow until LauncherLayoutState.GRID_ROWS) {
                for (col in 0 until cols) {
                    val candidate = Triple(page, row, col)
                    if (candidate !in occupied) return candidate
                }
            }
        }
        return Triple(maxPage, 0, 0)
    }
}

/**
 * Persists LauncherLayoutState atomically to app-private internal storage.
 */
class LauncherStateStore(context: Context) {
    private val stateFile = File(context.filesDir, "pxui_launcher_state.json")

    fun load(): LauncherLayoutState {
        if (!stateFile.exists()) return LauncherLayoutState()
        return runCatching { LauncherStateReducer.decode(stateFile.readText()) }
            .getOrDefault(LauncherLayoutState())
    }

    fun save(state: LauncherLayoutState) {
        val tempFile = File(stateFile.parentFile, "${stateFile.name}.tmp")
        tempFile.writeText(LauncherStateReducer.encode(state))
        if (!tempFile.renameTo(stateFile)) {
            stateFile.writeText(tempFile.readText())
            tempFile.delete()
        }
    }
}
