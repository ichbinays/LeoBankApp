package com.example.leobank.presentation.components.card

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.ui.theme.DarkTextSecondary

@Composable
fun CardDetailsContent(
    scrollState: ScrollState,
    cardAreaHeight: Dp,
    modifier: Modifier = Modifier,
    onBlockCardClick: () -> Unit = {},
    onReissueClick: () -> Unit = {},
    onCreditLimitClick: () -> Unit = {},
    onLimitsClick: () -> Unit = {},
    onStatusClick: () -> Unit = {},
    onPinChangeClick: () -> Unit = {},
    onSecuritySettingsClick: () -> Unit = {},
    onSubscriptionsClick: () -> Unit = {},
    onStatementsClick: () -> Unit = {},
    onAccountDetailsClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(cardAreaHeight))

        CardActionRow(Icons.Default.Lock, "Plastik kartı blokla", "İstənilən vaxt onu blokdan çıxara bilərsiniz", onBlockCardClick)
        CardActionRow(Icons.Default.Refresh, "Kartın təkrar buraxılışı", "Fiziki və ya virtual", onReissueClick)
        CardActionRow(Icons.Default.AccountBalance, "Kredit limiti əldə etmək", "15 000 ₼ qədər", onCreditLimitClick)
        CardActionRow(Icons.Default.Tune, "Limitlər", "Köçürmə və nağdlaşdırma üzrə", onLimitsClick)
        CardActionRow(Icons.Default.WorkspacePremium, "Kartınızın statusunu təkmilləşdirin 😎", null, onStatusClick)
        CardActionRow(Icons.Default.MoreHoriz, "PIN-kod dəyişmək", null, onPinChangeClick)
        CardActionRow(Icons.Default.Shield, "Təhlükəsizlik ayarları", "Ödəniş parametrləri", onSecuritySettingsClick)
        CardActionRow(Icons.Default.Notifications, "Abunə idarəetməsi", "Kartla bağlı olan bütün servislər", onSubscriptionsClick)
        CardActionRow(Icons.Default.Description, "Çıxarışlar və arayışlar", null, onStatementsClick)
        CardActionRow(Icons.Default.Receipt, "Hesab rekvizitləri", null, onAccountDetailsClick)

        Spacer(Modifier.height(96.dp))
    }
}

@Composable
private fun CardActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    val purpleColor = Color(0xFFB085E1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = purpleColor, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(21.dp))
        Column {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            subtitle?.let {
                Text(it, color = DarkTextSecondary, fontSize = 11.sp)
            }
        }
    }
}
@Preview
@Composable
fun CardDetailsContentPreview() {
    CardDetailsContent(
        scrollState = rememberScrollState(),
        cardAreaHeight = 200.dp
    )
}
