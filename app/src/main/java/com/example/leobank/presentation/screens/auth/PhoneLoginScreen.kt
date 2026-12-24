package com.example.leobank.presentation.screens.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.example.leobank.presentation.components.LeoButton
import com.example.leobank.presentation.components.LeoKeypad
import com.example.leobank.presentation.components.LinkGoogleContent
import com.example.leobank.presentation.components.OtpContent
import com.example.leobank.presentation.components.PhoneConfirmationContent
import com.example.leobank.presentation.components.SupportButton
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkAccentPurpleLink
import com.example.leobank.ui.theme.DarkAlertBadge
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.ui.theme.LeoBankTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneLoginScreen(
    onTermsClick: () -> Unit = {},
    onSupportClick: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateToCardHolderName: () -> Unit = {},
    viewModel: PhoneLoginViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull<androidx.lifecycle.ViewModelStoreOwner>(LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            },
        null
    )
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val isSmallScreen = screenHeight < 700.dp

    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current
    val webClientId = stringResource(R.string.default_web_client_id)

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            if (uiState.needsCardHolderName) {
                onNavigateToCardHolderName()
            } else {
                onNavigateHome()
            }
        }
    }

    if (uiState.isCodeSent) {
        OtpContent(
            phoneNumber = uiState.phoneNumber,
            otpCode = uiState.otpCode,
            timerValue = uiState.otpTimer,
            isVerifying = uiState.isLoading,
            isSuccess = uiState.isSuccess,
            onBack = { viewModel.onBackFromOtp() },
            onKeyClick = { viewModel.onOtpKeyClick(it) },
            onSupport = { onSupportClick() },
            onResend = { viewModel.onSendCode() }
        )
    } else if (uiState.showLinkGoogleScreen) {
        LinkGoogleContent(
            onConfirm = { viewModel.onProceedToLinking() },
            onBack = { viewModel.hideLinkGoogleScreen() },
            onSupport = { onSupportClick() },
            isLoading = uiState.isLoading
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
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
                        if (uiState.isLinkingMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { viewModel.onBackFromOtp() }, enabled = !uiState.isLoading) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Geri",
                                        tint = if (uiState.isLoading) DarkAccentPurple.copy(alpha = 0.5f) else DarkAccentPurple
                                    )
                                }
                                SupportButton(onClick = onSupportClick)
                            }
                        } else {
                            SupportButton(onClick = onSupportClick)
                        }
                    }

                    Spacer(modifier = Modifier.height(if (isSmallScreen) 10.dp else 20.dp))

                    Text(
                        text = stringResource(
                            id = if (uiState.isLinkingMode) R.string.phone_login_verify_title 
                                 else R.string.phone_login_title
                        ),
                        color = Color.White,
                        fontSize = if (isSmallScreen) 18.sp else 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = if (isSmallScreen) 24.sp else 28.sp,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    if (uiState.isLinkingMode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.phone_login_verify_subtitle),
                            color = DarkTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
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
                            text = getFormattedDisplay(uiState.phoneNumber),
                            color = Color.White,
                            fontSize = if (isSmallScreen) 32.sp else 36.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(if (isSmallScreen) 100.dp else 160.dp))

                        if (!uiState.isLinkingMode) {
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
                                    modifier = Modifier.clickable(enabled = !uiState.isLoading) { onTermsClick() }
                                )
                            }

                            LeoButton(
                                text = stringResource(R.string.phone_login_google_btn),
                                onClick = { 
                                    viewModel.onGoogleSignIn(context) 
                                },
                                isLoading = uiState.isGoogleLoading,
                                enabled = !uiState.isLoading,
                                containerColor = Color.White,
                                contentColor = Color.Black,
                                iconResId = R.drawable.ic_google,
                                modifier = Modifier.height(if (isSmallScreen) 50.dp else 56.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            LeoButton(
                                text = stringResource(R.string.phone_login_sms_btn),
                                onClick = { viewModel.onSendCode() },
                                isLoading = uiState.isSmsLoading,
                                enabled = !uiState.isLoading,
                                containerColor = Color(0xFF1A1A1A),
                                contentColor = DarkAccentPurple,
                                modifier = Modifier.height(if (isSmallScreen) 50.dp else 56.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(40.dp))
                            LeoButton(
                                text = stringResource(R.string.link_google_btn),
                                onClick = { viewModel.onSendCode() },
                                isLoading = uiState.isSmsLoading,
                                enabled = !uiState.isLoading,
                                containerColor = DarkAccentPurple,
                                contentColor = Color.Black,
                                modifier = Modifier.height(if (isSmallScreen) 50.dp else 56.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(if (isSmallScreen) 12.dp else 16.dp))
                        LeoKeypad(
                            onKeyClick = { viewModel.onKeyClick(it) },
                            modifier = Modifier.padding(bottom = 56.dp),
                            enabled = !uiState.isLoading
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = uiState.error != null,
                enter = slideInVertically { -it },
                exit = slideOutVertically { -it },
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                uiState.error?.let { errorRes ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 40.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = DarkAlertBadge
                    ) {
                        Text(
                            text = stringResource(id = errorRes),
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                    }
                    
                    LaunchedEffect(errorRes) {
                        delay(3000.milliseconds)
                        viewModel.dismissError()
                    }
                }
            }

            if (uiState.showConfirmationSheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.onEditClick() },
                    sheetState = sheetState,
                    containerColor = DarkSurface,
                    dragHandle = null,
                    shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                ) {
                    PhoneConfirmationContent(
                        phoneNumber = uiState.phoneNumber,
                        onConfirm = { viewModel.onConfirmNumber() },
                        onEdit = { viewModel.onEditClick() },
                        isLoading = uiState.isSmsLoading
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhoneLoginScreenPreview() {
    LeoBankTheme {
        PhoneLoginScreen()
    }
}
