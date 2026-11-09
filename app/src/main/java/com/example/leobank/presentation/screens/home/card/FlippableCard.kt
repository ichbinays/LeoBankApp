package com.example.leobank.presentation.screens.home.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import com.example.leobank.presentation.components.LeoCard
import com.example.leobank.presentation.screens.home.animation.card3DFlipAnimation
import com.example.leobank.presentation.screens.home.animation.calculateCardMargin
import com.example.leobank.ui.theme.DarkTextSecondary

const val CARD_ASPECT = 1.586f
private val CardShape = RoundedCornerShape(28.dp)

@Composable
fun FlippableCard(
    progress: () -> Float,
    travelPx: Float,
    scrollOffset: () -> Int,
    cardData: CardUiModel = CardUiModel(),
    onCvvClick: () -> Unit = {},
    restMargin: Dp = 16.dp,
    detailMargin: Dp = 23.dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val p = progress()
    val showBack by remember { derivedStateOf { p > 0.5f } }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .card3DFlipAnimation(
                progress = p,
                travelPx = travelPx,
                scrollOffset = scrollOffset(),
                density = density
            )
            .layout { measurable, constraints ->
                val margin = calculateCardMargin(p, restMargin, detailMargin).roundToPx()
                val placeable = measurable.measure(
                    Constraints.fixedWidth(constraints.maxWidth - margin * 2)
                )
                layout(constraints.maxWidth, placeable.height) {
                    placeable.place(margin, 0)
                }
            }
    ) {
        if (showBack) {
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                CardBackFace(cardData = cardData, onCvvClick = onCvvClick)
            }
        } else {
            Box(Modifier.fillMaxWidth().aspectRatio(CARD_ASPECT)) {
                LeoCard(Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun CardBackFace(
    cardData: CardUiModel,
    onCvvClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(CARD_ASPECT)
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(Color(0xFF1B1B1B), Color(0xFF1A171B))))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CardShape)
    ) {
        Spacer(Modifier.height(23.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(0xFF353535))
        )

        Spacer(Modifier.height(27.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(19.dp)) {
                cardData.number.split(" ").forEach { group ->
                    Text(
                        text = group,
                        color = Color.White,
                        fontSize = 24.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy",
                tint = DarkTextSecondary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.height(28.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(35.dp)
        ) {
            Column {
                Box(Modifier.height(29.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = cardData.expiry,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "TARİX",
                    color = DarkTextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column {
                Box(
                    modifier = Modifier
                        .height(29.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2E2B2E))
                        .clickable(onClick = onCvvClick)
                        .padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = cardData.cvvHint, fontSize = 16.sp)
                }
                Text(
                    text = "CVV",
                    color = DarkTextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 3.dp)
                )
            }
        }
    }
}
