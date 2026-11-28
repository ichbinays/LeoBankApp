package com.example.leobank.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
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
import com.example.leobank.presentation.screens.home.topup.MaskVisualTransformation
import com.example.leobank.presentation.screens.home.topup.TopUpUiState
import com.example.leobank.ui.theme.LeoTheme
import com.example.leobank.util.toColorOrDefault

@Composable
fun PaymentCardComponent(
    uiState: TopUpUiState,
    cardNumberFocus: FocusRequester,
    onCardNumberChange: (String) -> Unit,
    showExpiryAndCvv: Boolean = true,
    onExpiryChange: (String) -> Unit = {},
    onCvvChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val cardColors = LeoTheme.colors
    val customHex = uiState.bankInfo.borderHexColor
    val borderColor = if (customHex.isNotEmpty() && customHex != "#2C2C2E") {
        customHex.toColorOrDefault(cardColors.cardInputBorder)
    } else {
        cardColors.cardInputBorder
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .aspectRatio(1.586f)
            .clip(RoundedCornerShape(24.dp))
            .background(cardColors.cardInputBg)
            .border(BorderStroke(2.dp, borderColor), RoundedCornerShape(24.dp))
            .padding(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.bankInfo.cardLogoResId?.let { logoRes ->
                    Image(
                        painter = painterResource(logoRes),
                        contentDescription = uiState.bankInfo.bankName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(50.dp)
                            .widthIn(max = 200.dp)
                    )
                } ?: Spacer(modifier = Modifier.width(1.dp))

                Icon(
                    imageVector = Icons.Default.CropFree,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            CardInputFieldItem(
                label = stringResource(R.string.topup_label_card_number),
                value = uiState.otherCardNumber,
                mask = "0000 0000 0000 0000",
                textSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                onValueChange = onCardNumberChange,
                imeAction = if (showExpiryAndCvv) ImeAction.Next else ImeAction.Done,
                modifier = Modifier.focusRequester(cardNumberFocus)
            )

            if (showExpiryAndCvv) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    CardInputFieldItem(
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
                    CardInputFieldItem(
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
            } else {
                Spacer(modifier = Modifier.height(1.dp))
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
private fun CardInputFieldItem(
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
