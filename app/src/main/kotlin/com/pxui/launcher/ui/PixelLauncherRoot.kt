package com.pxui.launcher.ui

import android.app.Activity
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AtAGlanceSnapshot
import com.pxui.launcher.data.DefaultLauncherHelper
import com.pxui.launcher.data.DeviceStatusHelper
import com.pxui.launcher.data.LauncherStateReducer
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.AppShortcutItem
import com.pxui.launcher.model.HomeDoubleTapAction
import com.pxui.launcher.model.HomeLayoutStyle
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.HomeSwipeDownAction
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.model.SearchQuickAction
import com.pxui.launcher.ui.components.AppContextMenu
import com.pxui.launcher.ui.components.AppDrawerSheet
import com.pxui.launcher.ui.components.DefaultLauncherBanner
import com.pxui.launcher.ui.components.DockedBottomSearchPill
import com.pxui.launcher.ui.components.FolderPopupDialog
import com.pxui.launcher.ui.components.HomeWorkspace
import com.pxui.launcher.ui.components.Pixel11aDockRow
import com.pxui.launcher.ui.components.WorkspaceOptionsSheet
import com.pxui.launcher.ui.screens.HomeScreen
import com.pxui.launcher.ui.screens.LauncherSettingsScreen
import com.pxui.launcher.ui.theme.PXUITheme
import com.pxui.launcher.ui.theme.PixelMotion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Stateful root connecting LauncherViewModel, AppRepository, Today Hub, Notification Badges,
 * DataStore settings, gestures, and Compose UI.
 */
