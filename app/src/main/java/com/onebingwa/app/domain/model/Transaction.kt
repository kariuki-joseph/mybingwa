package com.onebingwa.app.domain.model

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.enums.RescheduleMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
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
    val parentTransactionId: UUID? = null,
) : Comparable<Transaction> {
    override fun compareTo(other: Transaction): Int {
        val priorityOrder = listOf(
            TransactionType.SUBSCRIPTION_RENEWAL,
            TransactionType.DRY_RUN,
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
        fun Transaction.isSubscriptionRenewal() = type == TransactionType.SUBSCRIPTION_RENEWAL

        fun Transaction.isDryRun() = type == TransactionType.DRY_RUN

        fun Transaction.isScheduled() = status == TransactionStatus.SCHEDULED

        fun Transaction.isProcessing() = status == TransactionStatus.PROCESSING

        fun Transaction.isAutoRenewalTransaction() =
            status == TransactionStatus.SCHEDULED && rescheduleInfo?.rescheduleMode == RescheduleMode.AUTO_RENEW

        fun Transaction.isAutoRenewalParentTransaction() =
            status == TransactionStatus.RESCHEDULED && rescheduleInfo == null

        fun Transaction.isBalanceCheck() = type == TransactionType.AIRTIME_BALANCE_CHECK
    }

    fun toJson(): JSONObject {
        return JSONObject().apply {
            put("id", id.toString())
            put("mpesaMessage", mpesaMessage)
            put("mpesaCode", mpesaCode ?: JSONObject.NULL)
            put("amount", amount)
            put("time", time)
            put("type", type.name)
            put("status", status.name)
            put("responseMessage", responseMessage)
            put("customer", customer.toJson())
            put("offerId", offer?.id?.toString() ?: JSONObject.NULL)
            put("createdAt", createdAt)
            put("deletedAt", deletedAt ?: JSONObject.NULL)
            put("rescheduleInfo", rescheduleInfo?.toJson() ?: JSONObject.NULL)
            put("parentTransactionId", parentTransactionId?.toString() ?: JSONObject.NULL)
        }
    }

    fun mpesaMessages(topUpTransactions: List<Transaction> = emptyList()): List<String> =
        buildList {
            if (mpesaMessage.isNotBlank()) add(mpesaMessage)
            topUpTransactions.sortedBy { it.time }.forEach { topUp ->
                    if (topUp.mpesaMessage.isNotBlank()) add(topUp.mpesaMessage)
                }
        }
}