package com.pxui.launcher.data

import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.HomeLayoutStyle
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.LauncherPalettePreset
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.model.SearchQuickAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherStateTest {
    private val sampleApps = listOf(
        InstalledApp("com.google.android.dialer", "DialtactsActivity", "Phone"),
        InstalledApp("com.google.android.apps.messaging", "ConversationListActivity", "Messages"),
        InstalledApp("com.android.chrome", "Main", "Chrome"),
        InstalledApp("com.google.android.GoogleCamera", "CameraActivity", "Camera"),
        InstalledApp("com.google.android.apps.photos", "HomeActivity", "Photos"),
        InstalledApp("com.google.android.gm", "GmailActivity", "Gmail"),
        InstalledApp("com.google.android.apps.maps", "MapsActivity", "Maps"),
        InstalledApp("com.google.android.youtube", "HomeActivity", "YouTube"),
        InstalledApp("com.android.vending", "AssetBrowserActivity", "Play Store"),
        InstalledApp("com.google.android.calendar", "AllInOneActivity", "Calendar"),
        InstalledApp("com.google.android.deskclock", "DeskClock", "Clock"),
        InstalledApp("com.google.android.keep", "BrowseActivity", "Keep Notes"),
        InstalledApp("com.android.settings", "Settings", "Settings"),
        InstalledApp("com.spotify.music", "MainActivity", "Spotify"),
        InstalledApp("com.slack", "LaunchActivity", "Slack"),
    )

    @Test
    fun launcherState_jsonRoundTripPreservesPinsFoldersAndPrefs() {
        val seeded = LauncherStateReducer.seedDefaults(
            installedApps = sampleApps,
            existingPrefs = LauncherPrefs(
                themedIcons = true,
                showAtAGlance = false,
                autoOpenKeyboardInDrawer = true,
                onboardingDismissed = true,
            ),
        )
        val encoded = LauncherStateReducer.encode(seeded)
        val decoded = LauncherStateReducer.decode(encoded)

        assertEquals(seeded, decoded)
        assertTrue(decoded.prefs.themedIcons)
        assertFalse(decoded.prefs.showAtAGlance)
        assertTrue(decoded.prefs.autoOpenKeyboardInDrawer)
        assertEquals(5, decoded.dockPins.size)
    }

    @Test
    fun folderState_createRenameAndRemoveCollapsesSingleItem() {
        val pin1 = HomeSlotItem.AppPin(
            id = "pin-1",
            appKey = AppKey("com.example.a", "Main"),
            page = 0,
            row = 3,
            col = 0,
        )
        val pin2Key = AppKey("com.example.b", "Main")
        val initial = LauncherLayoutState(homeItems = listOf(pin1), seeded = true)

        val withFolder = LauncherStateReducer.createFolderFromTarget(
            state = initial,
            targetPinId = "pin-1",
            addedAppKey = pin2Key,
            title = "Tools",
        )
        val folder = withFolder.homeItems.single() as HomeSlotItem.FolderItem
        assertEquals("Tools", folder.title)
        assertEquals(2, folder.appKeys.size)

        val renamed = LauncherStateReducer.renameFolder(withFolder, folder.id, "Daily")
        val renamedFolder = renamed.homeItems.single() as HomeSlotItem.FolderItem
        assertEquals("Daily", renamedFolder.title)

        val afterRemove = LauncherStateReducer.removeAppFromFolder(renamed, folder.id, pin2Key)
        val collapsed = afterRemove.homeItems.single() as HomeSlotItem.AppPin
        assertEquals(pin1.appKey, collapsed.appKey)
    }

    @Test
    fun customizationPrefs_roundTripAllPresetsShapesAndToggles() {
        LauncherPalettePreset.entries.forEach { preset ->
            LauncherIconShape.entries.forEach { shape ->
                val state = LauncherStateReducer.seedDefaults(
                    installedApps = sampleApps,
                    existingPrefs = LauncherPrefs(
                        themedIcons = false,
                        useWarmExpressivePalette = preset == LauncherPalettePreset.PIXEL_11A_WARM,
                        palettePreset = preset,
                        iconShape = shape,
                        cardOpacity = 0.72f,
                        showAtAGlance = true,
                        showQuickBar = false,
                        showGeminiCard = false,
                        showDock = true,
                        locationLabel = "Bengaluru",
                        clock24Hour = true,
                        drawerColumns = 4,
                    ),
                )
                val roundTripped = LauncherStateReducer.decode(LauncherStateReducer.encode(state))
                assertEquals(preset, roundTripped.prefs.palettePreset)
                assertEquals(shape, roundTripped.prefs.iconShape)
                assertEquals(0.72f, roundTripped.prefs.cardOpacity, 0.001f)
                assertFalse(roundTripped.prefs.showQuickBar)
                assertFalse(roundTripped.prefs.showGeminiCard)
                assertTrue(roundTripped.prefs.clock24Hour)
                assertEquals("Bengaluru", roundTripped.prefs.locationLabel)
                assertEquals(4, roundTripped.prefs.drawerColumns)
            }
        }
    }

    @Test
    fun folderState_toggleAppAddsAndRemovesCleanly() {
        val keyA = AppKey("com.example.a", "Main")
        val keyB = AppKey("com.example.b", "Main")
        val keyC = AppKey("com.example.c", "Main")
        val folder = HomeSlotItem.FolderItem(
            id = "folder-test",
            title = "Media",
            appKeys = listOf(keyA, keyB),
            page = 0,
            row = 2,
            col = 0,
        )
        val initial = LauncherLayoutState(homeItems = listOf(folder), seeded = true)

        val added = LauncherStateReducer.toggleAppInFolder(initial, "folder-test", keyC)
        val addedFolder = added.homeItems.single() as HomeSlotItem.FolderItem
        assertEquals(listOf(keyA, keyB, keyC), addedFolder.appKeys)

        val removedC = LauncherStateReducer.toggleAppInFolder(added, "folder-test", keyC)
        val folderAfterRemove = removedC.homeItems.single() as HomeSlotItem.FolderItem
        assertEquals(listOf(keyA, keyB), folderAfterRemove.appKeys)

        val collapsedState = LauncherStateReducer.toggleAppInFolder(removedC, "folder-test", keyB)
        val collapsedPin = collapsedState.homeItems.single() as HomeSlotItem.AppPin
        assertEquals(keyA, collapsedPin.appKey)
    }

    @Test
    fun gridColumns_reflowFiveToFourPreservesAllItems() {
        val fiveColItems = (0 until 5).map { col ->
            HomeSlotItem.AppPin(
                id = "p0-$col",
                appKey = AppKey("com.example.p$col", "Main"),
                page = 0,
                row = 4,
                col = col,
            )
        }
        val state = LauncherLayoutState(
            homeItems = fiveColItems,
            prefs = LauncherPrefs(gridColumns = 5, showHomeLabels = false, searchQuickAction = SearchQuickAction.CAMERA),
            seeded = true,
        )

        val reflowed = LauncherStateReducer.reflowForColumns(state, gridCols = 4)
        assertEquals(5, reflowed.homeItems.size)
        assertTrue(reflowed.homeItems.all { it.col in 0..3 })

        val roundTripped = LauncherStateReducer.decode(LauncherStateReducer.encode(state.copy(prefs = state.prefs.copy(homeLayoutStyle = HomeLayoutStyle.PIXEL_11_PRO_GRID))))
        assertFalse(roundTripped.prefs.showHomeLabels)
        assertEquals(SearchQuickAction.CAMERA, roundTripped.prefs.searchQuickAction)
        assertEquals(HomeLayoutStyle.PIXEL_11_PRO_GRID, roundTripped.prefs.homeLayoutStyle)
    }

    @Test
    fun homeGrid_nudgeSwapsNeighborsAndCreateNewFolderAddsSlot() {
        val pinA = HomeSlotItem.AppPin("a", AppKey("com.a", "Main"), page = 0, row = 3, col = 0)
        val pinB = HomeSlotItem.AppPin("b", AppKey("com.b", "Main"), page = 0, row = 3, col = 1)
        val initial = LauncherLayoutState(homeItems = listOf(pinA, pinB), seeded = true)

        val swapped = LauncherStateReducer.nudgeHomeItem(initial, "a", +1)
        assertEquals(1, swapped.homeItems.first { it.id == "a" }.col)
        assertEquals(0, swapped.homeItems.first { it.id == "b" }.col)

        val withFolder = LauncherStateReducer.createNewFolder(swapped, AppKey("com.c", "Main"), "Work")
        val folder = withFolder.homeItems.filterIsInstance<HomeSlotItem.FolderItem>().single()
        assertEquals("Work", folder.title)
        assertEquals(listOf(AppKey("com.c", "Main")), folder.appKeys)
    }
}
