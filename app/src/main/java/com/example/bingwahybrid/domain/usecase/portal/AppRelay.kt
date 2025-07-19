package com.example.bingwahybrid.domain.usecase.portal

import android.util.Log
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.portal.events.AppEvent
import com.example.bingwahybrid.domain.enums.AppState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

class AppRelay @Inject constructor(
    private val appControl: AppControl
) : SocketRelay {
    private var socketService: SocketService? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun setup(socketService: SocketService) {
        this.socketService = socketService
    }

    override fun registerListeners() {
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

            val currentState = appControl.appState.value
            val ack = JSONObject().apply {
                put("state", currentState)
            }
            socketService?.sendMessage("app_state.set.ack", ack)
        } catch (e: IllegalArgumentException) {
            Log.e("AppRelay", "Invalid app state: $stateString", e)
        }
    }
}