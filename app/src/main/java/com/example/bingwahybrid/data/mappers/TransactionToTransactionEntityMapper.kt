package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.Transaction

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        customerId = this.customer.id,
        offerId = this.offer?.id,
        amount = this.amount,
        mpesaMessage = this.mpesaMessage,
        time = this.time,
        responseMessage = this.responseMessage,
        status = this.status
    )
}