package com.pxui.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.model.HomeDoubleTapAction
import com.pxui.launcher.model.HomeLayoutStyle
import com.pxui.launcher.model.HomeSwipeDownAction
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherIconSize
import com.pxui.launcher.model.LauncherPalettePreset
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.model.SearchQuickAction
import com.pxui.launcher.ui.components.PxuiLogoMark
import com.pxui.launcher.ui.components.launcherIconShapeToComposeShape
import com.pxui.launcher.ui.theme.LocalPixel11aColors
import com.pxui.launcher.ui.theme.Pixel11aExpressiveColors
import com.pxui.launcher.ui.theme.resolveExpressivePalette

/**
 * Pixel 11 Pro Launcher Settings screen backed by Jetpack DataStore Preferences.
 * Controls grid columns (4/5), show/hide home labels, icon shape mask, themed icons,
 * auto-open drawer keyboard, search pill quick action, home layout style, and default Home chooser.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherSettingsScreen(
    prefs: LauncherPrefs,
    isDefaultLauncher: Boolean,
    notificationAccessGranted: Boolean = false,
    hiddenApps: List<InstalledApp> = emptyList(),
    onBackClick: () -> Unit,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
    onUnhideApp: (String) -> Unit = {},
    onOpenNotificationAccessSettings: () -> Unit = {},
    onOpenWallpaperPicker: () -> Unit,
    onOpenDefaultLauncherSettings: () -> Unit,
    onResetLayout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Launcher settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BrandHeaderCard(
                isDefaultLauncher = isDefaultLauncher,
                onOpenDefaultLauncherSettings = onOpenDefaultLauncherSettings,
            )

            LiveHomePreviewCard(prefs = prefs)

            StudioSection(title = "Home Layout & Grid") {
                Text(
                    text = "Home style",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HomeLayoutStyle.entries.forEach { style ->
                        FilterChip(
                            selected = prefs.homeLayoutStyle == style,
                            onClick = { onUpdatePrefs { it.copy(homeLayoutStyle = style) } },
                            label = { Text(style.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("Grid columns", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "Applies to Home screen and App Drawer",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(4, 5).forEach { cols ->
                            FilterChip(
                                selected = prefs.gridColumns == cols,
                                onClick = {
                                    onUpdatePrefs { it.copy(gridColumns = cols, drawerColumns = cols) }
                                },
                                label = { Text("$cols") },
                            )
                        }
                    }
                }

                HorizontalDivider()

                SettingsSwitchRow(
                    icon = Icons.AutoMirrored.Rounded.Label,
                    title = "Show home screen labels",
                    subtitle = "Labels always remain visible in folders and the app drawer",
                    checked = prefs.showHomeLabels,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showHomeLabels = checked) } },
                )

                HorizontalDivider()

                Text(
                    text = "Search pill quick action",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SearchQuickAction.entries.forEach { action ->
                        FilterChip(
                            selected = prefs.searchQuickAction == action,
                            onClick = { onUpdatePrefs { it.copy(searchQuickAction = action) } },
                            label = { Text(action.displayName) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            StudioSection(title = "Icons, Colors & Surfaces") {
                Text(
                    text = "Icon shape",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
                IconShapePickerRow(
                    selected = prefs.iconShape,
                    onSelect = { shape -> onUpdatePrefs { it.copy(iconShape = shape) } },
                )

                HorizontalDivider(modifier = Modifier.padding(top = 12.dp))

                Text(
                    text = "Icon size",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LauncherIconSize.entries.forEach { sizeOption ->
                        FilterChip(
                            selected = prefs.iconSize == sizeOption,
                            onClick = { onUpdatePrefs { it.copy(iconSize = sizeOption) } },
                            label = { Text(sizeOption.displayName) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

                SettingsSwitchRow(
                    icon = Icons.Rounded.Palette,
                    title = "Themed icons",
                    subtitle = "Tint adaptive icons using Material 3 dynamic colors",
                    checked = prefs.themedIcons,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(themedIcons = checked) } },
                )

                HorizontalDivider()

                Text(
                    text = "Color palette",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
                PalettePresetPickerRow(
                    selected = prefs.palettePreset,
                    onSelect = { preset ->
                        onUpdatePrefs { current ->
                            current.copy(
                                palettePreset = preset,
                                useWarmExpressivePalette = preset == LauncherPalettePreset.PIXEL_11A_WARM,
                            )
                        }
                    },
                )

                HorizontalDivider(modifier = Modifier.padding(top = 12.dp))

                Text(
                    text = "Card style",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
                )
                CardOpacityRow(
                    selectedOpacity = prefs.cardOpacity,
                    onSelectOpacity = { alpha -> onUpdatePrefs { it.copy(cardOpacity = alpha) } },
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            StudioSection(title = "Gestures & Badges") {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Dashboard,
                    title = "Today Hub (-1 page)",
                    subtitle = "Swipe right for Quick Resume, Torch, Telemetry & Quick Note",
                    checked = prefs.showTodayHub,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showTodayHub = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Notification dots",
                    subtitle = if (notificationAccessGranted) {
                        "Showing live active notification badges on icons"
                    } else {
                        "Enable Notification Access to show live badges"
                    },
                    checked = prefs.enableNotificationDots,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(enableNotificationDots = checked) } },
                )
                if (prefs.enableNotificationDots && !notificationAccessGranted) {
                    ListItem(
                        headlineContent = { Text("Grant Notification Access") },
                        supportingContent = { Text("Counts only — never reads message text") },
                        trailingContent = {
                            Text(
                                text = "Open",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        modifier = Modifier.clickable(onClick = onOpenNotificationAccessSettings),
                    )
                }
                HorizontalDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SwipeDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Swipe down on Home", style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HomeSwipeDownAction.entries.forEach { action ->
                            FilterChip(
                                selected = prefs.swipeDownAction == action,
                                onClick = { onUpdatePrefs { it.copy(swipeDownAction = action) } },
                                label = { Text(action.displayName) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                HorizontalDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Double-tap empty space", style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HomeDoubleTapAction.entries.forEach { action ->
                            FilterChip(
                                selected = prefs.doubleTapAction == action,
                                onClick = { onUpdatePrefs { it.copy(doubleTapAction = action) } },
                                label = { Text(action.displayName) },
                            )
                        }
                    }
                }
            }

            StudioSection(title = "Hidden Apps") {
                if (hiddenApps.isEmpty()) {
                    ListItem(
                        headlineContent = { Text("No hidden apps") },
                        supportingContent = { Text("Long-press any app → Hide from drawer") },
                        leadingContent = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                    )
                } else {
                    hiddenApps.forEachIndexed { idx, app ->
                        if (idx > 0) HorizontalDivider()
                        ListItem(
                            headlineContent = { Text(app.label) },
                            supportingContent = { Text(app.packageName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingContent = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                            trailingContent = {
                                IconButton(onClick = { onUnhideApp(app.packageName) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = "Unhide ${app.label}",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            },
                        )
                    }
                }
            }

            StudioSection(title = "Widgets & App Drawer") {
                SettingsSwitchRow(
                    icon = Icons.Rounded.Keyboard,
                    title = "Auto-open drawer keyboard",
                    subtitle = "Focus search and open keyboard when swiping up",
                    checked = prefs.autoOpenKeyboardInDrawer,
                    onCheckedChange = { checked ->
                        onUpdatePrefs { it.copy(autoOpenKeyboardInDrawer = checked) }
                    },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.CalendarToday,
                    title = "At a Glance header",
                    subtitle = "Show day, date, and weather/status pill",
                    checked = prefs.showAtAGlance,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showAtAGlance = checked) } },
                )
                HorizontalDivider()
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    OutlinedTextField(
                        value = prefs.locationLabel,
                        onValueChange = { updated ->
                            onUpdatePrefs { it.copy(locationLabel = updated.take(36)) }
                        },
                        label = { Text("Weather location label") },
                        placeholder = { Text("Current Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Schedule,
                    title = "24-hour clock",
                    subtitle = "Display clock widgets in 24-hour format",
                    checked = prefs.clock24Hour,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(clock24Hour = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Search,
                    title = "Quick actions bar",
                    subtitle = "Show 4-tile bar in Expressive Cards mode",
                    checked = prefs.showQuickBar,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showQuickBar = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Ask Gemini card",
                    subtitle = "Show AI shortcut card in Expressive Cards mode",
                    checked = prefs.showGeminiCard,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showGeminiCard = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.ViewCarousel,
                    title = "Bottom dock row",
                    subtitle = "Keep 5 pinned favorite apps above the search pill",
                    checked = prefs.showDock,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showDock = checked) } },
                )
            }

            StudioSection(title = "System") {
                ListItem(
                    headlineContent = { Text("Default Home app") },
                    supportingContent = {
                        Text(
                            if (isDefaultLauncher) "PXUI is active as your default launcher"
                            else "Open Android Home app chooser",
                        )
                    },
                    leadingContent = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    modifier = Modifier.clickable(onClick = onOpenDefaultLauncherSettings),
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Wallpaper & style") },
                    supportingContent = { Text("Pick a wallpaper from your device") },
                    leadingContent = { Icon(Icons.Rounded.Wallpaper, contentDescription = null) },
                    modifier = Modifier.clickable(onClick = onOpenWallpaperPicker),
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Reset home layout") },
                    supportingContent = { Text("Restore default folders and pinned apps") },
                    leadingContent = { Icon(Icons.Rounded.RestartAlt, contentDescription = null) },
                    modifier = Modifier.clickable(onClick = onResetLayout),
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Private by design: zero INTERNET permission. Settings persist locally via Jetpack DataStore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BrandHeaderCard(
    isDefaultLauncher: Boolean,
    onOpenDefaultLauncherSettings: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PxuiLogoMark(modifier = Modifier.size(56.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PXUI Launcher",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = "Pixel 11 Pro · v2.1",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilterChip(
                selected = isDefaultLauncher,
                onClick = onOpenDefaultLauncherSettings,
                label = { Text(if (isDefaultLauncher) "Default" else "Set Home") },
                leadingIcon = if (isDefaultLauncher) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
private fun LiveHomePreviewCard(prefs: LauncherPrefs) {
    val palette = LocalPixel11aColors.current
    val shape = launcherIconShapeToComposeShape(prefs.iconShape)
    val cols = prefs.gridColumns.coerceIn(4, 5)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1F1614),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF0F172A)),
                    ),
                )
                .padding(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PREVIEW · ${prefs.gridColumns}×5 · ${prefs.iconShape.displayName.uppercase()} · ${if (prefs.showHomeLabels) "LABELS ON" else "LABELS OFF"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (prefs.showAtAGlance) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Sat, Dec 26",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                        ) {
                            Text(
                                text = "68° · ${prefs.locationLabel.ifBlank { "Current Location" }}",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    repeat(cols) { idx ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                modifier = Modifier.size(26.dp),
                                shape = if (idx == 0) CircleShape else shape,
                                color = if (idx == 0) {
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                                } else {
                                    palette.dockPlate
                                },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(
                                                if (prefs.themedIcons) palette.dockIconTint else palette.previewAccent,
                                                CircleShape,
                                            ),
                                    )
                                }
                            }
                            if (prefs.showHomeLabels) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (idx == 0) "Folder" else "App",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Search",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = prefs.searchQuickAction.displayName,
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PalettePresetPickerRow(
    selected: LauncherPalettePreset,
    onSelect: (LauncherPalettePreset) -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val scheme = MaterialTheme.colorScheme
    val dynamicPreview = Pixel11aExpressiveColors(
        cardSurface = scheme.surfaceContainerLowest,
        innerTileSurface = scheme.surfaceContainerLow,
        geminiHighlight = scheme.tertiaryContainer,
        onGeminiHighlight = scheme.onTertiaryContainer,
        inkPrimary = scheme.onSurface,
        inkSecondary = scheme.onSurfaceVariant,
        clockDigits = scheme.primary,
        dockPlate = scheme.surfaceContainerLowest,
        dockIconTint = scheme.onPrimaryContainer,
        folderChipBackground = scheme.primaryContainer,
        previewAccent = scheme.primary,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LauncherPalettePreset.entries.forEach { preset ->
            val resolved = resolveExpressivePalette(preset, dark, dynamicPreview)
            val isSelected = preset == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(preset) }
                    .padding(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(resolved.cardSurface)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(resolved.previewAccent),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(resolved.geminiHighlight),
                        )
                    }
                    if (isSelected) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(3.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = preset.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IconShapePickerRow(
    selected: LauncherIconShape,
    onSelect: (LauncherIconShape) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LauncherIconShape.entries.forEach { shapeOption ->
            val isSelected = shapeOption == selected
            val previewShape = launcherIconShapeToComposeShape(shapeOption)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(shapeOption) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = if (isSelected) {
                    androidx.compose.foundation.BorderStroke(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else {
                    null
                },
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = previewShape,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                        },
                    ) {}
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = shapeOption.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CardOpacityRow(
    selectedOpacity: Float,
    onSelectOpacity: (Float) -> Unit,
) {
    val options = listOf(
        "Solid" to 1.0f,
        "Frosted" to 0.88f,
        "Glass" to 0.72f,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (label, alpha) ->
            val selected = kotlin.math.abs(selectedOpacity - alpha) < 0.05f
            FilterChip(
                selected = selected,
                onClick = { onSelectOpacity(alpha) },
                label = { Text(label) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StudioSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        },
        modifier = Modifier.clickable { onCheckedChange(!checked) },
    )
}
