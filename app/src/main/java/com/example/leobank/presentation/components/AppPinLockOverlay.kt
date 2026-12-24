package com.example.leobank.presentation.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.leobank.R
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.util.AppLockManager
import com.example.leobank.util.BiometricHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun AppPinLockOverlay(
    appLockManager: AppLockManager,
    sessionRepository: SessionRepository,
    onLogoutRequired: () -> Unit = {}
) {
    BackHandler { }

    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val scope = rememberCoroutineScope()

    var pinCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var showForgotPinDialog by remember { mutableStateOf(false) }
    val userProfileImage = sessionRepository.getProfileImageUri()
    val isBiometricEnabled = sessionRepository.isBiometricEnabled()
    val incorrectPinError = stringResource(R.string.pin_error_incorrect)

    LaunchedEffect(Unit) {
        if (isBiometricEnabled && activity != null && BiometricHelper.isBiometricAvailable(activity)) {
            appLockManager.markExternalFlow()
            BiometricHelper.showBiometricPrompt(
                activity = activity,
                onSuccess = {
                    failedAttempts = 0
                    appLockManager.unlock()
                }
            )
        }
    }

    val onKeyClick: (String) -> Unit = { key ->
        if (!isLoading) {
            when (key) {
                "biometric_success" -> {
                    failedAttempts = 0
                    errorText = null
                    pinCode = ""
                    appLockManager.unlock()
                }
                "back" -> {
                    if (pinCode.isNotEmpty()) {
                        pinCode = pinCode.dropLast(1)
                        errorText = null
                    }
                }
                else -> {
                    if (key.all { it.isDigit() } && pinCode.length < 4) {
                        val newPin = pinCode + key
                        pinCode = newPin
                        errorText = null

                        if (newPin.length == 4) {
                            scope.launch {
                                isLoading = true
                                delay(300.milliseconds)
                                if (sessionRepository.verifyPin(newPin)) {
                                    failedAttempts = 0
                                    pinCode = ""
                                    isLoading = false
                                    appLockManager.unlock()
                                } else {
                                    val newCount = failedAttempts + 1
                                    failedAttempts = newCount
                                    pinCode = ""
                                    isLoading = false
                                    if (newCount >= 5) {
                                        onLogoutRequired()
                                    } else {
                                        errorText = incorrectPinError
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    LeoPinScreen(
        title = stringResource(R.string.pin_unlock_title),
        pinCode = pinCode,
        userProfileImage = userProfileImage,
        errorText = errorText,
        isLoading = isLoading,
        showBiometric = isBiometricEnabled,
        onKeyClick = onKeyClick,
        onForgotPinClick = {
            showForgotPinDialog = true
        }
    )

    if (showForgotPinDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPinDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.pin_forgot_dialog_title),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.pin_forgot_dialog_msg),
                    color = DarkTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showForgotPinDialog = false
                        onLogoutRequired()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.pin_forgot_dialog_confirm),
                        color = Color(0xFF9E69FD),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showForgotPinDialog = false }
                ) {
                    Text(
                        text = stringResource(R.string.pin_forgot_dialog_cancel),
                        color = DarkTextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(24.dp)
        )
    }
}
