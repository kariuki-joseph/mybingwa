package com.onebingwa.app.transactions.ussd.domain.utils

/**
 * Session-scoped memory for the last USSD reply and invalid-input retries.
 *
 * Same screen text alone never means "reuse the prior input". Callers advance to the
 * next step whenever the next input differs; only [isEchoOfLastSubmit] suppresses a
 * true post-Send repeat of the same fingerprint + same input. Invalid overlays recover
 * the rejected entry via [inputFor] / [lastInput] and [UssdInvalidInput.canonicalFingerprint].
 */
class UssdScreenSessionMemory {
    private val screenInputs = LinkedHashMap<String, String>()
    private var lastSubmittedFingerprint: String? = null
    private var lastSubmittedInput: String? = null
    private var invalidRetryCount = 0

    fun clear() {
        screenInputs.clear()
        lastSubmittedFingerprint = null
        lastSubmittedInput = null
        invalidRetryCount = 0
    }

    /**
     * Records a successful navigation reply. Always resets the invalid-retry counter
     * (callers must not use this for invalid-input retries — use [markSubmitted]).
     */
    fun remember(fingerprint: String, input: String) {
        val key = fingerprint.trim()
        if (key.isEmpty() || input.isEmpty()) return
        screenInputs[key] = input
        lastSubmittedFingerprint = key
        lastSubmittedInput = input
        invalidRetryCount = 0
    }

    /**
     * Marks that we just replied (e.g. invalid-input retry) without treating the screen
     * as a new navigable page in the session map.
     */
    fun markSubmitted(fingerprint: String, input: String) {
        val key = fingerprint.trim()
        if (key.isEmpty() || input.isEmpty()) return
        lastSubmittedFingerprint = key
        lastSubmittedInput = input
    }

    fun inputFor(fingerprint: String): String? {
        val key = fingerprint.trim()
        if (key.isEmpty()) return null
        return screenInputs[key]
    }

    fun lastInput(): String? = lastSubmittedInput

    /**
     * True only for a post-Send echo: same screen text and the same input we just sent.
     * A later visit that needs a different selection returns false so the next step can run.
     */
    fun isEchoOfLastSubmit(fingerprint: String, input: String): Boolean {
        val key = fingerprint.trim()
        if (key.isEmpty() || input.isEmpty()) return false
        return key == lastSubmittedFingerprint && input == lastSubmittedInput
    }

    /**
     * True when we already replied to this exact raw screen (e.g. invalid overlay) and
     * are waiting for the dialog to update after Send.
     */
    fun isAwaitingNextPage(fingerprint: String): Boolean {
        val key = fingerprint.trim()
        return key.isNotEmpty() && key == lastSubmittedFingerprint
    }

    /**
     * @return null when retries are exhausted (caller should fail the transaction).
     */
    fun beginInvalidRetry(): Int? {
        if (invalidRetryCount >= UssdInvalidInput.MAX_RETRIES) return null
        invalidRetryCount++
        return invalidRetryCount
    }

    fun invalidRetryCount(): Int = invalidRetryCount
}
