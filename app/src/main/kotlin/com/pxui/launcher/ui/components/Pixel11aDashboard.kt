package com.pxui.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AtAGlanceSnapshot
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.ui.theme.LocalPixel11aColors

/**
 * Pixel 11a Material 3 Expressive primary home page matching the warm tonal widget card layout:
 * 1) Weather/Status card + Stacked Pill Clock
 * 2) Search Pill + 4-tile Quick Actions bar
 * 3) Left 2x2 Squircle Folders + Right Ask Gemini & 2x3 Capture/Utility grid
 */
@Composable
fun Pixel11aDashboard(
    snapshot: AtAGlanceSnapshot,
    showAtAGlance: Boolean,
    showQuickBar: Boolean,
    showGeminiCard: Boolean,
    locationLabel: String,
    clock24Hour: Boolean,
    iconShape: LauncherIconShape,
    folders: List<HomeSlotItem.FolderItem>,
    extraPins: List<HomeSlotItem.AppPin>,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themedIcons: Boolean,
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
    onFolderClick: (HomeSlotItem.FolderItem) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp, HomeSlotItem.AppPin) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showAtAGlance) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WeatherStatusCard(
                    snapshot = snapshot,
                    locationLabel = locationLabel,
                    onClick = onWeatherClick,
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxSize(),
                )

                StackedPillClockCard(
                    snapshot = snapshot,
                    clock24Hour = clock24Hour,
                    onClick = onClockClick,
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxSize(),
                )
            }
        }

        if (showQuickBar) {
            // Expressive Search Pill + 4-tile Quick Actions bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(onClick = onSearchClick),
                    shape = RoundedCornerShape(28.dp),
                    color = palette.cardSurface,
                    tonalElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            shape = CircleShape,
                            color = palette.innerTileSurface,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(
                                            color = palette.inkPrimary,
                                            shape = RoundedCornerShape(6.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = palette.cardSurface,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Search apps & web",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Normal,
                                    ),
                                    color = palette.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onVoiceClick),
                            shape = CircleShape,
                            color = palette.innerTileSurface,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Voice search",
                                    tint = palette.inkPrimary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = palette.cardSurface,
                    tonalElevation = 2.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QuickBarTile(
                            icon = Icons.Outlined.Apps,
                            label = "Apps",
                            onClick = onOpenDrawerClick,
                            modifier = Modifier.weight(1f),
                        )
                        QuickBarTile(
                            icon = Icons.Outlined.ChatBubbleOutline,
                            label = "Messages",
                            onClick = onMessagesClick,
                            modifier = Modifier.weight(1f),
                        )
                        QuickBarTile(
                            icon = Icons.Outlined.Public,
                            label = "Browser",
                            onClick = onBrowserClick,
                            modifier = Modifier.weight(1f),
                        )
                        QuickBarTile(
                            icon = Icons.Outlined.Settings,
                            label = "Customize",
                            onClick = onSettingsClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Lower split workspace: 2x2 Squircle Folders on left + Ask Gemini & 2x3 Capture card on right
        val displayFolders = folders.take(4)
        val fallbackPins = extraPins.take((4 - displayFolders.size).coerceAtLeast(0))

        if (showGeminiCard) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.weight(0.42f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    for (r in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (c in 0..1) {
                                val idx = r * 2 + c
                                val folder = displayFolders.getOrNull(idx)
                                if (folder != null) {
                                    Pixel11aSquircleFolderTile(
                                        folder = folder,
                                        appsByKey = appsByKey,
                                        iconCache = iconCache,
                                        themed = themedIcons,
                                        iconShape = iconShape,
                                        onClick = { onFolderClick(folder) },
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    val pin = fallbackPins.getOrNull(idx - displayFolders.size)
                                    val app = pin?.let { appsByKey[it.appKey] }
                                    if (pin != null && app != null) {
                                        PixelAppTile(
                                            app = app,
                                            iconAssets = iconCache[app.key],
                                            themed = themedIcons,
                                            showLabel = true,
                                            onWallpaper = true,
                                            useSquirclePlate = true,
                                            iconShape = iconShape,
                                            iconSize = 58.dp,
                                            onClick = { onAppClick(app) },
                                            onLongClick = { onAppLongClick(app, pin) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                AskGeminiCaptureCard(
                    onGeminiClick = onGeminiClick,
                    onCameraClick = onCameraClick,
                    onGalleryClick = onGalleryClick,
                    onFilesClick = onFilesClick,
                    onVideoClick = onVideoClick,
                    onSearchClick = onSearchClick,
                    onClockClick = onClockClick,
                    modifier = Modifier.weight(0.58f),
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                for (idx in 0 until 4) {
                    val folder = displayFolders.getOrNull(idx)
                    if (folder != null) {
                        Pixel11aSquircleFolderTile(
                            folder = folder,
                            appsByKey = appsByKey,
                            iconCache = iconCache,
                            themed = themedIcons,
                            iconShape = iconShape,
                            onClick = { onFolderClick(folder) },
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        val pin = fallbackPins.getOrNull(idx - displayFolders.size)
                        val app = pin?.let { appsByKey[it.appKey] }
                        if (pin != null && app != null) {
                            PixelAppTile(
                                app = app,
                                iconAssets = iconCache[app.key],
                                themed = themedIcons,
                                showLabel = true,
                                onWallpaper = true,
                                useSquirclePlate = true,
                                iconShape = iconShape,
                                iconSize = 58.dp,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app, pin) },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStatusCard(
    snapshot: AtAGlanceSnapshot,
    locationLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = palette.cardSurface,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = locationLabel.ifBlank { "Current Location" },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PartlyCloudySunGraphic(modifier = Modifier.size(40.dp))
                Text(
                    text = snapshot.tempLabel,
                    style = TextStyle(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-1.5).sp,
                        color = palette.inkPrimary,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = snapshot.feelsLikeLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = snapshot.rangeLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StackedPillClockCard(
    snapshot: AtAGlanceSnapshot,
    clock24Hour: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = palette.cardSurface,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = snapshot.dateLine.ifBlank { "Sun, Dec 6" },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy((-6).dp),
            ) {
                Text(
                    text = if (clock24Hour) snapshot.hour24Line else snapshot.hourLine,
                    style = TextStyle(
                        fontSize = 48.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2).sp,
                        color = palette.clockDigits,
                    ),
                )
                Text(
                    text = snapshot.minuteLine,
                    style = TextStyle(
                        fontSize = 48.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2).sp,
                        color = palette.clockDigits,
                    ),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = snapshot.alarmCaption,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun QuickBarTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current

    Surface(
        modifier = modifier
            .height(70.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = palette.innerTileSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.inkPrimary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AskGeminiCaptureCard(
    onGeminiClick: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onFilesClick: () -> Unit,
    onVideoClick: () -> Unit,
    onSearchClick: () -> Unit,
    onClockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = palette.cardSurface,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onGeminiClick),
                shape = CircleShape,
                color = palette.geminiHighlight,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GeminiFourPointStar(
                            color = palette.onGeminiHighlight,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Ask Gemini",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = palette.onGeminiHighlight,
                            maxLines = 1,
                        )
                    }

                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice Gemini",
                        tint = palette.onGeminiHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MiniCaptureTile(
                    icon = Icons.Outlined.PhotoCamera,
                    label = "Camera",
                    onClick = onCameraClick,
                    modifier = Modifier.weight(1f),
                )
                MiniCaptureTile(
                    icon = Icons.Outlined.PhotoLibrary,
                    label = "Gallery",
                    onClick = onGalleryClick,
                    modifier = Modifier.weight(1f),
                )
                MiniCaptureTile(
                    icon = Icons.Outlined.AttachFile,
                    label = "File",
                    onClick = onFilesClick,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MiniCaptureTile(
                    icon = Icons.Outlined.Videocam,
                    label = "Video",
                    onClick = onVideoClick,
                    modifier = Modifier.weight(1f),
                )
                MiniCaptureTile(
                    icon = Icons.Rounded.Search,
                    label = "Search",
                    onClick = onSearchClick,
                    modifier = Modifier.weight(1f),
                )
                MiniCaptureTile(
                    icon = Icons.Outlined.AccessTime,
                    label = "Clock",
                    onClick = onClockClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MiniCaptureTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current

    Surface(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = palette.innerTileSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = palette.inkPrimary,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun Pixel11aSquircleFolderTile(
    folder: HomeSlotItem.FolderItem,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themed: Boolean,
    iconShape: LauncherIconShape = LauncherIconShape.SQUIRCLE_DROP,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current
    val previewApps = remember(folder.appKeys, appsByKey) {
        folder.appKeys.mapNotNull { appsByKey[it] }.take(4)
    }
    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    val folderContainerShape = when (iconShape) {
        LauncherIconShape.SQUIRCLE_DROP -> RoundedCornerShape(20.dp)
        LauncherIconShape.CIRCLE -> CircleShape
        LauncherIconShape.ROUNDED_SQUARE -> RoundedCornerShape(16.dp)
        LauncherIconShape.PILL_OVAL -> RoundedCornerShape(percent = 36)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(66.dp),
            shape = folderContainerShape,
            color = palette.cardSurface,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                for (r in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0..1) {
                            val app = previewApps.getOrNull(r * 2 + c)
                            if (app != null) {
                                val assets = iconCache[app.key]
                                Surface(
                                    modifier = Modifier.size(21.dp),
                                    shape = RoundedCornerShape(7.dp),
                                    color = palette.folderChipBackground,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when {
                                            themed && assets?.monochromeIcon != null -> {
                                                Image(
                                                    bitmap = assets.monochromeIcon,
                                                    contentDescription = app.label,
                                                    contentScale = ContentScale.Fit,
                                                    colorFilter = ColorFilter.tint(palette.inkPrimary),
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(3.dp),
                                                )
                                            }
                                            assets?.fullIcon != null -> {
                                                Image(
                                                    bitmap = assets.fullIcon,
                                                    contentDescription = app.label,
                                                    contentScale = ContentScale.Crop,
                                                    colorFilter = if (themed) monochromeFilter else null,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(2.dp)
                                                        .clip(RoundedCornerShape(5.dp)),
                                                )
                                            }
                                            else -> {
                                                Text(
                                                    text = app.label.firstOrNull()?.uppercase() ?: "",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.inkPrimary,
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.size(21.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = folder.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.65f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 5f,
                ),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PartlyCloudySunGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Warm sun behind cloud
        drawCircle(
            color = Color(0xFFF6B704),
            radius = w * 0.28f,
            center = Offset(w * 0.42f, h * 0.38f),
        )
        drawCircle(
            color = Color(0xFF473A34),
            radius = w * 0.28f,
            center = Offset(w * 0.42f, h * 0.38f),
            style = Stroke(width = w * 0.045f),
        )
        // Soft foreground cloud
        val cloudColor = Color(0xFFE7E2DE)
        drawRoundRect(
            color = cloudColor,
            topLeft = Offset(w * 0.16f, h * 0.48f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
        )
        drawCircle(
            color = cloudColor,
            radius = w * 0.21f,
            center = Offset(w * 0.46f, h * 0.48f),
        )
        drawRoundRect(
            color = Color(0xFF473A34),
            topLeft = Offset(w * 0.16f, h * 0.48f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun GeminiFourPointStar(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val path = Path().apply {
            moveTo(cx, 0f)
            quadraticTo(cx, cy, w, cy)
            quadraticTo(cx, cy, cx, h)
            quadraticTo(cx, cy, 0f, cy)
            quadraticTo(cx, cy, cx, 0f)
            close()
        }
        drawPath(path = path, color = color)
    }
}
