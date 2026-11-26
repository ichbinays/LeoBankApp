package com.example.leobank.presentation.navigation

import kotlinx.serialization.Serializable

sealed class Screens {

    @Serializable
    object OnboardingScreen : Screens()

    @Serializable
    object PhoneLoginScreen : Screens()

    @Serializable
    object PinSetupScreen : Screens()

    @Serializable
    object AboutBankScreen : Screens()

    @Serializable
    object HomeScreen : Screens()

    @Serializable
    object SavingsScreen : Screens()

    @Serializable
    object InvestScreen : Screens()

    @Serializable
    object CashbackScreen : Screens()

    @Serializable
    object MenuScreen : Screens()

    @Serializable
    object MainScreen : Screens()

    @Serializable
    object SavingsAboutScreen : Screens()

    @Serializable
    data class SavingsDetailScreen(val topicId: String) : Screens()

    @Serializable
    object ProfileScreen : Screens()

    @Serializable
    object TopUpOptionsScreen : Screens()

    @Serializable
    object OtherPaymentsScreen : Screens()

    @Serializable
    object TopUpFromOtherBankScreen : Screens()

    @Serializable
    object TopUpFromCardScreen : Screens()

    @Serializable
    data class TopUpAmountScreen(val sourceDescription: String = "Başqa kartdan") : Screens()

    @Serializable
    object TransferMoneyScreen : Screens()

    @Serializable
    object NewCardTransferScreen : Screens()

    @Serializable
    data class TransferAmountScreen(val recipientCard: String = "") : Screens()

    @Serializable
    data class ContactTransferAmountScreen(
        val contactName: String = "",
        val contactPhone: String = ""
    ) : Screens()

    @Serializable
    object AccountRequisitesScreen : Screens()
}
