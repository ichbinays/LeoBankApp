package com.example.leobank.presentation.screens.home

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class CardSheetState(
    val minPx: Float,
    val restPx: Float,
    val maxPx: Float,
    private val detailRangePx: Float,
    private val scope: CoroutineScope,
    private val listState: LazyListState
) {
    var offsetPx by mutableFloatStateOf(restPx)
        private set
    private var animJob: Job? = null

    val detailProgress: Float
        get() = ((offsetPx - restPx) / detailRangePx).coerceIn(0f, 1f)

    val collapseProgress: Float
        get() = ((restPx - offsetPx) / (restPx - minPx)).coerceIn(0f, 1f)

    fun dragBy(dy: Float): Float {
        animJob?.cancel()
        val new = (offsetPx + dy).coerceIn(minPx, maxPx)
        val consumed = new - offsetPx
        offsetPx = new
        return consumed
    }

    fun settle(velocity: Float) {
        val target = when {
            offsetPx > restPx -> {
                val pulledEnough = offsetPx > restPx + detailRangePx * 0.3f
                if (velocity > 1200f || (pulledEnough && velocity > -1200f)) maxPx else restPx
            }
            velocity < -1200f -> minPx
            velocity > 1200f -> restPx
            else -> if (offsetPx - minPx < restPx - offsetPx) minPx else restPx
        }
        animateTo(target, velocity)
    }

    fun close() = animateTo(restPx, 0f)

    private fun animateTo(target: Float, velocity: Float) {
        animJob?.cancel()
        animJob = scope.launch {
            animate(
                initialValue = offsetPx,
                targetValue = target,
                initialVelocity = velocity,
                animationSpec = spring(
                    dampingRatio = 1.0f,
                    stiffness = 400f
                )
            ) { value, _ -> offsetPx = value }
        }
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            if (available.y < 0f && offsetPx > minPx) Offset(0f, dragBy(available.y)) else Offset.Zero

        override fun onPostScroll(
            consumed: Offset, available: Offset, source: NestedScrollSource
        ): Offset {
            val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
            return if (available.y > 0f && atTop) Offset(0f, dragBy(available.y)) else Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            settle(available.y)
            return available
        }
    }
}

@Composable
fun rememberCardSheetState(listState: LazyListState): CardSheetState {
    val density = LocalDensity.current
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val scope = rememberCoroutineScope()
    return remember {
        CardSheetState(
            minPx = with(density) { HomeLayout.SheetMin.toPx() },
            restPx = with(density) { HomeLayout.SheetRest.toPx() },
            maxPx = with(density) { screenHeight.toPx() },
            detailRangePx = with(density) { 300.dp.toPx() },
            scope = scope,
            listState = listState
        )
    }
}

