package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.security.exceptions.TokenExpiredException
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectAppRelay"

@Singleton
class HybridConnectAppRelay @Inject constructor(
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val tokenRefreshService: TokenRefreshService,
    private val linkedDevicesRepository: LinkedDevicesRepository,
) : HybridConnectRelay {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("app.status") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleAppStateQuery(serverId)
                }
            }
        }

        webSocketClient?.onEvent("command.app.set_state") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleAppStateSet(serverId, message)
                }
            }
        }

        webSocketClient?.onEvent("connected") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleConnected(serverId, message)
                }
            }
        }
    }
    
    private fun extractServerId(message: JsonObject): String? {
        val source = message.get("source")?.asJsonObject
        return source?.get("connectId")?.asString
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("app.status")
        webSocketClient?.offEvent("command.app.set_state")
        webSocketClient?.offEvent("connected")
    }

    init {
        coroutineScope.launch {
            appControl.appState.collect {
                val linkedDevices = linkedDevicesRepository.getAllLinkedDevices().first()
                linkedDevices.forEach { device ->
                    handleAppStateChanged(device.deviceId)
                }
            }
        }
    }

    private suspend fun handleAppStateQuery(serverId: String) {
        val currentState = appControl.appState.value
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        val dataJson = JSONObject().apply {
            put("state", currentState.name)
        }

        webSocketClient?.sendMessage(
            serverId = serverId,
            event = "app_state.changed",
            data = dataJson.toString()
        )
    }

    private suspend fun handleAppStateSet(serverId: String, message: JsonObject) {
        try {
            val stateString = message["payload"]
                .asJsonObject["state"]
                .asString

            when (AppState.fromString(stateString)) {
                AppState.STATE_RUNNING -> {
                    val currentState = appControl.appState.value
                    if (currentState == AppState.STATE_PAUSED || currentState == AppState.STATE_STOPPED) {
                        validateAndRefreshAccessToken()
                    }
                    appControl.startApp()
                }

                AppState.STATE_PAUSED -> appControl.pauseApp()
                AppState.STATE_STOPPED -> appControl.stopApp()
            }

            handleAppStateQuery(serverId)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Invalid app state", e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to handle app state message", e)
        }
    }

    private suspend fun handleConnected(serverId: String, message: JsonObject) {
        try {
            // Only update connection status, LinkedDevice is already saved from QR payload
            handleAppStateQuery(serverId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to handle connected event", e)
        }
    }

    private suspend fun handleAppStateChanged(serverId: String) {
        val currentState = appControl.appState.value

        val dataJson = JSONObject().apply {
            put("state", currentState.name)
        }

        webSocketClient?.sendMessage(
            serverId = serverId,
            event = "app_state.changed",
            data = dataJson.toString()
        )
    }

    private suspend fun validateAndRefreshAccessToken() {
        try {
            tokenRepository.validateAccessToken()
        } catch (_: TokenExpiredException) {
            try {
                if (!tokenRefreshService.refreshAccessToken()) {
                    throw Exception("Token refresh failed")
                }
            } catch (e: Exception) {
                throw e
            }
        } catch (e: Exception) {
            throw e
        }
    }
}
