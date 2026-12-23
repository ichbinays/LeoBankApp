package com.example.leobank.presentation.screens.savings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.res.stringResource
import com.example.leobank.R
import java.util.Locale
import java.math.BigDecimal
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
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.ui.theme.LeoTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LeoAmountInputScreen(
    title: String,
    subtitle: String? = null,
    availableNote: String? = null,
    initialAmount: String = "",
    minAmount: BigDecimal = BigDecimal("0.01"),
    maxAmount: BigDecimal = BigDecimal("100000.0"),
    maxAllowedAmount: BigDecimal? = null,
    presetAmounts: List<Pair<BigDecimal, String>>? = null,
    buttonText: String = "Davam et",
    isLoading: Boolean = false,
    errorMessageRes: String? = null,
    onAmountSubmitted: ((BigDecimal) -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    onSave: ((BigDecimal) -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val handleSave = onSave ?: onAmountSubmitted ?: {}
    val handleBack = onBack ?: onBackClick ?: {}
    val effectiveMaxAmount = maxAllowedAmount ?: maxAmount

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
    val numericAmount = textFieldValue.text.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val colors = LeoTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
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
                        handleBack()
                    },
                    enabled = !showLoading
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (onInfoClick != null) {
                    IconButton(
                        onClick = onInfoClick,
                        enabled = !showLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = colors.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = colors.textSecondary,
                    fontSize = 14.sp
                )
            }

            if (!availableNote.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = availableNote,
                    color = colors.textSecondary,
                    fontSize = 13.sp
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
                            color = colors.textPrimary,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(colors.accent),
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
                                        color = colors.textSecondary,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = " ₼",
                                        color = colors.textPrimary,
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
            }

            if (!presetAmounts.isNullOrEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    presetAmounts.forEach { (valAmt, label) ->
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    val str = valAmt.toPlainString()
                                    textFieldValue = TextFieldValue(text = str, selection = TextRange(str.length))
                                },
                            shape = CircleShape,
                            color = colors.iconTileBg
                        ) {
                            Text(
                                text = label,
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else if (minAmount.compareTo(BigDecimal.ZERO) > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, colors.divider, RoundedCornerShape(20.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Min. %.2f ₼".format(Locale.US, minAmount),
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            val minErrorMsg = stringResource(R.string.amount_input_error_min, String.format(Locale.US, "%.2f", minAmount))
            val maxErrorMsg = stringResource(R.string.amount_input_error_max, String.format(Locale.US, "%.2f", effectiveMaxAmount))

            LeoButton(
                text = buttonText,
                onClick = {
                    if (numericAmount.compareTo(minAmount) < 0) {
                        errorMessage = minErrorMsg
                    } else if (numericAmount.compareTo(effectiveMaxAmount) > 0) {
                        errorMessage = maxErrorMsg
                    } else {
                        isSubmitting = true
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        coroutineScope.launch {
                            handleSave(numericAmount)
                            isSubmitting = false
                        }
                    }
                },
                isLoading = showLoading,
                containerColor = colors.actionButton,
                contentColor = colors.actionButtonIcon,
                loadingColor = colors.actionButtonIcon,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        TopErrorBanner(
            errorMessage = errorMessage ?: errorMessageRes,
            onDismiss = { errorMessage = null }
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
