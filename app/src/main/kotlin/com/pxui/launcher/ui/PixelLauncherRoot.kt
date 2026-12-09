package com.pxui.launcher.ui

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import com.pxui.launcher.data.LauncherStateReducer
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.ui.components.AppActionPopup
import com.pxui.launcher.ui.components.AppDrawerSheet
import com.pxui.launcher.ui.components.DefaultLauncherBanner
import com.pxui.launcher.ui.components.FolderPopupDialog
import com.pxui.launcher.ui.components.HomeSettingsScreen
import com.pxui.launcher.ui.components.HomeWorkspace
import com.pxui.launcher.ui.components.Pixel11aDockRow
import com.pxui.launcher.ui.components.WorkspaceOptionsSheet
import com.pxui.launcher.ui.theme.PXUITheme
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Stateful root connecting LauncherViewModel, system intents, and Compose UI.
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
                    Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    PixelLauncherContent(
        state = state,
        iconCache = iconCache,
        onOpenDrawer = { focusSearch -> viewModel.openDrawer(focusSearch) },
        onCloseDrawer = { viewModel.closeDrawer() },
        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
        onSearchImeAction = { viewModel.launchTopSearchResult() },
        onAppClick = { viewModel.launchApp(it) },
        onAppLongClick = { app, origin, homeItemId, folderId ->
            viewModel.openAppMenu(app, origin, homeItemId, folderId)
        },
        onFolderClick = { viewModel.openFolder(it.id) },
        onRenameFolder = { folderId, title -> viewModel.renameFolder(folderId, title) },
        onRemoveFromFolder = { folderId, appKey -> viewModel.removeAppFromFolder(folderId, appKey) },
        onCloseFolder = { viewModel.closeFolder() },
        onDismissAppMenu = { viewModel.dismissAppMenu() },
        onShortcutClick = { viewModel.launchShortcut(it) },
        onPinToHome = { viewModel.pinToHome(it) },
        onRemoveFromHome = { viewModel.removeFromHome(it) },
        onPinToDock = { viewModel.pinToDock(it) },
        onUnpinFromDock = { viewModel.unpinFromDock(it) },
        onGroupWithPin = { pinId, key -> viewModel.groupWithHomeItem(pinId, key) },
        onAddToFolder = { folderId, key -> viewModel.addAppToFolder(folderId, key) },
        onAppInfo = {
            viewModel.appsRepository.openAppInfo(it)
            viewModel.dismissAppMenu()
        },
        onUninstall = {
            viewModel.appsRepository.uninstallApp(it)
            viewModel.dismissAppMenu()
        },
        onEmptyWorkspaceLongPress = { viewModel.openWorkspaceMenu() },
        onDismissWorkspaceMenu = { viewModel.dismissWorkspaceMenu() },
        onWallpaperClick = {
            viewModel.appsRepository.openWallpaperPicker()
            viewModel.dismissWorkspaceMenu()
        },
        onOpenSettings = { viewModel.openSettings() },
        onCloseSettings = { viewModel.closeSettings() },
        onResetLayout = { viewModel.resetHomeLayout() },
        onSetDefaultLauncher = requestDefaultLauncher,
        onDismissOnboarding = { viewModel.updatePrefs { it.copy(onboardingDismissed = true) } },
        onToggleThemedIcons = { enabled ->
            viewModel.updatePrefs { it.copy(themedIcons = enabled) }
        },
        onToggleWarmPalette = { enabled ->
            viewModel.updatePrefs { it.copy(useWarmExpressivePalette = enabled) }
        },
        onToggleAtAGlance = { enabled ->
            viewModel.updatePrefs { it.copy(showAtAGlance = enabled) }
        },
        onToggleAutoKeyboard = { enabled ->
            viewModel.updatePrefs { it.copy(autoOpenKeyboardInDrawer = enabled) }
        },
        onVoiceSearchClick = { viewModel.appsRepository.openVoiceSearch() },
        onWeatherClick = { viewModel.appsRepository.openWebSearch() },
        onClockClick = { viewModel.appsRepository.openClockOrAlarms() },
        onMessagesClick = { viewModel.appsRepository.openMessages() },
        onBrowserClick = { viewModel.appsRepository.openBrowser() },
        onSystemSettingsClick = { viewModel.appsRepository.openSystemSettings() },
        onGeminiClick = { viewModel.appsRepository.openAssistantOrGemini() },
        onCameraClick = { viewModel.appsRepository.openCamera() },
        onGalleryClick = { viewModel.appsRepository.openGallery() },
        onFilesClick = { viewModel.appsRepository.openFiles() },
        onVideoClick = { viewModel.appsRepository.openVideo() },
    )
}

