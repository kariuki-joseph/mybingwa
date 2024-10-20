package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.models.TransactionEntity
import com.example.bingwahybrid.data.models.TransactionWithDetails
import java.util.UUID

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: UUID): TransactionEntity?

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions")
    suspend fun getTransactionsWithDetails(): List<TransactionWithDetails>

    @androidx.room.Transaction
    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    suspend fun getTransactionsWithDetailsById(transactionId: UUID): TransactionWithDetails??

    @Query("SELECT * FROM transactions WHERE status = 'UNMATCHED'")
    suspend fun getUnmatchedTransactions(): List<TransactionEntity>

    @Update
    suspend fun update(transaction: TransactionEntity)

}