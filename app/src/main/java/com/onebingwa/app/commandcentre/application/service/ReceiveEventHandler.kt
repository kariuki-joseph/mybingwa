package com.onebingwa.app.commandcentre.application.service

import android.util.Log
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveEvent
import com.onebingwa.app.commandcentre.application.ports.outbound.EventAckPort
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedEventHandler
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import com.onebingwa.app.commandcentre.domain.model.EventId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReceiveEvent"
private const val MAX_APPLIED_EVENT_IDS = 512

@Singleton
class ReceiveEventHandler @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedEventHandler>,
    private val ackPort: EventAckPort,
) : ReceiveEvent {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }
    private val appliedMutex = Mutex()
    private val appliedOrder = ArrayDeque<String>()
    private val appliedIds = HashSet<String>()

    override suspend fun execute(event: DeviceEvent) {
        if (!claimId(event.id.value)) {
            Log.d(TAG, "Skipping duplicate id=${event.id}")
            ackSafely(event.id)
            return
        }

        val handler = orderedHandlers.firstOrNull { it.matches(event) }
        if (handler == null) {
            Log.w(TAG, "No handler for type=${event.type}")
            return
        }

        try {
            handler.handle(event)
            ackSafely(event.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply type=${event.type} id=${event.id}", e)
        }
    }

    private suspend fun claimId(id: String): Boolean {
        if (id.isBlank()) return true
        return appliedMutex.withLock {
            if (!appliedIds.add(id)) return@withLock false
            appliedOrder.addLast(id)
            while (appliedOrder.size > MAX_APPLIED_EVENT_IDS) {
                appliedIds.remove(appliedOrder.removeFirst())
            }
            true
        }
    }

    private suspend fun ackSafely(id: EventId) {
        if (id.value.isBlank()) {
            Log.d(TAG, "Skipping ack; id missing")
            return
        }
        try {
            ackPort.ack(id)
            Log.d(TAG, "Acked id=$id")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to ack id=$id", e)
        }
    }
}
