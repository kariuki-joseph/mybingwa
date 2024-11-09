package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = this.id,
        customerId,
        offerId,
        amount,
        time,
        mpesaMessage,
        responseMessage
    )
}