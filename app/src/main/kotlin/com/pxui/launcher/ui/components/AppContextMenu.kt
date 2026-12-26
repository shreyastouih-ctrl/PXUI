package com.pxui.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.model.AppShortcutItem
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.ui.ActiveAppActionTarget
import com.pxui.launcher.ui.AppActionOrigin
import com.pxui.launcher.ui.theme.PixelMotion

/**
 * Pixel 11 Pro split floating long-press context menu rendered as two distinct Material 3 cards:
 * 1) Shortcuts card: app identity + dynamic/static shortcuts from LauncherApps.
 * 2) Actions card: App Info, Freeform / Pop-out, Move Left/Right, Pin/Unpin, Folder Picker,
 *    Hide/Unhide from Drawer, and Uninstall.
 */
@Composable
fun AppContextMenu(
    target: ActiveAppActionTarget,
    iconAssets: AppIconAssets?,
    themedIcons: Boolean,
    iconShape: LauncherIconShape,
    isPinnedOnHome: Boolean,
    isPinnedInDock: Boolean,
    isHidden: Boolean = false,
    freeformSupported: Boolean,
    otherHomePins: List<Pair<HomeSlotItem.AppPin, String>>,
    availableFolders: List<HomeSlotItem.FolderItem>,
    onShortcutClick: (AppShortcutItem) -> Unit,
    onPinToHome: () -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onMoveHomeItem: (String, Int) -> Unit = { _, _ -> },
    onRemoveFromFolder: (String) -> Unit,
    onPinToDock: () -> Unit,
    onUnpinFromDock: () -> Unit,
    onGroupWithPin: (String) -> Unit,
    onAddToFolder: (String) -> Unit,
    onCreateNewFolder: (String) -> Unit = {},
    onToggleHidden: () -> Unit = {},
    onAppInfo: () -> Unit,
    onFreeformLaunch: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    var visible by remember(target.app.key) { mutableStateOf(false) }
    var showFolderPicker by remember(target.app.key) { mutableStateOf(false) }
    var newFolderName by remember(target.app.key) { mutableStateOf("") }
    LaunchedEffect(target.app.key) { visible = true }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.90f,
        animationSpec = PixelMotion.floatSpring,
        label = "context_menu_scale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = PixelMotion.floatSpring,
        label = "context_menu_alpha",
    )
    val transparentListColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (showFolderPicker) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Add \"${target.app.label}\" to folder",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        availableFolders.forEach { folder ->
                            ListItem(
                                colors = transparentListColors,
                                headlineContent = { Text(folder.title) },
                                supportingContent = { Text("${folder.appKeys.size} apps") },
                                leadingContent = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                                modifier = Modifier.clickable { onAddToFolder(folder.id) },
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it.take(24) },
                            label = { Text("Or create new folder") },
                            placeholder = { Text("Folder name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = { showFolderPicker = false }) { Text("Back") }
                            TextButton(
                                onClick = {
                                    onCreateNewFolder(newFolderName.ifBlank { "Folder" })
                                }
                            ) { Text("Create") }
                        }
                    }
                }
            } else {
                // Section 1: Shortcuts card (app header + dynamic/manifest shortcuts)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PixelIconDisc(
                                label = target.app.label,
                                packageName = target.app.packageName,
                                iconAssets = iconAssets,
                                themed = themedIcons,
                                iconShape = iconShape,
                                size = 40.dp,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = target.app.label,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = target.app.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (target.origin == AppActionOrigin.HOME_PIN && target.homeItemId != null) {
                                IconButton(onClick = { onMoveHomeItem(target.homeItemId, -1) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Move left",
                                    )
                                }
                                IconButton(onClick = { onMoveHomeItem(target.homeItemId, 1) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Move right",
                                    )
                                }
                            }
                        }

                        if (target.shortcuts.isNotEmpty()) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                            target.shortcuts.forEach { shortcut ->
                                ListItem(
                                    colors = transparentListColors,
                                    headlineContent = {
                                        Text(
                                            text = shortcut.longLabel ?: shortcut.shortLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    leadingContent = {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    },
                                    modifier = Modifier.clickable { onShortcutClick(shortcut) },
                                )
                            }
                        } else if (target.missingShortcutPermission) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                            Text(
                                text = "Set PXUI as default Home app to view app shortcuts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                // Section 2: Actions card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 8.dp,
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("App info") },
                            leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
                            modifier = Modifier.clickable(onClick = onAppInfo),
                        )

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text("Freeform / Pop-out") },
                            supportingContent = if (!freeformSupported) {
                                { Text("Launches in compatibility mode if disabled") }
                            } else {
                                null
                            },
                            leadingContent = {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                            },
                            modifier = Modifier.clickable(onClick = onFreeformLaunch),
                        )

                        when (target.origin) {
                            AppActionOrigin.HOME_PIN -> {
                                val itemId = target.homeItemId
                                if (itemId != null) {
                                    ListItem(
                                        colors = transparentListColors,
                                        headlineContent = { Text("Unpin from Home") },
                                        leadingContent = {
                                            Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null)
                                        },
                                        modifier = Modifier.clickable { onRemoveFromHome(itemId) },
                                    )
                                }
                            }
                            AppActionOrigin.FOLDER_ITEM -> {
                                val folderId = target.folderId
                                if (folderId != null) {
                                    ListItem(
                                        colors = transparentListColors,
                                        headlineContent = { Text("Remove from folder") },
                                        leadingContent = {
                                            Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null)
                                        },
                                        modifier = Modifier.clickable { onRemoveFromFolder(folderId) },
                                    )
                                }
                            }
                            AppActionOrigin.DRAWER, AppActionOrigin.DOCK_PIN -> {
                                if (!isPinnedOnHome) {
                                    ListItem(
                                        colors = transparentListColors,
                                        headlineContent = { Text("Pin to Home") },
                                        leadingContent = {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.AddToHomeScreen,
                                                contentDescription = null,
                                            )
                                        },
                                        modifier = Modifier.clickable(onClick = onPinToHome),
                                    )
                                }
                            }
                        }

                        if (isPinnedInDock) {
                            ListItem(
                                colors = transparentListColors,
                                headlineContent = { Text("Remove from dock") },
                                leadingContent = { Icon(Icons.Rounded.Dock, contentDescription = null) },
                                modifier = Modifier.clickable(onClick = onUnpinFromDock),
                            )
                        } else {
                            ListItem(
                                colors = transparentListColors,
                                headlineContent = { Text("Pin to dock") },
                                leadingContent = { Icon(Icons.Rounded.Dock, contentDescription = null) },
                                modifier = Modifier.clickable(onClick = onPinToDock),
                            )
                        }

                        if (target.origin != AppActionOrigin.FOLDER_ITEM) {
                            ListItem(
                                colors = transparentListColors,
                                headlineContent = {
                                    Text(if (availableFolders.isNotEmpty()) "Add to folder…" else "New folder")
                                },
                                leadingContent = {
                                    Icon(
                                        imageVector = if (availableFolders.isNotEmpty()) {
                                            Icons.Rounded.FolderOpen
                                        } else {
                                            Icons.Rounded.CreateNewFolder
                                        },
                                        contentDescription = null,
                                    )
                                },
                                modifier = Modifier.clickable {
                                    if (availableFolders.isEmpty() && otherHomePins.isNotEmpty()) {
                                        onGroupWithPin(otherHomePins.first().first.id)
                                    } else {
                                        showFolderPicker = true
                                    }
                                },
                            )
                        }

                        ListItem(
                            colors = transparentListColors,
                            headlineContent = { Text(if (isHidden) "Unhide in drawer" else "Hide from drawer") },
                            leadingContent = {
                                Icon(
                                    imageVector = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                )
                            },
                            modifier = Modifier.clickable(onClick = onToggleHidden),
                        )

                        if (!target.app.isSystemApp) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                            ListItem(
                                colors = transparentListColors,
                                headlineContent = {
                                    Text("Uninstall", color = MaterialTheme.colorScheme.error)
                                },
                                leadingContent = {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                modifier = Modifier.clickable(onClick = onUninstall),
                            )
                        }
                    }
                }
            }
        }
    }
}
