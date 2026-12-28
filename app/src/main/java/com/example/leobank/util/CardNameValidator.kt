package com.example.leobank.util

import com.example.leobank.R

object CardNameValidator {
    private val blocklist = setOf(
        "TEST", "ADMIN", "USER", "DEFAULT", "NULL", "NONE", "ISTIFADECI", "KART", "SAHIBI",
        "ROOT", "SUPER", "SYSTEM", "MODERATOR", "BOT", "AXMAQ", "MAL", "PIDAS", "SERVER"
    )

    sealed class ValidationResult {
        object Success : ValidationResult()
        data class Error(val messageResId: Int) : ValidationResult()
    }

    fun validate(name: String): ValidationResult {
        val normalized = CardNameNormalizer.normalize(name)

        val words = normalized.split(" ").filter { it.isNotEmpty() }
        if (words.size < 2 || words.any { it.length < 2 }) {
            return ValidationResult.Error(R.string.card_holder_error_format)
        }

        if (Regex("(.)\\1{2,}").containsMatchIn(normalized)) {
            return ValidationResult.Error(R.string.card_holder_error_repeated)
        }

        if (words.any { it in blocklist }) {
            return ValidationResult.Error(R.string.card_holder_error_blocked)
        }

        return ValidationResult.Success
    }
}
