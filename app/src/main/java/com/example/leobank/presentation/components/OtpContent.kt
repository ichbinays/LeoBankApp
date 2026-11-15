package com.example.leobank.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.CategoryPurple
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.ui.theme.OtpGlowGreen

@Composable
fun OtpContent(
    phoneNumber: String,
    otpCode: String,
    timerValue: Int,
    isVerifying: Boolean,
    isSuccess: Boolean,
    onBack: () -> Unit,
    onKeyClick: (String) -> Unit,
    onSupport: () -> Unit,
    onResend: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, enabled = !isVerifying) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = if (isVerifying) DarkAccentPurple.copy(alpha = 0.5f) else DarkAccentPurple,
                    modifier = Modifier.size(28.dp)
                )
            }
            SupportButton(onClick = onSupport)
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.otp_title),
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.otp_description, phoneNumber),
            color = DarkTextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(60.dp))

        Box(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            OtpDigitsRow(otpCode = otpCode)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (timerValue > 0) {
            Text(
                text = "00:${if (timerValue < 10) "0" else ""}$timerValue",
                color = DarkTextSecondary,
                fontSize = 13.sp
            )
        } else {
            val footerText = buildAnnotatedString {
                withStyle(SpanStyle(color = DarkTextSecondary)) {
                    append(stringResource(R.string.otp_footer_prefix))
                }
                withStyle(SpanStyle(color = CategoryPurple, fontWeight = FontWeight.Normal)) {
                    append(stringResource(R.string.otp_footer_link))
                }
            }
            Text(
                text = footerText,
                fontSize = 12.sp,
                modifier = Modifier.clickable(enabled = !isVerifying) { onResend() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        LeoKeypad(
            onKeyClick = onKeyClick,
            modifier = Modifier.fillMaxWidth(),
            showPlus = false,
            enabled = !isVerifying
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun OtpDigitsRow(otpCode: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val char = otpCode.getOrNull(index)?.toString() ?: ""
            val isActive = index == otpCode.length

            OtpDigitBox(
                char = char,
                isActive = isActive
            )
            if (index < 3) Spacer(modifier = Modifier.width(16.dp))
        }
    }
}

@Composable
fun OtpDigitBox(
    char: String,
    isActive: Boolean
) {
    val borderColor = if (char.isNotEmpty() || isActive) OtpGlowGreen else Color(0xFF3A3A3C)

    Box(
        modifier = Modifier
            .size(64.dp, 80.dp)
            .background(Color(0xFF1C1C1E), RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (char.isNotEmpty()) {
            Text(
                text = char,
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun OtpContentPreview() {
    OtpContent(
        phoneNumber = "+994 50 123 45 67",
        otpCode = "123",
        timerValue = 45,
        isVerifying = false,
        isSuccess = false,
        onBack = {},
        onKeyClick = {},
        onSupport = {},
        onResend = {}
    )
}
