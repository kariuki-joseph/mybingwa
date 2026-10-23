package com.onebingwa.app.home.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.home.application.HomeFacade
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.home.domain.HomeDialingJob
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeFacade: HomeFacade,
    private val devicesPort: DevicesPort,
    private val workerCredentials: WorkerCredentialPort,
    private val activeJobLease: ActiveJobLeasePort,
) : ViewModel() {
    val currentDevice: StateFlow<Device?> = devicesPort.observeCurrentDevice().stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        devicesPort.getCachedCurrentDevice(),
    )

    val requiresSmsSend: StateFlow<Boolean> = workerCredentials.observeMemberships()
        .map { it.requiresSmsSend() }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            workerCredentials.memberships().requiresSmsSend()
        )

    val requiresRunUssd: StateFlow<Boolean> = workerCredentials.observeMemberships()
        .map { it.requiresUssdDial() }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            workerCredentials.memberships().requiresUssdDial()
        )

    val appState: StateFlow<AppState> = homeFacade.appState

    val centrifugoState: StateFlow<ConnectionState> = homeFacade.centrifugoConnectionState.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ConnectionState.DISCONNECTED,
    )

    val isAccessibilityEnabled: StateFlow<Boolean> =
        homeFacade.isAccessibilityServiceEnabled.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            false
        )

    /**
     * Server-assigned jobs only (skip local `system` work such as airtime balance checks).
     * Home UI may show [HomeDialingJob.commandId] — never offer/USSD/customer fields.
     */
    val liveTransactions: StateFlow<List<HomeDialingJob>> =
        homeFacade.liveTransactions
            .map { map ->
                map.values
                    .asSequence()
                    .filter { it.namespace != SYSTEM_NAMESPACE }
                    .mapNotNull { txn -> toDialingJob(txn) }
                    .toList()
                    .asReversed()
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isTogglingApp = MutableStateFlow(false)
    val isTogglingApp: StateFlow<Boolean> = _isTogglingApp.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isRetrying = MutableStateFlow(false)
    val isRetrying: StateFlow<Boolean> = _isRetrying.asStateFlow()

    init {
        refreshAccessibilityStatus()
        viewModelScope.launch(Dispatchers.IO) {
            devicesPort.observeCurrentDevice().map { it?.slug }
                .distinctUntilChanged().collect { slug ->
                    if (slug == null) return@collect
                    try {
                        homeFacade.connectCentrifugo()
                    } catch (_: Exception) {
                    }
                }
        }
    }

    fun startApp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isTogglingApp.value = true
                homeFacade.startApp()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to start"
            } finally {
                _isTogglingApp.value = false
            }
        }
    }

    fun pauseApp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isTogglingApp.value = true
                homeFacade.pauseApp()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to pause"
            } finally {
                _isTogglingApp.value = false
            }
        }
    }

    fun resumeApp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isTogglingApp.value = true
                homeFacade.resumeApp()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to resume"
            } finally {
                _isTogglingApp.value = false
            }
        }
    }

    fun stopApp() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isTogglingApp.value = true
                homeFacade.stopApp()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to stop"
            } finally {
                _isTogglingApp.value = false
            }
        }
    }

    fun retryTransaction(transactionId: UUID) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isRetrying.value = true
                val transaction = homeFacade.liveTransactions.value[transactionId]
                    ?: throw Exception("Transaction is no longer available")
                homeFacade.retryTransaction(transaction)
                _message.value = "Retry started"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to retry transaction"
            } finally {
                _isRetrying.value = false
            }
        }
    }

    fun refreshAccessibilityStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            homeFacade.refreshAccessibilityStatus()
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun toDialingJob(transaction: Transaction): HomeDialingJob? {
        val commandId = activeJobLease.leaseFor(transaction.id)?.commandId?.trim().orEmpty()
        if (commandId.isEmpty()) return null
        return HomeDialingJob(
            transactionId = transaction.id,
            commandId = commandId,
            status = transaction.status,
            time = transaction.time,
        )
    }

    companion object {
        private const val SYSTEM_NAMESPACE = "system"
    }
}