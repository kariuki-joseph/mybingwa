package com.onebingwa.app.ports.outbound

/**
 * Runs an offer against one or more phone numbers.
 * [amount] is optional USSD input (e.g. AMT substitution) when non-null.
 * [namespace] is the app partition string (backend `cluster_id`); not a UUID type.
 */
interface OfferRunPort {
    suspend fun run(
        offerCode: String,
        phoneNumbers: List<String>,
        amount: Int?,
        namespace: String,
    )
}
