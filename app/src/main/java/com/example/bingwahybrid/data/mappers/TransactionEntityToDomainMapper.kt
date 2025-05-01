package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction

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
        retries = this.retries,
        createdAt = this.createdAt,
        deletedAt = this.deletedAt,
        rescheduleInfo = this.rescheduleInfo?.toDomain(),
    )
}