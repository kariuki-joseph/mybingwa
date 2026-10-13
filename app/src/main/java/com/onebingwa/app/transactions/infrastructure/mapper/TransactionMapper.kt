package com.onebingwa.app.transactions.infrastructure.mapper

import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity
import java.util.UUID

fun TransactionEntity.toDomain(offer: Offer? = null): Transaction {
    return Transaction.reconstitute(
        id = this.id,
        namespace = this.namespace,
        offerId = this.offerId,
        type = this.type,
        status = this.status,
        responseMessage = this.responseMessage,
        offer = offer,
        internalRetries = this.internalRetries,
        externalRetries = this.externalRetries,
        time = this.time,
        remoteTransactionId = this.remoteTransactionId,
        commandId = this.commandId,
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        namespace = this.namespace,
        offerId = this.offerId ?: this.offer?.id,
        type = this.type,
        status = this.status,
        responseMessage = this.responseMessage,
        internalRetries = this.internalRetries,
        externalRetries = this.externalRetries,
        time = this.time,
        remoteTransactionId = this.remoteTransactionId,
        commandId = this.commandId,
    )
}

fun TransactionEntity.toHistory(): TransactionHistoryEntity {
    return TransactionHistoryEntity(
        id = UUID.randomUUID(),
        transactionId = this.id,
        response = this.responseMessage,
        status = this.status,
        time = System.currentTimeMillis(),
    )
}
