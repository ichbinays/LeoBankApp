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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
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
import com.example.leobank.util.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private class CurrencySuffixVisualTransformation(
    private val suffix: String = " ₼"
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rawDigits = text.text.filter { it.isDigit() }.take(8)
        val formatted = if (rawDigits.isEmpty()) "" else {
            rawDigits.reversed().chunked(3).joinToString(" ").reversed()
        }
        val resultText = formatted + suffix
        val result = buildAnnotatedString {
            append(resultText)
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                val clamped = offset.coerceAtMost(rawDigits.length)
                val subDigits = rawDigits.take(clamped)
                val subFormatted = if (subDigits.isEmpty()) "" else {
                    subDigits.reversed().chunked(3).joinToString(" ").reversed()
                }
                return subFormatted.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                val clamped = offset.coerceAtMost(resultText.length)
                val subText = resultText.take(clamped)
                return subText.count { it.isDigit() }.coerceIn(0, rawDigits.length)
            }
        }
        return TransformedText(result, offsetMapping)
    }
}

@Composable
fun TopUpAmountScreen(
    viewModel: TopUpViewModel,
    sourceDescription: String = stringResource(R.string.topup_source_other_card),
    onBackClick: () -> Unit,
    onSuccess: () -> Unit,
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

    val bgColor = MaterialTheme.colorScheme.background
    val textPrimaryColor = MaterialTheme.colorScheme.onBackground
    val textSecondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
    val placeholderColor = textSecondaryColor.copy(alpha = 0.5f)
    val btnPurpleColor = colorResource(R.color.topup_btn_purple)
    val blackColor = Color.Black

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
            .background(bgColor)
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

            val successUiModel = TopUpSuccessUiModel(
                amount = formattedAmount,
                receiverAccount = "*$last4",
                receiverBank = uiState.bankInfo.bankName.ifEmpty { "Kapital Bank" },
                senderName = "Aysun Ağazadə",
                senderAccount = "*1465 | Leobank",
                dateTime = SimpleDateFormat("H:mm, dd.MM.yyyy", Locale.getDefault()).format(Date()),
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
                            tint = btnPurpleColor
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
                        cursorBrush = SolidColor(btnPurpleColor),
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
                        containerColor = btnPurpleColor,
                        disabledContainerColor = btnPurpleColor.copy(alpha = 0.6f),
                        contentColor = blackColor,
                        disabledContentColor = blackColor
                    )
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = blackColor,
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
