package dev.kubetv.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kubetv.core.designsystem.animation.KubeTvMotion
import dev.kubetv.core.designsystem.theme.LocalIsTvMode
import dev.kubetv.core.designsystem.theme.LocalKubeTvColors

/**
 * High-framerate focusable card engineered for both Android TV D-pad / gamepad
 * navigation and mobile touch interactions:
 * - Scales smoothly via GPU `graphicsLayer` (no relayout jank at 60/120 fps).
 * - Renders a luminous focus ring halo on D-pad focus.
 * - Triggers subtle haptic micro-interactions on touch devices.
 * - Supports DPAD_CENTER / Enter / Gamepad A (`Key.ButtonA`) click activation.
 */
@Composable
fun FocusableTvCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    cornerRadius: Dp = 20.dp,
    focusedScale: Float = 1.055f,
    onFocused: (() -> Unit)? = null,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit,
) {
    val isTvMode = LocalIsTvMode.current
    val extendedColors = LocalKubeTvColors.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(isFocused) {
        if (isFocused) {
            onFocused?.invoke()
        }
    }

    val targetScale = when {
        isPressed -> 0.985f
        isFocused -> focusedScale
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = KubeTvMotion.focusSpring,
        label = "card_scale",
    )

    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.5.dp else 1.dp,
        animationSpec = tween(KubeTvMotion.FAST_MS),
        label = "card_border_width",
    )

    val borderColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else extendedColors.cardBorder.copy(alpha = 0.7f),
        animationSpec = tween(KubeTvMotion.FAST_MS),
        label = "card_border_color",
    )

    val haloAlpha by animateFloatAsState(
        targetValue = if (isFocused) 0.42f else 0f,
        animationSpec = tween(KubeTvMotion.STANDARD_MS),
        label = "card_halo_alpha",
    )

    val shape: Shape = RoundedCornerShape(cornerRadius)

    val triggerClick = {
        if (!isTvMode) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onClick()
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (haloAlpha > 0.01f) {
                    val radiusPx = cornerRadius.toPx() + 6.dp.toPx()
                    drawRoundRect(
                        color = accentColor.copy(alpha = haloAlpha),
                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                        style = Stroke(width = 10.dp.toPx()),
                    )
                }
            }
            .shadow(
                elevation = if (isFocused) 18.dp else 4.dp,
                shape = shape,
                ambientColor = if (isFocused) accentColor else Color.Black,
                spotColor = if (isFocused) accentColor else Color.Black,
            )
            .onPreviewKeyEvent { keyEvent ->
                val isConfirmKey = keyEvent.key == Key.DirectionCenter ||
                    keyEvent.key == Key.Enter ||
                    keyEvent.key == Key.NumPadEnter ||
                    keyEvent.key == Key.ButtonA
                if (isConfirmKey && keyEvent.type == KeyEventType.KeyUp) {
                    triggerClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = triggerClick,
            )
            .focusable(interactionSource = interactionSource),
        shape = shape,
        color = extendedColors.cardElevated,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isFocused) 0.22f else 0.08f),
                            MaterialTheme.colorScheme.surface,
                        ),
                    ),
                ),
        ) {
            content(isFocused)
        }
    }
}
