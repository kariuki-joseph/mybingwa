package com.onebingwa.app.outbox.infrastructure.relay

import android.util.Log
import com.google.gson.Gson
import com.onebingwa.app.outbox.application.ports.outbound.OutboxDeliveryPort
import com.onebingwa.app.outbox.application.ports.outbound.OutboxLeaseCoordinationPort
import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.domain.StaleCommandLeaseException
import com.onebingwa.app.outbox.infrastructure.dto.OutboxPayload
import com.onebingwa.app.outbox.infrastructure.entity.OutboxEventEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "OutboxRelay"
private const val IDLE_POLL_MS = 2_000L
private const val BATCH_LIMIT = 32
private const val PRUNE_AFTER_MS = 24L * 60L * 60L * 1000L

@Singleton
class OutboxRelayController @Inject constructor(
    private val outbox: OutboxPort,
    private val delivery: OutboxDeliveryPort,
    private val gson: Gson,
    private val leaseCoordination: OutboxLeaseCoordinationPort,
    private val lateReporter: OutboxLateReporter,
    private val wakeSignal: OutboxWakeSignal,
) {
    fun wake() {
        wakeSignal.wake()
    }

    fun start(scope: CoroutineScope): Job = scope.launch {
        Log.i(TAG, "Outbox relay started; resume pending with renew first")
        for (commandId in outbox.commandsWithPending()) {
            try {
                leaseCoordination.renewIfHolding(commandId)
            } catch (e: StaleCommandLeaseException) {
                outbox.rejectAllPending(commandId, e.message)
                lateReporter.reportRejected(commandId)
                leaseCoordination.abandon(commandId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Resume renew failed commandId=$commandId", e)
            }
        }
        while (isActive) {
            try {
                drainAll()
                pruneOldSent()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Outbox relay tick failed", e)
            }
            wakeSignal.awaitWakeOrTimeout(IDLE_POLL_MS)
        }
    }

    private suspend fun drainAll() {
        for (commandId in outbox.commandsWithPending()) {
            drainCommand(commandId)
        }
    }

    private suspend fun drainCommand(commandId: String) {
        while (true) {
            val batch = outbox.pendingBatch(commandId, BATCH_LIMIT)
            if (batch.isEmpty()) return
            for (event in batch) {
                if (!deliver(event)) return
            }
        }
    }

    private suspend fun deliver(event: OutboxEventEntity): Boolean {
        val payload = runCatching {
            gson.fromJson(event.payload, OutboxPayload::class.java)
        }.getOrNull()
        if (payload == null) {
            outbox.recordFailure(event.id, "Invalid outbox payload")
            delay(500)
            return false
        }

        return try {
            when (event.eventType) {
                OutboxEventType.USSD_SCREEN -> {
                    val message = payload.message?.takeIf { it.isNotBlank() }
                        ?: run {
                            outbox.recordFailure(event.id, "Missing USSD message")
                            return false
                        }
                    delivery.reportUssdScreen(
                        commandId = event.commandId,
                        fencingToken = event.fencingToken,
                        sequence = event.sequence,
                        message = message,
                        timestampMs = event.createdAt,
                    )
                }
                OutboxEventType.RESULT -> {
                    val status = payload.status?.takeIf { it.isNotBlank() }
                        ?: run {
                            outbox.recordFailure(event.id, "Missing result status")
                            return false
                        }
                    delivery.reportResult(
                        commandId = event.commandId,
                        fencingToken = event.fencingToken,
                        sequence = event.sequence,
                        status = status,
                        message = payload.message,
                    )
                    if (status == "failed" || status == "succeeded" || status == "cancelled") {
                        leaseCoordination.clearIfHolding(event.commandId)
                    }
                }
            }
            outbox.markSent(event.id)
            true
        } catch (e: StaleCommandLeaseException) {
            Log.w(TAG, "Lease lost id=${event.id} commandId=${event.commandId}", e)
            outbox.rejectAllPending(event.commandId, e.message)
            lateReporter.reportRejected(event.commandId)
            leaseCoordination.abandon(event.commandId)
            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            outbox.recordFailure(event.id, e.message?.take(500))
            Log.w(TAG, "Deliver failed id=${event.id}; will retry", e)
            delay(1_000)
            false
        }
    }

    private suspend fun pruneOldSent() {
        val pruned = outbox.pruneSent(System.currentTimeMillis() - PRUNE_AFTER_MS)
        if (pruned > 0) Log.d(TAG, "Pruned $pruned SENT outbox row(s)")
    }
}
