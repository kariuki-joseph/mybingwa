package com.example.bingwahybrid.data.mappers

import androidx.core.graphics.translationMatrix
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.data.local.entity.TransactionHistoryEntity
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import com.example.bingwahybrid.domain.offers.model.Offer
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
        offerId = offerId,
        response = responseMessage,
        status = status,
        time = System.currentTimeMillis()
    )
}
