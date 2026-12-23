package com.example.leobank.presentation.screens.home.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.presentation.components.TopUpSuccessScreenOverlay
import com.example.leobank.presentation.components.TopUpSuccessUiModel
import com.example.leobank.ui.theme.LeoTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ContactTransferAmountScreen(
    contactName: String,
    contactPhone: String,
    viewModel: TransferViewModel,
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

    val trColors = LeoTheme.colors
    val trTopBgModifier = if (trColors.isDark) {
        Modifier.background(trColors.background)
    } else {
        Modifier.background(Brush.verticalGradient(trColors.transferTopGradient))
    }

    val textPrimaryColor = trColors.textPrimary
    val textSecondaryColor = trColors.textSecondary
    val placeholderColor = textSecondaryColor.copy(alpha = 0.6f)
    val btnColor = trColors.actionButton
    val btnIconColor = trColors.actionButtonIcon

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(trTopBgModifier)
    ) {
        if (uiState.processStep == 1) {
            val userLast4 = remember(uiState.cardNumber) {
                val digits = uiState.cardNumber.filter { it.isDigit() }
                if (digits.length >= 4) digits.takeLast(4) else "1465"
            }
            val formattedAmount = remember(uiState.amountText) {
                val digits = uiState.amountText.filter { it.isDigit() }
                if (digits.isEmpty()) "0" else digits.reversed().chunked(3).joinToString(" ").reversed()
            }
            val currentDateFormatted = remember {
                SimpleDateFormat("H:mm, dd.MM.yyyy", Locale.getDefault()).format(Date())
            }

            val successUiModel = TopUpSuccessUiModel(
                amount = formattedAmount,
                receiverAccount = contactPhone,
                receiverBank = contactName,
                senderName = uiState.cardHolderName.ifEmpty { "İstifadəçi" },
                senderAccount = "*$userLast4 | Leobank",
                dateTime = currentDateFormatted,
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
                            tint = trColors.accent
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (trColors.isDark) Color(0xFF38383A) else trColors.iconTileBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contactName.take(1).uppercase(),
                            color = textPrimaryColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = contactName.ifEmpty { stringResource(R.string.transfer_default_contact_name) },
                            color = textPrimaryColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = contactPhone.ifEmpty { "+994504623738" },
                            color = textSecondaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(trColors.surface)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
                                        val filtered = newValue.text.toAmountInput(maxIntegerDigits = 8, maxFractionDigits = 2)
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
                                cursorBrush = SolidColor(trColors.accent),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    autoCorrectEnabled = false,
                                    imeAction = ImeAction.Done
                                ),
                                visualTransformation = ContactCurrencySuffixVisualTransformation(" ₼"),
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

                        Spacer(modifier = Modifier.height(6.dp))

                        val formattedBalance = String.format(Locale.US, "%.2f", uiState.availableBalance)
                        Text(
                            text = stringResource(R.string.transfer_balance_format, formattedBalance),
                            color = textSecondaryColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        Button(
                            onClick = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                viewModel.executeContactTransfer(
                                    recipientPhone = contactPhone,
                                    onSuccess = {}
                                )
                            },
                            enabled = !uiState.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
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
                                    text = stringResource(R.string.transfer_btn_submit),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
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

private class ContactCurrencySuffixVisualTransformation(private val suffix: String) : VisualTransformation {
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
