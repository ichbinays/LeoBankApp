package com.example.leobank.presentation.screens.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import kotlinx.coroutines.launch

private const val PAGE_DURATION_MS = 5000L

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val current = onboardingPages[pagerState.currentPage]

    val progress = remember(pagerState.currentPage) { Animatable(0f) }
    var isPaused by remember { mutableStateOf(false) }

    fun goToPage(index: Int) {
        scope.launch { pagerState.scrollToPage(index) }
    }

    LaunchedEffect(pagerState.currentPage) {
        var elapsedMs = 0L
        var lastFrame = withFrameNanos { it }

        while (elapsedMs < PAGE_DURATION_MS) {
            val frameTime = withFrameNanos { it }
            val deltaMs = (frameTime - lastFrame) / 1_000_000
            lastFrame = frameTime

            if (!isPaused) {
                elapsedMs += deltaMs
                progress.snapTo((elapsedMs.toFloat() / PAGE_DURATION_MS).coerceIn(0f, 1f))
            }
        }

        if (pagerState.currentPage < onboardingPages.lastIndex) {
            goToPage(pagerState.currentPage + 1)
        } else {
            onFinish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(current.gradientTop, current.gradientBottom)))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                onboardingPages.indices.forEach { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .padding(horizontal = 3.dp)
                            .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(2.dp))
                            .clipToBounds()
                    ) {
                        val currentProgress = when {
                            index < pagerState.currentPage -> 1f
                            index == pagerState.currentPage -> progress.value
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

            Text(
                text = stringResource(id = current.titleResId),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 34.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-1).sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.Black,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 8.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = false,
                    key = { it },
                    beyondViewportPageCount = 0
                ) { pageIndex ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds(),
                        contentAlignment = Alignment.Center
                    ) {
                        val item = onboardingPages[pageIndex]
                        when (item.illustrationType) {
                            OnboardingIllustrationType.CARD -> CardIllustration()
                            OnboardingIllustrationType.CASHBACK -> CashbackIllustration()
                            OnboardingIllustrationType.SUPPORT -> SupportIllustration()
                            OnboardingIllustrationType.ANALYTICS -> AnalyticsIllustration()
                            OnboardingIllustrationType.SHAKE_TO_PAY -> ShakeToPayIllustration()
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .pointerInput(pagerState.currentPage) {
                                detectTapGestures(
                                    onPress = {
                                        isPaused = true
                                        try {
                                            awaitRelease()
                                        } finally {
                                            isPaused = false
                                        }
                                    },
                                    onLongPress = {
                                    },
                                    onTap = {
                                        if (pagerState.currentPage > 0) {
                                            goToPage(pagerState.currentPage - 1)
                                        }
                                    }
                                )
                            }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .pointerInput(pagerState.currentPage) {
                                detectTapGestures(
                                    onPress = {
                                        isPaused = true
                                        try {
                                            awaitRelease()
                                        } finally {
                                            isPaused = false
                                        }
                                    },
                                    onLongPress = {
                                    },
                                    onTap = {
                                        if (pagerState.currentPage < onboardingPages.lastIndex) {
                                            goToPage(pagerState.currentPage + 1)
                                        } else {
                                            onFinish()
                                        }
                                    }
                                )
                            }
                    )
                }
            }

            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.onboarding_btn_start),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}