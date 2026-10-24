package com.onebingwa.app.airtime.domain

object AirtimeBalance {
    private val NUMBER = Regex("""\d+(?:\.\d+)?""")

    fun parseAmount(raw: String): Double {
        val match = NUMBER.find(raw.trim()) ?: return 0.0
        return match.value.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    }
}
