package com.example.leobank.presentation.screens.savings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.compose.ui.res.stringResource
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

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
fun LeoAmountInputScreen(
    title: String,
    subtitle: String? = null,
    availableNote: String? = null,
    topRightText: String? = null,
    onTopRightClick: (() -> Unit)? = null,
    buttonText: String = "",
    presetAmounts: List<Pair<Double, String>> = emptyList(),
    initialAmount: String = "",
    maxAllowedAmount: Double? = null,
    isLoading: Boolean = false,
    onSave: (Double) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val resolvedButtonText = buttonText.ifEmpty { stringResource(R.string.treasure_btn_save) }
    val emptyAmountError = stringResource(R.string.error_invalid_amount)
    val exceedError = stringResource(R.string.error_insufficient_balance)
    var textFieldValue by remember(initialAmount) {
        mutableStateOf(
            TextFieldValue(
                text = initialAmount,
                selection = TextRange(initialAmount.length)
            )
        )
    }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(100.milliseconds)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    val showLoading = isLoading || isSubmitting
    val numericAmount = textFieldValue.text.toDoubleOrNull() ?: 0.0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onBack()
                    },
                    enabled = !showLoading,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = Color(0xFFB497E7),
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (!topRightText.isNullOrEmpty() && onTopRightClick != null) {
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onTopRightClick()
                        },
                        enabled = !showLoading
                    ) {
                        Text(
                            text = topRightText,
                            color = Color(0xFFB497E7),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF8E8E93),
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { newValue ->
                            if (!showLoading) {
                                val filtered = newValue.text.toAmountInput(maxIntegerDigits = 8, maxFractionDigits = 2)
                                textFieldValue = newValue.copy(
                                    text = filtered,
                                    selection = TextRange(filtered.length)
                                )
                            }
                        },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(Color(0xFFB497E7)),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        visualTransformation = CurrencySuffixVisualTransformation(" ₼"),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            if (textFieldValue.text.isEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "0",
                                        color = Color(0xFF6E6E73),
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " ₼",
                                        color = Color.White,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                innerTextField()
                            }
                        }
                    )

                    if (!availableNote.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = availableNote,
                            color = Color(0xFF8E8E93),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            LeoButton(
                text = resolvedButtonText,
                onClick = {
                    if (!showLoading) {
                        if (numericAmount <= 0.0) {
                            errorMessage = emptyAmountError
                        } else if (maxAllowedAmount != null && numericAmount > maxAllowedAmount) {
                            errorMessage = exceedError
                        } else {
                            isSubmitting = true
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            coroutineScope.launch {
                                onSave(numericAmount)
                                isSubmitting = false
                            }
                        }
                    }
                },
                enabled = true,
                isLoading = showLoading,
                containerColor = Color(0xFFB497E7),
                contentColor = Color.Black,
                loadingColor = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )

            if (presetAmounts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    presetAmounts.forEach { (amountValue, amountLabel) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF1E1C24))
                                .border(1.dp, Color(0xFF333336), RoundedCornerShape(20.dp))
                                .clickable(enabled = !showLoading) {
                                    val current = textFieldValue.text.toDoubleOrNull() ?: 0.0
                                    val updated = (current + amountValue).toLong().toString()
                                    textFieldValue = TextFieldValue(
                                        text = updated,
                                        selection = TextRange(updated.length)
                                    )
                                }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = amountLabel,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        TopErrorBanner(
            errorMessage = errorMessage,
            onDismiss = { errorMessage = null }
        )
    }
}
