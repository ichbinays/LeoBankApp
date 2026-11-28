package com.example.leobank.presentation.screens.home.card

data class CardUiModel(
    val number: String = "•••• •••• •••• ••••",
    val expiry: String = "••/••",
    val cvvHint: String = "😎👽",
    val cvvCode: String = "",
    val isBlocked: Boolean = false
)
