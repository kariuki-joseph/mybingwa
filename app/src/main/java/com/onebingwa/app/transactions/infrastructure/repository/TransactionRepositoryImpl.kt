package com.onebingwa.app.transactions.infrastructure.repository

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.onebingwa.app.transactions.infrastructure.dao.TransactionDao
import com.onebingwa.app.transactions.infrastructure.dao.TransactionHistoryDao
import com.onebingwa.app.transactions.infrastructure.entity.TransactionEntity
import com.onebingwa.app.transactions.infrastructure.mapper.toDomain
import com.onebingwa.app.transactions.infrastructure.mapper.toEntity
import com.onebingwa.app.transactions.infrastructure.mapper.toHistory
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.enums.isFailed
import com.onebingwa.app.domain.enums.isTerminal
import com.onebingwa.app.transactions.domain.model.RescheduleInfo
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionHistoryEntry
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.domain.utils.todayRange
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
            endOfDay
        )
    }

    override fun getFailedCount(): Flow<Int> {
        val (startOfDay, endOfDay) = todayRange()
        val failedStatuses = TransactionStatus.entries.filter { it.isFailed() }
        return transactionDao.getCountByStatusesAndDate(
            failedStatuses,
            startOfDay,
            endOfDay
        )
    }

    override fun refreshTransactions() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val fetchedTransactions = transactionDao.getTransactions().map { entity ->
                    val offer = offerFor(entity)
                    entity.toDomain(offer)
                }

                val sortedTransactions = TreeMap<Long, Transaction>(compareByDescending { it })
                fetchedTransactions.forEach { transaction ->
                    val key = generateUniqueKey(transaction.createdAt)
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
                    endDate = endDate
                )
            }
        ).flow.map { pagingData ->
            pagingData.map { entity ->
                val offer = offerFor(entity)
                entity.toDomain(offer)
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
            if (transaction.mpesaCode != null) {
                val existingTransaction =
                    transactionDao.getTransactionByMpesaCode(transaction.mpesaCode)
                if (existingTransaction != null) {
                    throw Exception("Existing transaction with same M-Pesa code exists. Aborting")
                }
            }

            transactionDao.insert(transaction.toEntity())

            if (transaction.type != TransactionType.TOP_UP) {
                addLiveTransaction(transaction)
            }

            if (transaction.type != TransactionType.TOP_UP) {
                val key = generateUniqueKey(transaction.createdAt)
                _transactions.update { oldState ->
                    TreeMap(oldState).apply { put(key, transaction) }
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    override suspend fun getTransactionsByStatus(transactionStatus: TransactionStatus): List<Transaction> {
        try {
            val pendingTransactions = transactionDao.getTransactionsByStatus(transactionStatus)

            return pendingTransactions.map {
                val offer = offerFor(it)
                it.toDomain(offer)
            }
        } catch (e: Exception) {
            Log.e(TAG, "getTransactionsByStatus", e)
            throw e
        }
    }

    override suspend fun getTransactionsForCustomerPhone(customerPhone: String): List<Transaction> {
        return transactionDao.getTransactionsByCustomerPhone(customerPhone).map {
            val offer = offerFor(it)
            it.toDomain(offer)
        }
    }

    override suspend fun deleteTransactionsForCustomerPhone(customerPhone: String) {
        try {
            transactionHistoryDao.deleteHistoryForCustomerPhone(customerPhone)
            transactionDao.deleteTransactionsForCustomerPhone(customerPhone)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction> {
        return transactionDao.getTransactionsBetween(startTime, endTime).map {
            val offer = offerFor(it)
            it.toDomain(offer)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun getScheduledTransactionsForTransactionId(transactionId: UUID): Flow<List<Transaction>> {
        return transactionDao.getScheduledTransactionsForTransactionId(transactionId)
            .mapLatest { transactionEntities ->
                coroutineScope {
                    transactionEntities.map { entity ->
                        val offerDeferred = async { offerFor(entity) }
                        entity.toDomain(offerDeferred.await())
                    }
                }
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
                    coroutineScope {
                        val offerDeferred = async { offerFor(entity) }
                        entity.toDomain(offerDeferred.await())
                    }
                }
            }
    }

    override suspend fun getTransactionByMpesaCode(mpesaCode: String): Transaction? {
        val transaction = transactionDao.getTransactionByMpesaCode(mpesaCode) ?: return null
        val offer = offerFor(transaction)
        return transaction.toDomain(offer)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTopUpTransactionsForParent(parentTransactionId: UUID): Flow<List<Transaction>> {
        return transactionDao.getTopUpTransactionsForParent(parentTransactionId)
            .mapLatest { entities ->
                entities.map { entity ->
                    val offer = offerFor(entity)
                    entity.toDomain(offer)
                }
            }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTransactionHistory(transactionId: UUID): Flow<List<TransactionHistoryEntry>> {
        return transactionHistoryDao.getHistoryWithOffers(transactionId)
            .mapLatest { entries -> entries.map { it.toDomain() }.dropLast(1) }
    }

    override suspend fun hasSuccessfulHistoryForOffer(transactionId: UUID, offerId: UUID): Boolean {
        return transactionHistoryDao.hasHistoryForOffer(
            transactionId = transactionId,
            offerId = offerId,
            status = TransactionStatus.SUCCESS,
        )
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

    override suspend fun updateRescheduleInfo(transactionId: UUID, rescheduleInfo: RescheduleInfo) {
        try {
            val entity = transactionDao.getTransactionById(transactionId)
                ?: throw IllegalStateException("Transaction $transactionId not found")

            val updatedEntity = entity.copy(rescheduleInfo = rescheduleInfo.toEntity())
            transactionDao.update(updatedEntity)

            patchLiveTransaction(transactionId) { it.copy(rescheduleInfo = rescheduleInfo) }
            syncTransactionsCache(transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "updateRescheduleInfo", e)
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
                entity.offerNamespace?.let { ns -> offerRepository.getOffer(ns, id) }
                    ?: offerRepository.getOfferById(id)
            }
            patchLiveTransaction(transactionId) { it.copy(offer = offer) }
            transactionDao.update(entity.copy(offerId = newOfferId, offerNamespace = offer?.namespace))
            syncTransactionsCache(transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "updateTransactionOffer", e)
            throw e
        }
    }

    private suspend fun loadTransactionDomain(transactionId: UUID): Transaction? {
        val entity = transactionDao.getTransactionById(transactionId) ?: return null
        val offer = offerFor(entity)
        return entity.toDomain(offer)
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

    override suspend fun swapCustomer(
        originalTransaction: Transaction,
        newCustomer: TransactionParty
    ): Transaction {
        try {
            transactionDao.updateTransactionParty(
                originalTransaction.id,
                newCustomer.phone,
                newCustomer.name,
            )
            val updatedTransaction = originalTransaction.copy(customer = newCustomer)

            patchLiveTransaction(originalTransaction.id) { it.copy(customer = newCustomer) }

            _transactions.update { oldState ->
                TreeMap(oldState).apply {
                    entries.find { it.value.id == originalTransaction.id }?.let { (key, _) ->
                        put(key, updatedTransaction)
                    }
                }
            }

            return updatedTransaction
        } catch (e: Exception) {
            Log.e(TAG, "swapCustomer", e)
            throw e
        }
    }

    override suspend fun deleteTransaction(id: UUID, softDelete: Boolean) {
        try {
            transactionHistoryDao.deleteHistoryForTransaction(id)

            if (softDelete) {
                transactionDao.softDeleteTransaction(id)
            } else {
                transactionDao.deleteTransaction(id)
            }

            removeLiveTransaction(id)
            _transactions.update { oldState ->
                TreeMap(oldState).apply { entries.removeIf { it.value.id == id } }
            }
        } catch (e: Exception) {
            Log.e(TAG, "deleteTransaction", e)
            throw e
        }
    }

    override suspend fun getLastTransactionForCustomerPhone(customerPhone: String): Transaction? {
        try {
            val transaction = transactionDao.getLastTransactionForCustomerPhone(customerPhone)
            val offer = transaction?.let { offerFor(it) }
            return transaction?.toDomain(offer)
        } catch (e: Exception) {
            Log.e(TAG, "getLastTransactionForCustomerPhone", e)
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
        try {
            transactionDao.resetExternalRetriesForTransaction(transactionId)
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun resetInternalRetriesForTransactionId(transactionId: UUID) {
        try {
            transactionDao.resetInternalRetriesForTransaction(transactionId)
        } catch (e: Exception) {
            throw e
        }
    }

    override fun searchTransaction(searchQuery: String): Flow<List<Transaction>> {
        try {
            return transactionDao.searchTransaction(searchQuery).map { entity ->
                entity.map {
                    coroutineScope {
                        val offer = async { offerFor(it) }
                        it.toDomain(offer.await())
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "searchTransaction", e)
            throw e
        }
    }

    private fun generateUniqueKey(createdAt: Long): Long {
        return createdAt * 1_000_000 + transactionCounter.incrementAndGet()
    }

    private fun removeLiveTransaction(transactionId: UUID) {
        _liveTransactions.update { oldState ->
            LinkedHashMap<UUID, Transaction>(oldState).apply { remove(transactionId) }
        }
    }

    override fun getAutoRenewalParentTransactions(): Flow<List<Transaction>> {
        try {
            return transactionDao.getAutoRenewalParentTransactions().map { entities ->
                entities.map { entity ->
                    coroutineScope {
                        val offerDeferred = async { offerFor(entity) }
                        entity.toDomain(offerDeferred.await())
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, e.message, e)
            throw e
        }
    }

    override suspend fun getTransactionsByStatusWithinDays(
        status: TransactionStatus,
        days: Int,
    ): List<Transaction> {
        try {
            val currentTime = System.currentTimeMillis()
            val startTime =
                currentTime - (days * 24 * 60 * 60 * 1000)

            val transactions = transactionDao.getTransactionsByStatusInTimeRange(
                status = status,
                startTime = startTime,
                endTime = currentTime
            )

            return transactions.map { entity ->
                coroutineScope {
                    val offer = async { offerFor(entity) }
                    entity.toDomain(offer.await())
                }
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
                entity.toDomain(offerDeferred.await())
            }
        }
    }

    override suspend fun getFirstBingwaTransactionTodayForCustomerPhone(customerPhone: String): Transaction? {
        try {
            val startOfDayMillis = todayRange().first
            val entity = transactionDao.getFirstBingwaTransactionTodayForCustomerPhone(
                customerPhone,
                startOfDayMillis
            )
                ?: return null

            return coroutineScope {
                val offerDeferred = async { offerFor(entity) }
                entity.toDomain(offerDeferred.await())
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getStrictModeCandidateTransactions(
        customerPhone: String,
        sinceMillis: Long,
    ): List<Transaction> {
        return try {
            val entities = transactionDao.getStrictModeCandidateTransactions(
                customerPhone = customerPhone,
                sinceMillis = sinceMillis,
                excludedStatuses = listOf(TransactionStatus.UNMATCHED, TransactionStatus.SUCCESS),
            )

            coroutineScope {
                entities.map { entity ->
                    val offerDeferred = async { offerFor(entity) }
                    entity.toDomain(offerDeferred.await())
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }

    private suspend fun offerFor(entity: TransactionEntity): Offer? {
        val offerId = entity.offerId ?: return null
        val namespace = entity.offerNamespace
        return if (namespace != null) {
            offerRepository.getOffer(namespace, offerId)
        } else {
            offerRepository.getOfferById(offerId)
        }
    }
}