package com.example.leobank.presentation.screens.topup

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle

/**
 * Maska görə yazılan rəqəmləri formatlayır, qalan hissəni boz placeholder kimi göstərir.
 * Nümunə: mask = "0000 0000 0000 0000", daxil = "5522" -> "5522" + boz " 0000 0000 0000"
 */
class MaskVisualTransformation(
    private val mask: String,
    private val placeholderColor: Color,
    private val slot: Char = '0',
    private val isPassword: Boolean = false,
    private val passwordChar: Char = '●',
) : VisualTransformation {

    private val slotPositions = mask.indices.filter { mask[it] == slot }

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val digitCount = digits.length.coerceAtMost(slotPositions.size)
        val typedEnd = if (digitCount == 0) 0 else slotPositions[digitCount - 1] + 1

        val typedPart = buildString {
            var digitIndex = 0
            for (i in 0 until typedEnd) {
                if (mask[i] == slot) {
                    append(if (isPassword) passwordChar else digits[digitIndex])
                    digitIndex++
                } else {
                    append(mask[i])
                }
            }
        }

        val output = buildAnnotatedString {
            append(typedPart)
            withStyle(SpanStyle(color = placeholderColor)) {
                append(mask.substring(typedEnd))
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                if (offset <= 0) 0
                else slotPositions[(offset - 1).coerceAtMost(slotPositions.lastIndex)] + 1

            override fun transformedToOriginal(offset: Int): Int =
                slotPositions.count { it < offset }.coerceAtMost(digitCount)
        }

        return TransformedText(output, offsetMapping)
    }
}
