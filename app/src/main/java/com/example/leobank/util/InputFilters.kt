package com.example.leobank.util

private fun Char.isAsciiDigit() = this in '0'..'9'

/** Kart nömrəsi, CVV, PIN, tarix üçün: yalnız 0-9 */
fun String.digitsOnly(maxLength: Int = Int.MAX_VALUE): String =
    filter { it.isAsciiDigit() }.take(maxLength)

/** Məbləğ üçün: rəqəm + tək nöqtə, vergül nöqtəyə çevrilir ("12,5" -> "12.5") */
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

/** Telefon üçün: rəqəm və başdakı + */
fun String.toPhoneInput(maxLength: Int = 15): String {
    val plus = if (startsWith("+")) "+" else ""
    return plus + drop(plus.length).digitsOnly(maxLength)
}
