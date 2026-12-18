package com.example.leobank.presentation.screens.onboarding

import com.example.leobank.R
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.leobank.ui.theme.GradientAquaBottom
import com.example.leobank.ui.theme.GradientAquaTop
import com.example.leobank.ui.theme.GradientLavenderBottom
import com.example.leobank.ui.theme.GradientLavenderTop
import com.example.leobank.ui.theme.GradientLemonBottom
import com.example.leobank.ui.theme.GradientLemonTop
import com.example.leobank.ui.theme.GradientMintBottom
import com.example.leobank.ui.theme.GradientMintTop
import com.example.leobank.ui.theme.GradientOliveBottom
import com.example.leobank.ui.theme.GradientOliveTop

data class OnboardingPage(
    @StringRes val titleResId: Int,
    val gradientTop: Color,
    val gradientBottom: Color,
    val illustrationType: OnboardingIllustrationType)

enum class OnboardingIllustrationType {
    CARD,
    CASHBACK,
    SUPPORT,
    ANALYTICS,
    SHAKE_TO_PAY
}

val onboardingPages = listOf(
    OnboardingPage(
        titleResId = R.string.onboarding_card_title,
        gradientTop = GradientAquaTop,
        gradientBottom = GradientAquaBottom,
        illustrationType = OnboardingIllustrationType.CARD
    ),
    OnboardingPage(
        titleResId = R.string.onboarding_cashback_title,
        gradientTop = GradientLavenderTop,
        gradientBottom = GradientLavenderBottom,
        illustrationType = OnboardingIllustrationType.CASHBACK
    ),
    OnboardingPage(
        titleResId = R.string.onboarding_support_title,
        gradientTop = GradientLemonTop,
        gradientBottom = GradientLemonBottom,
        illustrationType = OnboardingIllustrationType.SUPPORT
    ),
    OnboardingPage(
        titleResId = R.string.onboarding_analytics_title,
        gradientTop = GradientMintTop,
        gradientBottom = GradientMintBottom,
        illustrationType = OnboardingIllustrationType.ANALYTICS
    ),
    OnboardingPage(
        titleResId = R.string.onboarding_shake_to_pay_title,
        gradientTop = GradientOliveTop,
        gradientBottom = GradientOliveBottom,
        illustrationType = OnboardingIllustrationType.SHAKE_TO_PAY
    )
)