package com.example.veyra.components.animations

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun Modifier.playingTrackBackground(
    isCurrent: Boolean,
    accent: Color
): Modifier {

    if (!isCurrent) return this

    val transition = rememberInfiniteTransition(
        label = "PlayingTrackAnimation"
    )

    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "LightSweep"
    )

    return this.drawBehind {

        // Fond légèrement teinté en permanence.
        drawRect(
            color = accent.copy(alpha = 0.08f)
        )

        val halfWidth = size.width * 0.35f

        // Déplacement du halo de gauche à droite.
        val centerX = -halfWidth +
                (size.width + halfWidth * 2f) * progress.value

        val brush = Brush.linearGradient(
            0f to accent.copy(alpha = 0f),
            0.25f to accent.copy(alpha = 0.08f),
            0.5f to accent.copy(alpha = 0.24f),
            0.75f to accent.copy(alpha = 0.08f),
            1f to accent.copy(alpha = 0f),
            start = Offset(
                x = centerX - halfWidth,
                y = size.height
            ),
            end = Offset(
                x = centerX + halfWidth,
                y = 0f
            )
        )

        drawRect(brush = brush)
    }
}