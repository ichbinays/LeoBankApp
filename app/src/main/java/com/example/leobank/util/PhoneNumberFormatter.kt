package com.example.leobank.util

object PhoneNumberFormatter {
    private const val MASK = "+994 XX XXX XX XX"

    fun getFormattedString(input: String): String {
        if (input.isEmpty()) return MASK

        val sb = StringBuilder()
        var inputIdx = 0

        for (mChar in MASK) {
            if (inputIdx >= input.length) break

            if (mChar == ' ') {
                sb.append(" ")
                if (inputIdx < input.length && input[inputIdx] == ' ') inputIdx++
            } else {
                sb.append(input[inputIdx])
                inputIdx++
            }
        }

        if (inputIdx < input.length) {
            sb.append(input.substring(inputIdx))
        }

        return sb.toString()
    }

    fun getMask() = MASK
}
