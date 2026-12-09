package com.pxui.launcher.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.pxui.launcher.model.LauncherPrefs

/**
 * Pixel Home Settings screen controlling themed icons, At a Glance, drawer search, and Home role.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSettingsScreen(
    prefs: LauncherPrefs,
    isDefaultLauncher: Boolean,
    onToggleThemedIcons: (Boolean) -> Unit,
    onToggleWarmPalette: (Boolean) -> Unit,
    onToggleAtAGlance: (Boolean) -> Unit,
    onToggleAutoKeyboard: (Boolean) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onResetLayout: () -> Unit,
    onBack: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            LargeTopAppBar(
                title = { Text("Home settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Default home app") },
                        supportingContent = {
                            Text(if (isDefaultLauncher) "PXUI is active" else "Tap to set PXUI as default Home")
                        },
                        leadingContent = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onSetDefaultLauncher),
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ListItem(
                        headlineContent = { Text("Wallpaper & style") },
                        supportingContent = { Text("Change system wallpaper and dynamic colors") },
                        leadingContent = { Icon(Icons.Rounded.Wallpaper, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onOpenWallpaper),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Themed icons") },
                        supportingContent = { Text("Apply Material You wallpaper tint to Home & Dock icons") },
                        leadingContent = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                        trailingContent = {
                            Switch(
                                checked = prefs.themedIcons,
                                onCheckedChange = onToggleThemedIcons,
                            )
                        },
                        modifier = Modifier.clickable { onToggleThemedIcons(!prefs.themedIcons) },
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ListItem(
                        headlineContent = { Text("Pixel 11a warm palette") },
                        supportingContent = { Text("Use warm cream and peach Material 3 Expressive cards") },
                        leadingContent = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                        trailingContent = {
                            Switch(
                                checked = prefs.useWarmExpressivePalette,
                                onCheckedChange = onToggleWarmPalette,
                            )
                        },
                        modifier = Modifier.clickable {
                            onToggleWarmPalette(!prefs.useWarmExpressivePalette)
                        },
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ListItem(
                        headlineContent = { Text("At a Glance") },
                        supportingContent = { Text("Show date, battery, and alarm summary on Home") },
                        leadingContent = { Icon(Icons.Rounded.CalendarToday, contentDescription = null) },
                        trailingContent = {
                            Switch(
                                checked = prefs.showAtAGlance,
                                onCheckedChange = onToggleAtAGlance,
                            )
                        },
                        modifier = Modifier.clickable { onToggleAtAGlance(!prefs.showAtAGlance) },
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ListItem(
                        headlineContent = { Text("Swipe up to start search") },
                        supportingContent = { Text("Open keyboard automatically inside the app drawer") },
                        leadingContent = { Icon(Icons.Rounded.Keyboard, contentDescription = null) },
                        trailingContent = {
                            Switch(
                                checked = prefs.autoOpenKeyboardInDrawer,
                                onCheckedChange = onToggleAutoKeyboard,
                            )
                        },
                        modifier = Modifier.clickable {
                            onToggleAutoKeyboard(!prefs.autoOpenKeyboardInDrawer)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Reset home layout") },
                        supportingContent = { Text("Restore initial Pixel dock and workspace pins") },
                        leadingContent = { Icon(Icons.Rounded.RestartAlt, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onResetLayout),
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    ListItem(
                        headlineContent = { Text("Private & on-device") },
                        supportingContent = { Text("Zero internet permission, zero analytics, local state only") },
                        leadingContent = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
