package com.onebingwa.app.data.mappers

import androidx.core.graphics.translationMatrix
import com.onebingwa.app.data.local.entity.TransactionEntity
import com.onebingwa.app.data.local.entity.TransactionHistoryEntity
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.model.TransactionHistoryEntry
import com.onebingwa.app.offers.domain.model.Offer
import java.util.UUID

fun TransactionEntity.toDomain(customer: Customer, offer: Offer?): Transaction {
    return Transaction(
        id = this.id,
        mpesaCode = this.mpesaCode,
        amount = this.amount,
        time = this.time,
        mpesaMessage = this.mpesaMessage,
        responseMessage = this.responseMessage,
        status = this.status,
        customer = customer,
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
    return TransactionEntity(
        id = this.id,
        mpesaCode = this.mpesaCode,
        amount = this.amount,
        time = this.time,
        mpesaMessage = this.mpesaMessage,
        responseMessage = this.responseMessage,
        customerId = this.customer.id,
        offerNamespace = if (this.type == TransactionType.SUBSCRIPTION_RENEWAL) null else this.offer?.namespace,
        offerId = if (this.type == TransactionType.SUBSCRIPTION_RENEWAL) null else this.offer?.id,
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
