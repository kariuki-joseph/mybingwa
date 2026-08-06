package com.onebingwa.app.domain.portal.events

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import java.util.UUID

sealed class TransactionEvent(val eventName: String) {
    data class New(
        val transaction: Transaction,
    ) : TransactionEvent("transaction.received")

    data class Deleted(
        val transactionId: UUID,
    ) : TransactionEvent("transaction.deleted")

    data class Rescheduled(
        val transactionId: UUID,
        val newTime: Long,
        val offerId: UUID?,
    ) : TransactionEvent("transaction.rescheduled")

    data class StatusChanged(
        val transactionId: UUID,
        val status: TransactionStatus,
        val message: String? = null,
    ) : TransactionEvent("transaction.status.changed")
}