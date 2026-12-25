package com.example.leobank.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.leobank.presentation.components.SupportBottomSheet
import com.example.leobank.presentation.screens.auth.AboutBankScreen
import com.example.leobank.presentation.screens.auth.CardHolderNameScreen
import com.example.leobank.presentation.screens.auth.PhoneLoginScreen
import com.example.leobank.presentation.screens.auth.PinSetupScreen
import com.example.leobank.presentation.screens.main.MainScreen
import com.example.leobank.presentation.screens.onboarding.OnboardingScreen

@Composable
fun LeoBankApp(
    isLoggedIn: Boolean = false,
    hasPin: Boolean = false
) {
    val navController = rememberNavController()
    var showSupportSheet by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            navController.navigate(Screens.PhoneLoginScreen) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startDestination: Screens = remember(isLoggedIn, hasPin) {
        if (!isLoggedIn) {
            Screens.OnboardingScreen
        } else if (!hasPin) {
            Screens.PinSetupScreen
        } else {
            Screens.MainScreen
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
                },
                onNavigateToCardHolderName = {
                    navController.navigate(Screens.CardHolderNameScreen)
                }
            )
        }

        composable<Screens.CardHolderNameScreen> {
            CardHolderNameScreen(
                onNavigateNext = {
                    navController.navigate(Screens.PinSetupScreen) {
                        popUpTo(Screens.CardHolderNameScreen) { inclusive = true }
                    }
                },
                onBack = {
                    navController.navigate(Screens.PhoneLoginScreen) {
                        popUpTo(Screens.CardHolderNameScreen) { inclusive = true }
                    }
                },
                onSupportClick = {
                    showSupportSheet = true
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
                onNavigateToLogin = {
                    navController.navigate(Screens.PhoneLoginScreen) {
                        popUpTo(0) { inclusive = true }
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
            onDismissRequest = { showSupportSheet = false }
        )
    }
}
