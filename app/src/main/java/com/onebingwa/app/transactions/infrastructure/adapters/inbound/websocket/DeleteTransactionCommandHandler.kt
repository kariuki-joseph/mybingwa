package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.DeleteTransactionUseCase
import javax.inject.Inject

private const val TAG = "Centrifugo.TransactionDeleteCommandHandler"

class DeleteTransactionCommandHandler @Inject constructor(
    private val activeJobLease: ActiveJobLeasePort,
    private val transactionRepository: TransactionRepository,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val commandId = context.id?.value?.trim()?.takeIf { it.isNotBlank() }
        if (commandId == null) {
            Log.w(TAG, "Missing command_id")
            return
        }

        val namespace = context.payload.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing payload.cluster_id")
            return
        }

        val localId = activeJobLease.active
            ?.takeIf { it.commandId == commandId }
            ?.localTransactionId
        if (localId == null) {
            Log.d(TAG, "No local transaction for commandId=$commandId; ignoring")
            return
        }

        val local = transactionRepository.getTransactionById(localId)
        if (local == null) {
            Log.d(TAG, "No local transaction for commandId=$commandId; ignoring")
            return
        }

        if (local.namespace != namespace) {
            Log.w(
                TAG,
                "Namespace mismatch for commandId=$commandId local=${local.namespace} payload=$namespace",
            )
            return
        }

        try {
            deleteTransactionUseCase(local.id)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete local transaction id=${local.id} commandId=$commandId", e)
        }
    }

    companion object {
        const val COMMAND = "transaction.delete"
    }
}
