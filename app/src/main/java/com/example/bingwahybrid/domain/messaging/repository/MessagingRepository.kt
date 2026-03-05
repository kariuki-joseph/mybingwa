package com.example.bingwahybrid.domain.messaging.repository

import com.example.bingwahybrid.domain.messaging.model.DeviceMessage

interface MessagingRepository {
    suspend fun sendMessageToDevice(token: String, message: DeviceMessage)
}