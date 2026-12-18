package com.example.leobank.presentation.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

class ReceiptRevealShape(
    private val progress: Float,
    private val toothWidth: Dp,
    private val toothHeight: Dp,
    private val tilt: Dp = 120.dp
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val tw = with(density) { toothWidth.toPx() }
        val th = with(density) { toothHeight.toPx() }
        val tiltPx = with(density) { tilt.toPx() }

        val panel = zigZagTopPath(size, tw, th)
        if (progress >= 1f) return Outline.Generic(panel)

        val start = -(tiltPx + 2 * th)
        val offset = start + progress * (size.height - start)
        val edgeY = { x: Float -> offset + tiltPx * (1f - x / size.width) }

        val reveal = Path().apply {
            moveTo(0f, -TOP_OVERSHOOT)
            lineTo(size.width, -TOP_OVERSHOOT)
            lineTo(size.width, edgeY(size.width))
            var x = size.width
            var i = 0
            while (x > 0f) {
                x = maxOf(0f, x - tw / 2f)
                lineTo(x, edgeY(x) + if (i % 2 == 0) th else 0f)
                i++
            }
            close()
        }

        val result = Path.combine(PathOperation.Intersect, panel, reveal)
        return Outline.Generic(result)
    }

    private fun zigZagTopPath(size: Size, tw: Float, th: Float) = Path().apply {
        moveTo(0f, th)
        var x = 0f
        var up = true
        while (x < size.width) {
            x += tw / 2f
            lineTo(minOf(x, size.width), if (up) 0f else th)
            up = !up
        }
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }

    private companion object {
        const val TOP_OVERSHOOT = 1000f
    }
}
