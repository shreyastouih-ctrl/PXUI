package com.pxui.launcher.data

import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.LauncherPrefs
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
}
