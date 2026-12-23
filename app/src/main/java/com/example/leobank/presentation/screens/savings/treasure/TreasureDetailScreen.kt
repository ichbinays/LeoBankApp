package com.example.leobank.presentation.screens.savings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.South
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R
import com.example.leobank.domain.model.TreasureTransactionType
import com.example.leobank.presentation.components.AnimatedBalanceText
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.presentation.components.LeoLoadingOverlay
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.presentation.screens.savings.components.LeoAmountInputScreen
import java.util.Locale
import java.math.BigDecimal

private val AccentColor = Color(0xFFB497E7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreasureDetailScreen(
    treasureId: String,
    onBackClick: () -> Unit = {},
    viewModel: TreasureDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(treasureId) {
        viewModel.loadTreasure(treasureId)
    }

    var showTopUpAmountScreen by remember { mutableStateOf(false) }
    var showPartialWithdrawScreen by remember { mutableStateOf(false) }
    var showWithdrawOptionsBottomSheet by remember { mutableStateOf(false) }
    var showTopUpBottomSheet by remember { mutableStateOf(false) }
    var showBreakConfirmBottomSheet by remember { mutableStateOf(false) }
    var showBreakSuccessOverlay by remember { mutableStateOf(false) }
    var selectedTopUpAmount by remember { mutableStateOf(BigDecimal.ZERO) }

    val treasure = uiState.treasure
    val scrollState = rememberScrollState()

    val collapseProgress by remember {
        derivedStateOf {
            (scrollState.value / 120f).coerceIn(0f, 1f)
        }
    }

    val vaultColor = remember(treasure?.colorHex) {
        try {
            if (treasure != null && treasure.colorHex.isNotBlank()) {
                Color(android.graphics.Color.parseColor(treasure.colorHex))
            } else AccentColor
        } catch (_: Exception) {
            AccentColor
        }
    }

    val trColors = com.example.leobank.ui.theme.LeoTheme.colors
    val topBgModifier = if (trColors.isDark) {
        Modifier.background(trColors.background)
    } else {
        Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(trColors.savingsTopGradient))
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = trColors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = treasure?.name ?: "",
                    color = trColors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { alpha = collapseProgress }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .graphicsLayer {
                        alpha = 1f - collapseProgress
                    }
            ) {
                if (collapseProgress < 0.9f) {
                    Text(
                        text = treasure?.name ?: "",
                        color = trColors.textPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        DetailActionButton(
                            icon = Icons.Default.Add,
                            label = stringResource(R.string.treasure_detail_action_topup),
                            onClick = { showTopUpAmountScreen = true }
                        )
                        DetailActionButton(
                            icon = Icons.Default.IosShare,
                            label = stringResource(R.string.treasure_detail_action_share),
                            onClick = { }
                        )
                        DetailActionButton(
                            icon = Icons.Default.Tune,
                            label = stringResource(R.string.treasure_detail_action_settings),
                            onClick = { }
                        )
                        DetailActionButton(
                            icon = Icons.Default.South,
                            label = stringResource(R.string.treasure_detail_action_withdraw),
                            onClick = { showWithdrawOptionsBottomSheet = true }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = com.example.leobank.ui.theme.LeoTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                        .verticalScroll(scrollState)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = vaultColor.copy(alpha = 0.20f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = vaultColor,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.ShoppingBag,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.treasure_detail_saved),
                                        color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                                        fontSize = 14.sp
                                    )
                                    AnimatedBalanceText(
                                        targetBalance = treasure?.currentAmount ?: BigDecimal.ZERO,
                                        color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                val progress = remember(treasure?.currentAmount, treasure?.targetAmount) {
                                    val current = treasure?.currentAmount ?: BigDecimal.ZERO
                                    val target = treasure?.targetAmount ?: BigDecimal.ONE
                                    if (target.compareTo(BigDecimal.ZERO) > 0) {
                                        current.divide(target, 4, java.math.RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
                                    } else 0f
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = vaultColor,
                                    trackColor = Color(0xFF423732)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.treasure_detail_target),
                                        color = Color(0xFF8E8E93),
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.0f ₼", treasure?.targetAmount ?: 0.0),
                                        color = Color(0xFF8E8E93),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFF333336),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.treasure_detail_created_date),
                                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = treasure?.createdAt ?: "",
                                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(R.string.treasure_detail_earned_interest),
                                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.2f ₼", treasure?.earnedInterest ?: 0.0),
                                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFF333336),
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.groupedTransactions.isNotEmpty()) {
                        uiState.groupedTransactions.forEach { (dateHeader, txList) ->
                            Text(
                                text = dateHeader,
                                color = Color(0xFF8E8E93),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )

                            txList.forEach { tx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val titleStr = when (tx.type) {
                                        TreasureTransactionType.TOP_UP -> stringResource(R.string.treasure_tx_topup)
                                        TreasureTransactionType.INTEREST -> stringResource(R.string.treasure_tx_interest)
                                        TreasureTransactionType.WITHDRAWAL -> stringResource(R.string.treasure_tx_withdrawal)
                                    }

                                    Text(
                                        text = titleStr,
                                        color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal
                                    )

                                    val prefix = if (tx.type == TreasureTransactionType.WITHDRAWAL) "-" else ""
                                    Text(
                                        text = "$prefix${String.format(Locale.US, "%.2f", tx.amount)}",
                                        color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    } else if ((treasure?.currentAmount ?: 0.0) == 0.0) {
                        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.treasuremap))
                        val lottieProgress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = LottieConstants.IterateForever
                        )

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            LottieAnimation(
                                composition = composition,
                                progress = { lottieProgress },
                                modifier = Modifier.size(150.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(R.string.treasure_detail_empty_state),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = showTopUpAmountScreen,
            enter = slideInVertically(initialOffsetY = { fullHeight -> fullHeight }),
            exit = slideOutVertically(targetOffsetY = { fullHeight -> fullHeight })
        ) {
            LeoAmountInputScreen(
                title = stringResource(R.string.treasure_topup_title),
                subtitle = stringResource(R.string.treasure_topup_first_subtitle),
                buttonText = stringResource(R.string.treasure_btn_next),
                presetAmounts = listOf(
                    BigDecimal(10) to "+10 ₼",
                    BigDecimal(20) to "+20 ₼",
                    BigDecimal(50) to "+50 ₼",
                    BigDecimal(100) to "+100 ₼"
                ),
                maxAllowedAmount = uiState.cardBalance,
                onSave = { amount ->
                    selectedTopUpAmount = amount
                    showTopUpBottomSheet = true
                },
                onBack = { showTopUpAmountScreen = false }
            )
        }

        AnimatedVisibility(
            visible = showPartialWithdrawScreen,
            enter = slideInVertically(initialOffsetY = { fullHeight -> fullHeight }),
            exit = slideOutVertically(targetOffsetY = { fullHeight -> fullHeight })
        ) {
            val availableFormatted = String.format(Locale.US, "%.2f ₼", treasure?.currentAmount ?: 0.0)
            val treasureName = treasure?.name ?: ""

            LeoAmountInputScreen(
                title = stringResource(R.string.treasure_withdraw_partial_title),
                subtitle = stringResource(
                    R.string.treasure_withdraw_partial_subtitle,
                    treasureName
                ),
                availableNote = stringResource(
                    R.string.treasure_withdraw_partial_available,
                    availableFormatted
                ),
                buttonText = stringResource(R.string.treasure_detail_action_withdraw),
                presetAmounts = listOf(
                    BigDecimal(10) to "10 ₼",
                    BigDecimal(20) to "20 ₼",
                    BigDecimal(50) to "50 ₼",
                    BigDecimal(100) to "100 ₼"
                ),
                maxAllowedAmount = treasure?.currentAmount ?: BigDecimal.ZERO,
                onSave = { amount ->
                    viewModel.withdraw(amount)
                    showPartialWithdrawScreen = false
                },
                onBack = { showPartialWithdrawScreen = false }
            )
        }

        if (showWithdrawOptionsBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showWithdrawOptionsBottomSheet = false },
                containerColor = Color(0xFF242426),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 36.dp, top = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.treasure_withdraw_header),
                        color = Color(0xFF8E8E93),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showWithdrawOptionsBottomSheet = false
                                showPartialWithdrawScreen = true
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBag,
                            contentDescription = null,
                            tint = AccentColor,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(20.dp))

                        Text(
                            text = stringResource(R.string.treasure_withdraw_partial_title),
                            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showWithdrawOptionsBottomSheet = false
                                showBreakConfirmBottomSheet = true
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.South,
                            contentDescription = null,
                            tint = AccentColor,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(20.dp))

                        Text(
                            text = stringResource(R.string.treasure_withdraw_break_title),
                            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (showTopUpBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showTopUpBottomSheet = false },
                containerColor = Color(0xFF242426),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 36.dp, top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.treasure_topup_method_header),
                        color = Color(0xFF8E8E93),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    val formattedCardBalance = String.format(Locale.US, "%.2f ₼", uiState.cardBalance)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                showTopUpBottomSheet = false
                                showTopUpAmountScreen = false
                                viewModel.topUp(selectedTopUpAmount)
                            },
                        color = Color(0xFFB497E7),
                        shape = RoundedCornerShape(50)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.treasure_topup_method_card),
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.treasure_topup_method_card_sub, formattedCardBalance),
                                color = Color.Black.copy(alpha = 0.65f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                showTopUpBottomSheet = false
                                showTopUpAmountScreen = false
                                viewModel.topUp(selectedTopUpAmount)
                            },
                        color = Color.White,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_google),
                                contentDescription = "Google Pay",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pay",
                                color = Color.Black,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        if (showBreakConfirmBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBreakConfirmBottomSheet = false },
                containerColor = Color(0xFF242426),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 36.dp, top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF4FC3F7),
                        modifier = Modifier.size(60.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.South,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = stringResource(R.string.treasure_break_confirm_title),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    LeoButton(
                        text = stringResource(R.string.treasure_break_confirm_btn),
                        onClick = {
                            showBreakConfirmBottomSheet = false
                            viewModel.breakTreasure(onSuccess = {
                                showBreakSuccessOverlay = true
                            })
                        },
                        containerColor = AccentColor,
                        contentColor = Color.Black,
                        isLoading = uiState.isActionLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )
                }
            }
        }

        if (showBreakSuccessOverlay) {
            BackHandler(onBack = {
                showBreakSuccessOverlay = false
                onBackClick()
            })

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(1f))

                    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.treasurebox))
                    val lottieProgress by animateLottieCompositionAsState(
                        composition = composition,
                        iterations = LottieConstants.IterateForever
                    )

                    LottieAnimation(
                        composition = composition,
                        progress = { lottieProgress },
                        modifier = Modifier.size(220.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.treasure_break_success_title),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    LeoButton(
                        text = stringResource(R.string.treasure_added_done),
                        onClick = {
                            showBreakSuccessOverlay = false
                            onBackClick()
                        },
                        containerColor = AccentColor,
                        contentColor = Color.Black,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )
                }
            }
        }

        TopErrorBanner(
            errorMessage = uiState.error,
            onDismiss = viewModel::clearMessages
        )

        LeoLoadingOverlay(
            isLoading = uiState.isLoading || uiState.isActionLoading
        )
    }
}

@Composable
private fun DetailActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val trColors = com.example.leobank.ui.theme.LeoTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            shape = CircleShape,
            color = trColors.actionButton,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = trColors.actionButtonIcon,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = trColors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}
