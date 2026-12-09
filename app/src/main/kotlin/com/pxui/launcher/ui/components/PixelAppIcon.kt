package com.pxui.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.ui.theme.LocalPixel11aColors

private val Pixel11aSquircleDropShape = RoundedCornerShape(
    topStart = 24.dp,
    topEnd = 24.dp,
    bottomStart = 18.dp,
    bottomEnd = 18.dp,
)

/**
 * Renders a Pixel-style circular or Pixel 11a squircle-drop app icon, supporting Material You
 * monochrome themed-icon rendering and optional drop-shadowed workspace labels.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PixelAppTile(
    app: InstalledApp,
    iconAssets: AppIconAssets?,
    themed: Boolean,
    showLabel: Boolean = true,
    onWallpaper: Boolean = true,
    useSquirclePlate: Boolean = false,
    iconSize: Dp = 54.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        PixelIconDisc(
            label = app.label,
            packageName = app.packageName,
            iconAssets = iconAssets,
            themed = themed,
            useSquirclePlate = useSquirclePlate,
            size = iconSize,
        )

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = app.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = if (onWallpaper) {
                    TextStyle(
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.62f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 5f,
                        ),
                    )
                } else {
                    MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun PixelIconDisc(
    label: String,
    packageName: String,
    iconAssets: AppIconAssets?,
    themed: Boolean,
    size: Dp,
    useSquirclePlate: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current
    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    val plateShape = if (useSquirclePlate) Pixel11aSquircleDropShape else CircleShape
    val plateColor = when {
        themed && useSquirclePlate -> palette.dockPlate
        themed -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val glyphTint = if (useSquirclePlate) {
        palette.dockIconTint
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier.size(size),
        shape = plateShape,
        color = plateColor,
        tonalElevation = if (themed) 2.dp else 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            when {
                themed && iconAssets?.monochromeIcon != null -> {
                    Image(
                        bitmap = iconAssets.monochromeIcon,
                        contentDescription = label,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(glyphTint),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(size * 0.15f),
                    )
                }
                themed && iconAssets?.fullIcon != null -> {
                    Image(
                        bitmap = iconAssets.fullIcon,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        colorFilter = monochromeFilter,
                        alpha = 0.86f,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(size * 0.12f)
                            .clip(plateShape),
                    )
                }
                iconAssets?.fullIcon != null -> {
                    Image(
                        bitmap = iconAssets.fullIcon,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(plateShape),
                    )
                }
                else -> {
                    val accent = remember(packageName, themed) {
                        if (themed) null else fallbackIconColor(packageName)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = accent ?: plateColor,
                                shape = plateShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (size.value * 0.40f).sp,
                                color = if (themed) glyphTint else Color.White,
                            ),
                        )
                    }
                }
            }
        }
    }
}

private fun fallbackIconColor(seed: String): Color {
    val palette = listOf(
        Color(0xFF1A73E8),
        Color(0xFF1E8E3E),
        Color(0xFFD93025),
        Color(0xFFF9AB00),
        Color(0xFF9334E6),
        Color(0xFF00897B),
        Color(0xFFE8710A),
        Color(0xFF3949AB),
    )
    val index = (seed.hashCode() and Int.MAX_VALUE) % palette.size
    return palette[index]
}
