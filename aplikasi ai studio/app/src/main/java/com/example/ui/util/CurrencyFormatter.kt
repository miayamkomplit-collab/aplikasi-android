package com.example.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.NumberFormat
import java.util.Locale

private val indonesianLocale = Locale("in", "ID")

fun formatRupiah(amount: Long): String {
    val formatted = NumberFormat.getNumberInstance(indonesianLocale).format(amount)
    return "Rp $formatted"
}

fun formatNumberDots(amount: Long): String {
    return NumberFormat.getNumberInstance(indonesianLocale).format(amount)
}

fun formatRupiahCompact(amount: Long): String {
    return when {
        amount >= 1_000_000_000L -> {
            val m = amount / 1_000_000_000.0
            String.format(indonesianLocale, "Rp %.2f M", m)
        }
        amount >= 1_000_000L -> {
            val jt = amount / 1_000_000.0
            if (jt % 1.0 == 0.0) {
                String.format(indonesianLocale, "Rp %.0f jt", jt)
            } else {
                String.format(indonesianLocale, "Rp %.1f jt", jt)
            }
        }
        else -> formatRupiah(amount)
    }
}

fun sanitizeDigits(input: String, maxLength: Int = 12): String {
    val digits = input.filter { it.isDigit() }.trimStart('0')
    return if (digits.length > maxLength) digits.take(maxLength) else digits
}

fun digitsToLong(digits: String): Long {
    return digits.toLongOrNull() ?: 0L
}

class ThousandSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val sb = StringBuilder()
        val originalToTransformedOffsets = IntArray(original.length + 1)
        var dotCountBefore = 0

        for (i in original.indices) {
            val remainingFromEnd = original.length - i
            if (i > 0 && remainingFromEnd % 3 == 0) {
                sb.append('.')
                dotCountBefore++
            }
            originalToTransformedOffsets[i] = i + dotCountBefore
            sb.append(original[i])
        }
        val transformed = sb.toString()
        originalToTransformedOffsets[original.length] = transformed.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, original.length)
                return originalToTransformedOffsets[safe]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, transformed.length)
                var digitsSeen = 0
                for (i in 0 until safe) {
                    if (transformed[i] != '.') {
                        digitsSeen++
                    }
                }
                return digitsSeen.coerceIn(0, original.length)
            }
        }

        return TransformedText(AnnotatedString(transformed), offsetMapping)
    }
}
