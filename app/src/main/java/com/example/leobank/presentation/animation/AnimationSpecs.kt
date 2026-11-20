package com.example.leobank.presentation.animation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween


object LeoAnimationSpecs {
    val SheetSnapSpec: SpringSpec<Float> = spring(
        dampingRatio = 1.0f,
        stiffness = 400f
    )

    val FastOutSlowInSpec: TweenSpec<Float> = tween(
        durationMillis = 300,
        easing = FastOutSlowInEasing
    )

    val TouchBounceSpec: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    const val FADE_DURATION_MS = 250
}
