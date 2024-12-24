package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction

fun TransactionEntity.toDomain(customer: Customer, offer: Offer?): Transaction {
    return Transaction(
        id = this.id,
        amount = this.amount,
        time = this.time,
        mpesaMessage = this.mpesaMessage,
        responseMessage = this.responseMessage,
        customer = customer,
        offer = offer,
        isRescheduled = this.isRescheduled,
        parentTransactionId = this.parentTransactionId,
        status = this.status,
        type = this.type
    )
}