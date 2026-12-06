package com.pxui.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.model.AppShortcutItem
import com.pxui.launcher.model.HomeSlotItem
import com.pxui.launcher.ui.ActiveAppActionTarget
import com.pxui.launcher.ui.AppActionOrigin

/**
 * Pixel contextual popup menu for long-pressed apps across Home, Dock, Folder, and Drawer.
 */
@Composable
fun AppActionPopup(
    target: ActiveAppActionTarget,
    iconAssets: AppIconAssets?,
    themedIcons: Boolean,
    isPinnedOnHome: Boolean,
    isPinnedInDock: Boolean,
    otherHomePins: List<Pair<HomeSlotItem.AppPin, String>>,
    availableFolders: List<HomeSlotItem.FolderItem>,
    onShortcutClick: (AppShortcutItem) -> Unit,
    onPinToHome: () -> Unit,
    onRemoveFromHome: (String) -> Unit,
    onRemoveFromFolder: (String) -> Unit,
    onPinToDock: () -> Unit,
    onUnpinFromDock: () -> Unit,
    onGroupWithPin: (String) -> Unit,
    onAddToFolder: (String) -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PixelIconDisc(
                        label = target.app.label,
                        packageName = target.app.packageName,
                        iconAssets = iconAssets,
                        themed = themedIcons,
                        size = 42.dp,
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = target.app.label,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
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
                }

                if (target.shortcuts.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    target.shortcuts.forEach { shortcut ->
                        ListItem(
                            headlineContent = {
                                Text(shortcut.longLabel ?: shortcut.shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                            leadingContent = {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            modifier = Modifier.clickable { onShortcutClick(shortcut) },
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                when (target.origin) {
                    AppActionOrigin.HOME_PIN -> {
                        val itemId = target.homeItemId
                        if (itemId != null) {
                            ListItem(
                                headlineContent = { Text("Remove from Home") },
                                leadingContent = { Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null) },
                                modifier = Modifier.clickable { onRemoveFromHome(itemId) },
                            )
                        }
                    }
                    AppActionOrigin.FOLDER_ITEM -> {
                        val folderId = target.folderId
                        if (folderId != null) {
                            ListItem(
                                headlineContent = { Text("Remove from folder") },
                                leadingContent = { Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null) },
                                modifier = Modifier.clickable { onRemoveFromFolder(folderId) },
                            )
                        }
                    }
                    AppActionOrigin.DRAWER, AppActionOrigin.DOCK_PIN -> {
                        if (!isPinnedOnHome) {
                            ListItem(
                                headlineContent = { Text("Add to Home screen") },
                                leadingContent = { Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, contentDescription = null) },
                                modifier = Modifier.clickable(onClick = onPinToHome),
                            )
                        }
                    }
                }

                if (isPinnedInDock) {
                    ListItem(
                        headlineContent = { Text("Remove from dock") },
                        leadingContent = { Icon(Icons.Rounded.Dock, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onUnpinFromDock),
                    )
                } else {
                    ListItem(
                        headlineContent = { Text("Pin to dock") },
                        leadingContent = { Icon(Icons.Rounded.Dock, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onPinToDock),
                    )
                }

                if (availableFolders.isNotEmpty() && target.origin != AppActionOrigin.FOLDER_ITEM) {
                    val folder = availableFolders.first()
                    ListItem(
                        headlineContent = { Text("Add to \"${folder.title}\" folder") },
                        leadingContent = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
                        modifier = Modifier.clickable { onAddToFolder(folder.id) },
                    )
                } else if (otherHomePins.isNotEmpty() && target.origin != AppActionOrigin.FOLDER_ITEM) {
                    val (pairPin, pairLabel) = otherHomePins.first()
                    ListItem(
                        headlineContent = { Text("Create folder with $pairLabel") },
                        leadingContent = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) },
                        modifier = Modifier.clickable { onGroupWithPin(pairPin.id) },
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                ListItem(
                    headlineContent = { Text("App info") },
                    leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    modifier = Modifier.clickable(onClick = onAppInfo),
                )

                if (!target.app.isSystemApp) {
                    ListItem(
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

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
