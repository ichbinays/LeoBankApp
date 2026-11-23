package com.example.leobank.util

import androidx.compose.ui.graphics.Color

fun String.toColorOrDefault(default: Color): Color =
    runCatching { Color(android.graphics.Color.parseColor(this)) }.getOrDefault(default)
