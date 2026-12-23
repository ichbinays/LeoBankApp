package com.example.leobank.presentation.screens.invest

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.leobank.R
import com.example.leobank.domain.model.HomeSuggestions
import com.example.leobank.domain.model.Instrument
import com.example.leobank.presentation.components.LeoButton
import java.math.BigDecimal
import com.example.leobank.presentation.components.LeoLoadingIndicator
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.util.InvestUiStateWrapper
import com.example.leobank.presentation.util.formatMoney
import com.example.leobank.presentation.util.formatPercent
import com.example.leobank.presentation.util.formatUsd
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.InvestAccent
import com.example.leobank.ui.theme.InvestBannerBg
import com.example.leobank.ui.theme.InvestCardBg
import com.example.leobank.ui.theme.InvestMuted
import com.example.leobank.ui.theme.InvestNegative
import com.example.leobank.ui.theme.InvestPositive
import com.example.leobank.ui.theme.InvestSheetBg
import com.example.leobank.ui.theme.LeoTheme

private val ExpandedDetailsHeight = 160.dp

@Composable
fun InvestScreen(
    modifier: Modifier = Modifier,
    onInfoClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    viewModel: InvestViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selectedInstrument by remember { mutableStateOf<Instrument?>(null) }

    val density = LocalDensity.current
    val maxCollapsePx = with(density) { ExpandedDetailsHeight.toPx() }
    var collapsePx by remember { mutableFloatStateOf(0f) }
    val fraction = (collapsePx / maxCollapsePx).coerceIn(0f, 1f)

    val collapseConnection = remember(maxCollapsePx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && collapsePx < maxCollapsePx) {
                    val new = (collapsePx - available.y).coerceAtMost(maxCollapsePx)
                    val used = new - collapsePx
                    collapsePx = new
                    return Offset(0f, -used)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset, available: Offset, source: NestedScrollSource
            ): Offset {
                if (available.y > 0f && collapsePx > 0f) {
                    val new = (collapsePx - available.y).coerceAtLeast(0f)
                    val used = collapsePx - new
                    collapsePx = new
                    return Offset(0f, used)
                }
                return Offset.Zero
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        val investColors = LeoTheme.colors
        val investBgModifier = if (investColors.isDark) {
            Modifier.background(investColors.background)
        } else {
            Modifier.background(Brush.verticalGradient(investColors.investTopGradient))
        }

        Column(
            modifier
                .fillMaxSize()
                .then(investBgModifier)
                .statusBarsPadding()
                .nestedScroll(collapseConnection)
        ) {
            if (state.searchActive) {
                SearchField(state.query, viewModel::onQueryChange, viewModel::onSearchToggle)
            } else {
                TopBar(
                    balance = state.balance,
                    collapseFraction = fraction,
                    onInfo = onInfoClick,
                    onBell = onNotificationsClick,
                    onSearch = viewModel::onSearchToggle
                )
                ExpandedBalance(
                    state = state,
                    heightDp = with(density) { (maxCollapsePx - collapsePx).toDp() },
                    fraction = fraction
                )
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = LeoTheme.colors.surface,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            ) {
                Column {
                    InvestTabs(state.tab, viewModel::onTabSelected)
                    when (state.tab) {
                        InvestTab.PORTFOLIO -> PortfolioContent(
                            home = state.home,
                            logos = state.logos,
                            onItemShown = viewModel::onItemShown,
                            onItemClick = { selectedInstrument = it },
                            onRetry = viewModel::retry
                        )
                        else -> InstrumentList(
                            state = state,
                            onItemShown = viewModel::onItemShown,
                            onItemClick = { selectedInstrument = it },
                            onLoadMore = viewModel::loadNextPage,
                            onRetry = viewModel::retry
                        )
                    }
                }
            }
        }

        selectedInstrument?.let { inst ->
            InstrumentDetailSheet(
                instrument = inst,
                logoUrl = state.logos[inst.apiSymbol],
                onDismiss = { selectedInstrument = null }
            )
        }

        TopErrorBanner(
            errorMessage = state.errorMessageResId?.let { stringResource(it) },
            onDismiss = viewModel::dismissError
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstrumentDetailSheet(
    instrument: Instrument,
    logoUrl: String?,
    onDismiss: () -> Unit
) {
    val colors = LeoTheme.colors
    val bgGradient = if (colors.isDark) {
        listOf(Color(0xFF2C2C2E), Color(0xFF191919))
    } else {
        colors.investTopGradient
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.Transparent,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = if (colors.isDark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.3f)
            )
        },
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Brush.verticalGradient(bgGradient))
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                InstrumentLogo(instrument = instrument, logoUrl = logoUrl, size = 72.dp)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = instrument.name,
                    color = colors.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = instrument.symbol,
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = formatUsd(instrument.price),
                    color = colors.textPrimary,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                ChangeText(percent = instrument.changePercent)

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LeoButton(
                        text = stringResource(R.string.invest_buy_amount_format, "").replace("50₼ dəyərində", "Almaq").replace("Buy 50$ worth of", "Buy").trim(),
                        onClick = onDismiss,
                        containerColor = colors.actionButton,
                        contentColor = colors.actionButtonIcon,
                        modifier = Modifier.weight(1f).height(52.dp)
                    )

                    LeoButton(
                        text = stringResource(R.string.invest_retry).replace("Yenidən", "Satmaq").replace("Retry", "Sell"),
                        onClick = onDismiss,
                        containerColor = colors.iconTileBg,
                        contentColor = colors.textPrimary,
                        modifier = Modifier.weight(1f).height(52.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BalanceText(amount: BigDecimal, dollarsSize: TextUnit, centsSize: TextUnit) {
    val text = formatMoney(amount)
    val dollars = text.substringBeforeLast('.')
    val cents = "." + text.substringAfterLast('.')
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontSize = dollarsSize, fontWeight = FontWeight.Bold)) { append(dollars) }
            withStyle(SpanStyle(fontSize = centsSize, fontWeight = FontWeight.Medium)) { append(cents) }
        },
        color = LeoTheme.colors.textPrimary
    )
}

