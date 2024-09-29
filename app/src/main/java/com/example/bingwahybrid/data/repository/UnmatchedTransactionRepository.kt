package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.dao.UnmatchedTransactionDao
import com.example.bingwahybrid.data.models.UnmatchedTransaction

class UnmatchedTransactionRepository(private val unmatchedTransactionDao: UnmatchedTransactionDao) {
    suspend fun insertUnmatchedTransaction(unmatchedTransaction: UnmatchedTransaction) {
        unmatchedTransactionDao.insert(unmatchedTransaction)
    }
}