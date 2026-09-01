package com.example.leobank.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.leobank.presentation.screens.auth.PhoneLoginScreen
import com.example.leobank.presentation.screens.onboarding.OnboardingScreen

@Composable
fun LeoBankApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screens.OnboardingScreen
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
            PhoneLoginScreen()
        }
    }
}