@Composable
private fun TopBar(
    balance: BigDecimal,
    collapseFraction: Float,
    onInfo: () -> Unit,
    onBell: () -> Unit,
    onSearch: () -> Unit
) {
    Box(Modifier.fillMaxWidth().height(56.dp)) {
        Box(
            Modifier.align(Alignment.Center).graphicsLayer { alpha = collapseFraction }
        ) { BalanceText(balance, 24.sp, 14.sp) }

        Row(Modifier.align(Alignment.CenterEnd).padding(horizontal = 8.dp)) {
            IconButton(onInfo) { Icon(Icons.Default.Info, stringResource(R.string.invest_info_desc), tint = InvestAccent) }
            IconButton(onBell) { Icon(Icons.Default.Notifications, stringResource(R.string.invest_notifications_desc), tint = InvestAccent) }
            IconButton(onSearch) { Icon(Icons.Default.Search, stringResource(R.string.invest_search_desc), tint = InvestAccent) }
        }
    }
}

@Composable
private fun ExpandedBalance(
    state: InvestUiState,
    heightDp: Dp,
    fraction: Float
) {
    Box(
        Modifier.fillMaxWidth().height(heightDp).clipToBounds(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .requiredHeight(ExpandedDetailsHeight)
                .graphicsLayer { alpha = 1f - fraction },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BalanceText(state.balance, 52.sp, 26.sp)
            Spacer(Modifier.height(8.dp))
            SummaryRow(stringResource(R.string.invest_invested), formatMoney(state.invested))
            SummaryRow(stringResource(R.string.invest_earned), formatMoney(state.earned))
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row {
        Text(label, color = InvestMuted, fontSize = 14.sp, modifier = Modifier.width(104.dp))
        Text(value, color = LeoTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onClose: () -> Unit) {
    val colors = LeoTheme.colors
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.invest_search_placeholder), color = colors.textSecondary) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = colors.accent) },
        trailingIcon = {
            IconButton(onClose) { Icon(Icons.Default.Close, stringResource(R.string.invest_close_desc), tint = colors.accent) }
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = if (colors.isDark) InvestCardBg else colors.divider,
            focusedContainerColor = if (colors.isDark) InvestCardBg else colors.iconTileBg,
            unfocusedContainerColor = if (colors.isDark) InvestCardBg else colors.iconTileBg,
            cursorColor = colors.accent
        ),
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    )
}

