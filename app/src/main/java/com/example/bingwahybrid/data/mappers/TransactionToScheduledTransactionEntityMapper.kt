package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.ScheduledTransactionEntity
import com.example.bingwahybrid.domain.model.Transaction
import java.util.UUID

fun Transaction.toScheduledTransactionEntity(): ScheduledTransactionEntity {
    return ScheduledTransactionEntity(
        id = 0,
        transactionId = this.id,
        offerId = this.offer?.id ?: UUID.randomUUID(),
        time = this.time,
        responseMessage = this.responseMessage,
        status = this.status,
        amount = this.offer?.price ?: 0
    )
}