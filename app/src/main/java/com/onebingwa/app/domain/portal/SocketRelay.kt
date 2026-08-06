package com.onebingwa.app.domain.portal

import com.onebingwa.app.domain.socket.SocketService

interface SocketRelay {
    fun setup(socketService: SocketService)
    fun registerListeners()
    fun unregisterListeners()
}