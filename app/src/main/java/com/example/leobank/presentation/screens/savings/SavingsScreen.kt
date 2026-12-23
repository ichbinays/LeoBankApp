package com.example.leobank.presentation.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieClipSpec
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R
import com.example.leobank.domain.model.Treasure
import com.example.leobank.presentation.components.AnimatedBalanceText
import com.example.leobank.presentation.components.AnimatedSplitBalanceText
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.leobank.presentation.components.LeoLoadingOverlay
import com.example.leobank.presentation.components.TopErrorBanner
import java.util.Locale
import java.math.BigDecimal
import androidx.core.graphics.toColorInt
import com.example.leobank.ui.theme.LeoBankTheme

@Composable
fun SavingsScreen(
    onInfoClick: () -> Unit = {},
    onOpenDepositClick: () -> Unit = {},
    onCreateTreasureClick: () -> Unit = {},
    onTreasureClick: (String) -> Unit = {},
    viewModel: SavingsViewModel? = if (LocalInspectionMode.current) null else hiltViewModel()
) {
    val uiState = viewModel?.uiState?.collectAsState()?.value ?: SavingsUiState()
    val listState = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel?.loadSavings()
    }

    LaunchedEffect(viewModel) {
        viewModel?.events?.collect { event ->
            when (event) {
                SavingsEvent.OpenTreasureRules -> onCreateTreasureClick()
            }
        }
    }

    val firstItemOffset = remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat()
            } else {
                300f
            }
        }
    }

    val collapseProgress = (firstItemOffset.value / 250f).coerceIn(0f, 1f)
    val hasTreasures = uiState.savingsInfo.treasures.isNotEmpty()
    val totalTreasuresSum = remember(uiState.savingsInfo.treasures) {
        uiState.savingsInfo.treasures.fold(BigDecimal.ZERO) { acc, t -> acc.add(t.currentAmount) }
    }

    val savingsColors = com.example.leobank.ui.theme.LeoTheme.colors
    val topBgModifier = if (savingsColors.isDark) {
        Modifier.background(savingsColors.background)
    } else {
        Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(savingsColors.savingsTopGradient))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(topBgModifier)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            SavingsHeader(
                totalSavings = uiState.savingsInfo.totalSavings,
                collapseProgress = collapseProgress,
                isCreateLoading = uiState.isCreateTreasureLoading,
                onInfoClick = onInfoClick,
                onOpenDepositClick = onOpenDepositClick,
                onCreateTreasureClick = { viewModel?.onCreateTreasureClick() ?: onCreateTreasureClick() }
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = com.example.leobank.ui.theme.LeoTheme.colors.surface
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (hasTreasures) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp, bottom = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.treasure_list_header),
                                    color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2f ₼", totalTreasuresSum),
                                    color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        items(uiState.savingsInfo.treasures, key = { it.id }) { treasure ->
                            TreasureItemRow(
                                treasure = treasure,
                                onClick = { onTreasureClick(treasure.id) }
                            )
                        }

                        item {
                            HorizontalDivider(color = Color(0xFF333336), thickness = 0.8.dp, modifier = Modifier.padding(top = 8.dp, bottom = 12.dp))
                        }
                    }

                    item {
                        SavingsSection(
                            lottieResId = R.raw.cashregister,
                            title = stringResource(R.string.savings_title_deposits),
                            items = listOf(
                                "🤓" to stringResource(R.string.savings_deposits_desc_1),
                                "💳" to stringResource(R.string.savings_deposits_desc_2),
                                "🏛️" to stringResource(R.string.savings_deposits_desc_3),
                                "🔒" to stringResource(R.string.savings_deposits_desc_4)
                            ),
                            showLottie = !hasTreasures
                        )
                    }

                    item {
                        HorizontalDivider(color = Color(0xFF333336), thickness = 0.8.dp)
                        SavingsSection(
                            lottieResId = R.raw.treasure,
                            title = stringResource(R.string.savings_title_treasures),
                            items = listOf(
                                "💰" to stringResource(R.string.savings_treasures_desc_1),
                                "👌" to stringResource(R.string.savings_treasures_desc_2),
                                "🤑" to stringResource(R.string.savings_treasures_desc_3)
                            ),
                            showLottie = !hasTreasures
                        )
                    }

                    item {
                        HorizontalDivider(color = Color(0xFF333336), thickness = 0.8.dp)
                        SavingsSection(
                            lottieResId = R.raw.goldcoin,
                            title = stringResource(R.string.savings_title_interest),
                            items = listOf(
                                "💰" to stringResource(R.string.savings_interest_desc_1),
                                "👌" to stringResource(R.string.savings_interest_desc_2),
                                "🤑" to stringResource(R.string.savings_interest_desc_3)
                            ),
                            showLottie = !hasTreasures
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(110.dp))
                    }
                }
            }
        }

        LeoLoadingOverlay(isLoading = uiState.isLoading || uiState.isCreateTreasureLoading)

        TopErrorBanner(
            errorMessage = uiState.error,
            onDismiss = { viewModel?.loadSavings() }
        )
    }
}

