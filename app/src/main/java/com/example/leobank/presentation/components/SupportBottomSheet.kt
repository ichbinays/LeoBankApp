package com.example.leobank.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SupportBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    SupportOverlayScreen(
        onDismiss = onDismissRequest,
        modifier = modifier
    )
}
