package com.onebingwa.app.infrastructure.hybridconnect.relay.contract

import com.onebingwa.app.domain.hybridconnect.HybridConnectWebSocketClient

interface HybridConnectRelay {
    fun setup(webSocketClient: HybridConnectWebSocketClient)
    fun registerListeners()
    fun unregisterListeners()
}