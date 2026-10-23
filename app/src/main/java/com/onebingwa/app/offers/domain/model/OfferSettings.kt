package com.onebingwa.app.offers.domain.model

/**
 * Customizations of one offer inside one cluster.
 * Stored with the offer in that cluster's namespace.
 */
data class OfferSettings(
    val ussdTimeoutSeconds: Int? = null,
    val numberOfRetries: Int = 0,
) {
    init {
        require(numberOfRetries >= 0) { "Offer numberOfRetries must be non-negative" }
    }

    companion object {
        val EMPTY = OfferSettings()
        const val MIN_USSD_TIMEOUT_SECONDS = 5
        const val MAX_USSD_TIMEOUT_SECONDS = 300
        const val DEFAULT_USSD_TIMEOUT_MILLIS = 40_000L
        const val DEFAULT_NUMBER_OF_RETRIES = 2
        /** Internal re-dials allowed while checkout has not been reached. */
        const val PRE_CHECKOUT_INTERNAL_RETRIES = 4
    }
}

/**
 * Cluster timeout when [OfferSettings.ussdTimeoutSeconds] is inside the worker range.
 * Missing settings and out-of-range values use the 40 second default.
 */
fun OfferSettings?.ussdTimeoutMillis(): Long {
    val seconds = this?.ussdTimeoutSeconds
        ?.takeIf { it in OfferSettings.MIN_USSD_TIMEOUT_SECONDS..OfferSettings.MAX_USSD_TIMEOUT_SECONDS }
        ?: return OfferSettings.DEFAULT_USSD_TIMEOUT_MILLIS
    return seconds * 1_000L
}
