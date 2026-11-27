package com.example.leobank.presentation.screens.savings

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoButton
import kotlinx.coroutines.launch

private data class RulePage(
    @RawRes val lottieRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int
)

private val rulePages = listOf(
    RulePage(R.raw.treasure, R.string.treasure_rule_1_title, R.string.treasure_rule_1_desc),
    RulePage(R.raw.goldcoin, R.string.treasure_rule_2_title, R.string.treasure_rule_2_desc),
    RulePage(R.raw.cashregister, R.string.treasure_rule_3_title, R.string.treasure_rule_3_desc)
)

private val Accent = Color(0xFFB497E7)

@Composable
fun TreasureRulesScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    val pagerState = rememberPagerState { rulePages.size }
    val scope = rememberCoroutineScope()
    val current = pagerState.currentPage
    val isLast = current == rulePages.lastIndex

    fun goTo(page: Int) {
        if (page in rulePages.indices) scope.launch { pagerState.animateScrollToPage(page) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        StoryProgressBars(
            count = rulePages.size,
            current = current,
            onSegmentClick = ::goTo,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        IconButton(onClick = onBackClick, modifier = Modifier.padding(start = 12.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Accent
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val page = pagerState.currentPage
                        goTo(if (offset.x < size.width * 0.3f) page - 1 else page + 1)
                    }
                }
        ) { page ->
            RulePageContent(rulePages[page])
        }

        LeoButton(
            text = stringResource(if (isLast) R.string.treasure_rules_start else R.string.treasure_rules_next),
            onClick = { if (isLast) onContinueClick() else goTo(current + 1) },
            containerColor = Accent,
            contentColor = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .height(52.dp)
        )
    }
}

@Composable
private fun StoryProgressBars(
    count: Int,
    current: Int,
    onSegmentClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            val fill by animateFloatAsState(
                targetValue = if (index <= current) 1f else 0f,
                animationSpec = tween(300),
                label = "storyFill"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        onSegmentClick(index)
                    }
                    .padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3A3A3C))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fill)
                            .background(Accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun RulePageContent(page: RulePage) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(page.lottieRes))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LottieAnimation(composition = composition, progress = { progress }, modifier = Modifier.size(220.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(page.titleRes),
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(page.descRes),
            color = Color(0xFFD1D1D6),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}
