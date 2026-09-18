package com.onebingwa.app.messaging.infrastructure.handlers

import android.util.Log
import com.onebingwa.app.commands.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commands.domain.model.Command
import com.onebingwa.app.messaging.domain.model.DeviceMessage
import com.onebingwa.app.messaging.infrastructure.handlers.contract.FcmMessageHandler
import com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket.ProcessTransactionCommandHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Fcm.TransactionReceived"

@Singleton
class TransactionReceivedHandler @Inject constructor(
    private val receiveCommand: ReceiveCommand,
) : FcmMessageHandler {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun getSupportedEvents(): Set<String> = setOf("transaction.received")

    override fun handleMessage(message: DeviceMessage): Boolean {
        val rawCommandId = message.payload["command_id"]?.toString()
            ?: message.payload["commandId"]?.toString()
            ?: ""

        val data = message.payload.toMutableMap()
        if (data["message"] == null) {
            message.payload["mpesaMessage"]?.let { data["message"] = it }
        }

        val command = try {
            Command.create(
                id = rawCommandId,
                name = ProcessTransactionCommandHandler.COMMAND,
                data = data,
            )
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Rejecting transaction.received: ${e.message}")
            return false
        }

        scope.launch {
            try {
                receiveCommand.execute(command)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to receive process_transaction from FCM", e)
            }
        }

        return true
    }
}
