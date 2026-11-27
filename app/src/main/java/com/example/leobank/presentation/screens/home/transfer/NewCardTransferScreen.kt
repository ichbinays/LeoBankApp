package com.example.leobank.presentation.screens.home.transfer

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
import com.example.leobank.presentation.screens.home.topup.TopUpUiState
import com.example.leobank.presentation.screens.home.topup.TopUpViewModel
import com.example.leobank.util.BankBinHelper
import com.example.leobank.util.CardValidator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun NewCardTransferScreen(
    viewModel: TopUpViewModel,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val cardNumberFocus = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var bannerErrorMessage by remember { mutableStateOf<String?>(null) }
    var isNextLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(100)
        cardNumberFocus.requestFocus()
        keyboardController?.show()
    }

    val errCardIncomplete = stringResource(R.string.error_card_number_incomplete)
    val errCardInvalid = stringResource(R.string.error_card_number_invalid)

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
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.new_card_transfer_title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            PaymentCardComponent(
                uiState = uiState,
                cardNumberFocus = cardNumberFocus,
                showExpiryAndCvv = false,
                onCardNumberChange = { input ->
                    viewModel.onOtherCardNumberChanged(input)
                    val clean = input.filter { it.isDigit() }
                    if (clean.length == TopUpUiState.CARD_NUMBER_LENGTH) {
                        if (!BankBinHelper.isKnownBin(clean) || !CardValidator.isCardNumberValid(clean)) {
                            bannerErrorMessage = errCardInvalid
                        } else if (bannerErrorMessage == errCardInvalid) {
                            bannerErrorMessage = null
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val cleanDigits = uiState.otherCardNumber.filter { it.isDigit() }
                    val errorMsg = when {
                        cleanDigits.length < TopUpUiState.CARD_NUMBER_LENGTH -> errCardIncomplete
                        !BankBinHelper.isKnownBin(cleanDigits) || !CardValidator.isCardNumberValid(cleanDigits) -> errCardInvalid
                        else -> null
                    }

                    if (errorMsg != null) {
                        bannerErrorMessage = errorMsg
                    } else {
                        bannerErrorMessage = null
                        scope.launch {
                            isNextLoading = true
                            delay(800L)
                            isNextLoading = false
                            onNextClick()
                        }
                    }
                },
                enabled = !isNextLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9D84EC),
                    disabledContainerColor = Color(0xFF9D84EC).copy(alpha = 0.6f),
                    contentColor = Color.Black,
                    disabledContentColor = Color.Black
                )
            ) {
                if (isNextLoading) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.topup_btn_next),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        TopErrorBanner(
            errorMessage = bannerErrorMessage,
            onDismiss = { bannerErrorMessage = null },
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding()
        )
    }
}
