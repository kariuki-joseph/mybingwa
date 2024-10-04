package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.TransactionStatus

interface Transaction {
    val id: Int
    val customerId: Int
    val offerId: Int?
    val amount: Int
    val time: Long
    val mpesaMessage: String
    val status: TransactionStatus
}