@Composable
fun PixelLauncherRoot(
    viewModel: LauncherViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val iconCache = remember { mutableStateMapOf<AppKey, AppIconAssets>() }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshDefaultLauncherStatus()
    }

    LaunchedEffect(state.installedApps, state.layoutState.dockPins, state.layoutState.homeItems) {
        val priorityKeys = buildSet {
            state.layoutState.dockPins.forEach { add(it.appKey) }
            state.layoutState.homeItems.forEach { item ->
                when (item) {
                    is HomeSlotItem.AppPin -> if (item.page == 0) add(item.appKey)
                    is HomeSlotItem.FolderItem -> if (item.page == 0) addAll(item.appKeys)
                }
            }
        }
        val ordered = state.installedApps.sortedByDescending { it.key in priorityKeys }
        coroutineScope {
            ordered
                .filter { it.key !in iconCache }
                .forEach { app ->
                    launch {
                        viewModel.loadIconAssets(app.key)?.let { assets ->
                            iconCache[app.key] = assets
                        }
                    }
                }
        }
    }

    val requestDefaultLauncher: () -> Unit = {
        val intent = DefaultLauncherHelper.createDefaultLauncherIntent(context)
        runCatching { roleLauncher.launch(intent) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_HOME_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    val handleQuickAction: () -> Unit = {
        when (state.layoutState.prefs.searchQuickAction) {
            SearchQuickAction.LENS -> viewModel.appRepository.openLensOrVisualSearch()
            SearchQuickAction.CAMERA -> viewModel.appRepository.openCamera()
            SearchQuickAction.ASSISTANT -> viewModel.appRepository.openAssistantOrGemini()
            SearchQuickAction.FILES -> viewModel.appRepository.openFiles()
            SearchQuickAction.SETTINGS -> viewModel.openSettings()
            SearchQuickAction.APPS -> viewModel.openDrawer(false)
        }
    }

    val handleSwipeDown: () -> Unit = {
        when (state.layoutState.prefs.swipeDownAction) {
            HomeSwipeDownAction.NOTIFICATION_SHADE -> DeviceStatusHelper.expandNotificationShade(context)
            HomeSwipeDownAction.DRAWER_SEARCH -> viewModel.openDrawer(focusSearch = true)
            HomeSwipeDownAction.OFF -> Unit
        }
    }

    val handleDoubleTap: () -> Unit = {
        when (state.layoutState.prefs.doubleTapAction) {
            HomeDoubleTapAction.QUICK_SEARCH -> viewModel.openDrawer(focusSearch = true)
            HomeDoubleTapAction.APP_DRAWER -> viewModel.openDrawer(focusSearch = false)
            HomeDoubleTapAction.CAMERA -> viewModel.appRepository.openCamera()
            HomeDoubleTapAction.FLASHLIGHT -> viewModel.toggleFlashlight()
            HomeDoubleTapAction.OFF -> Unit
        }
    }

    PixelLauncherContent(
        state = state,
        iconCache = iconCache,
        onOpenDrawer = { focusSearch -> viewModel.openDrawer(focusSearch) },
        onCloseDrawer = { viewModel.closeDrawer() },
        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
        onSearchImeAction = { viewModel.launchTopSearchResult() },
        onWebSearchQuery = { DeviceStatusHelper.openWebSearchQuery(context, it) },
        onPlayStoreQuery = { DeviceStatusHelper.openPlayStoreQuery(context, it) },
        onAppClick = { viewModel.launchApp(it) },
        onAppLongClick = { app, origin, homeItemId, folderId ->
            viewModel.openAppMenu(app, origin, homeItemId, folderId)
        },
        onFolderClick = { viewModel.openFolder(it.id) },
        onRenameFolder = { folderId, title -> viewModel.renameFolder(folderId, title) },
        onRemoveFromFolder = { folderId, appKey -> viewModel.removeAppFromFolder(folderId, appKey) },
        onToggleFolderApp = { folderId, appKey -> viewModel.toggleAppInFolder(folderId, appKey) },
        onCloseFolder = { viewModel.closeFolder() },
        onDismissAppMenu = { viewModel.dismissAppMenu() },
        onShortcutClick = { viewModel.launchShortcut(it) },
        onPinToHome = { viewModel.pinToHome(it) },
        onRemoveFromHome = { viewModel.removeFromHome(it) },
        onMoveHomeItem = { id, delta -> viewModel.moveHomeItem(id, delta) },
        onPinToDock = { viewModel.pinToDock(it) },
        onUnpinFromDock = { viewModel.unpinFromDock(it) },
        onGroupWithPin = { pinId, key -> viewModel.groupWithHomeItem(pinId, key) },
        onAddToFolder = { folderId, key -> viewModel.addAppToFolder(folderId, key) },
        onCreateNewFolder = { title, key -> viewModel.createNewFolderWithApp(title, key) },
        onToggleHidden = { pkg -> viewModel.toggleHiddenPackage(pkg) },
        onUnhideApp = { pkg -> viewModel.unhidePackage(pkg) },
        onAppInfo = {
            viewModel.appRepository.openAppInfo(it)
            viewModel.dismissAppMenu()
        },
        onFreeformLaunch = { viewModel.launchAppFreeform(it) },
        onUninstall = {
            viewModel.appRepository.uninstallApp(it)
            viewModel.dismissAppMenu()
        },
        onEmptyWorkspaceLongPress = { viewModel.openWorkspaceMenu() },
        onEmptyDoubleTap = handleDoubleTap,
        onSwipeDownHome = handleSwipeDown,
        onDismissWorkspaceMenu = { viewModel.dismissWorkspaceMenu() },
        onWallpaperClick = {
            viewModel.appRepository.openWallpaperPicker()
            viewModel.dismissWorkspaceMenu()
        },
        onOpenSettings = { viewModel.openSettings() },
        onCloseSettings = { viewModel.closeSettings() },
        onOpenNotificationAccessSettings = { DeviceStatusHelper.openNotificationAccessSettings(context) },
        onOpenSettingsAction = { action -> DeviceStatusHelper.openSettingsAction(context, action) },
        onToggleFlashlight = { viewModel.toggleFlashlight() },
        onQuickNoteChange = { viewModel.updateQuickNote(it) },
        onResetLayout = { viewModel.resetHomeLayout() },
        onSetDefaultLauncher = requestDefaultLauncher,
        onDismissOnboarding = { viewModel.updatePrefs { it.copy(onboardingDismissed = true) } },
        onUpdatePrefs = { transform -> viewModel.updatePrefs(transform) },
        onDateClick = { viewModel.appRepository.openCalendar() },
        onVoiceSearchClick = { viewModel.appRepository.openVoiceSearch() },
        onQuickActionClick = handleQuickAction,
        onWeatherClick = { viewModel.appRepository.openWebSearch() },
        onClockClick = { viewModel.appRepository.openClockOrAlarms() },
        onMessagesClick = { viewModel.appRepository.openMessages() },
        onBrowserClick = { viewModel.appRepository.openBrowser() },
        onGeminiClick = { viewModel.appRepository.openAssistantOrGemini() },
        onCameraClick = { viewModel.appRepository.openCamera() },
        onGalleryClick = { viewModel.appRepository.openGallery() },
        onFilesClick = { viewModel.appRepository.openFiles() },
        onVideoClick = { viewModel.appRepository.openVideo() },
    )
}

/**
 * Pure Pixel Launcher UI surface supporting live gesture drawer physics, RenderEffect backdrop
 * blur, minus-one Today Hub, notification dots, split context menus, folders, and settings.
 */
@Composable
fun PixelLauncherContent(
    state: LauncherUiState,
    iconCache: Map<AppKey, AppIconAssets>,
    onOpenDrawer: (focusSearch: Boolean) -> Unit,
    onCloseDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchImeAction: () -> Unit,
    onWebSearchQuery: (String) -> Unit,
    onPlayStoreQuery: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp, AppActionOrigin, String?, String?) -> Unit,
    onFolderClick: (HomeSlotItem.FolderItem) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onRemoveFromFolder: (String, AppKey) -> Unit,
    onToggleFolderApp: (String, AppKey) -> Unit,
    onCloseFolder: () -> Unit,
    onDismissAppMenu: () -> Unit,
    onShortcutClick: (AppShortcutItem) -> Unit,
    onPinToHome: (AppKey) -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onMoveHomeItem: (String, Int) -> Unit,
    onPinToDock: (AppKey) -> Unit,
    onUnpinFromDock: (AppKey) -> Unit,
    onGroupWithPin: (String, AppKey) -> Unit,
    onAddToFolder: (String, AppKey) -> Unit,
    onCreateNewFolder: (String, AppKey) -> Unit,
    onToggleHidden: (String) -> Unit,
    onUnhideApp: (String) -> Unit,
    onAppInfo: (String) -> Unit,
    onFreeformLaunch: (InstalledApp) -> Unit,
    onUninstall: (String) -> Unit,
    onEmptyWorkspaceLongPress: () -> Unit,
    onEmptyDoubleTap: () -> Unit,
    onSwipeDownHome: () -> Unit,
    onDismissWorkspaceMenu: () -> Unit,
    onWallpaperClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    onOpenSettingsAction: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onQuickNoteChange: (String) -> Unit,
    onResetLayout: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onDismissOnboarding: () -> Unit,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
    onDateClick: () -> Unit,
    onVoiceSearchClick: () -> Unit,
    onQuickActionClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onClockClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onBrowserClick: () -> Unit,
    onGeminiClick: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onFilesClick: () -> Unit,
    onVideoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val view = LocalView.current
    val isDark = isSystemInDarkTheme()
    val lightOverlayActive = !isDark && (state.isDrawerOpen || state.showSettings)

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = lightOverlayActive
                controller.isAppearanceLightNavigationBars = lightOverlayActive
            }
        }
    }

    // Consume Back cleanly inside launcher layers instead of exiting the home activity.
    BackHandler(enabled = true) {
        when {
            state.showSettings -> onCloseSettings()
            state.activeAppMenu != null -> onDismissAppMenu()
            state.showWorkspaceMenu -> onDismissWorkspaceMenu()
            state.openFolderId != null -> onCloseFolder()
            state.isDrawerOpen -> onCloseDrawer()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = 0.28f),
                        0.28f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.36f),
                    )
                )
            ),
    ) {
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val drawerOffset = remember(heightPx) {
            Animatable(if (state.isDrawerOpen) 0f else heightPx)
        }

        LaunchedEffect(state.isDrawerOpen, heightPx) {
            val target = if (state.isDrawerOpen) 0f else heightPx
            drawerOffset.animateTo(
                targetValue = target,
                animationSpec = PixelMotion.floatSpring,
            )
        }

        val drawerFraction = (1f - (drawerOffset.value / heightPx)).coerceIn(0f, 1f)
        val blurRadiusPx = drawerFraction * 26f

        // Home workspace + dock + docked bottom search pill (blurs cleanly behind App Drawer)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .graphicsLayer {
                    val scale = 1f - (drawerFraction * 0.04f)
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - (drawerFraction * 0.45f)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusPx > 0.5f) {
                        renderEffect = RenderEffect
                            .createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                            .asComposeRenderEffect()
                    }
                }
                .pointerInput(heightPx, state.isDrawerOpen, state.layoutState.prefs.swipeDownAction) {
                    if (!state.isDrawerOpen) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial,
                            )
                            var trackingUp = false
                            var trackingDown = false
                            var totalDx = 0f
                            var totalDy = 0f
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (trackingUp) {
                                        change.consume()
                                        if (totalDy < -(heightPx * 0.08f)) {
                                            onOpenDrawer(false)
                                        } else {
                                            scope.launch {
                                                drawerOffset.animateTo(
                                                    heightPx,
                                                    PixelMotion.floatSpring,
                                                )
                                            }
                                        }
                                    } else if (trackingDown && totalDy > heightPx * 0.09f) {
                                        change.consume()
                                        onSwipeDownHome()
                                    }
                                    break
                                }
                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                if (!trackingUp && !trackingDown) {
                                    if (totalDy < -(touchSlop * 1.4f) && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx) * 1.35f) {
                                        trackingUp = true
                                    } else if (
                                        state.layoutState.prefs.swipeDownAction != HomeSwipeDownAction.OFF &&
                                        totalDy > (touchSlop * 2.5f) &&
                                        kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx) * 1.6f
                                    ) {
                                        trackingDown = true
                                    } else if (kotlin.math.abs(totalDx) > touchSlop && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                                        break
                                    }
                                }
                                if (trackingUp) {
                                    change.consume()
                                    val next = (heightPx + totalDy).coerceIn(0f, heightPx)
                                    scope.launch { drawerOffset.snapTo(next) }
                                }
                            }
                        }
                    }
                },
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            if (!state.isDefaultLauncher && !state.layoutState.prefs.onboardingDismissed) {
                DefaultLauncherBanner(
                    onSetDefaultClick = onSetDefaultLauncher,
                    onDismissClick = onDismissOnboarding,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }

            when (state.layoutState.prefs.homeLayoutStyle) {
                HomeLayoutStyle.PIXEL_11_PRO_GRID -> {
                    HomeScreen(
                        snapshot = state.atAGlance,
                        telemetry = state.telemetry,
                        prefs = state.layoutState.prefs,
                        homeItems = state.layoutState.homeItems,
                        recentApps = state.suggestedApps,
                        appsByKey = state.appsByKey,
                        iconCache = iconCache,
                        badgeCounts = state.badgeCounts,
                        flashlightOn = state.flashlightOn,
                        onQuickNoteChange = onQuickNoteChange,
                        onToggleFlashlight = onToggleFlashlight,
                        onOpenSettingsAction = onOpenSettingsAction,
                        onAppClick = onAppClick,
                        onAppLongClick = { app, pin ->
                            onAppLongClick(app, AppActionOrigin.HOME_PIN, pin.id, null)
                        },
                        onRecentLongClick = { app ->
                            onAppLongClick(app, AppActionOrigin.DRAWER, null, null)
                        },
                        onFolderClick = onFolderClick,
                        onEmptyLongPress = onEmptyWorkspaceLongPress,
                        onEmptyDoubleTap = onEmptyDoubleTap,
                        onDateClick = onDateClick,
                        onStatusClick = onClockClick,
                        onOpenLauncherSettings = onOpenSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
                HomeLayoutStyle.EXPRESSIVE_DASHBOARD -> {
                    HomeWorkspace(
                        snapshot = state.atAGlance,
                        prefs = state.layoutState.prefs,
                        homeItems = state.layoutState.homeItems,
                        appsByKey = state.appsByKey,
                        iconCache = iconCache,
                        onAppClick = onAppClick,
                        onAppLongClick = { app, pin ->
                            onAppLongClick(app, AppActionOrigin.HOME_PIN, pin.id, null)
                        },
                        onFolderClick = onFolderClick,
                        onEmptyLongPress = onEmptyWorkspaceLongPress,
                        onWeatherClick = onWeatherClick,
                        onClockClick = onClockClick,
                        onSearchClick = { onOpenDrawer(true) },
                        onVoiceClick = onVoiceSearchClick,
                        onOpenDrawerClick = { onOpenDrawer(false) },
                        onMessagesClick = onMessagesClick,
                        onBrowserClick = onBrowserClick,
                        onSettingsClick = onOpenSettings,
                        onGeminiClick = onGeminiClick,
                        onCameraClick = onCameraClick,
                        onGalleryClick = onGalleryClick,
                        onFilesClick = onFilesClick,
                        onVideoClick = onVideoClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
            }

            if (state.layoutState.prefs.showDock) {
                Pixel11aDockRow(
                    dockPins = state.layoutState.dockPins,
                    appsByKey = state.appsByKey,
                    iconCache = iconCache,
                    themedIcons = state.layoutState.prefs.themedIcons,
                    iconShape = state.layoutState.prefs.iconShape,
                    iconSize = state.layoutState.prefs.iconSize.homeDp.dp,
                    badgeCounts = state.badgeCounts,
                    enableNotificationDots = state.layoutState.prefs.enableNotificationDots,
                    onAppClick = onAppClick,
                    onAppLongClick = { app ->
                        onAppLongClick(app, AppActionOrigin.DOCK_PIN, null, null)
                    },
                )
            }

            if (state.layoutState.prefs.homeLayoutStyle == HomeLayoutStyle.PIXEL_11_PRO_GRID) {
                DockedBottomSearchPill(
                    quickAction = state.layoutState.prefs.searchQuickAction,
                    onSearchClick = { onOpenDrawer(true) },
                    onVoiceClick = onVoiceSearchClick,
                    onQuickActionClick = onQuickActionClick,
                )
            }
        }

        // Swipe-up translucent App Drawer overlay
        if (state.isDrawerOpen || drawerOffset.value < heightPx - 1f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, drawerOffset.value.roundToInt()) },
            ) {
                AppDrawerSheet(
                    query = state.drawerSearchQuery,
                    focusSearchOnOpen = state.focusSearchOnDrawerOpen,
                    suggestedApps = state.suggestedApps,
                    sections = state.drawerSections,
                    filteredApps = state.filteredDrawerApps,
                    allVisibleApps = state.visibleDrawerApps,
                    recentPackages = state.layoutState.recentPackages,
                    iconCache = iconCache,
                    badgeCounts = state.badgeCounts,
                    enableNotificationDots = state.layoutState.prefs.enableNotificationDots,
                    themedIcons = state.layoutState.prefs.themedIcons,
                    columns = state.layoutState.prefs.gridColumns,
                    iconShape = state.layoutState.prefs.iconShape,
                    iconSize = state.layoutState.prefs.iconSize,
                    onQueryChange = onSearchQueryChange,
                    onImeSearch = onSearchImeAction,
                    onWebSearchQuery = onWebSearchQuery,
                    onPlayStoreQuery = onPlayStoreQuery,
                    onAppClick = onAppClick,
                    onAppLongClick = { app ->
                        onAppLongClick(app, AppActionOrigin.DRAWER, null, null)
                    },
                    onCloseClick = onCloseDrawer,
                )
            }
        }

        // Folder popup card (labels stay visible inside folders even when home labels are hidden)
        val openFolder = state.activeFolder
        if (openFolder != null) {
            FolderPopupDialog(
                folder = openFolder,
                allApps = state.installedApps,
                appsByKey = state.appsByKey,
                iconCache = iconCache,
                themedIcons = state.layoutState.prefs.themedIcons,
                iconShape = state.layoutState.prefs.iconShape,
                onRename = { newTitle -> onRenameFolder(openFolder.id, newTitle) },
                onAppClick = onAppClick,
                onAppLongClick = { app ->
                    onAppLongClick(app, AppActionOrigin.FOLDER_ITEM, null, openFolder.id)
                },
                onRemoveApp = { appKey -> onRemoveFromFolder(openFolder.id, appKey) },
                onToggleApp = { appKey -> onToggleFolderApp(openFolder.id, appKey) },
                onDismiss = onCloseFolder,
            )
        }

        // Split long-press context menu (Shortcuts card + Actions card)
        val activeTarget = state.activeAppMenu
        if (activeTarget != null) {
            val isPinnedOnHome = state.layoutState.homeItems.any { item ->
                when (item) {
                    is HomeSlotItem.AppPin -> item.appKey == activeTarget.app.key
                    is HomeSlotItem.FolderItem -> activeTarget.app.key in item.appKeys
                }
            }
            val isPinnedInDock = state.layoutState.dockPins.any { it.appKey == activeTarget.app.key }
            val isHidden = activeTarget.app.packageName in state.layoutState.prefs.hiddenPackages
            val otherPins = state.layoutState.homeItems
                .filterIsInstance<HomeSlotItem.AppPin>()
                .filter { it.appKey != activeTarget.app.key }
                .mapNotNull { pin ->
                    val label = state.appsByKey[pin.appKey]?.label ?: return@mapNotNull null
                    pin to label
                }

            AppContextMenu(
                target = activeTarget,
                iconAssets = iconCache[activeTarget.app.key],
                themedIcons = state.layoutState.prefs.themedIcons,
                iconShape = state.layoutState.prefs.iconShape,
                isPinnedOnHome = isPinnedOnHome,
                isPinnedInDock = isPinnedInDock,
                isHidden = isHidden,
                freeformSupported = state.freeformSupported,
                otherHomePins = otherPins,
                availableFolders = state.availableFolders,
                onShortcutClick = onShortcutClick,
                onPinToHome = { onPinToHome(activeTarget.app.key) },
                onRemoveFromHome = { itemId -> onRemoveFromHome(itemId) },
                onMoveHomeItem = onMoveHomeItem,
                onRemoveFromFolder = { folderId -> onRemoveFromFolder(folderId, activeTarget.app.key) },
                onPinToDock = { onPinToDock(activeTarget.app.key) },
                onUnpinFromDock = { onUnpinFromDock(activeTarget.app.key) },
                onGroupWithPin = { pinId -> onGroupWithPin(pinId, activeTarget.app.key) },
                onAddToFolder = { folderId -> onAddToFolder(folderId, activeTarget.app.key) },
                onCreateNewFolder = { title -> onCreateNewFolder(title, activeTarget.app.key) },
                onToggleHidden = { onToggleHidden(activeTarget.app.packageName) },
                onAppInfo = { onAppInfo(activeTarget.app.packageName) },
                onFreeformLaunch = { onFreeformLaunch(activeTarget.app) },
                onUninstall = { onUninstall(activeTarget.app.packageName) },
                onDismiss = onDismissAppMenu,
            )
        }

        // Empty-space workspace menu sheet
        if (state.showWorkspaceMenu) {
            WorkspaceOptionsSheet(
                onWallpaperClick = onWallpaperClick,
                onHomeSettingsClick = onOpenSettings,
                onResetLayoutClick = onResetLayout,
                onDismiss = onDismissWorkspaceMenu,
            )
        }

        // DataStore-backed Launcher Settings screen
        AnimatedVisibility(
            visible = state.showSettings,
            enter = fadeIn(animationSpec = PixelMotion.floatSpring) +
                slideInVertically(animationSpec = PixelMotion.springSpec()) { it / 6 },
            exit = fadeOut(animationSpec = PixelMotion.floatSpring) +
                slideOutVertically(animationSpec = PixelMotion.springSpec()) { it / 6 },
        ) {
            LauncherSettingsScreen(
                prefs = state.layoutState.prefs,
                isDefaultLauncher = state.isDefaultLauncher,
                notificationAccessGranted = state.notificationAccessGranted,
                hiddenApps = state.hiddenApps,
                onBackClick = onCloseSettings,
                onUpdatePrefs = onUpdatePrefs,
                onUnhideApp = onUnhideApp,
                onOpenNotificationAccessSettings = onOpenNotificationAccessSettings,
                onOpenWallpaperPicker = onWallpaperClick,
                onOpenDefaultLauncherSettings = onSetDefaultLauncher,
                onResetLayout = onResetLayout,
            )
        }
    }
}

