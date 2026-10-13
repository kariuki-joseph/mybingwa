package com.onebingwa.app.transactions.application.service

import android.util.Log
import com.onebingwa.app.devices.application.ports.outbound.DeviceLocalStorePort
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.application.ports.outbound.TransactionProgressPort
import com.onebingwa.app.transactions.domain.model.Transaction
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReportTxnProgress"
private const val MAX_MESSAGE_CHARS = 4000

/**
 * Maps local transaction lifecycle onto control-plane status updates.
 * Reports only when [Transaction.remoteTransactionId] is present (server-backed work).
 * Path id is always that server id; local [Transaction.id] is never sent as the API id.
 */
@Singleton
class ReportTransactionProgress @Inject constructor(
    private val progressPort: TransactionProgressPort,
    private val deviceLocalStore: DeviceLocalStorePort,
) {
    suspend fun reportStatus(transaction: Transaction) {
        val remoteId = transaction.remoteTransactionId ?: return
        val mapped = mapStatus(transaction.status) ?: return

        val message = transaction.responseMessage.trim()
            .takeIf { it.isNotBlank() }
            ?.take(MAX_MESSAGE_CHARS)

        try {
            progressPort.reportResult(
                remoteTransactionId = remoteId,
                status = mapped.apiStatus,
                message = message,
                kind = if (message != null) mapped.kind else null,
                commandId = transaction.commandId,
                deviceId = parseUuidOrNull(deviceLocalStore.get()?.id),
                clusterId = parseUuidOrNull(transaction.namespace),
                clusterHeader = transaction.namespace.takeIf { it.isNotBlank() },
            )
        } catch (e: StaleAssignmentException) {
            Log.w(
                TAG,
                "Stale lease; not retrying status=${mapped.apiStatus} remoteId=$remoteId commandId=${transaction.commandId}",
                e,
            )
        } catch (e: Exception) {
            Log.w(
                TAG,
                "Failed to report status=${mapped.apiStatus} remoteId=$remoteId localId=${transaction.id}",
                e,
            )
        }
    }

    suspend fun reportUssdScreen(transaction: Transaction, screenText: String) {
        val remoteId = transaction.remoteTransactionId ?: return
        val message = screenText.trim().takeIf { it.isNotBlank() }?.take(MAX_MESSAGE_CHARS) ?: return

        try {
            progressPort.reportUssdScreen(
                remoteTransactionId = remoteId,
                message = message,
                commandId = transaction.commandId,
                deviceId = parseUuidOrNull(deviceLocalStore.get()?.id),
                clusterId = parseUuidOrNull(transaction.namespace),
                clusterHeader = transaction.namespace.takeIf { it.isNotBlank() },
            )
        } catch (e: StaleAssignmentException) {
            Log.w(
                TAG,
                "Stale lease; not retrying USSD screen remoteId=$remoteId commandId=${transaction.commandId}",
                e,
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to report USSD screen remoteId=$remoteId localId=${transaction.id}", e)
        }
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

        fun parseUuidOrNull(raw: String?): UUID? {
            val trimmed = raw?.trim()?.takeIf { it.isNotBlank() } ?: return null
            return runCatching { UUID.fromString(trimmed) }.getOrNull()
        }
    }

    data class MappedStatus(
        val apiStatus: String,
        val kind: String,
    )
}
