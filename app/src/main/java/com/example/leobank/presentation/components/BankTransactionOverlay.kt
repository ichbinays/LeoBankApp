package com.example.leobank.presentation.components

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.leobank.R

@Composable
fun BankTransactionOverlay(
    processStep: Int,
    bankName: String,
    bankLogoRes: Int?,
    amountText: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = processStep > 0,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val lottieRes = when (processStep) {
            1 -> R.raw.payment
            2 -> R.raw.contractprocess
            3 -> R.raw.coins
            else -> R.raw.coins
        }

        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(lottieRes))
        val lottieProgress by animateLottieCompositionAsState(
            composition = composition,
            iterations = LottieConstants.IterateForever
        )

        val formattedAmount = remember(amountText) {
            val digits = amountText.filter { it.isDigit() }
            if (digits.isEmpty()) "0" else digits.reversed().chunked(3).joinToString(" ").reversed()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                bankLogoRes?.let { logoRes ->
                    Image(
                        painter = painterResource(logoRes),
                        contentDescription = bankName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = bankName.ifEmpty { "Qarşı Bank" },
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                LottieAnimation(
                    composition = composition,
                    progress = { lottieProgress },
                    modifier = Modifier.size(if (processStep == 3) 240.dp else 190.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = when (processStep) {
                        1 -> stringResource(R.string.topup_step_connecting)
                        2 -> stringResource(R.string.topup_step_confirming)
                        else -> stringResource(R.string.topup_step_success)
                    },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (processStep == 3) {
                    Text(
                        text = "+$formattedAmount ₼",
                        color = Color(0xFF45FCA5),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = when (processStep) {
                            1 -> stringResource(R.string.topup_step_connecting_sub)
                            else -> stringResource(R.string.topup_step_confirming_sub)
                        },
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}
