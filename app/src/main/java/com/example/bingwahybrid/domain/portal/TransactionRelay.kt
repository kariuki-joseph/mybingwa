package com.example.bingwahybrid.domain.portal

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.usecase.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.usecase.RetryTransactionUseCase
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID
import javax.inject.Provider

private const val TAG = "TransactionRelay"

class TransactionRelay(
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository,
    private val retryTransactionUseCaseProvider: Provider<RetryTransactionUseCase>,
    private val deleteTransactionUseCaseProvider: Provider<DeleteTransactionUseCase>,
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val deleteTransactionUseCase get() = deleteTransactionUseCaseProvider.get()

    suspend fun send(event: TransactionEvent) {
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        when (event) {
            is TransactionEvent.New -> {
                val isPortalSettingsActive =
                    settingsRepository.getSetting(AppSetting.HYBRID_PORTAL_ACTIVE).toBoolean()
                val isPortalSubscriptionActive = true

                if (isPortalSettingsActive && isPortalSubscriptionActive) {
                    val payload = event.transaction.toJson()
                    payload.put("device", currentConnectId)
                    socketService?.sendMessage(event.eventName, payload)
                }
            }

            is TransactionEvent.Deleted -> {
                val payload = JSONObject().apply {
                    put("device", currentConnectId)
                    put("id", event.transactionId)
                }
                socketService?.sendMessage(event.eventName, payload)
            }

            is TransactionEvent.Rescheduled -> {
                val payload = JSONObject().apply {
                    put("device", currentConnectId)
                    put("id", event.transactionId)
                    put("time", event.newTime)
                    put("offerId", event.offerId)
                }
                socketService?.sendMessage(event.eventName, payload)
            }

            is TransactionEvent.StatusChanged -> {
                val payload = JSONObject().apply {
                    put("device", currentConnectId)
                    put("id", event.transactionId)
                    put("status", event.status.name)
                    put("message", event.message)
                }
                socketService?.sendMessage(event.eventName, payload)
            }
        }
    }

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
    }

    override fun registerListeners() {
        socketService?.on("transaction.retry") { args ->
            coroutineScope.launch {
                handleRetryTransaction(args)
            }
        }

        socketService?.on("transactions.sync") { args ->
            coroutineScope.launch {
                handleTransactionsSync(args)
            }
        }

        socketService?.on("transaction.delete") { args ->
            coroutineScope.launch { handleTransactionDelete(args) }
        }
    }

    override fun unregisterListeners() {
        socketService?.off("transaction.retry")
        socketService?.off("transactions.sync")
    }

    private suspend fun handleRetryTransaction(args: List<Any>) {
        val params = args.getOrNull<JSONObject>()
        val transactionIdStr = params?.optString("transactionId")
        if (transactionIdStr == null) {
            Log.d(TAG, "Could not get transaction ID")
            return
        }
        val transactionId = UUID.fromString(transactionIdStr)
        try {
            val transaction = transactionRepository.getTransactionById(transactionId)
            if (transaction != null) {
                retryTransactionUseCaseProvider.get()(transaction)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error retrying transaction: $e")
        }
    }

    private suspend fun handleTransactionsSync(args: List<Any>) {
        val params = args.getOrNull<JSONObject>()
        val offset = params?.optInt("offset", 0) ?: 0
        val limit = params?.optInt("limit", 70) ?: 70
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        
        // Fetch only the batch defined by offset & limit
        val batch = transactionRepository.getTransactionsPaged(offset, limit)
        val total = batch.size

        if (total == 0) {
            // Send empty acknowledgement
            val payload = JSONObject().apply {
                put("device", currentConnectId)
                put("transaction", JSONObject.NULL)
                put("current", 0)
                put("total", 0)
            }

            socketService?.sendMessage("transactions.sync.ack", payload)
            return
        }

        for ((index, transaction) in batch.withIndex()) {
            val current = index + 1
            val payload = JSONObject().apply {
                put("device", currentConnectId)
                put("transaction", transaction.toJson())
                put("current", current)
                put("total", total)
            }

            socketService?.sendMessage("transactions.sync.ack", payload)

            delay(300)
        }
    }

    private suspend fun handleTransactionDelete(args: List<Any>) {
        val params = args.getOrNull<JSONObject>()
        val transactionIdStr = params?.optString("transactionId")
        if (transactionIdStr == null) {
            Log.d(TAG, "Could not get transaction ID from server delete request")
            return
        }

        val transactionId = UUID.fromString(transactionIdStr)

        try {
            deleteTransactionUseCase(transactionId, softDelete = false)
            Log.d(TAG, "Transaction $transactionId deleted via server command.")
        } catch (e: Exception) {
            Log.e(TAG, "Error handling server-initiated delete: $e")
        }
    }

}
