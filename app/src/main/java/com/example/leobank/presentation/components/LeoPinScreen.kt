package com.example.leobank.presentation.components

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.leobank.R
import com.example.leobank.util.BiometricHelper

private val PanelColor = Color(0xFF2C2C2E)
private val TitleColor = Color(0xFF8E8E93)
private val AccentColor = Color(0xFF9D84EC)
private val ErrorColor = Color(0xFFEF4444)
private val PawFilled = Color(0xFF723DD5)
private val PawEmpty = Color(0xFF3B3349)
private const val PIN_LENGTH = 4

@Composable
fun LeoPinScreen(
    title: String,
    subtitle: String? = null,
    pinCode: String,
    userProfileImage: String = "",
    errorText: String? = null,
    isLoading: Boolean = false,
    showBiometric: Boolean = true,
    onKeyClick: (String) -> Unit,
    onBackClick: (() -> Unit)? = null,
    onSupportClick: (() -> Unit)? = null,
    onForgotPinClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) {}
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PinHeader(
                userProfileImage = userProfileImage,
                onBackClick = onBackClick,
                onSupportClick = onSupportClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp))
                    .background(PanelColor)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
            ) {
                PinIndicatorSection(
                    title = title,
                    subtitle = subtitle,
                    pinCode = pinCode,
                    errorText = errorText,
                    modifier = Modifier.weight(1f)
                )

                LeoKeypad(
                    onKeyClick = { key ->
                        handleKey(context, key, onKeyClick)
                    },
                    showPlus = false,
                    showBiometric = showBiometric,
                    enabled = !isLoading
                )

                if (onForgotPinClick != null) {
                    Text(
                        text = stringResource(R.string.pin_forgot),
                        color = AccentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clickable(onClick = onForgotPinClick)
                            .padding(vertical = 24.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        LeoLoadingOverlay(isLoading = isLoading)
    }
}

@Composable
private fun PinHeader(
    userProfileImage: String,
    onBackClick: (() -> Unit)?,
    onSupportClick: (() -> Unit)?
) {
    val context = LocalContext.current
    val photoModel: Any = remember(userProfileImage, context) {
        if (userProfileImage.isNotEmpty()) {
            ImageRequest.Builder(context)
                .data(userProfileImage)
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile)")
                .crossfade(true)
                .build()
        } else {
            R.drawable.ic_lion
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(150.dp)
    ) {
        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 12.dp, start = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFFB497E7),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (onSupportClick != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 20.dp, end = 20.dp)
            ) {
                SupportButton(onClick = onSupportClick)
            }
        }

        AsyncImage(
            model = photoModel,
            placeholder = painterResource(R.drawable.ic_lion),
            error = painterResource(R.drawable.ic_lion),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFF3A3A3C))
        )
    }
}

@Composable
private fun PinIndicatorSection(
    title: String,
    subtitle: String?,
    pinCode: String,
    errorText: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = TitleColor,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )

        if (!subtitle.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = Color.White,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(PIN_LENGTH) { index ->
                PawDot(isEntered = index < pinCode.length, isLowered = index % 2 == 1)
            }
        }

        if (!errorText.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorText,
                color = ErrorColor,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PawDot(isEntered: Boolean, isLowered: Boolean) {
    Icon(
        imageVector = Icons.Default.Pets,
        contentDescription = null,
        tint = if (isEntered) PawFilled else PawEmpty,
        modifier = Modifier
            .offset(y = if (isLowered) 6.dp else 0.dp)
            .graphicsLayer { rotationZ = if (isLowered) 75f else 65f }
            .size(22.dp)
    )
}

private fun handleKey(
    context: Context,
    key: String,
    onKeyClick: (String) -> Unit
) {
    val isBiometricKey = key == "biometric" || key == "fingerprint"
    if (!isBiometricKey) {
        onKeyClick(key)
        return
    }

    val activity = context as? FragmentActivity
    if (activity != null && BiometricHelper.isBiometricAvailable(context)) {
        BiometricHelper.showBiometricPrompt(
            activity = activity,
            onSuccess = { onKeyClick("biometric_success") }
        )
    } else {
        onKeyClick(key)
    }
}
