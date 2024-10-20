package com.example.bingwahybrid.data.models

import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

data class TransactionDetailsImpl(
    override val transactionId: UUID,
    override val customerName: String,
    override val offerName: String,
    override val price: Int,
    override val responseMessage: String,
    override val status: TransactionStatus,
    override val time: Long,
): TransactionDetails
