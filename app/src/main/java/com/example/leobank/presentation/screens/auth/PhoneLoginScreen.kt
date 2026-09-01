package com.example.leobank.presentation.screens.auth

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.presentation.components.LeoKeypad
import com.example.leobank.presentation.components.SupportButton
import com.example.leobank.ui.theme.LeoBankTheme
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkAccentPurpleLink
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration

import androidx.compose.foundation.layout.statusBarsPadding
import com.example.leobank.presentation.components.SupportBottomSheet
import com.example.leobank.util.LocaleHelper

@Composable
fun PhoneLoginScreen() {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeight < 700.dp

    var phoneNumber by remember { mutableStateOf("") }
    var showSupportSheet by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                SupportButton(onClick = {showSupportSheet = true})
            }

            Spacer(modifier = Modifier.height(if (isSmallScreen) 10.dp else 20.dp))

            Text(
                text = stringResource(id = R.string.phone_login_title),
                color = Color.White,
                fontSize = if (isSmallScreen) 16.sp else 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                lineHeight = if (isSmallScreen) 20.sp else 24.sp,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(if (isSmallScreen) 60.dp else 90.dp))

                Text(
                    text = if (phoneNumber.isEmpty()) "+994" else "+994 $phoneNumber",
                    color = Color.White,
                    fontSize = if (isSmallScreen) 32.sp else 36.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(if (isSmallScreen) 100.dp else 160.dp))

                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.phone_login_terms_prefix),
                        color = DarkTextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.phone_login_terms_link),
                        color = DarkAccentPurpleLink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { }
                    )
                }

                LeoButton(
                    text = stringResource(R.string.phone_login_google_btn),
                    onClick = { },
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    iconResId = R.drawable.ic_google,
                    modifier = Modifier.height(if (isSmallScreen) 50.dp else 56.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LeoButton(
                    text = stringResource(R.string.phone_login_sms_btn),
                    onClick = { },
                    containerColor = Color(0xFF1A1A1A),
                    contentColor = DarkAccentPurple,
                    modifier = Modifier.height(if (isSmallScreen) 50.dp else 56.dp)
                )
                Spacer(modifier = Modifier.height(if (isSmallScreen) 12.dp else 16.dp))
                LeoKeypad(
                    onKeyClick = { key ->
                        when (key) {
                            "back" -> if (phoneNumber.isNotEmpty()) phoneNumber =
                                phoneNumber.dropLast(1)

                            "+" -> if (!phoneNumber.contains("+")) phoneNumber += "+"
                            else -> if (phoneNumber.length < 9) phoneNumber += key
                        }
                    },
                    modifier = Modifier.padding(bottom = 56.dp)
                )
            }
        }
    }
    if (showSupportSheet) {
        SupportBottomSheet(
            onDismissRequest = { showSupportSheet = false },
            onSupportItemClick = { channel ->
                showSupportSheet = false
            },
            onLanguageSelected = { selectedLang ->
                LocaleHelper.changeLanguage(selectedLang)
                showSupportSheet = false
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PhoneLoginScreenPreview() {
    LeoBankTheme {
        PhoneLoginScreen()
    }
}


