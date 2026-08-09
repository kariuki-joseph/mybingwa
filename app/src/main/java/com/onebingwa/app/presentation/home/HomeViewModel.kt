package com.onebingwa.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.application.auth.AuthFacade
import com.onebingwa.app.application.home.HomeFacade
import com.onebingwa.app.domain.auth.models.Agent
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.infrastructure.UserFacingErrors
import com.onebingwa.app.domain.enums.AppState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeFacade: HomeFacade,
    private val authFacade: AuthFacade,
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

    val centrifugoStatus: StateFlow<String> = homeFacade.centrifugoStatusMessage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Not connected")

    private val _isRefreshingBalance = MutableStateFlow(false)
    val isRefreshingBalance: StateFlow<Boolean> = _isRefreshingBalance.asStateFlow()

    private val _isTogglingApp = MutableStateFlow(false)
    val isTogglingApp: StateFlow<Boolean> = _isTogglingApp.asStateFlow()

    private val _isTogglingCentrifugo = MutableStateFlow(false)
    val isTogglingCentrifugo: StateFlow<Boolean> = _isTogglingCentrifugo.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authFacade.getLoggedInAgent()
            } catch (_: Exception) {
            }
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

    fun toggleCentrifugo() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isTogglingCentrifugo.value = true
                if (centrifugoState.value == ConnectionState.CONNECTED ||
                    centrifugoState.value == ConnectionState.CONNECTING
                ) {
                    homeFacade.disconnectCentrifugo()
                } else {
                    homeFacade.connectCentrifugo()
                }
            } catch (e: Exception) {
                _message.value = UserFacingErrors.of(
                    e.message,
                    "Realtime connection failed. Please try again.",
                )
            } finally {
                _isTogglingCentrifugo.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
