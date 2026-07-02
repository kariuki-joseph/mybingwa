package com.example.bingwahybrid.data.statistics.repository

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.offers.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.statistics.repository.BalanceRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.transactions.usecases.ObserveTransactionStatusUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.delay

private const val TAG = "BalanceRepositoryImpl"

class BalanceRepositoryImpl @Inject constructor(
    private val applicationScope: CoroutineScope,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val dialUssdUseCase: DialUssdUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
) : BalanceRepository {
    private var airtimeBalanceCheckJob: Job? = null

    private val _airtimeBalance = MutableStateFlow("0.00")
    override fun getAirtimeBalance(): StateFlow<String> = _airtimeBalance.asStateFlow()

    private val _totalTransactedToday = MutableStateFlow("0.00")
    override fun getTotalTransactedToday(): StateFlow<String> = _totalTransactedToday.asStateFlow()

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

        refreshAmountTransactedToday()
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
            refreshAmountTransactedToday()
            val agent = authRepository.getLoggedInAgent()
            val customer = getOrCreateCustomerUseCase(
                agent.phoneNumber,
                "${agent.firstName} ${agent.lastName}"
            )

            val checkBalanceOffer = Offer(
                id = UUID.randomUUID(),
                name = "Balance Check",
                ussdCode = "*144#",
                price = 0,
                type = OfferType.VOICE,
            )

            val transaction = Transaction(
                id = UUID.randomUUID(),
                amount = 0,
                offer = checkBalanceOffer,
                customer = customer,
                type = TransactionType.AIRTIME_BALANCE_CHECK,
            )

            _loadingState.emit(LoadingState.Loading)

            val timeoutJob = applicationScope.launch {
                delay(30000) // 30 seconds
                airtimeBalanceCheckJob?.cancel()
                if (!result.isCompleted) result.completeExceptionally(Exception("Timeout"))
                _loadingState.emit(LoadingState.Idle)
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
                        _loadingState.emit(LoadingState.Success(balance ?: ""))
                    } else {
                        Log.e(TAG, "Balance check failed: $message")
                        _loadingState.emit(LoadingState.Failure(message))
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
            _loadingState.emit(LoadingState.Idle)
            if (!result.isCompleted) result.completeExceptionally(e)
            throw e
        } finally {
            if (refreshMutex.isLocked) {
                refreshMutex.unlock()
            }
            unlockJob.cancel()
        }
    }

    override suspend fun incrementTransactedToday(amount: Double) {
        applicationScope.launch {
            val currentTransacted =
                settingsRepository.getSetting(AppSetting.STATS_TRANSACTED_AMOUNT).toDoubleOrNull()
                    ?: 0.0
            val newAmount = currentTransacted + amount
            settingsRepository.saveSetting(AppSetting.STATS_TRANSACTED_AMOUNT, newAmount.toString())

            _totalTransactedToday.value = newAmount.toString()
        }
    }

    private fun extractAirtimeBalance(message: String): String? {
        val regex = Regex("""Airtime Bal:\s*([0-9]+\.?[0-9]*)KSH""")
        val matchResult = regex.find(message)
        val airtimeBalance = matchResult?.groups?.get(1)?.value
        return airtimeBalance
    }

    private fun refreshAmountTransactedToday() {
        applicationScope.launch {
            val savedAmount =
                settingsRepository.getSetting(AppSetting.STATS_TRANSACTED_AMOUNT).toDoubleOrNull()
                    ?: 0.00
            _totalTransactedToday.value = savedAmount.toString()
        }
    }
}