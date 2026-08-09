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
}
