package com.example.leobank.util

import java.util.Calendar

object CardValidator {

    private const val MAX_YEARS_AHEAD = 10

    fun isExpiryValid(mmYy: String, now: Calendar = Calendar.getInstance()): Boolean {
        if (mmYy.length != 4 || !mmYy.all(Char::isDigit)) return false

        val month = mmYy.substring(0, 2).toIntOrNull() ?: return false
        val year = 2000 + (mmYy.substring(2, 4).toIntOrNull() ?: return false)
        if (month !in 1..12) return false

        val expiryIndex = year * 12 + month
        val currentIndex = now.get(Calendar.YEAR) * 12 + (now.get(Calendar.MONTH) + 1)

        return expiryIndex >= currentIndex &&
                expiryIndex <= currentIndex + MAX_YEARS_AHEAD * 12
    }

    fun isCvvValid(cvv: String): Boolean =
        cvv.length == 3 && cvv.all(Char::isDigit)

    fun isCardNumberValid(number: String): Boolean {
        val clean = number.filter { it.isDigit() }
        if (clean.length != 16) return false
        val sum = clean.reversed().mapIndexed { i, c ->
            val d = c.digitToInt()
            if (i % 2 == 1) (d * 2).let { if (it > 9) it - 9 else it } else d
        }.sum()
        return sum % 10 == 0
    }
}
