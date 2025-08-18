package com.example.bingwahybrid.domain.usecase.portal

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.portal.events.AppEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

class AppRelay @Inject constructor(
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
    }

    override fun registerListeners() {
        socketService?.on("app.status") { args ->
            coroutineScope.launch {
                handleAppStatusQuery(args)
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
        when (event) {
            is AppEvent.Sync -> {
                val currentState = appControl.appState.value

                val payload = JSONObject().apply {
                    put("state", currentState)
                }
                socketService?.sendMessage(event.eventName, payload)
            }
        }
    }

    private fun handleAppStateSync() {
        send(AppEvent.Sync)
    }

    private suspend fun handleAppStatusQuery(args: List<Any>) {

        val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val appState = appControl.appState.value
        val responsePayload = JSONObject().apply {
            put("connectId", connectId)
            put("appState", appState.name)
            put("isConnected", socketService?.isConnected?.value ?: false)
        }

        socketService?.sendMessage("app.status.ack", responsePayload)
    }

    private suspend fun handleAppStateSet(args: List<Any>) {
        val payload = args.getOrNull<JSONObject>() ?: return
        val stateString = payload.optString("state")
        try {
            val state = AppState.fromString(stateString)
            when (state) {
                AppState.STATE_RUNNING -> appControl.startApp()
                AppState.STATE_PAUSED -> appControl.pauseApp()
                AppState.STATE_STOPPED -> appControl.stopApp()
            }

            send(AppEvent.Sync)
        } catch (e: IllegalArgumentException) {
            Log.e("AppRelay", "Invalid app state: $stateString", e)
        }
    }
}