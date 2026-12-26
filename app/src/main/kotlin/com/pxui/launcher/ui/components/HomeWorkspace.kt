package com.pxui.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AtAGlanceSnapshot
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.ui.theme.LocalPixel11aColors

/**
 * Multi-page Pixel home workspace (4x5 grid) with At a Glance, folders, and page dots.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeWorkspace(
    snapshot: AtAGlanceSnapshot,
    prefs: LauncherPrefs,
    homeItems: List<HomeSlotItem>,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp, HomeSlotItem.AppPin) -> Unit,
    onFolderClick: (HomeSlotItem.FolderItem) -> Unit,
    onEmptyLongPress: () -> Unit,
    onWeatherClick: () -> Unit,
    onClockClick: () -> Unit,
    onSearchClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onOpenDrawerClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onBrowserClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onGeminiClick: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onFilesClick: () -> Unit,
    onVideoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageCount = remember(homeItems) {
        ((homeItems.maxOfOrNull { it.page } ?: 0) + 1).coerceAtLeast(1)
    }
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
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
        ) { page ->
            if (page == 0) {
                val page0Folders = remember(homeItems) {
                    homeItems.filterIsInstance<HomeSlotItem.FolderItem>().filter { it.page == 0 }
                }
                val page0Pins = remember(homeItems) {
                    homeItems.filterIsInstance<HomeSlotItem.AppPin>().filter { it.page == 0 }
                }
                Pixel11aDashboard(
                    snapshot = snapshot,
                    showAtAGlance = prefs.showAtAGlance,
                    showQuickBar = prefs.showQuickBar,
                    showGeminiCard = prefs.showGeminiCard,
                    locationLabel = prefs.locationLabel,
                    clock24Hour = prefs.clock24Hour,
                    iconShape = prefs.iconShape,
                    folders = page0Folders,
                    extraPins = page0Pins,
                    appsByKey = appsByKey,
                    iconCache = iconCache,
                    themedIcons = prefs.themedIcons,
                    onWeatherClick = onWeatherClick,
                    onClockClick = onClockClick,
                    onSearchClick = onSearchClick,
                    onVoiceClick = onVoiceClick,
                    onOpenDrawerClick = onOpenDrawerClick,
                    onMessagesClick = onMessagesClick,
                    onBrowserClick = onBrowserClick,
                    onSettingsClick = onSettingsClick,
                    onGeminiClick = onGeminiClick,
                    onCameraClick = onCameraClick,
                    onGalleryClick = onGalleryClick,
                    onFilesClick = onFilesClick,
                    onVideoClick = onVideoClick,
                    onFolderClick = onFolderClick,
                    onAppClick = onAppClick,
                    onAppLongClick = onAppLongClick,
                )
            } else {
                val pageItems = remember(homeItems, page) {
                    homeItems
                        .filter { it.page == page }
                        .associateBy { it.row to it.col }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for (row in 0 until LauncherLayoutState.GRID_ROWS) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (col in 0 until prefs.gridColumns.coerceIn(4, 5)) {
                                val slotItem = pageItems[row to col]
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
                                                PixelAppTile(
                                                    app = app,
                                                    iconAssets = iconCache[app.key],
                                                    themed = prefs.themedIcons,
                                                    showLabel = prefs.showHomeLabels,
                                                    onWallpaper = true,
                                                    useSquirclePlate = true,
                                                    iconShape = prefs.iconShape,
                                                    iconSize = 54.dp,
                                                    onClick = { onAppClick(app) },
                                                    onLongClick = { onAppLongClick(app, slotItem) },
                                                )
                                            }
                                        }
                                        is HomeSlotItem.FolderItem -> {
                                            Pixel11aSquircleFolderTile(
                                                folder = slotItem,
                                                appsByKey = appsByKey,
                                                iconCache = iconCache,
                                                themed = prefs.themedIcons,
                                                iconShape = prefs.iconShape,
                                                onClick = { onFolderClick(slotItem) },
                                            )
                                        }
                                        null -> {
                                            Spacer(modifier = Modifier.size(54.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (pageCount > 1) {
            Row(
                modifier = Modifier.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(pageCount) { idx ->
                    val selected = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .size(if (selected) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color.White else Color.White.copy(alpha = 0.45f)
                            ),
                    )
                }
            }
        }
    }
}

@Composable
fun PixelFolderTile(
    folder: HomeSlotItem.FolderItem,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewApps = remember(folder.appKeys, appsByKey) {
        folder.appKeys.mapNotNull { appsByKey[it] }.take(4)
    }

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(54.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
            tonalElevation = 3.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (rowIdx in 0..1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    ) {
                        for (colIdx in 0..1) {
                            val app = previewApps.getOrNull(rowIdx * 2 + colIdx)
                            if (app != null) {
                                PixelIconDisc(
                                    label = app.label,
                                    packageName = app.packageName,
                                    iconAssets = iconCache[app.key],
                                    themed = themed,
                                    size = 16.dp,
                                )
                            } else {
                                Spacer(modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = folder.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.60f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 5f,
                ),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Pixel tonal floating folder card supporting app launch, inline renaming, and app add/remove.
 */
