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

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("airtime_balance.sync") { message ->
            coroutineScope.launch {
                handleAirtimeBalanceSync(message)
            }
        }

        webSocketClient?.onEvent("airtime_used.sync") { message ->
            coroutineScope.launch {
                handleAirtimeUsedSync(message)
            }
        }
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("airtime_balance.sync")
        webSocketClient?.offEvent("airtime_used.sync")
    }

    private suspend fun handleAirtimeBalanceSync(message: JsonObject) {
        if (!isPortalActive()) {
            return
        }

        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val payload = message.get("payload")

        when {
            payload == null -> {
                try {
                    val balance = balanceRepository.refreshAirtimeBalance()
                    val dataJson = JSONObject().apply {
                        put("balance", balance)
                    }
                    webSocketClient?.sendMessage(
                        event = "airtime_balance.sync",
                        connectId = currentConnectId,
                        data = dataJson.toString()
                    )
                } catch (_: Exception) {
                    val balance = balanceRepository.getAirtimeBalance().value
                    val dataJson = JSONObject().apply {
                        put("balance", balance)
                    }
                    webSocketClient?.sendMessage(
                        event = "airtime_balance.sync",
                        connectId = currentConnectId,
                        data = dataJson.toString()
                    )
                }
            }
            payload.isJsonObject -> {
                val balance = payload.asJsonObject.get("balance")?.asDouble
                if (balance != null) {
                    Log.d(TAG, "Server set balance to: $balance")
                }
            }
            payload.isJsonPrimitive && payload.asJsonPrimitive.isString -> {
                try {
                    val parsedData = JsonParser.parseString(payload.asString).asJsonObject
                    val balance = parsedData.get("balance")?.asDouble
                    if (balance != null) {
                        Log.d(TAG, "Server set balance to: $balance")
                    }
                } catch (e: Exception) {
                    try {
                        val balance = balanceRepository.refreshAirtimeBalance()
                        val dataJson = JSONObject().apply {
                            put("balance", balance)
                        }
                        webSocketClient?.sendMessage(
                            event = "airtime_balance.sync",
                            connectId = currentConnectId,
                            data = dataJson.toString()
                        )
                    } catch (ex: Exception) {
                        val balance = balanceRepository.getAirtimeBalance().value
                        val dataJson = JSONObject().apply {
                            put("balance", balance)
                        }
                        webSocketClient?.sendMessage(
                            event = "airtime_balance.sync",
                            connectId = currentConnectId,
                            data = dataJson.toString()
                        )
                    }
                }
            }
        }
    }

    private suspend fun handleAirtimeUsedSync(message: JsonObject) {
        if (!isPortalActive()) {
            return
        }

        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val payload = message.get("payload")

        when {
            payload == null -> {
                try {
                    val used = statisticsRepository.getAirtimeUsedToday().first()
                    val dataJson = JSONObject().apply {
                        put("used", used)
                    }
                    webSocketClient?.sendMessage(
                        event = "airtime_used.sync",
                        connectId = currentConnectId,
                        data = dataJson.toString()
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error syncing airtime used: ${e.message}", e)
                }
            }
            payload.isJsonObject -> {
                val used = payload.asJsonObject.get("used")?.asDouble
                if (used != null) {
                    Log.d(TAG, "Server set airtime used to: $used")
                }
            }
            payload.isJsonPrimitive && payload.asJsonPrimitive.isString -> {
                try {
                    val parsedData = JsonParser.parseString(payload.asString).asJsonObject
                    val used = parsedData.get("used")?.asDouble
                    if (used != null) {
                        Log.d(TAG, "Server set airtime used to: $used")
                    }
                } catch (e: Exception) {
                    try {
                        val used = statisticsRepository.getAirtimeUsedToday().first()
                        val dataJson = JSONObject().apply {
                            put("used", used)
                        }
                        webSocketClient?.sendMessage(
                            event = "airtime_used.sync",
                            connectId = currentConnectId,
                            data = dataJson.toString()
                        )
                    } catch (ex: Exception) {
                        Log.e(TAG, "Error syncing airtime used: ${ex.message}", ex)
                    }
                }
            }
        }
    }
}
