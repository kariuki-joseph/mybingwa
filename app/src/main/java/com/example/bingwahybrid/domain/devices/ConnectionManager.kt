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
    fun updateConnectionState(deviceId: String, state: ConnectionState) {
        val currentStates = _connectionStates.value.toMutableMap()
        currentStates[deviceId] = state
        _connectionStates.value = currentStates
    }

    fun removeConnectionState(deviceId: String) {
        val currentStates = _connectionStates.value.toMutableMap()
        currentStates.remove(deviceId)
        _connectionStates.value = currentStates
    }
}