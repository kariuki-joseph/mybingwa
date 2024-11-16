package com.example.bingwahybrid.domain.repository

import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Customer
import com.example.bingwahybrid.domain.model.Transaction
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

interface TransactionRepository {

    val transactions: StateFlow<List<Transaction>>

    suspend fun createTransaction(transaction: Transaction)

    suspend fun createScheduledTransaction(transaction: Transaction): Long

    suspend fun getTransactions()

    suspend fun getTransactionsForCustomer(customer: Customer): List<Transaction>

    suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction>

    suspend fun getScheduledTransactionsForTransactionId(transactionId: UUID): List<Transaction>

    suspend fun getTransactionById(transactionId: UUID): Transaction

    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus)

    suspend fun updateScheduledTransactionStatus(transactionId: Long, status: TransactionStatus)

    suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String)

    suspend fun updateScheduledTransactionResponse(transactionId: Long, responseMessage: String)

    suspend fun deleteTransaction(id: UUID)

    suspend fun deleteScheduledTransaction(id: Long)
}