@Composable
fun FolderPopupDialog(
    folder: HomeSlotItem.FolderItem,
    allApps: List<InstalledApp>,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themedIcons: Boolean,
    iconShape: LauncherIconShape,
    onRename: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onRemoveApp: (AppKey) -> Unit,
    onToggleApp: (AppKey) -> Unit,
    onDismiss: () -> Unit,
) {
    var titleText by remember(folder.id, folder.title) { mutableStateOf(folder.title) }
    var editingItems by remember(folder.id) { mutableStateOf(false) }
    val palette = LocalPixel11aColors.current
    val folderKeySet = remember(folder.appKeys) { folder.appKeys.toSet() }

    Dialog(onDismissRequest = {
        if (titleText != folder.title) onRename(titleText)
        onDismiss()
    }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(32.dp),
            color = palette.cardSurface,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    BasicTextField(
                        value = titleText,
                        onValueChange = {
                            titleText = it
                            onRename(it)
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            color = palette.inkPrimary,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(palette.inkPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                    )

                    Text(
                        text = if (editingItems) "Done" else "Edit",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkPrimary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { editingItems = !editingItems }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val folderApps = folder.appKeys.mapNotNull { appsByKey[it] }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (editingItems) 190.dp else 340.dp),
                ) {
                    items(folderApps, key = { it.key.stableId }) { app ->
                        Box(contentAlignment = Alignment.TopEnd) {
                            PixelAppTile(
                                app = app,
                                iconAssets = iconCache[app.key],
                                themed = themedIcons,
                                showLabel = true,
                                onWallpaper = false,
                                useSquirclePlate = true,
                                iconShape = iconShape,
                                iconSize = 54.dp,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) },
                            )
                            if (editingItems) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clickable { onRemoveApp(app.key) },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove from folder",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(3.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (editingItems && allApps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = palette.inkSecondary.copy(alpha = 0.22f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add or remove apps",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.inkPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp),
                    ) {
                        items(allApps, key = { "folder-pick-${it.key.stableId}" }) { candidate ->
                            val checked = candidate.key in folderKeySet
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleApp(candidate.key) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PixelIconDisc(
                                    label = candidate.label,
                                    packageName = candidate.packageName,
                                    iconAssets = iconCache[candidate.key],
                                    themed = themedIcons,
                                    size = 32.dp,
                                    iconShape = iconShape,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = candidate.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleApp(candidate.key) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pixel long-press empty workspace action sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceOptionsSheet(
    onWallpaperClick: () -> Unit,
    onHomeSettingsClick: () -> Unit,
    onResetLayoutClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            ListItem(
                headlineContent = { Text("Customize Pixel Home") },
                supportingContent = { Text("Colors, icon shapes, cards, widgets & layout") },
                leadingContent = {
                    Icon(Icons.Rounded.Palette, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onHomeSettingsClick),
            )
            ListItem(
                headlineContent = { Text("Wallpaper & style") },
                supportingContent = { Text("Choose wallpaper and Material You palette") },
                leadingContent = {
                    Icon(Icons.Rounded.Wallpaper, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onWallpaperClick),
            )
            ListItem(
                headlineContent = { Text("Reset home layout") },
                supportingContent = { Text("Restore default Pixel dock and pinned apps") },
                leadingContent = {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onResetLayoutClick),
            )
        }
    }
}
