package com.example.bingwahybrid.domain.devices

import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionManager @Inject constructor() {
    private val _connectionStates = MutableStateFlow<Map<String, ConnectionState>>(emptyMap())
    val connectionStates: StateFlow<Map<String, ConnectionState>> = _connectionStates.asStateFlow()

    private val _qrConnectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val qrConnectionState: StateFlow<ConnectionState> = _qrConnectionState.asStateFlow()

    fun updateConnectionState(key: String, state: ConnectionState) {
        val currentStates = _connectionStates.value.toMutableMap()
        currentStates[key] = state
        _connectionStates.value = currentStates
    }

    fun removeConnectionState(key: String) {
        val currentStates = _connectionStates.value.toMutableMap()
        currentStates.remove(key)
        _connectionStates.value = currentStates
    }

    fun getConnectionState(key: String): ConnectionState {
        return _connectionStates.value[key] ?: ConnectionState.Disconnected
    }

    fun migrateKey(oldKey: String, newKey: String) {
        val currentStates = _connectionStates.value.toMutableMap()
        val state = currentStates[oldKey]
        if (state != null) {
            currentStates[newKey] = state
            currentStates.remove(oldKey)
            _connectionStates.value = currentStates
        }
    }

    fun clearAll() {
        _connectionStates.value = emptyMap()
        _qrConnectionState.value = ConnectionState.Disconnected
    }

    fun updateQrConnectionState(state: ConnectionState) {
        _qrConnectionState.value = state
    }
}
