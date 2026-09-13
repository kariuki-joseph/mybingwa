package com.onebingwa.app.ports.outbound

/**
 * Runs an offer against one or more phone numbers.
 * [amount] overrides the offer price for AMT substitution when non-null.
 */
interface OfferRunPort {
    suspend fun run(
        offerCode: String,
        phoneNumbers: List<String>,
        amount: Int?,
    )
}
