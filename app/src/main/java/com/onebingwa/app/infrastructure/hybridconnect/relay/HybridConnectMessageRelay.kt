package com.onebingwa.app.infrastructure.hybridconnect.relay

import android.util.Log
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.hybridconnect.HybridConnectWebSocketClient
import com.onebingwa.app.domain.hybridconnect.OnHybridConnectMessageListener
import com.onebingwa.app.domain.messaging.model.DeviceMessage
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.security.DeviceIdProvider
import com.onebingwa.app.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.onebingwa.app.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectMessageRelay"

@Singleton
class HybridConnectMessageRelay @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val deviceIdProvider: DeviceIdProvider,
) : HybridConnectRelay, OnHybridConnectMessageListener {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var newMessageCallback: ((message: String) -> Unit)? = null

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

    private suspend fun handleTransactionReceived(message: DeviceMessage) {
        try {
            val serverId = message.source.connectId
            Log.d(TAG, "Mpesa Message: $message")
            val messageText = message.payload["mpesaMessage"] as? String ?: return

            val mpesaCode = runCatching {
                extractMessageDetailsUseCase(messageText).mpesaCode
            }.getOrNull()

            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            val deviceId = deviceIdProvider.getDeviceId()

            val deviceMessage = DeviceMessage.Builder()
                .event("EVENT_ACK_MESSAGE")
                .source(deviceId = deviceId, connectId = connectId)
                .destination(deviceId = serverId)
                .payload(mapOf("mpesaCode" to mpesaCode))
                .build()

            webSocketClient?.sendMessage(serverId, deviceMessage)
            newMessageCallback?.invoke(messageText)
        } catch (_: Exception) {
        }
    }

    override fun setOnMessageReceivedListener(listener: (String) -> Unit) {
        newMessageCallback = listener
    }
}
