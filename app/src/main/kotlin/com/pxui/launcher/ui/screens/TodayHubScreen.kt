package com.pxui.launcher.ui.screens

import android.provider.Settings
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AtAGlanceSnapshot
import com.pxui.launcher.data.DeviceStatusHelper
import com.pxui.launcher.data.DeviceTelemetrySnapshot
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.ui.components.PixelAppTile

/**
 * Offline, privacy-first minus-one (-1) Pixel Today Hub reached by swiping right from Home.
 * Features greeting & ambient status, recent-app quick resume, real storage/RAM telemetry,
 * flashlight & quick system toggles, and a local DataStore scratchpad note.
 */
@Composable
fun TodayHubScreen(
    snapshot: AtAGlanceSnapshot,
    telemetry: DeviceTelemetrySnapshot,
    clock24Hour: Boolean,
    recentApps: List<InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    badgeCounts: Map<String, Int>,
    enableNotificationDots: Boolean,
    themedIcons: Boolean,
    iconShape: LauncherIconShape,
    flashlightOn: Boolean,
    quickNote: String,
    onQuickNoteChange: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenSettingsAction: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onDateClick: () -> Unit,
    onClockClick: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val headerShadow = Shadow(
            color = Color.Black.copy(alpha = 0.55f),
            offset = Offset(0f, 1.5f),
            blurRadius = 8f,
        )
        // Header greeting + clock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = telemetry.greeting,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        shadow = headerShadow,
                    ),
                )
                Text(
                    text = "${snapshot.dateLine.ifBlank { "Today" }} · ${snapshot.statusLine.ifBlank { "Ready" }}",
                    style = MaterialTheme.typography.bodyMedium.copy(shadow = headerShadow),
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onDateClick),
                )
            }

            Surface(
                shape = CircleShape,
                color = cardColor,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onClockClick),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${if (clock24Hour) snapshot.hour24Line else snapshot.hourLine}:${snapshot.minuteLine}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(
                        onClick = onOpenLauncherSettings,
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Launcher settings",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Quick Resume apps
        if (recentApps.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = cardColor,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Text(
                        text = "Quick resume",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        for (i in 0 until 5) {
                            val app = recentApps.getOrNull(i)
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (app != null) {
                                    PixelAppTile(
                                        app = app,
                                        iconAssets = iconCache[app.key],
                                        themed = themedIcons,
                                        showLabel = true,
                                        onWallpaper = false,
                                        useSquirclePlate = themedIcons,
                                        iconShape = iconShape,
                                        iconSize = 46.dp,
                                        badgeCount = if (enableNotificationDots) badgeCounts[app.packageName] ?: 0 else 0,
                                        onClick = { onAppClick(app) },
                                        onLongClick = { onAppLongClick(app) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick System Controls
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = cardColor,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Quick controls",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 4.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HubControlTile(
                        icon = Icons.Rounded.Wifi,
                        label = "Wi-Fi",
                        active = false,
                        onClick = { onOpenSettingsAction(Settings.ACTION_WIFI_SETTINGS) },
                        modifier = Modifier.weight(1f),
                    )
                    HubControlTile(
                        icon = Icons.Rounded.Bluetooth,
                        label = "Bluetooth",
                        active = false,
                        onClick = { onOpenSettingsAction(Settings.ACTION_BLUETOOTH_SETTINGS) },
                        modifier = Modifier.weight(1f),
                    )
                    HubControlTile(
                        icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = if (flashlightOn) "Torch On" else "Torch",
                        active = flashlightOn,
                        onClick = onToggleFlashlight,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HubControlTile(
                        icon = Icons.Rounded.Brightness6,
                        label = "Display",
                        active = false,
                        onClick = { onOpenSettingsAction(Settings.ACTION_DISPLAY_SETTINGS) },
                        modifier = Modifier.weight(1f),
                    )
                    HubControlTile(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = "Sound",
                        active = false,
                        onClick = { onOpenSettingsAction(Settings.ACTION_SOUND_SETTINGS) },
                        modifier = Modifier.weight(1f),
                    )
                    HubControlTile(
                        icon = if (snapshot.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatterySaver,
                        label = "Battery",
                        active = snapshot.isCharging,
                        onClick = { onOpenSettingsAction(Settings.ACTION_BATTERY_SAVER_SETTINGS) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Device telemetry card (100% on-device)
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = cardColor,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Device status",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TelemetryBarRow(
                    icon = Icons.Rounded.Storage,
                    label = "Storage",
                    valueText = "${DeviceStatusHelper.formatGb(telemetry.storageUsedGb)} / ${DeviceStatusHelper.formatGb(telemetry.storageTotalGb)}",
                    progress = telemetry.storageFraction,
                )
                TelemetryBarRow(
                    icon = Icons.Rounded.Memory,
                    label = "Memory",
                    valueText = "${DeviceStatusHelper.formatGb(telemetry.ramUsedGb)} / ${DeviceStatusHelper.formatGb(telemetry.ramTotalGb)}",
                    progress = telemetry.ramFraction,
                )
            }
        }

        // Private scratchpad quick note persisted locally in DataStore
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = cardColor,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Quick note · On-device",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                OutlinedTextField(
                    value = quickNote,
                    onValueChange = { onQuickNoteChange(it.take(500)) },
                    placeholder = { Text("Jot something down privately...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun HubControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (active) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f)
    }
    val fg = if (active) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TelemetryBarRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    progress: Float,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape),
            strokeCap = StrokeCap.Round,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
        )
    }
}
