package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commandcentre.infrastructure.remoteTransactionIdOrNull
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import javax.inject.Inject

private const val TAG = "Centrifugo.TransactionDeleteCommandHandler"

/**
 * Payload:
 * {
 *   "command_id": "<uuid>",
 *   "command": "transaction.delete",
 *   "payload": {
 *     "transaction_id": "<uuid>",
 *     "cluster_id": "<uuid>"
 *   }
 * }
 */
class DeleteTransactionCommandHandler @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val payload = context.payload

        val remoteTransactionId = payload.remoteTransactionIdOrNull()
        if (remoteTransactionId == null) {
            Log.w(TAG, "Missing payload.transaction_id")
            return
        }

        val namespace = payload.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing payload.cluster_id")
            return
        }

        val local = transactionRepository.findByRemoteTransactionId(remoteTransactionId)
        if (local == null) {
            Log.d(TAG, "No local transaction for remoteId=$remoteTransactionId; ignoring")
            return
        }

        if (local.namespace != namespace) {
            Log.w(
                TAG,
                "Namespace mismatch for remoteId=$remoteTransactionId local=${local.namespace} payload=$namespace",
            )
            return
        }

        try {
            deleteTransactionUseCase(local.id)
        } catch (e: Exception) {
            Log.e(
                TAG,
                "Failed to delete local transaction id=${local.id} remoteId=$remoteTransactionId",
                e
            )
        }
    }

    companion object {
        const val COMMAND = "transaction.delete"
    }
}
