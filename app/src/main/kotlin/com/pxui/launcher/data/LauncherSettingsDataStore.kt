package com.pxui.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pxui.launcher.model.HomeDoubleTapAction
import com.pxui.launcher.model.HomeLayoutStyle
import com.pxui.launcher.model.HomeSwipeDownAction
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherIconSize
import com.pxui.launcher.model.LauncherPalettePreset
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.model.SearchQuickAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.launcherSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pxui_launcher_settings",
)

/**
 * Pure key/value mapping between Jetpack DataStore [Preferences] and [LauncherPrefs]
 * so settings serialization, clamping, and enum fallbacks can be tested on the JVM.
 */
object LauncherSettingsMapper {
    val KEY_GRID_COLUMNS = intPreferencesKey("grid_columns")
    val KEY_SHOW_HOME_LABELS = booleanPreferencesKey("show_home_labels")
    val KEY_THEMED_ICONS = booleanPreferencesKey("themed_icons")
    val KEY_SHOW_AT_A_GLANCE = booleanPreferencesKey("show_at_a_glance")
    val KEY_SHOW_QUICK_BAR = booleanPreferencesKey("show_quick_bar")
    val KEY_SHOW_GEMINI_CARD = booleanPreferencesKey("show_gemini_card")
    val KEY_SHOW_DOCK = booleanPreferencesKey("show_dock")
    val KEY_AUTO_OPEN_KEYBOARD = booleanPreferencesKey("auto_open_keyboard")
    val KEY_ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
    val KEY_USE_WARM_PALETTE = booleanPreferencesKey("use_warm_expressive_palette")
    val KEY_PALETTE_PRESET = stringPreferencesKey("palette_preset")
    val KEY_ICON_SHAPE = stringPreferencesKey("icon_shape")
    val KEY_ICON_SIZE = stringPreferencesKey("icon_size")
    val KEY_CARD_OPACITY = floatPreferencesKey("card_opacity")
    val KEY_LOCATION_LABEL = stringPreferencesKey("location_label")
    val KEY_CLOCK_24_HOUR = booleanPreferencesKey("clock_24_hour")
    val KEY_DRAWER_COLUMNS = intPreferencesKey("drawer_columns")
    val KEY_HOME_LAYOUT_STYLE = stringPreferencesKey("home_layout_style")
    val KEY_SEARCH_QUICK_ACTION = stringPreferencesKey("search_quick_action")
    val KEY_SHOW_TODAY_HUB = booleanPreferencesKey("show_today_hub")
    val KEY_ENABLE_NOTIFICATION_DOTS = booleanPreferencesKey("enable_notification_dots")
    val KEY_SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
    val KEY_DOUBLE_TAP_ACTION = stringPreferencesKey("double_tap_action")
    val KEY_HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
    val KEY_QUICK_NOTE = stringPreferencesKey("quick_note")
    val KEY_INITIALIZED = booleanPreferencesKey("settings_initialized")

    fun normalizeColumns(value: Int): Int = value.coerceIn(4, 5)

    fun fromMap(
        gridColumns: Int?,
        showHomeLabels: Boolean?,
        themedIcons: Boolean?,
        showAtAGlance: Boolean?,
        showQuickBar: Boolean?,
        showGeminiCard: Boolean?,
        showDock: Boolean?,
        autoOpenKeyboard: Boolean?,
        onboardingDismissed: Boolean?,
        useWarmExpressivePalette: Boolean?,
        palettePreset: String?,
        iconShape: String?,
        cardOpacity: Float?,
        locationLabel: String?,
        clock24Hour: Boolean?,
        drawerColumns: Int?,
        homeLayoutStyle: String?,
        searchQuickAction: String?,
        iconSize: String? = null,
        showTodayHub: Boolean? = null,
        enableNotificationDots: Boolean? = null,
        swipeDownAction: String? = null,
        doubleTapAction: String? = null,
        hiddenPackages: Set<String>? = null,
        quickNote: String? = null,
    ): LauncherPrefs {
        val defaults = LauncherPrefs()
        val resolvedPreset = LauncherPalettePreset.entries
            .firstOrNull { it.name.equals(palettePreset, ignoreCase = true) }
            ?: defaults.palettePreset
        val resolvedCols = normalizeColumns(gridColumns ?: defaults.gridColumns)
        val resolvedDrawerCols = normalizeColumns(drawerColumns ?: resolvedCols)
        return LauncherPrefs(
            gridColumns = resolvedCols,
            showHomeLabels = showHomeLabels ?: defaults.showHomeLabels,
            themedIcons = themedIcons ?: defaults.themedIcons,
            showAtAGlance = showAtAGlance ?: defaults.showAtAGlance,
            showQuickBar = showQuickBar ?: defaults.showQuickBar,
            showGeminiCard = showGeminiCard ?: defaults.showGeminiCard,
            showDock = showDock ?: defaults.showDock,
            autoOpenKeyboardInDrawer = autoOpenKeyboard ?: defaults.autoOpenKeyboardInDrawer,
            onboardingDismissed = onboardingDismissed ?: defaults.onboardingDismissed,
            useWarmExpressivePalette = useWarmExpressivePalette ?: (resolvedPreset == LauncherPalettePreset.PIXEL_11A_WARM),
            palettePreset = resolvedPreset,
            iconShape = if (iconShape == null) defaults.iconShape else LauncherIconShape.fromStored(iconShape),
            iconSize = LauncherIconSize.fromStored(iconSize),
            cardOpacity = (cardOpacity ?: defaults.cardOpacity).coerceIn(0.68f, 1.0f),
            locationLabel = locationLabel ?: defaults.locationLabel,
            clock24Hour = clock24Hour ?: defaults.clock24Hour,
            drawerColumns = resolvedDrawerCols,
            homeLayoutStyle = HomeLayoutStyle.fromStored(homeLayoutStyle),
            searchQuickAction = SearchQuickAction.fromStored(searchQuickAction),
            showTodayHub = showTodayHub ?: defaults.showTodayHub,
            enableNotificationDots = enableNotificationDots ?: defaults.enableNotificationDots,
            swipeDownAction = HomeSwipeDownAction.fromStored(swipeDownAction),
            doubleTapAction = HomeDoubleTapAction.fromStored(doubleTapAction),
            hiddenPackages = hiddenPackages ?: defaults.hiddenPackages,
            quickNote = (quickNote ?: defaults.quickNote).take(500),
        )
    }

