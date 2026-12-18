package com.example.leobank.presentation.screens.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.leobank.R
import com.example.leobank.ui.theme.LeoBankTheme

private data class MenuSettingItemData(
    val id: String,
    val icon: ImageVector,
    val iconTint: Color,
    val titleRes: Int,
    val subtitleRes: Int? = null
)

private val menuSettingsItems = listOf(
    MenuSettingItemData(
        id = "profile",
        icon = Icons.Default.Person,
        iconTint = Color.White,
        titleRes = R.string.menu_profile
    ),
    MenuSettingItemData(
        id = "rates",
        icon = Icons.Default.Language,
        iconTint = Color(0xFF60A5FA),
        titleRes = R.string.menu_rates
    ),
    MenuSettingItemData(
        id = "tips",
        icon = Icons.Default.Lightbulb,
        iconTint = Color(0xFFF59E0B),
        titleRes = R.string.menu_tips
    ),
    MenuSettingItemData(
        id = "faq",
        icon = Icons.AutoMirrored.Filled.HelpOutline,
        iconTint = Color(0xFF3B82F6),
        titleRes = R.string.menu_faq
    ),
    MenuSettingItemData(
        id = "tariffs",
        icon = Icons.AutoMirrored.Filled.Article,
        iconTint = Color(0xFF10B981),
        titleRes = R.string.menu_tariffs
    ),
    MenuSettingItemData(
        id = "support",
        icon = Icons.AutoMirrored.Filled.Chat,
        iconTint = Color(0xFFB497E7),
        titleRes = R.string.menu_support
    ),
    MenuSettingItemData(
        id = "instagram",
        icon = Icons.Default.CameraAlt,
        iconTint = Color(0xFFEC4899),
        titleRes = R.string.menu_instagram
    ),
    MenuSettingItemData(
        id = "atms",
        icon = Icons.Default.LocationOn,
        iconTint = Color(0xFF14B8A6),
        titleRes = R.string.menu_atms
    ),
    MenuSettingItemData(
        id = "open_banking",
        icon = Icons.Default.AccountBalance,
        iconTint = Color(0xFF9CA3AF),
        titleRes = R.string.menu_open_banking,
        subtitleRes = R.string.menu_open_banking_sub
    ),
    MenuSettingItemData(
        id = "credit_settings",
        icon = Icons.Default.Shield,
        iconTint = Color(0xFFD97706),
        titleRes = R.string.menu_credit_settings
    )
)

