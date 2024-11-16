package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.bingwahybrid.data.enums.TransactionStatus
import com.example.bingwahybrid.data.local.entity.ScheduledTransactionEntity
import java.util.UUID

@Dao
interface ScheduledTransactionDao {
    @Insert
    suspend fun insert(transaction: ScheduledTransactionEntity): Long

    @Query("SELECT * FROM scheduled_transactions WHERE transactionId = :transactionId")
    suspend fun getTransactionsForTransactionId(transactionId: UUID): List<ScheduledTransactionEntity>

    @Query("SELECT * FROM scheduled_transactions")
    suspend fun getAllTransactions(): List<ScheduledTransactionEntity>

    @Update
    suspend fun update(transaction: ScheduledTransactionEntity)

    @Query("UPDATE scheduled_transactions SET status = :status WHERE id = :id")
    suspend fun updateTransactionStatus(id: Long, status: TransactionStatus)

    @Query("UPDATE scheduled_transactions SET responseMessage = :responseMessage WHERE id = :id")
    suspend fun updateTransactionResponse(id: Long, responseMessage: String)

    @Query("DELETE FROM scheduled_transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)
}