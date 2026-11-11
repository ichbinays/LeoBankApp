package com.example.leobank.presentation.animation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Centralized Animation Specifications for LeoBank
 */
object LeoAnimationSpecs {
    // BottomSheet snapping animation spec (Spring with zero oscillation)
    val SheetSnapSpec: SpringSpec<Float> = spring(
        dampingRatio = 1.0f,
        stiffness = 400f
    )

    // Smooth UI transition spec
    val FastOutSlowInSpec: TweenSpec<Float> = tween(
        durationMillis = 300,
        easing = FastOutSlowInEasing
    )

    // Touch interaction spec
    val TouchBounceSpec: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    const val FADE_DURATION_MS = 250
}
