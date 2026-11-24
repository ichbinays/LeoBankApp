package com.example.leobank.presentation.screens.transfer

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkBackground
import java.util.Locale

@Composable
fun TransferMoneyScreen(
    viewModel: TransferViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    val formattedRecipientCard = remember(uiState.recipientCardNumber) {
        val raw = uiState.recipientCardNumber
        val sb = StringBuilder()
        for (i in raw.indices) {
            if (i > 0 && i % 4 == 0) sb.append(" ")
            sb.append(raw[i])
        }
        sb.toString()
    }

    val amountValue = uiState.amountText.toDoubleOrNull() ?: 0.0
    val isFormValid = uiState.recipientCardNumber.length == 16 &&
            amountValue > 0.0 &&
            amountValue <= uiState.availableBalance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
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
                    tint = DarkAccentPurple
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = stringResource(R.string.transfer_title),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.transfer_available_balance),
                    color = Color(0xFF8E8E93),
                    fontSize = 14.sp
                )

                Text(
                    text = String.format(Locale.US, "%.2f ₼", uiState.availableBalance),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(BorderStroke(1.dp, Color(0xFF3A3648)), RoundedCornerShape(20.dp))
                .background(Color(0xFF141218))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.transfer_label_recipient),
                    color = Color(0xFF8E8E93),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                BasicTextField(
                    value = formattedRecipientCard,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        viewModel.onRecipientCardChanged(digits)
                    },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    ),
                    cursorBrush = SolidColor(DarkAccentPurple),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    decorationBox = { innerTextField ->
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (uiState.recipientCardNumber.isEmpty()) {
                                Text(
                                    text = "0000 0000 0000 0000",
                                    color = Color(0xFF6E6E73),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.transfer_label_amount),
                    color = Color(0xFF8E8E93),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                BasicTextField(
                    value = uiState.amountText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() || it == '.' }
                        if (filtered.count { it == '.' } <= 1) {
                            viewModel.onAmountTextChanged(filtered)
                        }
                    },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(DarkAccentPurple),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { innerTextField ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (uiState.amountText.isEmpty()) {
                                Text(
                                    text = "0.00",
                                    color = Color(0xFF6E6E73),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            innerTextField()
                            Text(
                                text = " ₼",
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = DarkAccentPurple,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(24.dp)
            )
        } else {
            Button(
                onClick = {
                    viewModel.executeTransfer {
                        Toast.makeText(context, "Köçürmə uğurla yerinə yetirildi!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    }
                },
                enabled = isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9D84EC),
                    disabledContainerColor = Color(0xFF3A3648),
                    contentColor = Color.Black,
                    disabledContentColor = Color(0xFF6E6E73)
                )
            ) {
                Text(
                    text = stringResource(R.string.transfer_btn_submit),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
