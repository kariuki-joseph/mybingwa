package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

interface TransactionDetails {
    val transactionId: UUID
    val customerName: String
    val offerName: String
    val price: Int
    val responseMessage: String
    val status: TransactionStatus
    val time: Long
}