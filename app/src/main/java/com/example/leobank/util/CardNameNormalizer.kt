package com.example.leobank.util

object CardNameNormalizer {
    fun normalizeForTyping(input: String): String {
        val filtered = input.filter { char ->
            char.isWhitespace() ||
            char in 'a'..'z' || char in 'A'..'Z' ||
            char in "ƏəĞğŞşÇçÖöÜüİı"
        }

        val transliterated = filtered
            .replace('Ə', 'A')
            .replace('ə', 'A')
            .replace('Ğ', 'G')
            .replace('ğ', 'G')
            .replace('Ş', 'S')
            .replace('ş', 'S')
            .replace('Ç', 'C')
            .replace('ç', 'C')
            .replace('Ö', 'O')
            .replace('ö', 'O')
            .replace('Ü', 'U')
            .replace('ü', 'U')
            .replace('İ', 'I')
            .replace('ı', 'I')
            .replace('i', 'I')

        val hasTrailingSpace = transliterated.endsWith(" ")
        val processed = transliterated.replace("\\s+".toRegex(), " ").uppercase()
        return if (hasTrailingSpace && !processed.endsWith(" ")) "$processed " else processed
    }

    fun normalize(input: String): String {
        return normalizeForTyping(input).trim()
    }
}
