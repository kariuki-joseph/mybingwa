package com.onebingwa.app.transactions.infrastructure.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.onebingwa.app.transactions.infrastructure.entity.TransactionHistoryEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface TransactionHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TransactionHistoryEntity)

    @Query(
        """
        SELECT * FROM transaction_history
        WHERE transactionId = :transactionId
        ORDER BY time ASC
        """
    )
    fun getHistoryForTransaction(transactionId: UUID): Flow<List<TransactionHistoryEntity>>

    @Query("DELETE FROM transaction_history WHERE transactionId = :transactionId")
    suspend fun deleteHistoryForTransaction(transactionId: UUID)
}