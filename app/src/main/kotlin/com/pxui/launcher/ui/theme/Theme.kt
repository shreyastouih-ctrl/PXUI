package com.pxui.launcher.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Pixel 11a Material 3 Expressive tonal surface tokens for home widgets, folders, and dock.
 */
@Immutable
data class Pixel11aExpressiveColors(
    val cardSurface: Color,
    val innerTileSurface: Color,
    val geminiHighlight: Color,
    val onGeminiHighlight: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val clockDigits: Color,
    val dockPlate: Color,
    val dockIconTint: Color,
    val folderChipBackground: Color,
)

private val WarmLightExpressiveColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFFFFF8F5),
    innerTileSurface = Color(0xFFFBECE6),
    geminiHighlight = Color(0xFFFCE9A8),
    onGeminiHighlight = Color(0xFF2D221E),
    inkPrimary = Color(0xFF2D221E),
    inkSecondary = Color(0xFF6B5952),
    clockDigits = Color(0xFF5D4B43),
    dockPlate = Color(0xFFFFF6F2),
    dockIconTint = Color(0xFF5C463D),
    folderChipBackground = Color(0xFFF5E3DC),
)

private val WarmDarkExpressiveColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFF241D1A),
    innerTileSurface = Color(0xFF342A26),
    geminiHighlight = Color(0xFF52441A),
    onGeminiHighlight = Color(0xFFFCE9A8),
    inkPrimary = Color(0xFFF6ECE8),
    inkSecondary = Color(0xFFCBBDB6),
    clockDigits = Color(0xFFE7D3CA),
    dockPlate = Color(0xFF2D2420),
    dockIconTint = Color(0xFFE7D3CA),
    folderChipBackground = Color(0xFF3F332E),
)

val LocalPixel11aColors = staticCompositionLocalOf { WarmLightExpressiveColors }

private val PixelDarkColorScheme = darkColorScheme(
    primary = PixelPrimaryDark,
    onPrimary = PixelOnPrimaryDark,
    primaryContainer = PixelPrimaryContainerDark,
    onPrimaryContainer = PixelOnPrimaryContainerDark,
    secondary = PixelSecondaryDark,
    onSecondary = PixelOnSecondaryDark,
    secondaryContainer = PixelSecondaryContainerDark,
    onSecondaryContainer = PixelOnSecondaryContainerDark,
    tertiary = PixelTertiaryDark,
    tertiaryContainer = PixelTertiaryContainerDark,
    background = PixelSurfaceDark,
    surface = PixelSurfaceDark,
    surfaceContainer = PixelSurfaceContainerDark,
    surfaceContainerHigh = PixelSurfaceContainerHighDark,
    onSurface = PixelOnSurfaceDark,
    onSurfaceVariant = PixelOnSurfaceVariantDark,
)

private val PixelLightColorScheme = lightColorScheme(
    primary = PixelPrimaryLight,
    onPrimary = PixelOnPrimaryLight,
    primaryContainer = PixelPrimaryContainerLight,
    onPrimaryContainer = PixelOnPrimaryContainerLight,
    secondary = PixelSecondaryLight,
    onSecondary = PixelOnSecondaryLight,
    secondaryContainer = PixelSecondaryContainerLight,
    onSecondaryContainer = PixelOnSecondaryContainerLight,
    tertiary = PixelTertiaryLight,
    tertiaryContainer = PixelTertiaryContainerLight,
    background = PixelSurfaceLight,
    surface = PixelSurfaceLight,
    surfaceContainer = PixelSurfaceContainerLight,
    surfaceContainerHigh = PixelSurfaceContainerHighLight,
    onSurface = PixelOnSurfaceLight,
    onSurfaceVariant = PixelOnSurfaceVariantLight,
)

@Composable
fun PXUITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    useWarmExpressivePalette: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> PixelDarkColorScheme
        else -> PixelLightColorScheme
    }

    val expressiveColors = when {
        useWarmExpressivePalette && darkTheme -> WarmDarkExpressiveColors
        useWarmExpressivePalette -> WarmLightExpressiveColors
        else -> Pixel11aExpressiveColors(
            cardSurface = colorScheme.surfaceContainerLowest,
            innerTileSurface = colorScheme.surfaceContainerLow,
            geminiHighlight = colorScheme.tertiaryContainer,
            onGeminiHighlight = colorScheme.onTertiaryContainer,
            inkPrimary = colorScheme.onSurface,
            inkSecondary = colorScheme.onSurfaceVariant,
            clockDigits = colorScheme.primary,
            dockPlate = colorScheme.surfaceContainerLowest,
            dockIconTint = colorScheme.onPrimaryContainer,
            folderChipBackground = colorScheme.primaryContainer.copy(alpha = 0.72f),
        )
    }

    CompositionLocalProvider(LocalPixel11aColors provides expressiveColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
