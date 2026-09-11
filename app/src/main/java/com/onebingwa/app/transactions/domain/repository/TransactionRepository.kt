package com.onebingwa.app.transactions.domain.repository

import androidx.paging.PagingData
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.RescheduleInfo
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionHistoryEntry
import com.onebingwa.app.transactions.domain.model.TransactionParty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.util.SortedMap
import java.util.UUID

interface TransactionRepository {

    val transactions: StateFlow<SortedMap<Long, Transaction>>

    val liveTransactions: StateFlow<Map<UUID, Transaction>>

    suspend fun createTransaction(transaction: Transaction)

    fun refreshTransactions()

    fun getPagedTransactions(
        statuses: List<TransactionStatus> = emptyList(),
        type: TransactionType? = null,
        startDate: Long? = null,
        endDate: Long? = null,
    ): Flow<PagingData<Transaction>>

    fun addLiveTransaction(transaction: Transaction)

    suspend fun getTransactionsByStatus(transactionStatus: TransactionStatus): List<Transaction>

    suspend fun getTransactionsForCustomerPhone(customerPhone: String): List<Transaction>

    suspend fun deleteTransactionsForCustomerPhone(customerPhone: String)

    suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction>

    suspend fun getScheduledTransactionsForTransactionId(transactionId: UUID): Flow<List<Transaction>>

    suspend fun getTransactionById(transactionId: UUID): Transaction?

    suspend fun getTransactionByIdFlow(transactionId: UUID): Flow<Transaction?>

    suspend fun getTransactionByMpesaCode(mpesaCode: String): Transaction?

    fun getTopUpTransactionsForParent(parentTransactionId: UUID): Flow<List<Transaction>>

    fun getTransactionHistory(transactionId: UUID): Flow<List<TransactionHistoryEntry>>

    suspend fun hasSuccessfulHistoryForOffer(transactionId: UUID, offerId: UUID): Boolean

    suspend fun updateTransactionFields(
        transactionId: UUID,
        status: TransactionStatus? = null,
        responseMessage: String? = null,
        internalRetries: Int? = null,
        externalRetries: Int? = null,
    )

    suspend fun swapOffer(transactionId: UUID, newOfferId: UUID?)

    suspend fun swapCustomer(
        originalTransaction: Transaction,
        newCustomer: TransactionParty,
    ): Transaction

    suspend fun deleteTransaction(id: UUID, softDelete: Boolean = true)

    suspend fun getLastTransactionForCustomerPhone(customerPhone: String): Transaction?

    suspend fun incrementRetriesForTransaction(transactionId: UUID, external: Boolean = true)

    suspend fun resetInternalRetriesForTransactionId(transactionId: UUID)

    suspend fun resetExternalRetriesForTransactionId(transactionId: UUID)

    fun searchTransaction(searchQuery: String): Flow<List<Transaction>>

    fun getAutoRenewalParentTransactions(): Flow<List<Transaction>>

    suspend fun getTransactionsByStatusWithinDays(
        status: TransactionStatus,
        days: Int = 2,
    ): List<Transaction>

    fun getSuccessCount(): Flow<Int>

    fun getFailedCount(): Flow<Int>

    fun cleanupTransactions()

    suspend fun getTransactionsPaged(offset: Int, limit: Int): List<Transaction>
    suspend fun getFirstBingwaTransactionTodayForCustomerPhone(customerPhone: String): Transaction?
    suspend fun getStrictModeCandidateTransactions(
        customerPhone: String,
        sinceMillis: Long
    ): List<Transaction>

    suspend fun updateRescheduleInfo(transactionId: UUID, rescheduleInfo: RescheduleInfo)
}
