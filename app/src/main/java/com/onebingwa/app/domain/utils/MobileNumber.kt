package com.onebingwa.app.domain.utils

/**
 * Kenya mobile validation shared by Centrifugo sms.send and other SMS paths.
 * Accepts local `07…` / `01…`, `254…`, or `+254…` forms.
 */
object MobileNumber {
    private val LOCAL_TEN = Regex("^0[17]\\d{8}$")

    fun isValid(raw: String?): Boolean = normalizeOrNull(raw) != null

    /**
     * Returns 10-digit national form (`0XXXXXXXXX`) or null if invalid.
     */
    fun normalizeOrNull(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null

        val nationalNine = when {
            digits.length == 9 && (digits.startsWith("7") || digits.startsWith("1")) -> digits
            digits.length == 10 && digits.startsWith("0") -> digits.drop(1)
            digits.length == 12 && digits.startsWith("254") -> digits.drop(3)
            digits.length > 9 -> digits.takeLast(9)
            else -> return null
        }

        if (nationalNine.length != 9 || !nationalNine.all { it.isDigit() }) return null
        if (!(nationalNine.startsWith("7") || nationalNine.startsWith("1"))) return null

        val local = "0$nationalNine"
        return local.takeIf { LOCAL_TEN.matches(it) }
    }

    fun requireValid(raw: String): String =
        normalizeOrNull(raw)
            ?: throw IllegalArgumentException("Invalid mobile number: $raw")
}
