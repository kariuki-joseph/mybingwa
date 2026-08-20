package com.onebingwa.app.centrifugo.domain.port.inbound

import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.domain.model.Message
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface CentrifugoPort {
    val connectionState: StateFlow<ConnectionState>
    val statusMessage: StateFlow<String>
    val messages: SharedFlow<Message>

    suspend fun connect()
    fun disconnect()

    /**
     * Proactively refresh the Centrifugo join JWT when it is within [windowMs] of expiry.
     * Uses the app access JWT (via API) to request a new connection token, then applies it
     * to the live client. Distinct from app access-token refresh.
     */
    suspend fun refreshConnectionTokenIfNeeded(windowMs: Long = DEFAULT_TOKEN_REFRESH_WINDOW_MS)

    /**
     * Confirm that a backend command reached this device over the existing
     * Centrifugo connection (`rpc command.ack`).
     */
    suspend fun ackCommand(commandId: String)

    companion object {
        const val DEFAULT_TOKEN_REFRESH_WINDOW_MS = 20L * 60L * 1000L
    }
}
