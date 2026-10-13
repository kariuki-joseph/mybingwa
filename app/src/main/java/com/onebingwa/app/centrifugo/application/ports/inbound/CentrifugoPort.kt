package com.onebingwa.app.centrifugo.application.ports.inbound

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
     * Confirm delivery of a backend device command over Centrifugo RPC (`command.ack`).
     * Primary ack path; HTTP worker ack is the fallback when RPC fails.
     */
    suspend fun ackCommand(commandId: String)

    /**
     * Confirm a declarative device event. Body is `{ "id": "<uuid>" }`
     * on the existing Centrifugo ack RPC. Imperative commands still ack with `command_id`.
     */
    suspend fun ackEvent(eventId: String)

    companion object {
        const val DEFAULT_TOKEN_REFRESH_WINDOW_MS = 20L * 60L * 1000L
    }
}
