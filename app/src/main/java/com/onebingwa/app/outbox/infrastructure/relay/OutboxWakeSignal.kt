package com.onebingwa.app.outbox.infrastructure.relay

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OutboxWakeSignal @Inject constructor() {
    private val wake = Channel<Unit>(Channel.CONFLATED)

    fun wake() {
        wake.trySend(Unit)
    }

    suspend fun awaitWakeOrTimeout(timeoutMs: Long) {
        withTimeoutOrNull(timeoutMs) { wake.receive() }
    }
}
