package com.onebingwa.app.transactions.application.service

import android.util.Log
import com.onebingwa.app.outbox.application.ports.outbound.OutboxPort
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import com.onebingwa.app.transactions.ussd.domain.enums.UssdSessionState
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AbandonLostLease"

@Singleton
class AbandonLostLease @Inject constructor(
    private val activeJobLease: ActiveJobLeasePort,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val ongoingTransactions: OngoingTransactionsRepository,
    private val ussdSessionManager: UssdSessionManager,
    private val outbox: OutboxPort,
) : LostLeaseAbandonPort {
    override suspend fun abandon(commandId: String) {
        val lease = activeJobLease.active?.takeIf { it.commandId == commandId }
        val localTransactionId = lease?.localTransactionId
            ?: ussdSessionManager.getCurrentTransaction()
                ?.takeIf { activeJobLease.leaseFor(it.id)?.commandId == commandId }
                ?.id

        if (lease != null) {
            activeJobLease.clearActive()
        }
        outbox.rejectAllPending(commandId, LostLeaseAbandonPort.MESSAGE)

        // Remove from UI/queue before unblocking the dialer so Failure cannot re-paint FAILED.
        if (localTransactionId != null) {
            purgeFromUi(localTransactionId, commandId)
        } else {
            Log.d(TAG, "No local transaction for commandId=$commandId")
        }

        val sessionTxn = ussdSessionManager.getCurrentTransaction()
        if (localTransactionId != null &&
            sessionTxn?.id == localTransactionId &&
            ussdSessionManager.isSessionActive()
        ) {
            ussdSessionManager.completeSession(
                UssdSessionState.Failure(LostLeaseAbandonPort.MESSAGE),
            )
        }
    }

    private suspend fun purgeFromUi(localTransactionId: UUID, commandId: String) {
        ongoingTransactions.remove(localTransactionId)
        try {
            deleteTransactionUseCase(localTransactionId, softDelete = false)
            Log.i(TAG, "Removed local id=$localTransactionId commandId=$commandId after lease loss")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete local id=$localTransactionId commandId=$commandId", e)
            // DeleteTransactionUseCase still clears live/ongoing when possible; belt-and-suspenders:
            ongoingTransactions.remove(localTransactionId)
        }
    }
}
