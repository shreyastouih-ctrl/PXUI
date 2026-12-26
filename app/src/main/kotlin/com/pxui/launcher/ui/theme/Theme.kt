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
import com.pxui.launcher.model.LauncherPalettePreset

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
    val previewAccent: Color,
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
    previewAccent = Color(0xFFE68A5C),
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
    previewAccent = Color(0xFFE68A5C),
)

private val SlateLightColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFFF3F6FC),
    innerTileSurface = Color(0xFFE2EAF6),
    geminiHighlight = Color(0xFFC2E7FF),
    onGeminiHighlight = Color(0xFF001D35),
    inkPrimary = Color(0xFF18202C),
    inkSecondary = Color(0xFF515E72),
    clockDigits = Color(0xFF28436B),
    dockPlate = Color(0xFFF3F6FC),
    dockIconTint = Color(0xFF254068),
    folderChipBackground = Color(0xFFD9E3F3),
    previewAccent = Color(0xFF4285F4),
)

private val SlateDarkColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFF1A202B),
    innerTileSurface = Color(0xFF262F3F),
    geminiHighlight = Color(0xFF1F4B70),
    onGeminiHighlight = Color(0xFFC2E7FF),
    inkPrimary = Color(0xFFE9EFFA),
    inkSecondary = Color(0xFFB3C0D4),
    clockDigits = Color(0xFFA8C7FA),
    dockPlate = Color(0xFF222A38),
    dockIconTint = Color(0xFFA8C7FA),
    folderChipBackground = Color(0xFF303B4F),
    previewAccent = Color(0xFF8AB4F8),
)

private val SageLightColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFFF4F8F4),
    innerTileSurface = Color(0xFFE3EFE5),
    geminiHighlight = Color(0xFFDCEFB2),
    onGeminiHighlight = Color(0xFF1C2910),
    inkPrimary = Color(0xFF19241B),
    inkSecondary = Color(0xFF526356),
    clockDigits = Color(0xFF2C5036),
    dockPlate = Color(0xFFF4F8F4),
    dockIconTint = Color(0xFF2A4D33),
    folderChipBackground = Color(0xFFD7E8DA),
    previewAccent = Color(0xFF34A853),
)

private val SageDarkColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFF19211B),
    innerTileSurface = Color(0xFF253228),
    geminiHighlight = Color(0xFF3B4E20),
    onGeminiHighlight = Color(0xFFDCEFB2),
    inkPrimary = Color(0xFFE9F3EB),
    inkSecondary = Color(0xFFB5C7B8),
    clockDigits = Color(0xFFA8DAB5),
    dockPlate = Color(0xFF212C24),
    dockIconTint = Color(0xFFA8DAB5),
    folderChipBackground = Color(0xFF314235),
    previewAccent = Color(0xFF81C995),
)

private val LavenderLightColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFFF9F4FC),
    innerTileSurface = Color(0xFFEEE4F7),
    geminiHighlight = Color(0xFFFFD8EC),
    onGeminiHighlight = Color(0xFF38102A),
    inkPrimary = Color(0xFF241A2C),
    inkSecondary = Color(0xFF63536E),
    clockDigits = Color(0xFF583873),
    dockPlate = Color(0xFFF9F4FC),
    dockIconTint = Color(0xFF51346B),
    folderChipBackground = Color(0xFFE5D7F2),
    previewAccent = Color(0xFF9E64D8),
)

private val LavenderDarkColors = Pixel11aExpressiveColors(
    cardSurface = Color(0xFF211B27),
    innerTileSurface = Color(0xFF302739),
    geminiHighlight = Color(0xFF5C2847),
    onGeminiHighlight = Color(0xFFFFD8EC),
    inkPrimary = Color(0xFFF3ECF9),
    inkSecondary = Color(0xFFC8BBD4),
    clockDigits = Color(0xFFDABAF8),
    dockPlate = Color(0xFF2B2333),
    dockIconTint = Color(0xFFDABAF8),
    folderChipBackground = Color(0xFF3D324A),
    previewAccent = Color(0xFFC58AF9),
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

fun resolveExpressivePalette(
    preset: LauncherPalettePreset,
    darkTheme: Boolean,
    dynamicColors: Pixel11aExpressiveColors,
    cardOpacity: Float = 1.0f,
): Pixel11aExpressiveColors {
    val base = when (preset) {
        LauncherPalettePreset.PIXEL_11A_WARM ->
            if (darkTheme) WarmDarkExpressiveColors else WarmLightExpressiveColors
        LauncherPalettePreset.WALLPAPER_DYNAMIC -> dynamicColors
        LauncherPalettePreset.MIDNIGHT_SLATE ->
            if (darkTheme) SlateDarkColors else SlateLightColors
        LauncherPalettePreset.SAGE_MINT ->
            if (darkTheme) SageDarkColors else SageLightColors
        LauncherPalettePreset.LAVENDER_DUSK ->
            if (darkTheme) LavenderDarkColors else LavenderLightColors
    }
    val alpha = cardOpacity.coerceIn(0.68f, 1.0f)
    return if (alpha < 0.99f) {
        base.copy(
            cardSurface = base.cardSurface.copy(alpha = alpha),
            dockPlate = base.dockPlate.copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
        )
    } else {
        base
    }
}

@Composable
fun PXUITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    useWarmExpressivePalette: Boolean = false,
    palettePreset: LauncherPalettePreset = LauncherPalettePreset.WALLPAPER_DYNAMIC,
    cardOpacity: Float = 0.88f,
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

    val effectivePreset = if (!useWarmExpressivePalette && palettePreset == LauncherPalettePreset.PIXEL_11A_WARM) {
        LauncherPalettePreset.WALLPAPER_DYNAMIC
    } else {
        palettePreset
    }

    val dynamicFallback = Pixel11aExpressiveColors(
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
        previewAccent = colorScheme.primary,
    )

    val expressiveColors = resolveExpressivePalette(
        preset = effectivePreset,
        darkTheme = darkTheme,
        dynamicColors = dynamicFallback,
        cardOpacity = cardOpacity,
    )

    CompositionLocalProvider(LocalPixel11aColors provides expressiveColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
