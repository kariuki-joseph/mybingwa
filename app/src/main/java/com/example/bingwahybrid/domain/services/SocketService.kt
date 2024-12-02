package com.example.bingwahybrid.domain.services

interface SocketService {
    fun connect()
    fun disconnect()
    fun sendMessage(event: String, data: Any)
    fun on(event: String, listener: (List<Any>) -> Unit)
    fun off(event: String)
}