@Composable
fun MenuScreen(
    onSupportClick: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    menuViewModel: MenuViewModel = hiltViewModel()
) {
    val scrollState = rememberScrollState()
    val uiState by menuViewModel.uiState.collectAsState()
    var showCurrencySheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(com.example.leobank.ui.theme.LeoTheme.colors.background)
                .statusBarsPadding()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MenuTopCard(
                icon = null,
                isMainCard = true,
                title = stringResource(R.string.menu_card_main),
                subtitle = uiState.mainBalanceFormatted,
                onClick = { onItemClick("main_card") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            MenuTopCard(
                icon = Icons.Default.EmojiEvents,
                iconTint = Color(0xFFB497E7),
                title = stringResource(R.string.menu_upgrade_status),
                onClick = { onItemClick("upgrade_status") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            MenuTopCard(
                icon = Icons.Default.Work,
                iconTint = Color(0xFFB497E7),
                title = stringResource(R.string.menu_business_account),
                onClick = { onItemClick("business_account") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            MenuTopCard(
                icon = Icons.Default.School,
                iconTint = Color(0xFFB497E7),
                title = stringResource(R.string.menu_child_card),
                onClick = { onItemClick("child_card") },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(
            color = com.example.leobank.ui.theme.LeoTheme.colors.divider,
            thickness = 0.8.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MenuFeatureItem(
                    icon = Icons.Default.CardGiftcard,
                    iconBgColor = Color(0xFFE86F88),
                    hasNotificationDot = false,
                    title = stringResource(R.string.menu_cashback),
                    subtitle = uiState.cashbackBalanceFormatted,
                    onClick = { onItemClick("cashback") },
                    modifier = Modifier.weight(1f)
                )
                MenuFeatureItem(
                    icon = Icons.Default.Schedule,
                    iconBgColor = Color(0xFF5CCB82),
                    title = stringResource(R.string.menu_credits),
                    subtitle = stringResource(R.string.menu_credits_sub),
                    onClick = { onItemClick("credits") },
                    modifier = Modifier.weight(1f)
                )
                MenuFeatureItem(
                    icon = Icons.Default.Lock,
                    iconBgColor = Color(0xFFDFAB56),
                    title = stringResource(R.string.menu_savings),
                    subtitle = uiState.savingsBalanceFormatted,
                    onClick = { onItemClick("savings") },
                    modifier = Modifier.weight(1f)
                )
                MenuFeatureItem(
                    icon = Icons.Default.BarChart,
                    iconBgColor = Color(0xFF817EE3),
                    title = stringResource(R.string.menu_expenses),
                    onClick = { onItemClick("expenses") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    MenuFeatureItem(
                        icon = Icons.Default.People,
                        iconBgColor = Color(0xFFE0B058),
                        title = stringResource(R.string.menu_invite),
                        subtitle = stringResource(R.string.menu_invite_sub),
                        onClick = { onItemClick("invite") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f)) {
                    MenuFeatureItem(
                        icon = Icons.Default.Email,
                        iconBgColor = Color(0xFF6BB3F8),
                        title = stringResource(R.string.menu_invite_business),
                        subtitle = stringResource(R.string.menu_invite_business_sub),
                        onClick = { onItemClick("invite_business") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.weight(2f))
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onItemClick("invite_banner") },
            shape = RoundedCornerShape(50.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF3B2F1F), Color(0xFF261D12))
                        ),
                        shape = RoundedCornerShape(50.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF5A4428)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.menu_invite_banner_title),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.menu_invite_banner_url),
                                color = Color(0xFF8E8E93),
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                tint = Color(0xFF8E8E93),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = com.example.leobank.ui.theme.LeoTheme.colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .padding(bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                menuSettingsItems.forEach { item ->
                    MenuSettingsItem(
                        id = item.id,
                        icon = item.icon,
                        iconTint = item.iconTint,
                        title = stringResource(item.titleRes),
                        subtitle = item.subtitleRes?.let { stringResource(it) },
                        profileImageUrl = uiState.profileImageUrl,
                        onClick = {
                            when (item.id) {
                                "support" -> onSupportClick()
                                "rates" -> showCurrencySheet = true
                                else -> onItemClick(item.id)
                            }
                        }
                    )
                }
            }
        }

        if (showCurrencySheet) {
            com.example.leobank.presentation.components.CurrencyRatesBottomSheet(
                onDismiss = { showCurrencySheet = false }
            )
        }

        com.example.leobank.presentation.components.LeoLoadingOverlay(isLoading = uiState.isLoading)
    }
}
}

@Composable
private fun MenuTopCard(
    icon: ImageVector?,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMainCard: Boolean = false,
    subtitle: String? = null,
    iconTint: Color = Color.Unspecified
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isMainCard) {
            Surface(
                modifier = Modifier
                    .width(66.dp)
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1D1D1F),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38383A))
            ) {
                Box(
                    contentAlignment = Alignment.BottomEnd,
                    modifier = Modifier.padding(bottom = 5.dp, end = 7.dp)
                ) {
                    Text(
                        text = "VISA",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .width(56.dp)
                    .height(44.dp),
                shape = RoundedCornerShape(16.dp),
                color = if (com.example.leobank.ui.theme.LeoTheme.colors.isDark) Color(0xFF242426) else com.example.leobank.ui.theme.LeoTheme.colors.iconTileBg
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = title,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp
        )

        if (subtitle != null) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MenuFeatureItem(
    icon: ImageVector,
    iconBgColor: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasNotificationDot: Boolean = false,
    subtitle: String? = null
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.Black,
                    modifier = Modifier.size(26.dp)
                )
            }

            if (hasNotificationDot) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30))
                        .align(Alignment.TopEnd)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 13.sp
        )

        if (subtitle != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MenuSettingsItem(
    id: String,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    profileImageUrl: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (id == "profile") {
                val photoModel: Any = if (!profileImageUrl.isNullOrEmpty()) profileImageUrl else R.drawable.ic_lion
                coil.compose.AsyncImage(
                    model = photoModel,
                    placeholder = painterResource(id = R.drawable.ic_lion),
                    error = painterResource(id = R.drawable.ic_lion),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun MenuScreenPreview() {
    LeoBankTheme {
        MenuScreen()
    }
}
