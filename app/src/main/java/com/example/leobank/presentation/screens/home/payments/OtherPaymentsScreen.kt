package com.example.leobank.presentation.screens.home.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.*

@Composable
fun OtherPaymentsScreen(
    onBackClick: () -> Unit,
    onCardTransferClick: () -> Unit
) {
    val payColors = LeoTheme.colors
    val payTopBgModifier = if (payColors.isDark) {
        Modifier.background(payColors.background)
    } else {
        Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(payColors.paymentsTopGradient))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(payTopBgModifier)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = payColors.accent
                )
            }
        }

        Text(
            text = stringResource(R.string.payments_title),
            color = payColors.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(payColors.surface)
                .padding(top = 20.dp, start = 20.dp, end = 20.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.payments_section_services),
                        color = DarkLabelColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_mobile),
                        subtitle = null,
                        icon = Icons.Default.Smartphone,
                        iconBgColor = PastelGreen,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_utilities),
                        subtitle = null,
                        icon = Icons.Default.Home,
                        iconBgColor = PastelBlue,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_loans),
                        subtitle = stringResource(R.string.payments_sub_loans),
                        icon = Icons.Default.CreditCard,
                        iconBgColor = PastelRed,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_sports),
                        subtitle = stringResource(R.string.payments_sub_sports),
                        icon = Icons.Default.SportsEsports,
                        iconBgColor = PastelPurple,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_dyp),
                        subtitle = null,
                        icon = Icons.Default.Warning,
                        iconBgColor = PastelRed,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_parking),
                        subtitle = null,
                        icon = Icons.Default.LocalParking,
                        iconBgColor = PastelBlue,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_gov),
                        subtitle = null,
                        icon = Icons.Default.AccountBalance,
                        iconBgColor = PastelYellow,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_tax),
                        subtitle = null,
                        icon = Icons.Default.AccountBalance,
                        iconBgColor = PastelBlue,
                        onClick = { }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.payments_section_transfers),
                        color = DarkLabelColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_card_transfer),
                        subtitle = null,
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        iconBgColor = DarkAccentPurple,
                        onClick = onCardTransferClick
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_qr),
                        subtitle = null,
                        icon = Icons.Default.QrCodeScanner,
                        iconBgColor = PastelYellow,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_shake),
                        subtitle = stringResource(R.string.payments_sub_shake),
                        icon = Icons.Default.Vibration,
                        iconBgColor = PastelTeal,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_regular),
                        subtitle = null,
                        icon = Icons.Default.CalendarToday,
                        iconBgColor = PastelBlue,
                        onClick = { }
                    )
                }

                item {
                    PaymentMenuItem(
                        title = stringResource(R.string.payments_item_anipay),
                        subtitle = null,
                        icon = Icons.Default.FlashOn,
                        iconBgColor = PastelTeal,
                        onClick = { }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentMenuItem(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    iconBgColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.Black,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = LeoTheme.colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = LeoTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}
