package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.ScheduledTransactionEntity
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction

fun ScheduledTransactionEntity.toTransaction(customer: Customer, offer: Offer): Transaction {
    return Transaction(
        id = this.transactionId,
        amount = this.amount,
        time = this.time,
        mpesaMessage = "",
        responseMessage = this.responseMessage,
        status = this.status,
        customer = customer,
        offer = offer,
    )
}