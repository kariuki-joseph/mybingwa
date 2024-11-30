package com.example.bingwahybrid.domain.usecase.socket

import com.example.bingwahybrid.domain.services.SocketService
import kotlinx.coroutines.flow.Flow

class ObserveWebsocketMessages(private val socketService: SocketService) {
    operator fun invoke(event: String): Flow<String> {
        return socketService.observeMessages(event)
    }
}