package com.example.bingwahybrid.domain.repository

import androidx.paging.PagingData
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.util.SortedMap
import java.util.UUID
import java.util.concurrent.PriorityBlockingQueue

interface TransactionRepository {

    val transactions: StateFlow<SortedMap<Long, Transaction>>

    val transactionQueue: PriorityBlockingQueue<Transaction>

    val liveTransactions: StateFlow<Map<UUID, Transaction>>

    val ongoingTransactions: MutableSet<UUID>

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

    suspend fun getTransactionsForCustomer(customer: Customer): List<Transaction>

    suspend fun deleteTransactionsForCustomer(customer: Customer)

    suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction>

    suspend fun getScheduledTransactionsForTransactionId(transactionId: UUID): Flow<List<Transaction>>

    suspend fun getTransactionById(transactionId: UUID): Transaction?

    suspend fun getTransactionByIdFlow(transactionId: UUID): Flow<Transaction?>

    suspend fun getTransactionByMpesaCode(mpesaCode: String): Transaction?

    fun getTopUpTransactionsForParent(parentTransactionId: UUID): Flow<List<Transaction>>

    fun getTransactionHistory(transactionId: UUID): Flow<List<TransactionHistoryEntry>>

    suspend fun updateTransactionFields(
        transactionId: UUID,
        status: TransactionStatus? = null,
        responseMessage: String? = null,
        internalRetries: Int? = null,
        externalRetries: Int? = null,
    )

    suspend fun updateTransactionReschedule(
        transactionId: UUID,
        rescheduleInfo: RescheduleInfo,
        status: TransactionStatus = TransactionStatus.RESCHEDULED,
        responseMessage: String? = null,
        internalRetries: Int? = null,
        externalRetries: Int? = null,
    ): Transaction

    suspend fun swapOffer(transactionId: UUID, newOfferId: UUID?)

    suspend fun swapCustomer(originalTransaction: Transaction, newCustomer: Customer): Transaction

    suspend fun deleteTransaction(id: UUID, softDelete: Boolean = true)

    suspend fun getLastTransactionForCustomer(customer: Customer): Transaction?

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

    // New: For paged/batched access to non-deleted transactions
    suspend fun getTransactionsPaged(offset: Int, limit: Int): List<Transaction>
    suspend fun getFirstBingwaTransactionTodayForCustomer(customer: Customer): Transaction?
    suspend fun getStrictModeCandidateTransactions(customer: Customer, sinceMillis: Long): List<Transaction>
}
