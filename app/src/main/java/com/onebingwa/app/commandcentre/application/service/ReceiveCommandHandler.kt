package com.onebingwa.app.commandcentre.application.service

import android.util.Log
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commandcentre.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.AckPolicy
import com.onebingwa.app.commandcentre.domain.model.Command
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReceiveCommand"
private const val MAX_APPLIED_COMMAND_IDS = 512

@Singleton
class ReceiveCommandHandler @Inject constructor(
    handlers: Set<@JvmSuppressWildcards PrioritizedCommandHandler>,
    private val ackPort: CommandAckPort,
) : ReceiveCommand {
    private val orderedHandlers = handlers.sortedByDescending { it.priority }
    private val appliedMutex = Mutex()
    private val appliedOrder = ArrayDeque<String>()
    private val appliedIds = HashSet<String>()

    override suspend fun execute(command: Command) {
        if (!claimCommandId(command.id.value)) {
            Log.d(TAG, "Skipping duplicate command_id=${command.id}")
            ackSafely(command.id)
            return
        }

        val context = command.toContext()
        val handler = findHandler(context)
        val policy = handler?.ackPolicy ?: AckPolicy.OnReceipt

        if (policy == AckPolicy.OnReceipt) {
            ackSafely(command.id)
        }

        try {
            if (handler != null) {
                handler.handle(context)
            } else {
                Log.w(TAG, "No handler for command=${command.name}")
            }
            if (policy == AckPolicy.AfterApply) {
                ackSafely(command.id)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply command=${command.name} id=${command.id}", e)
        }
    }

    private suspend fun findHandler(context: CommandContext): PrioritizedCommandHandler? {
        for (handler in orderedHandlers) {
            if (handler.canHandle(context)) return handler
        }
        return null
    }

    private suspend fun claimCommandId(commandId: String): Boolean {
        if (commandId.isBlank()) return true
        return appliedMutex.withLock {
            if (!appliedIds.add(commandId)) return@withLock false
            appliedOrder.addLast(commandId)
            while (appliedOrder.size > MAX_APPLIED_COMMAND_IDS) {
                appliedIds.remove(appliedOrder.removeFirst())
            }
            true
        }
    }

    private suspend fun ackSafely(commandId: CommandId) {
        if (commandId.value.isBlank()) {
            Log.d(TAG, "Skipping ack; command_id missing")
            return
        }
        try {
            ackPort.ack(commandId)
            Log.d(TAG, "Acked command_id=$commandId")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // ReplyError from centrifuge-java is a Throwable, not an Exception.
            Log.w(TAG, "Failed to ack command_id=$commandId", e)
        }
    }
}
