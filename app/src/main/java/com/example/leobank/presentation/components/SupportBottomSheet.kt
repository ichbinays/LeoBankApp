package com.example.leobank.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.WifiCalling3
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.appcompat.app.AppCompatDelegate
import com.example.leobank.R
import com.example.leobank.ui.theme.LeoBankTheme
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkAccentPurpleDeep
import com.example.leobank.ui.theme.DarkSuccessTeal
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextPrimary
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.ui.theme.GradientMintBottom
import com.example.leobank.ui.theme.LightSuccessRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportBottomSheet(
    onDismissRequest: () -> Unit,
    onSupportItemClick: (String) -> Unit = {},
    onLanguageSelected: (String) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        dragHandle = null
    ) {
        SupportBottomSheetContent(
            onSupportItemClick = onSupportItemClick,
            onLanguageSelected = onLanguageSelected
        )
    }
}

@Composable
fun SupportBottomSheetContent(
    onSupportItemClick: (String) -> Unit = {},
    onLanguageSelected: (String) -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val currentLocales = AppCompatDelegate.getApplicationLocales()
    val currentLangCode = if (!currentLocales.isEmpty) {
        currentLocales.get(0)?.language
    } else {
        configuration.locales[0].language
    }
    
    val initialLanguage = when (currentLangCode) {
        "en" -> "English"
        "ru" -> "Русский"
        else -> "Azərbaycan dili"
    }

    var showLanguageSelection by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf(initialLanguage) }

    val languages = listOf("Azərbaycan dili", "English", "Русский")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        if (showLanguageSelection) {
            Text(
                text = stringResource(R.string.support_language_label),
                color = DarkTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            languages.forEach { language ->
                val isSelected = language == selectedLanguage
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedLanguage = language
                            onLanguageSelected(language)
                            showLanguageSelection = false
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language,
                        color = if (isSelected) DarkTextPrimary else DarkTextSecondary,
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f)
                    )

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = DarkAccentPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            Text(
                text = stringResource(R.string.support_bottom_sheet_title),
                color = DarkTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            SupportItem(
                iconResId = R.drawable.icon_whatsapp,
                bgColor = DarkSuccessTeal,
                title = stringResource(R.string.support_whatsapp),
                onClick = { onSupportItemClick("whatsapp") }
            )

            SupportItem(
                iconResId = R.drawable.icon_telegram,
                bgColor = GradientMintBottom,
                title = stringResource(R.string.support_telegram),
                onClick = { onSupportItemClick("telegram") }
            )

            SupportItem(
                iconResId = R.drawable.icon_messenger,
                bgColor = LightSuccessRed,
                title = stringResource(R.string.support_facebook),
                onClick = { onSupportItemClick("facebook") }
            )

            SupportItem(
                imageVector = Icons.Default.WifiCalling3,
                bgColor = DarkAccentPurpleDeep,
                title = stringResource(R.string.support_viber),
                onClick = { onSupportItemClick("viber") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Divider(
                color = Color(0xFF333333),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageSelection = true }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(DarkSuccessTeal, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.icon_language),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.support_language_label),
                        color = DarkTextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = selectedLanguage,
                        color = DarkTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportItem(
    iconResId: Int? = null,
    imageVector: ImageVector? = null,
    bgColor: Color,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (iconResId != null) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = title,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            } else if (imageVector != null) {
                Icon(
                    imageVector = imageVector,
                    contentDescription = title,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = DarkTextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SupportBottomSheetPreview() {
    LeoBankTheme {
        SupportBottomSheetContent(
            onSupportItemClick = {},
            onLanguageSelected = {}
        )
    }
}
