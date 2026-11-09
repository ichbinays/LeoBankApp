package com.example.leobank.presentation.screens.home.animation

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp


fun Modifier.card3DFlipAnimation(
    progress: Float,
    travelPx: Float,
    scrollOffset: Int,
    density: Density
): Modifier = this.graphicsLayer {
    rotationY = 180f * progress
    translationY = -travelPx * progress - scrollOffset * progress
    cameraDistance = 300f * density.density
}

fun calculateCardMargin(
    progress: Float,
    restMargin: Dp = 16.dp,
    detailMargin: Dp = 23.dp
): Dp = lerp(restMargin, detailMargin, progress)
