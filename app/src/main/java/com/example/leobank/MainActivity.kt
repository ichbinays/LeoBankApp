package com.example.leobank

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.presentation.components.AppPinLockOverlay
import com.example.leobank.presentation.components.SplashScreenOverlay
import com.example.leobank.presentation.navigation.LeoBankApp
import com.example.leobank.presentation.navigation.Screens
import com.example.leobank.ui.theme.LeoBankTheme
import com.example.leobank.util.AppLockManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sessionRepository: SessionRepository

    @Inject
    lateinit var appLockManager: AppLockManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val themeMode = sessionRepository.getAppThemeMode()
        val nightMode = when (themeMode) {
            "DARK" -> AppCompatDelegate.MODE_NIGHT_YES
            "LIGHT" -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)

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

        enableEdgeToEdge()
        setContent {
            val themeModeStr by sessionRepository.themeModeFlow.collectAsState()
            val appThemeMode = when (themeModeStr) {
                "DARK" -> com.example.leobank.ui.theme.AppThemeMode.DARK
                "LIGHT" -> com.example.leobank.ui.theme.AppThemeMode.LIGHT
                else -> com.example.leobank.ui.theme.AppThemeMode.SYSTEM
            }

            var isLoggedInState by remember { mutableStateOf(sessionRepository.isLoggedIn()) }
            var hasPinState by remember { mutableStateOf(sessionRepository.hasPin()) }

            val startDestination = remember {
                val isLoggedIn = sessionRepository.isLoggedIn()
                val hasPin = sessionRepository.hasPin()
                val cardHolderName = sessionRepository.getCardHolderName()
                when {
                    !isLoggedIn -> Screens.OnboardingScreen
                    hasPin -> Screens.MainScreen
                    cardHolderName.isEmpty() -> Screens.CardHolderNameScreen
                    else -> Screens.PinSetupScreen
                }
            }

            val isLocked by appLockManager.isLocked.collectAsState()
            var showSplash by remember { mutableStateOf(true) }

            LeoBankTheme(themeMode = appThemeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LeoBankApp(
                        isLoggedIn = isLoggedInState,
                        startDestination = startDestination
                    )

                    if (isLocked && isLoggedInState && hasPinState) {
                        AppPinLockOverlay(
                            appLockManager = appLockManager,
                            sessionRepository = sessionRepository,
                            onLogoutRequired = {
                                sessionRepository.clearSession()
                                appLockManager.resetLockState()
                                isLoggedInState = false
                                hasPinState = false
                            }
                        )
                    }

                    if (showSplash) {
                        SplashScreenOverlay(
                            onSplashFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        appLockManager.onUserInteraction()
    }
}
