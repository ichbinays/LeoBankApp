package com.example.leobank.util

object CardNameNormalizer {
    fun normalize(input: String): String {
        val filtered = input.filter { it.isLetter() || it.isWhitespace() }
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
        return transliterated.replace("\\s+".toRegex(), " ").uppercase()
    }
}
