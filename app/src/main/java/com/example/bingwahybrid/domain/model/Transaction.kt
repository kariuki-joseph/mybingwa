package com.example.bingwahybrid.domain.model

import com.example.bingwahybrid.domain.enums.RescheduleMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.offers.model.Offer
import org.json.JSONObject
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
    var internalRetries: Int = 0,
    var externalRetries: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null,
    val rescheduleInfo: RescheduleInfo? = null,
    val lastSynced: Long? = null,
) : Comparable<Transaction> {
    override fun compareTo(other: Transaction): Int {
        val priorityOrder = listOf(
            TransactionType.SUBSCRIPTION_RENEWAL,
            TransactionType.QUICK_DIAL,
            TransactionType.AIRTIME_BALANCE_CHECK
        )

        val thisPriority = priorityOrder.indexOf(type).takeIf { it >= 0 } ?: Int.MAX_VALUE
        val otherPriority = priorityOrder.indexOf(other.type).takeIf { it >= 0 } ?: Int.MAX_VALUE

        return when {
            thisPriority != otherPriority -> thisPriority.compareTo(otherPriority)
            else -> createdAt.compareTo(other.createdAt)
        }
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

        fun Transaction.isBalanceCheck() =
            type == TransactionType.AIRTIME_BALANCE_CHECK
    }

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id.toString())
            put("mpesaCode", mpesaCode ?: JSONObject.NULL)
            put("amount", amount)
            put("time", time)
            put("mpesaMessage", mpesaMessage)
            put("responseMessage", responseMessage)
            put("status", status.name)
            put("customer", customer.toJson())
            put("offerId", offer?.id?.toString() ?: JSONObject.NULL)
            put("recommendedSimForDialing", recommendedSimForDialing ?: JSONObject.NULL)
            put("type", type.name)
            put("retries", internalRetries)
            put("createdAt", createdAt)
            put("deletedAt", deletedAt ?: JSONObject.NULL)
            put("rescheduleInfo", rescheduleInfo?.toJson() ?: JSONObject.NULL)
            put("lastSynced", lastSynced ?: JSONObject.NULL)
        }
    }
}