package com.pxui.launcher.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AppRepository
import com.pxui.launcher.data.AppSearchEngine
import com.pxui.launcher.data.AtAGlanceObserver
import com.pxui.launcher.data.AtAGlanceSnapshot
import com.pxui.launcher.data.DefaultLauncherHelper
import com.pxui.launcher.data.DeviceStatusHelper
import com.pxui.launcher.data.DeviceTelemetrySnapshot
import com.pxui.launcher.data.DrawerSection
import com.pxui.launcher.data.LauncherSettingsDataStore
import com.pxui.launcher.data.LauncherStateReducer
import com.pxui.launcher.data.LauncherStateStore
import com.pxui.launcher.data.PxuiNotificationListener
import com.pxui.launcher.data.ShortcutQueryResult
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.AppShortcutItem
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.LauncherPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppActionOrigin {
    HOME_PIN,
    DOCK_PIN,
    DRAWER,
    FOLDER_ITEM,
}

data class ActiveAppActionTarget(
    val app: InstalledApp,
    val origin: AppActionOrigin,
    val homeItemId: String? = null,
    val folderId: String? = null,
    val shortcuts: List<AppShortcutItem> = emptyList(),
    val missingShortcutPermission: Boolean = false,
)

data class LauncherUiState(
    val installedApps: List<InstalledApp> = emptyList(),
    val layoutState: LauncherLayoutState = LauncherLayoutState(),
    val atAGlance: AtAGlanceSnapshot = AtAGlanceSnapshot(dateLine = "", statusLine = ""),
    val telemetry: DeviceTelemetrySnapshot = DeviceTelemetrySnapshot(0f, 0f, 0f, 0f, "Welcome", false),
    val badgeCounts: Map<String, Int> = emptyMap(),
    val notificationAccessGranted: Boolean = false,
    val flashlightOn: Boolean = false,
    val isDefaultLauncher: Boolean = true,
    val freeformSupported: Boolean = false,
    val isDrawerOpen: Boolean = false,
    val drawerSearchQuery: String = "",
    val focusSearchOnDrawerOpen: Boolean = false,
    val openFolderId: String? = null,
    val activeAppMenu: ActiveAppActionTarget? = null,
    val showWorkspaceMenu: Boolean = false,
    val showSettings: Boolean = false,
) {
    val appsByKey: Map<AppKey, InstalledApp>
        get() = installedApps.associateBy { it.key }

    val visibleDrawerApps: List<InstalledApp>
        get() = installedApps.filterNot { it.packageName in layoutState.prefs.hiddenPackages }

    val hiddenApps: List<InstalledApp>
        get() = installedApps.filter { it.packageName in layoutState.prefs.hiddenPackages }

    val filteredDrawerApps: List<InstalledApp>
        get() = AppSearchEngine.filterAndRank(visibleDrawerApps, drawerSearchQuery)

    val drawerSections: List<DrawerSection>
        get() = AppSearchEngine.buildAlphabetSections(visibleDrawerApps)

    val suggestedApps: List<InstalledApp>
        get() = AppSearchEngine.buildSuggestedApps(visibleDrawerApps, layoutState.recentPackages)

    val activeFolder: HomeSlotItem.FolderItem?
        get() = layoutState.homeItems
            .filterIsInstance<HomeSlotItem.FolderItem>()
            .firstOrNull { it.id == openFolderId }

    val availableFolders: List<HomeSlotItem.FolderItem>
        get() = layoutState.homeItems.filterIsInstance<HomeSlotItem.FolderItem>()
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    val appRepository = AppRepository(application)
    private val stateStore = LauncherStateStore(application)
    private val settingsDataStore = LauncherSettingsDataStore(application)
    private val atAGlanceObserver = AtAGlanceObserver(application)

    private val initialLayout = stateStore.load()

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            layoutState = initialLayout,
            telemetry = DeviceStatusHelper.readTelemetry(application),
            notificationAccessGranted = PxuiNotificationListener.isNotificationAccessGranted(application),
            isDefaultLauncher = DefaultLauncherHelper.isDefaultLauncher(application),
            freeformSupported = appRepository.isFreeformSupported(),
        )
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            settingsDataStore.migrateIfEmpty(initialLayout.prefs)
        }

        viewModelScope.launch {
            settingsDataStore.prefsFlow.collect { prefs ->
                _uiState.update { current ->
                    val reflowed = LauncherStateReducer.reflowForColumns(
                        current.layoutState.copy(prefs = prefs),
                        prefs.gridColumns,
                    )
                    if (reflowed.homeItems != current.layoutState.homeItems) {
                        persistLayout(reflowed)
                    }
                    current.copy(layoutState = reflowed)
                }
            }
        }

        viewModelScope.launch {
            appRepository.observeInstalledApps().collect { apps ->
                _uiState.update { current ->
                    val layout = if (!current.layoutState.seeded && apps.isNotEmpty()) {
                        val seeded = LauncherStateReducer.seedDefaults(apps, current.layoutState.prefs)
                        persistLayout(seeded)
                        seeded
                    } else {
                        current.layoutState
                    }
                    current.copy(installedApps = apps, layoutState = layout)
                }
            }
        }

        viewModelScope.launch {
            atAGlanceObserver.observe().collect { snapshot ->
                _uiState.update {
                    it.copy(
                        atAGlance = snapshot,
                        telemetry = DeviceStatusHelper.readTelemetry(getApplication()),
                    )
                }
            }
        }

        viewModelScope.launch {
            PxuiNotificationListener.badgeCounts.collect { counts ->
                _uiState.update { it.copy(badgeCounts = counts) }
            }
        }
    }

    fun refreshDefaultLauncherStatus() {
        val app = getApplication<Application>()
        _uiState.update {
            it.copy(
                isDefaultLauncher = DefaultLauncherHelper.isDefaultLauncher(app),
                notificationAccessGranted = PxuiNotificationListener.isNotificationAccessGranted(app),
                telemetry = DeviceStatusHelper.readTelemetry(app),
                freeformSupported = appRepository.isFreeformSupported(),
            )
        }
    }

    fun toggleFlashlight() {
        val next = !_uiState.value.flashlightOn
        if (DeviceStatusHelper.setTorchEnabled(getApplication(), next)) {
            _uiState.update { it.copy(flashlightOn = next) }
        }
    }

    fun updateQuickNote(text: String) {
        updatePrefs { it.copy(quickNote = text.take(500)) }
    }

    fun toggleHiddenPackage(packageName: String) {
        updatePrefs { prefs ->
            val next = if (packageName in prefs.hiddenPackages) {
                prefs.hiddenPackages - packageName
            } else {
                prefs.hiddenPackages + packageName
            }
            prefs.copy(hiddenPackages = next)
        }
        _uiState.update { it.copy(activeAppMenu = null) }
    }

    fun unhidePackage(packageName: String) {
        updatePrefs { prefs -> prefs.copy(hiddenPackages = prefs.hiddenPackages - packageName) }
    }

    suspend fun loadIconAssets(appKey: AppKey): AppIconAssets? =
        appRepository.getIconAssets(appKey)

    fun openDrawer(focusSearch: Boolean = false) {
        _uiState.update {
            it.copy(
                isDrawerOpen = true,
                focusSearchOnDrawerOpen = focusSearch || it.layoutState.prefs.autoOpenKeyboardInDrawer,
                activeAppMenu = null,
                showWorkspaceMenu = false,
            )
        }
    }

    fun closeDrawer() {
        _uiState.update {
            it.copy(
                isDrawerOpen = false,
                drawerSearchQuery = "",
                focusSearchOnDrawerOpen = false,
                activeAppMenu = null,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(drawerSearchQuery = query) }
    }

    fun launchTopSearchResult() {
        val firstMatch = _uiState.value.filteredDrawerApps.firstOrNull() ?: return
        launchApp(firstMatch)
    }

    fun launchApp(app: InstalledApp) {
        if (appRepository.launchApp(app.key)) {
            mutateLayout { state -> LauncherStateReducer.recordLaunch(state, app.packageName) }
            _uiState.update {
                it.copy(
                    isDrawerOpen = false,
                    drawerSearchQuery = "",
                    focusSearchOnDrawerOpen = false,
                    openFolderId = null,
                    activeAppMenu = null,
                )
            }
        }
    }

    fun launchAppFreeform(app: InstalledApp) {
        if (appRepository.launchAppFreeform(app.key)) {
            mutateLayout { state -> LauncherStateReducer.recordLaunch(state, app.packageName) }
            _uiState.update {
                it.copy(
                    isDrawerOpen = false,
                    drawerSearchQuery = "",
                    focusSearchOnDrawerOpen = false,
                    openFolderId = null,
                    activeAppMenu = null,
                )
            }
        }
    }

    fun openAppMenu(
        app: InstalledApp,
        origin: AppActionOrigin,
        homeItemId: String? = null,
        folderId: String? = null,
    ) {
        _uiState.update {
            it.copy(
                activeAppMenu = ActiveAppActionTarget(
                    app = app,
                    origin = origin,
                    homeItemId = homeItemId,
                    folderId = folderId,
                )
            )
        }
        viewModelScope.launch {
            val result = appRepository.loadShortcuts(app.packageName)
            _uiState.update { current ->
                val active = current.activeAppMenu
                if (active?.app?.key == app.key) {
                    when (result) {
                        is ShortcutQueryResult.Success ->
                            current.copy(
                                activeAppMenu = active.copy(
                                    shortcuts = result.shortcuts,
                                    missingShortcutPermission = false,
                                )
                            )
                        ShortcutQueryResult.MissingDefaultHomePermission ->
                            current.copy(
                                activeAppMenu = active.copy(
                                    shortcuts = emptyList(),
                                    missingShortcutPermission = true,
                                )
                            )
                    }
                } else {
                    current
                }
            }
        }
    }

    fun dismissAppMenu() {
        _uiState.update { it.copy(activeAppMenu = null) }
    }

    fun launchShortcut(shortcut: AppShortcutItem) {
        if (appRepository.launchShortcut(shortcut)) {
            _uiState.update { it.copy(activeAppMenu = null, isDrawerOpen = false) }
        }
    }

    fun pinToHome(appKey: AppKey) {
        mutateLayout { LauncherStateReducer.pinAppToHome(it, appKey) }
        _uiState.update { it.copy(activeAppMenu = null, isDrawerOpen = false) }
    }

    fun moveHomeItem(itemId: String, delta: Int) {
        mutateLayout { LauncherStateReducer.nudgeHomeItem(it, itemId, delta) }
    }

    fun pinToDock(appKey: AppKey) {
        mutateLayout { LauncherStateReducer.pinToDock(it, appKey) }
        _uiState.update { it.copy(activeAppMenu = null) }
    }

    fun unpinFromDock(appKey: AppKey) {
        mutateLayout { LauncherStateReducer.unpinFromDock(it, appKey) }
        _uiState.update { it.copy(activeAppMenu = null) }
    }

    fun removeFromHome(homeItemId: String) {
        mutateLayout { LauncherStateReducer.removeHomeItem(it, homeItemId) }
        _uiState.update { it.copy(activeAppMenu = null) }
    }

    fun openFolder(folderId: String) {
        _uiState.update { it.copy(openFolderId = folderId, activeAppMenu = null) }
    }

    fun closeFolder() {
        _uiState.update { it.copy(openFolderId = null) }
    }

    fun groupWithHomeItem(targetPinId: String, appKey: AppKey) {
        mutateLayout { LauncherStateReducer.createFolderFromTarget(it, targetPinId, appKey) }
        _uiState.update { it.copy(activeAppMenu = null, isDrawerOpen = false) }
    }

    fun addAppToFolder(folderId: String, appKey: AppKey) {
        mutateLayout { LauncherStateReducer.addAppToFolder(it, folderId, appKey) }
        _uiState.update { it.copy(activeAppMenu = null, isDrawerOpen = false) }
    }

    fun createNewFolderWithApp(title: String, appKey: AppKey) {
        mutateLayout { LauncherStateReducer.createNewFolder(it, appKey, title) }
        _uiState.update { it.copy(activeAppMenu = null, isDrawerOpen = false) }
    }

    fun renameFolder(folderId: String, title: String) {
        mutateLayout { LauncherStateReducer.renameFolder(it, folderId, title) }
    }

    fun removeAppFromFolder(folderId: String, appKey: AppKey) {
        mutateLayout { LauncherStateReducer.removeAppFromFolder(it, folderId, appKey) }
        _uiState.update { state ->
            val stillExists = state.layoutState.homeItems.any { it.id == folderId }
            state.copy(
                activeAppMenu = null,
                openFolderId = if (stillExists) state.openFolderId else null,
            )
        }
    }

    fun toggleAppInFolder(folderId: String, appKey: AppKey) {
        mutateLayout { LauncherStateReducer.toggleAppInFolder(it, folderId, appKey) }
        _uiState.update { state ->
            val stillExists = state.layoutState.homeItems.any { it.id == folderId }
            state.copy(openFolderId = if (stillExists) state.openFolderId else null)
        }
    }

    fun openWorkspaceMenu() {
        _uiState.update { it.copy(showWorkspaceMenu = true, activeAppMenu = null) }
    }

    fun dismissWorkspaceMenu() {
        _uiState.update { it.copy(showWorkspaceMenu = false) }
    }

    fun openSettings() {
        _uiState.update { it.copy(showSettings = true, showWorkspaceMenu = false, activeAppMenu = null) }
    }

    fun closeSettings() {
        _uiState.update { it.copy(showSettings = false) }
    }

    fun updatePrefs(transform: (LauncherPrefs) -> LauncherPrefs) {
        _uiState.update { current ->
            val nextPrefs = transform(current.layoutState.prefs)
            val nextLayout = LauncherStateReducer.reflowForColumns(
                current.layoutState.copy(prefs = nextPrefs),
                nextPrefs.gridColumns,
            )
            persistLayout(nextLayout)
            viewModelScope.launch(Dispatchers.IO) {
                settingsDataStore.save(nextPrefs)
            }
            current.copy(layoutState = nextLayout)
        }
    }

    fun resetHomeLayout() {
        val apps = _uiState.value.installedApps
        mutateLayout { state -> LauncherStateReducer.seedDefaults(apps, state.prefs) }
        _uiState.update { it.copy(showWorkspaceMenu = false, openFolderId = null) }
    }

    private fun mutateLayout(transform: (LauncherLayoutState) -> LauncherLayoutState) {
        _uiState.update { current ->
            val nextLayout = transform(current.layoutState)
            persistLayout(nextLayout)
            current.copy(layoutState = nextLayout)
        }
    }

    private fun persistLayout(state: LauncherLayoutState) {
        viewModelScope.launch(Dispatchers.IO) {
            stateStore.save(state)
        }
    }
}
