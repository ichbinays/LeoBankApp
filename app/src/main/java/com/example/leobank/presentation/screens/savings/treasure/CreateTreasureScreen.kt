package com.example.leobank.presentation.screens.savings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.leobank.util.*
import com.example.leobank.R
import com.example.leobank.domain.model.Treasure
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.presentation.components.TopErrorBanner
import kotlinx.coroutines.delay
import java.util.Locale

private val FieldColor = Color(0xFF242426)
private val ChipBgColor = Color(0xFF2A2036)
private val MutedColor = Color(0xFF8E8E93)
private val AccentColor = Color(0xFFB497E7)

private class TreasureCurrencySuffixVisualTransformation(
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

// --- Screen 1: Nəyə pul yığırsınız? ---
@Composable
fun CreateTreasureNameScreen(
    onBackClick: () -> Unit,
    onNextClick: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(200)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            IconButton(onClick = onBackClick, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentColor)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Nəyə pul yığırsınız?",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Məsələn, «iPhone 20 üçün» 😎",
                color = MutedColor,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 40) {
                            name = it
                            if (errorMessage != null && it.isNotBlank()) errorMessage = null
                        }
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(AccentColor),
                    modifier = Modifier.focusRequester(focusRequester),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.Center) {
                            if (name.isEmpty()) {
                                Text("...", color = MutedColor, fontSize = 22.sp)
                            }
                            innerTextField()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            LeoButton(
                text = stringResource(R.string.treasure_btn_next),
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Xəzinənin adını daxil edin"
                    } else {
                        onNextClick(name.trim())
                    }
                },
                enabled = true,
                containerColor = AccentColor,
                contentColor = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(52.dp)
            )
        }

        TopErrorBanner(
            errorMessage = errorMessage,
            onDismiss = { errorMessage = null }
        )
    }
}

