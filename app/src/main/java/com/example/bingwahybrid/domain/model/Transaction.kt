package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.RescheduleMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import java.util.UUID

data class Transaction(
    val id: UUID = UUID.randomUUID(),
    val mpesaCode: String? = null,
    val amount: Int,
    val time: Long = System.currentTimeMillis(),
    val mpesaMessage: String = "",
    val responseMessage: String = "",
    val status: TransactionStatus = TransactionStatus.SCHEDULED,
    val customer: Customer,
    val offer: Offer?,
    val recommendedSimForDialing: Int? = null,
    val type: TransactionType = TransactionType.TILL,
    var retries: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val rescheduleInfo: RescheduleInfo? = null,
) : Comparable<Transaction> {
    override fun compareTo(other: Transaction): Int {
        val priorityOrder = listOf(
            TransactionType.SUBSCRIPTION_RENEWAL,
            TransactionType.QUICK_DIAL
        )

        val thisPriority = priorityOrder.indexOf(type).takeIf { it >= 0 } ?: Int.MAX_VALUE
        val otherPriority = priorityOrder.indexOf(other.type).takeIf { it >= 0 } ?: Int.MAX_VALUE

        return when {
            thisPriority != otherPriority -> thisPriority.compareTo(otherPriority)
            else -> createdAt.compareTo(other.createdAt)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Transaction) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

    companion object {
        fun Transaction.isSubscriptionRenewal() =
            type == TransactionType.SUBSCRIPTION_RENEWAL

        fun Transaction.isScheduled() =
            status == TransactionStatus.SCHEDULED

        fun Transaction.isProcessing() =
            status == TransactionStatus.PROCESSING

        fun Transaction.isRescheduled() =
            status == TransactionStatus.RESCHEDULED && rescheduleInfo?.rescheduleMode == RescheduleMode.ONCE

        fun Transaction.isAutoRenewalTransaction() =
            status == TransactionStatus.SCHEDULED && rescheduleInfo?.rescheduleMode == RescheduleMode.AUTO_RENEW

        fun Transaction.isAutoRenewalParentTransaction() =
            status == TransactionStatus.RESCHEDULED && rescheduleInfo == null
    }
}