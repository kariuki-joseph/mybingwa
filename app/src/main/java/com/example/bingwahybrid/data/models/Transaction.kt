package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

interface Transaction {
    val id: UUID
    val customerId: Int
    val offerId: UUID?
    val amount: Int
    val time: Long
    val mpesaMessage: String
    val responseMessage: String
    val status: TransactionStatus
}