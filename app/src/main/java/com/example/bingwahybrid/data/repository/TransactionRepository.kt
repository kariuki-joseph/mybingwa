package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.*
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface TransactionRepository {

    val transactions: StateFlow<List<Transaction>>

    suspend fun addTransaction(transaction: Transaction)

    suspend fun getTransactions()

    suspend fun getTransactionById(transactionId: UUID): Transaction

    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus)

    suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String)

    suspend fun deleteTransaction(id: UUID)
}
