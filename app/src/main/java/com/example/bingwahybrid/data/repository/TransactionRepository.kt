// TransactionRepository.kt
package com.example.bingwahybrid.data.repository

import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.services.TransactionService

class TransactionRepository(private val transactionService: TransactionService) {
    fun getTransactions(): List<Transaction> {
        return transactionService.getTransactions()
    }
}