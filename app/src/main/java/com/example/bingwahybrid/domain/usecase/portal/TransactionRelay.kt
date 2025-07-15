    package com.example.bingwahybrid.domain.usecase.portal

    import com.example.bingwahybrid.domain.enums.AppSetting
    import com.example.bingwahybrid.domain.repository.SettingsRepository
    import com.example.bingwahybrid.domain.repository.TransactionRepository
    import com.example.bingwahybrid.domain.services.SocketService
    import com.example.bingwahybrid.domain.usecase.portal.events.TransactionEvent
    import org.json.JSONObject

    private const val TAG = "TransactionRelay"
    class TransactionRelay(
        private val settingsRepository: SettingsRepository,
        private val transactionRepository: TransactionRepository,
    ) : SocketRelay {
        private var socketService: SocketService? = null

        suspend fun send(event: TransactionEvent) {

            when (event) {
                is TransactionEvent.New -> {
                    val isPortalSettingsActive =
                        settingsRepository.getSetting(AppSetting.HYBRID_PORTAL_ACTIVE).toBoolean()
                    val isPortalSubscriptionActive = true

                    if (isPortalSettingsActive && isPortalSubscriptionActive) {
                        socketService?.sendMessage(event.eventName, event.transaction.toJson())
                    }
                }

                is TransactionEvent.Deleted -> {
                    socketService?.sendMessage(event.eventName, event.transactionId)
                }

                is TransactionEvent.Rescheduled -> {
                    val payload = JSONObject().apply {
                        put("id", event.transactionId)
                        put("time", event.newTime)
                        put("offerId", event.offerId)
                    }
                    socketService?.sendMessage(event.eventName, payload)
                }

                is TransactionEvent.StatusChanged -> {
                    val payload = JSONObject().apply {
                        put("id", event.transactionId)
                        put("status", event.status.name)
                        put("message", event.message)
                    }
                    socketService?.sendMessage(event.eventName, payload)
                }
            }
        }

        override fun setup(socketService: SocketService) {
            this.socketService = socketService
        }

        override fun registerListeners() {
            socketService?.on("transaction.received.ack") { args ->
                val message = args.firstOrNull() as? String ?: return@on
            }
        }

        override fun unregisterListeners() {
            socketService?.off("transaction.received.ack")
        }
    }
