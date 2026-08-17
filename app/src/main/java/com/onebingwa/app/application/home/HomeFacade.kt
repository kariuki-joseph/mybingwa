package com.onebingwa.app.application.home

import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.domain.auth.usecase.LogoutUserUseCase
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.SubscriptionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.socket.SocketService
import com.onebingwa.app.domain.statistics.repository.BalanceRepository
import com.onebingwa.app.domain.subscriptions.repository.SubscriptionRepository
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.transactions.usecases.DeleteTransactionUseCase
import com.onebingwa.app.domain.transactions.usecases.RetryTransactionUseCase
import com.onebingwa.app.successpatterns.domain.port.inbound.SuccessPatternsPort
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Application-layer entry point for homepage operations.
 * Exposes the same core state/actions the former Home screen relied on,
 * for non-UI adapters (e.g. WebSocket).
 */
@Singleton
class HomeFacade @Inject constructor(
    private val authRepository: AuthRepository,
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
    private val socketService: SocketService,
    private val transactionRepository: TransactionRepository,
    private val balanceRepository: BalanceRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val logoutUserUseCase: LogoutUserUseCase,
    private val retryTransactionUseCase: RetryTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val centrifugoPort: CentrifugoPort,
    private val successPatternsPort: SuccessPatternsPort,
) {
    val agent: StateFlow<Agent?> = authRepository.agent
    val appState: StateFlow<AppState> = appControl.appState
    val processingMode: StateFlow<ProcessingMode> = settingsRepository.processingMode
    val isConnected: StateFlow<Boolean> = socketService.isConnected
    val liveTransactions: StateFlow<Map<UUID, Transaction>> = transactionRepository.liveTransactions
    val airtimeBalance: StateFlow<String> = balanceRepository.getAirtimeBalance()
    val totalTransactedToday: StateFlow<String> = balanceRepository.getTotalTransactedToday()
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

    suspend fun logout() {
        logoutUserUseCase()
    }

    suspend fun connectCentrifugo() {
        centrifugoPort.connect()
        runCatching { successPatternsPort.sync() }
    }

    suspend fun retryTransaction(transaction: Transaction) {
        retryTransactionUseCase(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        deleteTransactionUseCase(transaction.id)
    }

    suspend fun getActiveSubscriptionTypes(): List<SubscriptionType> {
        return subscriptionRepository.getActiveSubscriptions().map { it.type }
    }
}
