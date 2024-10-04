package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.TransactionStatus

data class TransactionUIModel(
    override val transactionId: Int,
    override val customerName: String,
    override val offerName: String,
    override val offerPrice: Int,
    override val status: TransactionStatus,
    override val time: Long
): TransactionDetails