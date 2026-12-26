package com.pxui.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.DockPin
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherLayoutState
import com.pxui.launcher.model.SearchQuickAction
import com.pxui.launcher.ui.theme.pixelPressScale

/**
 * Pixel 11 Pro docked bottom search pill anchored above the navigation bar, containing
 * a search trigger, voice/assistant icon, and customizable quick-action icon.
 */
@Composable
fun DockedBottomSearchPill(
    quickAction: SearchQuickAction,
    onSearchClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onQuickActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val quickIcon = when (quickAction) {
        SearchQuickAction.LENS -> Icons.Rounded.CenterFocusStrong
        SearchQuickAction.CAMERA -> Icons.Rounded.PhotoCamera
        SearchQuickAction.ASSISTANT -> Icons.Rounded.AutoAwesome
        SearchQuickAction.FILES -> Icons.Rounded.Folder
        SearchQuickAction.SETTINGS -> Icons.Rounded.Settings
        SearchQuickAction.APPS -> Icons.Rounded.Apps
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .height(54.dp)
            .pixelPressScale(interactionSource, pressedScale = 0.98f)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSearchClick,
            ),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
        tonalElevation = 4.dp,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search apps",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Search",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onVoiceClick) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onQuickActionClick) {
                Icon(
                    imageVector = quickIcon,
                    contentDescription = quickAction.displayName,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Pixel 11a 5-slot bottom dock using cohesive themed icon plates directly above the navigation
 * bar (or above the docked bottom search pill).
 */
@Composable
fun Pixel11aDockRow(
    dockPins: List<DockPin>,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themedIcons: Boolean,
    iconShape: LauncherIconShape = LauncherIconShape.CIRCLE,
    iconSize: androidx.compose.ui.unit.Dp = 54.dp,
    badgeCounts: Map<String, Int> = emptyMap(),
    enableNotificationDots: Boolean = true,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinsBySlot = dockPins.associateBy { it.slotIndex }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (slot in 0 until LauncherLayoutState.DOCK_SLOTS) {
            val pin = pinsBySlot[slot]
            val app = pin?.let { appsByKey[it.appKey] }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (app != null) {
                    PixelAppTile(
                        app = app,
                        iconAssets = iconCache[app.key],
                        themed = themedIcons,
                        showLabel = false,
                        useSquirclePlate = true,
                        iconShape = iconShape,
                        iconSize = iconSize,
                        badgeCount = if (enableNotificationDots) badgeCounts[app.packageName] ?: 0 else 0,
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    )
                } else {
                    Spacer(modifier = Modifier.size(iconSize))
                }
            }
        }
    }
}
