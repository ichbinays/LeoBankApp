package com.example.leobank

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.presentation.navigation.LeoBankApp
import com.example.leobank.ui.theme.LeoBankTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sessionRepository: SessionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved theme mode
        val themeMode = sessionRepository.getAppThemeMode()
        val nightMode = when (themeMode) {
            "DARK" -> AppCompatDelegate.MODE_NIGHT_YES
            "LIGHT" -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)

        // Apply saved language
        val savedLang = sessionRepository.getAppLanguage()
        val langTag = when (savedLang) {
            "English" -> "en"
            "Русский" -> "ru"
            else -> "az"
        }
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (currentLocales.isEmpty || currentLocales.get(0)?.language != langTag) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langTag))
        }

        val isLoggedIn = sessionRepository.isLoggedIn()

        enableEdgeToEdge()
        setContent {
            LeoBankTheme {
                LeoBankApp(isLoggedIn = isLoggedIn)
            }
        }
    }
}
