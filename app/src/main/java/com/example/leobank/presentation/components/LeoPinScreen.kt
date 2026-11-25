package com.example.leobank.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.leobank.R
import com.example.leobank.ui.theme.DarkBackground
import com.example.leobank.ui.theme.DarkTextSecondary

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
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (onBackClick != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, start = 12.dp),
                contentAlignment = Alignment.TopStart
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFFB497E7),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        if (onSupportClick != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, end = 20.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                SupportButton(onClick = onSupportClick)
            }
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
                    AsyncImage(
                        model = photoModel,
                        placeholder = painterResource(id = R.drawable.ic_lion),
                        error = painterResource(id = R.drawable.ic_lion),
                        contentDescription = "Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))

                Text(
                    text = title,
                    color = DarkTextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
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
                    repeat(4) { index ->
                        val isEntered = index < pinCode.length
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

                if (!errorText.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = errorText,
                        color = Color(0xFFEF4444),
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
                    onKeyClick = { key ->
                        if (key == "biometric" || key == "fingerprint") {
                            val activity = context as? androidx.fragment.app.FragmentActivity
                            if (activity != null && com.example.leobank.util.BiometricHelper.isBiometricAvailable(context)) {
                                com.example.leobank.util.BiometricHelper.showBiometricPrompt(
                                    activity = activity,
                                    onSuccess = {
                                        onKeyClick("biometric_success")
                                    }
                                )
                            } else {
                                onKeyClick(key)
                            }
                        } else {
                            onKeyClick(key)
                        }
                    },
                    showPlus = false,
                    showBiometric = showBiometric,
                    enabled = !isLoading
                )

                if (onForgotPinClick != null) {
                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = stringResource(R.string.pin_forgot),
                        color = Color(0xFF9E69FD),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onForgotPinClick() }
                    )
                }
            }
        }

        LeoLoadingOverlay(isLoading = isLoading)
    }
}
