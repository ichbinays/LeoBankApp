package com.example.leobank.presentation.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkSuccessGreen
import com.example.leobank.ui.theme.LeoTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TopUpSuccessScreenOverlay(
    uiModel: TopUpSuccessUiModel,
    onSaveContactClick: () -> Unit,
    onCancelClick: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onFinish)

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current

    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        focusManager.clearFocus()
        keyboardController?.hide()
        reveal.animateTo(1f, tween(durationMillis = 1800, easing = FastOutSlowInEasing))
    }

    val colors = LeoTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {}
    ) {
        SuccessHeader(
            amount = uiModel.amount,
            modifier = Modifier
                .weight(0.7f)
                .fillMaxWidth()
                .statusBarsPadding()
        )

        ReceiptPanel(
            uiModel = uiModel,
            revealProgress = { reveal.value },
            onSaveContactClick = onSaveContactClick,
            onCancelClick = onCancelClick,
            onFinish = onFinish
        )
    }
}

@Composable
private fun SuccessHeader(amount: String, modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.catinarocket))
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )
    val colors = LeoTheme.colors

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            LottieAnimation(
                composition = composition,
                progress = { lottieProgress },
                modifier = Modifier.size(150.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.success_amount_format, amount),
            color = colors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = DarkSuccessGreen,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.success_status_paid),
                color = colors.textSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun ReceiptPanel(
    uiModel: TopUpSuccessUiModel,
    revealProgress: () -> Float,
    onSaveContactClick: () -> Unit,
    onCancelClick: () -> Unit,
    onFinish: () -> Unit
) {
    var isCancelVisible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2500L.milliseconds)
        isCancelVisible = false
    }

    val colors = LeoTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                shape = ReceiptRevealShape(
                    progress = revealProgress(),
                    toothWidth = 14.dp,
                    toothHeight = 8.dp
                )
                clip = true
            }
            .background(colors.surface)
            .padding(horizontal = 24.dp)
            .padding(top = 8.dp + 24.dp)
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        ReceiptRow(label = stringResource(R.string.success_label_account)) {
            Column {
                ReceiptValue("${uiModel.receiverAccount} | ${uiModel.receiverBank}")
                Spacer(modifier = Modifier.height(8.dp))
                SaveContactChip(
                    isSaved = uiModel.isContactSaved,
                    onClick = onSaveContactClick
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        ReceiptRow(label = stringResource(R.string.success_label_sender)) {
            ReceiptValue(uiModel.senderName)
        }
        Spacer(modifier = Modifier.height(4.dp))
        ReceiptRow(label = stringResource(R.string.success_label_account)) {
            ReceiptValue(uiModel.senderAccount)
        }

        Spacer(modifier = Modifier.height(20.dp))

        ReceiptRow(label = stringResource(R.string.success_label_date)) {
            ReceiptValue(uiModel.dateTime)
        }

        Spacer(modifier = Modifier.height(20.dp))

        ReceiptRow(label = stringResource(R.string.success_label_forecast)) {
            Text(text = "🥠", fontSize = 22.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            contentAlignment = Alignment.Center
        ) {
            this@Column.AnimatedVisibility(
                visible = isCancelVisible,
                enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
                exit = fadeOut(animationSpec = tween(1200)) + slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(1200, easing = FastOutSlowInEasing)
                )
            ) {
                TextButton(
                    onClick = onCancelClick
                ) {
                    Text(
                        text = stringResource(R.string.success_cancel_payment),
                        color = colors.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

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
                text = stringResource(R.string.success_screen_btn_done),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    content: @Composable () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            color = LeoTheme.colors.textSecondary,
            fontSize = 14.sp,
            modifier = Modifier.width(90.dp)
        )
        content()
    }
}

@Composable
private fun ReceiptValue(text: String) {
    Text(
        text = text,
        color = LeoTheme.colors.textPrimary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
private fun SaveContactChip(isSaved: Boolean, onClick: () -> Unit) {
    val textRes =
        if (isSaved) R.string.success_contact_saved else R.string.success_contact_save
    val colors = LeoTheme.colors

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colors.iconTileBg)
            .clickable(enabled = !isSaved, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "🦁", fontSize = 12.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(textRes),
            color = if (isSaved) DarkSuccessGreen else colors.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
