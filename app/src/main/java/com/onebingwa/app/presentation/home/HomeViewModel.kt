package com.onebingwa.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.application.auth.AuthFacade
import com.onebingwa.app.application.home.HomeFacade
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.model.Transaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeFacade: HomeFacade,
    private val authFacade: AuthFacade,
    private val devicesPort: DevicesPort,
) : ViewModel() {
    val agent: StateFlow<Agent?> = homeFacade.agent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val appState: StateFlow<AppState> = homeFacade.appState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppState.STATE_STOPPED)

    val airtimeBalance: StateFlow<String> = homeFacade.airtimeBalance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "—")

    val centrifugoState: StateFlow<ConnectionState> = homeFacade.centrifugoConnectionState
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ConnectionState.DISCONNECTED,
        )

    val liveTransactions: StateFlow<List<Transaction>> = homeFacade.liveTransactions
        .map { map -> map.values.toList().asReversed() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _isRefreshingBalance = MutableStateFlow(false)
    val isRefreshingBalance: StateFlow<Boolean> = _isRefreshingBalance.asStateFlow()

    private val _isTogglingApp = MutableStateFlow(false)
    val isTogglingApp: StateFlow<Boolean> = _isTogglingApp.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isRetrying = MutableStateFlow(false)
    val isRetrying: StateFlow<Boolean> = _isRetrying.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authFacade.getLoggedInAgent()
            } catch (_: Exception) {
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            homeFacade.agent
                .map { it?.id }
                .distinctUntilChanged()
                .filterNotNull()
                .collect {
                    try {
                        homeFacade.connectCentrifugo()
                    } catch (_: Exception) {
                    }
                }
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching { devicesPort.getOrClaimCurrentDevice() }
        }
    }

    fun refreshBalance() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isRefreshingBalance.value = true
                homeFacade.refreshAirtimeBalance()
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to refresh balance"
            } finally {
                _isRefreshingBalance.value = false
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

    fun retryTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isRetrying.value = true
                homeFacade.retryTransaction(transaction)
                _message.value = "Retry started"
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to retry transaction"
            } finally {
                _isRetrying.value = false
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isDeleting.value = true
                homeFacade.deleteTransaction(transaction)
            } catch (e: Exception) {
                _message.value = e.message ?: "Failed to delete transaction"
            } finally {
                _isDeleting.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
