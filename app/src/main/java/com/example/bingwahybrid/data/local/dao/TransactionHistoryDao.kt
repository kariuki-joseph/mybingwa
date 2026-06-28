package com.example.bingwahybrid.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.bingwahybrid.data.local.entity.TransactionHistoryEntity
import com.example.bingwahybrid.data.local.entity.TransactionHistoryWithOffer
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface TransactionHistoryDao {
    @Insert
    suspend fun insert(entry: TransactionHistoryEntity)

    @Transaction
    @Query(
        """
        SELECT * FROM transaction_history
        WHERE transactionId = :transactionId
        ORDER BY time ASC
        """,
    )
    fun getHistoryWithOffers(transactionId: UUID): Flow<List<TransactionHistoryWithOffer>>
}
