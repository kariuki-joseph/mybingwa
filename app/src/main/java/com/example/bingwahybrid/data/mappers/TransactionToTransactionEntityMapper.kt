package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.Transaction

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        mpesaCode = this.mpesaCode,
        amount = this.amount,
        time = this.time,
        mpesaMessage = this.mpesaMessage,
        responseMessage = this.responseMessage,
        customerId = this.customer.id,
        offerId = this.offer?.id,
        recommendedSimForDialing = this.recommendedSimForDialing,
        status = this.status,
        type = this.type,
        retries = this.retries,
        createdAt = this.createdAt,
        rescheduleInfo = this.rescheduleInfo?.toEntity()
    )
}