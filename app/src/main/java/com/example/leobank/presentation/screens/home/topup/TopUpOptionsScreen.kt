package com.example.leobank.presentation.screens.home.topup

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkLabelColor
import com.example.leobank.ui.theme.DarkSheetContainer

@Composable
fun TopUpOptionsScreen(
    onBackClick: () -> Unit,
    onOtherBankClick: () -> Unit,
    onOtherCardClick: () -> Unit,
    onGooglePayClick: () -> Unit,
    onCashClick: () -> Unit,
    onRequisitesClick: () -> Unit
) {
    val topUpColors = com.example.leobank.ui.theme.LeoTheme.colors
    val topUpTopBgModifier = if (topUpColors.isDark) {
        Modifier.background(topUpColors.background)
    } else {
        Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(topUpColors.topUpTopGradient))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(topUpTopBgModifier)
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
                    tint = topUpColors.accent
                )
            }
        }

        Text(
            text = stringResource(R.string.topup_title_options),
            color = topUpColors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(topUpColors.surface)
                .padding(top = 16.dp, bottom = 24.dp)
        ) {
            TopUpOptionItem(
                title = stringResource(R.string.topup_option_google_pay),
                subtitle = stringResource(R.string.topup_option_google_pay_sub),
                customIcon = { GooglePayIcon() },
                onClick = onGooglePayClick
            )

            TopUpOptionItem(
                title = stringResource(R.string.topup_option_other_bank),
                subtitle = null,
                icon = Icons.Default.AccountBalance,
                iconBackgroundColor = Color(0xFFE0529C),
                onClick = onOtherBankClick
            )

            TopUpOptionItem(
                title = stringResource(R.string.topup_option_other_card),
                subtitle = stringResource(R.string.topup_option_other_card_sub),
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                iconBackgroundColor = Color(0xFF4C5FF5),
                onClick = onOtherCardClick
            )

            TopUpOptionItem(
                title = stringResource(R.string.topup_option_cash),
                subtitle = null,
                icon = Icons.Default.LocationOn,
                iconBackgroundColor = Color(0xFFE26A6D),
                onClick = onCashClick
            )

            TopUpOptionItem(
                title = stringResource(R.string.topup_option_requisites),
                subtitle = stringResource(R.string.topup_option_requisites_sub),
                icon = Icons.AutoMirrored.Filled.ReceiptLong,
                iconBackgroundColor = Color(0xFF22C55E),
                onClick = onRequisitesClick
            )
        }
    }
}

@Composable
private fun TopUpOptionItem(
    title: String,
    subtitle: String?,
    icon: ImageVector? = null,
    iconBackgroundColor: Color = Color.Transparent,
    customIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (customIcon != null) {
            customIcon()
        } else if (icon != null) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBackgroundColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun GooglePayIcon() {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color(0xFF2D2D30)),
        contentAlignment = Alignment.Center
    ) {
        GoogleGLogo(modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun GoogleGLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width / 2f, height / 2f)
        val strokeWidth = width * 0.22f

        val redColor = Color(0xFFEA4335)
        val yellowColor = Color(0xFFFBBC05)
        val greenColor = Color(0xFF34A853)
        val blueColor = Color(0xFF4285F4)

        drawArc(
            color = redColor,
            startAngle = 195f,
            sweepAngle = 130f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = yellowColor,
            startAngle = 120f,
            sweepAngle = 80f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = greenColor,
            startAngle = 10f,
            sweepAngle = 115f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = blueColor,
            startAngle = 320f,
            sweepAngle = 55f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawLine(
            color = blueColor,
            start = Offset(center.x, center.y),
            end = Offset(width * 0.95f, center.y),
            strokeWidth = strokeWidth
        )
    }
}
