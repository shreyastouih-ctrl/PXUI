package com.pxui.launcher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AtAGlanceSnapshot
import com.pxui.launcher.data.DeviceTelemetrySnapshot
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.ui.components.AtAGlanceHeader
import com.pxui.launcher.ui.components.PixelAppTile
import com.pxui.launcher.ui.components.PixelIconDisc
import com.pxui.launcher.ui.theme.pixelPressScale
import kotlin.math.abs

/**
 * Pixel 11 Pro / Android 17 primary home screen with:
 * - Optional swipe-right minus-one (-1) Today Hub
 * - Minimal top At a Glance header (day/date + weather/status pill)
 * - Customizable 5-column (or 4-column) app grid with pinned favorites & circular blurred folders
 * - Live notification dot badges, icon size scaling, double-tap gesture, and smooth page parallax
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    snapshot: AtAGlanceSnapshot,
    telemetry: DeviceTelemetrySnapshot,
    prefs: LauncherPrefs,
    homeItems: List<HomeSlotItem>,
    recentApps: List<InstalledApp>,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    badgeCounts: Map<String, Int>,
    flashlightOn: Boolean,
    onQuickNoteChange: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenSettingsAction: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp, HomeSlotItem.AppPin) -> Unit,
    onRecentLongClick: (InstalledApp) -> Unit,
    onFolderClick: (HomeSlotItem.FolderItem) -> Unit,
    onEmptyLongPress: () -> Unit,
    onEmptyDoubleTap: () -> Unit,
    onDateClick: () -> Unit,
    onStatusClick: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridCols = prefs.gridColumns.coerceIn(4, 5)
    val workspacePageCount = remember(homeItems) {
        ((homeItems.maxOfOrNull { it.page } ?: 0) + 1).coerceAtLeast(1)
    }
    val hasHub = prefs.showTodayHub
    val totalPages = workspacePageCount + if (hasHub) 1 else 0
    val initialPage = if (hasHub) 1 else 0
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { totalPages })
    val haptic = LocalHapticFeedback.current
    val resolvedIconSize = (prefs.iconSize.homeDp - if (gridCols == 5) 2 else 0).coerceAtLeast(42).dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onDoubleClick = onEmptyDoubleTap,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onEmptyLongPress()
                },
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { pagerIndex ->
            val pageOffset = ((pagerState.currentPage - pagerIndex) + pagerState.currentPageOffsetFraction)
            val parallaxModifier = Modifier.graphicsLayer {
                val clamped = abs(pageOffset).coerceIn(0f, 1f)
                val scale = 1f - (clamped * 0.04f)
                scaleX = scale
                scaleY = scale
                alpha = 1f - (clamped * 0.25f)
            }

            if (hasHub && pagerIndex == 0) {
                Box(modifier = Modifier.fillMaxSize().then(parallaxModifier)) {
                    TodayHubScreen(
                        snapshot = snapshot,
                        telemetry = telemetry,
                        clock24Hour = prefs.clock24Hour,
                        recentApps = recentApps,
                        iconCache = iconCache,
                        badgeCounts = badgeCounts,
                        enableNotificationDots = prefs.enableNotificationDots,
                        themedIcons = prefs.themedIcons,
                        iconShape = prefs.iconShape,
                        flashlightOn = flashlightOn,
                        quickNote = prefs.quickNote,
                        onQuickNoteChange = onQuickNoteChange,
                        onToggleFlashlight = onToggleFlashlight,
                        onOpenSettingsAction = onOpenSettingsAction,
                        onAppClick = onAppClick,
                        onAppLongClick = onRecentLongClick,
                        onDateClick = onDateClick,
                        onClockClick = onStatusClick,
                        onOpenLauncherSettings = onOpenLauncherSettings,
                    )
                }
            } else {
                val page = if (hasHub) pagerIndex - 1 else pagerIndex
                val pageItems = remember(homeItems, page) {
                    homeItems
                        .filter { it.page == page }
                        .associateBy { it.row to it.col }
                }
                val startRow = if (page == 0 && prefs.showAtAGlance) 1 else 0

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(parallaxModifier)
                        .padding(horizontal = 12.dp),
                ) {
                    if (page == 0 && prefs.showAtAGlance) {
                        AtAGlanceHeader(
                            snapshot = snapshot,
                            locationLabel = prefs.locationLabel,
                            onDateClick = onDateClick,
                            onStatusClick = onStatusClick,
                            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp),
                        )
                    }

                    val mappedItems = remember(pageItems, page, prefs.showAtAGlance, gridCols, homeItems) {
                        if (page == 0 && prefs.showAtAGlance) {
                            val remapped = linkedMapOf<Pair<Int, Int>, HomeSlotItem>()
                            homeItems.filter { it.page == 0 }.forEach { item ->
                                val targetRow = if (item.row == 0 || item.row == 1) 3 else item.row
                                var r = targetRow.coerceIn(startRow, LauncherLayoutState.GRID_ROWS - 1)
                                var c = item.col.coerceIn(0, gridCols - 1)
                                while ((r to c) in remapped && r >= startRow) {
                                    c++
                                    if (c >= gridCols) {
                                        c = 0
                                        r--
                                    }
                                }
                                if ((r to c) !in remapped && r in startRow until LauncherLayoutState.GRID_ROWS) {
                                    remapped[r to c] = item
                                }
                            }
                            remapped
                        } else {
                            pageItems
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        for (row in startRow until LauncherLayoutState.GRID_ROWS) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (col in 0 until gridCols) {
                                    val slotItem = mappedItems[row to col]
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        when (slotItem) {
                                            is HomeSlotItem.AppPin -> {
                                                val app = appsByKey[slotItem.appKey]
                                                if (app != null) {
                                                    val badge = if (prefs.enableNotificationDots) {
                                                        badgeCounts[app.packageName] ?: 0
                                                    } else 0
                                                    PixelAppTile(
                                                        app = app,
                                                        iconAssets = iconCache[app.key],
                                                        themed = prefs.themedIcons,
                                                        showLabel = prefs.showHomeLabels,
                                                        onWallpaper = true,
                                                        useSquirclePlate = prefs.themedIcons,
                                                        iconShape = prefs.iconShape,
                                                        iconSize = resolvedIconSize,
                                                        badgeCount = badge,
                                                        onClick = { onAppClick(app) },
                                                        onLongClick = { onAppLongClick(app, slotItem) },
                                                    )
                                                }
                                            }
                                            is HomeSlotItem.FolderItem -> {
                                                val folderBadge = if (prefs.enableNotificationDots) {
                                                    slotItem.appKeys.sumOf { badgeCounts[it.packageName] ?: 0 }
                                                } else 0
                                                CircularBlurredFolderTile(
                                                    folder = slotItem,
                                                    appsByKey = appsByKey,
                                                    iconCache = iconCache,
                                                    themed = prefs.themedIcons,
                                                    showLabel = prefs.showHomeLabels,
                                                    iconShape = prefs.iconShape,
                                                    folderSize = resolvedIconSize,
                                                    badgeCount = folderBadge,
                                                    onClick = { onFolderClick(slotItem) },
                                                )
                                            }
                                            null -> Spacer(modifier = Modifier.size(resolvedIconSize))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (totalPages > 1) {
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(totalPages) { idx ->
                    val selected = pagerState.currentPage == idx
                    val isHubDot = hasHub && idx == 0
                    Box(
                        modifier = Modifier
                            .size(
                                width = if (selected) 14.dp else 5.dp,
                                height = 5.dp,
                            )
                            .clip(CircleShape)
                            .background(
                                when {
                                    selected -> Color.White
                                    isHubDot -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                    else -> Color.White.copy(alpha = 0.42f)
                                },
                            ),
                    )
                }
            }
        }
    }
}

/**
 * Circular translucent blurred-style folder tile for the Pixel 11 Pro home screen.
 */