    fun fromPreferences(prefs: Preferences): LauncherPrefs = fromMap(
        gridColumns = prefs[KEY_GRID_COLUMNS],
        showHomeLabels = prefs[KEY_SHOW_HOME_LABELS],
        themedIcons = prefs[KEY_THEMED_ICONS],
        showAtAGlance = prefs[KEY_SHOW_AT_A_GLANCE],
        showQuickBar = prefs[KEY_SHOW_QUICK_BAR],
        showGeminiCard = prefs[KEY_SHOW_GEMINI_CARD],
        showDock = prefs[KEY_SHOW_DOCK],
        autoOpenKeyboard = prefs[KEY_AUTO_OPEN_KEYBOARD],
        onboardingDismissed = prefs[KEY_ONBOARDING_DISMISSED],
        useWarmExpressivePalette = prefs[KEY_USE_WARM_PALETTE],
        palettePreset = prefs[KEY_PALETTE_PRESET],
        iconShape = prefs[KEY_ICON_SHAPE],
        iconSize = prefs[KEY_ICON_SIZE],
        cardOpacity = prefs[KEY_CARD_OPACITY],
        locationLabel = prefs[KEY_LOCATION_LABEL],
        clock24Hour = prefs[KEY_CLOCK_24_HOUR],
        drawerColumns = prefs[KEY_DRAWER_COLUMNS],
        homeLayoutStyle = prefs[KEY_HOME_LAYOUT_STYLE],
        searchQuickAction = prefs[KEY_SEARCH_QUICK_ACTION],
        showTodayHub = prefs[KEY_SHOW_TODAY_HUB],
        enableNotificationDots = prefs[KEY_ENABLE_NOTIFICATION_DOTS],
        swipeDownAction = prefs[KEY_SWIPE_DOWN_ACTION],
        doubleTapAction = prefs[KEY_DOUBLE_TAP_ACTION],
        hiddenPackages = prefs[KEY_HIDDEN_PACKAGES],
        quickNote = prefs[KEY_QUICK_NOTE],
    )

    fun writeTo(target: MutablePreferences, value: LauncherPrefs) {
        val cols = normalizeColumns(value.gridColumns)
        target[KEY_GRID_COLUMNS] = cols
        target[KEY_SHOW_HOME_LABELS] = value.showHomeLabels
        target[KEY_THEMED_ICONS] = value.themedIcons
        target[KEY_SHOW_AT_A_GLANCE] = value.showAtAGlance
        target[KEY_SHOW_QUICK_BAR] = value.showQuickBar
        target[KEY_SHOW_GEMINI_CARD] = value.showGeminiCard
        target[KEY_SHOW_DOCK] = value.showDock
        target[KEY_AUTO_OPEN_KEYBOARD] = value.autoOpenKeyboardInDrawer
        target[KEY_ONBOARDING_DISMISSED] = value.onboardingDismissed
        target[KEY_USE_WARM_PALETTE] = value.useWarmExpressivePalette
        target[KEY_PALETTE_PRESET] = value.palettePreset.name
        target[KEY_ICON_SHAPE] = value.iconShape.name
        target[KEY_ICON_SIZE] = value.iconSize.name
        target[KEY_CARD_OPACITY] = value.cardOpacity.coerceIn(0.68f, 1.0f)
        target[KEY_LOCATION_LABEL] = value.locationLabel
        target[KEY_CLOCK_24_HOUR] = value.clock24Hour
        target[KEY_DRAWER_COLUMNS] = normalizeColumns(value.drawerColumns)
        target[KEY_HOME_LAYOUT_STYLE] = value.homeLayoutStyle.name
        target[KEY_SEARCH_QUICK_ACTION] = value.searchQuickAction.name
        target[KEY_SHOW_TODAY_HUB] = value.showTodayHub
        target[KEY_ENABLE_NOTIFICATION_DOTS] = value.enableNotificationDots
        target[KEY_SWIPE_DOWN_ACTION] = value.swipeDownAction.name
        target[KEY_DOUBLE_TAP_ACTION] = value.doubleTapAction.name
        target[KEY_HIDDEN_PACKAGES] = value.hiddenPackages
        target[KEY_QUICK_NOTE] = value.quickNote.take(500)
        target[KEY_INITIALIZED] = true
    }
}

/**
 * Jetpack DataStore Preferences repository persisting all user-configurable launcher settings.
 */
class LauncherSettingsDataStore(private val context: Context) {
    val prefsFlow: Flow<LauncherPrefs> = context.launcherSettingsDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { LauncherSettingsMapper.fromPreferences(it) }

    suspend fun migrateIfEmpty(legacyPrefs: LauncherPrefs) {
        context.launcherSettingsDataStore.edit { current ->
            if (current[LauncherSettingsMapper.KEY_INITIALIZED] != true) {
                LauncherSettingsMapper.writeTo(current, legacyPrefs)
            }
        }
    }

    suspend fun save(prefs: LauncherPrefs) {
        context.launcherSettingsDataStore.edit { current ->
            LauncherSettingsMapper.writeTo(current, prefs)
        }
    }
}
