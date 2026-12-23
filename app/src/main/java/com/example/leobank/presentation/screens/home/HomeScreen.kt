package com.example.leobank.presentation.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.outlined.ShoppingBag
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.leobank.util.getLocalizedTransaction
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.leobank.presentation.components.TopSuccessBanner
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import java.math.BigDecimal
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import java.util.Calendar
import java.util.Date
import com.example.leobank.R
import com.example.leobank.presentation.components.HomeShimmerLoading
import com.example.leobank.presentation.components.LeoLoadingOverlay
import com.example.leobank.presentation.screens.home.animation.BlockedInfoBanner
import com.example.leobank.presentation.screens.home.card.CardDetailsContent
import com.example.leobank.presentation.screens.home.card.CardUiModel
import com.example.leobank.presentation.screens.home.card.FlippableCard
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkTextSecondary
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    onTopUpClick: () -> Unit = {},
    onTransferClick: () -> Unit = {},
    onOtherPaymentsClick: () -> Unit = {},
    onSavingsClick: () -> Unit = {}
) {
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 2 })
    val collapse = remember { mutableFloatStateOf(0f) }
    val uiState by homeViewModel.uiState.collectAsState()
    var selectedTxForDetail by remember { mutableStateOf<com.example.leobank.domain.model.Transaction?>(null) }

    val dotsAlpha = remember(collapse.floatValue, pagerState) {
        derivedStateOf {
            val pageAlpha = if (pagerState.currentPage == 1) {
                (1f - pagerState.currentPageOffsetFraction * 2f).coerceIn(0f, 1f)
            } else {
                (pagerState.currentPageOffsetFraction * 2f).coerceIn(0f, 1f)
            }
            val collapseAlpha = (1f - collapse.floatValue * 2f).coerceIn(0f, 1f)
            pageAlpha * collapseAlpha
        }
    }

    val homeColors = com.example.leobank.ui.theme.LeoTheme.colors
    val homeBgModifier = if (homeColors.isDark) {
        Modifier.background(homeColors.background)
    } else {
        Modifier.background(Brush.verticalGradient(homeColors.homeTopGradient))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(homeBgModifier)
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !uiState.isCardDetailVisible && selectedTxForDetail == null,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            if (page == 1) {
                MainDashboardContent(
                    uiState = uiState,
                    collapse = collapse,
                    homeViewModel = homeViewModel,
                    selectedTxForDetail = selectedTxForDetail,
                    onTxDetailChange = { selectedTxForDetail = it },
                    onTopUpClick = onTopUpClick,
                    onTransferClick = onTransferClick,
                    onOtherPaymentsClick = onOtherPaymentsClick,
                    onSavingsClick = onSavingsClick
                )
            } else {
                RewardsScreen()
            }
        }

        if (!uiState.isCardDetailVisible && selectedTxForDetail == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 55.5.dp)
                    .zIndex(10f)
                    .graphicsLayer { alpha = dotsAlpha.value },
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(2) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(6.dp)
                            .background(
                                if (pagerState.currentPage == index) colorResource(R.color.dot_selected) else colorResource(R.color.dot_unselected),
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
    uiState: HomeUiState,
    collapse: MutableFloatState,
    homeViewModel: HomeViewModel,
    selectedTxForDetail: com.example.leobank.domain.model.Transaction? = null,
    onTxDetailChange: (com.example.leobank.domain.model.Transaction?) -> Unit = {},
    onTopUpClick: () -> Unit = {},
    onTransferClick: () -> Unit = {},
    onOtherPaymentsClick: () -> Unit = {},
    onSavingsClick: () -> Unit = {}
) {
    val lazyListState = rememberLazyListState()
    val sheet = rememberCardSheetState(lazyListState)
    val detailScroll = rememberScrollState()

    val currentHeaderGroup by remember(uiState.groupedTransactions, lazyListState) {
        derivedStateOf {
            if (uiState.groupedTransactions.isEmpty()) return@derivedStateOf null

            val firstVisibleIndex = lazyListState.firstVisibleItemIndex
            var currentIndexCounter = 0

            for (group in uiState.groupedTransactions) {
                if (currentIndexCounter == firstVisibleIndex) {
                    return@derivedStateOf group
                }
                currentIndexCounter++

                val groupSize = group.transactions.size
                if (firstVisibleIndex < currentIndexCounter + groupSize) {
                    return@derivedStateOf group
                }
                currentIndexCounter += groupSize
            }
            uiState.groupedTransactions.firstOrNull()
        }
    }

    val dateTitleStr = formatDateTitle(currentHeaderGroup?.latestTimestamp, currentHeaderGroup?.date ?: "")
    val groupTotalStr = currentHeaderGroup?.totalAmount
    val currentDateText = if (!groupTotalStr.isNullOrEmpty()) "$dateTitleStr, $groupTotalStr" else dateTitleStr

    LaunchedEffect(sheet) {
        snapshotFlow { sheet.collapseProgress }.collect { collapse.floatValue = it }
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

    var lastValidNumber by remember { mutableStateOf("") }
    var lastValidExpiry by remember { mutableStateOf("") }
    var lastValidCvv by remember { mutableStateOf("") }

    if (uiState.card.cardNumber.isNotEmpty()) {
        lastValidNumber = uiState.card.cardNumber
    }
    if (uiState.card.expireDate.isNotEmpty()) {
        lastValidExpiry = uiState.card.expireDate
    }
    if (uiState.card.cvv.isNotEmpty()) {
        lastValidCvv = uiState.card.cvv
    }

    val cardModel = CardUiModel(
        number = if (lastValidNumber.isNotEmpty()) lastValidNumber else uiState.card.cardNumber.ifEmpty { "4098 5844 7831 1465" },
        expiry = if (lastValidExpiry.isNotEmpty()) lastValidExpiry else uiState.card.expireDate.ifEmpty { "12/28" },
        cvvHint = "😎👽",
        cvvCode = if (lastValidCvv.isNotEmpty()) lastValidCvv else uiState.card.cvv.ifEmpty { "409" },
        isBlocked = uiState.card.isBlocked
    )

    val clipboardManager = LocalClipboardManager.current
    var successMessage by remember { mutableStateOf<String?>(null) }
    val cardCopiedText = stringResource(R.string.card_number_copied)

    Box(modifier = Modifier.fillMaxSize()) {
        TopSuccessBanner(
            successMessage = successMessage,
            onDismiss = { successMessage = null },
            modifier = Modifier.zIndex(10f)
        )

        DashboardHeader(
            sheet = sheet,
            detailScroll = detailScroll,
            uiState = uiState,
            onTopUpClick = onTopUpClick,
            onTransferClick = onTransferClick,
            onOtherPaymentsClick = onOtherPaymentsClick
        )

        FlippableCard(
            progress = { sheet.detailProgress },
            travelPx = travelPx,
            scrollOffset = { detailScroll.value },
            cardData = cardModel,
            onCvvClick = {},
            onUnblockClick = { homeViewModel.toggleCardBlock() },
            onCopyClick = {
                val rawNumber = cardModel.number.ifEmpty { "4098 5844 7831 1465" }
                clipboardManager.setText(AnnotatedString(rawNumber))
                successMessage = cardCopiedText
            },
            restMargin = HomeLayout.CardMargin,
            modifier = Modifier
                .zIndex(if (detailVisible) 1.5f else 0f)
                .offset(y = HomeLayout.CardRestTop)
        )

        if (detailVisible) {
            CardDetailsContent(
                scrollState = detailScroll,
                cardAreaHeight = 310.dp,
                isBlocked = uiState.card.isBlocked,
                onBlockCardClick = { homeViewModel.toggleCardBlock() },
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

        val isSheetHidden = sheet.detailProgress > 0.05f
        DashboardBottomSheet(
            sheet = sheet,
            lazyListState = lazyListState,
            transactionsByDate = uiState.groupedTransactions,
            currentDateText = currentDateText,
            isLoading = uiState.isLoading,
            onTxClick = { onTxDetailChange(it) },
            modifier = Modifier
                .zIndex(2f)
                .graphicsLayer {
                    alpha = if (isSheetHidden) 0f else 1f
                }
                .then(if (isSheetHidden) Modifier.size(0.dp) else Modifier)
        )

        selectedTxForDetail?.let { tx ->
            com.example.leobank.presentation.components.TransactionDetailOverlay(
                transaction = tx,
                availableBalance = uiState.card.balance,
                onDismiss = { onTxDetailChange(null) },
                onGoToSavings = onSavingsClick,
                modifier = Modifier.zIndex(10f)
            )
        }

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
                .background(colorResource(R.color.close_button_bg))
                .clickable(enabled = detailOpen) {
                    homeViewModel.setCardDetailVisible(false)
                    sheet.close()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = colorResource(R.color.purple_accent),
                modifier = Modifier.size(28.dp)
            )
        }

        LeoLoadingOverlay(isLoading = uiState.isLoading)
    }
}

@Composable
fun DashboardHeader(
    sheet: CardSheetState,
    detailScroll: ScrollState,
    uiState: HomeUiState,
    onTopUpClick: () -> Unit = {},
    onTransferClick: () -> Unit = {},
    onOtherPaymentsClick: () -> Unit = {}
) {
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
        ) { BalanceView(uiState.card.balance, uiState.currency) }

        QuickActionsRow(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = HomeLayout.ActionsTop)
                .graphicsLayer {
                    val a = (1f - sheet.collapseProgress * 1.5f).coerceIn(0f, 1f)
                    alpha = a * (1f - sheet.detailProgress * 2f).coerceIn(0f, 1f)
                    val s = 1f - sheet.collapseProgress * 0.15f
                    scaleX = s; scaleY = s
                },
            onTopUpClick = onTopUpClick,
            onTransferClick = onTransferClick,
            onOtherPaymentsClick = onOtherPaymentsClick
        )
    }
}

