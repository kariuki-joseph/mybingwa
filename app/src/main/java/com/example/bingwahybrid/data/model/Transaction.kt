package com.example.bingwahybrid.data.model

import com.example.bingwahybrid.data.enums.TransactionStatus

data class Transaction(
    val id: Int,
    val customerName: String,
    val offerName: String,
    val time: String,
    val amount: Int,
    val status: TransactionStatus
)