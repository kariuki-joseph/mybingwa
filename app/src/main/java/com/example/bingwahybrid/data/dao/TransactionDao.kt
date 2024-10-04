package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.TransactionEntity
import com.example.bingwahybrid.data.models.TransactionWithDetails

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions")
    suspend fun getTransactionsWithDetails(): List<TransactionWithDetails>

    @Query("SELECT * FROM transactions WHERE status = 'UNMATCHED'")
    suspend fun getUnmatchedTransactions(): List<TransactionEntity>
}