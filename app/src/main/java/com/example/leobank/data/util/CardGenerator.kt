package com.example.leobank.data.util

import java.security.SecureRandom
import java.util.Calendar

object CardGenerator {
    private const val CARD_LENGTH = 16
    private const val CARD_PREFIX = 4
    private const val VALID_YEARS = 4
    private val random = SecureRandom()

    fun number(): String {
        val digits = IntArray(CARD_LENGTH)
        digits[0] = CARD_PREFIX
        for (i in 1 until CARD_LENGTH - 1) digits[i] = random.nextInt(10)

        var sum = 0
        for (i in 0 until CARD_LENGTH - 1) {
            var d = digits[i]
            if (i % 2 == 0) { d *= 2; if (d > 9) d -= 9 }
            sum += d
        }
        digits[CARD_LENGTH - 1] = (10 - sum % 10) % 10
        return digits.joinToString("").chunked(4).joinToString(" ")
    }

    fun cvv(): String = "%03d".format(random.nextInt(1000))

    fun expiry(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.YEAR, VALID_YEARS) }
        return "%02d/%02d".format(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR) % 100)
    }
}
