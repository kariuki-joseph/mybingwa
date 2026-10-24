package com.onebingwa.app.transactions.infrastructure.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: UUID): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id")
    fun getTransactionByIdFlow(id: UUID): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions ORDER BY time DESC LIMIT 20000")
    fun getTransactions(): List<TransactionEntity>

    @Query(
        """
        SELECT * FROM transactions
        WHERE (:type IS NULL OR type = :type)
        AND (:startDate IS NULL OR time >= :startDate)
        AND (:endDate IS NULL OR time <= :endDate)
        AND (:statusesSize = 0 OR status IN (:statuses))
        ORDER BY time DESC
        """
    )
    fun getPagedTransactions(
        statuses: List<TransactionStatus>,
        statusesSize: Int,
        type: TransactionType?,
        startDate: Long?,
        endDate: Long?,
    ): PagingSource<Int, TransactionEntity>

    @Query("SELECT * FROM transactions WHERE time BETWEEN :startTime AND :endTime")
    suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE status = :status")
    suspend fun getTransactionsByStatus(status: TransactionStatus): List<TransactionEntity>

    @Query(
        """
        SELECT * FROM transactions 
        WHERE status = :status 
        AND time BETWEEN :startTime AND :endTime 
        ORDER BY time ASC
        """
    )
    suspend fun getTransactionsByStatusInTimeRange(
        status: TransactionStatus,
        startTime: Long,
        endTime: Long,
    ): List<TransactionEntity>

    @Query("SELECT * FROM transactions ORDER BY time DESC LIMIT :limit OFFSET :offset")
    fun getTransactionsPaged(offset: Int, limit: Int): List<TransactionEntity>

    @Query("UPDATE transactions SET responseMessage = :responseMessage WHERE id = :transactionId")
    suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String)

    @Query("UPDATE transactions SET status = :status WHERE id = :transactionId")
    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus)

    @Query("UPDATE transactions SET internalRetries = internalRetries + 1 WHERE id = :transactionId")
    suspend fun incrementInternalRetries(transactionId: UUID)

    @Query("UPDATE transactions SET externalRetries = externalRetries + 1 WHERE id = :transactionId")
    suspend fun incrementExternalRetries(transactionId: UUID)

    @Query("UPDATE transactions SET internalRetries = 0 WHERE id = :transactionId")
    suspend fun resetInternalRetriesForTransaction(transactionId: UUID)

    @Query("UPDATE transactions SET externalRetries = 0 WHERE id = :transactionId")
    suspend fun resetExternalRetriesForTransaction(transactionId: UUID)

    @Query("UPDATE transactions SET internalRetries = :retries WHERE id = :transactionId")
    suspend fun updateInternalRetries(transactionId: UUID, retries: Int)

    @Query("UPDATE transactions SET externalRetries = :retries WHERE id = :transactionId")
    suspend fun updateExternalRetries(transactionId: UUID, retries: Int)

    @Query(
        """
        SELECT COUNT(*)
        FROM transactions 
        WHERE status = :status 
        AND time BETWEEN :startOfDay AND :endOfDay
        """
    )
    fun getCountByStatusAndDate(
        status: TransactionStatus,
        startOfDay: Long,
        endOfDay: Long,
    ): Flow<Int>

    @Query(
        """
        SELECT COUNT(*)
        FROM transactions 
        WHERE status IN (:statuses)
        AND time BETWEEN :startOfDay AND :endOfDay
        """
    )
    fun getCountByStatusesAndDate(
        statuses: List<TransactionStatus>,
        startOfDay: Long,
        endOfDay: Long,
    ): Flow<Int>

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: UUID)

    @Query(
        """
        SELECT id FROM transactions
        WHERE type = :type AND time < :before
        """
    )
    suspend fun findIdsByTypeOlderThan(type: TransactionType, before: Long): List<UUID>

    @Query(
        """
        DELETE FROM transaction_history
        WHERE transactionId IN (
            SELECT id FROM transactions
            WHERE type = :type AND time < :before
        )
        """
    )
    suspend fun deleteHistoryForTypeOlderThan(type: TransactionType, before: Long)

    @Query(
        """
        DELETE FROM transactions
        WHERE type = :type AND time < :before
        """
    )
    suspend fun deleteRowsByTypeOlderThan(type: TransactionType, before: Long)

    @Transaction
    suspend fun deleteByTypeOlderThan(type: TransactionType, before: Long) {
        deleteHistoryForTypeOlderThan(type, before)
        deleteRowsByTypeOlderThan(type, before)
    }
}