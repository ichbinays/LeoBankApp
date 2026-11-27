package com.example.leobank.presentation.screens.home.topup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R

@Composable
fun TopUpFromOtherBankScreen(
    viewModel: TopUpViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val copiedToastText = stringResource(R.string.topup_copied_toast)

    val bgColor = colorResource(R.color.topup_bg)
    val cardBgColor = colorResource(R.color.topup_card_bg)
    val textSecondaryColor = colorResource(R.color.topup_text_secondary)
    val btnPurpleColor = colorResource(R.color.topup_btn_purple)
    val whiteColor = colorResource(R.color.white)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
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
                    tint = btnPurpleColor
                )
            }
        }

        Text(
            text = stringResource(R.string.topup_title_other_bank),
            color = whiteColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 30.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(cardBgColor)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.topup_other_bank_card_label),
                    color = textSecondaryColor,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.userCardNumber,
                        color = whiteColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(uiState.userCardNumber.replace(" ", "")))
                            Toast.makeText(context, copiedToastText, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = textSecondaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            InstructionStepItem(
                emoji = "📝",
                text = stringResource(R.string.topup_other_bank_step1)
            )

            InstructionStepItem(
                emoji = "✅",
                text = stringResource(R.string.topup_other_bank_step2)
            )

            InstructionStepItem(
                emoji = "💸",
                text = stringResource(R.string.topup_other_bank_step3)
            )
        }
    }
}

@Composable
private fun InstructionStepItem(
    emoji: String,
    text: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = text,
            color = colorResource(R.color.white),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 20.sp
        )
    }
}
