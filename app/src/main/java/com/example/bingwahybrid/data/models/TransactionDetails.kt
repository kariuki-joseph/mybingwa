package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.TransactionStatus

interface TransactionDetails {
    val transactionId: Int
    val customerName: String
    val offerName: String
    val offerPrice: Int
    val status: TransactionStatus
    val time: Long
}