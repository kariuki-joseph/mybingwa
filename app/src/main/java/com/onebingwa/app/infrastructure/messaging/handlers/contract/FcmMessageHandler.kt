package com.onebingwa.app.infrastructure.messaging.handlers.contract

import com.onebingwa.app.domain.messaging.model.DeviceMessage

interface FcmMessageHandler {
    fun getSupportedEvents(): Set<String>
    
    fun handleMessage(message: DeviceMessage): Boolean
}