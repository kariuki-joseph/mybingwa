package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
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
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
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
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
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
        webSocketClient?.onEvent("command.app.get_state") { message ->
            coroutineScope.launch {
                handleAppStateQuery()
            }
        }

        webSocketClient?.onEvent("command.app.set_state") { message ->
            coroutineScope.launch {
                handleAppStateSet(message)
            }
        }

        webSocketClient?.onEvent("connected") { message ->
            coroutineScope.launch {
                handleConnected(message)
            }
        }
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("command.app.get_state")
        webSocketClient?.offEvent("command.app.set_state")
        webSocketClient?.offEvent("connected")
    }

    init {
        coroutineScope.launch {
            appControl.appState.collect {
                handleAppStateChanged()
            }
        }
    }

    private suspend fun handleAppStateQuery() {
        if (!isPortalActive()) {
            return
        }

        val currentState = appControl.appState.value
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        val dataJson = JSONObject().apply {
            put("state", currentState.name)
        }

        webSocketClient?.sendMessage(
            event = "app_state.changed",
            connectId = currentConnectId,
            data = dataJson.toString()
        )
    }

    private suspend fun handleAppStateSet(message: JsonObject) {
        if (!isPortalActive()) return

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

            handleAppStateQuery()
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Invalid app state", e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to handle app state message", e)
        }
    }

    private suspend fun handleConnected(message: JsonObject) {
        try {
            val payload = message["payload"]?.asJsonObject
            val deviceModel = payload?.get("deviceModel")?.asString
            
            if (!deviceModel.isNullOrBlank()) {
                encryptedPreferencesManager.saveLinkedDevice(deviceModel)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save linked device", e)
        }
        
        handleAppStateQuery()
    }

    private suspend fun handleAppStateChanged() {
        if (!isPortalActive()) {
            return
        }

        val currentState = appControl.appState.value
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        val dataJson = JSONObject().apply {
            put("state", currentState.name)
        }

        webSocketClient?.sendMessage(
            event = "app_state.changed",
            connectId = currentConnectId,
            data = dataJson.toString()
        )
    }

    private suspend fun validateAndRefreshAccessToken() {
        try {
            tokenRepository.validateAccessToken()
        } catch (_: TokenExpiredException) {
            try {
                val refreshToken = tokenRepository.getRefreshToken()
                    ?: throw Exception("Refresh token not available")

                if (refreshToken.isBlank()) {
                    throw Exception("Refresh token is blank")
                }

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
