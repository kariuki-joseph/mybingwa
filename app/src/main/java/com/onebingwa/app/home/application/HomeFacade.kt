package com.onebingwa.app.home.application

import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.airtime.domain.repository.BalanceRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.RetryTransactionUseCase
import com.onebingwa.app.successpatterns.domain.port.inbound.SuccessPatternsPort
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Application-layer entry point for homepage operations.
 * Realtime uses Centrifugo with group-scan (worker) credentials.
 */
@Singleton
class HomeFacade @Inject constructor(
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
    private val accessibilityRepository: AccessibilityRepository,
    private val transactionRepository: TransactionRepository,
    private val balanceRepository: BalanceRepository,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val centrifugoPort: CentrifugoPort,
    private val successPatternsPort: SuccessPatternsPort,
    private val workerCredentials: WorkerCredentialPort,
) {
    val appState: StateFlow<AppState> = appControl.appState
    val processingMode: StateFlow<ProcessingMode> = settingsRepository.processingMode
    val isAccessibilityServiceEnabled: StateFlow<Boolean> =
        accessibilityRepository.isAccessibilityServiceEnabled
    val liveTransactions: StateFlow<Map<UUID, Transaction>> = transactionRepository.liveTransactions
    val centrifugoConnectionState: StateFlow<ConnectionState> =
        centrifugoPort.connectionState

    suspend fun startApp() {
        appControl.startApp()
    }

    suspend fun pauseApp() {
        appControl.pauseApp()
    }

    suspend fun resumeApp() {
        appControl.resumeApp()
    }

    suspend fun stopApp() {
        appControl.stopApp()
    }

    suspend fun refreshAirtimeBalance(): String {
        return balanceRepository.refreshAirtimeBalance()
    }

    suspend fun connectCentrifugo() {
        if (!workerCredentials.hasCredential()) {
            throw Exception("Scan a group QR to join this device")
        }
        centrifugoPort.connect()
        runCatching { successPatternsPort.sync() }
    }

    fun disconnectCentrifugo() {
        centrifugoPort.disconnect()
    }

    suspend fun retryTransaction(transaction: Transaction) {
        retryTransactionUseCase(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        deleteTransactionUseCase(transaction.id)
    }

    suspend fun refreshAccessibilityStatus() {
        accessibilityRepository.requestAccessibilityStatus()
    }
}
