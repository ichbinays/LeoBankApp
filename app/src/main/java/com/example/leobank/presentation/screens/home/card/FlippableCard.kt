package com.example.leobank.presentation.screens.home.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.presentation.components.LeoCard
import com.example.leobank.presentation.screens.home.animation.BlockableCard
import com.example.leobank.presentation.screens.home.animation.CvvRevealAnimation
import com.example.leobank.presentation.screens.home.animation.calculateCardMargin
import com.example.leobank.presentation.screens.home.animation.card3DFlipAnimation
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
    onUnblockClick: () -> Unit = {},
    onCopyClick: () -> Unit = {},
    restMargin: Dp = 16.dp,
    detailMargin: Dp = 23.dp,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val currentProgress = progress()
    val showBack = currentProgress > 0.5f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .card3DFlipAnimation(
                progress = progress,
                travelPx = travelPx,
                scrollOffset = scrollOffset,
                density = density
            )
            .layout { measurable, constraints ->
                val margin = calculateCardMargin(progress(), restMargin, detailMargin).roundToPx()
                val placeable = measurable.measure(
                    Constraints.fixedWidth(constraints.maxWidth - margin * 2)
                )
                layout(constraints.maxWidth, placeable.height) {
                    placeable.place(margin, 0)
                }
            }
    ) {
        BlockableCard(
            isBlocked = cardData.isBlocked,
            isFlipped = showBack,
            onUnblockClick = onUnblockClick
        ) {
            if (showBack) {
                Box(Modifier.graphicsLayer { rotationY = 180f }) {
                    CardBackFace(cardData = cardData, onCvvClick = onCvvClick, onCopyClick = onCopyClick)
                }
            } else {
                Box(Modifier.fillMaxWidth().aspectRatio(CARD_ASPECT)) {
                    LeoCard(Modifier.fillMaxSize(), isBlocked = cardData.isBlocked)
                }
            }
        }
    }
}

@Composable
fun CardBackFace(
    cardData: CardUiModel,
    onCvvClick: () -> Unit = {},
    onCopyClick: () -> Unit = {}
) {
    val formattedNumber = if (cardData.number.contains(" ")) {
        cardData.number
    } else {
        cardData.number.chunked(4).joinToString(" ")
    }.ifEmpty { "•••• •••• •••• ••••" }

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
                formattedNumber.split(" ").forEach { group ->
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
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onCopyClick() }
            )
        }

        Spacer(Modifier.height(28.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column {
                Box(Modifier.height(32.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        text = cardData.expiry.ifEmpty { "••/••" },
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "TARİX",
                    color = DarkTextSecondary,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column {
                var isCvvRevealed by remember { mutableStateOf(false) }
                CvvRevealAnimation(
                    isRevealed = isCvvRevealed,
                    cvvCode = cardData.cvvCode,
                    emojiHint = cardData.cvvHint,
                    onCvvClick = {
                        isCvvRevealed = !isCvvRevealed
                        onCvvClick()
                    }
                )
                Text(
                    text = "CVV",
                    color = DarkTextSecondary,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
