package com.example.bingwahybrid.domain.usecase.portal.events

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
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