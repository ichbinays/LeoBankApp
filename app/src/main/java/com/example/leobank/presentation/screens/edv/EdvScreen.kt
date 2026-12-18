package com.example.leobank.presentation.screens.edv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.leobank.presentation.components.EdvContent
import com.example.leobank.presentation.components.LeoLoadingOverlay
import com.example.leobank.ui.theme.LeoBankTheme
import com.example.leobank.ui.theme.LeoTheme

@Composable
fun EdvScreen(
    onStartClick: () -> Unit = {},
    viewModel: EdvViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val edvColors = LeoTheme.colors

    val edvTopBgModifier = if (edvColors.isDark) {
        Modifier.background(edvColors.background)
    } else {
        Modifier.background(Brush.verticalGradient(edvColors.edvTopGradient))
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(edvTopBgModifier)
                .statusBarsPadding()
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                color = edvColors.surface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    EdvContent(
                        modifier = Modifier.padding(bottom = 80.dp),
                        isLoading = uiState.isButtonLoading,
                        onStartClick = {
                            viewModel.onStartClick(onSuccess = onStartClick)
                        }
                    )
                }
            }
        }

        LeoLoadingOverlay(isLoading = uiState.isScreenLoading)
    }
}

@Preview
@Composable
fun EdvScreenPreview() {
    LeoBankTheme {
        EdvScreen()
    }
}
