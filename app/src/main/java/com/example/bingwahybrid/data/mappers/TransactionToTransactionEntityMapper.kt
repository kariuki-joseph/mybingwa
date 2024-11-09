package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.Transaction

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = this.id,
        customerId,
        offerId,
        amount,
        mpesaMessage,
        time,
        responseMessage,
        status
    )
}