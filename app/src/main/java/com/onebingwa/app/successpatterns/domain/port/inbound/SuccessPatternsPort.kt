package com.onebingwa.app.successpatterns.domain.port.inbound

/**
 * Application-facing port for USSD success-pattern config and matching.
 *
 * Remote source: GET /api/v1/success-patterns
 * Push refresh: Centrifugo command `success_patterns.sync`
 */
interface SuccessPatternsPort {
    /**
     * Fetch from API and persist.
     * @param force when true (push sync), always replace local with remote after fetch.
     */
    suspend fun sync(force: Boolean = false)

    /**
     * Returns true if [response] matches an enabled remote pattern for [offerCode]
     * (scoped first, then global), otherwise falls back to the built-in regex.
     */
    fun isSuccessful(response: String, offerCode: String? = null): Boolean

    fun localVersion(): Int
}
