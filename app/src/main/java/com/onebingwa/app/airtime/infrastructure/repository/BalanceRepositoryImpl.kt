package com.onebingwa.app.airtime.infrastructure.repository

import android.util.Log
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.LoadingState
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.util.UUID
import javax.inject.Inject

private const val TAG = "BalanceRepositoryImpl"

class BalanceRepositoryImpl @Inject constructor(
    private val applicationScope: CoroutineScope,
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
) : BalanceRepository {
    private var airtimeBalanceCheckJob: Job? = null

    private val _airtimeBalance = MutableStateFlow("0.00")
    override fun getAirtimeBalance(): StateFlow<String> = _airtimeBalance.asStateFlow()

    private val _loadingState = MutableSharedFlow<LoadingState>(replay = 0)
    override val loadingState: Flow<LoadingState> = _loadingState

    private val refreshMutex = Mutex()

    override suspend fun parseAndUpdateAirtimeBalance(balanceText: String) {
        val balance = extractAirtimeBalance(balanceText)

        balance?.let { bal ->
            settingsRepository.saveSetting(AppSetting.STATS_AIRTIME_BALANCE, bal)
            _airtimeBalance.value = bal
        }
    }

    init {
        applicationScope.launch {
            val savedBalance = settingsRepository.getSetting(AppSetting.STATS_AIRTIME_BALANCE)
            _airtimeBalance.value = savedBalance
        }
    }

    override suspend fun refreshAirtimeBalance(): String {
        // Try to acquire the mutex without suspending; if locked, return/throw
        val acquired = refreshMutex.tryLock()
        if (!acquired) {
            throw Exception("Airtime balance refresh is already in progress")
        }
        // Launch a timeout to unlock the mutex after 5 seconds
        val unlockJob = applicationScope.launch {
            delay(5000L)
            if (refreshMutex.isLocked) {
                refreshMutex.unlock()
                Log.w(TAG, "refreshMutex unlocked by timeout")
            }
        }

        val result = CompletableDeferred<String>()
        try {
            val checkBalanceOffer = Offer.create(
                id = UUID.randomUUID(),
                ussdCode = "*144#",
                code = "bal",
                autoRetry = false,
                numberOfRetries = 0,
            )

            val transaction = obtainBalanceCheckTransaction(checkBalanceOffer)

            _loadingState.tryEmit(LoadingState.Loading)

            val timeoutJob = applicationScope.launch {
                delay(30000) // 30 seconds
                airtimeBalanceCheckJob?.cancel()
                if (!result.isCompleted) result.completeExceptionally(Exception("Timeout"))
                _loadingState.tryEmit(LoadingState.Idle)
            }

            airtimeBalanceCheckJob = observeTransactionStatusUseCase(transaction.id)
                .onEach { (success, message) ->
                    timeoutJob.cancel()
                    if (success) {
                        val balance = extractAirtimeBalance(message)
                        balance?.let { bal ->
                            settingsRepository.saveSetting(AppSetting.STATS_AIRTIME_BALANCE, bal)
                            _airtimeBalance.value = bal
                            if (!result.isCompleted) result.complete(bal)
                        } ?: run {
                            if (!result.isCompleted) result.completeExceptionally(Exception("No balance found"))
                        }
                        _loadingState.tryEmit(LoadingState.Success(balance ?: ""))
                    } else {
                        Log.e(TAG, "Balance check failed: $message")
                        _loadingState.tryEmit(LoadingState.Failure(message))
                        if (!result.isCompleted) {
                            result.completeExceptionally(Exception("Failed to fetch balance: $message"))
                        }
                    }
                    airtimeBalanceCheckJob?.cancel()
                }.launchIn(applicationScope)

            Log.d(TAG, "Starting balance check USSD for transaction ${transaction.id}")
            dialUssdUseCase(transaction)
            val balance = result.await()
            Log.d(TAG, "Balance check completed: $balance")
            return balance
        } catch (e: Exception) {
            Log.e(TAG, "Balance refresh failed", e)
            _loadingState.tryEmit(LoadingState.Idle)
            if (!result.isCompleted) result.completeExceptionally(e)
            throw e
        } finally {
            if (refreshMutex.isLocked) {
                refreshMutex.unlock()
            }
            unlockJob.cancel()
        }
    }

    /**
     * One reusable AIRTIME_BALANCE_CHECK row for this device:
     * create once via [Transaction.create], then reconstitute + reset for later refreshes.
     */
    private suspend fun obtainBalanceCheckTransaction(offer: Offer): Transaction {
        val existing = transactionRepository
            .getTransactionsByStatusWithinDays(TransactionStatus.SCHEDULED, days = 365)
            .firstOrNull { it.type == TransactionType.AIRTIME_BALANCE_CHECK }
            ?: transactionRepository
                .getTransactionsByStatusWithinDays(TransactionStatus.SUCCESS, days = 365)
                .firstOrNull { it.type == TransactionType.AIRTIME_BALANCE_CHECK }
            ?: transactionRepository
                .getTransactionsByStatusWithinDays(TransactionStatus.FAILED, days = 365)
                .firstOrNull { it.type == TransactionType.AIRTIME_BALANCE_CHECK }

        if (existing == null) {
            val created = Transaction.create(
                namespace = "airtime",
                offer = offer,
                type = TransactionType.AIRTIME_BALANCE_CHECK,
            )
            createTransactionUseCase(created)
            return created
        }

        ongoingTransactionsRepository.remove(existing.id)
        val refreshed = existing.copy(
            status = TransactionStatus.SCHEDULED,
            offer = offer,
            responseMessage = "",
            internalRetries = 0,
            externalRetries = 0,
            time = System.currentTimeMillis(),
        )
        updateTransactionUseCase(refreshed, persistResponse = false)
        return refreshed
    }

    private fun extractAirtimeBalance(message: String): String? {
        val regex = Regex("""Airtime Bal:\s*([0-9]+\.?[0-9]*)KSH""")
        val matchResult = regex.find(message)
        return matchResult?.groups?.get(1)?.value
    }
}
