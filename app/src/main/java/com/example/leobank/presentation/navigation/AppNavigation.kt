package com.example.leobank.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.leobank.presentation.components.SupportBottomSheet
import com.example.leobank.presentation.screens.auth.AboutBankScreen
import com.example.leobank.presentation.screens.auth.PhoneLoginScreen
import com.example.leobank.presentation.screens.auth.PinSetupScreen
import com.example.leobank.presentation.screens.main.MainScreen
import com.example.leobank.presentation.screens.onboarding.OnboardingScreen
import com.example.leobank.util.LocaleHelper
import com.example.leobank.util.SessionManager

@Composable
fun LeoBankApp() {
    val navController = rememberNavController()
    var showSupportSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val sessionManager = remember(context) { SessionManager(context.applicationContext) }

    val startDestination: Screens = remember(sessionManager) {
        if (sessionManager.isLoggedIn()) {
            Screens.PinSetupScreen
        } else {
            Screens.OnboardingScreen
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<Screens.OnboardingScreen> {
            OnboardingScreen(
                onFinish = {
                    navController.navigate(Screens.PhoneLoginScreen) {
                        popUpTo(Screens.OnboardingScreen) { inclusive = true }
                    }
                }
            )
        }

        composable<Screens.PhoneLoginScreen> {
            PhoneLoginScreen(
                onTermsClick = {
                    navController.navigate(Screens.AboutBankScreen)
                },
                onSupportClick = {
                    showSupportSheet = true
                },
                onNavigateHome = {
                    navController.navigate(Screens.PinSetupScreen) {
                        popUpTo(Screens.PhoneLoginScreen) { inclusive = true }
                    }
                }
            )
        }

        composable<Screens.PinSetupScreen> {
            PinSetupScreen(
                onNavigateHome = {
                    navController.navigate(Screens.MainScreen) {
                        popUpTo(Screens.PinSetupScreen) { inclusive = true }
                    }
                },
                onSupportClick = {
                    showSupportSheet = true
                }
            )
        }

        composable<Screens.AboutBankScreen> {
            AboutBankScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSupportClick = {
                    showSupportSheet = true
                }
            )
        }

        composable<Screens.MainScreen> {
            MainScreen(
                onLogout = {
                    navController.navigate(Screens.PhoneLoginScreen) {
                        popUpTo(Screens.MainScreen) { inclusive = true }
                    }
                }
            )
        }
    }

    if (showSupportSheet) {
        SupportBottomSheet(
            onDismissRequest = { showSupportSheet = false },
            onSupportItemClick = { channel ->
                showSupportSheet = false
            },
            onLanguageSelected = { selectedLang ->
                LocaleHelper.changeLanguage(selectedLang)
                showSupportSheet = false
            }
        )
    }
}
