package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectAirtimeRelay"

@Singleton
class HybridConnectAirtimeRelay @Inject constructor(
    private val balanceRepository: BalanceRepository,
    private val statisticsRepository: StatisticsRepository,
    private val settingsRepository: SettingsRepository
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
    
    private fun extractServerId(message: JsonObject): String? {
        val source = message.get("source")?.asJsonObject
        return source?.get("connectId")?.asString
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("airtime_balance.sync")
        webSocketClient?.offEvent("airtime_used.sync")
    }

    private suspend fun handleAirtimeBalanceSync(serverId: String, message: JsonObject) {
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val payload = message.get("payload")
        val device = payload.asJsonObject?.get("device")?.asString

        if (device == currentConnectId) {
            val balance = try {
                balanceRepository.refreshAirtimeBalance()
            } catch (_: Exception) {
                balanceRepository.getAirtimeBalance().value
            }
            val dataJson = JSONObject().apply {
                put("balance", balance)
            }
            webSocketClient?.sendMessage(
                serverId = serverId,
                event = "airtime_balance.sync",
                connectId = currentConnectId,
                data = dataJson.toString()
            )
        }
    }

    private suspend fun handleAirtimeUsedSync(serverId: String, message: JsonObject) {
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val payload = message.get("payload")
        val device = payload.asJsonObject?.get("device")?.asString

        if (device == currentConnectId) {
            try {
                val used = statisticsRepository.getAirtimeUsedToday().first()
                val dataJson = JSONObject().apply {
                    put("used", used)
                }
                webSocketClient?.sendMessage(
                    serverId = serverId,
                    event = "airtime_used.sync",
                    connectId = currentConnectId,
                    data = dataJson.toString()
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing airtime used: ${e.message}", e)
            }
        }
    }
}
