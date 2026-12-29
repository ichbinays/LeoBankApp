package com.example.leobank.presentation.screens.home.topup

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.components.AzeriCardVerificationScreen
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.presentation.components.TopUpSuccessScreenOverlay
import com.example.leobank.presentation.components.TopUpSuccessUiModel
import com.example.leobank.ui.theme.LeoTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopUpAmountScreen(
    viewModel: TopUpViewModel,
    sourceDescription: String = "",
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val amountFocusRequester = remember { FocusRequester() }

    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = uiState.amountText,
                selection = TextRange(uiState.amountText.length)
            )
        )
    }

    LaunchedEffect(uiState.amountText) {
        if (textFieldValue.text != uiState.amountText) {
            textFieldValue = TextFieldValue(
                text = uiState.amountText,
                selection = TextRange(uiState.amountText.length)
            )
        }
    }

    LaunchedEffect(uiState.processStep) {
        if (uiState.processStep == 0) {
            delay(100)
            amountFocusRequester.requestFocus()
            keyboardController?.show()
        } else {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    val topUpColors = LeoTheme.colors
    val topUpBgModifier = if (topUpColors.isDark) {
        Modifier.background(topUpColors.background)
    } else {
        Modifier.background(Brush.verticalGradient(topUpColors.topUpTopGradient))
    }

    val textPrimaryColor = topUpColors.textPrimary
    val textSecondaryColor = topUpColors.textSecondary
    val placeholderColor = textSecondaryColor.copy(alpha = 0.6f)
    val btnColor = topUpColors.actionButton
    val btnIconColor = topUpColors.actionButtonIcon

    val formattedCardNumber = remember(uiState.otherCardNumber, uiState.userCardNumber) {
        val raw = uiState.otherCardNumber.ifEmpty { uiState.userCardNumber.replace(" ", "") }
        if (raw.length == 16) {
            "${raw.substring(0, 4)} ${raw.substring(4, 8)} ${raw.substring(8, 12)} ${raw.substring(12, 16)}"
        } else if (raw.isNotEmpty()) {
            raw.chunked(4).joinToString(" ")
        } else {
            "5239 1517 6291 8798"
        }
    }

    val bankNameDisplay = uiState.bankInfo.bankName.ifEmpty { "Kapital Bank" }
    val bankLogoRes = uiState.bankInfo.amountLogoResId ?: R.drawable.lg_kapital

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(topUpBgModifier)
    ) {
        if (uiState.processStep == 2) {
            val formattedAmount = remember(uiState.amountText) {
                val digits = uiState.amountText.filter { it.isDigit() }
                if (digits.isEmpty()) "0" else digits.reversed().chunked(3).joinToString(" ").reversed()
            }
            val last4 = remember(uiState.otherCardNumber, uiState.userCardNumber) {
                val raw = uiState.otherCardNumber.ifEmpty { uiState.userCardNumber }
                val digits = raw.filter { it.isDigit() }
                if (digits.length >= 4) digits.takeLast(4) else "8798"
            }

            val userLast4 = remember(uiState.userCardNumber) {
                val digits = uiState.userCardNumber.filter { it.isDigit() }
                if (digits.length >= 4) digits.takeLast(4) else "1465"
            }

            val successUiModel = TopUpSuccessUiModel(
                amount = formattedAmount,
                receiverAccount = "*$last4",
                receiverBank = uiState.bankInfo.bankName.ifEmpty { "Kapital Bank" },
                senderName = uiState.cardHolderName.ifEmpty { "İstifadəçi" },
                senderAccount = "*$userLast4 | Leobank",
                dateTime = SimpleDateFormat("H:mm, dd.MM.yyyy", androidx.compose.ui.text.intl.Locale.current.platformLocale).format(Date()),
                isContactSaved = false
            )

            TopUpSuccessScreenOverlay(
                uiModel = successUiModel,
                onSaveContactClick = { },
                onCancelClick = onSuccess,
                onFinish = onSuccess
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(bankLogoRes),
                        contentDescription = bankNameDisplay,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = formattedCardNumber,
                            color = textPrimaryColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = bankNameDisplay,
                            color = textSecondaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { newValue ->
                            if (uiState.processStep == 0) {
                                val filtered = newValue.text.toAmountInput(maxIntegerDigits = TopUpUiState.MAX_AMOUNT_DIGITS, maxFractionDigits = 2)
                                textFieldValue = newValue.copy(
                                    text = filtered,
                                    selection = TextRange(filtered.length)
                                )
                                viewModel.onAmountTextChanged(filtered)
                            }
                        },
                        enabled = uiState.processStep == 0,
                        readOnly = uiState.processStep != 0,
                        textStyle = TextStyle(
                            color = textPrimaryColor,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(topUpColors.accent),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        visualTransformation = CurrencySuffixVisualTransformation(" ₼"),
                        modifier = Modifier.focusRequester(amountFocusRequester),
                        decorationBox = { innerTextField ->
                            if (uiState.amountText.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "0",
                                        color = placeholderColor,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " ₼",
                                        color = textPrimaryColor,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                innerTextField()
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.topup_commission_note),
                    color = textSecondaryColor,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        viewModel.start3DSecureVerification()
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = btnColor,
                        disabledContainerColor = btnColor.copy(alpha = 0.6f),
                        contentColor = btnIconColor,
                        disabledContentColor = btnIconColor
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = btnIconColor,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.topup_btn_topup),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (uiState.processStep == 1) {
                AzeriCardVerificationScreen(
                    amountText = uiState.amountText,
                    cardNumber = uiState.otherCardNumber.ifEmpty { uiState.userCardNumber },
                    onConfirm = {
                        viewModel.confirmTransaction(sourceDescription)
                    },
                    onBack = {
                        viewModel.cancel3DSecure()
                    }
                )
            }
        }

        TopErrorBanner(
            errorMessage = uiState.errorMessage,
            onDismiss = { viewModel.clearError() },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding()
        )
    }
}

private fun String.toAmountInput(maxIntegerDigits: Int = 8, maxFractionDigits: Int = 2): String {
    val clean = this.replace(',', '.').filter { it.isDigit() || it == '.' }
    val parts = clean.split('.')
    if (parts.size > 2) return this.dropLast(1)

    val integerPart = parts[0].take(maxIntegerDigits)
    if (parts.size == 1) return integerPart

    val fractionPart = parts[1].take(maxFractionDigits)
    return "$integerPart.$fractionPart"
}

private class CurrencySuffixVisualTransformation(private val suffix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val resultText = text.text + suffix
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return offset.coerceIn(0, text.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return if (offset <= text.length) offset else text.length
            }
        }
        return TransformedText(
            text = AnnotatedString(
                text = resultText,
                spanStyles = listOf(
                    AnnotatedString.Range(
                        SpanStyle(fontWeight = FontWeight.Bold),
                        0,
                        resultText.length
                    )
                )
            ),
            offsetMapping = offsetMapping
        )
    }
}
