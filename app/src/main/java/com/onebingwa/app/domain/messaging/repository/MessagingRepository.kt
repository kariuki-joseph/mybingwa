package com.onebingwa.app.domain.messaging.repository

import com.onebingwa.app.domain.messaging.model.DeviceMessage

interface MessagingRepository {
    suspend fun sendMessageToDevice(token: String, message: DeviceMessage)
}