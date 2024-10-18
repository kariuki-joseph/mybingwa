package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID
import java.util.concurrent.CompletableFuture

interface UssdInterface {
    fun dialUssd(ussdCode: String, receiverPhone: String, amount: Int, transactionId: UUID): CompletableFuture<String>?
    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus)
}