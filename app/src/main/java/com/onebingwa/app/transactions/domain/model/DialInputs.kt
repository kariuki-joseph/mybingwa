package com.onebingwa.app.transactions.domain.model

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ephemeral USSD substitution inputs for an in-flight transaction.
 * Not persisted — supplied by inbound command payloads (phone/amount), never inferred
 * from a stored customer or from [Transaction] itself.
 */
data class DialInputs(
    val phone: String? = null,
    val amount: Int? = null,
)

@Singleton
class DialInputsStore @Inject constructor() {
    private val byTransactionId = ConcurrentHashMap<UUID, DialInputs>()

    fun put(transactionId: UUID, inputs: DialInputs) {
        byTransactionId[transactionId] = inputs
    }

    fun get(transactionId: UUID): DialInputs? = byTransactionId[transactionId]

    fun remove(transactionId: UUID) {
        byTransactionId.remove(transactionId)
    }
}
