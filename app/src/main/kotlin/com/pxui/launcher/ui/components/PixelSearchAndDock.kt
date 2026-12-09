package com.pxui.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.DockPin
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherLayoutState

/**
 * Pixel 11a 5-slot bottom dock using cohesive themed icon plates directly above the navigation
 * bar (search bar lives inside the middle expressive widget group).
 */
@Composable
fun Pixel11aDockRow(
    dockPins: List<DockPin>,
    appsByKey: Map<AppKey, InstalledApp>,
    iconCache: Map<AppKey, AppIconAssets>,
    themedIcons: Boolean,
    iconShape: LauncherIconShape = LauncherIconShape.SQUIRCLE_DROP,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinsBySlot = dockPins.associateBy { it.slotIndex }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(top = 6.dp, bottom = 10.dp),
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
                        iconSize = 56.dp,
                        onClick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) },
                    )
                } else {
                    Spacer(modifier = Modifier.size(56.dp))
                }
            }
        }
    }
}
