package com.example.leobank.presentation.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoLoadingOverlay
import com.example.leobank.ui.theme.LeoBankTheme

@Composable
fun SavingsScreen(
    onInfoClick: () -> Unit = {},
    onOpenDepositClick: () -> Unit = {},
    onCreateTreasureClick: () -> Unit = {},
    savingsViewModel: SavingsViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val uiState by savingsViewModel.uiState.collectAsState()

    val collapseProgress by remember {
        derivedStateOf {
            (scrollState.value.toFloat() / 200f).coerceIn(0f, 1f)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
        ) {
            SavingsHeader(
                collapseProgress = collapseProgress,
                onInfoClick = onInfoClick,
                onOpenDepositClick = onOpenDepositClick,
                onCreateTreasureClick = onCreateTreasureClick
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = Color(0xFF242426)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(scrollState)
                        .padding(bottom = 110.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    SavingsSection(
                        lottieResId = R.raw.cashregister,
                        title = stringResource(R.string.savings_title_deposits),
                        items = listOf(
                            "🤓" to stringResource(R.string.savings_deposits_desc_1),
                            "💳" to stringResource(R.string.savings_deposits_desc_2),
                            "🏛️" to stringResource(R.string.savings_deposits_desc_3),
                            "🔒" to stringResource(R.string.savings_deposits_desc_4)
                        )
                    )

                    HorizontalDivider(color = Color(0xFF333336), thickness = 0.8.dp)

                    SavingsSection(
                        lottieResId = R.raw.treasure,
                        title = stringResource(R.string.savings_title_treasures),
                        items = listOf(
                            "💰" to stringResource(R.string.savings_treasures_desc_1),
                            "👌" to stringResource(R.string.savings_treasures_desc_2),
                            "🤑" to stringResource(R.string.savings_treasures_desc_3)
                        )
                    )

                    HorizontalDivider(color = Color(0xFF333336), thickness = 0.8.dp)

                    SavingsSection(
                        lottieResId = R.raw.goldcoin,
                        title = stringResource(R.string.savings_title_interest),
                        items = listOf(
                            "💰" to stringResource(R.string.savings_interest_desc_1),
                            "👌" to stringResource(R.string.savings_interest_desc_2),
                            "🤑" to stringResource(R.string.savings_interest_desc_3)
                        )
                    )
                }
            }
        }

        // Fullscreen Screen Loading Overlay when entering Savings tab
        LeoLoadingOverlay(isLoading = uiState.isScreenLoading)
    }
}

@Composable
private fun SavingsHeader(
    collapseProgress: Float,
    onInfoClick: () -> Unit = {},
    onOpenDepositClick: () -> Unit = {},
    onCreateTreasureClick: () -> Unit = {}
) {
    val amountFontSize = (44f - (22f * collapseProgress)).sp
    val elementsAlpha = (1f - (collapseProgress * 2.2f)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(
                top = (16f - (10f * collapseProgress)).dp,
                bottom = (24f - (16f * collapseProgress)).dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Info Icon (i) Top Right
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (elementsAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .alpha(elementsAlpha)
                        .size(32.dp)
                        .clickable(enabled = elementsAlpha > 0.5f) { onInfoClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = Color(0xFFB497E7),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val amountAnnotated = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = amountFontSize, color = Color.White)) {
                append("0")
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = (amountFontSize.value * 0.58f).sp, color = Color.White)) {
                append(".00 ₼")
            }
        }

        Text(
            text = amountAnnotated,
            textAlign = TextAlign.Center
        )

        if (elementsAlpha > 0f) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(elementsAlpha),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.savings_amount_subtitle),
                    color = Color(0xFF8E8E93),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    SavingsActionButton(
                        icon = Icons.Default.Lock,
                        label = stringResource(R.string.savings_action_open_deposit),
                        onClick = onOpenDepositClick
                    )

                    Spacer(modifier = Modifier.width(44.dp))

                    SavingsActionButton(
                        icon = Icons.Default.Work,
                        label = stringResource(R.string.savings_action_create_treasure),
                        onClick = onCreateTreasureClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(62.dp),
            shape = CircleShape,
            color = Color(0xFF9E82DF)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp,
            maxLines = 2
        )
    }
}

@Composable
private fun SavingsSection(
    lottieResId: Int,
    title: String,
    items: List<Pair<String, String>>,
    clipSpec: LottieClipSpec? = null
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieResId))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        clipSpec = clipSpec,
        iterations = LottieConstants.IterateForever
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(180.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEach { (emoji, text) ->
                SavingsInfoItem(emoji = emoji, text = text)
            }
        }
    }
}

@Composable
private fun SavingsInfoItem(
    emoji: String,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = emoji,
            fontSize = 18.sp,
            modifier = Modifier.padding(end = 14.dp, top = 2.dp)
        )
        Text(
            text = text,
            color = Color(0xFFD1D1D6),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun SavingsScreenPreview() {
    LeoBankTheme {
        SavingsScreen()
    }
}
