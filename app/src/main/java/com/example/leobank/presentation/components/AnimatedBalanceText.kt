package com.example.leobank.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.leobank.ui.theme.LeoTheme
import java.math.BigDecimal
import java.util.Locale

@Composable
fun AnimatedBalanceText(
    targetBalance: BigDecimal,
    modifier: Modifier = Modifier,
    color: Color = LeoTheme.colors.textPrimary,
    fontSize: TextUnit = 28.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    prefix: String = "",
    suffix: String = " ₼",
    decimals: Int = 2,
    textAlign: TextAlign = TextAlign.Start,
    durationMillis: Int = 1000
) {
    val targetFloat = targetBalance.toFloat()
    var previousBalance by rememberSaveable { mutableStateOf(BigDecimal("-1")) }
    val animatable = remember {
        Animatable(if (previousBalance.compareTo(BigDecimal.ZERO) >= 0) targetFloat else 0f)
    }

    LaunchedEffect(targetBalance) {
        if (previousBalance.compareTo(BigDecimal.ZERO) < 0) {
            animatable.snapTo(0f)
            animatable.animateTo(
                targetValue = targetFloat,
                animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
            )
        } else if (previousBalance.compareTo(targetBalance) != 0) {
            animatable.animateTo(
                targetValue = targetFloat,
                animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
            )
        } else {
            animatable.snapTo(targetFloat)
        }
        previousBalance = targetBalance
    }

    val animatedValue = animatable.value

    val formatted = remember(animatedValue, decimals) {
        val raw = if (decimals == 0) {
            String.format(Locale.US, "%.0f", animatedValue)
        } else {
            String.format(Locale.US, "%.2f", animatedValue)
        }
        val parts = raw.split(".")
        val intFormatted = parts[0].reversed().chunked(3).joinToString(" ").reversed()
        if (parts.size > 1) "$intFormatted.${parts[1]}" else intFormatted
    }

    Text(
        text = "$prefix$formatted$suffix",
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        modifier = modifier
    )
}

@Composable
fun AnimatedSplitBalanceText(
    targetBalance: BigDecimal,
    modifier: Modifier = Modifier,
    color: Color = LeoTheme.colors.textPrimary,
    mainFontSize: TextUnit = 44.sp,
    decimalFontSize: TextUnit = 26.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    suffix: String = " ₼",
    textAlign: TextAlign = TextAlign.Center,
    durationMillis: Int = 1000
) {
    val targetFloat = targetBalance.toFloat()
    var previousBalance by rememberSaveable { mutableStateOf(BigDecimal("-1")) }
    val animatable = remember {
        Animatable(if (previousBalance.compareTo(BigDecimal.ZERO) >= 0) targetFloat else 0f)
    }

    LaunchedEffect(targetBalance) {
        if (previousBalance.compareTo(BigDecimal.ZERO) < 0) {
            animatable.snapTo(0f)
            animatable.animateTo(
                targetValue = targetFloat,
                animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
            )
        } else if (previousBalance.compareTo(targetBalance) != 0) {
            animatable.animateTo(
                targetValue = targetFloat,
                animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
            )
        } else {
            animatable.snapTo(targetFloat)
        }
        previousBalance = targetBalance
    }

    val animatedValue = animatable.value

    val balanceStr = remember(animatedValue) {
        String.format(Locale.US, "%.2f", animatedValue)
    }

    val parts = remember(balanceStr) {
        balanceStr.split(".")
    }
    val rawInt = parts.getOrNull(0) ?: "0"
    val intPart = rawInt.reversed().chunked(3).joinToString(" ").reversed()
    val fracPart = "." + (parts.getOrNull(1) ?: "00")

    val annotatedString = buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = fontWeight, fontSize = mainFontSize, color = color)) {
            append(intPart)
        }
        withStyle(SpanStyle(fontWeight = fontWeight, fontSize = decimalFontSize, color = color)) {
            append("$fracPart$suffix")
        }
    }

    Text(
        text = annotatedString,
        textAlign = textAlign,
        modifier = modifier
    )
}
