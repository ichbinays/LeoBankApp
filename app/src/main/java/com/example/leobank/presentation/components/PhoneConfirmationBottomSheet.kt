package com.example.leobank.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.R
import com.example.leobank.presentation.screens.auth.getFormattedDisplay
import com.example.leobank.ui.theme.DarkAccentPurple

@Composable
fun PhoneConfirmationContent(
    phoneNumber: String,
    onConfirm: () -> Unit,
    onEdit: () -> Unit,
    isLoading: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(DarkAccentPurple.copy(alpha = 0.5f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Smartphone,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = getFormattedDisplay(phoneNumber),
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(32.dp))

        LeoButton(
            text = stringResource(R.string.phone_login_confirm_btn),
            onClick = onConfirm,
            isLoading = isLoading,
            enabled = !isLoading,
            containerColor = DarkAccentPurple,
            contentColor = Color.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.phone_login_edit_btn),
            color = if (isLoading) DarkAccentPurple.copy(alpha = 0.5f) else DarkAccentPurple,
            modifier = Modifier.clickable(enabled = !isLoading) { onEdit() },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}