@Composable
fun QuickActionsRow(
    modifier: Modifier = Modifier,
    onTopUpClick: () -> Unit = {},
    onTransferClick: () -> Unit = {},
    onOtherPaymentsClick: () -> Unit = {}
) {
    Row(modifier = modifier) {
        QuickActionItem(
            icon = Icons.Default.Add,
            label = stringResource(R.string.home_action_topup),
            modifier = Modifier.weight(1f),
            onClick = onTopUpClick
        )
        QuickActionItem(
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            label = stringResource(R.string.home_action_transfer),
            modifier = Modifier.weight(1f),
            onClick = onTransferClick
        )
        QuickActionItem(
            icon = Icons.Default.AccountBalanceWallet,
            label = stringResource(R.string.home_action_payments),
            modifier = Modifier.weight(1f),
            onClick = onOtherPaymentsClick
        )
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(com.example.leobank.ui.theme.LeoTheme.colors.actionButton, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = com.example.leobank.ui.theme.LeoTheme.colors.actionButtonIcon, modifier = Modifier.size(28.dp)) }

        Spacer(Modifier.height(8.dp))

        Text(
            text = label,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(72.dp)
        )
    }
}

@Composable
fun BalanceView(balance: BigDecimal, currency: String = "₼") {
    com.example.leobank.presentation.components.AnimatedSplitBalanceText(
        targetBalance = balance,
        mainFontSize = 40.sp,
        decimalFontSize = 20.sp,
        suffix = " $currency"
    )
}

