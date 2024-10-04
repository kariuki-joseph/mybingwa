package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.TransactionDao
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionEntity
import com.example.bingwahybrid.data.models.UnmatchedTransactionEntity

class TransactionRepository(private val transactionDao: TransactionDao) {
    suspend fun getAllTransactions(): List<Transaction> {
        return transactionDao.getAllTransactions()
    }

    suspend fun insertTransaction(transaction: Transaction) {
        when (transaction) {
            is TransactionEntity -> transactionDao.insert(transaction)
            is UnmatchedTransactionEntity -> transactionDao.insert(transaction)
            else -> throw IllegalArgumentException("Unknown transaction type")
        }
    }

    suspend fun getTransactionsWithDetails(): List<TransactionDetails> {
        return transactionDao.getTransactionsWithDetails()
    }
}