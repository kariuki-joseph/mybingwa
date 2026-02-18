package com.example.bingwahybrid.domain.hybridconnect.enums

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
    object Reconnecting : ConnectionState()
    data class FatalError(val message: String) : ConnectionState()
}