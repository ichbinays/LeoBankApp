package com.example.leobank.presentation.screens.topup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CropFree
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.util.BankBinHelper
import com.example.leobank.util.CardValidator
import com.example.leobank.util.toColorOrDefault

@Composable
fun TopUpFromCardScreen(
    viewModel: TopUpViewModel,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    TopUpFromCardContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onNextClick = onNextClick,
        onCardNumberChange = viewModel::onOtherCardNumberChanged,
        onExpiryChange = viewModel::onExpireDateChanged,
        onCvvChange = viewModel::onCvvChanged,
    )
}

@Composable
private fun TopUpFromCardContent(
    uiState: TopUpUiState,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    onCardNumberChange: (String) -> Unit,
    onExpiryChange: (String) -> Unit,
    onCvvChange: (String) -> Unit
) {
    val cardNumberFocus = remember { FocusRequester() }
    var bannerErrorMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { cardNumberFocus.requestFocus() }

    val errCardIncomplete = stringResource(R.string.error_card_number_incomplete)
    val errCardInvalid = stringResource(R.string.error_card_number_invalid)
    val errExpiryMissing = stringResource(R.string.error_expiry_missing)
    val errExpiryInvalid = stringResource(R.string.error_expiry_invalid)
    val errCvvMissing = stringResource(R.string.error_cvv_missing)
    val errCvvInvalid = stringResource(R.string.error_cvv_invalid)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            TopUpTopBar(onBackClick = onBackClick)

            Spacer(modifier = Modifier.weight(1f))

            PaymentCard(
                uiState = uiState,
                cardNumberFocus = cardNumberFocus,
                onCardNumberChange = { input ->
                    onCardNumberChange(input)
                    val clean = input.filter { it.isDigit() }
                    if (clean.length == TopUpUiState.CARD_NUMBER_LENGTH) {
                        if (!BankBinHelper.isKnownBin(clean) || !CardValidator.isCardNumberValid(clean)) {
                            bannerErrorMessage = errCardInvalid
                        } else if (bannerErrorMessage == errCardInvalid) {
                            bannerErrorMessage = null
                        }
                    }
                },
                onExpiryChange = { input ->
                    onExpiryChange(input)
                    if (bannerErrorMessage == errExpiryMissing || bannerErrorMessage == errExpiryInvalid) {
                        bannerErrorMessage = null
                    }
                },
                onCvvChange = { input ->
                    onCvvChange(input)
                    if (bannerErrorMessage == errCvvMissing || bannerErrorMessage == errCvvInvalid) {
                        bannerErrorMessage = null
                    }
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            NextButton(
                onClick = {
                    val cleanDigits = uiState.otherCardNumber.filter { it.isDigit() }
                    val errorMsg = when {
                        cleanDigits.length < TopUpUiState.CARD_NUMBER_LENGTH -> errCardIncomplete
                        !BankBinHelper.isKnownBin(cleanDigits) || !CardValidator.isCardNumberValid(cleanDigits) -> errCardInvalid
                        uiState.expireDate.length < TopUpUiState.EXPIRY_LENGTH -> errExpiryMissing
                        !uiState.isExpiryValid -> errExpiryInvalid
                        uiState.cvv.length < TopUpUiState.CVV_LENGTH -> errCvvMissing
                        !uiState.isCvvValid -> errCvvInvalid
                        else -> null
                    }

                    if (errorMsg != null) {
                        bannerErrorMessage = errorMsg
                    } else {
                        bannerErrorMessage = null
                        onNextClick()
                    }
                }
            )
        }

        TopErrorBanner(
            errorMessage = bannerErrorMessage,
            onDismiss = { bannerErrorMessage = null },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding()
        )
    }
}

@Composable
private fun TopUpTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = colorResource(R.color.topup_btn_purple)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.topup_title_from_card),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PaymentCard(
    uiState: TopUpUiState,
    cardNumberFocus: FocusRequester,
    onCardNumberChange: (String) -> Unit,
    onExpiryChange: (String) -> Unit,
    onCvvChange: (String) -> Unit
) {
    val borderColor = uiState.bankInfo.borderHexColor.toColorOrDefault(MaterialTheme.colorScheme.primary)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .aspectRatio(1.586f)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1F1F21))
            .border(BorderStroke(2.dp, borderColor), RoundedCornerShape(24.dp))
            .padding(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CardHeader(uiState = uiState)

            CardInputField(
                label = stringResource(R.string.topup_label_card_number),
                value = uiState.otherCardNumber,
                mask = "0000 0000 0000 0000",
                textSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                onValueChange = onCardNumberChange,
                imeAction = ImeAction.Next,
                modifier = Modifier.focusRequester(cardNumberFocus)
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                CardInputField(
                    label = stringResource(R.string.topup_label_expiry),
                    value = uiState.expireDate,
                    mask = "00/00",
                    textSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    onValueChange = onExpiryChange,
                    imeAction = ImeAction.Next,
                    modifier = Modifier.weight(1f)
                )
                CardInputField(
                    label = stringResource(R.string.topup_label_cvv),
                    value = uiState.cvv,
                    mask = "000",
                    textSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                    onValueChange = onCvvChange,
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done,
                    isPassword = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        uiState.bankInfo.cardNetworkLogoResId?.let { networkRes ->
            Image(
                painter = painterResource(networkRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomEnd,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .height(32.dp)
                    .widthIn(max = 56.dp)
            )
        }
    }
}

@Composable
private fun CardHeader(uiState: TopUpUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        uiState.bankInfo.cardLogoResId?.let { logoRes ->
            Image(
                painter = painterResource(logoRes),
                contentDescription = uiState.bankInfo.bankName,
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterStart,
                modifier = Modifier
                    .height(32.dp)
                    .widthIn(max = 180.dp)
            )
        } ?: Spacer(modifier = Modifier.width(1.dp))

        Icon(
            imageVector = Icons.Default.CropFree,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun CardInputField(
    label: String,
    value: String,
    mask: String,
    textSize: TextUnit,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.SemiBold,
    letterSpacing: TextUnit = 1.sp,
    keyboardType: KeyboardType = KeyboardType.Number,
    imeAction: ImeAction = ImeAction.Next,
    isPassword: Boolean = false
) {
    val placeholderColor = Color.White.copy(alpha = 0.4f)
    val transformation = remember(mask, placeholderColor, isPassword) {
        MaskVisualTransformation(
            mask = mask,
            placeholderColor = placeholderColor,
            isPassword = isPassword,
            passwordChar = '●'
        )
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = Color.White,
                fontSize = textSize,
                fontWeight = fontWeight,
                letterSpacing = letterSpacing
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = transformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction)
        )
    }
}

@Composable
private fun NextButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF9D84EC),
            contentColor = Color.Black
        )
    ) {
        Text(
            text = stringResource(R.string.topup_btn_next),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