@Composable
private fun InvestTabs(selected: InvestTab, onSelect: (InvestTab) -> Unit) {
    val tabs = listOf(
        InvestTab.PORTFOLIO to stringResource(R.string.invest_tab_portfolio),
        InvestTab.STOCKS to stringResource(R.string.invest_tab_stocks),
        InvestTab.CRYPTO to stringResource(R.string.invest_tab_crypto),
        InvestTab.FUNDS to stringResource(R.string.invest_tab_funds)
    )
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (tab, title) ->
            val isSelected = tab == selected
            Box(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) LeoTheme.colors.actionButton else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    title,
                    color = if (isSelected) LeoTheme.colors.actionButtonIcon else InvestMuted,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun PortfolioContent(
    home: InvestUiStateWrapper<HomeSuggestions>,
    logos: Map<String, String>,
    onItemShown: (Instrument) -> Unit,
    onItemClick: (Instrument) -> Unit,
    onRetry: () -> Unit,
    onCourseClick: () -> Unit = {}
) {
    when (home) {
        InvestUiStateWrapper.Loading -> LoadingView()
        is InvestUiStateWrapper.Error -> EmptyView(stringResource(R.string.invest_data_load_error))
        is InvestUiStateWrapper.Success -> LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 160.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { CourseBanner(onCourseClick) }

            if (home.data.startingStocks.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.invest_starting_stocks_title)) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        home.data.startingStocks.forEach { stock ->
                            StartingStockCard(stock, logos[stock.apiSymbol], onItemShown, onItemClick, Modifier.weight(1f))
                        }
                    }
                }
            }

            if (home.data.topPicks.isNotEmpty()) {
                item { SectionTitle(stringResource(R.string.invest_top_picks_title)) }
                items(home.data.topPicks.chunked(2)) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { pick ->
                            TopPickCard(pick, logos[pick.apiSymbol], onItemShown, onItemClick, Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun InstrumentList(
    state: InvestUiState,
    onItemShown: (Instrument) -> Unit,
    onItemClick: (Instrument) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    when (val status = state.listStatus) {
        ListStatus.Loading -> LoadingView()
        is ListStatus.Error -> EmptyView(stringResource(R.string.invest_no_results))
        ListStatus.Content ->
            if (state.items.isEmpty()) EmptyView(stringResource(R.string.invest_no_results))
            else InstrumentItems(state, onItemShown, onItemClick, onLoadMore)
    }
}

@Composable
private fun InstrumentItems(
    state: InvestUiState,
    onItemShown: (Instrument) -> Unit,
    onItemClick: (Instrument) -> Unit,
    onLoadMore: () -> Unit
) {
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 5
        }
    }
    LaunchedEffect(nearEnd, state.items.size) { if (nearEnd) onLoadMore() }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 160.dp)
    ) {
        itemsIndexed(state.items, key = { _, item -> item.apiSymbol }) { index, item ->
            val previous = state.items.getOrNull(index - 1)
            if (state.query.isBlank() && previous?.isFeatured == true && !item.isFeatured) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = InvestCardBg)
            }
            InstrumentRow(item, state.logos[item.apiSymbol], onItemShown, onItemClick)
        }
        if (state.isLoadingMore) {
            item {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    LeoLoadingIndicator(size = 60.dp)
                }
            }
        }
        state.loadMoreError?.let { message ->
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(message, color = InvestMuted, fontSize = 13.sp)
                    TextButton(onLoadMore) { Text(stringResource(R.string.invest_retry), color = InvestAccent) }
                }
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}

@Composable
private fun InstrumentRow(
    item: Instrument,
    logoUrl: String?,
    onItemShown: (Instrument) -> Unit,
    onItemClick: (Instrument) -> Unit
) {
    LaunchedEffect(item.apiSymbol) { onItemShown(item) }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onItemClick(item) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InstrumentLogo(item, logoUrl, size = 60.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.name, color = LeoTheme.colors.textPrimary, fontSize = 17.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(item.symbol, color = InvestMuted, fontSize = 14.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(formatUsd(item.price), color = LeoTheme.colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Medium)
            ChangeText(item.changePercent)
        }
    }
}

