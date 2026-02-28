package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.messaging.model.Destination
import com.example.bingwahybrid.domain.messaging.model.Source
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectAirtimeRelay"

@Singleton
class HybridConnectAirtimeRelay @Inject constructor(
    private val balanceRepository: BalanceRepository,
    private val statisticsRepository: StatisticsRepository,
    private val settingsRepository: SettingsRepository,
    private val deviceIdProvider: DeviceIdProvider
) : HybridConnectRelay {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("airtime_balance.sync") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleAirtimeBalanceSync(serverId, message)
                }
            }
        }

        webSocketClient?.onEvent("airtime_used.sync") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleAirtimeUsedSync(serverId, message)
                }
            }
        }
    }
    
    private fun extractServerId(message: DeviceMessage): String? {
        return message.source.connectId
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("airtime_balance.sync")
        webSocketClient?.offEvent("airtime_used.sync")
    }

    private suspend fun handleAirtimeBalanceSync(serverId: String, message: DeviceMessage) {
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val device = message.payload["device"] as? String

        if (device == currentConnectId) {
            val balance = try {
                balanceRepository.refreshAirtimeBalance()
            } catch (_: Exception) {
                balanceRepository.getAirtimeBalance().value
            }
            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            val deviceId = deviceIdProvider.getDeviceId()

            val deviceMessage = DeviceMessage(
                event = "airtime_balance.sync",
                source = Source(
                    connectId = connectId,
                    deviceId = deviceId
                ),
                destination = Destination(
                    deviceId = serverId
                ),
                payload = mapOf("balance" to balance)
            )

            webSocketClient?.sendMessage(serverId, deviceMessage)
        }
    }

    private suspend fun handleAirtimeUsedSync(serverId: String, message: DeviceMessage) {
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val device = message.payload["device"] as? String

        if (device == currentConnectId) {
            try {
                val used = statisticsRepository.getAirtimeUsedToday().first()
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                val deviceId = deviceIdProvider.getDeviceId()

                val deviceMessage = DeviceMessage(
                    event = "airtime_used.sync",
                    source = Source(
                        connectId = connectId,
                        deviceId = deviceId
                    ),
                    destination = Destination(
                        deviceId = serverId
                    ),
                    payload = mapOf("used" to used)
                )

                webSocketClient?.sendMessage(serverId, deviceMessage)
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing airtime used: ${e.message}", e)
            }
        }
    }
}
