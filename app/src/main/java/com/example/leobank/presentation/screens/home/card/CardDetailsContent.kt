package com.example.leobank.presentation.screens.home.card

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.screens.home.animation.BlockedInfoBanner
import com.example.leobank.ui.theme.LeoBankTheme
import com.example.leobank.ui.theme.LeoTheme

@Composable
fun CardDetailsContent(
    scrollState: ScrollState,
    cardAreaHeight: Dp,
    modifier: Modifier = Modifier,
    isBlocked: Boolean = false,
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

        BlockedInfoBanner(
            visible = isBlocked,
            text = stringResource(R.string.card_blocked_info_banner),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val blockTitle = if (isBlocked) stringResource(R.string.card_action_unblock) else stringResource(R.string.card_action_block)
        val blockSubtitle = if (isBlocked) null else stringResource(R.string.card_action_block_subtitle)

        CardActionRow(Icons.Default.Lock, blockTitle, blockSubtitle, onBlockCardClick)
        CardActionRow(Icons.Default.Refresh, stringResource(R.string.card_action_reissue), stringResource(R.string.card_action_reissue_subtitle), onReissueClick)
        CardActionRow(Icons.Default.AccountBalance, stringResource(R.string.card_action_credit_limit), stringResource(R.string.card_action_credit_limit_subtitle), onCreditLimitClick)
        CardActionRow(Icons.Default.Tune, stringResource(R.string.card_action_limits), stringResource(R.string.card_action_limits_subtitle), onLimitsClick)
        CardActionRow(Icons.Default.WorkspacePremium, stringResource(R.string.card_action_status), null, onStatusClick)
        CardActionRow(Icons.Default.MoreHoriz, stringResource(R.string.card_action_pin), null, onPinChangeClick)
        CardActionRow(Icons.Default.Shield, stringResource(R.string.card_action_security), stringResource(R.string.card_action_security_subtitle), onSecuritySettingsClick)
        CardActionRow(Icons.Default.Notifications, stringResource(R.string.card_action_subscriptions), stringResource(R.string.card_action_subscriptions_subtitle), onSubscriptionsClick)
        CardActionRow(Icons.Default.Description, stringResource(R.string.card_action_statements), null, onStatementsClick)
        CardActionRow(Icons.Default.Receipt, stringResource(R.string.card_action_account_details), null, onAccountDetailsClick)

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
    val accentColor = LeoTheme.colors.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = accentColor, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(21.dp))
        Column {
            Text(title, color = LeoTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            subtitle?.let {
                Text(it, color = LeoTheme.colors.textSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Preview
@Composable
fun CardDetailsContentPreview() {
    LeoBankTheme {
        CardDetailsContent(
            scrollState = rememberScrollState(),
            cardAreaHeight = 200.dp
        )
    }
}
