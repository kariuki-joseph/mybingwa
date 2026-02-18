package com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract

import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient

interface HybridConnectRelay {
    fun setup(webSocketClient: HybridConnectWebSocketClient)
    fun registerListeners()
    fun unregisterListeners()
}