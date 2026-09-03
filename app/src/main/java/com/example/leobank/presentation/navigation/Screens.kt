package com.example.leobank.presentation.navigation

import kotlinx.serialization.Serializable

sealed class Screens {

    @Serializable
    object OnboardingScreen : Screens()

    @Serializable
    object PhoneLoginScreen : Screens()

    @Serializable
    object AboutBankScreen : Screens()
}
