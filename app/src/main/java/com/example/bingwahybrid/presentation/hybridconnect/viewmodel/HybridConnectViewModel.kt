package com.example.bingwahybrid.presentation.hybridconnect.viewmodel

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SocketEvent
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.repository.HybridConnectRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.infrastructure.socket.services.SocketForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "HybridConnectViewModel"

@HiltViewModel
class HybridConnectViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val socketService: SocketService,
    private val settingsRepository: SettingsRepository,
    private val hybridConnectRepository: HybridConnectRepository,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val connectionManager: ConnectionManager,
    private val hybridConnectWebSocketClient: HybridConnectWebSocketClient
) : ViewModel() {
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _connectId = MutableStateFlow<String?>(null)
    val connectId: StateFlow<String?> = _connectId.asStateFlow()

    val isOnline: StateFlow<Boolean> = socketService.isConnected

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _connectionStatusProgress = MutableStateFlow(false)
    val connectionStatusProgress: StateFlow<Boolean> = _connectionStatusProgress.asStateFlow()

    val linkedDevices: StateFlow<List<LinkedDevice>> = linkedDevicesRepository.getAllLinkedDevices()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    val deviceConnectionStates: StateFlow<Map<String, ConnectionState>> = connectionManager.connectionStates

    init {
        socketConnectionStatusListeners()
        fetchConnectId()
    }

    private fun socketConnectionStatusListeners() {
        socketService.on(SocketEvent.EVENT_CONNECT_ERROR.name) { message ->
            Log.d(TAG, "Error connecting to socket: ${message[0]}")
            _connectionStatusProgress.value = false
            _errorMessage.value = message[0].toString()
        }

        viewModelScope.launch {
            socketService.isConnected.collect {
                _connectionStatusProgress.value = false
            }
        }
    }

    private fun fetchConnectId() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                if (connectId.isNotEmpty()) {
                    _connectId.value = connectId
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun generateConnectId() {
        viewModelScope.launch {
            try {
                _isGenerating.value = true
                val connectId = hybridConnectRepository.generateConnectId()
                _connectId.value = connectId
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun toggleConnectionStatus(isConnected: Boolean) {
        viewModelScope.launch {
            try {
                _connectionStatusProgress.value = true
                val action = if (isConnected) {
                    SocketForegroundService.ACTION_DISCONNECT
                } else {
                    SocketForegroundService.ACTION_CONNECT
                }
                val intent = Intent(context, SocketForegroundService::class.java).apply {
                    this.action = action
                }

                ContextCompat.startForegroundService(context, intent)
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
        }
    }


    fun resetErrorMessage() {
        _errorMessage.value = null
    }

    fun resetSuccessMessage() {
        _successMessage.value = null
    }

    fun deleteLinkedDevice(deviceId: String) {
        viewModelScope.launch {
            try {
                hybridConnectWebSocketClient.unlinkServer(deviceId)
                linkedDevicesRepository.deleteLinkedDevice(deviceId)
                _successMessage.value = "Linked device removed successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to remove linked device: ${e.message}"
            }
        }
    }

}