package com.example.leobank.presentation.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R
import com.example.leobank.ui.theme.LeoTheme

@Composable
fun SavingsAboutScreen(
    onBackClick: () -> Unit = {},
    onTopicClick: (String) -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val colors = LeoTheme.colors

    val bgModifier = if (colors.isDark) {
        Modifier.background(colors.background)
    } else {
        Modifier.background(Brush.verticalGradient(colors.savingsTopGradient))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(bgModifier)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = colors.accent,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.savings_about_title),
            color = colors.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SavingsTopicCard(
                    title = stringResource(R.string.savings_about_topic_deposit),
                    lottieResId = R.raw.cashregister,
                    staticProgress = 0.4f,
                    onClick = { onTopicClick("deposit") },
                    modifier = Modifier.weight(1f)
                )

                SavingsTopicCard(
                    title = stringResource(R.string.savings_about_topic_treasure),
                    lottieResId = R.raw.treasure,
                    staticProgress = 0.3f,
                    onClick = { onTopicClick("treasure") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SavingsTopicCard(
                    title = stringResource(R.string.savings_about_topic_interest),
                    lottieResId = R.raw.goldcoin,
                    staticProgress = 0.9f,
                    onClick = { onTopicClick("interest") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SavingsTopicCard(
    title: String,
    lottieResId: Int,
    staticProgress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieResId))
    val colors = LeoTheme.colors

    Surface(
        modifier = modifier
            .height(170.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { staticProgress },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