@Composable
fun CircularBlurredFolderTile(
    folder: HomeSlotItem.FolderItem,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themed: Boolean,
    showLabel: Boolean,
    iconShape: LauncherIconShape,
    folderSize: Dp = 52.dp,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val previewApps = remember(folder.appKeys, appsByKey) {
        folder.appKeys.mapNotNull { appsByKey[it] }.take(4)
    }
    val miniSize = (folderSize.value * 0.31f).dp

    Column(
        modifier = modifier
            .pixelPressScale(interactionSource, pressedScale = 0.90f)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Surface(
                modifier = Modifier
                    .size(folderSize)
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.36f),
                                Color.White.copy(alpha = 0.12f),
                            ),
                        ),
                        shape = CircleShape,
                    ),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f),
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    for (rowIdx in 0..1) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                        ) {
                            for (colIdx in 0..1) {
                                val app = previewApps.getOrNull(rowIdx * 2 + colIdx)
                                if (app != null) {
                                    PixelIconDisc(
                                        label = app.label,
                                        packageName = app.packageName,
                                        iconAssets = iconCache[app.key],
                                        themed = themed,
                                        iconShape = iconShape,
                                        size = miniSize,
                                    )
                                } else {
                                    Spacer(modifier = Modifier.size(miniSize))
                                }
                            }
                        }
                    }
                }
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 1.dp, y = (-1).dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.62f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 5f,
                    ),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