private val InitialsPalette = listOf(
    Color(0xFFE08A5B), Color(0xFF4E7A52), Color(0xFF5B7FA6), Color(0xFF8A6BB0),
    Color(0xFFB0594F), Color(0xFF3F8C8C), Color(0xFFA38A3B), Color(0xFF6B6F7A)
)

@Composable
private fun InstrumentLogo(
    instrument: Instrument,
    logoUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp
) {
    val background = remember(instrument.symbol) {
        InitialsPalette[(instrument.symbol.hashCode() and Int.MAX_VALUE) % InitialsPalette.size]
    }
    val initials: @Composable () -> Unit = {
        Box(Modifier.fillMaxSize().background(background), contentAlignment = Alignment.Center) {
            Text(
                text = instrument.symbol.take(2),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.32f).sp
            )
        }
    }

    Box(modifier.size(size).clip(CircleShape)) {
        if (logoUrl == null) {
            initials()
        } else {
            SubcomposeAsyncImage(
                model = logoUrl,
                contentDescription = instrument.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                loading = { initials() },
                error = { initials() },
                success = {
                    val padding = if (instrument.isCrypto) 0.dp else size * 0.14f
                    Box(Modifier.fillMaxSize().background(Color.White).padding(padding)) {
                        this@SubcomposeAsyncImage.SubcomposeAsyncImageContent()
                    }
                }
            )
        }
    }
}

@Composable
private fun CourseBanner(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(InvestBannerBg)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFD9CCF5)),
            contentAlignment = Alignment.Center
        ) { Text("🎓", fontSize = 26.sp) }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(stringResource(R.string.invest_course_category), color = Color(0xFFD1D1D6), fontSize = 13.sp)
            Text(
                stringResource(R.string.invest_course_title),
                color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun StartingStockCard(
    item: Instrument,
    logoUrl: String?,
    onItemShown: (Instrument) -> Unit,
    onItemClick: (Instrument) -> Unit,
    modifier: Modifier
) {
    LaunchedEffect(item.apiSymbol) { onItemShown(item) }
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (LeoTheme.colors.isDark) InvestCardBg else LeoTheme.colors.iconTileBg)
            .clickable { onItemClick(item) }
            .padding(16.dp)
    ) {
        InstrumentLogo(item, logoUrl, size = 48.dp)
        Spacer(Modifier.height(16.dp))
        Text(item.name, color = LeoTheme.colors.textPrimary, fontWeight = FontWeight.Medium, maxLines = 1)
        ChangeText(item.changePercent)
    }
}

@Composable
private fun TopPickCard(
    item: Instrument,
    logoUrl: String?,
    onItemShown: (Instrument) -> Unit,
    onItemClick: (Instrument) -> Unit,
    modifier: Modifier
) {
    LaunchedEffect(item.apiSymbol) { onItemShown(item) }
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (LeoTheme.colors.isDark) InvestCardBg else LeoTheme.colors.iconTileBg)
            .clickable { onItemClick(item) }
            .padding(16.dp)
    ) {
        InstrumentLogo(item, logoUrl, size = 48.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.invest_buy_amount_format, item.name),
            color = LeoTheme.colors.textPrimary, fontWeight = FontWeight.Medium, minLines = 2, maxLines = 2
        )
        Spacer(Modifier.height(8.dp))
        ChangeText(item.changePercent)
    }
}

@Composable
private fun ChangeText(percent: Double, modifier: Modifier = Modifier) {
    Text(
        formatPercent(percent),
        color = if (percent >= 0) InvestPositive else InvestNegative,
        fontSize = 14.sp,
        modifier = modifier
    )
}

@Composable
private fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LeoLoadingIndicator(size = 120.dp)
    }
}

@Composable
private fun EmptyView(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = InvestMuted)
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = InvestMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
        modifier = modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}
