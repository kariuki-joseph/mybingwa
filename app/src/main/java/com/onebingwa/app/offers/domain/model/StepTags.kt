package com.onebingwa.app.offers.domain.model

/**
 * Known step tags. Unknown tags are ignored by the worker.
 * Exact, case-sensitive match — server normalizes to lowercase.
 */
object StepTags {
    const val CHECKOUT = "checkout"

    /** Bounded wait for checkout flush + renew (ms). Keep short vs carrier USSD timeout. */
    const val CHECKOUT_RENEW_WAIT_MS = 8_000L

    /** Remaining lease must exceed expected step duration + this margin (ms). */
    const val CHECKOUT_LEASE_SAFETY_MARGIN_MS = 5_000L

    /** Assumed duration of a checkout USSD step when checking remaining lease (ms). */
    const val CHECKOUT_EXPECTED_STEP_MS = 15_000L
}
