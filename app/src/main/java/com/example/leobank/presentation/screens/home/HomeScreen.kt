package com.example.leobank.presentation.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.leobank.R
import com.example.leobank.presentation.components.HomeShimmerLoading
import com.example.leobank.presentation.components.card.CardDetailsContent
import com.example.leobank.presentation.components.card.FlippableCard
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 })
    val collapse = remember { mutableFloatStateOf(0f) }
    val isCardDetailVisible by homeViewModel.isCardDetailVisible.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !isCardDetailVisible,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 1) {
                MainDashboardContent(collapse = collapse, homeViewModel = homeViewModel)
            } else {
                RewardsScreenPlaceholder()
            }
        }

        if (!isCardDetailVisible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 55.5.dp)
                    .zIndex(10f)
                    .graphicsLayer {
                        alpha = if (pagerState.currentPage == 1)
                            (1f - collapse.floatValue * 2.5f).coerceIn(0f, 1f) else 1f
                    },
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(2) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(6.dp)
                            .background(
                                if (pagerState.currentPage == index) Color(0xFF9F8FED) else Color(0xFF303030),
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun MainDashboardContent(
    collapse: MutableFloatState,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    var isLoading by remember { mutableStateOf(true) }
    val lazyListState = rememberLazyListState()
    val sheet = rememberCardSheetState(lazyListState)
    val detailScroll = rememberScrollState()

    val monthAug = stringResource(R.string.month_aug)
    val currentHeaderDate = remember(lazyListState, monthAug) {
        derivedStateOf {
            when (lazyListState.firstVisibleItemIndex) {
                in 0..3 -> "BU GÜN"
                in 4..7 -> "21 SENTYABR"
                else -> "15 SENTYABR"
            }
        }
    }

    LaunchedEffect(sheet) {
        snapshotFlow { sheet.collapseProgress }.collect { collapse.floatValue = it }
    }

    LaunchedEffect(Unit) {
        delay(1500)
        isLoading = false
    }

    val detailVisible by remember { derivedStateOf { sheet.detailProgress > 0f } }
    val detailOpen by remember { derivedStateOf { sheet.detailProgress > 0.9f } }

    val density = LocalDensity.current
    val travelPx = with(density) { (HomeLayout.CardRestTop - HomeLayout.CardDetailTop).toPx() }

    LaunchedEffect(detailVisible) {
        homeViewModel.setCardDetailVisible(detailVisible)
    }

    BackHandler(enabled = detailVisible) {
        homeViewModel.setCardDetailVisible(false)
        sheet.close()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        DashboardHeader(sheet, detailScroll)

        FlippableCard(
            progress = { sheet.detailProgress },
            travelPx = travelPx,
            scrollOffset = { detailScroll.value },
            onCvvClick = {},
            restMargin = HomeLayout.CardMargin,
            modifier = Modifier
                .zIndex(0f)
                .offset(y = HomeLayout.CardRestTop)
        )

        if (detailVisible) {
            CardDetailsContent(
                scrollState = detailScroll,
                cardAreaHeight = 310.dp,
                onBlockCardClick = {},
                onReissueClick = {},
                onCreditLimitClick = {},
                onLimitsClick = {},
                onStatusClick = {},
                onPinChangeClick = {},
                onSecuritySettingsClick = {},
                onSubscriptionsClick = {},
                onStatementsClick = {},
                onAccountDetailsClick = {},
                modifier = Modifier
                    .zIndex(1f)
                    .graphicsLayer {
                        alpha = (sheet.detailProgress / 0.4f).coerceIn(0f, 1f)
                    }
            )
        }

        DashboardBottomSheet(
            sheet = sheet,
            lazyListState = lazyListState,
            currentDateText = currentHeaderDate.value,
            isLoading = isLoading,
            modifier = Modifier
                .zIndex(2f)
                .graphicsLayer {
                    alpha = (1f - sheet.detailProgress * 4f).coerceIn(0f, 1f)
                }
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(120.dp)
                .zIndex(3f)
                .graphicsLayer { alpha = sheet.detailProgress }
                .background(Brush.verticalGradient(listOf(Color.Transparent, DarkBackground)))
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .zIndex(4f)
                .graphicsLayer { alpha = ((sheet.detailProgress - 0.6f) / 0.4f).coerceIn(0f, 1f) }
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xFF2C2C2E))
                .clickable(enabled = detailOpen) {
                    homeViewModel.setCardDetailVisible(false)
                    sheet.close()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color(0xFFB085E1),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun DashboardHeader(sheet: CardSheetState, detailScroll: ScrollState) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HomeLayout.BalanceBoxHeight)
                .offset(y = HomeLayout.BalanceBoxTop)
                .graphicsLayer {
                    val c = sheet.collapseProgress
                    translationY = -HomeLayout.BalanceCollapseShift.toPx() * c
                    val s = 1f - (1f - HomeLayout.BalanceCollapseScale) * c
                    scaleX = s; scaleY = s
                    alpha = (1f - sheet.detailProgress * 2f).coerceIn(0f, 1f)
                },
            contentAlignment = Alignment.Center
        ) { BalanceView("0", ".00", "₼") }

        QuickActionsRow(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = HomeLayout.ActionsTop)
                .graphicsLayer {
                    val a = (1f - sheet.collapseProgress * 1.5f).coerceIn(0f, 1f)
                    alpha = a * (1f - sheet.detailProgress * 2f).coerceIn(0f, 1f)
                    val s = 1f - sheet.collapseProgress * 0.15f
                    scaleX = s; scaleY = s
                }
        )
    }
}

