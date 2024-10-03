package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.TransactionDao
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionWithDetails

class TransactionRepository(private val transactionDao: TransactionDao) {
    suspend fun getAllTransactions(): List<Transaction> {
        return transactionDao.getAllTransactions()
    }

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insert(transaction)
    }

    suspend fun getTransactionsWithDetails(): List<TransactionWithDetails> {
        println("getTransactionsWithDetails query running...")
        return transactionDao.getTransactionsWithDetails()
    }
}