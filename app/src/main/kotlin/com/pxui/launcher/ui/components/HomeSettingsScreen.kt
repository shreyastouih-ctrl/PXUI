package com.pxui.launcher.ui.components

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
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
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherPalettePreset
import com.pxui.launcher.model.LauncherPrefs
import com.pxui.launcher.ui.theme.LocalPixel11aColors
import com.pxui.launcher.ui.theme.Pixel11aExpressiveColors
import com.pxui.launcher.ui.theme.resolveExpressivePalette

/**
 * Pixel Customization Studio screen: live visual preview, custom Pixel logo header,
 * color palettes, icon shapes, card opacity, widget visibility, location label, and layout reset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSettingsScreen(
    prefs: LauncherPrefs,
    isDefaultLauncher: Boolean,
    onBackClick: () -> Unit,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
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
                title = { Text("Customize Pixel Home") },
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

            StudioSection(title = "Color, Icons & Surfaces") {
                Text(
                    text = "Color Palette",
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
                    text = "Icon Shape",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
                IconShapePickerRow(
                    selected = prefs.iconShape,
                    onSelect = { shape -> onUpdatePrefs { it.copy(iconShape = shape) } },
                )

                HorizontalDivider(modifier = Modifier.padding(top = 12.dp))

                Text(
                    text = "Card Style",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
                )
                CardOpacityRow(
                    selectedOpacity = prefs.cardOpacity,
                    onSelectOpacity = { alpha -> onUpdatePrefs { it.copy(cardOpacity = alpha) } },
                )

                HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

                SettingsSwitchRow(
                    icon = Icons.Rounded.Palette,
                    title = "Themed icons",
                    subtitle = "Tint icons to match your Pixel color theme",
                    checked = prefs.themedIcons,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(themedIcons = checked) } },
                )
            }

            StudioSection(title = "Widgets & Clock") {
                SettingsSwitchRow(
                    icon = Icons.Rounded.CalendarToday,
                    title = "Weather & pill clock",
                    subtitle = "Show the top weather card and stacked clock",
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
                        label = { Text("Weather card label") },
                        placeholder = { Text("Current Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Schedule,
                    title = "24-hour clock",
                    subtitle = "Display pill clock in 24-hour format",
                    checked = prefs.clock24Hour,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(clock24Hour = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Search,
                    title = "Search pill & quick bar",
                    subtitle = "Show Apps, Messages, Browser, and Customize tiles",
                    checked = prefs.showQuickBar,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showQuickBar = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Ask Gemini & capture card",
                    subtitle = "Show AI assistant shortcut and Camera/Gallery/Files grid",
                    checked = prefs.showGeminiCard,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showGeminiCard = checked) } },
                )
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.ViewCarousel,
                    title = "Bottom 5-app dock",
                    subtitle = "Keep your favorite apps pinned above the navigation bar",
                    checked = prefs.showDock,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(showDock = checked) } },
                )
            }

            StudioSection(title = "App Drawer & System") {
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
                            Text(
                                text = "Drawer grid columns",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = "Choose spacious 4 or dense 5 columns",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(4, 5).forEach { cols ->
                            FilterChip(
                                selected = prefs.drawerColumns == cols,
                                onClick = { onUpdatePrefs { it.copy(drawerColumns = cols) } },
                                label = { Text("${cols}x") },
                            )
                        }
                    }
                }
                HorizontalDivider()
                SettingsSwitchRow(
                    icon = Icons.Rounded.Keyboard,
                    title = "Auto-open drawer keyboard",
                    subtitle = "Focus the search bar immediately when opening all apps",
                    checked = prefs.autoOpenKeyboardInDrawer,
                    onCheckedChange = { checked ->
                        onUpdatePrefs { it.copy(autoOpenKeyboardInDrawer = checked) }
                    },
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
                    headlineContent = { Text("Default Home app") },
                    supportingContent = {
                        Text(
                            if (isDefaultLauncher) "PXUI is active as your default launcher"
                            else "Tap to set PXUI as your default Home app",
                        )
                    },
                    leadingContent = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    modifier = Modifier.clickable(onClick = onOpenDefaultLauncherSettings),
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Reset home layout") },
                    supportingContent = { Text("Restore default folders, dock pins, and customization") },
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
                        text = "Private by design: PXUI has no internet permission and stores every setting locally on your phone.",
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
                    text = "Pixel 11a Expressive · v1.2",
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
                        colors = listOf(
                            Color(0xFF2B1810),
                            Color(0xFF7B3E1C),
                            Color(0xFF3E261B),
                        ),
                    ),
                )
                .padding(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "LIVE PREVIEW · ${prefs.palettePreset.displayName.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color.White.copy(alpha = 0.84f),
                )

                if (prefs.showAtAGlance) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(0.64f)
                                .fillMaxSize(),
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardSurface,
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = prefs.locationLabel.ifBlank { "Current Location" },
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    color = palette.inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "68° Sunny",
                                    fontSize = 15.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.inkPrimary,
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(0.36f)
                                .fillMaxSize(),
                            shape = CircleShape,
                            color = palette.cardSurface,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (prefs.clock24Hour) "13:20" else "01:20",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Light,
                                    color = palette.clockDigits,
                                )
                            }
                        }
                    }
                }

                if (prefs.showQuickBar) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                        shape = CircleShape,
                        color = palette.cardSurface,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Search apps & web",
                                fontSize = 10.sp,
                                color = palette.inkSecondary,
                            )
                        }
                    }
                }

                if (prefs.showGeminiCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(0.45f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(2) {
                                Surface(
                                    modifier = Modifier.size(30.dp),
                                    shape = shape,
                                    color = palette.cardSurface,
                                ) {}
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(0.55f)
                                .height(34.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardSurface,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .background(palette.geminiHighlight, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Ask Gemini",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.onGeminiHighlight,
                                )
                            }
                        }
                    }
                }

                if (prefs.showDock) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        repeat(5) {
                            Surface(
                                modifier = Modifier.size(26.dp),
                                shape = shape,
                                color = palette.dockPlate,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(palette.dockIconTint, CircleShape),
                                    )
                                }
                            }
                        }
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
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(resolved.cardSurface)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                    ) {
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
                border = if (isSelected) androidx.compose.foundation.BorderStroke(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                ) else null,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.size(30.dp),
                        shape = previewShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
                    ) {}
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = shapeOption.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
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
        "Frosted" to 0.85f,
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
