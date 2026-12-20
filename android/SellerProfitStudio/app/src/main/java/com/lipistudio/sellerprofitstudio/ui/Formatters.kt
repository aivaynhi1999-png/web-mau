package com.lipistudio.sellerprofitstudio.ui

import java.util.Locale
import kotlin.math.abs

fun money(value: Double, currency: String = "$"): String {
    if (!value.isFinite()) return "–"
    val sign = if (value < 0) "−" else ""
    return sign + currency + String.format(Locale.US, "%.2f", abs(value))
}

fun pct(value: Double): String {
    if (!value.isFinite()) return "–"
    return String.format(Locale.US, "%.1f%%", value * 100.0)
}

fun roas(value: Double): String {
    if (!value.isFinite()) return "n/a"
    return String.format(Locale.US, "%.2fx", value)
}

fun parseDecimal(raw: String): Double {
    val cleaned = raw.trim().replace(",", "")
    if (cleaned.isEmpty() || cleaned == "." || cleaned == "-") return 0.0
    return cleaned.toDoubleOrNull() ?: 0.0
}

fun formatInput(value: Double, decimals: Int = 2): String {
    if (!value.isFinite()) return ""
    return if (decimals == 0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.${decimals}f", value)
    }
}
