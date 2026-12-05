package com.example.leobank.presentation.screens.home.topup

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkBackground

data class RequisiteInfo(
    val currency: String,
    val title: String,
    val iban: String,
    val bankName: String,
    val swiftCode: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountRequisitesScreen(
    onBackClick: () -> Unit
) {
    var selectedRequisite by remember { mutableStateOf<RequisiteInfo?>(null) }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val reqColors = com.example.leobank.ui.theme.LeoTheme.colors

    val reqBgModifier = if (reqColors.isDark) {
        Modifier.background(reqColors.background)
    } else {
        Modifier.background(androidx.compose.ui.graphics.Brush.verticalGradient(reqColors.topUpTopGradient))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(reqBgModifier)
            .statusBarsPadding()
            .navigationBarsPadding()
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
                    tint = reqColors.accent
                )
            }
        }

        Text(
            text = stringResource(R.string.topup_title_requisites),
            color = reqColors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            val aznTitle = stringResource(R.string.bank_requisites_azn_title)
            val usdTitle = stringResource(R.string.bank_requisites_usd_title)
            val eurTitle = stringResource(R.string.bank_requisites_eur_title)
            val ibanLabel = stringResource(R.string.bank_requisites_iban_label)

            RequisiteItem(
                symbol = "₼",
                circleColor = Color(0xFF7B78EE),
                title = stringResource(R.string.topup_req_manat),
                subtitle = stringResource(R.string.topup_req_manat_sub),
                onClick = {
                    selectedRequisite = RequisiteInfo(
                        currency = "AZN",
                        title = aznTitle,
                        iban = "AZ02LEO0000012345678901234",
                        bankName = "LeoBank / Unibank CB ASC",
                        swiftCode = "UBKZAZ22"
                    )
                }
            )

            RequisiteItem(
                symbol = "$",
                circleColor = Color(0xFF27AE60),
                title = stringResource(R.string.topup_req_dollar),
                subtitle = stringResource(R.string.topup_req_dollar_sub),
                onClick = {
                    selectedRequisite = RequisiteInfo(
                        currency = "USD",
                        title = usdTitle,
                        iban = "AZ02LEO000009876543210987",
                        bankName = "LeoBank / Unibank CB ASC",
                        swiftCode = "UBKZAZ22"
                    )
                }
            )

            RequisiteItem(
                symbol = "€",
                circleColor = Color(0xFFFA6880),
                title = stringResource(R.string.topup_req_euro),
                subtitle = stringResource(R.string.topup_req_euro_sub),
                onClick = {
                    selectedRequisite = RequisiteInfo(
                        currency = "EUR",
                        title = eurTitle,
                        iban = "AZ02LEO000005555666677778",
                        bankName = "LeoBank / Unibank CB ASC",
                        swiftCode = "UBKZAZ22"
                    )
                }
            )
        }
    }

    selectedRequisite?.let { req ->
        val ibanLabel = stringResource(R.string.bank_requisites_iban_label)
        ModalBottomSheet(
            onDismissRequest = { selectedRequisite = null },
            containerColor = Color(0xFF1C1C1E)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = req.title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                RequisiteDetailRow(
                    label = ibanLabel,
                    value = req.iban,
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(req.iban))
                        Toast.makeText(context, "İBAN kopyalandı", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                RequisiteDetailRow(
                    label = "Bank Adı",
                    value = req.bankName,
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(req.bankName))
                        Toast.makeText(context, "Bank adı kopyalandı", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                RequisiteDetailRow(
                    label = "SWIFT Kodu",
                    value = req.swiftCode,
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(req.swiftCode))
                        Toast.makeText(context, "SWIFT kopyalandı", Toast.LENGTH_SHORT).show()
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun RequisiteItem(
    symbol: String,
    circleColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = symbol,
                color = Color.Black,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = title,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun RequisiteDetailRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = null,
                tint = DarkAccentPurple
            )
        }
    }
}
