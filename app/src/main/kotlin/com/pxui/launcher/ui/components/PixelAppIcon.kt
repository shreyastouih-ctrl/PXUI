package com.pxui.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pxui.launcher.data.AppIconAssets
import com.pxui.launcher.model.InstalledApp
import com.pxui.launcher.model.LauncherIconShape
import com.pxui.launcher.ui.theme.LocalPixel11aColors
import com.pxui.launcher.ui.theme.pixelPressScale

private val PixelSquircleShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val c = w * 0.06f
    moveTo(w * 0.5f, 0f)
    cubicTo(w - c, 0f, w, c, w, h * 0.5f)
    cubicTo(w, h - c, w - c, h, w * 0.5f, h)
    cubicTo(c, h, 0f, h - c, 0f, h * 0.5f)
    cubicTo(0f, c, c, 0f, w * 0.5f, 0f)
    close()
}

/** Organic river-stone Pebble contour inspired by Material 3 Expressive icon masks. */
private val PixelPebbleShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.52f, h * 0.02f)
    cubicTo(w * 0.88f, h * 0.00f, w * 1.01f, h * 0.24f, w * 0.98f, h * 0.54f)
    cubicTo(w * 0.96f, h * 0.84f, w * 0.78f, h * 0.99f, w * 0.48f, h * 0.98f)
    cubicTo(w * 0.16f, h * 0.98f, w * 0.00f, h * 0.78f, w * 0.02f, h * 0.46f)
    cubicTo(w * 0.04f, h * 0.16f, w * 0.22f, h * 0.04f, w * 0.52f, h * 0.02f)
    close()
}

private val PixelRoundedSquareShape = RoundedCornerShape(16.dp)

/** Maps user-selected [LauncherIconShape] to its Compose [Shape]. */
fun launcherIconShapeToComposeShape(shape: LauncherIconShape): Shape = when (shape) {
    LauncherIconShape.CIRCLE -> CircleShape
    LauncherIconShape.SQUIRCLE -> PixelSquircleShape
    LauncherIconShape.PEBBLE -> PixelPebbleShape
    LauncherIconShape.ROUNDED_SQUARE -> PixelRoundedSquareShape
}

/**
 * Custom PXUI Pixel Expressive emblem matching the adaptive launcher icon: warm espresso backing,
 * cream squircle frame, four Pixel color tiles, and a crisp 4-point AI sparkle.
 */
@Composable
fun PxuiLogoMark(
    modifier: Modifier = Modifier,
    showContainer: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (showContainer) {
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF29201C), Color(0xFF141110)),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
                cornerRadius = CornerRadius(w * 0.28f, h * 0.28f),
            )
        }
        val frameInset = w * 0.14f
        val frameSize = w - frameInset * 2f
        drawRoundRect(
            color = Color(0xFFFFF8F5),
            topLeft = Offset(frameInset, frameInset),
            size = Size(frameSize, frameSize),
            cornerRadius = CornerRadius(frameSize * 0.30f, frameSize * 0.30f),
        )
        val pad = frameInset + frameSize * 0.14f
        val gap = frameSize * 0.08f
        val tile = (frameSize - frameSize * 0.28f - gap) / 2f
        val r = tile * 0.34f
        // Top-left: Pixel Blue
        drawRoundRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(pad, pad),
            size = Size(tile, tile),
            cornerRadius = CornerRadius(r, r),
        )
        // Top-right: Pixel Coral Red
        drawRoundRect(
            color = Color(0xFFEA4335),
            topLeft = Offset(pad + tile + gap, pad),
            size = Size(tile, tile),
            cornerRadius = CornerRadius(r, r),
        )
        // Bottom-left: Pixel Sage Green
        drawRoundRect(
            color = Color(0xFF34A853),
            topLeft = Offset(pad, pad + tile + gap),
            size = Size(tile, tile),
            cornerRadius = CornerRadius(r, r),
        )
        // Bottom-right: Pixel Warm Amber
        drawRoundRect(
            color = Color(0xFFFBBC04),
            topLeft = Offset(pad + tile + gap, pad + tile + gap),
            size = Size(tile, tile),
            cornerRadius = CornerRadius(r, r),
        )

        // Center 4-point sparkle cutout + espresso star
        val cx = w / 2f
        val cy = h / 2f
        val outerR = frameSize * 0.19f
        val innerR = frameSize * 0.06f
        val halo = Path().apply {
            moveTo(cx, cy - outerR * 1.24f)
            lineTo(cx + innerR * 1.35f, cy - innerR * 1.35f)
            lineTo(cx + outerR * 1.24f, cy)
            lineTo(cx + innerR * 1.35f, cy + innerR * 1.35f)
            lineTo(cx, cy + outerR * 1.24f)
            lineTo(cx - innerR * 1.35f, cy + innerR * 1.35f)
            lineTo(cx - outerR * 1.24f, cy)
            lineTo(cx - innerR * 1.35f, cy - innerR * 1.35f)
            close()
        }
        drawPath(halo, color = Color(0xFFFFF8F5))
        val star = Path().apply {
            moveTo(cx, cy - outerR)
            lineTo(cx + innerR, cy - innerR)
            lineTo(cx + outerR, cy)
            lineTo(cx + innerR, cy + innerR)
            lineTo(cx, cy + outerR)
            lineTo(cx - innerR, cy + innerR)
            lineTo(cx - outerR, cy)
            lineTo(cx - innerR, cy - innerR)
            close()
        }
        drawPath(star, color = Color(0xFF2D221E))
    }
}

/**
 * Renders a Pixel-style themed or full-color app icon supporting customizable icon shapes and
 * optional drop-shadowed workspace labels.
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
    iconShape: LauncherIconShape = LauncherIconShape.CIRCLE,
    iconSize: Dp = 54.dp,
    badgeCount: Int = 0,
    highlightRange: IntRange? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .pixelPressScale(interactionSource, pressedScale = 0.90f)
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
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
        Box(contentAlignment = Alignment.TopEnd) {
            PixelIconDisc(
                label = app.label,
                packageName = app.packageName,
                iconAssets = iconAssets,
                themed = themed,
                useSquirclePlate = useSquirclePlate,
                iconShape = iconShape,
                size = iconSize,
            )

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(if (badgeCount > 9) 18.dp else 13.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.surface,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (badgeCount > 1) {
                        Text(
                            text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            lineHeight = 8.sp,
                        )
                    }
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            val labelText = remember(app.label, highlightRange, primaryColor, onWallpaper) {
                if (highlightRange == null || highlightRange.first < 0 || highlightRange.last >= app.label.length) {
                    buildAnnotatedString { append(app.label) }
                } else {
                    buildAnnotatedString {
                        append(app.label.substring(0, highlightRange.first))
                        withStyle(
                            SpanStyle(
                                color = if (onWallpaper) Color.White else primaryColor,
                                fontWeight = FontWeight.Bold,
                            )
                        ) {
                            append(app.label.substring(highlightRange.first, highlightRange.last + 1))
                        }
                        if (highlightRange.last + 1 < app.label.length) {
                            append(app.label.substring(highlightRange.last + 1))
                        }
                    }
                }
            }
            Text(
                text = labelText,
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
    iconShape: LauncherIconShape = LauncherIconShape.CIRCLE,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPixel11aColors.current
    val monochromeFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    val plateShape = launcherIconShapeToComposeShape(iconShape)
    val plateColor = when {
        themed && useSquirclePlate -> palette.dockPlate
        themed -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val glyphTint = if (themed && useSquirclePlate) {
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
