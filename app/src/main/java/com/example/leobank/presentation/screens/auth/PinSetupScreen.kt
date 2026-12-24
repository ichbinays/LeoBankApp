package com.example.leobank.presentation.screens.auth

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoPinScreen
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
@Composable
fun PinSetupScreen(
    onNavigateHome: () -> Unit,
    onNavigateToLogin: () -> Unit = {},
    onSupportClick: () -> Unit,
    viewModel: PinSetupViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(
        checkNotNull(LocalViewModelStoreOwner.current) {
            "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
        },
        null
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    LaunchedEffect(Unit) {
        if (viewModel.isUnlockMode && activity != null && viewModel.isBiometricEnabled) {
            viewModel.triggerBiometricUnlock(activity, onNavigateHome)
        }
    }

    PinSetupContent(
        uiState = uiState,
        isUnlockMode = viewModel.isUnlockMode,
        userProfileImage = viewModel.userProfileImage,
        onKeyClick = { key -> viewModel.onKeyClick(key, activity, onNavigateHome) },
        onForgotPinClick = { viewModel.onForgotPinClick() },
        onConfirmForgotPin = { viewModel.confirmForgotPin(onNavigateToLogin) },
        onDismissForgotPinDialog = { viewModel.dismissForgotPinDialog() },
        onBiometricChoice = { accepted ->
            viewModel.onBiometricConfirmationChoice(accepted, activity, onNavigateHome)
        },
        onSupportClick = onSupportClick
    )
}

@Composable
fun PinSetupContent(
    uiState: PinSetupUiState,
    isUnlockMode: Boolean = false,
    userProfileImage: String = "",
    onKeyClick: (String) -> Unit,
    onForgotPinClick: () -> Unit = {},
    onConfirmForgotPin: () -> Unit = {},
    onDismissForgotPinDialog: () -> Unit = {},
    onBiometricChoice: (Boolean) -> Unit,
    onSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LeoPinScreen(
        title = if (isUnlockMode) stringResource(R.string.pin_unlock_title) else stringResource(R.string.pin_title),
        pinCode = uiState.pinCode,
        userProfileImage = userProfileImage,
        errorText = uiState.errorResId?.let { stringResource(it) },
        isLoading = uiState.isLoading,
        onKeyClick = onKeyClick,
        onSupportClick = onSupportClick,
        onForgotPinClick = if (isUnlockMode) onForgotPinClick else null,
        modifier = modifier
    )

    if (uiState.showForgotPinDialog) {
        AlertDialog(
            onDismissRequest = onDismissForgotPinDialog,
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
                    onClick = onConfirmForgotPin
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
                    onClick = onDismissForgotPinDialog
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

    if (uiState.showBiometricConfirmation) {
        AlertDialog(
            onDismissRequest = {
                onBiometricChoice(false)
            },
            title = {
                Text(
                    text = stringResource(R.string.biometric_title),
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.biometric_desc),
                    color = DarkTextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBiometricChoice(true)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.biometric_allow),
                        color = Color(0xFF9E69FD),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onBiometricChoice(false)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.biometric_skip),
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
