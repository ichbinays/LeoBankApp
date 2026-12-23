package com.example.leobank.presentation.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.domain.model.Transaction
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkBorderColor
import com.example.leobank.ui.theme.DarkCardBoxBg
import com.example.leobank.ui.theme.DarkLabelColor
import com.example.leobank.ui.theme.PastelBlue
import com.example.leobank.ui.theme.PastelGreen
import com.example.leobank.ui.theme.PastelOrange
import com.example.leobank.ui.theme.PastelPink
import com.example.leobank.ui.theme.PastelPurple
import com.example.leobank.ui.theme.PastelTeal
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionDetailOverlay(
    transaction: Transaction,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    availableBalance: BigDecimal = BigDecimal("155.0"),
    onGoToSavings: (() -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current

    val amountFormatted = remember(transaction.amount, transaction.isIncome) {
        val amountVal = String.format(Locale.US, "%.2f", transaction.amount)
        if (transaction.isIncome) "$amountVal ₼" else "-$amountVal ₼"
    }

    val formattedDate = remember(transaction.timestampMillis) {
        if (transaction.timestampMillis != null) {
            SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(transaction.timestampMillis))
        } else {
            SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
        }
    }

    val brandLogoRes = remember(transaction.title, transaction.iconName) {
        val mappedRes = when {
            transaction.title.contains("Bolt", ignoreCase = true) -> R.drawable.ic_bolt
            transaction.title.contains("Neptun", ignoreCase = true) -> R.drawable.ic_neptun
            transaction.title.contains("Azercell", ignoreCase = true) -> R.drawable.ic_azercell
            transaction.title.contains("Domino", ignoreCase = true) -> R.drawable.ic_domino
            transaction.title.contains("Aloe", ignoreCase = true) -> R.drawable.ic_aloe
            transaction.title.contains("Araz", ignoreCase = true) -> R.drawable.ic_arazmarket
            transaction.title.contains("Bravo", ignoreCase = true) -> R.drawable.ic_bravo
            transaction.title.contains("KFC", ignoreCase = true) -> R.drawable.ic_kfc
            transaction.title.contains("McDonald", ignoreCase = true) -> R.drawable.ic_mcdonalds
            transaction.title.contains("Zara", ignoreCase = true) -> R.drawable.ic_zara
            else -> 0
        }
        if (mappedRes != 0) {
            mappedRes
        } else if (transaction.iconName.isNotEmpty() && transaction.iconName.startsWith("ic_")) {
            context.resources.getIdentifier(transaction.iconName, "drawable", context.packageName).takeIf { it != 0 } ?: 0
        } else {
            0
        }
    }

    val (vectorIcon, iconBgColor) = remember(transaction.iconName, transaction.category, transaction.isIncome) {
        when {
            transaction.category.contains("Xəzinə") || transaction.iconName == "ic_treasure" || transaction.title.contains("Artım") -> Icons.Outlined.ShoppingBag to Color(0xFFD4A359)
            transaction.isIncome || transaction.iconName == "ic_topup" -> Icons.Default.Add to PastelTeal
            transaction.category.contains("Ərzaq") || transaction.category.contains("Groceries") -> Icons.Default.ShoppingCart to PastelGreen
            transaction.category.contains("Nəqliyyat") || transaction.category.contains("Transport") -> Icons.Default.DirectionsCar to PastelBlue
            transaction.category.contains("Mobil") || transaction.category.contains("Mobile") -> Icons.Default.Smartphone to PastelGreen
            transaction.category.contains("Restoran") || transaction.category.contains("Restaurants") -> Icons.Default.Restaurant to PastelOrange
            transaction.category.contains("Geyim") || transaction.category.contains("Clothing") -> Icons.Default.Checkroom to PastelPink
            transaction.category.contains("Kitab") || transaction.category.contains("Books") -> Icons.AutoMirrored.Filled.MenuBook to PastelPurple
            transaction.category.contains("Kommunal") || transaction.category.contains("Utilities") -> Icons.Default.Home to PastelBlue
            else -> Icons.AutoMirrored.Filled.ArrowForward to DarkAccentPurple
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = DarkAccentPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(if (brandLogoRes != 0) Color.Transparent else iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                if (brandLogoRes != 0) {
                    Image(
                        painter = painterResource(brandLogoRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = vectorIcon,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = transaction.title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = amountFormatted,
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkCardBoxBg)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.tx_detail_category),
                            color = DarkLabelColor,
                            fontSize = 14.sp
                        )
                        Text(
                            text = transaction.category,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.tx_detail_balance),
                            color = DarkLabelColor,
                            fontSize = 14.sp
                        )
                        Text(
                            text = String.format(Locale.US, "%.2f ₼", availableBalance),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.tx_detail_date_time),
                            color = DarkLabelColor,
                            fontSize = 14.sp
                        )
                        Text(
                            text = formattedDate,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (transaction.comment.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.tx_detail_comment),
                                color = DarkLabelColor,
                                fontSize = 14.sp
                            )
                            Text(
                                text = transaction.comment,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            HorizontalDivider(color = DarkBorderColor, thickness = 0.8.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = DarkAccentPurple,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = stringResource(R.string.tx_detail_ask_question),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (transaction.category.contains("Xəzinə") || transaction.iconName == "ic_treasure" || transaction.title.contains("Artım") || transaction.title.contains("xəzinə")) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onGoToSavings?.invoke()
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Savings,
                        contentDescription = null,
                        tint = DarkAccentPurple,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Yığım hesabına keçid",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
