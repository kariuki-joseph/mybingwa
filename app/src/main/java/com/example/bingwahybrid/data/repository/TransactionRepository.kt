package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.TransactionDao
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionDetailsImpl
import com.example.bingwahybrid.data.models.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class TransactionRepository(private val transactionDao: TransactionDao) {
    private val _transactions = MutableStateFlow<List<TransactionDetailsImpl>>(emptyList())
    val transactions: StateFlow<List<TransactionDetails>> get() = _transactions

    suspend fun insertTransaction(transaction: Transaction) {
        return transactionDao.insert(transaction as TransactionEntity)
    }

    suspend fun getTransactionsWithDetails(): List<TransactionDetails> {
        val transactionsWithDetails = transactionDao.getTransactionsWithDetails()
            .map { transactionWithDetails ->
                TransactionDetailsImpl(
                    transactionId = transactionWithDetails.transaction.id,
                    customerName = transactionWithDetails.customer.name,
                    offerName = transactionWithDetails.offer?.name ?: "Invalid Offer",
                    price = transactionWithDetails.transaction.amount,
                    status = transactionWithDetails.transaction.status,
                    time = transactionWithDetails.transaction.time
                )
            }
        return transactionsWithDetails
    }

    fun addTransaction(transaction: TransactionDetails) {
        println("Adding transaction: $transaction")
        val transactionDetailsImpl = transaction as TransactionDetailsImpl
        val currentTransactions = _transactions.value.toMutableList()

        // Check if the transaction ID already exists
        if (currentTransactions.none { it.transactionId == transactionDetailsImpl.transactionId }) {
            _transactions.value = listOf(transactionDetailsImpl) + currentTransactions
        }
    }

    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus) {
        val transaction = transactionDao.getTransactionById(transactionId)
        transaction?.let {
            it.status = status
            transactionDao.update(it)
            _transactions.value = _transactions.value.map { transactionDetailsImpl ->
                if (transactionDetailsImpl.transactionId == transactionId) {
                    transactionDetailsImpl.copy(status = status)
                } else {
                    transactionDetailsImpl
                }
            }
        }
    }
}