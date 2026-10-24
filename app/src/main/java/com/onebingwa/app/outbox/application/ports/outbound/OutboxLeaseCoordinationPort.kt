package com.onebingwa.app.outbox.application.ports.outbound

interface OutboxLeaseCoordinationPort {
    fun activeCommandId(): String?

    suspend fun renewIfHolding(commandId: String)

    fun clearIfHolding(commandId: String)

    suspend fun abandon(commandId: String)
}
