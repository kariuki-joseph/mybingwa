package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.Transaction
import com.example.bingwahybrid.data.models.TransactionEntity
import com.example.bingwahybrid.data.models.TransactionWithDetails
import com.example.bingwahybrid.data.models.UnmatchedTransactionEntity

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity)
    @Insert
    suspend fun insert(transaction: UnmatchedTransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): TransactionEntity

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions")
    suspend fun getTransactionsWithDetails(): List<TransactionWithDetails>

    @Query("SELECT * FROM unmatched_transactions")
    suspend fun getUnmatchedTransactions(): List<UnmatchedTransactionEntity>
}