@Composable
fun DashboardBottomSheet(
    sheet: CardSheetState,
    lazyListState: LazyListState,
    transactionsByDate: List<DateGroupData>,
    currentDateText: String,
    isLoading: Boolean,
    onTxClick: (com.example.leobank.domain.model.Transaction) -> Unit = {},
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
        color = com.example.leobank.ui.theme.LeoTheme.colors.surface,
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
            } else if (transactionsByDate.isEmpty()) {
                EmptyTransactionView()
            } else {
                TransactionHistory(
                    lazyListState = lazyListState,
                    transactionsByDate = transactionsByDate,
                    onTxClick = onTxClick
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .background(com.example.leobank.ui.theme.LeoTheme.colors.surface)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentDateText,
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionHistory(
    lazyListState: LazyListState,
    transactionsByDate: List<DateGroupData>,
    onTxClick: (com.example.leobank.domain.model.Transaction) -> Unit = {}
) {
    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 50.dp, bottom = 120.dp)
    ) {
        transactionsByDate.forEachIndexed { groupIndex, group ->
            if (groupIndex > 0) {
                stickyHeader {
                    DateHeader(
                        text = formatDateTitle(group.latestTimestamp, group.date),
                        rightText = group.totalAmount
                    )
                }
            }
            items(group.transactions.size) { index ->
                val rawTx = group.transactions[index]
                val tx = rawTx.getLocalizedTransaction(LocalContext.current)
                TransactionItemPlaceholder(
                    title = tx.title.ifEmpty { "Transaction" },
                    subtitle = tx.category.ifEmpty { "Payment" },
                    amount = String.format(Locale.US, "%.2f", tx.amount),
                    iconName = tx.iconName,
                    isPromo = tx.title == "Leo",
                    isIncome = tx.isIncome,
                    isDeclined = tx.isDeclined,
                    onClick = { onTxClick(tx) }
                )
            }
        }
    }
}

