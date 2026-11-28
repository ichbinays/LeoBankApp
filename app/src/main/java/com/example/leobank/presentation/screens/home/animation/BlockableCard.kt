package com.example.leobank.presentation.screens.home.animation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R

private val CardBase = Color(0xFF1C1C1C)
private val AccentColor = Color(0xFFB79DF0)
private const val CLOSE_END = 0.55f

@Composable
fun BlockableCard(
    isBlocked: Boolean,
    onUnblockClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFlipped: Boolean = false,
    shape: Shape = RoundedCornerShape(28.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val progress = remember { Animatable(if (isBlocked) 1f else 0f) }

    LaunchedEffect(isBlocked) {
        progress.animateTo(
            targetValue = if (isBlocked) 1f else 0f,
            animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    val closing = (p / CLOSE_END).coerceIn(0f, 1f)
    val labelAlpha = ((p - CLOSE_END) / (1f - CLOSE_END)).coerceIn(0f, 1f)

    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1.586f)
            .clip(shape)
            .background(CardBase)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - closing * 0.85f },
            content = content
        )

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (isFlipped) rotationY = 180f
                }
        ) {
            Canvas(Modifier.fillMaxSize()) { drawPlates(closing) }

            if (closing > 0.5f) {
                if (isFlipped) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.5f)
                            .graphicsLayer {
                                alpha = labelAlpha
                                translationY = (1f - labelAlpha) * 12.dp.toPx()
                            }
                            .clickable(enabled = labelAlpha > 0.9f, onClick = onUnblockClick),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            stringResource(R.string.card_unblock_label),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Blocked",
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 18.dp, end = 20.dp)
                            .size(26.dp)
                    )
                }
            }
        }
    }
}

private fun edgePoints(width: Float, y: Float, notch: Float): List<Offset> {
    val halfWidth = width * 0.08f
    val points = mutableListOf(Offset(0f, y))
    listOf(0.30f, 0.70f).forEach { center ->
        val x = width * center
        points += Offset(x - halfWidth - notch, y)
        points += Offset(x - halfWidth, y + notch)
        points += Offset(x + halfWidth, y + notch)
        points += Offset(x + halfWidth + notch, y)
    }
    points += Offset(width, y)
    return points
}

private fun DrawScope.drawPlates(closing: Float) {
    if (closing <= 0f) return
    val w = size.width
    val h = size.height
    val gap = 2.dp.toPx()
    val travel = (h - gap) / 2f
    val topEdgeY = travel * closing
    val bottomEdgeY = h - travel * closing
    val notch = 10.dp.toPx() * closing

    val topEdge = edgePoints(w, topEdgeY, notch)
    val bottomEdge = edgePoints(w, bottomEdgeY, notch)

    val topPlate = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        topEdge.asReversed().forEach { lineTo(it.x, it.y) }
        close()
    }
    val bottomPlate = Path().apply {
        moveTo(0f, h)
        lineTo(w, h)
        bottomEdge.asReversed().forEach { lineTo(it.x, it.y) }
        close()
    }

    drawPath(
        topPlate,
        Brush.verticalGradient(listOf(Color(0xFF3D3D3D), Color(0xFF2A2A2A)), startY = 0f, endY = h / 2f)
    )
    drawPath(
        bottomPlate,
        Brush.verticalGradient(listOf(Color(0xFF262626), Color(0xFF181818)), startY = h / 2f, endY = h)
    )

    val line = Stroke(width = 1.dp.toPx())
    listOf(topEdge, bottomEdge).forEach { pts ->
        val edge = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(edge, Color.White.copy(alpha = 0.14f), style = line)
    }
}

@Composable
fun BlockedInfoBanner(visible: Boolean, text: String, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(350, delayMillis = 700)) +
                expandVertically(tween(450, delayMillis = 700)),
        exit = fadeOut(tween(200)) + shrinkVertically(tween(300))
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .border(1.5.dp, AccentColor, RoundedCornerShape(16.dp))
                .padding(14.dp)
        )
    }
}
