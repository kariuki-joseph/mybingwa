package com.onebingwa.app.transactions.infrastructure.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.enums.OfferType
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id AND deletedAt IS NULL")
    suspend fun getTransactionById(id: UUID): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE id = :id AND deletedAt IS NULL")
    fun getTransactionByIdFlow(id: UUID): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions WHERE mpesaCode = :mpesaCode LIMIT 1")
    suspend fun getTransactionByMpesaCode(mpesaCode: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE deletedAt IS NULL ORDER BY createdAt DESC LIMIT 20000")
    fun getTransactions(): List<TransactionEntity>

    @Query(
        """
    SELECT * FROM transactions
    WHERE (:type IS NULL OR type = :type)
    AND (:startDate IS NULL OR createdAt >= :startDate)
    AND (:endDate IS NULL OR createdAt <= :endDate)
    AND (:statusesSize = 0 OR status IN (:statuses))
    AND type != 'SUBSCRIPTION_RENEWAL'
    AND type != 'TOP_UP'
    AND NOT (status = 'SCHEDULED' AND reschedule_rescheduleMode = 'AUTO_RENEW' AND reschedule_rescheduleMode IS NOT NULL)
    AND NOT (status = 'RESCHEDULED' AND reschedule_rescheduleMode IS NULL)
    AND deletedAt IS NULL
    ORDER BY createdAt DESC
    """
    )
    fun getPagedTransactions(
        statuses: List<TransactionStatus>,
        statusesSize: Int,
        type: TransactionType?,
        startDate: Long?,
        endDate: Long?,
    ): PagingSource<Int, TransactionEntity>

    @Query("SELECT * FROM transactions WHERE customerPhone = :customerPhone AND deletedAt IS NULL")
    suspend fun getTransactionsByCustomerPhone(customerPhone: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE createdAt BETWEEN :startTime AND :endTime AND deletedAt IS NULL")
    suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE reschedule_parentTransactionId = :transactionId AND deletedAt IS NULL ORDER BY reschedule_time ASC")
    fun getScheduledTransactionsForTransactionId(transactionId: UUID): Flow<List<TransactionEntity>>

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE parentTransactionId = :parentTransactionId AND type = 'TOP_UP' AND deletedAt IS NULL ORDER BY time ASC")
    fun getTopUpTransactionsForParent(parentTransactionId: UUID): Flow<List<TransactionEntity>>

    @Query("UPDATE transactions SET responseMessage = :responseMessage WHERE id = :transactionId")
    suspend fun updateTransactionResponse(transactionId: UUID, responseMessage: String)

    @Query("UPDATE transactions SET status = :status WHERE id = :transactionId")
    suspend fun updateTransactionStatus(transactionId: UUID, status: TransactionStatus)

    @Query(
        """
        UPDATE transactions
        SET customerPhone = :customerPhone, customerName = :customerName
        WHERE id = :transactionId
        """
    )
    suspend fun updateTransactionParty(
        transactionId: UUID,
        customerPhone: String,
        customerName: String,
    )

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: UUID)

    @Query("UPDATE transactions SET deletedAt = :timestamp WHERE id = :id")
    suspend fun softDeleteTransaction(id: UUID, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM transactions WHERE customerPhone = :customerPhone")
    suspend fun deleteTransactionsForCustomerPhone(customerPhone: String)

    @Query(
        """
        SELECT * FROM transactions 
        WHERE customerPhone = :customerPhone 
        ORDER BY createdAt DESC 
        LIMIT 1
    """
    )
    suspend fun getLastTransactionForCustomerPhone(customerPhone: String): TransactionEntity?

    @Query("UPDATE transactions SET internalRetries = internalRetries + 1 WHERE id = :transactionId")
    suspend fun incrementInternalRetries(transactionId: UUID)

    @Query("UPDATE transactions SET externalRetries = externalRetries + 1 WHERE id = :transactionId")
    suspend fun incrementExternalRetries(transactionId: UUID)

    @Query("UPDATE transactions SET internalRetries = 0 WHERE id = :transactionId")
    suspend fun resetInternalRetriesForTransaction(transactionId: UUID)

    @Query("UPDATE transactions SET externalRetries = 0 WHERE id = :transactionId")
    suspend fun resetExternalRetriesForTransaction(transactionId: UUID)

    @Query("SELECT * FROM transactions WHERE status = :transactionStatus AND deletedAt IS NULL")
    suspend fun getTransactionsByStatus(transactionStatus: TransactionStatus): List<TransactionEntity>

    @Query(
        """
        SELECT * FROM transactions
        WHERE (customerPhone LIKE '%' || :searchQuery || '%' 
            OR customerName LIKE '%' || :searchQuery || '%' 
            OR mpesaCode LIKE '%' || :searchQuery || '%')
          AND NOT (status = 'RESCHEDULED' AND reschedule_rescheduleMode IS NULL)
          AND type != 'SUBSCRIPTION_RENEWAL'
          AND deletedAt IS NULL
        ORDER BY createdAt DESC
        LIMIT 50
    """
    )
    fun searchTransaction(searchQuery: String): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT COUNT(*)
        FROM transactions 
        WHERE status = :status 
        AND createdAt BETWEEN :startOfDay AND :endOfDay
        AND deletedAt IS NULL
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
    AND createdAt BETWEEN :startOfDay AND :endOfDay
    AND deletedAt IS NULL
    """
    )
    fun getCountByStatusesAndDate(
        statuses: List<TransactionStatus>,
        startOfDay: Long,
        endOfDay: Long,
    ): Flow<Int>


    @Query(
        """
        SELECT * FROM transactions
        WHERE status = :status
        AND reschedule_rescheduleMode IS NULL
        AND reschedule_parentTransactionId IS NULL
        AND deletedAt IS NULL
        ORDER BY createdAt DESC
    """
    )
    fun getAutoRenewalParentTransactions(
        status: TransactionStatus = TransactionStatus.RESCHEDULED,
    ): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions 
        WHERE status = :status 
        AND createdAt BETWEEN :startTime AND :endTime 
        AND deletedAt IS NULL 
        ORDER BY createdAt ASC
    """
    )
    suspend fun getTransactionsByStatusInTimeRange(
        status: TransactionStatus,
        startTime: Long,
        endTime: Long,
    ): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE deletedAt IS NULL ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    fun getTransactionsPaged(offset: Int, limit: Int): List<TransactionEntity>

    @Query("UPDATE transactions SET internalRetries = :retries WHERE id = :transactionId")
    suspend fun updateInternalRetries(transactionId: UUID, retries: Int)

    @Query("UPDATE transactions SET externalRetries = :retries WHERE id = :transactionId")
    suspend fun updateExternalRetries(transactionId: UUID, retries: Int)

    @Query(
        """
    SELECT t.*
    FROM transactions t
    INNER JOIN offers o ON t.offerId = o.id
    WHERE t.customerPhone = :customerPhone
      AND o.type = :offerType
      AND o.ussdCode LIKE :ussdPrefix || '%'
      AND t.time >= :startOfDayMillis
    ORDER BY t.time ASC
    LIMIT 1
    """
    )
    suspend fun getFirstBingwaTransactionTodayForCustomerPhone(
        customerPhone: String,
        startOfDayMillis: Long,
        offerType: OfferType = OfferType.DATA,
        ussdPrefix: String = "*180"
    ): TransactionEntity?

    @Query(
        """
        SELECT t.*
        FROM transactions t
        INNER JOIN offers o ON t.offerId = o.id
        WHERE t.customerPhone = :customerPhone
          AND t.deletedAt IS NULL
          AND o.strictMode = 1
          AND t.status NOT IN (:excludedStatuses)
          AND t.time >= :sinceMillis
        ORDER BY t.time ASC
        """
    )
    suspend fun getStrictModeCandidateTransactions(
        customerPhone: String,
        sinceMillis: Long,
        excludedStatuses: List<TransactionStatus>,
    ): List<TransactionEntity>
}
