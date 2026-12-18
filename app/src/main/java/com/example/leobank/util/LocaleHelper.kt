package com.example.leobank.util

import androidx.core.os.LocaleListCompat
import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

object LocaleHelper {
    fun changeLanguage(languageName: String) {
        val languageCode = when (languageName) {
            "English" -> "en"
            "Русский" -> "ru"
            else -> "az"
        }

        val appLocale = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(appLocale)
        
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
    }
}
