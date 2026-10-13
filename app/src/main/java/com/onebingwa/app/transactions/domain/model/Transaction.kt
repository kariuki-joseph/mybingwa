package com.onebingwa.app.transactions.domain.model

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

class Transaction private constructor(
    val id: UUID,
    val namespace: String,
    val offerId: UUID?,
    val type: TransactionType,
    val status: TransactionStatus,
    val responseMessage: String,
    val offer: Offer?,
    val internalRetries: Int,
    val externalRetries: Int,
    val time: Long,
    /** Server payment/workflow id; null for local-only flows. Never confuse with [id]. */
    val remoteTransactionId: UUID? = null,
    /** Assignment/lease id for this node's scheduling attempt; used for command ack, not API path. */
    val commandId: String? = null,
) : Comparable<Transaction> {
    override fun compareTo(other: Transaction): Int {
        val priorityOrder = listOf(TransactionType.AIRTIME_BALANCE_CHECK)

        val thisPriority = priorityOrder.indexOf(type).takeIf { it >= 0 } ?: Int.MAX_VALUE
        val otherPriority = priorityOrder.indexOf(other.type).takeIf { it >= 0 } ?: Int.MAX_VALUE

        return when {
            thisPriority != otherPriority -> thisPriority.compareTo(otherPriority)
            else -> time.compareTo(other.time)
        }
    }

    fun isAlreadySucceeded(): Boolean = status == TransactionStatus.SUCCESS

    fun shouldInvalidateAirtimeOnSuccess(): Boolean =
        status == TransactionStatus.SUCCESS && type != TransactionType.AIRTIME_BALANCE_CHECK

    fun canTransitionTo(
        targetStatus: TransactionStatus,
        hadSuccessfulHistoryForOffer: Boolean,
    ): Boolean = allowsTransition(
        offerPresent = offer != null || offerId != null,
        targetStatus = targetStatus,
        hadSuccessfulHistoryForOffer = hadSuccessfulHistoryForOffer,
    )

    fun copy(
        id: UUID = this.id,
        namespace: String = this.namespace,
        offerId: UUID? = this.offerId,
        type: TransactionType = this.type,
        status: TransactionStatus = this.status,
        responseMessage: String = this.responseMessage,
        offer: Offer? = this.offer,
        internalRetries: Int = this.internalRetries,
        externalRetries: Int = this.externalRetries,
        time: Long = this.time,
        remoteTransactionId: UUID? = this.remoteTransactionId,
        commandId: String? = this.commandId,
    ): Transaction = reconstitute(
        id = id,
        namespace = namespace,
        offerId = offerId,
        type = type,
        status = status,
        responseMessage = responseMessage,
        offer = offer,
        internalRetries = internalRetries,
        externalRetries = externalRetries,
        time = time,
        remoteTransactionId = remoteTransactionId,
        commandId = commandId,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Transaction) return false
        return id == other.id &&
            namespace == other.namespace &&
            offerId == other.offerId &&
            type == other.type &&
            status == other.status &&
            responseMessage == other.responseMessage &&
            offer == other.offer &&
            internalRetries == other.internalRetries &&
            externalRetries == other.externalRetries &&
            time == other.time &&
            remoteTransactionId == other.remoteTransactionId &&
            commandId == other.commandId
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + namespace.hashCode()
        result = 31 * result + (offerId?.hashCode() ?: 0)
        result = 31 * result + type.hashCode()
        result = 31 * result + status.hashCode()
        result = 31 * result + responseMessage.hashCode()
        result = 31 * result + (offer?.hashCode() ?: 0)
        result = 31 * result + internalRetries
        result = 31 * result + externalRetries
        result = 31 * result + time.hashCode()
        result = 31 * result + (remoteTransactionId?.hashCode() ?: 0)
        result = 31 * result + (commandId?.hashCode() ?: 0)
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
            namespace: String,
            offerId: UUID? = null,
            type: TransactionType = TransactionType.TILL,
            status: TransactionStatus = TransactionStatus.SCHEDULED,
            responseMessage: String = "",
            offer: Offer? = null,
            internalRetries: Int = 0,
            externalRetries: Int = 0,
            time: Long = System.currentTimeMillis(),
            remoteTransactionId: UUID? = null,
            commandId: String? = null,
        ): Transaction {
            require(namespace.isNotBlank()) { "Transaction namespace cannot be blank" }
            require(internalRetries >= 0) { "Transaction internalRetries must be non-negative" }
            require(externalRetries >= 0) { "Transaction externalRetries must be non-negative" }

            val resolvedOfferId = offerId ?: offer?.id

            return Transaction(
                id = UUID.randomUUID(),
                namespace = namespace,
                offerId = resolvedOfferId,
                type = type,
                status = status,
                responseMessage = responseMessage.trim(),
                offer = offer,
                internalRetries = internalRetries,
                externalRetries = externalRetries,
                time = time,
                remoteTransactionId = remoteTransactionId,
                commandId = commandId?.trim()?.takeIf { it.isNotBlank() },
            )
        }

        fun reconstitute(
            id: UUID,
            namespace: String,
            offerId: UUID?,
            type: TransactionType,
            status: TransactionStatus,
            responseMessage: String = "",
            offer: Offer?,
            internalRetries: Int = 0,
            externalRetries: Int = 0,
            time: Long,
            remoteTransactionId: UUID? = null,
            commandId: String? = null,
        ): Transaction {
            val resolvedOfferId = offerId ?: offer?.id

            return Transaction(
                id = id,
                namespace = namespace,
                offerId = resolvedOfferId,
                type = type,
                status = status,
                responseMessage = responseMessage,
                offer = offer,
                internalRetries = internalRetries,
                externalRetries = externalRetries,
                time = time,
                remoteTransactionId = remoteTransactionId,
                commandId = commandId?.trim()?.takeIf { it.isNotBlank() },
            )
        }
    }
}
