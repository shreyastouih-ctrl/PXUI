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
        runCatching { json.decodeFromString<LauncherLayoutState>(raw) }
            .getOrDefault(LauncherLayoutState())

    /**
     * Populates a realistic initial Pixel home workspace and 5-slot dock from installed apps.
     */
    fun seedDefaults(
        installedApps: List<InstalledApp>,
        existingPrefs: LauncherPrefs = LauncherPrefs(),
    ): LauncherLayoutState {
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

        // Place clean bottom-row / mid-row Pixel pins on page 0 so At a Glance breathes at the top.
        val workspaceApps = remainingApps.take(8)
        var row = 3
        var col = 0
        for ((idx, app) in workspaceApps.withIndex()) {
            if (idx == 4 && remainingApps.size >= 10) {
                val googleApps = remainingApps
                    .filter { it.packageName.contains("google", ignoreCase = true) }
                    .take(4)
                val folderApps = (if (googleApps.size >= 2) googleApps else remainingApps.drop(8).take(4))
                    .map { it.key }
                val folderTitle = if (googleApps.size >= 2) "Google" else "Apps"
                if (folderApps.size >= 2) {
                    homeItems.add(
                        HomeSlotItem.FolderItem(
                            id = "folder-essentials",
                            title = folderTitle,
                            appKeys = folderApps,
                            page = 0,
                            row = row,
                            col = col,
                        )
                    )
                    col++
                    if (col >= LauncherLayoutState.GRID_COLS) {
                        col = 0
                        row++
                    }
                    continue
                }
            }
            homeItems.add(
                HomeSlotItem.AppPin(
                    id = "pin-${app.packageName}-${app.activityName}",
                    appKey = app.key,
                    page = 0,
                    row = row,
                    col = col,
                )
            )
            col++
            if (col >= LauncherLayoutState.GRID_COLS) {
                col = 0
                row++
            }
            if (row >= LauncherLayoutState.GRID_ROWS) break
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

        val slot = findNextFreeSlot(state.homeItems)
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

    fun recordLaunch(state: LauncherLayoutState, packageName: String): LauncherLayoutState {
        val next = (listOf(packageName) + state.recentPackages.filterNot { it == packageName })
            .take(LauncherLayoutState.MAX_RECENTS)
        return state.copy(recentPackages = next)
    }

    fun findNextFreeSlot(items: List<HomeSlotItem>): Triple<Int, Int, Int> {
        val occupied = items.map { Triple(it.page, it.row, it.col) }.toSet()
        val maxPage = (items.maxOfOrNull { it.page } ?: 0) + 1
        for (page in 0..maxPage) {
            val startRow = if (page == 0) 1 else 0
            for (row in startRow until LauncherLayoutState.GRID_ROWS) {
                for (col in 0 until LauncherLayoutState.GRID_COLS) {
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
