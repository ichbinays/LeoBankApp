package com.example.leobank.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun StoryProgressBar(
    pageCount: Int,
    currentPage: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(2.dp)
                    .padding(horizontal = 3.dp)
                    .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(2.dp))
                    .clipToBounds()
            ) {
                val currentProgress = when {
                    index < currentPage -> 1f
                    index == currentPage -> progress
                    else -> 0f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(currentProgress)
                        .fillMaxHeight()
                        .background(Color.Black)
                )
            }
        }
    }
}
