package com.example.bingwahybrid.data.transactions.repository

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.bingwahybrid.data.local.dao.TransactionDao
import com.example.bingwahybrid.data.local.dao.TransactionHistoryDao
import com.example.bingwahybrid.data.local.entity.TransactionEntity
import com.example.bingwahybrid.data.mappers.toDomain
import com.example.bingwahybrid.data.mappers.toEntity
import com.example.bingwahybrid.data.mappers.toHistory
import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.enums.isFailed
import com.example.bingwahybrid.domain.enums.isTerminal
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionHistoryEntry
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.utils.todayRange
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
    private val customerRepository: CustomerRepository,
    private val offerRepository: OfferRepository,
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
                val fetchedTransactions = transactionDao.getTransactions().mapNotNull { entity ->
                    val customer = customerRepository.getCustomerByIdOrNull(entity.customerId)
                        ?: return@mapNotNull null
                    val offer = entity.offerId?.let { offerRepository.getOfferById(it) }
                    entity.toDomain(customer, offer)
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
                val customer = customerRepository.getCustomerById(entity.customerId)
                val offer = entity.offerId?.let { offerRepository.getOfferById(it) }
                entity.toDomain(customer, offer)
            }
        }
    }


    override fun addLiveTransaction(transaction: Transaction) {
        _liveTransactions.update { oldState ->
            LinkedHashMap<UUID, Transaction>(oldState).apply {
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
                val customer = customerRepository.getCustomerById(it.customerId)
                val offer = it.offerId?.let { it1 -> offerRepository.getOfferById(it1) }
                it.toDomain(customer, offer)
            }
        } catch (e: Exception) {
            Log.e(TAG, "getTransactionsByStatus", e)
            throw e
        }
    }

    override suspend fun getTransactionsForCustomer(customer: Customer): List<Transaction> {
        return transactionDao.getTransactionsByCustomerId(customer.id).map {
            val offer = it.offerId?.let { offerId -> offerRepository.getOfferById(offerId) }
            it.toDomain(customer, offer)
        }
    }

    override suspend fun deleteTransactionsForCustomer(customer: Customer) {
        try {
            transactionHistoryDao.deleteHistoryForCustomer(customer.id)
            transactionDao.deleteTransactionsForCustomer(customer.id)
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            throw e
        }
    }

    override suspend fun getTransactionsBetween(startTime: Long, endTime: Long): List<Transaction> {
        return transactionDao.getTransactionsBetween(startTime, endTime).map {
            val customer = customerRepository.getCustomerById(it.customerId)
            val offer = it.offerId?.let { offerId -> offerRepository.getOfferById(offerId) }
            it.toDomain(customer, offer)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun getScheduledTransactionsForTransactionId(transactionId: UUID): Flow<List<Transaction>> {
        return transactionDao.getScheduledTransactionsForTransactionId(transactionId)
            .mapLatest { transactionEntities ->
                coroutineScope {
                    transactionEntities.map { entity ->
                        val customerDeferred =
                            async { customerRepository.getCustomerById(entity.customerId) }
                        val offerDeferred =
                            async { entity.offerId?.let { offerRepository.getOfferById(it) } }

                        entity.toDomain(customerDeferred.await(), offerDeferred.await())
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
                        val customerDeferred =
                            async { customerRepository.getCustomerById(entity.customerId) }
                        val offerDeferred =
                            async { entity.offerId?.let { offerRepository.getOfferById(it) } }

                        entity.toDomain(customerDeferred.await(), offerDeferred.await())
                    }
                }
            }
    }

    override suspend fun getTransactionByMpesaCode(mpesaCode: String): Transaction? {
        val transaction = transactionDao.getTransactionByMpesaCode(mpesaCode) ?: return null
        val customer = customerRepository.getCustomerById(transaction.customerId)
        val offer = transaction.offerId?.let { offerRepository.getOfferById(it) }
        return transaction.toDomain(customer, offer)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTopUpTransactionsForParent(parentTransactionId: UUID): Flow<List<Transaction>> {
        return transactionDao.getTopUpTransactionsForParent(parentTransactionId)
            .mapLatest { entities ->
                entities.mapNotNull { entity ->
                    val customer = customerRepository.getCustomerByIdOrNull(entity.customerId)
                        ?: return@mapNotNull null
                    val offer = entity.offerId?.let { offerRepository.getOfferById(it) }
                    entity.toDomain(customer, offer)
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
            val offer = newOfferId?.let { offerRepository.getOfferById(it) }
            patchLiveTransaction(transactionId) { it.copy(offer = offer) }
            transactionDao.update(entity.copy(offerId = newOfferId))
            syncTransactionsCache(transactionId)
        } catch (e: Exception) {
            Log.e(TAG, "updateTransactionOffer", e)
            throw e
        }
    }

    private suspend fun loadTransactionDomain(transactionId: UUID): Transaction? {
        val entity = transactionDao.getTransactionById(transactionId) ?: return null
        val customer = customerRepository.getCustomerById(entity.customerId)
        val offer = entity.offerId?.let { offerRepository.getOfferById(it) }
        return entity.toDomain(customer, offer)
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
                    put(transactionId, updated)
                }
            }
        }
    }

    override suspend fun swapCustomer(
        originalTransaction: Transaction,
        newCustomer: Customer
    ): Transaction {
        try {
            transactionDao.updateTransactionCustomer(originalTransaction.id, newCustomer.id)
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

    override suspend fun getLastTransactionForCustomer(customer: Customer): Transaction? {
        try {
            val transaction = transactionDao.getLastTransactionForCustomer(customer.id)
            val offer = transaction?.offerId?.let { offerRepository.getOfferById(it) }
            return transaction?.toDomain(customer, offer)
        } catch (e: Exception) {
            Log.e(TAG, "getLastTransactionForCustomer", e)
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
                        val customer = async { customerRepository.getCustomerById(it.customerId) }
                        val offer =
                            async { it.offerId?.let { id -> offerRepository.getOfferById(id) } }
                        it.toDomain(customer.await(), offer.await())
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
                        val customerDeferred =
                            async { customerRepository.getCustomerById(entity.customerId) }
                        val offerDeferred =
                            async { entity.offerId?.let { offerRepository.getOfferById(it) } }

                        entity.toDomain(customerDeferred.await(), offerDeferred.await())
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
                    val customer = async { customerRepository.getCustomerById(entity.customerId) }
                    val offer = async { entity.offerId?.let { offerRepository.getOfferById(it) } }
                    entity.toDomain(customer.await(), offer.await())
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
                val customerDeferred =
                    async { customerRepository.getCustomerById(entity.customerId) }
                val offerDeferred =
                    async { entity.offerId?.let { offerRepository.getOfferById(it) } }
                entity.toDomain(customerDeferred.await(), offerDeferred.await())
            }
        }
    }

    override suspend fun getFirstBingwaTransactionTodayForCustomer(customer: Customer): Transaction? {
        try {
            val startOfDayMillis = todayRange().first
            val entity = transactionDao.getFirstBingwaTransactionTodayForCustomer(
                customer.id,
                startOfDayMillis
            )
                ?: return null

            return coroutineScope {
                val offerDeferred =
                    async { entity.offerId?.let { offerRepository.getOfferById(it) } }
                entity.toDomain(customer, offerDeferred.await())
            }
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun getStrictModeCandidateTransactions(
        customer: Customer,
        sinceMillis: Long,
    ): List<Transaction> {
        return try {
            val entities = transactionDao.getStrictModeCandidateTransactions(
                customerId = customer.id,
                sinceMillis = sinceMillis,
                excludedStatuses = listOf(TransactionStatus.UNMATCHED, TransactionStatus.SUCCESS),
            )

            coroutineScope {
                entities.map { entity ->
                    val customerDeferred =
                        async { customerRepository.getCustomerById(entity.customerId) }
                    val offerDeferred =
                        async { entity.offerId?.let { offerRepository.getOfferById(it) } }
                    entity.toDomain(customerDeferred.await(), offerDeferred.await())
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }
}