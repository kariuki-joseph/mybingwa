package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.OnHybridConnectMessageListener
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.messaging.model.Destination
import com.example.bingwahybrid.domain.messaging.model.Source
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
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
            
            val messageText = message.payload["message"] as? String ?: return

            val mpesaCode = runCatching {
                extractMessageDetailsUseCase(messageText).mpesaCode
            }.getOrNull()

            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            val deviceId = deviceIdProvider.getDeviceId()

            val deviceMessage = DeviceMessage(
                event = "EVENT_ACK_MESSAGE",
                source = Source(
                    connectId = connectId,
                    deviceId = deviceId
                ),
                destination = Destination(
                    deviceId = serverId
                ),
                payload = mapOf("mpesaCode" to mpesaCode)
            )

            webSocketClient?.sendMessage(serverId, deviceMessage)
            newMessageCallback?.invoke(messageText)
        } catch (_: Exception) {
        }
    }

    override fun setOnMessageReceivedListener(listener: (String) -> Unit) {
        newMessageCallback = listener
    }
}
