package com.onebingwa.app.messaging.domain.repository

import com.onebingwa.app.messaging.domain.model.DeviceMessage

interface MessagingRepository {
    suspend fun sendMessageToDevice(token: String, message: DeviceMessage)
}