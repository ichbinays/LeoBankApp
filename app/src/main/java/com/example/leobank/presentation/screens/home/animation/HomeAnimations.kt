package com.example.leobank.presentation.screens.home.animation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

fun Modifier.card3DFlipAnimation(
    progress: () -> Float,
    travelPx: Float,
    scrollOffset: () -> Int,
    density: Density
): Modifier = this.graphicsLayer {
    val p = progress()
    rotationY = 180f * p
    translationY = -travelPx * p - scrollOffset() * p
    cameraDistance = 300f * density.density
}

fun calculateCardMargin(
    progress: Float,
    restMargin: Dp = 16.dp,
    detailMargin: Dp = 23.dp
): Dp = lerp(restMargin, detailMargin, progress)

/**
 * Leobank CVV Sticker Fall Animation:
 * Background layer displays white CVV text (matching expiry date font & style).
 * Foreground layer displays emoji sticker pill (😎👽) that falls down like a sticker when tapped.
 */
@Composable
fun CvvRevealAnimation(
    isRevealed: Boolean,
    cvvCode: String,
    emojiHint: String = "😎👽",
    onCvvClick: () -> Unit
) {
    val transition = updateTransition(targetState = isRevealed, label = "LeobankStickerFallTransition")

    val fallProgress by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 500, easing = LinearOutSlowInEasing)
            } else {
                tween(durationMillis = 400, easing = FastOutSlowInEasing)
            }
        },
        label = "FallProgress"
    ) { revealed -> if (revealed) 1f else 0f }

    val stickerY = fallProgress * 65f
    val stickerRotation = sin(fallProgress * PI.toFloat()) * 20f
    val stickerAlpha = (1f - fallProgress * 1.2f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier.height(32.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val displayCvv = cvvCode.ifEmpty { "***" }
        Text(
            text = displayCvv,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onCvvClick)
        )

        if (stickerAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .offset(x = (-3).dp)
                    .graphicsLayer {
                        translationY = stickerY
                        rotationZ = stickerRotation
                        alpha = stickerAlpha
                    }
                    .clip(CircleShape)
                    .background(Color(0xFF2E2B2E))
                    .clickable(onClick = onCvvClick)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emojiHint.ifEmpty { "😎👽" },
                    fontSize = 16.sp
                )
            }
        }
    }
}
