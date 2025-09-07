package com.example.bingwahybrid.domain.portal

import com.example.bingwahybrid.domain.services.SocketService

interface SocketRelay {
    fun setup(socketService: SocketService)
    fun registerListeners()
    fun unregisterListeners()
}