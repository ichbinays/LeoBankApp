package com.example.leobank.presentation.components

data class TopUpSuccessUiModel(
    val amount: String,
    val receiverAccount: String,
    val receiverBank: String,
    val senderName: String,
    val senderAccount: String,
    val dateTime: String,
    val isContactSaved: Boolean = false
)
