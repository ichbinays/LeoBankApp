package com.example.leobank.presentation.screens.home.topup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.components.PaymentCardComponent
import com.example.leobank.presentation.components.TopErrorBanner
import com.example.leobank.util.BankBinHelper
import com.example.leobank.util.CardValidator
import kotlinx.coroutines.delay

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
    val keyboardController = LocalSoftwareKeyboardController.current
    var bannerErrorMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        delay(100)
        cardNumberFocus.requestFocus()
        keyboardController?.show()
    }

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

            PaymentCardComponent(
                uiState = uiState,
                cardNumberFocus = cardNumberFocus,
                showExpiryAndCvv = true,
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
