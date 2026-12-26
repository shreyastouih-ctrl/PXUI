package com.pxui.launcher.data

import com.pxui.launcher.model.HomeDoubleTapAction
import com.pxui.launcher.model.HomeLayoutStyle
import com.pxui.launcher.model.HomeSwipeDownAction
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherIconSize
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.model.SearchQuickAction
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherSettingsMapperTest {
    @Test
    fun fromMap_defaultsMatchPixel11ProSpec() {
        val prefs = LauncherSettingsMapper.fromMap(
            gridColumns = null,
            showHomeLabels = null,
            themedIcons = null,
            showAtAGlance = null,
            showQuickBar = null,
            showGeminiCard = null,
            showDock = null,
            autoOpenKeyboard = null,
            onboardingDismissed = null,
            useWarmExpressivePalette = null,
            palettePreset = null,
            iconShape = null,
            cardOpacity = null,
            locationLabel = null,
            clock24Hour = null,
            drawerColumns = null,
            homeLayoutStyle = null,
            searchQuickAction = null,
        )

        assertEquals(5, prefs.gridColumns)
        assertTrue(prefs.showHomeLabels)
        assertEquals(LauncherIconShape.CIRCLE, prefs.iconShape)
        assertEquals(HomeLayoutStyle.PIXEL_11_PRO_GRID, prefs.homeLayoutStyle)
        assertEquals(SearchQuickAction.LENS, prefs.searchQuickAction)
    }

    @Test
    fun fromMap_clampsGridColumnsAndMapsLegacyShapes() {
        val prefs = LauncherSettingsMapper.fromMap(
            gridColumns = 99,
            showHomeLabels = false,
            themedIcons = true,
            showAtAGlance = true,
            showQuickBar = false,
            showGeminiCard = false,
            showDock = true,
            autoOpenKeyboard = true,
            onboardingDismissed = false,
            useWarmExpressivePalette = false,
            palettePreset = "UNKNOWN_PRESET",
            iconShape = "SQUIRCLE_DROP",
            cardOpacity = 0.2f,
            locationLabel = "Bengaluru",
            clock24Hour = true,
            drawerColumns = 2,
            homeLayoutStyle = "EXPRESSIVE_DASHBOARD",
            searchQuickAction = "CAMERA",
        )

        assertEquals(5, prefs.gridColumns)
        assertEquals(4, prefs.drawerColumns)
        assertFalse(prefs.showHomeLabels)
        assertEquals(LauncherIconShape.SQUIRCLE, prefs.iconShape)
        assertEquals(0.68f, prefs.cardOpacity, 0.001f)
        assertEquals(HomeLayoutStyle.EXPRESSIVE_DASHBOARD, prefs.homeLayoutStyle)
        assertEquals(SearchQuickAction.CAMERA, prefs.searchQuickAction)
        assertEquals(LauncherPrefs().palettePreset, prefs.palettePreset)
    }

    @Test
    fun fromMap_roundTripsV21GesturesHiddenAppsAndNote() {
        val prefs = LauncherSettingsMapper.fromMap(
            gridColumns = 5,
            showHomeLabels = true,
            themedIcons = true,
            showAtAGlance = true,
            showQuickBar = true,
            showGeminiCard = true,
            showDock = true,
            autoOpenKeyboard = false,
            onboardingDismissed = true,
            useWarmExpressivePalette = false,
            palettePreset = "SAGE_MINT",
            iconShape = "PEBBLE",
            cardOpacity = 0.88f,
            locationLabel = "Mumbai",
            clock24Hour = true,
            drawerColumns = 5,
            homeLayoutStyle = "PIXEL_11_PRO_GRID",
            searchQuickAction = "ASSISTANT",
            iconSize = "LARGE",
            showTodayHub = true,
            enableNotificationDots = false,
            swipeDownAction = "DRAWER_SEARCH",
            doubleTapAction = "FLASHLIGHT",
            hiddenPackages = setOf("com.example.secret"),
            quickNote = "Buy coffee beans",
        )

        assertEquals(LauncherIconSize.LARGE, prefs.iconSize)
        assertTrue(prefs.showTodayHub)
        assertFalse(prefs.enableNotificationDots)
        assertEquals(HomeSwipeDownAction.DRAWER_SEARCH, prefs.swipeDownAction)
        assertEquals(HomeDoubleTapAction.FLASHLIGHT, prefs.doubleTapAction)
        assertEquals(setOf("com.example.secret"), prefs.hiddenPackages)
        assertEquals("Buy coffee beans", prefs.quickNote)
        assertEquals("Good morning", DeviceStatusHelper.formatGreeting(LocalTime.of(9, 0)))
        assertEquals("Good evening", DeviceStatusHelper.formatGreeting(LocalTime.of(19, 30)))
    }
}
