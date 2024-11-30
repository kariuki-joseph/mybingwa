package com.example.bingwahybrid.domain.services

import kotlinx.coroutines.flow.Flow

interface SocketService {
    fun connect()
    fun disconnect()
    fun sendMessage(event: String, data: Any)
    fun observeMessages(event: String): Flow<String>
}