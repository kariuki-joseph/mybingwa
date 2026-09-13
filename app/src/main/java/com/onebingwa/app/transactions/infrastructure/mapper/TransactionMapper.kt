package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionHistoryEntry
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

fun TransactionEntity.toDomain(offer: Offer?): Transaction {
    return Transaction.reconstitute(
        id = this.id,
        mpesaCode = this.mpesaCode,
        amount = this.amount,
        time = this.time,
        mpesaMessage = this.mpesaMessage,
        responseMessage = this.responseMessage,
        status = this.status,
        customer = TransactionParty(phone = customerPhone, name = customerName),
        offer = offer,
        recommendedSimForDialing = this.recommendedSimForDialing,
        type = this.type,
        internalRetries = this.internalRetries ?: 0,
        externalRetries = this.externalRetries ?: 0,
        createdAt = this.createdAt,
        deletedAt = this.deletedAt,
        rescheduleInfo = this.rescheduleInfo?.toDomain(),
        lastSynced = this.lastSynced,
        parentTransactionId = this.parentTransactionId,
    )
}

fun Transaction.toEntity(): TransactionEntity {
    // Omit offer FK when the offer is not an installed (namespaced) store row —
    // ephemeral dials (Centrifugo USSD, balance check) use blank namespace.
    val persistOfferFk = type != TransactionType.SUBSCRIPTION_RENEWAL &&
        !offer?.namespace.isNullOrBlank()
    return TransactionEntity(
        id = this.id,
        mpesaCode = this.mpesaCode,
        amount = this.amount,
        time = this.time,
        mpesaMessage = this.mpesaMessage,
        responseMessage = this.responseMessage,
        customerPhone = this.customer.phone,
        customerName = this.customer.name,
        offerNamespace = if (persistOfferFk) offer?.namespace else null,
        offerId = if (persistOfferFk) offer?.id else null,
        recommendedSimForDialing = this.recommendedSimForDialing,
        status = this.status,
        type = this.type,
        internalRetries = this.internalRetries,
        externalRetries = this.externalRetries,
        createdAt = this.createdAt,
        deletedAt = this.deletedAt,
        rescheduleInfo = this.rescheduleInfo?.toEntity(),
        lastSynced = this.lastSynced,
        parentTransactionId = this.parentTransactionId,
    )
}

fun TransactionEntity.toHistory(): TransactionHistoryEntity {
    return TransactionHistoryEntity(
        id = UUID.randomUUID(),
        transactionId = id,
        offerNamespace = offerNamespace,
        offerId = offerId,
        response = responseMessage,
        status = status,
        time = System.currentTimeMillis()
    )
}
