package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionWithDetails

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): Transaction

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<Transaction>

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions")
    suspend fun getTransactionsWithDetails(): List<TransactionWithDetails>
}