private fun previewSampleState(
    themedIcons: Boolean = true,
    drawerOpen: Boolean = false,
    showSettings: Boolean = false,
): LauncherUiState {
    val apps = listOf(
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
        InstalledApp("com.google.android.apps.docs", "NewMainProxyActivity", "Drive"),
        InstalledApp("com.google.android.keep", "BrowseActivity", "Keep Notes"),
        InstalledApp("com.android.settings", "Settings", "Settings"),
    )
    val layout = LauncherStateReducer.seedDefaults(
        installedApps = apps,
        existingPrefs = LauncherPrefs(themedIcons = themedIcons),
    )
    return LauncherUiState(
        installedApps = apps,
        layoutState = layout,
        atAGlance = AtAGlanceSnapshot(
            dateLine = "Sat, Dec 26",
            statusLine = "Charging · 88%",
            hourLine = "01",
            minuteLine = "20",
            alarmCaption = "Mon 2:15 AM",
            tempLabel = "68°",
            feelsLikeLabel = "Feels like 66°",
            rangeLabel = "Charging · 88%",
            isCharging = true,
        ),
        badgeCounts = mapOf("com.google.android.apps.messaging" to 3, "com.google.android.gm" to 1),
        isDefaultLauncher = true,
        isDrawerOpen = drawerOpen,
        showSettings = showSettings,
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Pixel 11 Pro Light")
@Composable
fun HomeScreenLightPreview() {
    PXUITheme(darkTheme = false, dynamicColor = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF0F172A))
                    )
                ),
        ) {
            PreviewLauncherShell(previewSampleState(themedIcons = true))
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "App Drawer")
@Composable
fun AppDrawerPreview() {
    PXUITheme(darkTheme = false, dynamicColor = false) {
        PreviewLauncherShell(previewSampleState(drawerOpen = true))
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Launcher Settings")
@Composable
fun HomeSettingsPreview() {
    PXUITheme(darkTheme = false, dynamicColor = false) {
        PreviewLauncherShell(previewSampleState(showSettings = true))
    }
}

@Composable
private fun PreviewLauncherShell(state: LauncherUiState) {
    PixelLauncherContent(
        state = state,
        iconCache = emptyMap(),
        onOpenDrawer = {},
        onCloseDrawer = {},
        onSearchQueryChange = {},
        onSearchImeAction = {},
        onWebSearchQuery = {},
        onPlayStoreQuery = {},
        onAppClick = {},
        onAppLongClick = { _, _, _, _ -> },
        onFolderClick = {},
        onRenameFolder = { _, _ -> },
        onRemoveFromFolder = { _, _ -> },
        onToggleFolderApp = { _, _ -> },
        onCloseFolder = {},
        onDismissAppMenu = {},
        onShortcutClick = {},
        onPinToHome = {},
        onRemoveFromHome = {},
        onMoveHomeItem = { _, _ -> },
        onPinToDock = {},
        onUnpinFromDock = {},
        onGroupWithPin = { _, _ -> },
        onAddToFolder = { _, _ -> },
        onCreateNewFolder = { _, _ -> },
        onToggleHidden = {},
        onUnhideApp = {},
        onAppInfo = {},
        onFreeformLaunch = {},
        onUninstall = {},
        onEmptyWorkspaceLongPress = {},
        onEmptyDoubleTap = {},
        onSwipeDownHome = {},
        onDismissWorkspaceMenu = {},
        onWallpaperClick = {},
        onOpenSettings = {},
        onCloseSettings = {},
        onOpenNotificationAccessSettings = {},
        onOpenSettingsAction = {},
        onToggleFlashlight = {},
        onQuickNoteChange = {},
        onResetLayout = {},
        onSetDefaultLauncher = {},
        onDismissOnboarding = {},
        onUpdatePrefs = {},
        onDateClick = {},
        onVoiceSearchClick = {},
        onQuickActionClick = {},
        onWeatherClick = {},
        onClockClick = {},
        onMessagesClick = {},
        onBrowserClick = {},
        onGeminiClick = {},
        onCameraClick = {},
        onGalleryClick = {},
        onFilesClick = {},
        onVideoClick = {},
    )
}
