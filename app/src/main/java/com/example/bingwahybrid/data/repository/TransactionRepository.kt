package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.TransactionDao
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionDetails
import com.example.bingwahybrid.data.models.TransactionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TransactionRepository(private val transactionDao: TransactionDao) {
    private val _transactions = MutableStateFlow<List<TransactionDetails>>(emptyList())
    val transactions: StateFlow<List<TransactionDetails>> get() = _transactions

    suspend fun getAllTransactions(): List<Transaction> {
        return transactionDao.getAllTransactions()
    }

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insert(transaction as TransactionEntity)
    }

    suspend fun getTransactionsWithDetails(): List<TransactionDetails> {
        val transactionsWithDetails = transactionDao.getTransactionsWithDetails()
        _transactions.value = transactionsWithDetails
        return transactionsWithDetails
    }

    fun addTransaction(transaction: TransactionDetails) {
        _transactions.value += transaction
    }
}