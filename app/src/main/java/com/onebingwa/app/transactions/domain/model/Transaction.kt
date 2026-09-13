package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.offers.domain.model.Offer
import org.json.JSONObject
import java.util.UUID

class Transaction private constructor(
    val id: UUID = UUID.randomUUID(),
    val mpesaCode: String? = null,
    val amount: Int,
    val time: Long = System.currentTimeMillis(),
    val mpesaMessage: String = "",
    val responseMessage: String = "",
    val status: TransactionStatus = TransactionStatus.SCHEDULED,
    val customer: TransactionParty,
    val offer: Offer?,
    val recommendedSimForDialing: Int? = null,
    val type: TransactionType = TransactionType.TILL,
    val internalRetries: Int = 0,
    val externalRetries: Int = 0,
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
            TransactionType.AIRTIME_BALANCE_CHECK,
        )

        val thisPriority = priorityOrder.indexOf(type).takeIf { it >= 0 } ?: Int.MAX_VALUE
        val otherPriority = priorityOrder.indexOf(other.type).takeIf { it >= 0 } ?: Int.MAX_VALUE

        return when {
            thisPriority != otherPriority -> thisPriority.compareTo(otherPriority)
            else -> createdAt.compareTo(other.createdAt)
        }
    }

    fun isSubscriptionRenewal(): Boolean = type == TransactionType.SUBSCRIPTION_RENEWAL

    fun isDryRun(): Boolean = type == TransactionType.DRY_RUN

    fun isScheduled(): Boolean = status == TransactionStatus.SCHEDULED

    fun isProcessing(): Boolean = status == TransactionStatus.PROCESSING

    fun isBalanceCheck(): Boolean = type == TransactionType.AIRTIME_BALANCE_CHECK

    fun isAlreadySucceeded(): Boolean = status == TransactionStatus.SUCCESS

    fun shouldInvalidateAirtimeOnSuccess(): Boolean =
        status == TransactionStatus.SUCCESS &&
            type !in setOf(
                TransactionType.AIRTIME_BALANCE_CHECK,
                TransactionType.DRY_RUN,
            )

    /**
     * Pure status-target rule used with offer success history (loaded via repository/port).
     * Successful targets are always allowed so history can record a completed run.
     */
    fun canTransitionTo(
        targetStatus: TransactionStatus,
        hadSuccessfulHistoryForOffer: Boolean,
    ): Boolean = allowsTransition(
        offerPresent = offer != null,
        targetStatus = targetStatus,
        hadSuccessfulHistoryForOffer = hadSuccessfulHistoryForOffer,
    )

    fun copy(
        id: UUID = this.id,
        mpesaCode: String? = this.mpesaCode,
        amount: Int = this.amount,
        time: Long = this.time,
        mpesaMessage: String = this.mpesaMessage,
        responseMessage: String = this.responseMessage,
        status: TransactionStatus = this.status,
        customer: TransactionParty = this.customer,
        offer: Offer? = this.offer,
        recommendedSimForDialing: Int? = this.recommendedSimForDialing,
        type: TransactionType = this.type,
        internalRetries: Int = this.internalRetries,
        externalRetries: Int = this.externalRetries,
        createdAt: Long = this.createdAt,
        deletedAt: Long? = this.deletedAt,
        rescheduleInfo: RescheduleInfo? = this.rescheduleInfo,
        lastSynced: Long? = this.lastSynced,
        parentTransactionId: UUID? = this.parentTransactionId,
    ): Transaction = Transaction(
        id = id,
        mpesaCode = mpesaCode,
        amount = amount,
        time = time,
        mpesaMessage = mpesaMessage,
        responseMessage = responseMessage,
        status = status,
        customer = customer,
        offer = offer,
        recommendedSimForDialing = recommendedSimForDialing,
        type = type,
        internalRetries = internalRetries,
        externalRetries = externalRetries,
        createdAt = createdAt,
        deletedAt = deletedAt,
        rescheduleInfo = rescheduleInfo,
        lastSynced = lastSynced,
        parentTransactionId = parentTransactionId,
    )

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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Transaction) return false
        return id == other.id &&
            mpesaCode == other.mpesaCode &&
            amount == other.amount &&
            time == other.time &&
            mpesaMessage == other.mpesaMessage &&
            responseMessage == other.responseMessage &&
            status == other.status &&
            customer == other.customer &&
            offer == other.offer &&
            recommendedSimForDialing == other.recommendedSimForDialing &&
            type == other.type &&
            internalRetries == other.internalRetries &&
            externalRetries == other.externalRetries &&
            createdAt == other.createdAt &&
            deletedAt == other.deletedAt &&
            rescheduleInfo == other.rescheduleInfo &&
            lastSynced == other.lastSynced &&
            parentTransactionId == other.parentTransactionId
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + (mpesaCode?.hashCode() ?: 0)
        result = 31 * result + amount
        result = 31 * result + time.hashCode()
        result = 31 * result + mpesaMessage.hashCode()
        result = 31 * result + responseMessage.hashCode()
        result = 31 * result + status.hashCode()
        result = 31 * result + customer.hashCode()
        result = 31 * result + (offer?.hashCode() ?: 0)
        result = 31 * result + (recommendedSimForDialing ?: 0)
        result = 31 * result + type.hashCode()
        result = 31 * result + internalRetries
        result = 31 * result + externalRetries
        result = 31 * result + createdAt.hashCode()
        result = 31 * result + (deletedAt?.hashCode() ?: 0)
        result = 31 * result + (rescheduleInfo?.hashCode() ?: 0)
        result = 31 * result + (lastSynced?.hashCode() ?: 0)
        result = 31 * result + (parentTransactionId?.hashCode() ?: 0)
        return result
    }

    companion object {
        fun allowsTransition(
            offerPresent: Boolean,
            targetStatus: TransactionStatus,
            hadSuccessfulHistoryForOffer: Boolean,
        ): Boolean {
            if (!offerPresent || targetStatus.isSuccessful()) return true
            return !hadSuccessfulHistoryForOffer
        }

        fun create(
            id: UUID = UUID.randomUUID(),
            mpesaCode: String? = null,
            amount: Int,
            time: Long = System.currentTimeMillis(),
            mpesaMessage: String = "",
            responseMessage: String = "",
            status: TransactionStatus = TransactionStatus.SCHEDULED,
            customer: TransactionParty,
            offer: Offer?,
            recommendedSimForDialing: Int? = null,
            type: TransactionType = TransactionType.TILL,
            internalRetries: Int = 0,
            externalRetries: Int = 0,
            createdAt: Long = System.currentTimeMillis(),
            deletedAt: Long? = null,
            rescheduleInfo: RescheduleInfo? = null,
            lastSynced: Long? = null,
            parentTransactionId: UUID? = null,
        ): Transaction {
            require(amount >= 0) { "Transaction amount must be non-negative" }
            require(customer.phone.isNotBlank()) { "Transaction requires a customer phone" }
            require(internalRetries >= 0) { "Transaction internalRetries must be non-negative" }
            require(externalRetries >= 0) { "Transaction externalRetries must be non-negative" }
            return Transaction(
                id = id,
                mpesaCode = mpesaCode?.trim()?.takeIf { it.isNotEmpty() },
                amount = amount,
                time = time,
                mpesaMessage = mpesaMessage,
                responseMessage = responseMessage,
                status = status,
                customer = customer,
                offer = offer,
                recommendedSimForDialing = recommendedSimForDialing,
                type = type,
                internalRetries = internalRetries,
                externalRetries = externalRetries,
                createdAt = createdAt,
                deletedAt = deletedAt,
                rescheduleInfo = rescheduleInfo,
                lastSynced = lastSynced,
                parentTransactionId = parentTransactionId,
            )
        }

        fun reconstitute(
            id: UUID = UUID.randomUUID(),
            mpesaCode: String? = null,
            amount: Int,
            time: Long = System.currentTimeMillis(),
            mpesaMessage: String = "",
            responseMessage: String = "",
            status: TransactionStatus = TransactionStatus.SCHEDULED,
            customer: TransactionParty,
            offer: Offer?,
            recommendedSimForDialing: Int? = null,
            type: TransactionType = TransactionType.TILL,
            internalRetries: Int = 0,
            externalRetries: Int = 0,
            createdAt: Long = System.currentTimeMillis(),
            deletedAt: Long? = null,
            rescheduleInfo: RescheduleInfo? = null,
            lastSynced: Long? = null,
            parentTransactionId: UUID? = null,
        ): Transaction = Transaction(
            id = id,
            mpesaCode = mpesaCode,
            amount = amount,
            time = time,
            mpesaMessage = mpesaMessage,
            responseMessage = responseMessage,
            status = status,
            customer = customer,
            offer = offer,
            recommendedSimForDialing = recommendedSimForDialing,
            type = type,
            internalRetries = internalRetries,
            externalRetries = externalRetries,
            createdAt = createdAt,
            deletedAt = deletedAt,
            rescheduleInfo = rescheduleInfo,
            lastSynced = lastSynced,
            parentTransactionId = parentTransactionId,
        )
    }
}
