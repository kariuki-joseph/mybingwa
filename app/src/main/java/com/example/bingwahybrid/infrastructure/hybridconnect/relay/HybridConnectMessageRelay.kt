package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.OnHybridConnectMessageListener
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectMessageRelay"

@Singleton
class HybridConnectMessageRelay @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
) : HybridConnectRelay, OnHybridConnectMessageListener {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var newMessageCallback: ((message: String) -> Unit)? = null

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("transaction.received") { message ->
            coroutineScope.launch {
                handleTransactionReceived(message)
            }
        }
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("transaction.received")
    }
    private suspend fun handleTransactionReceived(message: JsonObject) {
        if (!isPortalActive()) return
        Log.d(TAG, "Received message: $message")

        try {
            val payload = message["payload"]?.asJsonObject ?: return
            val messageText = payload["message"]?.asString ?: return

            val mpesaCode = runCatching {
                extractMessageDetailsUseCase(messageText).mpesaCode
            }.getOrNull()

            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            val dataJson = JSONObject().apply { put("mpesaCode", mpesaCode) }.toString()

            webSocketClient?.sendMessage("EVENT_ACK_MESSAGE", connectId, dataJson)
            newMessageCallback?.invoke(messageText)
        } catch (_: Exception) {
        }
    }

    override fun setOnMessageReceivedListener(listener: (String) -> Unit) {
        newMessageCallback = listener
    }
}
