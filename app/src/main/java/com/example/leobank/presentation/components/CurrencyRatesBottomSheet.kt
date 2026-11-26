package com.example.leobank.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkLabelColor
import com.example.leobank.ui.theme.DarkPanelColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyRatesBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkPanelColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: VALYUTA MƏZƏNNƏSİ
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(R.string.currency_rates_section_general),
                    color = DarkLabelColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                CurrencyRateRow(flag = "🇺🇸", rateText = "1.6915 / 1.7200")
                CurrencyRateRow(flag = "🇪🇺", rateText = "1.8386 / 1.8946")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Section 2: XÜSUSİ KATEQORİYALI ƏMƏLİYYATLAR ÜZRƏ
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(R.string.currency_rates_section_special),
                    color = DarkLabelColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                CurrencyRateRow(flag = "🇺🇸", rateText = "1.6660 / 1.7200")
                CurrencyRateRow(flag = "🇪🇺", rateText = "1.8106 / 1.8946")
            }
        }
    }
}

@Composable
private fun CurrencyRateRow(flag: String, rateText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = flag,
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = rateText,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