@Composable
private fun TreasureItemRow(
    treasure: Treasure,
    onClick: () -> Unit
) {
    val vaultColor = remember(treasure.colorHex) {
        try {
            Color(treasure.colorHex.toColorInt())
        } catch (_: Exception) {
            Color(0xFFFFA500)
        }
    }

    val progress = remember(treasure.currentAmount, treasure.targetAmount) {
        if (treasure.targetAmount.compareTo(BigDecimal.ZERO) > 0) {
            treasure.currentAmount.divide(treasure.targetAmount, 4, java.math.RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
        } else 0f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = vaultColor,
            modifier = Modifier.size(46.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = treasure.name,
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                AnimatedBalanceText(
                    targetBalance = treasure.currentAmount,
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = vaultColor,
                trackColor = Color(0xFF333336)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.treasure_detail_target),
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = String.format(Locale.US, "%.0f ₼", treasure.targetAmount),
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun SavingsSection(
    lottieResId: Int,
    title: String,
    items: List<Pair<String, String>>,
    showLottie: Boolean = true,
    clipSpec: LottieClipSpec? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showLottie) {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieResId))
            val progress by animateLottieCompositionAsState(
                composition = composition,
                clipSpec = clipSpec,
                iterations = LottieConstants.IterateForever
            )

            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = title,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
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
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SavingsHeader(
    totalSavings: BigDecimal,
    collapseProgress: Float,
    isCreateLoading: Boolean = false,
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
                top = (12f - (8f * collapseProgress)).dp,
                bottom = (20f - (12f * collapseProgress)).dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedSplitBalanceText(
            targetBalance = totalSavings,
            mainFontSize = amountFontSize,
            decimalFontSize = (amountFontSize.value * 0.58f).sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.savings_amount_subtitle),
            color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        if (elementsAlpha > 0f) {
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(elementsAlpha),
                horizontalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SavingsActionButton(
                    icon = Icons.Default.Payment,
                    label = stringResource(R.string.savings_action_open_deposit),
                    enabled = elementsAlpha > 0.5f,
                    onClick = onOpenDepositClick
                )

                SavingsActionButton(
                    icon = Icons.Outlined.ShoppingBag,
                    label = stringResource(R.string.savings_action_create_treasure),
                    isLoading = isCreateLoading,
                    enabled = elementsAlpha > 0.5f && !isCreateLoading,
                    onClick = onCreateTreasureClick
                )
            }
        }
    }
}

@Composable
private fun SavingsActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            color = com.example.leobank.ui.theme.LeoTheme.colors.actionButton,
            modifier = Modifier.size(60.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = com.example.leobank.ui.theme.LeoTheme.colors.actionButtonIcon,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = com.example.leobank.ui.theme.LeoTheme.colors.actionButtonIcon,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Preview
@Composable
fun SavingsScreenPreview() {
    LeoBankTheme {
        SavingsScreen()
    }
}
