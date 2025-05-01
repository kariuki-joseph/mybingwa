package com.example.bingwahybrid.data.remote.socket

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.SocketEvent
import com.example.bingwahybrid.domain.model.Agent
import com.example.bingwahybrid.domain.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.SocketService
import com.example.bingwahybrid.domain.services.interfaces.AppControl
import com.example.bingwahybrid.domain.usecase.ExtractMessageDetailsUseCase
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.json.JSONObject

private const val TAG = "SocketServiceImpl"

class SocketServiceImpl(
    private val serverUrl: String,
    private val settingsRepository: SettingsRepository,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val authRepository: AuthRepository,
    private val appControl: AppControl,
) : SocketService {
    private lateinit var socket: Socket
    private val eventListeners = mutableMapOf<String, (List<Any>) -> Unit>()
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    private val socketScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var newMessageCallback: ((message: String) -> Unit)? = null
    private var agent: Agent? = null

    init {
        observeAppState()
    }

    override fun connect() {
        socketScope.launch {
            try {
                if (_isConnected.value || (::socket.isInitialized && socket.connected())) {
                    Log.d(TAG, "Socket is already connected or connecting")
                    return@launch
                }

                if (appControl.appState.value == AppState.STATE_STOPPED) {
                    throw Exception("App is stopped. Cannot connect")
                }

                agent = authRepository.getLoggedInAgent()
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

                if (agent == null || connectId.isEmpty()) {
                    val error = if (agent == null)
                        "You need to be logged in to use this feature"
                    else
                        "App cannot connect without a valid Connect ID"

                    invokeListener(SocketEvent.EVENT_CONNECT_ERROR.name, listOf(error))
                    throw Exception(error)
                }

                // Disconnect any existing socket
                if (::socket.isInitialized) {
                    socket.disconnect()
                    socket.close()
                }

                val options = IO.Options().apply {
                    auth = mapOf(
                        "userId" to agent?.id.toString(),
                        "connectId" to connectId
                    )

                    reconnection = true
                    reconnectionAttempts = Int.MAX_VALUE
                    reconnectionDelay = 1000
                    reconnectionDelayMax = 10000
                    timeout = 20000
                }

                socket = IO.socket(serverUrl, options)

                socket.on(Socket.EVENT_CONNECT) {
                    Log.d(TAG, "Socket connected")
                    if (appControl.appState.value == AppState.STATE_STOPPED) {
                        disconnect()
                        return@on
                    }

                    _isConnected.value = true
                    setupMessageHandlers()
                }

                socket.on(Socket.EVENT_DISCONNECT) {
                    Log.d(TAG, "Socket disconnected")
                    _isConnected.value = false
                }

                socket.connect()
            } catch (e: Exception) {
                Log.e(TAG, "Socket connection error: ${e.message}", e)
            }
        }
    }


    private fun observeAppState() {
        socketScope.launch {
            combine(appControl.appState, _isConnected) { state, isConnected ->
                state to isConnected
            }.collect { (state, isConnected) ->
                when (state) {
                    AppState.STATE_STOPPED -> {
                        if (isConnected) {
                            disconnect()
                        }
                    }

                    AppState.STATE_RUNNING -> {}

                    else -> {}
                }
            }
        }
    }

    override fun disconnect() {
        if (::socket.isInitialized) {
            socket.off()
            socket.disconnect()
            socket.close()
            _isConnected.value = false
        }
    }

    override fun sendMessage(event: String, data: Any) {
        if (::socket.isInitialized) {
            socket.emit(event, data)
        }
    }

    override fun on(event: String, listener: (List<Any>) -> Unit) {
        if (!eventListeners.containsKey(event)) {
            eventListeners[event] = listener
            if (::socket.isInitialized && socket.connected()) {
                socket.on(event) { args ->
                    listener(args.toList())
                }
            }
        }
    }

    override fun off(event: String) {
        eventListeners.remove(event)
    }

    private fun setupMessageHandlers() {
        socket.off(SocketEvent.EVENT_NEW_MESSAGE.name)

        socket.on(SocketEvent.EVENT_NEW_MESSAGE.name) { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                val json = args[0] as JSONObject
                val message = json.optString("message", "")
                val mpesaCode = extractMessageDetailsUseCase(message).mpesaCode

                // Send ACK immediately
                val response = JSONObject().apply {
                    put("mpesaCode", mpesaCode)
                    put("agentId", agent?.id.toString())
                    put("agentName", agent?.firstName)
                }

                socket.emit(SocketEvent.EVENT_ACK_MESSAGE.name, response)

                newMessageCallback?.invoke(message)
            }
        }
    }

    override fun setOnNewMessageListener(listener: (message: String) -> Unit) {
        newMessageCallback = listener
    }

    private fun invokeListener(event: String, data: List<Any>) {
        eventListeners[event]?.invoke(data)
    }
}