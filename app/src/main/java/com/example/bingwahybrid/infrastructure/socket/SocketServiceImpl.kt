package com.example.bingwahybrid.infrastructure.socket

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.AppState
import com.example.bingwahybrid.domain.enums.SocketEvent
import com.example.bingwahybrid.domain.auth.models.Agent
import com.example.bingwahybrid.domain.offers.model.Offer
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.portal.SocketRelay
import com.example.bingwahybrid.domain.auth.repository.AuthRepository
import com.example.bingwahybrid.domain.repository.BalanceRepository
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.StatisticsRepository
import com.example.bingwahybrid.domain.security.repository.TokenRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.domain.app_lifecycle.interfaces.AppControl
import com.example.bingwahybrid.domain.sms.usecases.ExtractMessageDetailsUseCase
import com.example.bingwahybrid.domain.utils.Constants
import com.example.bingwahybrid.domain.utils.DeviceUtils
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.enums.ConnectionType
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SocketServiceImpl(
    private val serverUrl: String,
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val extractMessageDetailsUseCase: ExtractMessageDetailsUseCase,
    private val authRepository: AuthRepository,
    private val appControl: AppControl,
    private val balanceRepository: BalanceRepository,
    private val statisticsRepository: StatisticsRepository,
    private val offerRepository: OfferRepository,
    private val socketRelays: Set<@JvmSuppressWildcards SocketRelay>,
    private val hybridConnectWebSocketClient: HybridConnectWebSocketClient,
    private val connectionManager: ConnectionManager,
) : SocketService {
    private lateinit var socket: Socket
    private val eventListeners = mutableMapOf<String, (List<Any>) -> Unit>()
    private val _activeConnectionType = MutableStateFlow(ConnectionType.NONE)
    private val _socketIoConnected = MutableStateFlow(false)
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    private val socketScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var newMessageCallback: ((message: String) -> Unit)? = null
    private var newSiteLinkMessageCallback: ((transactionId: String, message: String) -> Unit)? =
        null
    private var agent: Agent? = null
    private var connectId: String? = null

    init {
        socketRelays.forEach { it.setup(this) }
        observeConnectionStates()
    }

    private fun observeConnectionStates() {
        socketScope.launch {
            connectionManager.qrConnectionState.collect { state ->
                val directConnected = state is ConnectionState.Connected
                updateConnectionStatus(directConnected, _socketIoConnected.value)
            }
        }
    }

    private fun updateConnectionStatus(directConnected: Boolean, socketIoConnected: Boolean) {
        val newConnectionType = when {
            directConnected -> ConnectionType.DIRECT
            socketIoConnected -> ConnectionType.SOCKET_IO
            else -> ConnectionType.NONE
        }

        _activeConnectionType.value = newConnectionType
        _isConnected.value = directConnected || socketIoConnected
    }

    override fun connect() {
        socketScope.launch {
            try {
                if (::socket.isInitialized && socket.connected()) {
                    return@launch
                }

                agent = authRepository.getLoggedInAgent()
                connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

                if (agent == null || connectId.isNullOrEmpty()) {
                    val error = if (agent == null)
                        "You need to be logged in to use this feature"
                    else
                        "App cannot connect without a valid Connect ID"

                    invokeListener(SocketEvent.EVENT_CONNECT_ERROR.name, listOf(error))
                    throw Exception(error)
                }

                disconnectExistingSocket()

                val options = createSocketOptions()
                socket = IO.socket(serverUrl, options)

                setupSocketEventHandlers()
                socket.connect()
            } catch (e: Exception) {
            }
        }
    }

    private fun disconnectExistingSocket() {
        if (::socket.isInitialized) {
            socketRelays.forEach { it.unregisterListeners() }
            socket.off()
            socket.disconnect()
            socket.close()
            _socketIoConnected.value = false
            _isConnected.value = false
            _activeConnectionType.value = ConnectionType.NONE
        }
    }

    private suspend fun createSocketOptions(): IO.Options {
        val clientType = Constants.CLIENT_TYPE
        val clientVersion = Constants.APP_VERSION
        val accessToken = tokenRepository.getAccessToken() ?: ""

        return IO.Options().apply {
            auth = mapOf(
                "clientType" to clientType,
                "clientVersion" to clientVersion,
                "deviceModel" to DeviceUtils.getDeviceModel(),
                "connectId" to connectId.orEmpty(),
                "userId" to agent?.id.toString(),
                "token" to accessToken,
            )

            reconnection = true
            reconnectionAttempts = Int.MAX_VALUE
            reconnectionDelay = 1000
            reconnectionDelayMax = 10000
            timeout = 20000
        }
    }

    private fun setupSocketEventHandlers() {
        socket.on(Socket.EVENT_CONNECT) {
            _socketIoConnected.value = socket.connected()
            val directState = connectionManager.qrConnectionState.value
            val directConnected = directState is ConnectionState.Connected
            updateConnectionStatus(directConnected, _socketIoConnected.value)
            setupMessageHandlers()
            setupHybridConnectHandlers()

            socketRelays.forEach { it.unregisterListeners() }
            socketRelays.forEach { it.registerListeners() }
        }

        socket.on(Socket.EVENT_DISCONNECT) {
            _socketIoConnected.value = socket.connected()
            val directState = connectionManager.qrConnectionState.value
            val directConnected = directState is ConnectionState.Connected
            updateConnectionStatus(directConnected, _socketIoConnected.value)
            socketRelays.forEach { it.unregisterListeners() }
        }
    }

    override fun disconnect() {
        if (::socket.isInitialized) {
            socketRelays.forEach { it.unregisterListeners() }
            socket.off()
            socket.disconnect()
            socket.close()
            _socketIoConnected.value = false
        }

        socketScope.launch {
            hybridConnectWebSocketClient.disconnectAll()
        }

        _activeConnectionType.value = ConnectionType.NONE
        _isConnected.value = false
    }

    override fun sendMessage(event: String, data: Any) {
        if (::socket.isInitialized) {
            socket.emit(event, data)
        }
    }

    override fun on(event: String, listener: (List<Any>) -> Unit) {
        if (::socket.isInitialized) {
            socket.on(event) { args ->
                listener(args.toList())
            }
        }
    }

    override fun off(event: String) {
        socket.off(event)
        eventListeners.remove(event)
    }

    private fun setupMessageHandlers() {
        socket.off(SocketEvent.EVENT_NEW_MESSAGE.name)
        socket.off("sitelink.transaction")

        socket.on(SocketEvent.EVENT_NEW_MESSAGE.name) { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                try {
                    val json = args[0] as JSONObject
                    val message = json.optString("message", "")
                    val mpesaCode = extractMessageDetailsUseCase(message).mpesaCode

                    val response = JSONObject().apply {
                        put("mpesaCode", mpesaCode)
                        put("agentId", agent?.id.toString())
                        put("agentName", agent?.firstName)
                    }

                    socket.emit(SocketEvent.EVENT_ACK_MESSAGE.name, response)

                    newMessageCallback?.invoke(message)
                } catch (_: Exception) {
                }
            }
        }

        socket.on("sitelink.transaction") { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                try {
                    val json = args[0] as JSONObject
                    val transactionId = json.optString("transactionId", "")
                    val message = json.optString("message", "")

                    val ack = JSONObject().apply {
                        put("transactionId", transactionId)
                    }

                    socket.emit("sitelink.transaction.ack", ack)

                    newSiteLinkMessageCallback?.invoke(transactionId, message)
                } catch (_: Exception) {
                }
            }
        }
    }

    override fun setOnNewMessageListener(listener: (message: String) -> Unit) {
        newMessageCallback = listener
    }

    override fun setOnNewSiteLinkMessageListener(listener: (String, String) -> Unit) {
        newSiteLinkMessageCallback = listener
    }

    override fun cleanup() {
        disconnect()
        agent = null
        eventListeners.clear()
        newMessageCallback = null
        newSiteLinkMessageCallback = null
    }

    private fun invokeListener(event: String, data: List<Any>) {
        eventListeners[event]?.invoke(data)
    }

    private fun setupHybridConnectHandlers() {
        socket.on("command.app.set_state") { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                val json = args[0] as JSONObject
                val state = json.optString("state", "")

                val response = JSONObject().apply {
                    put("connectId", connectId)
                    put("agentId", agent?.id.toString())
                }

                val newState = AppState.valueOf(state.uppercase())
                when (newState) {
                    AppState.STATE_RUNNING -> {
                        socketScope.launch {
                            if (appControl.appState.value == AppState.STATE_PAUSED) {
                                appControl.resumeApp()
                            } else if (appControl.appState.value == AppState.STATE_STOPPED) {
                                appControl.startApp()
                            }

                            response.put("state", AppState.STATE_RUNNING.name)
                            socket.emit("command.app.set_state_ack", response)
                        }
                    }

                    AppState.STATE_PAUSED -> {
                        socketScope.launch {
                            if (appControl.appState.value != AppState.STATE_PAUSED) {
                                appControl.pauseApp()
                            }
                            response.put("state", AppState.STATE_PAUSED.name)
                            socket.emit("command.app.set_state_ack", response)
                        }
                    }

                    AppState.STATE_STOPPED -> {
                        socketScope.launch {
                            if (appControl.appState.value != AppState.STATE_STOPPED) {
                                response.put("state", AppState.STATE_STOPPED.name)
                                socket.emit("command.app.set_state_ack", response)
                                appControl.stopApp()
                            }
                        }
                    }
                }
            }
        }

        socket.on("command.app.get_state") { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                val currentState = appControl.appState.value.name

                val response = JSONObject().apply {
                    put("connectId", connectId)
                    put("agentId", agent?.id.toString())
                    put("state", currentState)
                }

                socket.emit("command.app.get_state_ack", response)
            }
        }

        socket.on("task.airtime_balance.get") { args ->
            if (args.isNotEmpty()) {
                socketScope.launch {
                    try {
                        balanceRepository.refreshAirtimeBalance()
                        val airtimeBalance = balanceRepository.getAirtimeBalance().value

                        val response = JSONObject().apply {
                            put("connectId", connectId)
                            put("agentId", agent?.id.toString())
                            put("balance", airtimeBalance)
                        }

                        socket.emit("task.airtime_balance.get_ack", response)
                    } catch (_: Exception) {
                    }
                }
            }
        }

        socket.on("task.airtime_used.get") { args ->
            if (args.isNotEmpty()) {
                socketScope.launch {
                    val airtimeUsed =
                        statisticsRepository.getAirtimeUsedToday()
                            .first() ?: 0.0
                    val response = JSONObject().apply {
                        put("connectId", connectId)
                        put("agentId", agent?.id.toString())
                        put("used", airtimeUsed.toString())
                    }
                    socket.emit("task.airtime_used.get_ack", response)
                }
            }
        }

        socket.on("task.offers.get") { args ->
            if (args.isNotEmpty()) {
                socketScope.launch {
                    val offers = offerRepository.getAllOffers()

                    val offersJsonArray = JSONArray().apply {
                        offers.forEach { offer ->
                            put(offer.toJson())
                        }
                    }

                    val response = JSONObject().apply {
                        put("connectId", connectId)
                        put("agentId", agent?.id.toString())
                        put("offers", offersJsonArray)
                    }
                    socket.emit("task.offers.get_ack", response)
                }
            }
        }

        socket.on("command.offers.sync") { args ->
            if (args.isNotEmpty()) {
                socketScope.launch {
                    val offers = offerRepository.getAllOffers()

                    val offersJsonArray = JSONArray().apply {
                        offers.forEach { offer ->
                            put(offer.toJson())
                        }
                    }

                    val response = JSONObject().apply {
                        put("connectId", connectId)
                        put("agentId", agent?.id.toString())
                        put("offers", offersJsonArray)
                    }
                    socket.emit("command.offers.sync_ack", response)
                }
            }
        }

        socket.on("task.offers.update") { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                val json = args[0] as JSONObject
                val offerString = json.optString("offer")
                val offerJson = try {
                    JSONObject(offerString)
                } catch (e: Exception) {
                    null
                }

                if (offerJson != null) {
                    socketScope.launch {
                        try {
                            val offerId = UUID.fromString(offerJson.getString("id"))
                            val existingOffer = offerRepository.getOfferById(offerId)

                            if (existingOffer != null) {
                                val newOffer = Offer.fromJson(offerJson)
                                val updatedOffer = newOffer.copy(
                                    autoReschedule = existingOffer.autoReschedule,
                                    tag = existingOffer.tag
                                )

                                val savedOffer = offerRepository.updateOffer(updatedOffer)
                                val response = JSONObject().apply {
                                    put("connectId", connectId)
                                    put("agentId", agent?.id.toString())
                                    put("offer", savedOffer.toJson())
                                }
                                socket.emit("task.offers.update_ack", response)
                            }
                        } catch (e: Exception) {
                        }
                    }
                }
            }
        }

        socket.on("command.offers.update") { args ->
            if (args.isNotEmpty() && args[0] is JSONObject) {
                val json = args[0] as JSONObject
                val offerString = json.optString("offer")
                val offerJson = try {
                    JSONObject(offerString)
                } catch (e: Exception) {
                    null
                }

                if (offerJson != null) {
                    socketScope.launch {
                        try {
                            val offerId = UUID.fromString(offerJson.getString("id"))
                            val existingOffer = offerRepository.getOfferById(offerId)

                            if (existingOffer != null) {
                                val newOffer = Offer.fromJson(offerJson)
                                val updatedOffer = newOffer.copy(
                                    autoReschedule = existingOffer.autoReschedule,
                                    tag = existingOffer.tag
                                )

                                val savedOffer = offerRepository.updateOffer(updatedOffer)
                                val response = JSONObject().apply {
                                    put("connectId", connectId)
                                    put("agentId", agent?.id.toString())
                                    put("offer", savedOffer.toJson())
                                }
                                socket.emit("command.offers.update_ack", response)
                            }
                        } catch (e: Exception) {
                        }
                    }
                }
            }
        }
    }
}