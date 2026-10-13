package com.onebingwa.app.home.application

import android.content.Context
import com.onebingwa.app.applifecycle.domain.interfaces.AppControl
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.application.ports.inbound.CentrifugoPort
import com.onebingwa.app.kubelet.infrastructure.KubeletService
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.settings.domain.repository.AccessibilityRepository
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.airtime.domain.AirtimeWallet
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.RetryTransactionUseCase
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import dagger.hilt.android.qualifiers.ApplicationContext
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
    @param:ApplicationContext private val context: Context,
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
    private val accessibilityRepository: AccessibilityRepository,
    private val transactionRepository: TransactionRepository,
    private val airtimeWallet: AirtimeWallet,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val centrifugoPort: CentrifugoPort,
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

    suspend fun refreshAirtimeBalance(): String = airtimeWallet.query().formatted()

    suspend fun connectCentrifugo() {
        if (!workerCredentials.hasWorkerCredential()) {
            throw Exception("Scan a group QR to join this device")
        }
        KubeletService.start(context)
    }

    fun disconnectCentrifugo() {
        KubeletService.stop(context)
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