/**
 * Pure Pixel Launcher UI surface supporting live gesture drawer physics, overlays, and previews.
 */
@Composable
fun PixelLauncherContent(
    state: LauncherUiState,
    iconCache: Map<AppKey, AppIconAssets>,
    onOpenDrawer: (focusSearch: Boolean) -> Unit,
    onCloseDrawer: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSearchImeAction: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp, AppActionOrigin, String?, String?) -> Unit,
    onFolderClick: (HomeSlotItem.FolderItem) -> Unit,
    onRenameFolder: (String, String) -> Unit,
    onRemoveFromFolder: (String, AppKey) -> Unit,
    onCloseFolder: () -> Unit,
    onDismissAppMenu: () -> Unit,
    onShortcutClick: (com.pxui.launcher.model.AppShortcutItem) -> Unit,
    onPinToHome: (AppKey) -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onPinToDock: (AppKey) -> Unit,
    onUnpinFromDock: (AppKey) -> Unit,
    onGroupWithPin: (String, AppKey) -> Unit,
    onAddToFolder: (String, AppKey) -> Unit,
    onAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onEmptyWorkspaceLongPress: () -> Unit,
    onDismissWorkspaceMenu: () -> Unit,
    onWallpaperClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onResetLayout: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onDismissOnboarding: () -> Unit,
    onToggleThemedIcons: (Boolean) -> Unit,
    onToggleWarmPalette: (Boolean) -> Unit,
    onToggleAtAGlance: (Boolean) -> Unit,
    onToggleAutoKeyboard: (Boolean) -> Unit,
    onVoiceSearchClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onClockClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onBrowserClick: () -> Unit,
    onSystemSettingsClick: () -> Unit,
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
                        1.0f to Color.Black.copy(alpha = 0.34f),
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
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        val drawerFraction = (1f - (drawerOffset.value / heightPx)).coerceIn(0f, 1f)

        // Home workspace + dock + bottom search pill
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .graphicsLayer {
                    val scale = 1f - (drawerFraction * 0.04f)
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - (drawerFraction * 0.65f)
                }
                .pointerInput(heightPx, state.isDrawerOpen) {
                    if (!state.isDrawerOpen) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial,
                            )
                            var trackingVertical = false
                            var totalDx = 0f
                            var totalDy = 0f
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (trackingVertical) {
                                        change.consume()
                                        if (totalDy < -(heightPx * 0.08f)) {
                                            onOpenDrawer(false)
                                        } else {
                                            scope.launch {
                                                drawerOffset.animateTo(
                                                    heightPx,
                                                    spring(stiffness = Spring.StiffnessMediumLow),
                                                )
                                            }
                                        }
                                    }
                                    break
                                }
                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                if (!trackingVertical) {
                                    if (totalDy < -touchSlop && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx) * 1.15f) {
                                        trackingVertical = true
                                    } else if (kotlin.math.abs(totalDx) > touchSlop && kotlin.math.abs(totalDx) > kotlin.math.abs(totalDy)) {
                                        break
                                    }
                                }
                                if (trackingVertical) {
                                    change.consume()
                                    val next = (heightPx + totalDy).coerceIn(0f, heightPx)
                                    scope.launch { drawerOffset.snapTo(next) }
                                }
                            }
                        }
                    }
                },
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            if (!state.isDefaultLauncher && !state.layoutState.prefs.onboardingDismissed) {
                DefaultLauncherBanner(
                    onSetDefaultClick = onSetDefaultLauncher,
                    onDismissClick = onDismissOnboarding,
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            HomeWorkspace(
                snapshot = state.atAGlance,
                showAtAGlance = state.layoutState.prefs.showAtAGlance,
                homeItems = state.layoutState.homeItems,
                appsByKey = state.appsByKey,
                iconCache = iconCache,
                themedIcons = state.layoutState.prefs.themedIcons,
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
                onSettingsClick = onSystemSettingsClick,
                onGeminiClick = onGeminiClick,
                onCameraClick = onCameraClick,
                onGalleryClick = onGalleryClick,
                onFilesClick = onFilesClick,
                onVideoClick = onVideoClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

            Pixel11aDockRow(
                dockPins = state.layoutState.dockPins,
                appsByKey = state.appsByKey,
                iconCache = iconCache,
                themedIcons = state.layoutState.prefs.themedIcons,
                onAppClick = onAppClick,
                onAppLongClick = { app ->
                    onAppLongClick(app, AppActionOrigin.DOCK_PIN, null, null)
                },
            )
        }

        // Swipe-up App Drawer overlay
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
                    iconCache = iconCache,
                    themedIcons = state.layoutState.prefs.themedIcons,
                    onQueryChange = onSearchQueryChange,
                    onImeSearch = onSearchImeAction,
                    onAppClick = onAppClick,
                    onAppLongClick = { app ->
                        onAppLongClick(app, AppActionOrigin.DRAWER, null, null)
                    },
                    onCloseClick = onCloseDrawer,
                )
            }
        }

        // Folder popup card
        val openFolder = state.activeFolder
        if (openFolder != null) {
            FolderPopupDialog(
                folder = openFolder,
                appsByKey = state.appsByKey,
                iconCache = iconCache,
                themedIcons = state.layoutState.prefs.themedIcons,
                onRename = { newTitle -> onRenameFolder(openFolder.id, newTitle) },
                onAppClick = onAppClick,
                onAppLongClick = { app ->
                    onAppLongClick(app, AppActionOrigin.FOLDER_ITEM, null, openFolder.id)
                },
                onRemoveApp = { appKey -> onRemoveFromFolder(openFolder.id, appKey) },
                onDismiss = onCloseFolder,
            )
        }

        // Long-press app action menu
        val activeTarget = state.activeAppMenu
        if (activeTarget != null) {
            val isPinnedOnHome = state.layoutState.homeItems.any { item ->
                when (item) {
                    is HomeSlotItem.AppPin -> item.appKey == activeTarget.app.key
                    is HomeSlotItem.FolderItem -> activeTarget.app.key in item.appKeys
                }
            }
            val isPinnedInDock = state.layoutState.dockPins.any { it.appKey == activeTarget.app.key }
            val otherPins = state.layoutState.homeItems
                .filterIsInstance<HomeSlotItem.AppPin>()
                .filter { it.appKey != activeTarget.app.key }
                .mapNotNull { pin ->
                    val label = state.appsByKey[pin.appKey]?.label ?: return@mapNotNull null
                    pin to label
                }

            AppActionPopup(
                target = activeTarget,
                iconAssets = iconCache[activeTarget.app.key],
                themedIcons = state.layoutState.prefs.themedIcons,
                isPinnedOnHome = isPinnedOnHome,
                isPinnedInDock = isPinnedInDock,
                otherHomePins = otherPins,
                availableFolders = state.availableFolders,
                onShortcutClick = onShortcutClick,
                onPinToHome = { onPinToHome(activeTarget.app.key) },
                onRemoveFromHome = { itemId -> onRemoveFromHome(itemId) },
                onRemoveFromFolder = { folderId -> onRemoveFromFolder(folderId, activeTarget.app.key) },
                onPinToDock = { onPinToDock(activeTarget.app.key) },
                onUnpinFromDock = { onUnpinFromDock(activeTarget.app.key) },
                onGroupWithPin = { pinId -> onGroupWithPin(pinId, activeTarget.app.key) },
                onAddToFolder = { folderId -> onAddToFolder(folderId, activeTarget.app.key) },
                onAppInfo = { onAppInfo(activeTarget.app.packageName) },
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

        // Home settings screen
        AnimatedVisibility(
            visible = state.showSettings,
            enter = fadeIn() + slideInVertically { it / 6 },
            exit = fadeOut() + slideOutVertically { it / 6 },
        ) {
            HomeSettingsScreen(
                prefs = state.layoutState.prefs,
                isDefaultLauncher = state.isDefaultLauncher,
                onToggleThemedIcons = onToggleThemedIcons,
                onToggleWarmPalette = onToggleWarmPalette,
                onToggleAtAGlance = onToggleAtAGlance,
                onToggleAutoKeyboard = onToggleAutoKeyboard,
                onSetDefaultLauncher = onSetDefaultLauncher,
                onOpenWallpaper = onWallpaperClick,
                onResetLayout = onResetLayout,
                onBack = onCloseSettings,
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
            dateLine = "Sat, May 30",
            statusLine = "Charging · 88%",
            hourLine = "01",
            minuteLine = "20",
            alarmCaption = "Mon 2:15 AM",
            tempLabel = "61°",
            feelsLikeLabel = "Feels like 57°",
            rangeLabel = "62° · 51°",
            isCharging = true,
        ),
        isDefaultLauncher = true,
        isDrawerOpen = drawerOpen,
        showSettings = showSettings,
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Pixel 11a Light")
@Composable
fun HomeScreenLightPreview() {
    PXUITheme(darkTheme = false, dynamicColor = false, useWarmExpressivePalette = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A100D), Color(0xFFB3572A), Color(0xFF281510))
                    )
                ),
        ) {
            PreviewLauncherShell(previewSampleState(themedIcons = true))
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Pixel 11a Dark")
@Composable
fun HomeScreenDarkThemedIconsPreview() {
    PXUITheme(darkTheme = true, dynamicColor = false, useWarmExpressivePalette = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF15202E), Color(0xFF243B55), Color(0xFF0E1621))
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

@Preview(showBackground = true, widthDp = 412, heightDp = 915, name = "Home Settings")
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
        onAppClick = {},
        onAppLongClick = { _, _, _, _ -> },
        onFolderClick = {},
        onRenameFolder = { _, _ -> },
        onRemoveFromFolder = { _, _ -> },
        onCloseFolder = {},
        onDismissAppMenu = {},
        onShortcutClick = {},
        onPinToHome = {},
        onRemoveFromHome = {},
        onPinToDock = {},
        onUnpinFromDock = {},
        onGroupWithPin = { _, _ -> },
        onAddToFolder = { _, _ -> },
        onAppInfo = {},
        onUninstall = {},
        onEmptyWorkspaceLongPress = {},
        onDismissWorkspaceMenu = {},
        onWallpaperClick = {},
        onOpenSettings = {},
        onCloseSettings = {},
        onResetLayout = {},
        onSetDefaultLauncher = {},
        onDismissOnboarding = {},
        onToggleThemedIcons = {},
        onToggleWarmPalette = {},
        onToggleAtAGlance = {},
        onToggleAutoKeyboard = {},
        onVoiceSearchClick = {},
        onWeatherClick = {},
        onClockClick = {},
        onMessagesClick = {},
        onBrowserClick = {},
        onSystemSettingsClick = {},
        onGeminiClick = {},
        onCameraClick = {},
        onGalleryClick = {},
        onFilesClick = {},
        onVideoClick = {},
    )
}
