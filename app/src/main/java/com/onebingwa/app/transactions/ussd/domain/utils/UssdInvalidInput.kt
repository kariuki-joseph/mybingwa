package com.onebingwa.app.transactions.ussd.domain.utils

import java.util.Locale

/**
 * Detects carrier "invalid input" banners and normalizes screen fingerprints so
 * an invalid overlay does not look like a brand-new USSD page.
 */
object UssdInvalidInput {
    const val MAX_RETRIES = 3

    private val PHRASES = listOf(
        "invalid input",
        "invalid choice",
        "invalid option",
        "invalid selection",
        "wrong input",
        "wrong choice",
        "incorrect input",
        "incorrect choice",
    )

    fun isInvalidScreen(screenText: String): Boolean {
        if (screenText.isBlank()) return false
        val lower = screenText.lowercase(Locale.ROOT)
        return PHRASES.any { lower.contains(it) }
    }

    fun isInvalidLine(line: String): Boolean {
        val lower = line.trim().lowercase(Locale.ROOT)
        if (lower.isEmpty()) return false
        return PHRASES.any { lower.contains(it) }
    }

    /** Fingerprint with invalid-banner lines removed so the underlying menu still matches. */
    fun canonicalFingerprint(screenText: String): String =
        screenText.lineSequence()
            .map { it.trimEnd() }
            .filterNot { isInvalidLine(it) }
            .joinToString("\n")
            .trim()
}
