package com.example.bingwahybrid.domain.portal

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.portal.events.AppEvent
import com.example.bingwahybrid.domain.security.exceptions.TokenExpiredException
import com.example.bingwahybrid.domain.security.TokenRefreshService
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRelay @Inject constructor(
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val tokenRefreshService: TokenRefreshService,
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private fun isPortalActive(): Boolean {
        return settingsRepository.hybridPortalActive.value
    }

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
    }

    override fun registerListeners() {
        socketService?.on("app.status") { args ->
            coroutineScope.launch {
                handleAppStatusQuery()
            }
        }

        socketService?.on("app_state.sync") {
            coroutineScope.launch {
                handleAppStateSync()
            }
        }

        socketService?.on("app_state.set") { args ->
            coroutineScope.launch {
                handleAppStateSet(args)
            }
        }
    }

    override fun unregisterListeners() {
        socketService?.off("app.status")
        socketService?.off("app_state.sync")
        socketService?.off("app_state.set")
    }

    init {
        coroutineScope.launch {
            appControl.appState.collect { handleAppStateSync() }
        }
    }

    fun send(event: AppEvent) {
        if (!isPortalActive()) {
            return
        }

        when (event) {
            is AppEvent.Sync -> {
                coroutineScope.launch {
                    val currentState = appControl.appState.value
                    val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

                    val payload = JSONObject().apply {
                        put("device", currentConnectId)
                        put("state", currentState)
                    }
                    socketService?.sendMessage(event.eventName, payload)
                }
            }
        }
    }

    private fun handleAppStateSync() {
        send(AppEvent.Sync)
    }

    private suspend fun handleAppStatusQuery() {
        if (!isPortalActive()) {
            return
        }

        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val appState = appControl.appState.value
        val responsePayload = JSONObject().apply {
            put("device", currentConnectId)
            put("appState", appState.name)
            put("isConnected", socketService?.isConnected?.value ?: false)
        }

        socketService?.sendMessage("app.status.ack", responsePayload)
    }

    private suspend fun handleAppStateSet(args: List<Any>) {
        if (!isPortalActive()) {
            return
        }

        val payload = args.getOrNull<JSONObject>() ?: return
        val stateString = payload.optString("state")
        val currentConnectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        try {
            val state = AppState.fromString(stateString)

            when (state) {
                AppState.STATE_RUNNING -> {
                    val currentState = appControl.appState.value
                    if (currentState == AppState.STATE_PAUSED || currentState == AppState.STATE_STOPPED) {
                        try {
                            validateAndRefreshAccessToken()
                        } catch (_: Exception) {
                            return
                        }
                    }

                    appControl.startApp()
                }

                AppState.STATE_PAUSED -> {
                    appControl.pauseApp()
                }

                AppState.STATE_STOPPED -> {
                    appControl.stopApp()
                }
            }

            val response = JSONObject().apply {
                put("state", state.name)
                put("device", currentConnectId)
            }
            socketService?.sendMessage("app_state.set.ack", response)
        } catch (e: IllegalArgumentException) {
            Log.e("AppRelay", "Invalid app state: $stateString")
        }
    }

    private suspend fun validateAndRefreshAccessToken() {
        try {
            tokenRepository.validateAccessToken()
        } catch (e: TokenExpiredException) {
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