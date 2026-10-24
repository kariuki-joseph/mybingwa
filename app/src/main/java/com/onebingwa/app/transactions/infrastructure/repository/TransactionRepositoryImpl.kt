package com.onebingwa.app.transactions.infrastructure.repository

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.onebingwa.app.customers.domain.model.Customer
import com.onebingwa.app.customers.domain.repository.CustomerRepository
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.isFailed
import com.onebingwa.app.domain.enums.isTerminal
import com.onebingwa.app.domain.utils.todayRange
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionHistoryEntry
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.mapper.toDomain
import com.onebingwa.app.transactions.infrastructure.mapper.toEntity
import com.onebingwa.app.transactions.infrastructure.mapper.toHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.SortedMap
import java.util.TreeMap
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "TransactionRepositoryImpl"
private const val LIVE_TRANSACTIONS_MAX_BUFFER = 200

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val transactionHistoryDao: TransactionHistoryDao,
    private val offerRepository: OfferStorePort,
    private val customerRepository: CustomerRepository,
) : TransactionRepository {
    private val transactionCounter = AtomicLong(0)

    private val _transactions =
        MutableStateFlow(TreeMap<Long, Transaction>(compareByDescending { it }))
    override val transactions: StateFlow<SortedMap<Long, Transaction>> = _transactions.asStateFlow()

    private val _liveTransactions =
        MutableStateFlow<LinkedHashMap<UUID, Transaction>>(LinkedHashMap())

    override val liveTransactions: StateFlow<Map<UUID, Transaction>> =
        _liveTransactions.asStateFlow()

    override fun getSuccessCount(): Flow<Int> {
        val (startOfDay, endOfDay) = todayRange()
        return transactionDao.getCountByStatusAndDate(
            TransactionStatus.SUCCESS,
            startOfDay,
            endOfDay,
        )
    }

    override fun getFailedCount(): Flow<Int> {
        val (startOfDay, endOfDay) = todayRange()
        val failedStatuses = TransactionStatus.entries.filter { it.isFailed() }
        return transactionDao.getCountByStatusesAndDate(
            failedStatuses,
            startOfDay,
            endOfDay,
        )
    }

    override fun refreshTransactions() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val fetchedTransactions = transactionDao.getTransactions().map { entity ->
                    entity.toDomain(offer = offerFor(entity), customer = customerFor(entity))
                }

                val sortedTransactions = TreeMap<Long, Transaction>(compareByDescending { it })
                fetchedTransactions.forEach { transaction ->
                    val key = generateUniqueKey(transaction.time)
                    sortedTransactions[key] = transaction
                }

                _transactions.update { sortedTransactions }
            } catch (e: Exception) {
                Log.e(TAG, "refreshTransactions", e)
            }
        }
    }

    override fun getPagedTransactions(
        statuses: List<TransactionStatus>,
        type: TransactionType?,
        startDate: Long?,
        endDate: Long?,
    ): Flow<PagingData<Transaction>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                transactionDao.getPagedTransactions(
                    statuses = statuses,
                    statusesSize = statuses.size,
                    type = type,
                    startDate = startDate,
                    endDate = endDate,
                )
            },
        ).flow.map { pagingData ->
            pagingData.map { entity ->
                entity.toDomain(offer = offerFor(entity), customer = customerFor(entity))
            }
        }
    }

    override fun addLiveTransaction(transaction: Transaction) {
        _liveTransactions.update { oldState ->
            LinkedHashMap<UUID, Transaction>(oldState).apply {
                remove(transaction.id)
                put(transaction.id, transaction)
                while (size > LIVE_TRANSACTIONS_MAX_BUFFER) {
                    remove(keys.first())
                }
            }
        }
    }

    override suspend fun createTransaction(transaction: Transaction) {
        try {
            transactionDao.insert(transaction.toEntity())
            addLiveTransaction(transaction)

            val key = generateUniqueKey(transaction.time)
            _transactions.update { oldState ->
                TreeMap(oldState).apply { put(key, transaction) }
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    override suspend fun getTransactionsByStatus(transactionStatus: TransactionStatus): List<Transaction> {
        try {
            return transactionDao.getTransactionsByStatus(transactionStatus).map {
                it.toDomain(offer = offerFor(it), customer = customerFor(it))
            }
        } catch (e: Exception) {
            Log.e(TAG, "getTransactionsByStatus", e)
            throw e
        }
    }

    override suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction> {
        return transactionDao.getTransactionsBetween(startTime, endTime).map {
            it.toDomain(offer = offerFor(it), customer = customerFor(it))
        }
    }

    override suspend fun getTransactionById(transactionId: UUID): Transaction? {
        return loadTransactionDomain(transactionId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun getTransactionByIdFlow(transactionId: UUID): Flow<Transaction?> {
        return transactionDao.getTransactionByIdFlow(transactionId)
            .mapLatest { transactionEntity ->
                transactionEntity?.let { entity ->
                    entity.toDomain(offer = offerFor(entity), customer = customerFor(entity))
                }
            }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTransactionHistory(transactionId: UUID): Flow<List<TransactionHistoryEntry>> {
        return transactionHistoryDao.getHistoryForTransaction(transactionId)
            .mapLatest { entries -> entries.map { it.toDomain() }.dropLast(1) }
    }

    override suspend fun hasSuccessfulHistoryForOffer(transactionId: UUID, offerId: UUID): Boolean {
        // History rows no longer carry offerId; success on this transaction is enough.
        val entity = transactionDao.getTransactionById(transactionId) ?: return false
        if (entity.offerId != offerId) return false
        return entity.status == TransactionStatus.SUCCESS
    }

    override suspend fun updateTransactionFields(
        transactionId: UUID,
        status: TransactionStatus?,
        responseMessage: String?,
        internalRetries: Int?,
        externalRetries: Int?,
    ) {
        try {
            patchLiveTransaction(transactionId) { existing ->
                existing.copy(
                    status = status ?: existing.status,
                    responseMessage = responseMessage?.trim()?.takeIf { it.isNotEmpty() }
                        ?: existing.responseMessage,
                )
            }

            val entity = transactionDao.getTransactionById(transactionId) ?: return

            responseMessage?.let { response ->
                if (response.isNotEmpty()) {
                    appendTransactionHistory(entity, response, status ?: entity.status)
                }
                transactionDao.updateTransactionResponse(transactionId, response.trim())
            }

            status?.let { transactionDao.updateTransactionStatus(transactionId, it) }
            internalRetries?.let { transactionDao.updateInternalRetries(transactionId, it) }
            externalRetries?.let { transactionDao.updateExternalRetries(transactionId, it) }

            syncTransactionsCache(transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "updateTransactionFields", e)
            throw e
        }
    }

    private suspend fun appendTransactionHistory(
        entity: TransactionEntity,
        response: String,
        status: TransactionStatus,
    ) {
        transactionHistoryDao.insert(
            entity.copy(responseMessage = response, status = status).toHistory(),
        )
    }

    override suspend fun swapOffer(transactionId: UUID, newOfferId: UUID?) {
        try {
            val entity = transactionDao.getTransactionById(transactionId) ?: return
            val offer = newOfferId?.let { id ->
                offerRepository.getOffer(entity.namespace, id)
                    ?: offerRepository.getOfferById(id, entity.namespace)
            }
            patchLiveTransaction(transactionId) { it.copy(offer = offer, offerId = newOfferId) }
            transactionDao.update(entity.copy(offerId = newOfferId))
            syncTransactionsCache(transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "swapOffer", e)
            throw e
        }
    }

    private suspend fun loadTransactionDomain(transactionId: UUID): Transaction? {
        val entity = transactionDao.getTransactionById(transactionId) ?: return null
        return entity.toDomain(offer = offerFor(entity), customer = customerFor(entity))
    }

    private suspend fun syncTransactionsCache(transactionId: UUID) {
        val domain = loadTransactionDomain(transactionId) ?: return

        _transactions.update { oldState ->
            TreeMap(oldState).apply {
                entries.find { it.value.id == transactionId }?.let { (key, _) ->
                    put(key, domain)
                }
            }
        }
    }

    private fun patchLiveTransaction(
        transactionId: UUID,
        patch: (Transaction) -> Transaction,
    ) {
        _liveTransactions.update { oldState ->
            LinkedHashMap(oldState).apply {
                get(transactionId)?.let { existing ->
                    val updated = patch(existing)
                    if (existing.status.isTerminal() && !updated.status.isTerminal()) {
                        return@update oldState
                    }
                    remove(transactionId)
                    put(transactionId, updated)
                }
            }
        }
    }

    override suspend fun deleteTransaction(id: UUID, softDelete: Boolean) {
        try {
            transactionHistoryDao.deleteHistoryForTransaction(id)
            transactionDao.deleteTransaction(id)
        } catch (e: Exception) {
            Log.e(TAG, "deleteTransaction", e)
            throw e
        } finally {
            // Always clear UI maps, even if the Room row was already gone.
            removeLiveTransaction(id)
            _transactions.update { oldState ->
                TreeMap(oldState).apply { entries.removeIf { it.value.id == id } }
            }
        }
    }

    override suspend fun deleteByTypeOlderThan(type: TransactionType, before: Long): List<UUID> {
        try {
            val ids = transactionDao.findIdsByTypeOlderThan(type, before)
            if (ids.isEmpty()) return emptyList()

            transactionDao.deleteByTypeOlderThan(type, before)
            val idSet = ids.toHashSet()
            _liveTransactions.update { oldState ->
                LinkedHashMap<UUID, Transaction>(oldState).apply {
                    idSet.forEach { remove(it) }
                }
            }
            _transactions.update { oldState ->
                TreeMap(oldState).apply { entries.removeIf { it.value.id in idSet } }
            }
            return ids
        } catch (e: Exception) {
            Log.e(TAG, "deleteByTypeOlderThan", e)
            throw e
        }
    }

    override suspend fun incrementRetriesForTransaction(transactionId: UUID, external: Boolean) {
        if (external) {
            transactionDao.incrementExternalRetries(transactionId)
            return
        }
        transactionDao.incrementInternalRetries(transactionId)
    }

    override suspend fun resetExternalRetriesForTransactionId(transactionId: UUID) {
        transactionDao.resetExternalRetriesForTransaction(transactionId)
    }

    override suspend fun resetInternalRetriesForTransactionId(transactionId: UUID) {
        transactionDao.resetInternalRetriesForTransaction(transactionId)
    }

    override fun searchTransaction(searchQuery: String): Flow<List<Transaction>> {
        return flowOf(emptyList())
    }

    private fun generateUniqueKey(time: Long): Long {
        return time * 1_000_000 + transactionCounter.incrementAndGet()
    }

    private fun removeLiveTransaction(transactionId: UUID) {
        _liveTransactions.update { oldState ->
            LinkedHashMap<UUID, Transaction>(oldState).apply { remove(transactionId) }
        }
    }

    override suspend fun getTransactionsByStatusWithinDays(
        status: TransactionStatus,
        days: Int,
    ): List<Transaction> {
        try {
            val currentTime = System.currentTimeMillis()
            val startTime = currentTime - (days * 24 * 60 * 60 * 1000L)

            return transactionDao.getTransactionsByStatusInTimeRange(
                status = status,
                startTime = startTime,
                endTime = currentTime,
            ).map { entity ->
                entity.toDomain(offer = offerFor(entity), customer = customerFor(entity))
            }
        } catch (e: Exception) {
            Log.e(TAG, "getTransactionsByStatusWithinDays", e)
            throw e
        }
    }

    override fun cleanupTransactions() {
        CoroutineScope(Dispatchers.IO).launch {
            _liveTransactions.value = LinkedHashMap()
        }
    }

    override suspend fun getTransactionsPaged(offset: Int, limit: Int): List<Transaction> {
        val entities = transactionDao.getTransactionsPaged(offset, limit)
        return coroutineScope {
            entities.map { entity ->
                val offerDeferred = async { offerFor(entity) }
                val customerDeferred = async { customerFor(entity) }
                entity.toDomain(
                    offer = offerDeferred.await(),
                    customer = customerDeferred.await(),
                )
            }
        }
    }

    private suspend fun offerFor(entity: TransactionEntity): Offer? {
        val offerId = entity.offerId ?: return null
        return offerRepository.getOffer(entity.namespace, offerId)
            ?: offerRepository.getOfferById(offerId, entity.namespace)
    }

    private suspend fun customerFor(entity: TransactionEntity): Customer? {
        val customerId = entity.customerId ?: return null
        return customerRepository.getById(customerId)
    }
}
