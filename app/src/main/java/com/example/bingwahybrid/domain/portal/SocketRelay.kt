package com.example.bingwahybrid.domain.portal

import com.example.bingwahybrid.domain.socket.SocketService

interface SocketRelay {
    fun setup(socketService: SocketService)
    fun registerListeners()
    fun unregisterListeners()
}