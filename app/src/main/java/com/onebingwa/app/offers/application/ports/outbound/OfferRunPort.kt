package com.onebingwa.app.offers.application.ports.outbound

import java.util.UUID

/**
 * Runs an offer against one or more phone numbers.
 * [amount] is optional USSD input (e.g. AMT substitution) when non-null.
 * [namespace] is the app partition string (backend `cluster_id`); not a UUID type.
 * [remoteTransactionId] is the server payment/workflow id when present.
 * [commandId] is this node's assignment/lease id for the scheduling attempt.
 */
interface OfferRunPort {
    suspend fun run(
        offerCode: String,
        phoneNumbers: List<String>,
        amount: Int?,
        namespace: String,
        remoteTransactionId: UUID? = null,
        commandId: String? = null,
    )
}
