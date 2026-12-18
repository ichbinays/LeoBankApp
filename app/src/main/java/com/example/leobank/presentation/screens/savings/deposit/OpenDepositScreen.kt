package com.example.leobank.presentation.screens.savings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.leobank.R
import com.example.leobank.domain.model.DepositOption
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.ui.theme.DarkAccentPurpleLight
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkErrorRed
import com.example.leobank.ui.theme.DarkInputBoxBg
import com.example.leobank.ui.theme.DarkLabelColor
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.PastelOrange

private val depositOptionsList = listOf(
    DepositOption(3, "3 ay", "8%", "7.5%"),
    DepositOption(6, "6 ay", "9%", "8%"),
    DepositOption(9, "9 ay", "9%", "8%"),
    DepositOption(12, "12 ay", "10%", "9%"),
    DepositOption(18, "18 ay", "10.5%", "9.5%", isTaxFree = true),
    DepositOption(24, "24 ay", "10.5%", "9.5%", isTaxFree = true)
)

private val ScreenPadding = 20.dp
private val LionSize = 130.dp
private val CircleSize = 96.dp
private val BadgeSlotHeight = 32.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenDepositScreen(
    onBackClick: () -> Unit = {},
    onSupportClick: () -> Unit = {}
) {
    var showInfoSheet by remember { mutableStateOf(true) }
    var isMonthly by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(depositOptionsList.lastIndex) }

    val selectedOption = depositOptionsList[selectedIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DepositTopBar(
            onBackClick = onBackClick,
            onSupportClick = onSupportClick,
            modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 12.dp)
        )

        DepositHeader(modifier = Modifier.padding(horizontal = ScreenPadding))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            RateCarousel(
                options = depositOptionsList,
                selectedIndex = selectedIndex,
                isMonthly = isMonthly,
                onSelect = { selectedIndex = it }
            )
        }

        TermTabs(
            isMonthly = isMonthly,
            onTabSelected = { isMonthly = it },
            modifier = Modifier.padding(horizontal = ScreenPadding)
        )

        Spacer(modifier = Modifier.height(20.dp))

        NextButton(
            subtitle = "${selectedOption.rate(isMonthly)}, ${selectedOption.durationText}",
            onClick = onBackClick,
            modifier = Modifier
                .padding(horizontal = ScreenPadding)
                .padding(bottom = 16.dp)
        )
    }

    if (showInfoSheet) {
        DepositInfoSheet(onDismiss = { showInfoSheet = false })
    }
}

@Composable
private fun DepositTopBar(
    onBackClick: () -> Unit,
    onSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = DarkAccentPurpleLight,
                modifier = Modifier.size(24.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkSurface,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onSupportClick)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                    contentDescription = null,
                    tint = DarkLabelColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.deposit_open_support),
                    color = DarkLabelColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun DepositHeader(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.king))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(LionSize)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.deposit_open_title),
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.deposit_open_guarantee_subtitle),
            color = com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
private fun RateCarousel(
    options: List<DepositOption>,
    selectedIndex: Int,
    isMonthly: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(options, key = { _, option -> option.months }) { index, option ->
            RateCircle(
                option = option,
                rate = option.rate(isMonthly),
                isSelected = index == selectedIndex,
                onClick = { onSelect(index) }
            )
        }
    }
}

@Composable
private fun RateCircle(
    option: DepositOption,
    rate: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (isSelected) DarkAccentPurpleLight else DarkSurface,
        label = "circleBackground"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(CircleSize)
                .clip(CircleShape)
                .background(background)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = rate,
                    color = if (isSelected) com.example.leobank.ui.theme.LeoTheme.colors.actionButtonIcon else com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = option.durationText,
                    color = if (isSelected) com.example.leobank.ui.theme.LeoTheme.colors.actionButtonIcon.copy(alpha = 0.7f) else com.example.leobank.ui.theme.LeoTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .height(BadgeSlotHeight)
                .padding(top = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (option.isTaxFree) TaxFreeBadge()
        }
    }
}

@Composable
private fun TaxFreeBadge() {
    Surface(shape = RoundedCornerShape(12.dp), color = DarkErrorRed) {
        Text(
            text = stringResource(R.string.deposit_open_badge_tax_free),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun TermTabs(
    isMonthly: Boolean,
    onTabSelected: (isMonthly: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TermTab(
            text = stringResource(R.string.deposit_open_tab_end_of_term),
            isSelected = !isMonthly,
            onClick = { onTabSelected(false) }
        )
        TermTab(
            text = stringResource(R.string.deposit_open_tab_monthly),
            isSelected = isMonthly,
            onClick = { onTabSelected(true) }
        )
    }
}

@Composable
private fun TermTab(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (isSelected) DarkAccentPurpleLight else DarkSurface,
        label = "tabBackground"
    )

    Text(
        text = text,
        color = if (isSelected) Color.Black else Color.White,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun NextButton(
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DarkAccentPurpleLight,
            contentColor = Color.Black
        )
    ) {
        Text(
            text = subtitle,
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositInfoSheet(onDismiss: () -> Unit) {
    val colors = com.example.leobank.ui.theme.LeoTheme.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = PastelOrange,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.deposit_open_sheet_title),
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SheetInfoItem("💸", stringResource(R.string.deposit_open_sheet_item1))
                SheetInfoItem("🗓️", stringResource(R.string.deposit_open_sheet_item2))
                SheetInfoItem("🔒", stringResource(R.string.deposit_open_sheet_item3))
            }

            Spacer(modifier = Modifier.height(32.dp))

            LeoButton(
                text = stringResource(R.string.deposit_open_sheet_ok),
                onClick = onDismiss,
                containerColor = colors.actionButton,
                contentColor = colors.actionButtonIcon,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )
        }
    }
}

@Composable
private fun SheetInfoItem(emoji: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = emoji,
            fontSize = 18.sp,
            modifier = Modifier.padding(end = 12.dp, top = 2.dp)
        )
        Text(
            text = text,
            color = com.example.leobank.ui.theme.LeoTheme.colors.textPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
