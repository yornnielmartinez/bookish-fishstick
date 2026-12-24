package dev.kubetv.core.designsystem.animation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset

/**
 * Shared 60/120 fps motion tokens used across Mobile and Android TV transitions.
 */
object KubeTvMotion {
    const val FAST_MS = 160
    const val STANDARD_MS = 260
    const val EMPHASIZED_MS = 380

    val focusSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    val offsetSpring = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    fun screenTransform(forward: Boolean = true): ContentTransform {
        val dir = if (forward) 1 else -1
        return (fadeIn(tween(STANDARD_MS)) +
            slideInHorizontally(animationSpec = offsetSpring) { width -> dir * (width / 12) } +
            scaleIn(initialScale = 0.97f, animationSpec = tween(STANDARD_MS))) togetherWith
            (fadeOut(tween(FAST_MS)) +
                slideOutHorizontally(animationSpec = tween(FAST_MS)) { width -> -dir * (width / 16) })
    }
}
