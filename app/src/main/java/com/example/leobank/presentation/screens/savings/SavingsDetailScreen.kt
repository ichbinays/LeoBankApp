package com.example.leobank.presentation.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R

@Composable
fun SavingsDetailScreen(
    topicId: String,
    onBackClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    val lottieResId = when (topicId) {
        "treasure" -> R.raw.treasure
        "interest" -> R.raw.goldcoin
        else -> R.raw.cashregister
    }

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieResId))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    val title = when (topicId) {
        "treasure" -> stringResource(R.string.savings_detail_treasure_title)
        "interest" -> stringResource(R.string.savings_detail_interest_title)
        else -> stringResource(R.string.savings_detail_deposit_title)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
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
                tint = Color(0xFF9D84EC),
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            when (topicId) {
                "treasure" -> TreasureDetailContent()
                "interest" -> InterestDetailContent()
                else -> DepositDetailContent()
            }
        }
    }
}

@Composable
private fun DepositDetailContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        DetailSectionItem(
            emoji = "🤓",
            text = stringResource(R.string.savings_detail_deposit_item1)
        )
        DetailSectionItem(
            emoji = "💳",
            text = stringResource(R.string.savings_detail_deposit_item2)
        )
        DetailSectionItem(
            emoji = "🏛️",
            text = stringResource(R.string.savings_detail_deposit_item3)
        )
        DetailSectionItem(
            emoji = "🔒",
            text = stringResource(R.string.savings_detail_deposit_item4)
        )
    }
}

@Composable
private fun TreasureDetailContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        DetailSectionItem(
            emoji = "🏝️",
            text = stringResource(R.string.savings_detail_treasure_item1)
        )
        DetailSectionItem(
            emoji = "💰",
            text = stringResource(R.string.savings_detail_treasure_item2)
        )
        DetailSectionItem(
            emoji = "⚙️",
            text = stringResource(R.string.savings_detail_treasure_item3)
        )
        DetailSectionItem(
            emoji = "💵",
            text = stringResource(R.string.savings_detail_treasure_item4)
        )
        DetailSectionItem(
            emoji = "🎯",
            text = stringResource(R.string.savings_detail_treasure_item5)
        )
        DetailSectionItem(
            emoji = "🔨",
            text = stringResource(R.string.savings_detail_treasure_item6)
        )
    }
}

@Composable
private fun InterestDetailContent() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        DetailSectionItem(
            emoji = "🫰",
            text = stringResource(R.string.savings_detail_interest_item1)
        )
        DetailSectionItem(
            emoji = "🗓️",
            text = stringResource(R.string.savings_detail_interest_item2)
        )

        DetailSectionCustom(
            emoji = "🤓",
            header = stringResource(R.string.savings_detail_interest_black_header),
            bullets = listOf(
                stringResource(R.string.savings_detail_interest_black_bullet1),
                stringResource(R.string.savings_detail_interest_black_bullet2),
                stringResource(R.string.savings_detail_interest_black_bullet3)
            )
        )

        DetailSectionCustom(
            emoji = "😎",
            header = stringResource(R.string.savings_detail_interest_prime_header),
            bullets = listOf(
                stringResource(R.string.savings_detail_interest_prime_bullet1),
                stringResource(R.string.savings_detail_interest_prime_bullet2)
            )
        )

        DetailSectionItem(
            emoji = "💡",
            text = stringResource(R.string.savings_detail_interest_tip)
        )
    }
}

@Composable
private fun DetailSectionItem(
    emoji: String,
    text: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 15.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun DetailSectionCustom(
    emoji: String,
    header: String,
    bullets: List<String>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp
        )
        Text(
            text = header,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 24.sp
        )
        bullets.forEach { bullet ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "• ",
                    color = Color.White,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
                Text(
                    text = bullet,
                    color = Color(0xFFE5E5EA),
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
