package com.onebingwa.app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onebingwa.app.application.auth.AuthFacade
import com.onebingwa.app.application.home.HomeFacade
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.domain.auth.models.Agent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val homeFacade: HomeFacade,
    private val authFacade: AuthFacade,
) : ViewModel() {
    val agent: StateFlow<Agent?> = homeFacade.agent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val isOnline: StateFlow<Boolean> = homeFacade.centrifugoConnectionState
        .map { it == ConnectionState.CONNECTED }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authFacade.getLoggedInAgent()
            } catch (_: Exception) {
            }
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoggingOut.value = true
                homeFacade.logout()
                _loggedOut.value = true
            } catch (e: Exception) {
                _message.value = e.message ?: "Logout failed"
            } finally {
                _isLoggingOut.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
