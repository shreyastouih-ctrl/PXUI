package com.pxui.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.data.AppSearchEngine
import com.pxui.launcher.data.DrawerSection
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.DrawerCategory
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.model.LauncherIconSize
import kotlinx.coroutines.launch

/**
 * Full-screen translucent Material You Pixel App Drawer with:
 * - Sticky search bar + fuzzy matching + match highlighting + web/store quick search pills
 * - Smart category filter chips (All / Recent / Media / Tools / System)
 * - Fixed 5-icon Suggested row + divider
 * - Live notification dot badges + haptic A-Z letter scrubber
 */
@Composable
fun AppDrawerSheet(
    query: String,
    focusSearchOnOpen: Boolean,
    suggestedApps: List<InstalledApp>,
    sections: List<DrawerSection>,
    filteredApps: List<InstalledApp>,
    allVisibleApps: List<InstalledApp>,
    recentPackages: List<String>,
    iconCache: Map<AppKey, AppIconAssets>,
    badgeCounts: Map<String, Int> = emptyMap(),
    enableNotificationDots: Boolean = true,
    themedIcons: Boolean,
    columns: Int = 5,
    iconShape: LauncherIconShape = LauncherIconShape.CIRCLE,
    iconSize: LauncherIconSize = LauncherIconSize.STANDARD,
    onQueryChange: (String) -> Unit,
    onImeSearch: () -> Unit,
    onWebSearchQuery: (String) -> Unit = {},
    onPlayStoreQuery: (String) -> Unit = {},
    onAppClick: (InstalledApp) -> Unit,
    onAppLongClick: (InstalledApp) -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val columnCount = columns.coerceIn(4, 5)
    val drawerIconDp = iconSize.drawerDp.dp
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current
    var selectedCategory by remember { mutableStateOf(DrawerCategory.ALL) }

    LaunchedEffect(focusSearchOnOpen) {
        if (focusSearchOnOpen) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val isSearching = query.isNotBlank()
    val categoryApps = remember(allVisibleApps, selectedCategory, recentPackages) {
        AppSearchEngine.filterByCategory(allVisibleApps, selectedCategory, recentPackages)
    }
    val showSuggested = !isSearching && selectedCategory == DrawerCategory.ALL && suggestedApps.isNotEmpty()
    val activeSections = if (selectedCategory == DrawerCategory.ALL) {
        sections
    } else {
        remember(categoryApps) { AppSearchEngine.buildAlphabetSections(categoryApps) }
    }
    val letterIndexMap = remember(activeSections, showSuggested) {
        AppSearchEngine.buildLetterToGridIndex(activeSections, includeSuggestedHeader = showSuggested)
    }
    var scrubbedLetter by remember { mutableStateOf<String?>(null) }

    val drawerShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

    Surface(
        modifier = modifier.fillMaxSize(),
        shape = drawerShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.90f),
        tonalElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding(),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Pixel App Drawer top search pill
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onCloseClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to home",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search apps & web",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onImeSearch() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                        )
                    }

                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 14.dp),
                        )
                    }
                }
            }

            // Smart category filter chips
            if (!isSearching) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DrawerCategory.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                coroutineScope.launch { gridState.scrollToItem(0) }
                            },
                            label = { Text(category.displayName) },
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                val topMatch = filteredApps.firstOrNull()
                Text(
                    text = if (topMatch != null) {
                        "${filteredApps.size} match${if (filteredApps.size == 1) "" else "es"} · Enter launches ${topMatch.label}"
                    } else {
                        "No installed apps match \"$query\""
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp),
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columnCount),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = if (isSearching || activeSections.isEmpty()) 14.dp else 32.dp,
                        top = 4.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (isSearching) {
                        if (filteredApps.isNotEmpty()) {
                            items(filteredApps, key = { "search-${it.key.stableId}" }) { app ->
                                PixelAppTile(
                                    app = app,
                                    iconAssets = iconCache[app.key],
                                    themed = themedIcons,
                                    showLabel = true,
                                    onWallpaper = false,
                                    iconShape = iconShape,
                                    iconSize = drawerIconDp,
                                    badgeCount = if (enableNotificationDots) badgeCounts[app.packageName] ?: 0 else 0,
                                    highlightRange = AppSearchEngine.findHighlightRange(app.label, query),
                                    onClick = { onAppClick(app) },
                                    onLongClick = { onAppLongClick(app) },
                                )
                            }
                        }

                        // Predictive Web & Play Store search pills
                        item(span = { GridItemSpan(columnCount) }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, start = 4.dp, end = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                )
                                SearchActionPill(
                                    icon = Icons.Rounded.Public,
                                    label = "Search web for \"${query.trim()}\"",
                                    onClick = { onWebSearchQuery(query) },
                                )
                                SearchActionPill(
                                    icon = Icons.Rounded.Shop,
                                    label = "Find \"${query.trim()}\" in Play Store",
                                    onClick = { onPlayStoreQuery(query) },
                                )
                            }
                        }
                    } else {
                        if (showSuggested) {
                            item(span = { GridItemSpan(columnCount) }) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                ) {
                                    Text(
                                        text = "Suggested",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 10.dp, bottom = 8.dp),
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                    ) {
                                        for (i in 0 until 5) {
                                            val app = suggestedApps.getOrNull(i)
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
                                                        iconShape = iconShape,
                                                        iconSize = drawerIconDp,
                                                        badgeCount = if (enableNotificationDots) badgeCounts[app.packageName] ?: 0 else 0,
                                                        onClick = { onAppClick(app) },
                                                        onLongClick = { onAppLongClick(app) },
                                                    )
                                                } else {
                                                    Spacer(modifier = Modifier.size(drawerIconDp))
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                    )
                                }
                            }
                        }

                        if (activeSections.isEmpty()) {
                            item(span = { GridItemSpan(columnCount) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "No apps in ${selectedCategory.displayName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            activeSections.forEach { section ->
                                item(
                                    key = "header-${selectedCategory.name}-${section.letter}",
                                    span = { GridItemSpan(columnCount) },
                                ) {
                                    Text(
                                        text = section.letter,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 8.dp, top = 8.dp, bottom = 2.dp),
                                    )
                                }

                                items(
                                    items = section.apps,
                                    key = { "drawer-${selectedCategory.name}-${section.letter}-${it.key.stableId}" },
                                ) { app ->
                                    PixelAppTile(
                                        app = app,
                                        iconAssets = iconCache[app.key],
                                        themed = themedIcons,
                                        showLabel = true,
                                        onWallpaper = false,
                                        iconShape = iconShape,
                                        iconSize = drawerIconDp,
                                        badgeCount = if (enableNotificationDots) badgeCounts[app.packageName] ?: 0 else 0,
                                        onClick = { onAppClick(app) },
                                        onLongClick = { onAppLongClick(app) },
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isSearching && activeSections.isNotEmpty()) {
                    AlphabetScrubber(
                        letters = activeSections.map { it.letter },
                        activeLetter = scrubbedLetter,
                        onSelectLetter = { letter ->
                            if (letter != scrubbedLetter) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            scrubbedLetter = letter
                            letterIndexMap[letter]?.let { targetIdx ->
                                coroutineScope.launch { gridState.scrollToItem(targetIdx) }
                            }
                        },
                        onDragEnd = { scrubbedLetter = null },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 4.dp, top = 12.dp, bottom = 24.dp),
                    )
                }

                if (scrubbedLetter != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        tonalElevation = 6.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 44.dp)
                            .size(56.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = scrubbedLetter ?: "",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AlphabetScrubber(
    letters: List<String>,
    activeLetter: String?,
    onSelectLetter: (String) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var heightPx by remember { mutableIntStateOf(1) }

    fun letterAtOffset(y: Float): String {
        val ratio = (y / heightPx.toFloat()).coerceIn(0f, 0.9999f)
        val index = (ratio * letters.size).toInt().coerceIn(0, letters.lastIndex)
        return letters[index]
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(24.dp)
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .pointerInput(letters) {
                detectTapGestures(
                    onPress = { offset ->
                        onSelectLetter(letterAtOffset(offset.y))
                        tryAwaitRelease()
                        onDragEnd()
                    }
                )
            }
            .pointerInput(letters) {
                detectVerticalDragGestures(
                    onDragStart = { offset -> onSelectLetter(letterAtOffset(offset.y)) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        onSelectLetter(letterAtOffset(change.position.y))
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd,
                )
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        letters.forEach { letter ->
            val isActive = letter == activeLetter
            Text(
                text = letter,
                fontSize = 10.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .background(
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        },
                        shape = CircleShape,
                    )
                    .padding(horizontal = 3.dp),
            )
        }
    }
}
