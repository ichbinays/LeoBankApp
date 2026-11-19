package com.example.leobank.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import coil.compose.AsyncImage
import com.example.leobank.R
import com.example.leobank.presentation.components.LeoKeypad
import com.example.leobank.presentation.components.LeoLoadingOverlay
import com.example.leobank.presentation.components.SupportButton
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkSurface
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.ui.theme.LeoBankTheme

@Composable
fun PinSetupScreen(
    onNavigateHome: () -> Unit,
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
        onDismissError = { viewModel.dismissError() },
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
    onDismissError: () -> Unit,
    onBiometricChoice: (Boolean) -> Unit,
    onSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Support Button Top Right
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, end = 20.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            SupportButton(onClick = onSupportClick)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF242424)),
                    contentAlignment = Alignment.Center
                ) {
                    if (userProfileImage.isNotEmpty()) {
                        AsyncImage(
                            model = userProfileImage,
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color(0xFF666666),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                Text(
                    text = if (isUnlockMode) stringResource(R.string.pin_unlock_title) else stringResource(R.string.pin_title),
                    color = DarkTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val isEntered = index < uiState.pinCode.length
                        val yOffset = if (index % 2 == 0) 0.dp else 6.dp
                        val rotationAngle = if (index % 2 == 0) 65f else 75f

                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = if (isEntered) Color(0xFF723DD5) else Color(0xFF3B3349),
                            modifier = Modifier
                                .offset(y = yOffset)
                                .graphicsLayer { rotationZ = rotationAngle }
                                .size(22.dp)
                        )
                    }
                }

                if (uiState.errorResId != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(uiState.errorResId),
                        color = colorResource(R.color.declined_red),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LeoKeypad(
                    onKeyClick = onKeyClick,
                    showPlus = false,
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = stringResource(R.string.pin_forgot),
                    color = Color(0xFF9E69FD),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable {
                        onDismissError()
                    }
                )
            }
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

        LeoLoadingOverlay(isLoading = uiState.isLoading)
    }
}

@Preview(name = "PIN Setup - Initial Empty State", showBackground = true)
@Composable
fun PinSetupPreviewEmpty() {
    LeoBankTheme {
        PinSetupContent(
            uiState = PinSetupUiState(pinCode = ""),
            onKeyClick = {},
            onDismissError = {},
            onBiometricChoice = {},
            onSupportClick = {}
        )
    }
}

@Preview(name = "PIN Setup - Entered Digits State", showBackground = true)
@Composable
fun PinSetupPreviewEntered() {
    LeoBankTheme {
        PinSetupContent(
            uiState = PinSetupUiState(pinCode = "12"),
            onKeyClick = {},
            onDismissError = {},
            onBiometricChoice = {},
            onSupportClick = {}
        )
    }
}

@Preview(name = "PIN Setup - Biometric Dialog State", showBackground = true)
@Composable
fun PinSetupPreviewBiometric() {
    LeoBankTheme {
        PinSetupContent(
            uiState = PinSetupUiState(
                pinCode = "1234",
                showBiometricConfirmation = true
            ),
            onKeyClick = {},
            onDismissError = {},
            onBiometricChoice = {},
            onSupportClick = {}
        )
    }
}
