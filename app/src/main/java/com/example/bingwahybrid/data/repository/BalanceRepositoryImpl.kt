package com.example.bingwahybrid.data.repository

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.LoadingState
import com.example.bingwahybrid.domain.enums.OfferType
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.usecase.DialUssdUseCase
import com.example.bingwahybrid.domain.usecase.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.usecase.ObserveTransactionStatusUseCase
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

    private val _loadingState = MutableStateFlow<LoadingState>(LoadingState.Idle)
    override fun getLoadingState(): StateFlow<LoadingState> = _loadingState.asStateFlow()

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

    override suspend fun refreshAirtimeBalance() {
        try {
            this.refreshAmountTransactedToday()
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

            _loadingState.value = LoadingState.Loading
            
            // Create a timeout job that will reset the state after 30 seconds
            val timeoutJob = applicationScope.launch {
                kotlinx.coroutines.delay(30000) // 30 seconds
                airtimeBalanceCheckJob?.cancel()
                _loadingState.value = LoadingState.Idle
            }

            airtimeBalanceCheckJob = observeTransactionStatusUseCase(transaction.id)
                .onEach { (success, message) ->
                    timeoutJob.cancel()
                    
                    if (success) {
                        val balance = extractAirtimeBalance(message)

                        balance?.let { bal ->
                            settingsRepository.saveSetting(AppSetting.STATS_AIRTIME_BALANCE, bal)
                            _airtimeBalance.value = bal
                        }

                        _loadingState.value = LoadingState.Success(balance ?: "")
                    } else {
                        Log.d(TAG, "BalanceFail: $message")
                        _loadingState.value = LoadingState.Failure("Failed to fetch balance")
                    }

                    airtimeBalanceCheckJob?.cancel()
                }.launchIn(applicationScope)

            dialUssdUseCase(transaction)
        } catch (e: Exception) {
            Log.e(TAG, "refreshAirtimeBalance", e)
            _loadingState.value = LoadingState.Idle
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