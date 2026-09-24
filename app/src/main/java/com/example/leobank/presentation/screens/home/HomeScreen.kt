package com.example.leobank.presentation.screens.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoCard
import com.example.leobank.presentation.screens.home.components.HomeShimmerLoading
import com.example.leobank.presentation.screens.home.components.QuickActionsRow
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
import kotlinx.coroutines.delay

@Composable
fun HomeScreen() {
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(2) { index ->
                val color = if (pagerState.currentPage == index) Color(0xFFB085E1) else Color.DarkGray
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                        .background(color, RoundedCornerShape(4.dp))
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 1) {
                MainDashboardContent()
            } else {
                RewardsScreenPlaceholder()
            }
        }
    }
}

@Composable
fun MainDashboardContent() {
    var isLoading by remember { mutableStateOf(true) }
    val initialOffset = 340.dp
    val minOffset = 140.dp
    val maxOffset = 520.dp
    
    var offsetY by remember { mutableStateOf(initialOffset) }
    val animatedOffsetY by animateDpAsState(targetValue = offsetY, label = "offsetY")
    
    val scrollState = rememberScrollState()

    // Nested Scroll Connection to handle drag and internal scroll handoff
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // If scrolling UP and sheet is not at minOffset, move the sheet first
                val delta = available.y
                return if (delta < 0 && offsetY > minOffset) {
                    val newOffset = (offsetY + delta.dp).coerceIn(minOffset, maxOffset)
                    val consumed = (newOffset - offsetY).value
                    offsetY = newOffset
                    androidx.compose.ui.geometry.Offset(0f, consumed)
                } else {
                    Offset.Zero
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                // If scrolling DOWN and internal list can't scroll more, move the sheet down
                val delta = available.y
                return if (delta > 0 && scrollState.value == 0) {
                    val newOffset = (offsetY + delta.dp).coerceIn(minOffset, maxOffset)
                    val consumedValue = (newOffset - offsetY).value
                    offsetY = newOffset
                    androidx.compose.ui.geometry.Offset(0f, consumedValue)
                } else {
                    Offset.Zero
                }
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                // Snap on fling end
                offsetY = if (offsetY < (minOffset + maxOffset) / 2) minOffset else initialOffset
                return super.onPostFling(consumed, available)
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(2000)
        isLoading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BalanceView("0", ".93", "₼")
            QuickActionsRow()
        }

        LeoCard(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = 300.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = animatedOffsetY)
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        val newOffset = offsetY + delta.dp
                        offsetY = newOffset.coerceIn(minOffset, maxOffset)
                    },
                    onDragStopped = {
                        offsetY = if (offsetY < (minOffset + maxOffset) / 2) minOffset else initialOffset
                    }
                ),
            color = DarkSurface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(top = 24.dp, bottom = 100.dp)
            ) {
                if (isLoading) {
                    HomeShimmerLoading()
                } else {
                    TransactionHistory()
                }
            }
        }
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
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Surface(
            color = Color(0xFF1E3A3A),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = stringResource(R.string.rewards_ranking),
                color = Color(0xFF00FFF0),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
        
        Text(
            text = stringResource(R.string.rewards_soon),
            color = DarkTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 100.dp)
        )
    }
}

@Composable
fun BalanceView(integerPart: String, fractionalPart: String, currency: String) {
    Text(
        text = buildAnnotatedString {
            append(integerPart)
            withStyle(SpanStyle(fontSize = 24.sp)) {
                append(fractionalPart)
            }
            append(" $currency")
        },
        color = Color.White,
        fontSize = 48.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun TransactionHistory() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "21 ${stringResource(R.string.month_aug)}, 2.15 ₼",
                color = DarkTextSecondary,
                fontSize = 12.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = DarkTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = DarkTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        TransactionItemPlaceholder("Bravo", stringResource(R.string.home_category_grocery), "2.15")
        TransactionItemPlaceholder(
            title = "Leo",
            subtitle = stringResource(R.string.home_promo_birthday),
            amount = "Bonus",
            isPromo = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "19 ${stringResource(R.string.month_aug)}",
            color = DarkTextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        TransactionItemPlaceholder("Nar", "+994773939919", "1.00")
        TransactionItemPlaceholder("Bank of Baku", "Transfer", "3.21")
        
        // Extra items to test scrolling
        repeat(10) {
            TransactionItemPlaceholder("Extra Shop $it", "Shopping", "$it.99")
        }
    }
}

@Composable
fun TransactionItemPlaceholder(
    title: String,
    subtitle: String,
    amount: String,
    isPromo: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color(0xFF2C2C2E), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = DarkTextSecondary, fontSize = 13.sp)
        }
        Text(
            text = amount,
            color = if (isPromo) Color(0xFFB085E1) else Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
