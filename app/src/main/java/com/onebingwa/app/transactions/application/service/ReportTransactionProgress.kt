package com.onebingwa.app.transactions.application.service

import android.util.Log
import com.google.gson.Gson
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.outbox.domain.OutboxEventType
import com.onebingwa.app.outbox.infrastructure.dto.OutboxPayload
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.model.JobLease
import com.onebingwa.app.transactions.domain.model.Transaction

import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReportTxnProgress"
private const val MAX_MESSAGE_CHARS = 4000
private const val FLUSH_POLL_MS = 50L
private const val FLUSH_TIMEOUT_MS = 15_000L

@Singleton
class ReportTransactionProgress @Inject constructor(
    private val outbox: OutboxPort,
    private val gson: Gson,
    private val activeJobLease: ActiveJobLeasePort,
) {
    suspend fun reportStatus(transaction: Transaction) {
        val mapped = mapStatus(transaction.status) ?: return
        val lease = activeJobLease.leaseFor(transaction.id) ?: return

        val message = if (mapped.kind == "final") {
            transaction.responseMessage.trim()
                .takeIf { it.isNotBlank() }
                ?.take(MAX_MESSAGE_CHARS)
        } else {
            null
        }

        if (mapped.kind == "final") {
            flush(lease.commandId)
        }

        try {
            append(lease, OutboxEventType.RESULT, OutboxPayload(message = message, status = mapped.apiStatus))
        } catch (e: Exception) {
            Log.w(TAG, "Failed to enqueue status=${mapped.apiStatus} commandId=${lease.commandId}", e)
        }
    }

    suspend fun reportUssdScreen(transaction: Transaction, screenText: String): Boolean {
        val message = screenText.trim().takeIf { it.isNotBlank() }?.take(MAX_MESSAGE_CHARS) ?: return true
        val lease = activeJobLease.leaseFor(transaction.id) ?: return true

        if (outbox.rejectedFor(lease.commandId).isNotEmpty() && outbox.pendingCount(lease.commandId) == 0) {
            Log.w(TAG, "Refusing USSD append; commandId=${lease.commandId} already REJECTED")
            return false
        }

        return try {
            append(lease, OutboxEventType.USSD_SCREEN, OutboxPayload(message = message))
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to enqueue USSD screen commandId=${lease.commandId}", e)
            true
        }
    }

    suspend fun ensureCheckoutGate(
        commandId: String,
        renewWaitMs: Long,
        expectedStepMs: Long,
        safetyMarginMs: Long,
    ): Boolean {
        if (!flush(commandId, timeoutMs = renewWaitMs.coerceAtLeast(FLUSH_TIMEOUT_MS))) {
            Log.w(TAG, "Checkout flush failed commandId=$commandId")
            return false
        }
        return try {
            activeJobLease.renewForCheckout(renewWaitMs)
            val remaining = activeJobLease.remainingLeaseMs()
            val needed = expectedStepMs + safetyMarginMs
            if (remaining <= needed) {
                Log.w(
                    TAG,
                    "Checkout lease too short remainingMs=$remaining neededMs=$needed commandId=$commandId",
                )
                return false
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Checkout renew failed commandId=$commandId", e)
            false
        }
    }

    suspend fun flush(commandId: String, timeoutMs: Long = FLUSH_TIMEOUT_MS): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        outbox.wakeRelay()
        while (System.currentTimeMillis() < deadline) {
            if (outbox.pendingCount(commandId) == 0) {
                if (outbox.rejectedFor(commandId).isNotEmpty()) {
                    Log.w(TAG, "Flush aborted; commandId=$commandId has REJECTED rows")
                    return false
                }
                return true
            }
            outbox.wakeRelay()
            delay(FLUSH_POLL_MS)
        }
        Log.w(TAG, "Flush timeout commandId=$commandId pending=${outbox.pendingCount(commandId)}")
        return false
    }

    private suspend fun append(lease: JobLease, eventType: OutboxEventType, payload: OutboxPayload) {
        outbox.append(
            commandId = lease.commandId,
            fencingToken = lease.fencingToken,
            eventType = eventType,
            payloadJson = gson.toJson(payload),
        )
        outbox.wakeRelay()
    }

    companion object {
        fun mapStatus(status: TransactionStatus): MappedStatus? = when (status) {
            TransactionStatus.SCHEDULED -> MappedStatus("scheduled", "partial")
            TransactionStatus.RESCHEDULED -> MappedStatus("scheduled", "partial")
            TransactionStatus.PROCESSING -> MappedStatus("running", "partial")
            TransactionStatus.ENGAGE_BOT_ACTIVE -> MappedStatus("running", "partial")
            TransactionStatus.SUCCESS -> MappedStatus("succeeded", "final")
            TransactionStatus.PENDING_AWAITING_COMMISSION -> MappedStatus("succeeded", "final")
            TransactionStatus.FAILED,
            TransactionStatus.FAILED_ALREADY_RECOMMENDED,
            TransactionStatus.FAILED_OFFER_DEACTIVATED,
            TransactionStatus.BLOCKED,
            -> MappedStatus("failed", "final")

            TransactionStatus.PAUSED -> MappedStatus("cancelled", "final")
            TransactionStatus.UNMATCHED -> null
        }
    }

    data class MappedStatus(
        val apiStatus: String,
        val kind: String,
    )
}
