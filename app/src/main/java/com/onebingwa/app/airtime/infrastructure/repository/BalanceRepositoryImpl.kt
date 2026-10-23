package com.onebingwa.app.airtime.infrastructure.repository

import android.util.Log
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.model.OfferSettings
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.ObserveTransactionStatusUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.util.UUID
import javax.inject.Inject

private const val TAG = "BalanceRepositoryImpl"
private const val BALANCE_CHECK_TIMEOUT_MS = 40_000L

class BalanceRepositoryImpl @Inject constructor(
    private val applicationScope: CoroutineScope,
    private val settingsRepository: SettingsRepository,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val observeTransactionStatusUseCase: ObserveTransactionStatusUseCase,
) : BalanceRepository {
    private var airtimeBalanceCheckJob: Job? = null

    @Volatile
    private var airtimeBalance: String = "0.00"

    private val refreshMutex = Mutex()

    override fun getAirtimeBalance(): String = airtimeBalance

    override suspend fun updateFromMessage(balanceText: String) {
        val balance = extractAirtimeBalance(balanceText) ?: return
        settingsRepository.saveSetting(AppSetting.STATS_AIRTIME_BALANCE, balance)
        airtimeBalance = balance
    }

    init {
        applicationScope.launch {
            airtimeBalance = settingsRepository.getSetting(AppSetting.STATS_AIRTIME_BALANCE)
        }
    }

    override suspend fun refreshAirtimeBalance() {
        if (!refreshMutex.tryLock()) {
            throw Exception("Airtime balance refresh is already in progress")
        }

        val result = CompletableDeferred<Unit>()
        try {
            val checkBalanceOffer = Offer.create(
                id = UUID.randomUUID(),
                namespace = "system",
                ussdCode = "*144#",
                code = "bal",
                settings = OfferSettings.EMPTY,
            )

            val transaction = Transaction.create(
                namespace = "system",
                offer = checkBalanceOffer,
                type = TransactionType.AIRTIME_BALANCE_CHECK,
            )
            createTransactionUseCase(transaction)

            val timeoutJob = applicationScope.launch {
                delay(BALANCE_CHECK_TIMEOUT_MS)
                airtimeBalanceCheckJob?.cancel()
                if (!result.isCompleted) {
                    result.completeExceptionally(Exception("Timeout waiting for airtime balance response"))
                }
            }

            airtimeBalanceCheckJob = observeTransactionStatusUseCase(transaction.id)
                .onEach { (_, message) ->
                    timeoutJob.cancel()
                    val balance = extractAirtimeBalance(message)
                    if (balance != null) {
                        settingsRepository.saveSetting(AppSetting.STATS_AIRTIME_BALANCE, balance)
                        airtimeBalance = balance
                        if (!result.isCompleted) result.complete(Unit)
                    } else if (!result.isCompleted) {
                        result.completeExceptionally(
                            Exception("No balance found in response: $message"),
                        )
                    }
                    airtimeBalanceCheckJob?.cancel()
                }.launchIn(applicationScope)

            Log.d(TAG, "Starting balance check USSD for transaction ${transaction.id}")
            dialUssdUseCase(transaction)
            result.await()
            Log.d(TAG, "Balance check completed: $airtimeBalance")
        } catch (e: Exception) {
            Log.e(TAG, "Balance refresh failed", e)
            if (!result.isCompleted) result.completeExceptionally(e)
            throw e
        } finally {
            airtimeBalanceCheckJob?.cancel()
            airtimeBalanceCheckJob = null
            if (refreshMutex.isLocked) {
                refreshMutex.unlock()
            }
        }
    }

    private fun extractAirtimeBalance(message: String): String? {
        val regex = Regex("""Airtime Bal:\s*([0-9]+\.?[0-9]*)KSH""", RegexOption.IGNORE_CASE)
        return regex.find(message)?.groups?.get(1)?.value
    }
}
