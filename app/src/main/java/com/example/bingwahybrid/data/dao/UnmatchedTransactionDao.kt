package com.example.bingwahybrid.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bingwahybrid.data.models.UnmatchedTransaction

@Dao
interface UnmatchedTransactionDao {
    @Insert
    suspend fun insert(transaction: UnmatchedTransaction)

    @Query("SELECT * FROM unmatched_transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): UnmatchedTransaction

    @Query("SELECT * FROM unmatched_transactions")
    suspend fun getAllUnmatchedTransactions(): List<UnmatchedTransaction>
}