@Composable
fun QuickActionsRow(modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        QuickActionItem(Icons.Default.Add, stringResource(R.string.home_action_topup), Modifier.weight(1f))
        QuickActionItem(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.home_action_transfer), Modifier.weight(1f))
        QuickActionItem(Icons.Default.AccountBalanceWallet, stringResource(R.string.home_action_payments), Modifier.weight(1f))
    }
}

@Composable
private fun QuickActionItem(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(Color(0xFFAD86E0), CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = Color.Black, modifier = Modifier.size(28.dp)) }

        Spacer(Modifier.height(8.dp))

        Text(
            text = label,
            color = Color(0xFFE5E3E4),
            fontSize = 13.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(72.dp)
        )
    }
}

@Composable
fun BalanceView(integerPart: String, fractionalPart: String, currency: String) {
    Text(
        text = buildAnnotatedString {
            append(integerPart)
            withStyle(SpanStyle(fontSize = 20.sp)) {
                append(fractionalPart)
                append(" $currency")
            }
        },
        color = Color.White,
        fontSize = 40.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun DashboardBottomSheet(
    sheet: CardSheetState,
    lazyListState: LazyListState,
    currentDateText: String,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val dragState = rememberDraggableState { delta -> sheet.dragBy(delta) }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(0, sheet.offsetPx.roundToInt()) }
            .nestedScroll(sheet.nestedScrollConnection)
            .draggable(
                orientation = Orientation.Vertical,
                state = dragState,
                onDragStopped = { velocity -> sheet.settle(velocity) }
            ),
        color = Color(0xFF242424),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 24.dp)
                ) {
                    HomeShimmerLoading()
                }
            } else {
                TransactionHistory(lazyListState = lazyListState)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(Color(0xFF242424))
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentDateText,
                    color = DarkTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = DarkTextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = DarkTextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TransactionHistory(lazyListState: LazyListState) {
    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 50.dp, bottom = 120.dp)
    ) {
        stickyHeader {
            DateHeader("BU GÜN")
        }
        item {
            TransactionItemPlaceholder("Bravo", stringResource(R.string.home_category_grocery), "2.15")
        }
        item {
            TransactionItemPlaceholder(
                title = "Leo",
                subtitle = stringResource(R.string.home_promo_birthday),
                amount = "Bonus",
                isPromo = true
            )
        }

        stickyHeader {
            DateHeader("21 SENTYABR")
        }
        item {
            TransactionItemPlaceholder("Nar", "+994773939919", "1.00")
        }
        item {
            TransactionItemPlaceholder(
                title = "Bank of Baku",
                subtitle = "Transfer",
                amount = "3.21",
            )
        }

        stickyHeader {
            DateHeader("15 SENTYABR")
        }
        item {
            TransactionItemPlaceholder("Artim «Gələcəyə yatırım»", "Xəzinə", "100.00")
        }

        items(10) { index ->
            TransactionItemPlaceholder("Extra Shop $index", "Shopping", "$index.99", isIncome = index % 2 == 0)
        }
    }
}

@Composable
fun DateHeader(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF242424))
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = text,
            color =DarkTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun TransactionItemPlaceholder(
    title: String,
    subtitle: String,
    amount: String,
    isPromo: Boolean = false,
    isIncome: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFFCDA967), CircleShape),
            contentAlignment = Alignment.Center
        ) {
        }
        Spacer(Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color(0xFFE5E3E4), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = DarkTextSecondary, fontSize = 12.sp)
        }
        Text(
            text = buildAnnotatedString {
                val dot = amount.indexOf('.')
                if (dot >= 0) {
                    append(amount.substring(0, dot))
                    withStyle(SpanStyle(fontSize = 13.sp)) { append(amount.substring(dot)) }
                } else append(amount)
            },
            color = when {
                isPromo -> Color(0xFFB085E1)
                isIncome -> Color(0xFF05C050)
                else -> Color(0xFFE5E5E5)
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun RewardsScreenPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 60.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.rewards_title),
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.rewards_count, 19, 76),
            color = DarkTextSecondary,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.rewards_soon),
            color = DarkTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 100.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun HomeScreenPreview() {
    DarkTextSecondary
    HomeScreen()
}
