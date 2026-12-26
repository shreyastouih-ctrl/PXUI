package com.pxui.launcher.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Shared spring-based physics tokens modeled after the Pixel 11 Pro / Android 17 launcher feel.
 */
object PixelMotion {
    const val DEFAULT_DAMPING = 0.8f
    const val DEFAULT_STIFFNESS = 400f

    fun <T> springSpec(): SpringSpec<T> = spring(
        dampingRatio = DEFAULT_DAMPING,
        stiffness = DEFAULT_STIFFNESS,
    )

    val floatSpring: SpringSpec<Float> = spring(
        dampingRatio = DEFAULT_DAMPING,
        stiffness = DEFAULT_STIFFNESS,
    )
}

/**
 * Applies a subtle Pixel spring scale-down while [interactionSource] is pressed.
 */
@Composable
fun Modifier.pixelPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.92f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = PixelMotion.floatSpring,
        label = "pixel_press_scale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
