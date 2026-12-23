package com.example.leobank.presentation.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.leobank.R
import com.example.leobank.ui.theme.LeoTheme
import com.example.leobank.util.BankBinHelper
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransferSuccessOverlay(
    amountText: String,
    recipientCardNumber: String,
    userName: String = "İstifadəçi",
    senderCardNumber: String = "",
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.catinarocket))
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    val formattedAmount = remember(amountText) {
        val digits = amountText.filter { it.isDigit() }
        if (digits.isEmpty()) "0" else digits.reversed().chunked(3).joinToString(" ").reversed()
    }

    val last4 = remember(recipientCardNumber) {
        val digits = recipientCardNumber.filter { it.isDigit() }
        if (digits.length >= 4) digits.takeLast(4) else "3349"
    }

    val senderLast4 = remember(senderCardNumber) {
        val digits = senderCardNumber.filter { it.isDigit() }
        if (digits.length >= 4) digits.takeLast(4) else "1465"
    }

    val bankName = remember(recipientCardNumber) {
        val info = BankBinHelper.getBankInfo(recipientCardNumber)
        info.bankName.ifEmpty { "Az. Beynəlxalq Bankı" }
    }

    val currentDateFormatted = remember {
        SimpleDateFormat("HH:mm, dd.MM.yyyy", Locale.US).format(Date())
    }

    var isContactSaved by remember { mutableStateOf(false) }
    var isCancelVisible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(4000L)
        isCancelVisible = false
    }

    val colors = LeoTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .clip(CircleShape)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { lottieProgress },
                    modifier = Modifier.size(180.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$formattedAmount ₼",
                color = colors.textPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "✅ ${stringResource(R.string.transfer_success_status)}",
                color = Color(0xFF45FCA5),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.transfer_label_recipient_account),
                                color = colors.textSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "*$last4 | $bankName",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.iconTileBg)
                                .clickable { isContactSaved = !isContactSaved }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isContactSaved) "✓ Əlaqə saxlanıldı" else stringResource(R.string.transfer_btn_save_contact),
                                color = colors.accent,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    HorizontalDivider(color = colors.divider, thickness = 0.8.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.transfer_label_sender),
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = userName.ifEmpty { "İstifadəçi" },
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "*$senderLast4 | Leobank",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    HorizontalDivider(color = colors.divider, thickness = 0.8.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.transfer_label_date),
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = currentDateFormatted,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    HorizontalDivider(color = colors.divider, thickness = 0.8.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.transfer_label_forecast),
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "🥠",
                            fontSize = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            AnimatedVisibility(
                visible = isCancelVisible,
                enter = fadeIn() + slideInHorizontally(),
                exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it })
            ) {
                Text(
                    text = stringResource(R.string.transfer_btn_cancel_payment),
                    color = colors.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onFinish() }
                        .padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onFinish,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.actionButton,
                    contentColor = colors.actionButtonIcon
                )
            ) {
                Text(
                    text = stringResource(R.string.transfer_success_btn),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