// --- Screen 2: Yığmaq istədiyiniz məbləğ ---
@Composable
fun CreateTreasureTargetScreen(
    treasureName: String,
    onBackClick: () -> Unit,
    onNextClick: (Double) -> Unit
) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(200)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            IconButton(onClick = onBackClick, modifier = Modifier.padding(top = 8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentColor)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Yığmaq istədiyiniz məbləğ",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = textFieldValue,
                    onValueChange = { newValue ->
                        val filtered = newValue.text.toAmountInput(maxIntegerDigits = 8, maxFractionDigits = 2)
                        textFieldValue = TextFieldValue(
                            text = filtered,
                            selection = TextRange(filtered.length)
                        )
                        if (errorMessage != null && filtered.isNotEmpty()) errorMessage = null
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(AccentColor),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    visualTransformation = TreasureCurrencySuffixVisualTransformation(" ₼"),
                    modifier = Modifier.focusRequester(focusRequester),
                    decorationBox = { innerTextField ->
                        if (textFieldValue.text.isEmpty()) {
                            Text("0 ₼", color = MutedColor, fontSize = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        } else {
                            innerTextField()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            LeoButton(
                text = "Yadda saxla",
                onClick = {
                    val amount = textFieldValue.text.toDoubleOrNull() ?: 0.0
                    if (amount <= 0.0) {
                        errorMessage = "Hədəf məbləğini daxil edin"
                    } else {
                        onNextClick(amount)
                    }
                },
                containerColor = AccentColor,
                contentColor = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .height(52.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(100 to "100 ₼", 1000 to "1 000 ₼", 10000 to "10 000 ₼").forEach { (value, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(ChipBgColor)
                            .clickable {
                                val current = textFieldValue.text.toDoubleOrNull() ?: 0.0
                                val newAmount = (current + value).toLong()
                                val newText = newAmount.toString()
                                textFieldValue = TextFieldValue(
                                    text = newText,
                                    selection = TextRange(newText.length)
                                )
                                if (errorMessage != null) errorMessage = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = label, color = AccentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        TopErrorBanner(
            errorMessage = errorMessage,
            onDismiss = { errorMessage = null }
        )
    }
}

// --- Screen 3: Yığım qaydaları ---
@Composable
fun CreateTreasureRulesScreen(
    treasureName: String,
    targetAmount: Double,
    onBackClick: () -> Unit,
    onNextClick: (balanceRounding: Double, expenseRounding: Double, expensePercentage: Double, regularPayment: Double) -> Unit
) {
    var selectedBalanceRounding by remember { mutableStateOf(0.0) }
    var selectedExpenseRounding by remember { mutableStateOf(0.0) }
    var selectedExpensePercentage by remember { mutableStateOf(0.0) }
    var regularPayment by remember { mutableStateOf(0.0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.padding(top = 8.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentColor)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Yığım qaydaları",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            RuleSection(
                emoji = "💰",
                title = "Balansın yuvarlaqlaşdırılması",
                options = listOf(0.0 to "0 ₼", 1.0 to "1 ₼", 5.0 to "5 ₼", 10.0 to "10 ₼"),
                selected = selectedBalanceRounding,
                onSelect = { selectedBalanceRounding = it },
                description = "Misal: günün sonunda balans 998.23 ₼ təşkil edir, siz balansın 10 ₼-dək yuvarlaqlaşdırılmasını seçmisiniz. Günün sonunda Xəzinəyə 8.23 ₼ köçürüləcək."
            )

            HorizontalDivider(color = Color(0xFF1C1C1E), thickness = 1.dp)

            RuleSection(
                emoji = "🛍️",
                title = "Xərclərin yuvarlaqlaşdırılması",
                options = listOf(0.0 to "0 ₼", 1.0 to "1 ₼", 5.0 to "5 ₼", 10.0 to "10 ₼"),
                selected = selectedExpenseRounding,
                onSelect = { selectedExpenseRounding = it },
                description = "Misal: siz 45.70 ₼ məbləğində alış-veriş edirsiniz. Xərclərin 10 ₼-dək yuvarlaqlaşdırılmasını seçmisiniz. Alış-verişdən sonra kartdan 50 ₼ çıxılacaq və bu məbləğdən Xəzinəyə 4.30 ₼ köçürüləcək"
            )

            HorizontalDivider(color = Color(0xFF1C1C1E), thickness = 1.dp)

            RuleSection(
                emoji = "🍕",
                title = "Xərclərdən faiz",
                options = listOf(0.0 to "0%", 1.0 to "1%", 3.0 to "3%", 5.0 to "5%", 7.0 to "7%", 10.0 to "10%"),
                selected = selectedExpensePercentage,
                onSelect = { selectedExpensePercentage = it },
                description = "Misal: siz 100 ₼ dəyərində alış-veriş edirsiniz. Hər xərcdən 10% hesablanma şərtini seçmisiniz. Alış-verişdən sonra 110 ₼ çıxılacaq və bu məbləğdən Xəzinəyə 10 ₼ köçürüləcək"
            )

            HorizontalDivider(color = Color(0xFF1C1C1E), thickness = 1.dp)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🗓️", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Müntəzəm ödənişlər", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${regularPayment.toInt()} ₼",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(FieldColor)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (regularPayment >= 5.0) regularPayment -= 5.0 },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.White)
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = { regularPayment += 5.0 },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.White)
                        }
                    }
                }

                Text(
                    text = "Misal: siz Xəzinənin balansının hər gün avtomatik 5 ₼ artırılmasını təyin edə bilərsiniz",
                    color = MutedColor,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        LeoButton(
            text = "Yadda saxla",
            onClick = {
                onNextClick(
                    selectedBalanceRounding,
                    selectedExpenseRounding,
                    selectedExpensePercentage,
                    regularPayment
                )
            },
            containerColor = AccentColor,
            contentColor = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .height(52.dp)
        )
    }
}

@Composable
private fun RuleSection(
    emoji: String,
    title: String,
    options: List<Pair<Double, String>>,
    selected: Double,
    onSelect: (Double) -> Unit,
    description: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(FieldColor)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { (value, label) ->
                val isSelected = selected == value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) AccentColor else Color.Transparent)
                        .clickable { onSelect(value) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Text(
            text = description,
            color = MutedColor,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

// --- Screen 4: İlk balansartırmanızı həyata keçirin (Real-time dynamic balance check) ---
@Composable
fun CreateTreasureFirstTopUpScreen(
    name: String,
    targetAmount: Double,
    balanceRounding: Double,
    expenseRounding: Double,
    expensePercentage: Double,
    regularPayment: Double,
    onBackClick: () -> Unit,
    onSuccess: (Treasure) -> Unit,
    viewModel: CreateTreasureViewModel = hiltViewModel()
) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    val state by viewModel.uiState.collectAsState()
    var localError by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    val enteredAmount = remember(textFieldValue.text) {
        textFieldValue.text.toDoubleOrNull() ?: 0.0
    }
    val isInsufficientBalance = remember(enteredAmount, state.availableBalance) {
        state.availableBalance > 0.0 && enteredAmount > state.availableBalance
    }

    LaunchedEffect(Unit) {
        delay(200)
        focusRequester.requestFocus()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentColor)
                }

                TextButton(
                    onClick = {
                        viewModel.createTreasure(
                            name = name,
                            targetAmount = targetAmount,
                            balanceRounding = balanceRounding,
                            expenseRounding = expenseRounding,
                            expensePercentage = expensePercentage,
                            regularPayment = regularPayment,
                            initialDeposit = 0.0,
                            onSuccess = onSuccess
                        )
                    }
                ) {
                    Text("Ötür", color = AccentColor, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "İlk balansartırmanızı həyata keçirin",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "🤑 İllik 6% qazanacaqsınız",
                color = MutedColor,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = textFieldValue,
                    onValueChange = { newValue ->
                        val filtered = newValue.text.toAmountInput(maxIntegerDigits = 8, maxFractionDigits = 2)
                        textFieldValue = TextFieldValue(
                            text = filtered,
                            selection = TextRange(filtered.length)
                        )
                        if (localError != null) localError = null
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = if (isInsufficientBalance) Color(0xFFE0606E) else Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(AccentColor),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    visualTransformation = TreasureCurrencySuffixVisualTransformation(" ₼"),
                    modifier = Modifier.focusRequester(focusRequester),
                    decorationBox = { innerTextField ->
                        if (textFieldValue.text.isEmpty()) {
                            Text("0 ₼", color = MutedColor, fontSize = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        } else {
                            innerTextField()
                        }
                    }
                )
            }

            if (isInsufficientBalance) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Kartınızda kifayət qədər vəsait yoxdur (Balans: ${String.format(Locale.US, "%.2f", state.availableBalance)} ₼)",
                    color = Color(0xFFE0606E),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            LeoButton(
                text = "Balansı artır",
                onClick = {
                    if (isInsufficientBalance) {
                        localError = "Kartınızda kifayət qədər vəsait yoxdur (Balans: ${String.format(Locale.US, "%.2f", state.availableBalance)} ₼)"
                    } else {
                        viewModel.createTreasure(
                            name = name,
                            targetAmount = targetAmount,
                            balanceRounding = balanceRounding,
                            expenseRounding = expenseRounding,
                            expensePercentage = expensePercentage,
                            regularPayment = regularPayment,
                            initialDeposit = enteredAmount,
                            onSuccess = onSuccess
                        )
                    }
                },
                isLoading = state.isLoading,
                containerColor = AccentColor,
                contentColor = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .height(52.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(5 to "5 ₼", 10 to "10 ₼", 50 to "50 ₼", 100 to "100 ₼").forEach { (value, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(ChipBgColor)
                            .clickable {
                                val current = textFieldValue.text.toDoubleOrNull() ?: 0.0
                                val newAmount = (current + value).toLong()
                                val newText = newAmount.toString()
                                textFieldValue = TextFieldValue(
                                    text = newText,
                                    selection = TextRange(newText.length)
                                )
                                if (localError != null) localError = null
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = label, color = AccentColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        TopErrorBanner(
            errorMessage = localError ?: state.error,
            onDismiss = {
                localError = null
                viewModel.onErrorDismissed()
            }
        )
    }
}
