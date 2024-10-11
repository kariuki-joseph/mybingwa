package com.example.bingwahybrid.services

import com.example.bingwahybrid.data.enums.TransactionStatus
import java.util.UUID

interface UssdInterface {
    fun dialUssd(ussdCode: String, amount: Int, transactionId: UUID)
    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus)
}