package com.example.leobank.presentation.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.WifiCalling3
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.ui.theme.LeoTheme
import androidx.core.net.toUri

@Composable
fun SupportOverlayScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val colors = LeoTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = colors.accent
                    )
                }
            }

            Text(
                text = stringResource(R.string.support_bottom_sheet_title),
                color = colors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.support_section_messengers),
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    SupportMessengerItem(
                        iconResId = R.drawable.icon_whatsapp,
                        bgColor = Color(0xFF25D366),
                        title = stringResource(R.string.support_whatsapp),
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW,
                                    "https://wa.me/994507523023".toUri())
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }

                item {
                    SupportMessengerItem(
                        iconResId = R.drawable.icon_telegram,
                        bgColor = Color(0xFF229ED9),
                        title = stringResource(R.string.support_telegram),
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW,
                                    "https://t.me/leobank_az".toUri())
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }

                item {
                    SupportMessengerItem(
                        iconResId = R.drawable.icon_messenger,
                        bgColor = Color(0xFFF43F5E),
                        title = stringResource(R.string.support_facebook),
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, "https://m.me/leobank.az".toUri())
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }

                item {
                    SupportMessengerItem(
                        imageVector = Icons.Default.WifiCalling3,
                        bgColor = Color(0xFF8B5CF6),
                        title = stringResource(R.string.support_viber),
                        onClick = { }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.support_section_phone),
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                item {
                    SupportPhoneItem(
                        icon = Icons.Default.Call,
                        bgColor = Color(0xFF475569),
                        label = stringResource(R.string.support_label_in_az),
                        phoneValue = "*7773",
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, "tel:*7773".toUri())
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }

                item {
                    SupportPhoneItem(
                        icon = Icons.Default.Language,
                        bgColor = Color(0xFFD97706),
                        label = stringResource(R.string.support_label_abroad),
                        phoneValue = "+994 12 310 14 88",
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, "tel:+994123101488".toUri())
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportMessengerItem(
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
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (iconResId != null) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            } else if (imageVector != null) {
                Icon(
                    imageVector = imageVector,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = LeoTheme.colors.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SupportPhoneItem(
    icon: ImageVector,
    bgColor: Color,
    label: String,
    phoneValue: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = label,
                color = LeoTheme.colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = phoneValue,
                color = LeoTheme.colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
