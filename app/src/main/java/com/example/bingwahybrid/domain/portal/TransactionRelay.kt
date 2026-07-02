package com.example.bingwahybrid.domain.portal

import android.util.Log
import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.transactions.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.TransactionType
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.transactions.usecases.DeleteTransactionUseCase
import com.example.bingwahybrid.domain.transactions.usecases.RetryTransactionUseCase
import com.example.bingwahybrid.domain.portal.events.TransactionEvent
import com.example.bingwahybrid.domain.transactions.usecases.CreateTransactionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

private const val TAG = "TransactionRelay"

@Singleton
class TransactionRelay @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository,
    private val offerRepository: OfferRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
    private val createTransactionUseCaseProvider: Provider<CreateTransactionUseCase>,
    private val dialUssdUseCaseProvider: Provider<DialUssdUseCase>,
    private val retryTransactionUseCaseProvider: Provider<RetryTransactionUseCase>,
    private val deleteTransactionUseCaseProvider: Provider<DeleteTransactionUseCase>,
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val deleteTransactionUseCase get() = deleteTransactionUseCaseProvider.get()

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    suspend fun send(event: TransactionEvent) {
        if (!isPortalActive()) {
            return
        }

        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        when (event) {
            is TransactionEvent.New -> {
                val payload = event.transaction.toJson()
                payload.put("device", currentConnectId)
                socketService?.sendMessage(event.eventName, payload)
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

        socketService?.on("transaction.quick_dial") { args ->
            coroutineScope.launch { handleQuickDial(args) }
        }
    }

    override fun unregisterListeners() {
        socketService?.off("transaction.retry")
        socketService?.off("transactions.sync")
        socketService?.off("transaction.delete")
        socketService?.off("transaction.quick_dial")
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
        if (!isPortalActive()) {
            return
        }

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

    private suspend fun handleQuickDial(args: List<Any>) {
        val params = args.getOrNull<JSONObject>()
        val transactionIdStr = params?.optString("transactionId") ?: return
        val offerIdStr = params.optString("offerId") ?: return
        val phone = params.optString("phone") ?: return

        val offerId = UUID.fromString(offerIdStr)
        val transactionId = UUID.fromString(transactionIdStr)

        try {
            val customer = getOrCreateCustomerUseCase(phone, phone)
            val offer = offerRepository.getOfferById(offerId)
            if (offer == null) {
                throw Exception("Offer not found for quick dial")
            }

            val transaction = Transaction(
                id = transactionId,
                amount = offer.price,
                customer = customer,
                mpesaMessage = "Unavailable: Reason - QuickDial",
                type = TransactionType.QUICK_DIAL,
                offer = offer,
            )

            createTransactionUseCaseProvider.get()(transaction)
            
            withContext(Dispatchers.Main) {
                dialUssdUseCaseProvider.get()(transaction)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling quick dial: $e")
        }
    }
}