@Composable
fun EmptyTransactionView() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.payment))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(180.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_no_transactions),
            color = DarkTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun formatDateTitle(timestampMillis: Long?, fallbackDate: String = ""): String {
    if (timestampMillis == null) {
        return if (fallbackDate.isNotEmpty() && fallbackDate != "BU GÜN") fallbackDate else stringResource(R.string.date_today)
    }
    val date = Date(timestampMillis)
    val now = Calendar.getInstance()
    val txCal = Calendar.getInstance().apply { time = date }

    return if (now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == txCal.get(Calendar.DAY_OF_YEAR)
    ) {
        stringResource(R.string.date_today)
    } else {
        val day = txCal.get(Calendar.DAY_OF_MONTH)
        val monthRes = when (txCal.get(Calendar.MONTH)) {
            Calendar.JANUARY -> R.string.month_jan
            Calendar.FEBRUARY -> R.string.month_feb
            Calendar.MARCH -> R.string.month_mar
            Calendar.APRIL -> R.string.month_apr
            Calendar.MAY -> R.string.month_may
            Calendar.JUNE -> R.string.month_jun
            Calendar.JULY -> R.string.month_jul
            Calendar.AUGUST -> R.string.month_aug
            Calendar.SEPTEMBER -> R.string.month_sep
            Calendar.OCTOBER -> R.string.month_oct
            Calendar.NOVEMBER -> R.string.month_nov
            Calendar.DECEMBER -> R.string.month_dec
            else -> R.string.month_jan
        }
        "$day ${stringResource(monthRes)}".uppercase()
    }
}

@Composable
fun DateHeader(text: String, rightText: String? = null) {
    val displayText = if (rightText != null) "$text, $rightText" else text
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(com.example.leobank.ui.theme.LeoTheme.colors.surface)
            .padding(horizontal = 0.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = displayText,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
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
    iconName: String = "",
    isPromo: Boolean = false,
    isIncome: Boolean = false,
    isDeclined: Boolean = false,
    onClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val drawableResId = remember(iconName) {
        if (iconName.isNotEmpty()) {
            context.resources.getIdentifier(iconName, "drawable", context.packageName).takeIf { it != 0 } ?: 0
        } else {
            0
        }
    }

    val (vectorIcon, iconBgColor) = remember(iconName, subtitle, isIncome, title) {
        when {
            subtitle.contains("Xəzinə") || iconName == "ic_treasure" || title.contains("Artım") -> Icons.Outlined.ShoppingBag to Color(0xFFD4A359)
            isIncome || iconName == "ic_topup" -> Icons.Default.Add to Color(0xFF00BFA5)
            subtitle.contains("Ərzaq") || subtitle.contains("Groceries") -> Icons.Default.ShoppingCart to Color(0xFF10B981)
            subtitle.contains("Nəqliyyat") || subtitle.contains("Transport") -> Icons.Default.DirectionsCar to Color(0xFF3B82F6)
            subtitle.contains("Mobil") || subtitle.contains("Mobile") -> Icons.Default.Smartphone to Color(0xFF10B981)
            subtitle.contains("Restoran") || subtitle.contains("Restaurants") -> Icons.Default.Restaurant to Color(0xFFFF9500)
            subtitle.contains("Geyim") || subtitle.contains("Clothing") -> Icons.Default.Checkroom to Color(0xFFEC4899)
            subtitle.contains("Kitab") || subtitle.contains("Books") -> Icons.AutoMirrored.Filled.MenuBook to Color(0xFFA855F7)
            subtitle.contains("Kommunal") || subtitle.contains("Utilities") -> Icons.Default.Home to Color(0xFF0EA5E9)
            else -> Icons.AutoMirrored.Filled.ArrowForward to Color(0xFF9D84EC)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 11.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (drawableResId != 0) Color.Transparent else iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            if (drawableResId != 0) {
                Image(
                    painter = painterResource(id = drawableResId),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = vectorIcon,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary, fontSize = 12.sp)
        }
        Text(
            text = buildAnnotatedString {
                val cleanAmount = amount.removePrefix("-")
                val dot = cleanAmount.indexOf('.')
                if (dot >= 0) {
                    append(cleanAmount.substring(0, dot))
                    withStyle(SpanStyle(fontSize = 13.sp)) { append(cleanAmount.substring(dot)) }
                } else append(cleanAmount)
            },
            color = when {
                isDeclined -> colorResource(R.color.declined_red)
                isIncome -> colorResource(R.color.income_green)
                else -> com.example.leobank.ui.theme.LeoTheme.colors.textPrimary
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}



@Preview(showBackground = true, backgroundColor = 0xFF000000, device = "spec:width=411dp,height=891dp")
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}