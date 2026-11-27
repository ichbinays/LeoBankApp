package com.example.leobank.util

private fun Char.isAsciiDigit() = this in '0'..'9'

fun String.digitsOnly(maxLength: Int = Int.MAX_VALUE): String =
    filter { it.isAsciiDigit() }.take(maxLength)

fun String.toAmountInput(
    maxIntegerDigits: Int = 9,
    maxFractionDigits: Int = 2
): String {
    val cleaned = replace(',', '.').filter { it.isAsciiDigit() || it == '.' }
    val dot = cleaned.indexOf('.')
    if (dot == -1) return cleaned.take(maxIntegerDigits)

    val integer = cleaned.substring(0, dot).take(maxIntegerDigits)
    val fraction = cleaned.substring(dot + 1).filter { it.isAsciiDigit() }.take(maxFractionDigits)
    return "$integer.$fraction"
}

fun String.toPhoneInput(maxLength: Int = 15): String {
    val plus = if (startsWith("+")) "+" else ""
    return plus + drop(plus.length).digitsOnly(maxLength)
}
